package com.orangemc.orangerpgcore;

import com.orangemc.orangerpgcore.command.RPGCommand;
import com.orangemc.orangerpgcore.api.OrangeRPGAPI;
import com.orangemc.orangerpgcore.data.ProfileStore;
import com.orangemc.orangerpgcore.listener.PlayerListener;
import com.orangemc.orangerpgcore.model.PlayerProfile;
import com.orangemc.orangerpgcore.service.ProfileManager;
import com.orangemc.orangerpgcore.service.StatService;
import com.orangemc.orangerpgcore.ui.RPGMenu;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class OrangeRPGCore extends JavaPlugin {
    private ProfileStore store; private ProfileManager profiles; private StatService stats; private OrangeRPGAPI api;
    @Override public void onEnable(){
        saveDefaultConfig();
        try{store=new ProfileStore(this);store.open();}catch(Exception ex){getLogger().severe("Could not initialize SQLite: "+ex.getMessage());getServer().getPluginManager().disablePlugin(this);return;}
        profiles=new ProfileManager(this,store);stats=new StatService(this);api=new OrangeRPGAPI(profiles,stats);RPGMenu menu=new RPGMenu(this,profiles,stats);
        getServer().getPluginManager().registerEvents(new PlayerListener(this,profiles,stats),this);getServer().getPluginManager().registerEvents(menu,this);
        RPGCommand command=new RPGCommand(this,profiles,stats,menu);getCommand("rpg").setExecutor(command);getCommand("rpg").setTabCompleter(command);
        for(Player player:Bukkit.getOnlinePlayers()){profiles.load(player);PlayerProfile p=profiles.get(player);if(p!=null)stats.applyPlayerStats(player,p);}
        long interval=Math.max(60,getConfig().getLong("settings.autosave-seconds",300))*20L;
        Bukkit.getScheduler().runTaskTimer(this,profiles::saveAll,interval,interval);
        Bukkit.getScheduler().runTaskTimer(this,()->{for(Player player:Bukkit.getOnlinePlayers()){PlayerProfile p=profiles.get(player);if(p==null)continue;boolean inCombat=player.getNoDamageTicks()>0;if(!inCombat||getConfig().getBoolean("settings.mana.combat-regen-enabled",false)){double regen=getConfig().getDouble("settings.mana.base-regen-per-second",4.0)/2.0;p.mana(Math.min(stats.maxMana(p),p.mana()+regen));}}},10L,10L);
        getLogger().info("OrangeRPGCore v1.0.0 enabled. Loaded profiles: "+profilesCount());
    }
    /** Public integration API for companion OrangeMC RPG plugins. */
    public OrangeRPGAPI getApi(){return api;}
    private int profilesCount(){return Bukkit.getOnlinePlayers().size();}
    @Override public void onDisable(){if(profiles!=null)profiles.saveAll();if(store!=null)store.close();}
}
