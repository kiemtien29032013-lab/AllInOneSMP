package vn.allinonesmp.command;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import vn.allinonesmp.AllInOneSMP;
import vn.allinonesmp.manager.ClaimManager;
import vn.allinonesmp.manager.TeleportManager;
import vn.allinonesmp.util.Text;

import java.util.*;

public class SmpCommands implements CommandExecutor, TabCompleter {
    private final AllInOneSMP plugin;

    public SmpCommands(AllInOneSMP plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String cmd = command.getName().toLowerCase();

        if (cmd.equals("smp")) {
            if (!sender.hasPermission("allinonesmp.admin")) {
                sender.sendMessage(plugin.prefix() + Text.color("&cBan khong co quyen!"));
                return true;
            }
            if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
                plugin.reloadAll();
                sender.sendMessage(plugin.prefix() + Text.color("&aDa tai lai config va du lieu AllInOneSMP!"));
            } else {
                sender.sendMessage(plugin.prefix() + Text.color("&7Su dung: &e/smp reload"));
            }
            return true;
        }

        if (cmd.equals("eco")) {
            if (!sender.hasPermission("allinonesmp.admin")) {
                sender.sendMessage(plugin.prefix() + Text.color("&cBan khong co quyen!"));
                return true;
            }
            if (args.length < 3) {
                sender.sendMessage(plugin.prefix() + Text.color("&7Su dung: &e/eco <give|take|set> <nguoi> <so tien>"));
                return true;
            }
            Player target = Bukkit.getPlayer(args[1]);
            if (target == null) {
                sender.sendMessage(plugin.prefix() + Text.color("&cNguoi choi khong online!"));
                return true;
            }
            double amount;
            try {
                amount = Double.parseDouble(args[2]);
            } catch (NumberFormatException ex) {
                sender.sendMessage(plugin.prefix() + Text.color("&cSo tien khong hop le!"));
                return true;
            }
            switch (args[0].toLowerCase()) {
                case "give" -> plugin.getEconomyManager().deposit(target.getUniqueId(), amount);
                case "take" -> plugin.getEconomyManager().withdraw(target.getUniqueId(), amount);
                case "set" -> plugin.getEconomyManager().setBalance(target.getUniqueId(), amount);
                default -> {
                    sender.sendMessage(plugin.prefix() + Text.color("&7Dung: &e/eco <give|take|set> <nguoi> <so tien>"));
                    return true;
                }
            }
            sender.sendMessage(plugin.prefix() + Text.color("&aDa cap nhat so du cho &e" + target.getName() + "&a: &f" + plugin.formatMoney(plugin.getEconomyManager().getBalance(target.getUniqueId()))));
            return true;
        }

        if (!(sender instanceof Player p)) {
            sender.sendMessage("Lenh nay chi danh cho nguoi choi!");
            return true;
        }

