package com.arpro.artrafficsigns.model;

public class TrafficSign {
    private final String id;
    private final String code;
    private final String name;
    private final SignCategory category;
    private final String rule;
    private final String safetyTip;
    private final String fine;

    public TrafficSign(
            String id,
            String code,
            String name,
            SignCategory category,
            String rule,
            String safetyTip,
            String fine
    ) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.category = category;
        this.rule = rule;
        this.safetyTip = safetyTip;
        this.fine = fine;
    }

    public String getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public SignCategory getCategory() { return category; }
    public String getRule() { return rule; }
    public String getSafetyTip() { return safetyTip; }
    public String getFine() { return fine; }

    public String getSpeechText() {
        return name + ". " + category.getLabel() + " traffic sign. "
                + "Rule: " + rule + " "
                + "Fine: " + fine;
    }
}
