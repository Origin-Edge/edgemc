package com.edge.exchange;

import java.io.File;
import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.AbstractMap.SimpleEntry;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public class EdgeExchange extends JavaPlugin implements Listener, CommandExecutor, TabCompleter {
   private final NamespacedKey KEY_POINT_AMOUNT = new NamespacedKey(this, "point_amount");
   private final NamespacedKey KEY_IS_POINT = new NamespacedKey(this, "is_point_item");
   private Economy econ;
   private final Map<UUID, UUID> pendingTrades = new ConcurrentHashMap<>();
   private File dailyFile;
   private FileConfiguration dailyConfig;
   private final int[] BUY_COSTS = new int[]{500, 2000, 3500};
   private final int[] BUY_POINTS = new int[]{100, 500, 1000};
   private final int[] SELL_POINTS = new int[]{100, 400, 900};
   private final int[] SELL_MONEY = new int[]{500, 2000, 5000};

   public void onEnable() {
      this.saveDefaultConfig();
      this.loadDailyData();
      this.setupEssentials();
      this.getServer().getPluginManager().registerEvents(this, this);
      this.getCommand("edgepuan").setExecutor(this);
      this.getCommand("edgepuan").setTabCompleter(this);
      this.getCommand("gunluk").setExecutor(this);
      this.getCommand("puanliste").setExecutor(this);
      this.getCommand("takas").setExecutor(this);
      this.getCommand("takas").setTabCompleter(this);
      this.getLogger().info("EdgeExchange v2.0 enabled!");
   }

   private void setupEssentials() {
      RegisteredServiceProvider var1 = this.getServer().getServicesManager().getRegistration(Economy.class);
      if (var1 != null) {
         this.econ = (Economy)var1.getProvider();
      }
   }

   private void loadDailyData() {
      this.dailyFile = new File(this.getDataFolder(), "daily.yml");
      if (!this.dailyFile.exists()) {
         this.getDataFolder().mkdirs();

         try {
            this.dailyFile.createNewFile();
         } catch (IOException var2) {
            var2.printStackTrace();
         }
      }

      this.dailyConfig = YamlConfiguration.loadConfiguration(this.dailyFile);
   }

   private void saveDailyData() {
      try {
         this.dailyConfig.save(this.dailyFile);
      } catch (IOException var2) {
         var2.printStackTrace();
      }
   }

   private int getPoints(Player var1) {
      try {
         File var2 = new File(this.getDataFolder().getParentFile(), "PlayerPoints/storage.yml");
         if (var2.exists()) {
            YamlConfiguration var3 = YamlConfiguration.loadConfiguration(var2);
            return var3.getInt("players." + var1.getUniqueId().toString() + ".points", 0);
         }
      } catch (Exception var4) {
      }

      return 0;
   }

   private void addPoints(Player var1, int var2) {
      Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "points give " + var1.getName() + " " + var2);
   }

   private void removePoints(Player var1, int var2) {
      Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "points take " + var1.getName() + " " + var2);
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      String var5 = var2.getName().toLowerCase();
      switch (var5) {
         case "puan":
            return this.handlePuan(var1, var4);
         case "gunluk":
            return this.handleGunluk(var1);
         case "puanliste":
            return this.handleLeaderboard(var1);
         case "takas":
            return this.handleTakas(var1, var4);
         default:
            return false;
      }
   }

   private boolean handlePuan(CommandSender var1, String[] var2) {
      if (!(var1 instanceof Player var3)) {
         var1.sendMessage(this.c("&cSadece oyuncular!"));
         return true;
      } else if (var2.length == 0) {
         this.sendHelp(var3);
         return true;
      } else {
         String var4 = var2[0].toLowerCase();
         switch (var4) {
            case "cek":
               return this.handleCek(var3, var2);
            case "ver":
               return this.handleVer(var3, var2);
            case "bak":
               int var6 = this.getPoints(var3);
               var3.sendMessage(this.c("&6&l=== PUAN DURUMUN ==="));
               var3.sendMessage(this.c("&7Puanin: &e" + this.fmt(var6)));
               return true;
            case "alis":
               return this.handleAlis(var3, var2);
            case "satis":
               return this.handleSatis(var3, var2);
            default:
               this.sendHelp(var3);
               return true;
         }
      }
   }

   private boolean handleCek(Player var1, String[] var2) {
      if (var2.length < 2) {
         var1.sendMessage(this.c("&cKullanim: /edgepuan cek <miktar>"));
         return true;
      } else {
         int var3;
         try {
            var3 = Integer.parseInt(var2[1]);
         } catch (NumberFormatException var6) {
            var1.sendMessage(this.c("&cGecersiz miktar!"));
            return true;
         }

         if (var3 <= 0) {
            var1.sendMessage(this.c("&cMiktar sifirdan buyuk olmali!"));
            return true;
         } else if (this.getPoints(var1) < var3) {
            var1.sendMessage(this.c("&cYetersiz puan! Bakiyen: &e" + this.fmt(this.getPoints(var1))));
            return true;
         } else {
            this.removePoints(var1, var3);
            ItemStack var4 = this.createPointItem(var3);
            HashMap var5 = var1.getInventory().addItem(new ItemStack[]{var4});
            var5.values().forEach(var1x -> var1.getWorld().dropItemNaturally(var1.getLocation(), (ItemStack) var1x));
            var1.sendMessage(this.c("&a&l" + this.fmt(var3) + " &apuan olarak cekildi!"));
            var1.sendMessage(this.c("&7Kullanmak icin: &eSag tikla"));
            var1.playSound(var1.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0F, 1.2F);
            return true;
         }
      }
   }

   private boolean handleVer(Player var1, String[] var2) {
      if (var2.length < 3) {
         var1.sendMessage(this.c("&cKullanim: /edgepuan ver <oyuncu> <miktar>"));
         return true;
      } else {
         Player var3 = Bukkit.getPlayer(var2[1]);
         if (var3 == null) {
            var1.sendMessage(this.c("&c" + var2[1] + " cevrimdisi!"));
            return true;
         } else if (var3.getUniqueId().equals(var1.getUniqueId())) {
            var1.sendMessage(this.c("&cKendine veremezsin!"));
            return true;
         } else {
            int var4;
            try {
               var4 = Integer.parseInt(var2[2]);
            } catch (NumberFormatException var7) {
               var1.sendMessage(this.c("&cGecersiz miktar!"));
               return true;
            }

            if (var4 <= 0) {
               var1.sendMessage(this.c("&cMiktar sifirdan buyuk olmali!"));
               return true;
            } else if (this.getPoints(var1) < var4) {
               var1.sendMessage(this.c("&cYetersiz puan! Bakiyen: &e" + this.fmt(this.getPoints(var1))));
               return true;
            } else {
               this.removePoints(var1, var4);
               ItemStack var5 = this.createPointItem(var4);
               HashMap var6 = var3.getInventory().addItem(new ItemStack[]{var5});
               var6.values().forEach(var1x -> var3.getWorld().dropItemNaturally(var3.getLocation(), (ItemStack) var1x));
               var1.sendMessage(this.c("&a&l" + this.fmt(var4) + " &apuan &e" + var3.getName() + " &agonderildi!"));
               var3.sendMessage(this.c("&6&l* &e" + var1.getName() + " &7sana &e" + this.fmt(var4) + " &c&lpuan &7gonderdi!"));
               var3.sendMessage(this.c("&7Kullanmak icin: &eSag tikla"));
               var3.playSound(var3.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0F, 1.2F);
               return true;
            }
         }
      }
   }

   private boolean handleAlis(Player var1, String[] var2) {
      if (var2.length < 2) {
         var1.sendMessage(this.c("&cKullanim: /edgepuan alis <1-3>"));
         return true;
      } else {
         int var3;
         try {
            var3 = Integer.parseInt(var2[1]) - 1;
         } catch (NumberFormatException var7) {
            var1.sendMessage(this.c("&cGecersiz secim!"));
            return true;
         }

         if (var3 < 0 || var3 >= this.BUY_COSTS.length) {
            var1.sendMessage(this.c("&cGecersiz secim! Secenek: 1-" + this.BUY_COSTS.length));
            return true;
         } else if (this.econ == null) {
            var1.sendMessage(this.c("&cEkonomi bulunamadi!"));
            return true;
         } else {
            double var4 = this.BUY_COSTS[var3];
            int var6 = this.BUY_POINTS[var3];
            if (!this.econ.has(var1, var4)) {
               var1.sendMessage(this.c("&cYetersiz bakiye! Gereken: &e" + this.fmtMoney(var4)));
               return true;
            } else {
               this.econ.withdrawPlayer(var1, var4);
               this.addPoints(var1, var6);
               var1.sendMessage(this.c("&a&l" + this.fmtMoney(var4) + " &aoduyarak &e" + this.fmt(var6) + " &apuan satin aldin!"));
               var1.playSound(var1.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0F, 1.5F);
               return true;
            }
         }
      }
   }

   private boolean handleSatis(Player var1, String[] var2) {
      if (var2.length < 2) {
         var1.sendMessage(this.c("&cKullanim: /edgepuan satis <1-3>"));
         return true;
      } else {
         int var3;
         try {
            var3 = Integer.parseInt(var2[1]) - 1;
         } catch (NumberFormatException var7) {
            var1.sendMessage(this.c("&cGecersiz secim!"));
            return true;
         }

         if (var3 < 0 || var3 >= this.SELL_POINTS.length) {
            var1.sendMessage(this.c("&cGecersiz secim! Secenek: 1-" + this.SELL_POINTS.length));
            return true;
         } else if (this.econ == null) {
            var1.sendMessage(this.c("&cEkonomi bulunamadi!"));
            return true;
         } else {
            int var4 = this.SELL_POINTS[var3];
            double var5 = this.SELL_MONEY[var3];
            if (this.getPoints(var1) < var4) {
               var1.sendMessage(this.c("&cYetersiz puan! Bakiyen: &e" + this.fmt(this.getPoints(var1))));
               return true;
            } else {
               this.removePoints(var1, var4);
               this.econ.depositPlayer(var1, var5);
               var1.sendMessage(this.c("&a&l" + this.fmt(var4) + " &apuan satarak &e" + this.fmtMoney(var5) + " &akazandin!"));
               var1.playSound(var1.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0F, 1.5F);
               return true;
            }
         }
      }
   }

   private boolean handleGunluk(CommandSender var1) {
      if (!(var1 instanceof Player var2)) {
         var1.sendMessage(this.c("&cSadece oyuncular!"));
         return true;
      } else {
         String var3 = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
         String var4 = var2.getUniqueId().toString();
         String var5 = this.dailyConfig.getString(var4 + ".last-claim", "");
         if (var5.equals(var3)) {
            var2.sendMessage(this.c("&cBugun zaten odulunu aldin! Yarina bekle."));
            return true;
         } else {
            int var6 = this.getConfig().getInt("daily-reward.points", 50);
            this.addPoints(var2, var6);
            int var7 = this.dailyConfig.getInt(var4 + ".streak", 0);
            String var8 = LocalDate.now().minusDays(1L).format(DateTimeFormatter.ISO_LOCAL_DATE);
            var7 = var5.equals(var8) ? var7 + 1 : 1;
            this.dailyConfig.set(var4 + ".last-claim", var3);
            this.dailyConfig.set(var4 + ".streak", var7);
            this.saveDailyData();
            int var9 = this.getConfig().getInt("daily-reward.bonus-per-streak", 10) * Math.max(0, var7 - 1);
            if (var9 > 0) {
               this.addPoints(var2, var9);
               var2.sendMessage(this.c("&6&l* &e" + var7 + " gun seri! &a+" + this.fmt(var9) + " bonus puan!"));
            }

            var2.sendMessage(this.c("&6&l=== GUNLUK ODUL ==="));
            var2.sendMessage(this.c("&a+" + this.fmt(var6) + " puan"));
            var2.sendMessage(this.c("&7Seri: &e" + var7 + " gun"));
            var2.playSound(var2.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.0F);
            return true;
         }
      }
   }

   private boolean handleLeaderboard(CommandSender var1) {
      var1.sendMessage(this.c("&6&l=== PUAN LIDERLIK TABLOSU ==="));
      File var2 = new File(this.getDataFolder().getParentFile(), "PlayerPoints/storage.yml");
      if (!var2.exists()) {
         var1.sendMessage(this.c("&cVeritabani bulunamadi!"));
         return true;
      } else {
         YamlConfiguration var3 = YamlConfiguration.loadConfiguration(var2);
         ArrayList var4 = new ArrayList();
         if (var3.isConfigurationSection("players")) {
            for (String var6 : var3.getConfigurationSection("players").getKeys(false)) {
               int var7 = var3.getInt("players." + var6 + ".points", 0);
               if (var7 > 0) {
                  var4.add(new SimpleEntry<>(var6, var7));
               }
            }
         }

         var4.sort((var0, var1x) -> (Integer) ((java.util.Map.Entry) var1x).getValue() - (Integer) ((java.util.Map.Entry) var0).getValue());
         int var11 = Math.min(var4.size(), 10);

         for (int var12 = 0; var12 < var11; var12++) {
            Entry var13 = (Entry)var4.get(var12);
            String var8 = "Bilinmeyen";

            try {
               UUID var9 = UUID.fromString((String)var13.getKey());
               var8 = Bukkit.getOfflinePlayer(var9).getName();
               if (var8 == null) {
                  var8 = "Bilinmeyen";
               }
            } catch (Exception var10) {
            }

            String var14 = var12 == 0 ? "&6&l1." : (var12 == 1 ? "&f&l2." : (var12 == 2 ? "&c&l3." : "&7" + (var12 + 1) + "."));
            var1.sendMessage(this.c(var14 + " &e" + var8 + " &7- &a" + this.fmt((Integer) ((java.util.Map.Entry) var13).getValue()) + " puan"));
         }

         if (var11 == 0) {
            var1.sendMessage(this.c("&7Henuz puan kaydi yok."));
         }

         return true;
      }
   }

   private boolean handleTakas(CommandSender var1, String[] var2) {
      if (!(var1 instanceof Player var3)) {
         var1.sendMessage(this.c("&cSadece oyuncular!"));
         return true;
      } else if (var2.length == 0) {
         var3.sendMessage(this.c("&6&l=== TAKAS YARDIM ==="));
         var3.sendMessage(this.c("&e/takas <oyuncu> &7- Takas istegi gonder"));
         var3.sendMessage(this.c("&e/takas kabul &7- Gelen istegi kabul et"));
         var3.sendMessage(this.c("&e/takas iptal &7- Istegi iptal et"));
         return true;
      } else if (var2[0].equalsIgnoreCase("kabul")) {
         UUID var6 = this.pendingTrades.remove(var3.getUniqueId());
         if (var6 == null) {
            var3.sendMessage(this.c("&cBekleyen takas istegin yok!"));
            return true;
         } else {
            Player var5 = Bukkit.getPlayer(var6);
            if (var5 == null) {
               var3.sendMessage(this.c("&cKarsi taraf artik cevrimdisi!"));
               return true;
            } else {
               this.openTradeInventory(var3, var5);
               return true;
            }
         }
      } else if (var2[0].equalsIgnoreCase("iptal")) {
         if (this.pendingTrades.remove(var3.getUniqueId()) != null) {
            var3.sendMessage(this.c("&cTakas istegi iptal edildi."));
         } else {
            var3.sendMessage(this.c("&cBekleyen takas istegin yok!"));
         }

         return true;
      } else {
         Player var4 = Bukkit.getPlayer(var2[0]);
         if (var4 == null) {
            var3.sendMessage(this.c("&c" + var2[0] + " cevrimdisi!"));
            return true;
         } else if (var4.getUniqueId().equals(var3.getUniqueId())) {
            var3.sendMessage(this.c("&cKendinle takas yapamazsin!"));
            return true;
         } else {
            this.pendingTrades.put(var4.getUniqueId(), var3.getUniqueId());
            var3.sendMessage(this.c("&a&l" + var4.getName() + " &7adli oyuncuya takas istegi gonderildi!"));
            var4.sendMessage(this.c("&6&l* &e" + var3.getName() + " &7sana takas istegi gonderdi!"));
            var4.sendMessage(this.c("&7Kabul etmek icin: &e/takas kabul"));
            var4.playSound(var4.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 1.5F);
            return true;
         }
      }
   }

   private void openTradeInventory(Player var1, Player var2) {
      Inventory var3 = Bukkit.createInventory(null, 54, this.c("&6Takas: " + var1.getName() + " <-> " + var2.getName()));
      var3.setItem(
         4, this.createInfoItem(Material.ENDER_PEARL, "&e&lTAKAS", "&7Sol: " + var1.getName(), "&7Sag: " + var2.getName(), "", "&7Envanterinden item sec!")
      );
      var3.setItem(49, this.createInfoItem(Material.LIME_WOOL, "&a&lONAYLA", "&7Onaylamak icin tikla"));
      var3.setItem(50, this.createInfoItem(Material.RED_WOOL, "&c&lIPTAL", "&7Iptal icin tikla"));
      var1.openInventory(var3);
      var2.openInventory(var3);
   }

   @EventHandler
   public void onInteract(PlayerInteractEvent var1) {
      if (var1.getAction() == Action.RIGHT_CLICK_AIR || var1.getAction() == Action.RIGHT_CLICK_BLOCK) {
         if (var1.getHand() == EquipmentSlot.HAND) {
            Player var2 = var1.getPlayer();
            ItemStack var3 = var2.getInventory().getItemInMainHand();
            if (var3 != null && var3.getType() != Material.AIR) {
               int var4 = this.extractPointAmount(var3);
               if (var4 > 0) {
                  var1.setCancelled(true);
                  this.addPoints(var2, var4);
                  var3.setAmount(var3.getAmount() - 1);
                  var2.sendMessage(this.c("&a&l" + this.fmt(var4) + " &apuan hesabina eklendi!"));
                  var2.sendMessage(this.c("&7Yeni bakiyen: &e" + this.fmt(this.getPoints(var2))));
                  var2.playSound(var2.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0F, 1.5F);
               }
            }
         }
      }
   }

   @EventHandler
   public void onInventoryClick(InventoryClickEvent var1) {
      if (var1.getWhoClicked() instanceof Player) {
         String var2 = var1.getView().getTitle();
         if (var2.contains("TAKAS")) {
            var1.setCancelled(true);
            Player var3 = (Player)var1.getWhoClicked();
            int var4 = var1.getRawSlot();
            if (var4 == 49) {
               var3.sendMessage(this.c("&aTakas onaylandi!"));
               var3.closeInventory();
            } else if (var4 == 50) {
               var3.sendMessage(this.c("&cTakas iptal edildi."));
               var3.closeInventory();
            }
         }
      }
   }

   private int extractPointAmount(ItemStack var1) {
      if (var1 != null && var1.hasItemMeta()) {
         ItemMeta var2 = var1.getItemMeta();
         PersistentDataContainer var3 = var2.getPersistentDataContainer();
         Boolean var4 = (Boolean)var3.get(this.KEY_IS_POINT, PersistentDataType.BOOLEAN);
         if (var4 != null && var4) {
            Integer var5 = (Integer)var3.get(this.KEY_POINT_AMOUNT, PersistentDataType.INTEGER);
            if (var5 != null && var5 > 0) {
               return var5;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   private ItemStack createPointItem(int var1) {
      ItemStack var2 = new ItemStack(Material.PAPER);
      ItemMeta var3 = var2.getItemMeta();
      var3.setDisplayName(this.c("&b&lPuan: " + this.fmt(var1)));
      ArrayList var4 = new ArrayList();
      var4.add(this.c("&7Miktar: &e" + this.fmt(var1) + " puan"));
      var4.add("");
      var4.add(this.c("&7Kullanmak icin: &eSag tikla"));
      var4.add(this.c("&7Vermek icin: &e/edgepuan ver <oyuncu>"));
      var3.setLore(var4);
      var3.setEnchantmentGlintOverride(true);
      PersistentDataContainer var5 = var3.getPersistentDataContainer();
      var5.set(this.KEY_POINT_AMOUNT, PersistentDataType.INTEGER, var1);
      var5.set(this.KEY_IS_POINT, PersistentDataType.BOOLEAN, true);
      var2.setItemMeta(var3);
      return var2;
   }

   private ItemStack createInfoItem(Material var1, String var2, String... var3) {
      ItemStack var4 = new ItemStack(var1);
      ItemMeta var5 = var4.getItemMeta();
      var5.setDisplayName(this.c(var2));
      if (var3.length > 0) {
         ArrayList var6 = new ArrayList<>(Arrays.asList(var3));
         var5.setLore(var6);
      }

      var4.setItemMeta(var5);
      return var4;
   }

   private void sendHelp(Player var1) {
      var1.sendMessage(this.c("&6&l=== PUAN SISTEMI ==="));
      var1.sendMessage(this.c("&e/edgepuan bak &7- Bakiye goster"));
      var1.sendMessage(this.c("&e/edgepuan cek <miktar> &7- Puan cek (item olarak)"));
      var1.sendMessage(this.c("&e/edgepuan ver <oyuncu> <miktar> &7- Puan gonder"));
      var1.sendMessage(this.c("&e/edgepuan alis <1-3> &7- Para ile puan satin al"));
      var1.sendMessage(this.c("&e/edgepuan satis <1-3> &7- Puan sat para kazan"));
      var1.sendMessage(this.c("&e/gunluk &7- Gunluk odulunu al"));
      var1.sendMessage(this.c("&e/edgepuanliste &7- Liderlik tablosu"));
      var1.sendMessage(this.c("&e/takas <oyuncu> &7- Takas istegi gonder"));
      var1.sendMessage(this.c("&7Iteme &esag tikla&7: Puanini hesabina ekle"));
   }

   private String fmt(int var1) {
      return NumberFormat.getNumberInstance(new Locale("tr", "TR")).format((long)var1);
   }

   private String fmtMoney(double var1) {
      NumberFormat var3 = NumberFormat.getNumberInstance(new Locale("tr", "TR"));
      var3.setMaximumFractionDigits(0);
      return var3.format(var1) + " TL";
   }

   private String c(String var1) {
      return ChatColor.translateAlternateColorCodes('&', var1);
   }

   public List<String> onTabComplete(CommandSender var1, Command var2, String var3, String[] var4) {
      ArrayList var5 = new ArrayList();
      if (var2.getName().equalsIgnoreCase("puan")) {
         if (var4.length == 1) {
            for (String var7 : Arrays.asList("bak", "cek", "ver", "alis", "satis")) {
               if (var7.startsWith(var4[0].toLowerCase())) {
                  var5.add(var7);
               }
            }
         } else if (var4.length == 2 && (var4[0].equalsIgnoreCase("ver") || var4[0].equalsIgnoreCase("alis") || var4[0].equalsIgnoreCase("satis"))) {
            if (var4[0].equalsIgnoreCase("ver")) {
               for (Player var12 : Bukkit.getOnlinePlayers()) {
                  if (var12.getName().toLowerCase().startsWith(var4[1].toLowerCase())) {
                     var5.add(var12.getName());
                  }
               }
            } else {
               for (int var9 = 1; var9 <= 3; var9++) {
                  if (String.valueOf(var9).startsWith(var4[1])) {
                     var5.add(String.valueOf(var9));
                  }
               }
            }
         }
      } else if (var2.getName().equalsIgnoreCase("takas") && var4.length == 1) {
         for (String var13 : Arrays.asList("kabul", "iptal")) {
            if (var13.startsWith(var4[0].toLowerCase())) {
               var5.add(var13);
            }
         }

         for (Player var14 : Bukkit.getOnlinePlayers()) {
            if (var14.getName().toLowerCase().startsWith(var4[0].toLowerCase())) {
               var5.add(var14.getName());
            }
         }
      }

      return var5;
   }
}
