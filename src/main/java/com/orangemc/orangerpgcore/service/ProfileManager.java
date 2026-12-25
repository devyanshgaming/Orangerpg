package com.orangemc.orangerpgcore.service;

import com.orangemc.orangerpgcore.data.ProfileStore;
import com.orangemc.orangerpgcore.model.PlayerProfile;
import java.sql.SQLException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class ProfileManager {
    private final JavaPlugin plugin; private final ProfileStore store; private final Map<UUID,PlayerProfile> profiles = new ConcurrentHashMap<>();
    public ProfileManager(JavaPlugin plugin, ProfileStore store) { this.plugin=plugin; this.store=store; }
    public PlayerProfile get(Player player) { return profiles.get(player.getUniqueId()); }
    public void load(Player player) {
        try { PlayerProfile p=store.load(player.getUniqueId(),player.getName(),plugin.getConfig().getInt("settings.starting-level",1),plugin.getConfig().getLong("settings.starting-xp",0),plugin.getConfig().getInt("settings.starting-attribute-points",0),plugin.getConfig().getDouble("settings.mana.base-max",100),plugin.getConfig().getString("settings.bloodlines.default","NONE")); profiles.put(player.getUniqueId(),p); }
        catch(SQLException ex) { plugin.getLogger().severe("Failed to load profile for "+player.getName()+": "+ex.getMessage()); }
    }
    public void save(PlayerProfile p) { if(p==null)return; try { store.save(p); } catch(SQLException ex) { plugin.getLogger().severe("Failed to save profile "+p.uuid()+": "+ex.getMessage()); } }
    public void unload(Player player) { save(profiles.remove(player.getUniqueId())); }
    public void saveAll() { profiles.values().forEach(this::save); }
}
