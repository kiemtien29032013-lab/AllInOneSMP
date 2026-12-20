package vn.allinonesmp.manager;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import vn.allinonesmp.AllInOneSMP;
import vn.allinonesmp.util.Text;

import java.util.List;

public class UiManager {
    private final AllInOneSMP plugin;

    public UiManager(AllInOneSMP plugin) {
        this.plugin = plugin;
    }

    public void startScoreboardTask() {
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!plugin.getConfig().getBoolean("scoreboard-enabled", true)) return;
            for (Player p : Bukkit.getOnlinePlayers()) {
                updateScoreboard(p);
            }
        }, 40L, 40L);
    }

    @SuppressWarnings("deprecation")
    public void updateScoreboard(Player p) {
        var mgr = Bukkit.getScoreboardManager();
        if (mgr == null) return;
        Scoreboard sb = mgr.getNewScoreboard();
        String title = Text.color(plugin.getConfig().getString("server-name", "&a&lVIETNAM SMP"));
        Objective obj = sb.registerNewObjective("smp", Criteria.DUMMY, title);
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);

        double bal = plugin.getEconomyManager().getBalance(p.getUniqueId());
        int kills = plugin.getDataManager().getKills(p.getUniqueId());
        int deaths = plugin.getDataManager().getDeaths(p.getUniqueId());
        int claims = plugin.getClaimManager().getClaimsByOwner(p.getUniqueId()).size();
        int maxClaims = plugin.getConfig().getInt("max-claims", 10);

        List<String> lines = List.of(
                Text.color("&8&m----------------"),
                Text.color("&7Nguoi choi: &f" + p.getName()),
                Text.color("&7Tien: &a" + plugin.formatMoney(bal)),
                Text.color("&7Dat: &e" + claims + "&7/&e" + maxClaims),
                Text.color("&7K/D: &b" + kills + "&7/&c" + deaths),
                Text.color("&7Online: &f" + Bukkit.getOnlinePlayers().size() + "&7/&f" + Bukkit.getMaxPlayers()),
                Text.color("&7Ping: &a" + p.getPing() + "ms"),
                Text.color("&8&m--------------- ")
        );

        int score = lines.size();
        for (String line : lines) {
            obj.getScore(line).setScore(score--);
        }
        p.setScoreboard(sb);
    }
}
