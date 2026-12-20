package vn.allinonesmp.manager;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import vn.allinonesmp.AllInOneSMP;
import vn.allinonesmp.util.Text;

import java.util.*;

public class ShopManager {
    private final AllInOneSMP plugin;

    public static final String MAIN_TITLE = Text.color("&8&lCUA HANG SMP");
    public static final String CAT_PREFIX = Text.color("&8Shop: &a");

    public record ShopItem(Material material, String name, double buyPrice, double sellPrice) {}

    private final Map<String, List<ShopItem>> categories = new LinkedHashMap<>();

    public ShopManager(AllInOneSMP plugin) {
        this.plugin = plugin;
        loadDefaults();
    }

    private void loadDefaults() {
        categories.put("Khoang san", List.of(
                new ShopItem(Material.COAL, "Than", 10, 4),
                new ShopItem(Material.IRON_INGOT, "Sat", 25, 10),
                new ShopItem(Material.COPPER_INGOT, "Dong", 15, 6),
                new ShopItem(Material.GOLD_INGOT, "Vang", 45, 18),
                new ShopItem(Material.REDSTONE, "Da do", 12, 5),
                new ShopItem(Material.LAPIS_LAZULI, "Lapis", 14, 6),
                new ShopItem(Material.DIAMOND, "Kim cuong", 250, 100),
                new ShopItem(Material.EMERALD, "Ngoc luc bao", 180, 75),
                new ShopItem(Material.NETHERITE_INGOT, "Netherite", 1500, 600)
        ));
        categories.put("Nong san", List.of(
                new ShopItem(Material.WHEAT, "Lua mi", 6, 2),
                new ShopItem(Material.CARROT, "Ca rot", 6, 2),
                new ShopItem(Material.POTATO, "Khoai tay", 6, 2),
                new ShopItem(Material.SUGAR_CANE, "Mia", 8, 3),
                new ShopItem(Material.PUMPKIN, "Bi ngo", 12, 5),
                new ShopItem(Material.MELON_SLICE, "Dua hau", 4, 1.5),
                new ShopItem(Material.NETHER_WART, "Buoi dia nguc", 15, 6),
                new ShopItem(Material.OAK_LOG, "Go soi", 8, 3)
        ));
        categories.put("Thuc an", List.of(
                new ShopItem(Material.BREAD, "Banh mi", 10, 3),
                new ShopItem(Material.COOKED_BEEF, "Thit bo chin", 18, 6),
                new ShopItem(Material.COOKED_PORKCHOP, "Thit heo chin", 18, 6),
                new ShopItem(Material.COOKED_CHICKEN, "Ga nuong", 14, 5),
                new ShopItem(Material.GOLDEN_CARROT, "Ca rot vang", 40, 15),
                new ShopItem(Material.GOLDEN_APPLE, "Tao vang", 350, 120)
        ));
        categories.put("Xay dung", List.of(
                new ShopItem(Material.COBBLESTONE, "Da cuoi", 2, 0.5),
                new ShopItem(Material.STONE, "Da min", 4, 1),
                new ShopItem(Material.GLASS, "Kinh", 6, 2),
                new ShopItem(Material.BRICKS, "Gach", 12, 4),
                new ShopItem(Material.OAK_PLANKS, "Van go soi", 3, 1),
                new ShopItem(Material.SAND, "Cat", 3, 1),
                new ShopItem(Material.OBSIDIAN, "Hac dien thach", 120, 40)
        ));
        categories.put("Vat pham hiem", List.of(
                new ShopItem(Material.ENDER_PEARL, "Ngoc Ender", 80, 30),
                new ShopItem(Material.BLAZE_ROD, "Que Lua", 90, 35),
                new ShopItem(Material.SHULKER_SHELL, "Vo Shulker", 400, 160),
                new ShopItem(Material.TOTEM_OF_UNDYING, "Totem Bat Tu", 2500, 900),
                new ShopItem(Material.ELYTRA, "Canh Elytra", 8000, 3000),
                new ShopItem(Material.EXPERIENCE_BOTTLE, "Chai EXP", 60, 20)
        ));
    }

    public void openMainMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, MAIN_TITLE);
        inv.setItem(10, makeIcon(Material.DIAMOND, "&b&lKhoang san", "&7Click de mo cua hang khoang san"));
        inv.setItem(11, makeIcon(Material.WHEAT, "&e&lNong san", "&7Click de mo cua hang nong san"));
        inv.setItem(12, makeIcon(Material.COOKED_BEEF, "&6&lThuc an", "&7Click de mo cua hang thuc an"));
        inv.setItem(14, makeIcon(Material.BRICKS, "&7&lXay dung", "&7Click de mo cua hang xay dung"));
        inv.setItem(15, makeIcon(Material.TOTEM_OF_UNDYING, "&d&lVat pham hiem", "&7Click de mo cua hang hiem"));
        inv.setItem(22, makeIcon(Material.GOLD_NUGGET, "&aSo du: &f" + plugin.formatMoney(plugin.getEconomyManager().getBalance(player.getUniqueId())),
                "&7Bam vao danh muc de mua/ban!"));
        player.openInventory(inv);
    }

    public void openCategory(Player player, String categoryName) {
        List<ShopItem> items = categories.get(categoryName);
        if (items == null) return;
        Inventory inv = Bukkit.createInventory(null, 54, CAT_PREFIX + categoryName);
        int slot = 10;
        for (ShopItem si : items) {
            if (slot % 9 == 8) slot += 2;
            if (slot >= 44) break;
            inv.setItem(slot, makeShopItemIcon(si));
            slot++;
        }
        inv.setItem(49, makeIcon(Material.ARROW, "&e« Quay lai menu", "&7Tro ve danh muc chinh"));
        player.openInventory(inv);
    }

    public ShopItem findItem(String categoryName, Material mat) {
        List<ShopItem> items = categories.get(categoryName);
        if (items == null) return null;
        for (ShopItem si : items) {
            if (si.material() == mat) return si;
        }
        return null;
    }

    public Set<String> getCategoryNames() {
        return categories.keySet();
    }

    private ItemStack makeShopItemIcon(ShopItem si) {
        ItemStack is = new ItemStack(si.material());
        ItemMeta meta = is.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(Text.color("&f&l" + si.name()));
            meta.setLore(List.of(
                    Text.color("&aGia mua: &f" + plugin.formatMoney(si.buyPrice())),
                    Text.color("&cGia ban: &f" + plugin.formatMoney(si.sellPrice())),
                    "",
                    Text.color("&eClick trai: &fMua 1"),
                    Text.color("&eShift + Click trai: &fMua 64"),
                    Text.color("&6Click phai: &fBan 1"),
                    Text.color("&6Shift + Click phai: &fBan het")
            ));
            is.setItemMeta(meta);
        }
        return is;
    }

    private ItemStack makeIcon(Material mat, String name, String lore) {
        ItemStack is = new ItemStack(mat);
        ItemMeta meta = is.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(Text.color(name));
            meta.setLore(List.of(Text.color(lore)));
            is.setItemMeta(meta);
        }
        return is;
    }
}
