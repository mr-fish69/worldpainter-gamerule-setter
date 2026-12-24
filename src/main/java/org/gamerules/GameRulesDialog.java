package org.gamerules;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** The settings window. Edits the settings object it is given; the caller should ignore it unless confirmed. */
final class GameRulesDialog extends JDialog {
    GameRulesDialog(Window parent, GameRuleSettings settings, String platformId, String platformName, boolean detached) {
        super(parent, "Game Rules", ModalityType.APPLICATION_MODAL);
        this.settings = settings;
        this.platformId = platformId;
        this.platformName = platformName;

        comboVersion.setSelectedItem(settings.version);
        comboVersion.setMaximumRowCount(McVersion.values().length);
        comboVersion.addActionListener(e -> {
            settings.version = (McVersion) comboVersion.getSelectedItem();
            showRules();
        });
        checkEveryLoad.setSelected(settings.everyLoad);
        checkEveryLoad.setToolTipText("<html>Off: the rules are set the first time the map is opened, so you can change them in game afterwards.<br>On: the rules are set again every time the map is opened.</html>");
        checkEveryLoad.addActionListener(e -> settings.everyLoad = checkEveryLoad.isSelected());
        fieldSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { showRules(); }
            @Override public void removeUpdate(DocumentEvent e) { showRules(); }
            @Override public void changedUpdate(DocumentEvent e) { showRules(); }
        });

        final JPanel top = new JPanel(new GridBagLayout());
        final GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 3, 3, 3);
        c.anchor = GridBagConstraints.LINE_START;
        c.gridx = 0;
        top.add(new JLabel("Minecraft version:"), c);
        top.add(new JLabel("Find a rule:"), c);
        c.gridx = 1;
        c.weightx = 1.0;
        c.gridy = 0;
        top.add(comboVersion, c);
        c.gridy = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        top.add(fieldSearch, c);
        c.gridx = 0;
        c.gridwidth = 2;
        c.gridy = 2;
        labelWarning.setIcon(UIManager.getIcon("OptionPane.warningIcon") != null ? scaled(UIManager.getIcon("OptionPane.warningIcon")) : null);
        top.add(labelWarning, c);
        if (detached) {
            c.gridy = 3;
            top.add(new JLabel("The game rules were removed on the Export screen. Press OK to add them again."), c);
        }

        rulesPanel.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        final JScrollPane scrollPane = new JScrollPane(rulesPanel, JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);

        final JButton buttonReset = new JButton("Reset to Minecraft defaults");
        buttonReset.addActionListener(e -> {
            settings.clear();
            showRules();
        });
        final JButton buttonOK = new JButton("OK"), buttonCancel = new JButton("Cancel");
        buttonOK.addActionListener(e -> ok());
        buttonCancel.addActionListener(e -> dispose());
        final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.TRAILING, 6, 0));
        buttons.add(buttonReset);
        buttons.add(buttonOK);
        buttons.add(buttonCancel);
        final JPanel statusRow = new JPanel(new BorderLayout());
        statusRow.add(checkEveryLoad, BorderLayout.LINE_START);
        statusRow.add(labelStatus, BorderLayout.LINE_END);
        final JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.add(statusRow, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.SOUTH);

        final JPanel content = new JPanel(new BorderLayout(0, 8));
        content.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        content.add(top, BorderLayout.NORTH);
        content.add(scrollPane, BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);
        setContentPane(content);

        getRootPane().setDefaultButton(buttonOK);
        getRootPane().getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancel");
        getRootPane().getActionMap().put("cancel", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { dispose(); }
        });
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        showRules();
        final int rowHeight = new JCheckBox("X").getPreferredSize().height;
        scrollPane.setPreferredSize(new java.awt.Dimension(rulesPanel.getPreferredSize().width + 40, rowHeight * 20));
        pack();
        setMinimumSize(new java.awt.Dimension(getWidth(), rowHeight * 14));
        setLocationRelativeTo(parent);
    }

    boolean isConfirmed() {
        return confirmed;
    }

    private void ok() {
        // Take over a number which was typed but not yet confirmed
        for (JSpinner spinner: spinners.values()) {
            try {
                spinner.commitEdit();
            } catch (java.text.ParseException e) {
                spinner.requestFocusInWindow();
                Toolkit.getDefaultToolkit().beep();
                return;
            }
        }
        confirmed = true;
        dispose();
    }

    /** Fill the list with the rules of the chosen version which match the search. */
    private void showRules() {
        // Don't lose a typed number when the list is rebuilt
        for (JSpinner spinner: spinners.values()) {
            try {
                spinner.commitEdit();
            } catch (java.text.ParseException e) {
                // Not a number; keep the previous value
            }
        }
        spinners.clear();
        rulesPanel.removeAll();
        final String search = fieldSearch.getText().trim().toLowerCase(Locale.ROOT);
        final GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        String category = null;
        for (GameRule rule: GameRule.ALL) {
            if ((! rule.isAvailableIn(settings.version)) || (! matches(rule, search))) {
                continue;
            }
            if (! rule.category().equals(category)) {
                category = rule.category();
                addHeading(category, c);
            }
            addRule(rule, c);
        }
        if (category == null) {
            c.gridx = 0;
            c.insets = new Insets(12, 0, 0, 0);
            rulesPanel.add(new JLabel("No rules match \"" + fieldSearch.getText().trim() + "\" in this version."), c);
            c.gridy++;
        }
        // Push everything to the top
        c.weighty = 1.0;
        rulesPanel.add(Box.createGlue(), c);
        rulesPanel.revalidate();
        rulesPanel.repaint();

        final boolean mismatch = ! settings.version.platformId.equals(platformId);
        labelWarning.setText(mismatch ? "This world's map format is " + platformName + "." : "");
        labelWarning.setVisible(mismatch);
        updateStatus();
    }

    private boolean matches(GameRule rule, String search) {
        return search.isEmpty() || rule.label().toLowerCase(Locale.ROOT).contains(search)
                || rule.id().toLowerCase(Locale.ROOT).contains(search) || rule.newName().contains(search)
                || rule.description().toLowerCase(Locale.ROOT).contains(search);
    }

    private void addHeading(String text, GridBagConstraints c) {
        final JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, label.getFont().getSize2D() * 1.15f));
        c.gridx = 0;
        c.gridwidth = 3;
        c.weightx = 1.0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(12, 0, 4, 0);
        rulesPanel.add(label, c);
        c.gridwidth = 1;
        c.gridy++;
    }

    private void addRule(GameRule rule, GridBagConstraints c) {
        final Object value = settings.get(rule);
        final JLabel name = new JLabel(rule.nameIn(settings.version));
        name.setEnabled(false);
        final JComponent title;
        c.insets = new Insets(1, 8, 1, 8);
        c.gridx = 1;
        c.weightx = 0.0;
        c.fill = GridBagConstraints.HORIZONTAL;
        if (rule.isBoolean()) {
            final JCheckBox checkBox = new JCheckBox(rule.label(), (Boolean) value);
            checkBox.addActionListener(e -> {
                settings.set(rule, checkBox.isSelected());
                mark(checkBox, rule);
                updateStatus();
            });
            title = checkBox;
        } else {
            title = new JLabel(rule.label());
            final JSpinner spinner = new JSpinner(new SpinnerNumberModel(((Integer) value).intValue(), rule.min(), rule.max(), 1));
            spinner.setEditor(new JSpinner.NumberEditor(spinner, "0"));
            ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField().setColumns(7);
            spinner.setToolTipText(tooltip(rule));
            spinner.addChangeListener(e -> {
                settings.set(rule, spinner.getValue());
                mark(title, rule);
                updateStatus();
            });
            spinners.put(rule, spinner);
            rulesPanel.add(spinner, c);
        }
        title.setToolTipText(tooltip(rule));
        name.setToolTipText(tooltip(rule));
        mark(title, rule);
        c.gridx = 0;
        c.weightx = 1.0;
        rulesPanel.add(title, c);
        c.gridx = 2;
        c.weightx = 0.0;
        rulesPanel.add(name, c);
        c.gridy++;
    }

    /** Show rules which differ from Minecraft's default in bold. */
    private void mark(JComponent component, GameRule rule) {
        final boolean changed = ! settings.get(rule).equals(rule.defaultValue());
        component.setFont(component.getFont().deriveFont(changed ? Font.BOLD : Font.PLAIN));
    }

    private String tooltip(GameRule rule) {
        final Object defaultValue = rule.defaultValue();
        return "<html><body style='width: 260px'>" + rule.description() + "<br>Minecraft default: "
                + (rule.isBoolean() ? ((Boolean) defaultValue ? "on" : "off") : defaultValue) + "</body></html>";
    }

    private void updateStatus() {
        final int count = settings.getChanges().size();
        labelStatus.setText((count == 0) ? "All rules at Minecraft defaults" : (count == 1) ? "1 rule changed" : count + " rules changed");
    }

    private static Icon scaled(Icon icon) {
        final int size = 16;
        return new Icon() {
            @Override public void paintIcon(Component component, Graphics g, int x, int y) {
                final Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g2.translate(x, y);
                g2.scale((double) size / icon.getIconWidth(), (double) size / icon.getIconHeight());
                icon.paintIcon(component, g2, 0, 0);
                g2.dispose();
            }
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    private final GameRuleSettings settings;
    private final String platformId, platformName;
    private final JComboBox<McVersion> comboVersion = new JComboBox<>(McVersion.values());
    private final JTextField fieldSearch = new JTextField();
    private final JLabel labelWarning = new JLabel(), labelStatus = new JLabel();
    private final JCheckBox checkEveryLoad = new JCheckBox("Set the rules again every time the map is opened");
    private final JPanel rulesPanel = new JPanel(new GridBagLayout());
    private final Map<GameRule, JSpinner> spinners = new LinkedHashMap<>();
    private boolean confirmed;
}
