package vn.allinonesmp.manager;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import vn.allinonesmp.AllInOneSMP;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class DataManager {
    private final AllInOneSMP plugin;
    private final File file;
    private FileConfiguration cfg;

    public DataManager(AllInOneSMP plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "data.yml");
        load();
    }

    public void load() {
        if (!file.exists()) {
            file.getParentFile().mkdirs();
            try {
                file.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().warning("Khong the tao data.yml: " + e.getMessage());
            }
        }
        this.cfg = YamlConfiguration.loadConfiguration(file);
    }

    public void save() {
        try {
            cfg.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("Khong the luu data.yml: " + e.getMessage());
        }
    }

    public FileConfiguration getConfig() {
        return cfg;
    }

    // Spawn
    public void setSpawn(Location loc) {
        saveLocation("spawn", loc);
        save();
    }

    public Location getSpawn() {
        Location loc = loadLocation("spawn");
        if (loc != null) return loc;
        World w = Bukkit.getWorlds().isEmpty() ? null : Bukkit.getWorlds().get(0);
        return w != null ? w.getSpawnLocation() : null;
    }

    // Player Name Cache
    public void setPlayerName(UUID uuid, String name) {
        cfg.set("players." + uuid + ".name", name);
    }

    public String getPlayerName(UUID uuid) {
        return cfg.getString("players." + uuid + ".name", uuid.toString().substring(0, 8));
    }

    // First join
    public boolean hasJoinedBefore(UUID uuid) {
        return cfg.contains("players." + uuid + ".joined");
    }

    public void markJoined(UUID uuid, String name) {
        cfg.set("players." + uuid + ".joined", true);
        cfg.set("players." + uuid + ".name", name);
        save();
    }

    // Homes
    public void setHome(UUID uuid, String name, Location loc) {
        saveLocation("players." + uuid + ".homes." + name.toLowerCase(), loc);
        save();
    }

    public Location getHome(UUID uuid, String name) {
        return loadLocation("players." + uuid + ".homes." + name.toLowerCase());
    }

    public boolean deleteHome(UUID uuid, String name) {
        String path = "players." + uuid + ".homes." + name.toLowerCase();
        if (!cfg.contains(path)) return false;
        cfg.set(path, null);
        save();
        return true;
    }

    public Set<String> getHomes(UUID uuid) {
        ConfigurationSection sec = cfg.getConfigurationSection("players." + uuid + ".homes");
        if (sec == null) return Collections.emptySet();
        return sec.getKeys(false);
    }

    // Balance
    public double getBalance(UUID uuid) {
        String path = "players." + uuid + ".balance";
        if (!cfg.contains(path)) {
            double start = plugin.getConfig().getDouble("starting-balance", 500.0);
            cfg.set(path, start);
            return start;
        }
        return cfg.getDouble(path);
    }

    public void setBalance(UUID uuid, double amount) {
        cfg.set("players." + uuid + ".balance", Math.max(0.0, amount));
    }

    public Map<UUID, Double> getAllBalances() {
        Map<UUID, Double> map = new HashMap<>();
        ConfigurationSection sec = cfg.getConfigurationSection("players");
        if (sec == null) return map;
        for (String key : sec.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                double bal = sec.getDouble(key + ".balance", plugin.getConfig().getDouble("starting-balance", 500.0));
                map.put(uuid, bal);
            } catch (IllegalArgumentException ignored) {}
        }
        return map;
    }

    // Stats
    public int getKills(UUID uuid) { return cfg.getInt("players." + uuid + ".kills", 0); }
    public int getDeaths(UUID uuid) { return cfg.getInt("players." + uuid + ".deaths", 0); }
    public void addKill(UUID uuid) { cfg.set("players." + uuid + ".kills", getKills(uuid) + 1); }
    public void addDeath(UUID uuid) { cfg.set("players." + uuid + ".deaths", getDeaths(uuid) + 1); }

    // Location serialization
    private void saveLocation(String path, Location loc) {
        if (loc == null || loc.getWorld() == null) return;
        cfg.set(path + ".world", loc.getWorld().getName());
        cfg.set(path + ".x", loc.getX());
        cfg.set(path + ".y", loc.getY());
        cfg.set(path + ".z", loc.getZ());
        cfg.set(path + ".yaw", (double) loc.getYaw());
        cfg.set(path + ".pitch", (double) loc.getPitch());
    }

    private Location loadLocation(String path) {
        String worldName = cfg.getString(path + ".world");
        if (worldName == null) return null;
        World w = Bukkit.getWorld(worldName);
        if (w == null) return null;
        double x = cfg.getDouble(path + ".x");
        double y = cfg.getDouble(path + ".y");
        double z = cfg.getDouble(path + ".z");
        float yaw = (float) cfg.getDouble(path + ".yaw");
        float pitch = (float) cfg.getDouble(path + ".pitch");
        return new Location(w, x, y, z, yaw, pitch);
    }
}
