package org.gamerules;

/**
 * The Minecraft versions which can be chosen, oldest first. Versions are listed separately when their game rules or
 * their data pack format differ.
 */
public enum McVersion {
    V1_15("1.15.2", 5, "org.pepsoft.anvil.1.13"),
    V1_16("1.16 - 1.16.5", 6, "org.pepsoft.anvil.1.13"),
    V1_17("1.17 - 1.17.1", 7, "org.pepsoft.anvil.1.17"),
    V1_18("1.18 - 1.18.2", 8, "org.pepsoft.anvil.1.18"),
    V1_19("1.19 - 1.19.2", 10, "org.pepsoft.anvil.1.19"),
    V1_19_3("1.19.3", 10, "org.pepsoft.anvil.1.19"),
    V1_19_4("1.19.4", 12, "org.pepsoft.anvil.1.19"),
    V1_20("1.20 - 1.20.1", 15, "org.pepsoft.anvil.1.19"),
    V1_20_2("1.20.2", 18, "org.pepsoft.anvil.1.19"),
    V1_20_3("1.20.3 - 1.20.4", 26, "org.pepsoft.anvil.1.19"),
    V1_20_5("1.20.5 - 1.20.6", 41, "org.pepsoft.anvil.1.20.5"),
    V1_21("1.21 - 1.21.1", 48, "org.pepsoft.anvil.1.20.5"),
    V1_21_2("1.21.2 - 1.21.3", 57, "org.pepsoft.anvil.1.20.5"),
    V1_21_4("1.21.4", 61, "org.pepsoft.anvil.1.20.5"),
    V1_21_5("1.21.5", 71, "org.pepsoft.anvil.1.20.5"),
    V1_21_6("1.21.6 - 1.21.8", 81, "org.pepsoft.anvil.1.20.5"),
    V1_21_9("1.21.9 - 1.21.10", 88, "org.pepsoft.anvil.1.20.5"),
    V1_21_11("1.21.11", 94, "org.pepsoft.anvil.1.21.11"),
    V26_1("26.1 or later", 95, "org.pepsoft.anvil.26.1");

    McVersion(String label, int packFormat, String platformId) {
        this.label = label;
        this.packFormat = packFormat;
        this.platformId = platformId;
    }

    boolean atLeast(McVersion other) {
        return compareTo(other) >= 0;
    }

    /** The version to preselect for a WorldPainter map format. */
    static McVersion defaultFor(String platformId) {
        if (V1_20.platformId.equals(platformId)) {
            // This format covers 1.19 - 1.20.4
            return V1_20;
        }
        McVersion match = null;
        for (McVersion version: values()) {
            if (version.platformId.equals(platformId)) {
                match = version;
            }
        }
        return (match != null) ? match : V1_20;
    }

    @Override
    public String toString() {
        return "Minecraft " + label;
    }

    final String label;
    final int packFormat;
    /** The ID of the WorldPainter map format which covers this version. */
    final String platformId;
}
