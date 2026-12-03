package com.arpro.artrafficsigns.model;

public enum SignCategory {
    MANDATORY("Mandatory", 0xFF2563EB, "●"),
    CAUTIONARY("Cautionary", 0xFFEF4444, "▲"),
    INFORMATORY("Informatory", 0xFF10B981, "■");

    private final String label;
    private final int badgeColor;
    private final String glyph;

    SignCategory(String label, int badgeColor, String glyph) {
        this.label = label;
        this.badgeColor = badgeColor;
        this.glyph = glyph;
    }

    public String getLabel() {
        return label;
    }

    public int getBadgeColor() {
        return badgeColor;
    }

    public String getFormattedBadge(String code) {
        return glyph + " " + label.toUpperCase() + " • " + code;
    }
}
