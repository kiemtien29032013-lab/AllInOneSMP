package vn.allinonesmp.manager;

import vn.allinonesmp.AllInOneSMP;

import java.util.*;

public class EconomyManager {
    private final AllInOneSMP plugin;

    public EconomyManager(AllInOneSMP plugin) {
        this.plugin = plugin;
    }

    public double getBalance(UUID uuid) {
        return plugin.getDataManager().getBalance(uuid);
    }

    public void setBalance(UUID uuid, double amount) {
        plugin.getDataManager().setBalance(uuid, amount);
    }

    public void deposit(UUID uuid, double amount) {
        if (amount <= 0) return;
        setBalance(uuid, getBalance(uuid) + amount);
    }

    public boolean withdraw(UUID uuid, double amount) {
        if (amount <= 0) return false;
        double current = getBalance(uuid);
        if (current < amount) return false;
        setBalance(uuid, current - amount);
        return true;
    }

    public List<Map.Entry<UUID, Double>> getTopBalances(int limit) {
        List<Map.Entry<UUID, Double>> list = new ArrayList<>(plugin.getDataManager().getAllBalances().entrySet());
        list.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        return list.size() > limit ? list.subList(0, limit) : list;
    }
}
