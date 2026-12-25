package com.orangemc.orangerpgcore.ui;

import com.orangemc.orangerpgcore.model.AttributeType;
import com.orangemc.orangerpgcore.model.PlayerProfile;
import com.orangemc.orangerpgcore.service.ProfileManager;
import com.orangemc.orangerpgcore.service.StatService;
import java.util.Arrays;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.plugin.java.JavaPlugin;

public final class RPGMenu implements Listener {
    private final JavaPlugin plugin; private final ProfileManager profiles; private final StatService stats;
    public RPGMenu(JavaPlugin plugin, ProfileManager profiles, StatService stats) { this.plugin=plugin; this.profiles=profiles; this.stats=stats; }
    public void open(Player player) {
        PlayerProfile p=profiles.get(player); if(p==null){player.sendMessage(color("&cYour RPG profile is still loading."));return;}
        Inventory inv=Bukkit.createInventory(null,27,color("&6&lOrangeMC RPG"));
        inv.setItem(4,item(Material.NETHER_STAR,"&6&lRPG Profile", "&7Level: &e"+p.level(),"&7XP: &e"+p.experience()+"&7 / &e"+PlayerProfile.xpForNextLevel(p.level(),plugin.getConfig().getLong("settings.xp-base",100),plugin.getConfig().getDouble("settings.xp-growth",1.2)),"&7Bloodline: &d"+p.bloodline()));
        inv.setItem(10,item(Material.DIAMOND_SWORD,"&c&lAttributes", "&7STR: &f"+p.attribute(AttributeType.STR),"&7DEF: &f"+p.attribute(AttributeType.DEF),"&7INT: &f"+p.attribute(AttributeType.INT),"&7VIT: &f"+p.attribute(AttributeType.VIT),"&7AGI: &f"+p.attribute(AttributeType.AGI),"&7LUCK: &f"+p.attribute(AttributeType.LUCK),"&eUnspent points: "+p.attributePoints(),"&8Use /rpg allocate <stat>"));
        inv.setItem(13,item(Material.BLAZE_POWDER,"&b&lMana", "&7Current: &b"+Math.round(p.mana())+" / "+Math.round(stats.maxMana(p)),"&7Regeneration: &f"+plugin.getConfig().getDouble("settings.mana.base-regen-per-second",4.0)+" per second"));
        inv.setItem(16,item(Material.ENCHANTED_BOOK,"&d&lBloodline", "&7Current: &f"+p.bloodline(),"&8Bloodline selection arrives with OrangeBloodline."));
        inv.setItem(22,item(Material.BOOK,"&e&lProgression", "&7Attribute points: &e"+p.attributePoints(),"&8Earn RPG XP to level up."));
        player.openInventory(inv);
    }
    private ItemStack item(Material material,String name,String... lore){ItemStack stack=new ItemStack(material);ItemMeta meta=stack.getItemMeta();meta.setDisplayName(color(name));meta.setLore(Arrays.stream(lore).map(RPGMenu::color).toList());stack.setItemMeta(meta);return stack;}
    private static String color(String s){return ChatColor.translateAlternateColorCodes('&',s);}
    @EventHandler public void onClick(InventoryClickEvent e){if(e.getView().getTitle().equals(color("&6&lOrangeMC RPG")))e.setCancelled(true);}
}
