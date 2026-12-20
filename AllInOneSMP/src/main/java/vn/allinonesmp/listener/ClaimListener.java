package vn.allinonesmp.listener;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import vn.allinonesmp.AllInOneSMP;
import vn.allinonesmp.manager.ClaimManager;
import vn.allinonesmp.util.Text;

@SuppressWarnings("deprecation")
public class ClaimListener implements Listener {
    private final AllInOneSMP plugin;

    public ClaimListener(AllInOneSMP plugin) {
        this.plugin = plugin;
    }

    private boolean isInSpawnProtection(Location loc) {
        Location spawn = plugin.getDataManager().getSpawn();
        if (spawn == null || loc == null || spawn.getWorld() == null || loc.getWorld() == null) return false;
        if (!spawn.getWorld().equals(loc.getWorld())) return false;
        int r = plugin.getConfig().getInt("spawn-protection-radius", 32);
        return Math.abs(loc.getBlockX() - spawn.getBlockX()) <= r
                && Math.abs(loc.getBlockZ() - spawn.getBlockZ()) <= r;
    }

    private boolean deny(Player p, Location loc) {
        if (p.hasPermission("allinonesmp.admin")) return false;
        if (isInSpawnProtection(loc)) {
            p.sendMessage(plugin.prefix() + Text.color("&cKhu vuc Spawn duoc bao ve!"));
            return true;
        }
        Chunk c = loc.getChunk();
        if (!plugin.getClaimManager().canBuild(p.getUniqueId(), c)) {
            ClaimManager.ClaimData d = plugin.getClaimManager().getClaim(c);
            String owner = d != null ? plugin.getDataManager().getPlayerName(d.owner) : "nguoi khac";
            p.sendMessage(plugin.prefix() + Text.color("&cDat nay thuoc ve &e" + owner + "&c!"));
            return true;
        }
        return false;
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e) {
        if (deny(e.getPlayer(), e.getBlock().getLocation())) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent e) {
        if (deny(e.getPlayer(), e.getBlock().getLocation())) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getClickedBlock() == null) return;
        if (e.getClickedBlock().getType().isInteractable()) {
            if (deny(e.getPlayer(), e.getClickedBlock().getLocation())) {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onPvp(EntityDamageByEntityEvent e) {
        if (e.getEntity() instanceof Player victim && e.getDamager() instanceof Player attacker) {
            if (plugin.getConfig().getBoolean("spawn-disable-pvp", true)) {
                if (isInSpawnProtection(victim.getLocation()) || isInSpawnProtection(attacker.getLocation())) {
                    e.setCancelled(true);
                    attacker.sendMessage(plugin.prefix() + Text.color("&cKhong the PvP trong khu vuc Spawn!"));
                }
            }
        }
    }

    @EventHandler
    public void onChunkChange(PlayerMoveEvent e) {
        if (e.getTo() == null) return;
        Chunk from = e.getFrom().getChunk();
        Chunk to = e.getTo().getChunk();
        if (from.getX() == to.getX() && from.getZ() == to.getZ() && from.getWorld().equals(to.getWorld())) return;

        ClaimManager.ClaimData fromClaim = plugin.getClaimManager().getClaim(from);
        ClaimManager.ClaimData toClaim = plugin.getClaimManager().getClaim(to);

        String oldOwner = fromClaim != null ? fromClaim.owner.toString() : "";
        String newOwner = toClaim != null ? toClaim.owner.toString() : "";
        if (oldOwner.equals(newOwner)) return;

        Player p = e.getPlayer();
        if (toClaim != null) {
            String name = plugin.getDataManager().getPlayerName(toClaim.owner);
            p.spigot().sendMessage(ChatMessageType.ACTION_BAR,
                    new TextComponent(Text.color("&eBan dang vao dat cua &a" + name)));
        } else {
            p.spigot().sendMessage(ChatMessageType.ACTION_BAR,
                    new TextComponent(Text.color("&7Vung dat tu do (Wilderness)")));
        }
    }
}
