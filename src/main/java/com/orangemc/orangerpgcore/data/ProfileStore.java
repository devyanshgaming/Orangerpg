package com.orangemc.orangerpgcore.data;

import com.orangemc.orangerpgcore.model.AttributeType;
import com.orangemc.orangerpgcore.model.PlayerProfile;
import java.io.File;
import java.sql.*;
import java.util.EnumMap;
import java.util.UUID;
import org.bukkit.plugin.java.JavaPlugin;

public final class ProfileStore {
    private final JavaPlugin plugin;
    private Connection connection;
    public ProfileStore(JavaPlugin plugin) { this.plugin = plugin; }
    public void open() throws SQLException {
        File file = new File(plugin.getDataFolder(), "profiles.db");
        connection = DriverManager.getConnection("jdbc:sqlite:" + file.getAbsolutePath());
        try (Statement st = connection.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS profiles (uuid TEXT PRIMARY KEY, name TEXT, level INTEGER, xp INTEGER, points INTEGER, mana REAL, bloodline TEXT, str INTEGER, def INTEGER, int_stat INTEGER, vit INTEGER, agi INTEGER, luck INTEGER)");
        }
    }
    public PlayerProfile load(UUID uuid, String name, int startLevel, long startXp, int startPoints, double startMana, String bloodline) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("SELECT * FROM profiles WHERE uuid=?")) {
            ps.setString(1, uuid.toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return PlayerProfile.fresh(uuid, name, startLevel, startXp, startPoints, startMana, bloodline);
                EnumMap<AttributeType,Integer> values = new EnumMap<>(AttributeType.class);
                values.put(AttributeType.STR, rs.getInt("str")); values.put(AttributeType.DEF, rs.getInt("def"));
                values.put(AttributeType.INT, rs.getInt("int_stat")); values.put(AttributeType.VIT, rs.getInt("vit"));
                values.put(AttributeType.AGI, rs.getInt("agi")); values.put(AttributeType.LUCK, rs.getInt("luck"));
                return new PlayerProfile(uuid, name, rs.getInt("level"), rs.getLong("xp"), rs.getInt("points"), rs.getDouble("mana"), rs.getString("bloodline"), values);
            }
        }
    }
    public void save(PlayerProfile p) throws SQLException {
        String sql = "INSERT INTO profiles VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?) ON CONFLICT(uuid) DO UPDATE SET name=excluded.name,level=excluded.level,xp=excluded.xp,points=excluded.points,mana=excluded.mana,bloodline=excluded.bloodline,str=excluded.str,def=excluded.def,int_stat=excluded.int_stat,vit=excluded.vit,agi=excluded.agi,luck=excluded.luck";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1,p.uuid().toString()); ps.setString(2,p.lastName()); ps.setInt(3,p.level()); ps.setLong(4,p.experience()); ps.setInt(5,p.attributePoints()); ps.setDouble(6,p.mana()); ps.setString(7,p.bloodline());
            ps.setInt(8,p.attribute(AttributeType.STR)); ps.setInt(9,p.attribute(AttributeType.DEF)); ps.setInt(10,p.attribute(AttributeType.INT)); ps.setInt(11,p.attribute(AttributeType.VIT)); ps.setInt(12,p.attribute(AttributeType.AGI)); ps.setInt(13,p.attribute(AttributeType.LUCK)); ps.executeUpdate();
        }
    }
    public void close() { try { if (connection != null) connection.close(); } catch (SQLException ex) { plugin.getLogger().warning("Could not close RPG database: " + ex.getMessage()); } }
}
