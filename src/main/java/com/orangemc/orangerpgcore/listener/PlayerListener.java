package com.orangemc.orangerpgcore.listener;

import com.orangemc.orangerpgcore.model.AttributeType;
import com.orangemc.orangerpgcore.model.PlayerProfile;
import com.orangemc.orangerpgcore.service.ProfileManager;
import com.orangemc.orangerpgcore.service.StatService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

public final class PlayerListener implements Listener {
    private final JavaPlugin plugin; private final ProfileManager profiles; private final StatService stats;
    public PlayerListener(JavaPlugin plugin, ProfileManager profiles, StatService stats) { this.plugin=plugin; this.profiles=profiles; this.stats=stats; }
    @EventHandler public void onJoin(PlayerJoinEvent e) { profiles.load(e.getPlayer()); PlayerProfile p=profiles.get(e.getPlayer()); if(p!=null) stats.applyPlayerStats(e.getPlayer(),p); }
    @EventHandler public void onQuit(PlayerQuitEvent e) { profiles.unload(e.getPlayer()); }
    @EventHandler public void onIncomingDamage(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof Player victim)) return;
        if (e instanceof EntityDamageByEntityEvent byEntity && byEntity.getDamager() instanceof Player) return;
        PlayerProfile vp=profiles.get(victim);
        if(vp!=null) e.setDamage(e.getDamage()*stats.defenseMultiplier(vp,false));
    }
    @EventHandler public void onDamage(EntityDamageByEntityEvent e) {
        if(!(e.getDamager() instanceof Player attacker)) return;
        PlayerProfile ap=profiles.get(attacker); if(ap==null)return;
        boolean pvp=e.getEntity() instanceof Player;
        double bonus=stats.physicalDamageBonus(ap);
        double multiplier=plugin.getConfig().getDouble(pvp?"settings.balancing.pvp-damage-multiplier":"settings.balancing.pve-damage-multiplier",pvp?0.65:1.0);
        e.setDamage((e.getDamage()+bonus)*multiplier);
        if(e.getEntity() instanceof Player victim) { PlayerProfile vp=profiles.get(victim); if(vp!=null)e.setDamage(e.getDamage()*stats.defenseMultiplier(vp,true)); }
        int luck=ap.attribute(AttributeType.LUCK);
        double chance=Math.min(plugin.getConfig().getDouble("settings.attributes.luck-critical-cap",0.25),luck*plugin.getConfig().getDouble("settings.attributes.luck-critical-chance-per-point",0.002));
        if(Math.random()<chance) e.setDamage(e.getDamage()*plugin.getConfig().getDouble("settings.attributes.luck-critical-multiplier",1.5));
    }
}
