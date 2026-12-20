package vn.allinonesmp.listener;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import vn.allinonesmp.AllInOneSMP;
import vn.allinonesmp.util.Text;

@SuppressWarnings("deprecation")
public class PlayerListener implements Listener {
    private final AllInOneSMP plugin;

    public PlayerListener(AllInOneSMP plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        boolean firstJoin = !plugin.getDataManager().hasJoinedBefore(p.getUniqueId());
        plugin.getDataManager().setPlayerName(p.getUniqueId(), p.getName());

        if (firstJoin) {
            plugin.getDataManager().markJoined(p.getUniqueId(), p.getName());
            // Ensure starting balance is created
            plugin.getEconomyManager().getBalance(p.getUniqueId());
            if (plugin.getConfig().getBoolean("starter-kit", true)) {
                p.getInventory().addItem(
                        new ItemStack(Material.STONE_SWORD),
                        new ItemStack(Material.STONE_PICKAXE),
                        new ItemStack(Material.STONE_AXE),
                        new ItemStack(Material.BREAD, 16),
                        new ItemStack(Material.OAK_LOG, 16),
                        new ItemStack(Material.WHITE_BED),
                        new ItemStack(Material.TORCH, 16)
                );
                p.sendMessage(plugin.prefix() + Text.color("&aBan da nhan bo do tan thu! Go &e/shop&a, &e/rtp&a, &e/sethome &ade bat dau."));
            }
            Location spawn = plugin.getDataManager().getSpawn();
            if (spawn != null) p.teleport(spawn);
            String serverName = Text.color(plugin.getConfig().getString("server-name", "&a&lVIETNAM SMP"));
            String msg = plugin.getConfig().getString("first-join-message", "&e&lCHAO MUNG! &f{player} &7lan dau den voi {server}&7!")
                    .replace("{player}", p.getName())
                    .replace("{server}", serverName);
            e.setJoinMessage(Text.color(msg));
        } else {
            String msg = plugin.getConfig().getString("join-message", "&a+ &f{player} &7da tham gia server!")
                    .replace("{player}", p.getName());
            e.setJoinMessage(Text.color(msg));
        }
        plugin.getUiManager().updateScoreboard(p);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Player p = e.getPlayer();
        plugin.getTeleportManager().cancelPending(p, false);
        String msg = plugin.getConfig().getString("quit-message", "&c- &f{player} &7da roi server!")
                .replace("{player}", p.getName());
        e.setQuitMessage(Text.color(msg));
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        Player p = e.getEntity();
        Location loc = p.getLocation();
        plugin.getTeleportManager().setLastLocation(p, loc);
        plugin.getDataManager().addDeath(p.getUniqueId());
        if (p.getKiller() != null) {
            plugin.getDataManager().addKill(p.getKiller().getUniqueId());
        }
        if (plugin.getConfig().getBoolean("death-coords-message", true)) {
            p.sendMessage(plugin.prefix() + Text.color(String.format(
                    "&cBan da chet tai &eX:%d Y:%d Z:%d &7(%s)&c! Go &e/back &cde quay lai.",
                    loc.getBlockX(), loc.getBlockY(), loc.getBlockZ(),
                    loc.getWorld() != null ? loc.getWorld().getName() : "world"
            )));
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent e) {
        Location spawn = plugin.getDataManager().getSpawn();
        if (!e.isBedSpawn() && !e.isAnchorSpawn() && spawn != null) {
            e.setRespawnLocation(spawn);
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        Location from = e.getFrom();
        Location to = e.getTo();
        if (to == null) return;
        if (from.getBlockX() != to.getBlockX() || from.getBlockY() != to.getBlockY() || from.getBlockZ() != to.getBlockZ()) {
            plugin.getTeleportManager().cancelPending(e.getPlayer(), true);
        }
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent e) {
        if (!plugin.getConfig().getBoolean("chat-format-enabled", true)) return;
        Player p = e.getPlayer();
        String fmt = p.hasPermission("allinonesmp.admin")
                ? plugin.getConfig().getString("chat-format-admin", "&7[&cAdmin&7] &c{player}&8: &e{message}")
                : plugin.getConfig().getString("chat-format-player", "&7[&aMember&7] &f{player}&8: &f{message}");
        fmt = fmt.replace("{player}", "%1$s").replace("{message}", "%2$s");
        e.setFormat(Text.color(fmt));
    }
}
