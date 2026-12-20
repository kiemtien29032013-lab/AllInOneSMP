package vn.allinonesmp.manager;

import org.bukkit.Chunk;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import vn.allinonesmp.AllInOneSMP;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class ClaimManager {
    private final AllInOneSMP plugin;
    private final File file;
    private FileConfiguration cfg;
    private final Map<String, ClaimData> claims = new HashMap<>();

    public static class ClaimData {
        public final String key;
        public final UUID owner;
        public final Set<UUID> trusted = new HashSet<>();

        public ClaimData(String key, UUID owner) {
            this.key = key;
            this.owner = owner;
        }
    }

    public ClaimManager(AllInOneSMP plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "claims.yml");
        load();
    }

    public String chunkKey(Chunk chunk) {
        return chunk.getWorld().getName() + ":" + chunk.getX() + ":" + chunk.getZ();
    }

    public void load() {
        claims.clear();
        if (!file.exists()) {
            file.getParentFile().mkdirs();
            try {
                file.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().warning("Khong the tao claims.yml: " + e.getMessage());
            }
        }
        this.cfg = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection sec = cfg.getConfigurationSection("claims");
        if (sec == null) return;
        for (String key : sec.getKeys(false)) {
            String ownerStr = sec.getString(key + ".owner");
            if (ownerStr == null) continue;
            try {
                ClaimData data = new ClaimData(key, UUID.fromString(ownerStr));
                for (String t : sec.getStringList(key + ".trusted")) {
                    try { data.trusted.add(UUID.fromString(t)); } catch (IllegalArgumentException ignored) {}
                }
                claims.put(key, data);
            } catch (IllegalArgumentException ignored) {}
        }
    }

    public void save() {
        cfg.set("claims", null);
        for (ClaimData d : claims.values()) {
            cfg.set("claims." + d.key + ".owner", d.owner.toString());
            List<String> list = new ArrayList<>();
            for (UUID u : d.trusted) list.add(u.toString());
            cfg.set("claims." + d.key + ".trusted", list);
        }
        try {
            cfg.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("Khong the luu claims.yml: " + e.getMessage());
        }
    }

    public ClaimData getClaim(Chunk chunk) {
        return claims.get(chunkKey(chunk));
    }

    public boolean claimChunk(Chunk chunk, UUID owner) {
        String key = chunkKey(chunk);
        if (claims.containsKey(key)) return false;
        claims.put(key, new ClaimData(key, owner));
        save();
        return true;
    }

    public boolean unclaimChunk(Chunk chunk) {
        String key = chunkKey(chunk);
        if (claims.remove(key) == null) return false;
        save();
        return true;
    }

    public List<ClaimData> getClaimsByOwner(UUID owner) {
        List<ClaimData> out = new ArrayList<>();
        for (ClaimData d : claims.values()) {
            if (d.owner.equals(owner)) out.add(d);
        }
        return out;
    }

    public boolean canBuild(UUID player, Chunk chunk) {
        ClaimData d = getClaim(chunk);
        if (d == null) return true;
        return d.owner.equals(player) || d.trusted.contains(player);
    }

    public int trustAll(UUID owner, UUID target) {
        int count = 0;
        for (ClaimData d : claims.values()) {
            if (d.owner.equals(owner) && d.trusted.add(target)) count++;
        }
        save();
        return count;
    }

    public int untrustAll(UUID owner, UUID target) {
        int count = 0;
        for (ClaimData d : claims.values()) {
            if (d.owner.equals(owner) && d.trusted.remove(target)) count++;
        }
        save();
        return count;
    }
}
