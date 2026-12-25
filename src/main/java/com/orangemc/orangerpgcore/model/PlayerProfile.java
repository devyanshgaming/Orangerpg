package com.orangemc.orangerpgcore.model;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

public final class PlayerProfile {
    private final UUID uuid;
    private String lastName;
    private int level, attributePoints;
    private long experience;
    private double mana;
    private String bloodline;
    private final EnumMap<AttributeType, Integer> attributes = new EnumMap<>(AttributeType.class);

    public PlayerProfile(UUID uuid, String name, int level, long experience, int attributePoints, double mana, String bloodline, Map<AttributeType, Integer> values) {
        this.uuid = uuid; this.lastName = name; this.level = Math.max(1, level); this.experience = Math.max(0, experience);
        this.attributePoints = Math.max(0, attributePoints); this.mana = Math.max(0, mana); this.bloodline = bloodline == null ? "NONE" : bloodline;
        for (AttributeType type : AttributeType.values()) attributes.put(type, values.getOrDefault(type, 0));
    }
    public static PlayerProfile fresh(UUID uuid, String name, int startingLevel, long startingXp, int startingPoints, double startingMana, String bloodline) {
        return new PlayerProfile(uuid, name, startingLevel, startingXp, startingPoints, startingMana, bloodline, Map.of());
    }
    public UUID uuid() { return uuid; }
    public String lastName() { return lastName; }
    public void lastName(String name) { this.lastName = name; }
    public int level() { return level; }
    public long experience() { return experience; }
    public int attributePoints() { return attributePoints; }
    public double mana() { return mana; }
    public void mana(double value) { mana = Math.max(0, value); }
    public String bloodline() { return bloodline; }
    public void bloodline(String value) { bloodline = value; }
    public int attribute(AttributeType type) { return attributes.getOrDefault(type, 0); }
    public Map<AttributeType, Integer> attributes() { return Map.copyOf(attributes); }
    public void addExperience(long amount, int pointsPerLevel, long xpBase, double growth) {
        experience += Math.max(0, amount);
        while (experience >= xpForNextLevel(level, xpBase, growth)) {
            experience -= xpForNextLevel(level, xpBase, growth); level++; attributePoints += pointsPerLevel;
        }
    }
    public boolean spendPoint(AttributeType type) {
        if (attributePoints <= 0) return false;
        attributePoints--; attributes.put(type, attribute(type) + 1); return true;
    }
    public static long xpForNextLevel(int level, long base, double growth) { return Math.max(1, Math.round(base * Math.pow(growth, Math.max(0, level - 1)))); }
}