        switch (cmd) {
            case "setspawn" -> {
                if (!p.hasPermission("allinonesmp.admin")) return noPerm(p);
                plugin.getDataManager().setSpawn(p.getLocation());
                p.sendMessage(plugin.prefix() + Text.color("&aDa dat vi tri Spawn tai day!"));
            }
            case "spawn" -> {
                Location spawn = plugin.getDataManager().getSpawn();
                if (spawn == null) {
                    p.sendMessage(plugin.prefix() + Text.color("&cChua co Spawn!"));
                } else {
                    plugin.getTeleportManager().teleportWithDelay(p, spawn, "Spawn");
                }
            }
            case "sethome" -> {
                String name = args.length > 0 ? args[0].toLowerCase() : "home";
                Set<String> homes = plugin.getDataManager().getHomes(p.getUniqueId());
                int max = plugin.getConfig().getInt("max-homes", 5);
                if (!homes.contains(name) && homes.size() >= max && !p.hasPermission("allinonesmp.admin")) {
                    p.sendMessage(plugin.prefix() + Text.color("&cBan da dat gioi han &e" + max + " &cnha!"));
                    return true;
                }
                plugin.getDataManager().setHome(p.getUniqueId(), name, p.getLocation());
                p.sendMessage(plugin.prefix() + Text.color("&aDa luu nha &e" + name + "&a!"));
            }
            case "home" -> {
                String name = args.length > 0 ? args[0].toLowerCase() : "home";
                Location loc = plugin.getDataManager().getHome(p.getUniqueId(), name);
                if (loc == null) {
                    p.sendMessage(plugin.prefix() + Text.color("&cKhong tim thay nha &e" + name + "&c! Go &e/homes &cde xem."));
                } else {
                    plugin.getTeleportManager().teleportWithDelay(p, loc, "Nha: " + name);
                }
            }
            case "delhome" -> {
                String name = args.length > 0 ? args[0].toLowerCase() : "home";
                if (plugin.getDataManager().deleteHome(p.getUniqueId(), name)) {
                    p.sendMessage(plugin.prefix() + Text.color("&aDa xoa nha &e" + name + "&a!"));
                } else {
                    p.sendMessage(plugin.prefix() + Text.color("&cKhong tim thay nha &e" + name + "&c!"));
                }
            }
            case "homes" -> {
                Set<String> homes = plugin.getDataManager().getHomes(p.getUniqueId());
                if (homes.isEmpty()) {
                    p.sendMessage(plugin.prefix() + Text.color("&7Ban chua co nha nao. Go &e/sethome [ten]"));
                } else {
                    p.sendMessage(plugin.prefix() + Text.color("&aNha cua ban: &e" + String.join("&7, &e", homes)));
                }
            }
            case "tpa", "tpahere" -> {
                if (args.length < 1) {
                    p.sendMessage(plugin.prefix() + Text.color("&7Su dung: &e/" + cmd + " <nguoi>"));
                    return true;
                }
                Player target = Bukkit.getPlayer(args[0]);
                if (target == null || target.equals(p)) {
                    p.sendMessage(plugin.prefix() + Text.color("&cNguoi choi khong hop le!"));
                    return true;
                }
                boolean here = cmd.equals("tpahere");
                plugin.getTeleportManager().sendTpaRequest(p, target, here);
                p.sendMessage(plugin.prefix() + Text.color("&aDa gui yeu cau &e" + cmd + " &aden &f" + target.getName() + "&a!"));
                target.sendMessage(plugin.prefix() + Text.color("&e" + p.getName() + (here ? " &7muon ban dich chuyen den ho!" : " &7muon dich chuyen den ban!")
                        + " Go &a/tpaccept &7hoac &c/tpdeny&7."));
            }
            case "tpaccept" -> {
                TeleportManager.TpaRequest req = plugin.getTeleportManager().getTpaRequest(p);
                if (req == null) {
                    p.sendMessage(plugin.prefix() + Text.color("&cKhong co yeu cau dich chuyen nao!"));
                    return true;
                }
                plugin.getTeleportManager().clearTpaRequest(p);
                Player requester = Bukkit.getPlayer(req.sender());
                if (requester == null) {
                    p.sendMessage(plugin.prefix() + Text.color("&cNguoi gui da roi server!"));
                    return true;
                }
                if (req.here()) {
                    plugin.getTeleportManager().teleportWithDelay(p, requester.getLocation(), requester.getName());
                } else {
                    plugin.getTeleportManager().teleportWithDelay(requester, p.getLocation(), p.getName());
                }
            }
            case "tpdeny" -> {
                TeleportManager.TpaRequest req = plugin.getTeleportManager().getTpaRequest(p);
                if (req == null) {
                    p.sendMessage(plugin.prefix() + Text.color("&cKhong co yeu cau dich chuyen nao!"));
                    return true;
                }
                plugin.getTeleportManager().clearTpaRequest(p);
                p.sendMessage(plugin.prefix() + Text.color("&cDa tu choi yeu cau dich chuyen."));
                Player requester = Bukkit.getPlayer(req.sender());
                if (requester != null) {
                    requester.sendMessage(plugin.prefix() + Text.color("&e" + p.getName() + " &cda tu choi yeu cau cua ban."));
                }
            }
            case "back" -> {
                Location last = plugin.getTeleportManager().getLastLocation(p);
                if (last == null) {
                    p.sendMessage(plugin.prefix() + Text.color("&cChua co vi tri truoc do de quay lai!"));
                } else {
                    plugin.getTeleportManager().teleportWithDelay(p, last, "vi tri truoc do");
                }
            }
            case "rtp" -> {
                long cd = plugin.getTeleportManager().getRtpCooldownLeft(p);
                if (cd > 0) {
                    p.sendMessage(plugin.prefix() + Text.color("&cVui long cho &e" + cd + "s &cnua de /rtp!"));
                    return true;
                }
                Location safe = plugin.getTeleportManager().findSafeRtpLocation(p.getWorld());
                if (safe == null) {
                    p.sendMessage(plugin.prefix() + Text.color("&cKhong tim thay vi tri an toan, vui long thu lai!"));
                    return true;
                }
                plugin.getTeleportManager().markRtpUsed(p);
                plugin.getTeleportManager().setLastLocation(p, p.getLocation());
                p.teleport(safe);
                p.sendMessage(plugin.prefix() + Text.color("&aDa RTP den &eX:" + safe.getBlockX() + " Y:" + safe.getBlockY() + " Z:" + safe.getBlockZ() + "&a!"));
            }
            case "money" -> {
                double bal = plugin.getEconomyManager().getBalance(p.getUniqueId());
                p.sendMessage(plugin.prefix() + Text.color("&7So du cua ban: &a" + plugin.formatMoney(bal)));
            }
            case "pay" -> {
                if (args.length < 2) {
                    p.sendMessage(plugin.prefix() + Text.color("&7Su dung: &e/pay <nguoi> <so tien>"));
                    return true;
                }
                Player target = Bukkit.getPlayer(args[0]);
                if (target == null || target.equals(p)) {
                    p.sendMessage(plugin.prefix() + Text.color("&cNguoi choi khong hop le!"));
                    return true;
                }
                double amount;
                try {
                    amount = Double.parseDouble(args[1]);
                } catch (NumberFormatException ex) {
                    p.sendMessage(plugin.prefix() + Text.color("&cSo tien khong hop le!"));
                    return true;
                }
                if (amount <= 0) {
                    p.sendMessage(plugin.prefix() + Text.color("&cSo tien phai lon hon 0!"));
                    return true;
                }
                if (!plugin.getEconomyManager().withdraw(p.getUniqueId(), amount)) {
                    p.sendMessage(plugin.prefix() + Text.color("&cBan khong du tien!"));
                    return true;
                }
                plugin.getEconomyManager().deposit(target.getUniqueId(), amount);
                p.sendMessage(plugin.prefix() + Text.color("&aDa chuyen &f" + plugin.formatMoney(amount) + " &acho &e" + target.getName() + "&a!"));
                target.sendMessage(plugin.prefix() + Text.color("&aBan nhan duoc &f" + plugin.formatMoney(amount) + " &atu &e" + p.getName() + "&a!"));
            }
            case "baltop" -> {
                p.sendMessage(Text.color("&8&m------ &a&lTOP DAI GIA &8&m------"));
                int rank = 1;
                for (var entry : plugin.getEconomyManager().getTopBalances(10)) {
                    String name = plugin.getDataManager().getPlayerName(entry.getKey());
                    p.sendMessage(Text.color("&e#" + rank++ + " &f" + name + " &7- &a" + plugin.formatMoney(entry.getValue())));
                }
            }
            case "shop" -> plugin.getShopManager().openMainMenu(p);
            case "claim" -> {
                Chunk chunk = p.getLocation().getChunk();
                if (plugin.getClaimManager().getClaim(chunk) != null) {
                    p.sendMessage(plugin.prefix() + Text.color("&cChunk nay da co nguoi claim!"));
                    return true;
                }
                int owned = plugin.getClaimManager().getClaimsByOwner(p.getUniqueId()).size();
                int max = plugin.getConfig().getInt("max-claims", 10);
                if (owned >= max && !p.hasPermission("allinonesmp.admin")) {
                    p.sendMessage(plugin.prefix() + Text.color("&cBan da dat gioi han &e" + max + " &cchunk!"));
                    return true;
                }
                double cost = plugin.getConfig().getDouble("claim-cost", 200.0);
                if (cost > 0 && !p.hasPermission("allinonesmp.admin")) {
                    if (!plugin.getEconomyManager().withdraw(p.getUniqueId(), cost)) {
                        p.sendMessage(plugin.prefix() + Text.color("&cCan &e" + plugin.formatMoney(cost) + " &cde claim chunk nay!"));
                        return true;
                    }
                }
                plugin.getClaimManager().claimChunk(chunk, p.getUniqueId());
                p.sendMessage(plugin.prefix() + Text.color("&aDa bao ve chunk &e[" + chunk.getX() + ", " + chunk.getZ() + "]&a!"));
            }
            case "unclaim" -> {
                Chunk chunk = p.getLocation().getChunk();
                ClaimManager.ClaimData d = plugin.getClaimManager().getClaim(chunk);
                if (d == null) {
                    p.sendMessage(plugin.prefix() + Text.color("&cChunk nay chua duoc claim!"));
                    return true;
                }
                if (!d.owner.equals(p.getUniqueId()) && !p.hasPermission("allinonesmp.admin")) {
                    p.sendMessage(plugin.prefix() + Text.color("&cBan khong phai chu so huu chunk nay!"));
                    return true;
                }
                plugin.getClaimManager().unclaimChunk(chunk);
                p.sendMessage(plugin.prefix() + Text.color("&aDa go bao ve chunk nay!"));
            }
            case "claims" -> {
                var list = plugin.getClaimManager().getClaimsByOwner(p.getUniqueId());
                p.sendMessage(plugin.prefix() + Text.color("&7Ban dang bao ve &e" + list.size() + " &7chunk."));
            }
            case "trust", "untrust" -> {
                if (args.length < 1) {
                    p.sendMessage(plugin.prefix() + Text.color("&7Su dung: &e/" + cmd + " <nguoi>"));
                    return true;
                }
                Player target = Bukkit.getPlayer(args[0]);
                if (target == null) {
                    p.sendMessage(plugin.prefix() + Text.color("&cNguoi choi phai online!"));
                    return true;
                }
                if (cmd.equals("trust")) {
                    int c = plugin.getClaimManager().trustAll(p.getUniqueId(), target.getUniqueId());
                    p.sendMessage(plugin.prefix() + Text.color("&aDa trust &e" + target.getName() + " &atren &e" + c + " &achunk!"));
                } else {
                    int c = plugin.getClaimManager().untrustAll(p.getUniqueId(), target.getUniqueId());
                    p.sendMessage(plugin.prefix() + Text.color("&aDa go trust &e" + target.getName() + " &atren &e" + c + " &achunk!"));
                }
            }
            case "gm" -> {
                if (!p.hasPermission("allinonesmp.admin")) return noPerm(p);
                if (args.length < 1) {
                    p.sendMessage(plugin.prefix() + Text.color("&7Su dung: &e/gm <0|1|2|3>"));
                    return true;
                }
                GameMode mode = switch (args[0]) {
                    case "0", "s", "survival" -> GameMode.SURVIVAL;
                    case "1", "c", "creative" -> GameMode.CREATIVE;
                    case "2", "a", "adventure" -> GameMode.ADVENTURE;
                    case "3", "sp", "spectator" -> GameMode.SPECTATOR;
                    default -> null;
                };
                if (mode == null) {
                    p.sendMessage(plugin.prefix() + Text.color("&cChe do choi khong hop le!"));
                    return true;
                }
                p.setGameMode(mode);
                p.sendMessage(plugin.prefix() + Text.color("&aDa doi sang che do &e" + mode.name() + "&a!"));
            }
            case "gmc" -> {
                if (!p.hasPermission("allinonesmp.admin")) return noPerm(p);
                p.setGameMode(GameMode.CREATIVE);
                p.sendMessage(plugin.prefix() + Text.color("&aDa doi sang &eCREATIVE&a!"));
            }
            case "gms" -> {
                if (!p.hasPermission("allinonesmp.admin")) return noPerm(p);
                p.setGameMode(GameMode.SURVIVAL);
                p.sendMessage(plugin.prefix() + Text.color("&aDa doi sang &eSURVIVAL&a!"));
            }
            case "heal" -> {
                if (!p.hasPermission("allinonesmp.admin")) return noPerm(p);
                var attr = p.getAttribute(Attribute.GENERIC_MAX_HEALTH);
                p.setHealth(attr != null ? attr.getValue() : 20.0);
                p.setFoodLevel(20);
                p.setSaturation(20f);
                p.sendMessage(plugin.prefix() + Text.color("&aDa hoi phuc day mau & do doi!"));
            }
            case "feed" -> {
                if (!p.hasPermission("allinonesmp.admin")) return noPerm(p);
                p.setFoodLevel(20);
                p.setSaturation(20f);
                p.sendMessage(plugin.prefix() + Text.color("&aDa hoi day thanh thuc an!"));
            }
            case "fly" -> {
                if (!p.hasPermission("allinonesmp.admin")) return noPerm(p);
                boolean next = !p.getAllowFlight();
                p.setAllowFlight(next);
                p.sendMessage(plugin.prefix() + Text.color(next ? "&aDa bat che do bay!" : "&cDa tat che do bay!"));
            }
            case "ec" -> p.openInventory(p.getEnderChest());
            case "wb" -> p.openWorkbench(null, true);
            case "trash" -> p.openInventory(Bukkit.createInventory(null, 27, Text.color("&8Thung rac")));
            case "invsee" -> {
                if (!p.hasPermission("allinonesmp.admin")) return noPerm(p);
                if (args.length < 1) {
                    p.sendMessage(plugin.prefix() + Text.color("&7Su dung: &e/invsee <nguoi>"));
                    return true;
                }
                Player target = Bukkit.getPlayer(args[0]);
                if (target == null) {
                    p.sendMessage(plugin.prefix() + Text.color("&cNguoi choi khong online!"));
                    return true;
                }
                p.openInventory(target.getInventory());
            }
            default -> {}
        }
        return true;
    }

    private boolean noPerm(Player p) {
        p.sendMessage(plugin.prefix() + Text.color("&cBan khong co quyen su dung lenh nay!"));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        String cmd = command.getName().toLowerCase();
        if (cmd.equals("home") || cmd.equals("delhome")) {
            if (sender instanceof Player p && args.length == 1) {
                return new ArrayList<>(plugin.getDataManager().getHomes(p.getUniqueId()));
            }
        }
        if (cmd.equals("smp") && args.length == 1) return List.of("reload");
        if (cmd.equals("eco") && args.length == 1) return List.of("give", "take", "set");
        if (cmd.equals("gm") && args.length == 1) return List.of("0", "1", "2", "3");
        return null; // Default online player name completion
    }
}
