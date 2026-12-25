# OrangeRPGCore v1.0.1

Foundation plugin for the OrangeMC RPG Survival ecosystem.

## Requirements
- Paper 1.21.5
- Java 21

## Build
Install Maven and run from this directory:

```bash
mvn clean package
```

The shaded plugin JAR will be generated at `target/OrangeRPGCore-1.0.0.jar`.

## Install
1. Build the project.
2. Stop the Paper server.
3. Copy `target/OrangeRPGCore-1.0.0.jar` into `plugins/`.
4. Start the server and check the console for `OrangeRPGCore v1.0.0 enabled`.
5. Edit `plugins/OrangeRPGCore/config.yml` and restart to apply configuration changes.

## Commands
- `/rpg` - open RPG overview menu
- `/rpg profile` or `/rpg stats` - view profile and attributes
- `/rpg allocate <STR|DEF|INT|VIT|AGI|LUCK>` - spend one attribute point
- `/rpg skills` - view module status
- `/rpg admin givexp <player> <amount>` - grant RPG XP (admin)

## Permissions
- `orangerpg.use` - basic RPG access (default true)
- `orangerpg.admin` - admin XP command (default op)

## Included in this foundation build
- SQLite-backed profiles
- RPG levels, XP and attribute points
- Six attributes
- Mana pool and regeneration
- Configurable PvE/PvP damage multipliers
- STR damage bonus, DEF mitigation for player-vs-player, LUCK critical hits
- VIT health and AGI movement bonuses
- RPG profile GUI
- Autosave and quit save

## Planned integrations
Bloodlines, ability casting, boss rewards, relics, runes, weapon awakening, dungeons and leaderboards will be implemented as subsequent modules against the core profile/API. This first build deliberately provides the foundation rather than pretending those modules already exist.

## Important test notes
This is an initial development build. Test on a staging copy before production. Existing plugins that modify damage, health, movement speed, or combat attributes may interact with these systems. Back up the world and player data before installing on a live server.


## Integration API (v1.0.1 source update)

Companion plugins can obtain the API from the enabled core plugin:

```java
OrangeRPGCore core = (OrangeRPGCore) Bukkit.getPluginManager().getPlugin("OrangeRPGCore");
OrangeRPGAPI api = core.getApi();
PlayerProfile profile = api.getProfile(player);
double maxMana = api.getMaxMana(player);
boolean paid = api.consumeMana(player, 25.0);
```

The API exposes loaded profiles, max mana, mana spending/refilling, and profile saving.
Build this updated core first, then compile OrangeBloodline against the resulting core JAR.
