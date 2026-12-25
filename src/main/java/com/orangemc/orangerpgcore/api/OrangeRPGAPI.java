package com.orangemc.orangerpgcore.api;

import com.orangemc.orangerpgcore.model.PlayerProfile;
import com.orangemc.orangerpgcore.service.ProfileManager;
import com.orangemc.orangerpgcore.service.StatService;
import org.bukkit.entity.Player;

/**
 * Public integration API for OrangeRPGCore companion plugins.
 * All methods are intended to be called on the server thread.
 */
public final class OrangeRPGAPI {
    private final ProfileManager profiles;
    private final StatService stats;

    public OrangeRPGAPI(ProfileManager profiles, StatService stats) {
        this.profiles = profiles;
        this.stats = stats;
    }

    /** Returns the loaded RPG profile, or null while it is unavailable. */
    public PlayerProfile getProfile(Player player) {
        return player == null ? null : profiles.get(player);
    }

    /** Returns the player's current maximum mana, or 0 if no profile is loaded. */
    public double getMaxMana(Player player) {
        PlayerProfile profile = getProfile(player);
        return profile == null ? 0.0 : stats.maxMana(profile);
    }

    /** Returns true and deducts mana only when the player has enough mana. */
    public boolean consumeMana(Player player, double amount) {
        if (amount < 0 || !Double.isFinite(amount)) return false;
        PlayerProfile profile = getProfile(player);
        if (profile == null || profile.mana() + 1.0E-9 < amount) return false;
        profile.mana(profile.mana() - amount);
        profiles.save(profile);
        return true;
    }

    /** Adds mana without exceeding the player's current maximum. */
    public boolean addMana(Player player, double amount) {
        if (amount < 0 || !Double.isFinite(amount)) return false;
        PlayerProfile profile = getProfile(player);
        if (profile == null) return false;
        profile.mana(Math.min(stats.maxMana(profile), profile.mana() + amount));
        profiles.save(profile);
        return true;
    }

    /** Saves a player's loaded profile. */
    public void saveProfile(Player player) {
        PlayerProfile profile = getProfile(player);
        if (profile != null) profiles.save(profile);
    }
}
