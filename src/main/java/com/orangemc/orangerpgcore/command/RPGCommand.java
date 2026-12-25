package com.orangemc.orangerpgcore.command;

import com.orangemc.orangerpgcore.model.AttributeType;
import com.orangemc.orangerpgcore.model.PlayerProfile;
import com.orangemc.orangerpgcore.service.ProfileManager;
import com.orangemc.orangerpgcore.service.StatService;
import com.orangemc.orangerpgcore.ui.RPGMenu;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class RPGCommand implements CommandExecutor, TabCompleter {
    private final JavaPlugin plugin; private final ProfileManager profiles; private final StatService stats; private final RPGMenu menu;
    public RPGCommand(JavaPlugin plugin,ProfileManager profiles,StatService stats,RPGMenu menu){this.plugin=plugin;this.profiles=profiles;this.stats=stats;this.menu=menu;}
    private String msg(String s){return ChatColor.translateAlternateColorCodes('&',plugin.getConfig().getString("messages.prefix","&6&lOrangeRPG &8» &r")+s);}
    @Override public boolean onCommand(CommandSender sender,Command command,String label,String[] args){
        if(args.length==0){if(sender instanceof Player p){menu.open(p);}else sender.sendMessage("Use /rpg admin givexp <player> <amount>");return true;}
        String sub=args[0].toLowerCase();
        if(sub.equals("admin")){if(!sender.hasPermission("orangerpg.admin")){sender.sendMessage(msg("&cNo permission."));return true;}return admin(sender,args);}
        if(!(sender instanceof Player player)){sender.sendMessage("Players only.");return true;}
        PlayerProfile profile=profiles.get(player);if(profile==null){player.sendMessage(msg("&cYour profile is loading. Try again shortly."));return true;}
        switch(sub){
            case "profile","stats" -> {player.sendMessage(msg("&6Level: &e"+profile.level()+" &7| &6XP: &e"+profile.experience()+" &7| &6Mana: &b"+Math.round(profile.mana())+"/&b"+Math.round(stats.maxMana(profile))));for(AttributeType t:AttributeType.values())player.sendMessage(msg("&e"+t.name()+": &f"+profile.attribute(t)));player.sendMessage(msg("&7Unspent points: &e"+profile.attributePoints()));}
            case "skills" -> player.sendMessage(msg("&dBloodline abilities and skill trees will be provided by future RPG modules."));
            case "allocate" -> {if(args.length<2){player.sendMessage(msg("&cUsage: /rpg allocate <STR|DEF|INT|VIT|AGI|LUCK>"));return true;}AttributeType type=AttributeType.fromInput(args[1]);if(type==null){player.sendMessage(msg("&cUnknown attribute."));return true;}if(!profile.spendPoint(type)){player.sendMessage(msg("&cYou have no unspent attribute points."));return true;}stats.applyPlayerStats(player,profile);profiles.save(profile);player.sendMessage(msg("&aAdded 1 point to &e"+type.name()+"&a."));}
            case "top" -> player.sendMessage(msg("&eLeaderboard is planned for a later release."));
            default -> player.sendMessage(msg("&7Commands: &e/rpg, /rpg profile, /rpg stats, /rpg skills, /rpg allocate <stat>"));
        }return true;
    }
    private boolean admin(CommandSender sender,String[] args){if(args.length<2){sender.sendMessage(msg("&7/rpg admin givexp <player> <amount>"));return true;}if(args[1].equalsIgnoreCase("givexp")&&args.length>=4){Player target=Bukkit.getPlayerExact(args[2]);if(target==null){sender.sendMessage(msg("&cPlayer must be online."));return true;}try{long amount=Long.parseLong(args[3]);PlayerProfile p=profiles.get(target);if(p==null)return true;p.addExperience(amount,plugin.getConfig().getInt("settings.points-per-level",3),plugin.getConfig().getLong("settings.xp-base",100),plugin.getConfig().getDouble("settings.xp-growth",1.2));profiles.save(p);sender.sendMessage(msg("&aGranted "+amount+" RPG XP to "+target.getName()+"."));target.sendMessage(msg("&aYou received &e"+amount+" &aRPG XP."));}catch(NumberFormatException ex){sender.sendMessage(msg("&cInvalid amount."));}}else sender.sendMessage(msg("&7/rpg admin givexp <player> <amount>"));return true;}
    @Override public List<String> onTabComplete(CommandSender sender,Command command,String alias,String[] args){if(args.length==1)return List.of("profile","stats","skills","allocate","top","admin");if(args.length==2&&args[0].equalsIgnoreCase("allocate"))return List.of("STR","DEF","INT","VIT","AGI","LUCK");if(args.length==2&&args[0].equalsIgnoreCase("admin"))return List.of("givexp");if(args.length==3&&args[0].equalsIgnoreCase("admin"))return null;return new ArrayList<>();}
}
