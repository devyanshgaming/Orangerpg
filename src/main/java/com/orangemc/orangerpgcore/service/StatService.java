package com.orangemc.orangerpgcore.service;

import com.orangemc.orangerpgcore.model.AttributeType;
import com.orangemc.orangerpgcore.model.PlayerProfile;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class StatService {
    private final JavaPlugin plugin;
    public StatService(JavaPlugin plugin) { this.plugin=plugin; }
    public double maxMana(PlayerProfile p) { return plugin.getConfig().getDouble("settings.mana.base-max",100)+p.attribute(AttributeType.INT)*plugin.getConfig().getDouble("settings.attributes.intelligence-per-point",5); }
    public double physicalDamageBonus(PlayerProfile p) { return p.attribute(AttributeType.STR)*plugin.getConfig().getDouble("settings.attributes.strength-damage-per-point",0.5); }
    public double defenseMultiplier(PlayerProfile p, boolean pvp) {
        double reduction=p.attribute(AttributeType.DEF)*plugin.getConfig().getDouble("settings.attributes.defense-reduction-per-point",0.01);
        reduction=Math.min(reduction,plugin.getConfig().getDouble("settings.attributes.defense-reduction-cap",0.40));
        return 1.0-reduction*(pvp?plugin.getConfig().getDouble("settings.balancing.pvp-defense-multiplier",0.75):plugin.getConfig().getDouble("settings.balancing.pve-defense-multiplier",1.0));
    }
    public void applyPlayerStats(Player player, PlayerProfile p) {
        AttributeInstance health=player.getAttribute(Attribute.MAX_HEALTH);
        if(health!=null) { double max=20.0+p.attribute(AttributeType.VIT)*plugin.getConfig().getDouble("settings.attributes.vitality-health-per-point",1.0); health.setBaseValue(Math.min(40.0,max)); if(player.getHealth()>health.getValue()) player.setHealth(health.getValue()); }
        AttributeInstance speed=player.getAttribute(Attribute.MOVEMENT_SPEED);
        if(speed!=null) { double bonus=Math.min(plugin.getConfig().getDouble("settings.attributes.agility-speed-cap",0.10),p.attribute(AttributeType.AGI)*plugin.getConfig().getDouble("settings.attributes.agility-speed-per-point",0.001)); speed.setBaseValue(0.1+bonus); }
        p.mana(Math.min(p.mana(),maxMana(p)));
    }
}
