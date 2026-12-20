package vn.allinonesmp.manager;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import vn.allinonesmp.AllInOneSMP;
import vn.allinonesmp.util.Text;

import java.util.*;

public class TeleportManager {
    private final AllInOneSMP plugin;
    private final Map<UUID, Location> lastLocations = new HashMap<>();
    private final Map<UUID, TpaRequest> tpaRequests = new HashMap<>();
    private final Map<UUID, BukkitTask> pendingTeleports = new HashMap<>();
    private final Map<UUID, Long> rtpCooldowns = new HashMap<>();
    private final Random random = new Random();

    public record TpaRequest(UUID sender, boolean here, long timestamp) {}

    public TeleportManager(AllInOneSMP plugin) {
        this.plugin = plugin;
    }

    public void setLastLocation(Player player, Location loc) {
        lastLocations.put(player.getUniqueId(), loc.clone());
    }

    public Location getLastLocation(Player player) {
        return lastLocations.get(player.getUniqueId());
    }

    public void sendTpaRequest(Player sender, Player target, boolean here) {
        tpaRequests.put(target.getUniqueId(), new TpaRequest(sender.getUniqueId(), here, System.currentTimeMillis()));
    }

    public TpaRequest getTpaRequest(Player target) {
        TpaRequest req = tpaRequests.get(target.getUniqueId());
        if (req == null) return null;
        if (System.currentTimeMillis() - req.timestamp() > 60_000L) {
            tpaRequests.remove(target.getUniqueId());
            return null;
        }
        return req;
    }

    public void clearTpaRequest(Player target) {
        tpaRequests.remove(target.getUniqueId());
    }

    public void cancelPending(Player player, boolean notify) {
        BukkitTask task = pendingTeleports.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
            if (notify) {
                player.sendMessage(plugin.prefix() + Text.color("&cDa huy dich chuyen vi ban di chuyen!"));
            }
        }
    }

    public void teleportWithDelay(Player player, Location target, String label) {
        cancelPending(player, false);
        int delay = plugin.getConfig().getInt("teleport-delay-seconds", 3);
        if (delay <= 0 || player.hasPermission("allinonesmp.admin")) {
            setLastLocation(player, player.getLocation());
            player.teleport(target);
            player.sendMessage(plugin.prefix() + Text.color("&aDa dich chuyen den &e" + label + "&a!"));
            return;
        }
        player.sendMessage(plugin.prefix() + Text.color("&7Dang dich chuyen den &e" + label + " &7trong &a" + delay + "s&7... Dung di chuyen!"));
        BukkitTask task = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            pendingTeleports.remove(player.getUniqueId());
            if (!player.isOnline()) return;
            setLastLocation(player, player.getLocation());
            player.teleport(target);
            player.sendMessage(plugin.prefix() + Text.color("&aDa dich chuyen den &e" + label + "&a!"));
        }, delay * 20L);
        pendingTeleports.put(player.getUniqueId(), task);
    }

    public long getRtpCooldownLeft(Player player) {
        if (player.hasPermission("allinonesmp.admin")) return 0;
        long cdMs = plugin.getConfig().getInt("rtp-cooldown-seconds", 60) * 1000L;
        long last = rtpCooldowns.getOrDefault(player.getUniqueId(), 0L);
        long left = cdMs - (System.currentTimeMillis() - last);
        return Math.max(0, (left + 999) / 1000);
    }

    public Location findSafeRtpLocation(World world) {
        int maxR = plugin.getConfig().getInt("rtp-max-radius", 2500);
        int minR = plugin.getConfig().getInt("rtp-min-radius", 200);
        for (int i = 0; i < 20; i++) {
            int dx = random.nextInt(maxR - minR + 1) + minR;
            int dz = random.nextInt(maxR - minR + 1) + minR;
            if (random.nextBoolean()) dx = -dx;
            if (random.nextBoolean()) dz = -dz;
            int x = world.getSpawnLocation().getBlockX() + dx;
            int z = world.getSpawnLocation().getBlockZ() + dz;
            Block highest = world.getHighestBlockAt(x, z);
            Material mat = highest.getType();
            if (mat.isSolid() && mat != Material.LAVA && mat != Material.WATER
                    && mat != Material.CACTUS && mat != Material.MAGMA_BLOCK
                    && mat != Material.FIRE && mat != Material.POWDER_SNOW) {
                return new Location(world, x + 0.5, highest.getY() + 1.0, z + 0.5);
            }
        }
        return null;
    }

    public void markRtpUsed(Player player) {
        rtpCooldowns.put(player.getUniqueId(), System.currentTimeMillis());
    }
}
