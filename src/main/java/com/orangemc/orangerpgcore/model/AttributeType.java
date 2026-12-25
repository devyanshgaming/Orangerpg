package com.orangemc.orangerpgcore.model;

public enum AttributeType {
    STR("Strength"), DEF("Defense"), INT("Intelligence"), VIT("Vitality"), AGI("Agility"), LUCK("Luck");
    private final String displayName;
    AttributeType(String displayName) { this.displayName = displayName; }
    public String displayName() { return displayName; }
    public static AttributeType fromInput(String input) {
        for (AttributeType type : values()) if (type.name().equalsIgnoreCase(input) || type.displayName.equalsIgnoreCase(input)) return type;
        return null;
    }
}
