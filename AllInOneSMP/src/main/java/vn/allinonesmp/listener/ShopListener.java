package vn.allinonesmp.listener;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import vn.allinonesmp.AllInOneSMP;
import vn.allinonesmp.manager.ShopManager;
import vn.allinonesmp.util.Text;

public class ShopListener implements Listener {
    private final AllInOneSMP plugin;

    public ShopListener(AllInOneSMP plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;
        String title = e.getView().getTitle();
        if (!title.equals(ShopManager.MAIN_TITLE) && !title.startsWith(ShopManager.CAT_PREFIX)) return;

        e.setCancelled(true);
        ItemStack clicked = e.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR) return;

        if (title.equals(ShopManager.MAIN_TITLE)) {
            switch (clicked.getType()) {
                case DIAMOND -> plugin.getShopManager().openCategory(p, "Khoang san");
                case WHEAT -> plugin.getShopManager().openCategory(p, "Nong san");
                case COOKED_BEEF -> plugin.getShopManager().openCategory(p, "Thuc an");
                case BRICKS -> plugin.getShopManager().openCategory(p, "Xay dung");
                case TOTEM_OF_UNDYING -> plugin.getShopManager().openCategory(p, "Vat pham hiem");
                default -> {}
            }
            return;
        }

        if (clicked.getType() == Material.ARROW) {
            plugin.getShopManager().openMainMenu(p);
            return;
        }

        String catName = title.substring(ShopManager.CAT_PREFIX.length());
        ShopManager.ShopItem si = plugin.getShopManager().findItem(catName, clicked.getType());
        if (si == null) return;

        ClickType ct = e.getClick();
        if (ct == ClickType.LEFT || ct == ClickType.SHIFT_LEFT) {
            int qty = (ct == ClickType.SHIFT_LEFT) ? 64 : 1;
            double total = si.buyPrice() * qty;
            if (!plugin.getEconomyManager().withdraw(p.getUniqueId(), total)) {
                p.sendMessage(plugin.prefix() + Text.color("&cBan khong du &e" + plugin.formatMoney(total) + "&c!"));
                p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
                return;
            }
            var leftover = p.getInventory().addItem(new ItemStack(si.material(), qty));
            for (ItemStack drop : leftover.values()) {
                p.getWorld().dropItemNaturally(p.getLocation(), drop);
            }
            p.sendMessage(plugin.prefix() + Text.color("&aDa mua &e" + qty + "x " + si.name() + " &avoi gia &f" + plugin.formatMoney(total) + "&a!"));
            p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1.2f);
        } else if (ct == ClickType.RIGHT || ct == ClickType.SHIFT_RIGHT) {
            int owned = countItems(p, si.material());
            if (owned <= 0) {
                p.sendMessage(plugin.prefix() + Text.color("&cBan khong co &e" + si.name() + " &cde ban!"));
                p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
                return;
            }
            int qty = (ct == ClickType.SHIFT_RIGHT) ? owned : 1;
            removeItems(p, si.material(), qty);
            double total = si.sellPrice() * qty;
            plugin.getEconomyManager().deposit(p.getUniqueId(), total);
            p.sendMessage(plugin.prefix() + Text.color("&aDa ban &e" + qty + "x " + si.name() + " &anhan duoc &f" + plugin.formatMoney(total) + "&a!"));
            p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.7f, 1.5f);
        }
    }

    private int countItems(Player p, Material mat) {
        int count = 0;
        for (ItemStack is : p.getInventory().getContents()) {
            if (is != null && is.getType() == mat) count += is.getAmount();
        }
        return count;
    }

    private void removeItems(Player p, Material mat, int amount) {
        int left = amount;
        ItemStack[] contents = p.getInventory().getContents();
        for (int i = 0; i < contents.length && left > 0; i++) {
            ItemStack is = contents[i];
            if (is != null && is.getType() == mat) {
                if (is.getAmount() <= left) {
                    left -= is.getAmount();
                    contents[i] = null;
                } else {
                    is.setAmount(is.getAmount() - left);
                    left = 0;
                }
            }
        }
        p.getInventory().setContents(contents);
    }
}
