package com.edge.cash;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.text.NumberFormat;
import java.util.*;

public class EdgeCash extends JavaPlugin implements Listener, CommandExecutor, TabCompleter {

    private Economy econ;
    private final NamespacedKey KEY_CASH = new NamespacedKey(this, "cash_amount");
    private final NamespacedKey KEY_CASH_ITEM = new NamespacedKey(this, "is_cash");

    @Override
    public void onEnable() {
        if (!setupEconomy()) {
            getLogger().warning("Vault economy bulunamadi!");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        getCommand("nakit").setExecutor(this);
        getCommand("nakit").setTabCompleter(this);
        getCommand("banka").setExecutor(this);
        getLogger().info("EdgeCash v1.0 enabled!");
    }

    private boolean setupEconomy() {
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) return false;
        econ = rsp.getProvider();
        return true;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (cmd.getName().equalsIgnoreCase("banka")) {
            if (!(sender instanceof Player)) {
                sender.sendMessage("§cSadece oyuncular kullanabilir!");
                return true;
            }
            Player p = (Player) sender;
            double bal = econ.getBalance(p);
            p.sendMessage(colorize("&6§l=== BANKA ==="));
            p.sendMessage(colorize("&7Bakiyen: &e" + formatMoney(bal)));
            p.sendMessage(colorize("&7Nakit cekmek icin: &e/nakit cek <miktar>"));
            return true;
        }

        if (!cmd.getName().equalsIgnoreCase("nakit")) return false;
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cSadece oyuncular kullanabilir!");
            return true;
        }
        Player player = (Player) sender;

        if (args.length == 0) {
            sendHelp(player);
            return true;
        }

        String action = args[0].toLowerCase();

