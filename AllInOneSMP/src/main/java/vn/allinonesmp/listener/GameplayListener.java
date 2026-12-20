package vn.allinonesmp.listener;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import vn.allinonesmp.AllInOneSMP;

import java.util.*;

public class GameplayListener implements Listener {
    private final AllInOneSMP plugin;
    private final Set<Material> logs = EnumSet.of(
            Material.OAK_LOG, Material.SPRUCE_LOG, Material.BIRCH_LOG, Material.JUNGLE_LOG,
            Material.ACACIA_LOG, Material.DARK_OAK_LOG, Material.MANGROVE_LOG, Material.CHERRY_LOG
    );
    private final Set<Material> ores = EnumSet.of(
            Material.COAL_ORE, Material.DEEPSLATE_COAL_ORE,
            Material.IRON_ORE, Material.DEEPSLATE_IRON_ORE,
            Material.COPPER_ORE, Material.DEEPSLATE_COPPER_ORE,
            Material.GOLD_ORE, Material.DEEPSLATE_GOLD_ORE,
            Material.DIAMOND_ORE, Material.DEEPSLATE_DIAMOND_ORE,
            Material.EMERALD_ORE, Material.DEEPSLATE_EMERALD_ORE,
            Material.LAPIS_ORE, Material.DEEPSLATE_LAPIS_ORE,
            Material.REDSTONE_ORE, Material.DEEPSLATE_REDSTONE_ORE,
            Material.NETHER_GOLD_ORE, Material.NETHER_QUARTZ_ORE
    );

    public GameplayListener(AllInOneSMP plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent e) {
        Player p = e.getPlayer();
        if (!p.isSneaking()) return;
        Block start = e.getBlock();
        Material type = start.getType();
        ItemStack tool = p.getInventory().getItemInMainHand();

        boolean isLog = plugin.getConfig().getBoolean("tree-capitator", true) && logs.contains(type) && tool.getType().name().endsWith("_AXE");
        boolean isOre = plugin.getConfig().getBoolean("vein-miner", true) && ores.contains(type) && tool.getType().name().endsWith("_PICKAXE");
        if (!isLog && !isOre) return;

        int maxBlocks = isLog ? 64 : 24;
        Queue<Block> queue = new LinkedList<>();
        Set<Block> visited = new HashSet<>();
        queue.add(start);
        visited.add(start);

        int broken = 0;
        while (!queue.isEmpty() && broken < maxBlocks) {
            Block curr = queue.poll();
            if (!curr.equals(start)) {
                if (!plugin.getClaimManager().canBuild(p.getUniqueId(), curr.getChunk()) && !p.hasPermission("allinonesmp.admin")) {
                    continue;
                }
                curr.breakNaturally(tool);
                broken++;
            }
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) continue;
                        Block nb = curr.getRelative(dx, dy, dz);
                        if (!visited.contains(nb) && nb.getType() == type) {
                            visited.add(nb);
                            queue.add(nb);
                        }
                    }
                }
            }
        }
    }
}
