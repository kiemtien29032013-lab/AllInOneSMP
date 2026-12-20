package vn.allinonesmp;

import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;
import vn.allinonesmp.command.SmpCommands;
import vn.allinonesmp.listener.ClaimListener;
import vn.allinonesmp.listener.GameplayListener;
import vn.allinonesmp.listener.PlayerListener;
import vn.allinonesmp.listener.ShopListener;
import vn.allinonesmp.manager.*;
import vn.allinonesmp.util.Text;

public final class AllInOneSMP extends JavaPlugin {

    private DataManager dataManager;
    private EconomyManager economyManager;
    private TeleportManager teleportManager;
    private ClaimManager claimManager;
    private ShopManager shopManager;
    private UiManager uiManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.dataManager = new DataManager(this);
        this.economyManager = new EconomyManager(this);
        this.teleportManager = new TeleportManager(this);
        this.claimManager = new ClaimManager(this);
        this.shopManager = new ShopManager(this);
        this.uiManager = new UiManager(this);

        // Register listeners
        var pm = getServer().getPluginManager();
        pm.registerEvents(new PlayerListener(this), this);
        pm.registerEvents(new ClaimListener(this), this);
        pm.registerEvents(new ShopListener(this), this);
        pm.registerEvents(new GameplayListener(this), this);

        // Register commands
        SmpCommands cmd = new SmpCommands(this);
        String[] commands = {
                "smp", "spawn", "setspawn", "sethome", "home", "delhome", "homes",
                "tpa", "tpahere", "tpaccept", "tpdeny", "back", "rtp",
                "money", "pay", "baltop", "eco", "shop",
                "claim", "unclaim", "claims", "trust", "untrust",
                "gm", "gmc", "gms", "heal", "feed", "fly", "ec", "wb", "trash", "invsee"
        };
        for (String name : commands) {
            PluginCommand pc = getCommand(name);
            if (pc != null) {
                pc.setExecutor(cmd);
                pc.setTabCompleter(cmd);
            }
        }

        // Start scoreboard updater
        uiManager.startScoreboardTask();

        // Start auto-save task
        int minutes = Math.max(1, getConfig().getInt("auto-save-minutes", 5));
        long ticks = minutes * 60L * 20L;
        Bukkit.getScheduler().runTaskTimer(this, this::saveAll, ticks, ticks);

        getLogger().info("AllInOneSMP da duoc bat! San sang cho server SMP.");
    }

    @Override
    public void onDisable() {
        saveAll();
        getLogger().info("AllInOneSMP da luu du lieu va tat an toan.");
    }

    public void saveAll() {
        if (dataManager != null) dataManager.save();
        if (claimManager != null) claimManager.save();
    }

    public void reloadAll() {
        reloadConfig();
        if (dataManager != null) dataManager.load();
        if (claimManager != null) claimManager.load();
    }

    public String prefix() {
        return Text.color(getConfig().getString("prefix", "&8[&aSMP&8] &r"));
    }

    public String formatMoney(double amount) {
        String sym = getConfig().getString("currency-symbol", "$");
        return String.format("%,.0f%s", amount, sym);
    }

    public DataManager getDataManager() { return dataManager; }
    public EconomyManager getEconomyManager() { return economyManager; }
    public TeleportManager getTeleportManager() { return teleportManager; }
    public ClaimManager getClaimManager() { return claimManager; }
    public ShopManager getShopManager() { return shopManager; }
    public UiManager getUiManager() { return uiManager; }
}