        if (action.equals("cek")) {
            if (args.length < 2) {
                player.sendMessage(colorize("&cKullanim: /nakit cek <miktar>"));
                return true;
            }
            int amount;
            try {
                amount = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                player.sendMessage(colorize("&cGecersiz miktar!"));
                return true;
            }
            if (amount <= 0) {
                player.sendMessage(colorize("&cMiktar sifirdan buyuk olmali!"));
                return true;
            }
            if (!econ.has(player, amount)) {
                player.sendMessage(colorize("&cYetersiz bakiye! Bakiyen: &e" + formatMoney(econ.getBalance(player))));
                return true;
            }

            econ.withdrawPlayer(player, amount);
            ItemStack cashItem = createCashItem(amount);
            HashMap<Integer, ItemStack> leftover = player.getInventory().addItem(cashItem);
            if (!leftover.isEmpty()) {
                for (ItemStack drop : leftover.values()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), drop);
                }
            }

            player.sendMessage(colorize("&a§l" + formatMoney(amount) + " §anakit olarak cekildi!"));
            player.sendMessage(colorize("&7Kullanmak icin iteme &esag tikla&7."));
            player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1.2f);
            return true;
        }

        if (action.equals("ver")) {
            if (args.length < 3) {
                player.sendMessage(colorize("&cKullanim: /nakit ver <oyuncu> <miktar>"));
                return true;
            }
            Player target = Bukkit.getPlayer(args[1]);
            if (target == null) {
                player.sendMessage(colorize("&c" + args[1] + " adli oyuncu cevrimdisi!"));
                return true;
            }
            if (target.getUniqueId().equals(player.getUniqueId())) {
                player.sendMessage(colorize("&cKendine para veremezsin!"));
                return true;
            }
            int amount;
            try {
                amount = Integer.parseInt(args[2]);
            } catch (NumberFormatException e) {
                player.sendMessage(colorize("&cGecersiz miktar!"));
                return true;
            }
            if (amount <= 0) {
                player.sendMessage(colorize("&cMiktar sifirdan buyuk olmali!"));
                return true;
            }
            if (!econ.has(player, amount)) {
                player.sendMessage(colorize("&cYetersiz bakiye! Bakiyen: &e" + formatMoney(econ.getBalance(player))));
                return true;
            }

            econ.withdrawPlayer(player, amount);
            ItemStack cashItem = createCashItem(amount);
            HashMap<Integer, ItemStack> leftover = target.getInventory().addItem(cashItem);
            if (!leftover.isEmpty()) {
                for (ItemStack drop : leftover.values()) {
                    target.getWorld().dropItemNaturally(target.getLocation(), drop);
                }
            }

            player.sendMessage(colorize("&a§l" + formatMoney(amount) + " &a" + target.getName() + " adli oyuncuya gonderildi!"));
            target.sendMessage(colorize("&6§l* &e" + player.getName() + " &7sana &e" + formatMoney(amount) + " &7nakit gonderdi! &6§l*"));
            target.sendMessage(colorize("&7Kullanmak icin iteme &esag tikla&7."));
            target.playSound(target.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1.2f);
            return true;
        }

        sendHelp(player);
        return true;
    }

    private void sendHelp(Player player) {
        player.sendMessage(colorize("&6§l=== NAKIT YARDIM ==="));
        player.sendMessage(colorize("&e/nakit cek <miktar> &7- Bankadan nakit cek"));
        player.sendMessage(colorize("&e/nakit ver <oyuncu> <miktar> &7- Nakit gonder"));
        player.sendMessage(colorize("&e/banka &7- Bakiye goster"));
        player.sendMessage(colorize("&7Iteme sag tikla: Parayi hesabina ekle"));
    }

    private int extractCashAmount(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return -1;
        ItemMeta meta = item.getItemMeta();
        PersistentDataContainer pdc = meta.getPersistentDataContainer();

        // Method 1: PDC check
        Boolean isCash = pdc.get(KEY_CASH_ITEM, PersistentDataType.BOOLEAN);
        if (isCash != null && isCash) {
            Integer amount = pdc.get(KEY_CASH, PersistentDataType.INTEGER);
            if (amount != null && amount > 0) return amount;
        }

        // Method 2: Name-based detection (for EdgeCrates compatibility)
        if (meta.hasDisplayName()) {
            String name = meta.getDisplayName();
            // Match "&6§lNakit: 500 TL" pattern
            if (name.contains("Nakit:")) {
                try {
                    // Strip color codes
                    String stripped = name.replaceAll("&[0-9a-fk-or]", "").replaceAll("§[0-9a-fk-or]", "");
                    // Extract number: "Nakit: 500 TL" -> "500"
                    String numStr = stripped.replaceAll("[^0-9]", "").trim();
                    if (!numStr.isEmpty()) {
                        return Integer.parseInt(numStr);
                    }
                } catch (Exception e) {
                    return -1;
                }
            }
        }
        return -1;
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_AIR && e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (e.getHand() != EquipmentSlot.HAND) return;

        Player player = e.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item == null || item.getType() == Material.AIR) return;

        int amount = extractCashAmount(item);
        if (amount <= 0) return;

        e.setCancelled(true);

        econ.depositPlayer(player, amount);
        player.getInventory().getItemInMainHand().setAmount(0);

        player.sendMessage(colorize("&a§l" + formatMoney(amount) + " &ahesabina eklendi!"));
        player.sendMessage(colorize("&7Yeni bakiyen: &e" + formatMoney(econ.getBalance(player))));
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1.5f);
    }

    private ItemStack createCashItem(int amount) {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(colorize("&6§lNakit: " + formatMoney(amount)));
        List<String> lore = new ArrayList<>();
        lore.add(colorize("&7Miktar: &e" + formatMoney(amount)));
        lore.add("");
        lore.add(colorize("&7Kullanmak icin: &eSag tikla"));
        lore.add(colorize("&7Vermek icin: &e/nakit ver <oyuncu>"));
        meta.setLore(lore);
        meta.setItemName(colorize("&6§lNakit: " + formatMoney(amount)));
        meta.setEnchantmentGlintOverride(true);
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        pdc.set(KEY_CASH, PersistentDataType.INTEGER, amount);
        pdc.set(KEY_CASH_ITEM, PersistentDataType.BOOLEAN, true);
        item.setItemMeta(meta);
        return item;
    }

    private String formatMoney(double amount) {
        NumberFormat nf = NumberFormat.getNumberInstance(new Locale("tr", "TR"));
        nf.setMaximumFractionDigits(0);
        return nf.format(amount) + " TL";
    }

    private String colorize(String s) {
        return ChatColor.translateAlternateColorCodes('&', s);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        if (cmd.getName().equalsIgnoreCase("nakit")) {
            if (args.length == 1) {
                String partial = args[0].toLowerCase();
                for (String s : Arrays.asList("cek", "ver")) {
                    if (s.startsWith(partial)) completions.add(s);
                }
            } else if (args.length == 2 && args[0].equalsIgnoreCase("ver")) {
                String partial = args[1].toLowerCase();
                for (Player p : Bukkit.getOnlinePlayers()) {
                    if (p.getName().toLowerCase().startsWith(partial)) {
                        completions.add(p.getName());
                    }
                }
            }
        }
        return completions;
    }
}
