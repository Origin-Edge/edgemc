package com.edge.shop;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Consumer;
import net.milkbowl.vault.economy.Economy;
import org.black_ixx.playerpoints.PlayerPoints;
import org.black_ixx.playerpoints.PlayerPointsAPI;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.block.ShulkerBox;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public class EdgeShop extends JavaPlugin implements Listener, CommandExecutor, TabCompleter {
   private Economy econ;
   private PlayerPointsAPI pointsApi;
   private YamlConfiguration worthConfig;
   private File ordersFile;
   private YamlConfiguration orders;
   private File cdFile;
   private YamlConfiguration cds;
   private int nextId = 1;
   private final Map<UUID, Consumer<String>> chatHandlers = new HashMap<>();
   private final List<Material> smartItems = new ArrayList<>();

   public void onEnable() {
      RegisteredServiceProvider var1 = this.getServer().getServicesManager().getRegistration(Economy.class);
      if (var1 != null) {
         this.econ = (Economy)var1.getProvider();
      }

      if (this.econ == null) {
         this.getLogger().warning("Vault economy bulunamadi!");
      }

      PlayerPoints var2 = (PlayerPoints)this.getServer().getPluginManager().getPlugin("PlayerPoints");
      if (var2 != null) {
         this.pointsApi = var2.getAPI();
      } else {
         this.getLogger().warning("PlayerPoints bulunamadi!");
      }

      File var3 = new File(this.getServer().getPluginsFolder(), "Essentials/worth.yml");
      if (var3.exists()) {
         this.worthConfig = YamlConfiguration.loadConfiguration(var3);
      } else {
         this.worthConfig = new YamlConfiguration();
         this.getLogger().warning("Essentials worth.yml bulunamadi!");
      }

      this.saveDefaultConfig();
      this.loadSmartItems();
      this.ordersFile = new File(this.getDataFolder(), "orders.yml");
      if (!this.ordersFile.exists()) {
         this.getDataFolder().mkdirs();

         try {
            this.ordersFile.createNewFile();
         } catch (IOException var12) {
         }
      }

      this.orders = YamlConfiguration.loadConfiguration(this.ordersFile);
      ConfigurationSection var4 = this.orders.getConfigurationSection("orders");
      if (var4 != null) {
         for (String var6 : var4.getKeys(false)) {
            try {
               this.nextId = Math.max(this.nextId, Integer.parseInt(var6) + 1);
            } catch (NumberFormatException var11) {
            }
         }
      }

      this.cdFile = new File(this.getDataFolder(), "cooldowns.yml");
      if (!this.cdFile.exists()) {
         try {
            this.cdFile.createNewFile();
         } catch (IOException var10) {
         }
      }

      this.cds = YamlConfiguration.loadConfiguration(this.cdFile);
      this.getServer().getPluginManager().registerEvents(this, this);

      for (String var8 : new String[]{"magaza", "shop", "claimaleti", "sat", "order", "akilliorder", "edgebal", "edgebaltop", "edgepay"}) {
         PluginCommand var9 = this.getCommand(var8);
         if (var9 != null) {
            var9.setExecutor(this);
            var9.setTabCompleter(this);
         }
      }

      this.getLogger().info("EdgeShop v4.0 enabled. Kategorili Magaza + Sat + Siparis GUI + Akilli GUI.");
   }

   public void onDisable() {
      this.saveData();
   }

   private void saveData() {
      try {
         this.orders.save(this.ordersFile);
      } catch (IOException var3) {
         var3.printStackTrace();
      }

      try {
         this.cds.save(this.cdFile);
      } catch (IOException var2) {
         var2.printStackTrace();
      }
   }

   private void loadSmartItems() {
      this.smartItems.clear();

      for (String var2 : this.getConfig().getStringList("smart-items")) {
         Material var3 = Material.matchMaterial(var2.toUpperCase());
         if (var3 != null && !var3.isAir() && this.getWorth(var3) > 0.0) {
            this.smartItems.add(var3);
         }
      }
   }

   double getWorth(Material var1) {
      if (this.worthConfig == null) {
         return 0.0;
      } else {
         ConfigurationSection var2 = this.worthConfig.getConfigurationSection("worth");
         if (var2 == null) {
            return 0.0;
         } else {
            String var3 = var1.name().toLowerCase();
            if (var2.contains(var3)) {
               return var2.getDouble(var3);
            } else {
               String var4 = var3.replace("_", "");
               return var2.contains(var4) ? var2.getDouble(var4) : 0.0;
            }
         }
      }
   }

   boolean isShulkerBox(Material var1) {
      return var1 == Material.SHULKER_BOX || var1.name().endsWith("_SHULKER_BOX");
   }

   boolean cmdSell(Player var1, String[] var2) {
      PlayerInventory var3 = var1.getInventory();
      double var4 = 0.0;
      int var6 = 0;
      ArrayList var7 = new ArrayList();
      Material var8 = null;
      if (var2.length >= 1) {
         var8 = Material.matchMaterial(var2[0].toUpperCase());
         if (var8 == null) {
            var1.sendMessage(ChatColor.RED + "Bilinmeyen esya: " + var2[0]);
            return true;
         }
      }

      for (int var9 = 0; var9 < var3.getSize(); var9++) {
         ItemStack var10 = var3.getItem(var9);
         if (var10 != null && var10.getType() != Material.AIR) {
            Material var11 = var10.getType();
            if (var8 == null || var11 == var8 || this.isShulkerBox(var11)) {
               if (!this.isShulkerBox(var11)) {
                  double var25 = this.getWorth(var11);
                  if (!(var25 <= 0.0)) {
                     double var26 = var25 * var10.getAmount();
                     var4 += var26;
                     var6 += var10.getAmount();
                     var7.add("" + ChatColor.GRAY + var10.getAmount() + "x " + var11.name() + " = " + ChatColor.GOLD + this.fmt(var26));
                     var3.setItem(var9, null);
                  }
               } else if (var10.getItemMeta() instanceof BlockStateMeta) {
                  BlockStateMeta var12 = (BlockStateMeta)var10.getItemMeta();
                  if (var12.getBlockState() instanceof ShulkerBox) {
                     ShulkerBox var13 = (ShulkerBox)var12.getBlockState();
                     double var14 = 0.0;
                     int var16 = 0;

                     for (ItemStack var20 : var13.getInventory().getContents()) {
                        if (var20 != null && var20.getType() != Material.AIR) {
                           double var21 = this.getWorth(var20.getType());
                           if (var21 > 0.0) {
                              var14 += var21 * var20.getAmount();
                              var16 += var20.getAmount();
                           }
                        }
                     }

                     if (var14 > 0.0) {
                        var13.getInventory().clear();
                        var12.setBlockState(var13);
                        var10.setItemMeta(var12);
                        var4 += var14;
                        var6 += var16;
                        var7.add(ChatColor.GRAY + "Shulker ici: " + var16 + " item = " + ChatColor.GOLD + this.fmt(var14));
                     }
                  }
               }
            }
         }
      }

      if (var4 > 0.0) {
         this.econ.depositPlayer(var1, var4);
         var1.sendMessage(ChatColor.GREEN + "Toplam " + var6 + " item satildi: " + ChatColor.GOLD + this.fmt(var4) + " EdgePara");
         var1.sendMessage(ChatColor.GRAY + "Shulker kutulari geri dondu (icerik satildi).");

         for (String var24 : (Iterable<String>) (Iterable<?>) (var7)) {
            var1.sendMessage(var24);
         }
      } else {
         var1.sendMessage(ChatColor.RED + "Satinacak degerli item bulunamadi.");
      }

      return true;
   }

   boolean cmdOrder(Player var1, String[] var2) {
      if (var2.length == 0 || var2[0].equalsIgnoreCase("listesi") || var2[0].equalsIgnoreCase("list") || var2[0].equalsIgnoreCase("gui")) {
         this.openOrderListGUI(var1, 0);
         return true;
      } else if (var2[0].equalsIgnoreCase("yardim") || var2[0].equalsIgnoreCase("?")) {
         this.sendOrderHelp(var1);
         return true;
      } else if (!var2[0].equalsIgnoreCase("ac") && !var2[0].equalsIgnoreCase("create")) {
         if (!var2[0].equalsIgnoreCase("doldur") && !var2[0].equalsIgnoreCase("fill")) {
            if (!var2[0].equalsIgnoreCase("al") && !var2[0].equalsIgnoreCase("pickup")) {
               if (!var2[0].equalsIgnoreCase("iptal") && !var2[0].equalsIgnoreCase("cancel")) {
                  if (!var2[0].equalsIgnoreCase("listem") && !var2[0].equalsIgnoreCase("mine")) {
                     var1.sendMessage(ChatColor.RED + "Bilinmeyen alt komut. /order yardim");
                     return true;
                  } else {
                     ConfigurationSection var20 = this.orders.getConfigurationSection("orders");
                     if (var20 == null) {
                        var1.sendMessage(ChatColor.YELLOW + "Siparisin yok.");
                        return true;
                     } else {
                        String var21 = var1.getUniqueId().toString();
                        var1.sendMessage(ChatColor.GOLD + "=== Siparislerin ===");

                        for (String var6 : var20.getKeys(false)) {
                           if (var21.equals(var20.getString(var6 + ".creator"))) {
                              String var7 = var20.getString(var6 + ".status");
                              String var8 = var20.getString(var6 + ".material");
                              int var9 = var20.getInt(var6 + ".amount");
                              double var10 = var20.getDouble(var6 + ".price");
                              ChatColor var12;
                              if ("active".equals(var7)) {
                                 var12 = ChatColor.GREEN;
                              } else if ("fulfilled".equals(var7)) {
                                 var12 = ChatColor.AQUA;
                              } else {
                                 var12 = ChatColor.RED;
                              }

                              var1.sendMessage(var12 + "#" + var6 + ChatColor.GRAY + " | " + var9 + "x " + var8 + " | " + this.fmt(var10) + " EP | " + var7);
                           }
                        }

                        return true;
                     }
                  }
               } else if (var2.length < 2) {
                  var1.sendMessage(ChatColor.RED + "Kullanim: /order iptal <id>");
                  return true;
               } else {
                  try {
                     int var19 = Integer.parseInt(var2[1]);
                     return this.cancelOrder(var1, var19);
                  } catch (NumberFormatException var13) {
                     var1.sendMessage(ChatColor.RED + "Gecersiz ID.");
                     return true;
                  }
               }
            } else if (var2.length < 2) {
               var1.sendMessage(ChatColor.RED + "Kullanim: /order al <id>");
               return true;
            } else {
               try {
                  int var18 = Integer.parseInt(var2[1]);
                  return this.pickupOrder(var1, var18);
               } catch (NumberFormatException var14) {
                  var1.sendMessage(ChatColor.RED + "Gecersiz ID.");
                  return true;
               }
            }
         } else if (var2.length < 2) {
            var1.sendMessage(ChatColor.RED + "Kullanim: /order doldur <id>");
            return true;
         } else {
            try {
               int var17 = Integer.parseInt(var2[1]);
               return this.fillOrder(var1, var17);
            } catch (NumberFormatException var15) {
               var1.sendMessage(ChatColor.RED + "Gecersiz ID.");
               return true;
            }
         }
      } else if (var2.length < 4) {
         var1.sendMessage(ChatColor.RED + "Kullanim: /order ac <esya> <adet> <fiyat>");
         return true;
      } else {
         Material var3 = Material.matchMaterial(var2[1].toUpperCase());
         if (var3 != null && !var3.isAir()) {
            try {
               int var4 = Integer.parseInt(var2[2]);
               double var5 = Double.parseDouble(var2[3]);
               return this.createOrder(var1, var3, var4, var5);
            } catch (NumberFormatException var16) {
               var1.sendMessage(ChatColor.RED + "Sayi gecerli degil.");
               return true;
            }
         } else {
            var1.sendMessage(ChatColor.RED + "Bilinmeyen esya: " + var2[1]);
            return true;
         }
      }
   }

   void sendOrderHelp(Player var1) {
      var1.sendMessage(ChatColor.YELLOW + "=== Siparis Sistemi ===");
      var1.sendMessage(ChatColor.YELLOW + "/order" + ChatColor.GRAY + " - Siparismenusunu ac (GUI)");
      var1.sendMessage(ChatColor.YELLOW + "/order ac <esya> <adet> <fiyat>" + ChatColor.GRAY + " - Siparis ac");
      var1.sendMessage(ChatColor.YELLOW + "/order doldur <id>" + ChatColor.GRAY + " - Siparis doldur");
      var1.sendMessage(ChatColor.YELLOW + "/order al <id>" + ChatColor.GRAY + " - Teslim al");
      var1.sendMessage(ChatColor.YELLOW + "/order iptal <id>" + ChatColor.GRAY + " - Siparis iptal");
      var1.sendMessage(ChatColor.YELLOW + "/order listem" + ChatColor.GRAY + " - Siparislerim");
   }

   boolean createOrder(Player var1, Material var2, int var3, double var4) {
      if (var3 <= 0) {
         var1.sendMessage(ChatColor.RED + "Adet 0'dan buyuk olmali.");
         return false;
      } else if (var4 <= 0.0) {
         var1.sendMessage(ChatColor.RED + "Fiyat 0'dan buyuk olmali.");
         return false;
      } else {
         double var6 = this.econ.getBalance(var1);
         if (var6 < var4) {
            var1.sendMessage(ChatColor.RED + "Yetersiz bakiye. Gerekli: " + this.fmt(var4) + " EdgePara");
            return false;
         } else {
            this.econ.withdrawPlayer(var1, var4);
            int var8 = this.nextId++;
            String var9 = "orders." + var8;
            this.orders.set(var9 + ".creator", var1.getUniqueId().toString());
            this.orders.set(var9 + ".creator-name", var1.getName());
            this.orders.set(var9 + ".material", var2.name());
            this.orders.set(var9 + ".amount", var3);
            this.orders.set(var9 + ".price", var4);
            this.orders.set(var9 + ".status", "active");
            this.orders.set(var9 + ".created", System.currentTimeMillis());
            this.saveData();
            var1.sendMessage(
               ChatColor.GREEN + "Siparis #" + var8 + " olusturuldu! " + var3 + "x " + var2.name() + " icin " + this.fmt(var4) + " EdgePara odenecek."
            );
            var1.sendMessage(ChatColor.GRAY + "Paran donduruldu. Baskalari doldurabilir.");
            return true;
         }
      }
   }

   boolean fillOrder(Player var1, int var2) {
      String var3 = "orders." + var2;
      if (!this.orders.contains(var3)) {
         var1.sendMessage(ChatColor.RED + "Siparis #" + var2 + " bulunamadi.");
         return false;
      } else if (!"active".equals(this.orders.getString(var3 + ".status"))) {
         var1.sendMessage(ChatColor.RED + "Bu siparis aktif degil.");
         return false;
      } else {
         String var4 = this.orders.getString(var3 + ".material");
         int var5 = this.orders.getInt(var3 + ".amount");
         double var6 = this.orders.getDouble(var3 + ".price");
         Material var8 = Material.matchMaterial(var4);
         if (var8 == null) {
            var1.sendMessage(ChatColor.RED + "Esya cozulemedi.");
            return false;
         } else {
            String var9 = this.orders.getString(var3 + ".creator");
            if (var9.equals(var1.getUniqueId().toString())) {
               var1.sendMessage(ChatColor.RED + "Kendi siparisini dolduramazsin.");
               return false;
            } else {
               int var10 = 0;
               PlayerInventory var11 = var1.getInventory();

               for (ItemStack var15 : var11.getContents()) {
                  if (var15 != null && var15.getType() == var8) {
                     var10 += var15.getAmount();
                  }
               }

               if (var10 < var5) {
                  var1.sendMessage(ChatColor.RED + "Yetersiz! " + var5 + "x " + var4 + " gerekiyor, sende " + var10 + " var.");
                  return false;
               } else {
                  int var16 = var5;

                  for (int var17 = 0; var17 < var11.getSize() && var16 > 0; var17++) {
                     ItemStack var19 = var11.getItem(var17);
                     if (var19 != null && var19.getType() == var8) {
                        int var21 = Math.min(var16, var19.getAmount());
                        if (var21 >= var19.getAmount()) {
                           var11.setItem(var17, null);
                        } else {
                           var19.setAmount(var19.getAmount() - var21);
                        }

                        var16 -= var21;
                     }
                  }

                  this.econ.depositPlayer(var1, var6);
                  this.orders.set(var3 + ".status", "fulfilled");
                  this.orders.set(var3 + ".fulfilled-by", var1.getUniqueId().toString());
                  this.orders.set(var3 + ".fulfilled-by-name", var1.getName());
                  this.saveData();
                  var1.sendMessage(ChatColor.GREEN + "Siparis #" + var2 + " dolduruldu! " + this.fmt(var6) + " EdgePara kazandin.");
                  String var18 = this.orders.getString(var3 + ".creator");
                  Player var20 = this.getServer().getPlayer(UUID.fromString(var18));
                  if (var20 != null) {
                     var20.sendMessage(ChatColor.GREEN + "Siparis #" + var2 + " dolduruldu! " + var5 + "x " + var4 + " almak icin: /order al " + var2);
                  }

                  return true;
               }
            }
         }
      }
   }

   boolean pickupOrder(Player var1, int var2) {
      String var3 = "orders." + var2;
      if (!this.orders.contains(var3)) {
         var1.sendMessage(ChatColor.RED + "Siparis bulunamadi.");
         return false;
      } else {
         String var4 = this.orders.getString(var3 + ".creator");
         if (!var4.equals(var1.getUniqueId().toString())) {
            var1.sendMessage(ChatColor.RED + "Bu senin siparisin degil.");
            return false;
         } else if (!"fulfilled".equals(this.orders.getString(var3 + ".status"))) {
            var1.sendMessage(ChatColor.RED + "Bu siparis henüz doldurulmadi.");
            return false;
         } else {
            String var5 = this.orders.getString(var3 + ".material");
            int var6 = this.orders.getInt(var3 + ".amount");
            Material var7 = Material.matchMaterial(var5);
            int var8 = var6;
            int var9 = var7.getMaxStackSize();

            while (var8 > 0) {
               int var10 = Math.min(var8, var9);
               HashMap var11 = var1.getInventory().addItem(new ItemStack[]{new ItemStack(var7, var10)});
               int var12 = 0;

               for (ItemStack var14 : (Iterable<ItemStack>) (Iterable<?>) (var11.values())) {
                  var12 += var14.getAmount();
               }

               if (var12 > 0) {
                  var1.sendMessage(ChatColor.RED + "Envanterin dolu! Bos yer acip tekrar dene. Kalan: " + (var8 - var10 - var12));
                  return false;
               }

               var8 -= var10;
            }

            this.orders.set(var3 + ".status", "completed");
            this.saveData();
            var1.sendMessage(ChatColor.GREEN + "Siparis #" + var2 + " teslim alindi! " + var6 + "x " + var5);
            return true;
         }
      }
   }

   boolean cancelOrder(Player var1, int var2) {
      String var3 = "orders." + var2;
      if (!this.orders.contains(var3)) {
         var1.sendMessage(ChatColor.RED + "Siparis bulunamadi.");
         return false;
      } else {
         String var4 = this.orders.getString(var3 + ".creator");
         if (!var4.equals(var1.getUniqueId().toString())) {
            var1.sendMessage(ChatColor.RED + "Bu senin siparisin degil.");
            return false;
         } else if (!"active".equals(this.orders.getString(var3 + ".status"))) {
            var1.sendMessage(ChatColor.RED + "Aktif olmayan siparis iptal edilemez.");
            return false;
         } else {
            double var5 = this.orders.getDouble(var3 + ".price");
            this.econ.depositPlayer(var1, var5);
            this.orders.set(var3 + ".status", "cancelled");
            this.saveData();
            var1.sendMessage(ChatColor.GREEN + "Siparis #" + var2 + " iptal edildi. " + this.fmt(var5) + " EdgePara iade edildi.");
            return true;
         }
      }
   }

   void openOrderListGUI(Player var1, int var2) {
      EdgeShop.OrderListHolder var3 = new EdgeShop.OrderListHolder();
      var3.page = var2;
      Inventory var4 = Bukkit.createInventory(var3, 54, ChatColor.DARK_GREEN + "Siparisler - Sayfa " + (var2 + 1));
      var3.inv = var4;
      this.fillBorder(var4);
      ConfigurationSection var5 = this.orders.getConfigurationSection("orders");
      ArrayList var6 = new ArrayList();
      ArrayList var7 = new ArrayList();
      if (var5 != null) {
         String var8 = var1.getUniqueId().toString();

         for (String var10 : var5.getKeys(false)) {
            String var11 = var5.getString(var10 + ".status");
            if ("active".equals(var11)) {
               var6.add(var10);
            } else if ("fulfilled".equals(var11) && var8.equals(var5.getString(var10 + ".creator"))) {
               var7.add(var10);
            }
         }
      }

      Collections.sort(var6, (var0, var1x) -> Integer.compare(Integer.parseInt((String) var0), Integer.parseInt((String) var1x)));
      Collections.sort(var7, (var0, var1x) -> Integer.compare(Integer.parseInt((String) var0), Integer.parseInt((String) var1x)));
      byte var24 = 45;
      int var25 = var6.size() + var7.size();
      int var26 = Math.max(0, (var25 - 1) / var24);
      if (var2 > var26) {
         var2 = var26;
      }

      var3.page = var2;
      int var27 = 0;

      for (int var12 = var2 * var24; var12 < var6.size() && var27 < var24; var27++) {
         String var13 = (String)var6.get(var12);
         String var14 = "orders." + var13;
         String var15 = var5.getString(var14 + ".material");
         int var16 = var5.getInt(var14 + ".amount");
         double var17 = var5.getDouble(var14 + ".price");
         String var19 = var5.getString(var14 + ".creator-name");
         if (var15 != null) {
            Material var20 = Material.matchMaterial(var15);
            ItemStack var21 = new ItemStack(var20 != null ? var20 : Material.PAPER, Math.min(var16, var20 != null ? var20.getMaxStackSize() : 64));
            ItemMeta var22 = var21.getItemMeta();
            var22.setDisplayName(ChatColor.GOLD + "#" + var13);
            ArrayList var23 = new ArrayList();
            var23.add(ChatColor.YELLOW + "Mal: " + ChatColor.WHITE + var16 + "x " + var15);
            var23.add(ChatColor.YELLOW + "Odul: " + ChatColor.WHITE + this.fmt(var17) + " EdgePara");
            var23.add(ChatColor.YELLOW + "Olusturan: " + ChatColor.AQUA + var19);
            var23.add("");
            var23.add(ChatColor.GREEN + ">> Tikla ve doldur! <<");
            var22.setLore(var23);
            var21.setItemMeta(var22);
            var4.setItem(var27, var21);
         }

         var12++;
      }

      for (int var28 = 0; var28 < var7.size() && var27 < var24; var27++) {
         String var29 = (String)var7.get(var28);
         String var30 = "orders." + var29;
         String var31 = var5.getString(var30 + ".material");
         int var32 = var5.getInt(var30 + ".amount");
         if (var31 != null) {
            Material var18 = Material.matchMaterial(var31);
            ItemStack var33 = new ItemStack(var18 != null ? var18 : Material.PAPER, Math.min(var32, var18 != null ? var18.getMaxStackSize() : 64));
            ItemMeta var34 = var33.getItemMeta();
            var34.setDisplayName(ChatColor.AQUA + "Hazir Siparis #" + var29);
            ArrayList var35 = new ArrayList();
            var35.add(ChatColor.YELLOW + "Mal: " + ChatColor.WHITE + var32 + "x " + var31);
            var35.add(ChatColor.GREEN + "Dolduruldu! Tikla ve teslim al.");
            var34.setLore(var35);
            var33.setItemMeta(var34);
            var4.setItem(var27, var33);
         }

         var28++;
      }

      if (var2 > 0) {
         var4.setItem(45, this.makeButton(Material.ARROW, ChatColor.YELLOW + "< Onceki Sayfa", null));
      }

      var4.setItem(49, this.makeButton(Material.WRITABLE_BOOK, ChatColor.GOLD + "Siparis Olustur", Arrays.asList(ChatColor.GRAY + "Yeni siparis ac")));
      if (var2 < var26) {
         var4.setItem(53, this.makeButton(Material.ARROW, ChatColor.YELLOW + "Sonraki Sayfa >", null));
      }

      var1.openInventory(var4);
   }

   void openOrderCreateGUI(Player var1, Material var2, int var3, double var4) {
      EdgeShop.OrderCreateHolder var6 = new EdgeShop.OrderCreateHolder();
      var6.material = var2;
      var6.amount = var3;
      var6.price = var4;
      Inventory var7 = Bukkit.createInventory(var6, 54, ChatColor.DARK_GREEN + "Siparis Olustur");
      var6.inv = var7;
      this.fillBorder(var7);
      var7.setItem(10, this.makeButton(Material.RED_STAINED_GLASS_PANE, ChatColor.RED + "-64", Arrays.asList(ChatColor.GRAY + "Adet azalt")));
      var7.setItem(11, this.makeButton(Material.RED_STAINED_GLASS_PANE, ChatColor.RED + "-8", Arrays.asList(ChatColor.GRAY + "Adet azalt")));
      var7.setItem(12, this.makeButton(Material.RED_STAINED_GLASS_PANE, ChatColor.RED + "-1", Arrays.asList(ChatColor.GRAY + "Adet azalt")));
      this.updateCreateTemplate(var7, var6);
      var7.setItem(14, this.makeButton(Material.GREEN_STAINED_GLASS_PANE, ChatColor.GREEN + "+1", Arrays.asList(ChatColor.GRAY + "Adet artir")));
      var7.setItem(15, this.makeButton(Material.GREEN_STAINED_GLASS_PANE, ChatColor.GREEN + "+8", Arrays.asList(ChatColor.GRAY + "Adet artir")));
      var7.setItem(16, this.makeButton(Material.GREEN_STAINED_GLASS_PANE, ChatColor.GREEN + "+64", Arrays.asList(ChatColor.GRAY + "Adet artir")));
      this.updateCreateAmount(var7, var6);
      var7.setItem(27, this.makeButton(Material.RED_DYE, ChatColor.RED + "-1000", Arrays.asList(ChatColor.GRAY + "Fiyat azalt")));
      var7.setItem(28, this.makeButton(Material.RED_DYE, ChatColor.RED + "-100", Arrays.asList(ChatColor.GRAY + "Fiyat azalt")));
      var7.setItem(29, this.makeButton(Material.RED_DYE, ChatColor.RED + "-10", Arrays.asList(ChatColor.GRAY + "Fiyat azalt")));
      var7.setItem(30, this.makeButton(Material.RED_DYE, ChatColor.RED + "-1", Arrays.asList(ChatColor.GRAY + "Fiyat azalt")));
      this.updateCreatePrice(var7, var6);
      var7.setItem(32, this.makeButton(Material.LIME_DYE, ChatColor.GREEN + "+1", Arrays.asList(ChatColor.GRAY + "Fiyat artir")));
      var7.setItem(33, this.makeButton(Material.LIME_DYE, ChatColor.GREEN + "+10", Arrays.asList(ChatColor.GRAY + "Fiyat artir")));
      var7.setItem(34, this.makeButton(Material.LIME_DYE, ChatColor.GREEN + "+100", Arrays.asList(ChatColor.GRAY + "Fiyat artir")));
      var7.setItem(35, this.makeButton(Material.LIME_DYE, ChatColor.GREEN + "+1000", Arrays.asList(ChatColor.GRAY + "Fiyat artir")));
      var7.setItem(
         40,
         this.makeButton(
            Material.EMERALD,
            "" + ChatColor.GREEN + ChatColor.BOLD + "Onayla & Olustur",
            Arrays.asList(ChatColor.GRAY + "Paran dondurulur", ChatColor.GRAY + "Baskalari doldurabilir")
         )
      );
      var7.setItem(45, this.makeButton(Material.BOOK, ChatColor.AQUA + "Mal Ara", Arrays.asList(ChatColor.GRAY + "Chat'e mal adi yaz")));
      var7.setItem(49, this.makeButton(Material.BARRIER, ChatColor.RED + "Geri", Arrays.asList(ChatColor.GRAY + "Listeye don")));
      var7.setItem(53, this.makeButton(Material.RED_WOOL, ChatColor.RED + "Iptal", Arrays.asList(ChatColor.GRAY + "Kapat")));
      var1.openInventory(var7);
   }

   void updateCreateTemplate(Inventory var1, EdgeShop.OrderCreateHolder var2) {
      if (var2.material == null) {
         var1.setItem(
            13,
            this.makeButton(
               Material.BARRIER,
               ChatColor.RED + "Mal Sec",
               Arrays.asList(ChatColor.GRAY + "Shift-tikla envanterinden bir mal", ChatColor.GRAY + "ya da 'Mal Ara' ile isim yaz")
            )
         );
      } else {
         ItemStack var3 = new ItemStack(var2.material, Math.min(64, var2.amount));
         ItemMeta var4 = var3.getItemMeta();
         var4.setDisplayName(ChatColor.GOLD + var2.material.name());
         ArrayList var5 = new ArrayList();
         var5.add(ChatColor.YELLOW + "Sectigin mal");
         var5.add(ChatColor.GRAY + "Adet ayarla +/- ile");
         var4.setLore(var5);
         var3.setItemMeta(var4);
         var1.setItem(13, var3);
      }
   }

   void updateCreateAmount(Inventory var1, EdgeShop.OrderCreateHolder var2) {
      var1.setItem(22, this.makeButton(Material.PAPER, ChatColor.YELLOW + "Adet: " + ChatColor.WHITE + var2.amount, null));
      this.updateCreateTemplate(var1, var2);
   }

   void updateCreatePrice(Inventory var1, EdgeShop.OrderCreateHolder var2) {
      var1.setItem(31, this.makeButton(Material.GOLD_NUGGET, ChatColor.YELLOW + "Fiyat: " + ChatColor.WHITE + this.fmt(var2.price) + " EdgePara", null));
   }

   String fmt(double var1) {
      return String.format("%.2f", var1);
   }

   ItemStack makeButton(Material var1, String var2, List<String> var3) {
      ItemStack var4 = new ItemStack(var1);
      ItemMeta var5 = var4.getItemMeta();
      var5.setDisplayName(var2);
      if (var3 != null) {
         var5.setLore(var3);
      }

      var4.setItemMeta(var5);
      return var4;
   }

   void fillBorder(Inventory var1) {
      ItemStack var2 = this.makeButton(Material.BLACK_STAINED_GLASS_PANE, "", null);

      for (int var3 = 0; var3 < var1.getSize(); var3++) {
         if (var1.getItem(var3) == null) {
            var1.setItem(var3, var2);
         }
      }
   }

   void openSmartGUI(Player var1, int var2) {
      byte var3 = 45;
      int var4 = Math.max(0, (this.smartItems.size() - 1) / var3);
      if (var2 > var4) {
         var2 = var4;
      }

      if (var2 < 0) {
         var2 = 0;
      }

      EdgeShop.SmartHolder var5 = new EdgeShop.SmartHolder();
      var5.page = var2;
      Inventory var6 = Bukkit.createInventory(var5, 54, ChatColor.DARK_PURPLE + "Akıllı Siparis - Sayfa " + (var2 + 1));
      var5.inv = var6;
      this.fillBorder(var6);
      int var7 = 0;

      for (int var8 = var2 * var3; var8 < this.smartItems.size() && var7 < var3; var7++) {
         Material var9 = this.smartItems.get(var8);
         double var10 = this.getWorth(var9);
         double var12 = var10 * 1.25;
         ItemStack var14 = new ItemStack(var9, 1);
         ItemMeta var15 = var14.getItemMeta();
         var15.setDisplayName(ChatColor.LIGHT_PURPLE + var9.name());
         ArrayList var16 = new ArrayList();
         var16.add(ChatColor.YELLOW + "1x: " + ChatColor.WHITE + this.fmt(var12) + " EdgePara");
         var16.add(ChatColor.YELLOW + "1 stack: " + ChatColor.WHITE + this.fmt(var12 * var9.getMaxStackSize()) + " EdgePara");
         var16.add("");
         var16.add(ChatColor.GREEN + "Sol-tikla: 1 al");
         var16.add(ChatColor.GREEN + "Shift-tikla: 1 stack al");
         var15.setLore(var16);
         var14.setItemMeta(var15);
         var6.setItem(var7, var14);
         var8++;
      }

      if (var2 > 0) {
         var6.setItem(45, this.makeButton(Material.ARROW, ChatColor.YELLOW + "< Onceki Sayfa", null));
      }

      var6.setItem(
         49, this.makeButton(Material.NETHER_STAR, ChatColor.GOLD + "Akıllı Siparis", Arrays.asList(ChatColor.GRAY + "Sat fiyatinin %25 zamli aninda alim"))
      );
      if (var2 < var4) {
         var6.setItem(53, this.makeButton(Material.ARROW, ChatColor.YELLOW + "Sonraki Sayfa >", null));
      }

      var1.openInventory(var6);
   }

   boolean cmdSmart(Player var1, String[] var2) {
      if (var2.length == 0) {
         this.openSmartGUI(var1, 0);
         return true;
      } else {
         Material var3 = Material.matchMaterial(var2[0].toUpperCase());
         if (var3 != null && !var3.isAir()) {
            double var4 = this.getWorth(var3);
            if (var4 <= 0.0) {
               var1.sendMessage(ChatColor.RED + "Bu esyanin /sat degeri yok.");
               return true;
            } else if (var2.length == 1) {
               var1.sendMessage(ChatColor.YELLOW + "1x " + var3.name() + " = " + this.fmt(var4 * 1.25) + " EdgePara (akilli fiyat)");
               var1.sendMessage(ChatColor.GRAY + "/akilliorder " + var3.name() + " <adet> ile satin al.");
               return true;
            } else {
               int var6;
               try {
                  var6 = Integer.parseInt(var2[1]);
               } catch (NumberFormatException var19) {
                  var1.sendMessage(ChatColor.RED + "Miktar sayi degil.");
                  return true;
               }

               if (var6 <= 0) {
                  var1.sendMessage(ChatColor.RED + "Miktar 0'dan buyuk olmali.");
                  return true;
               } else {
                  double var7 = var4 * var6 * 1.25;
                  double var9 = this.econ.getBalance(var1);
                  if (var9 < var7) {
                     var1.sendMessage(ChatColor.RED + "Yetersiz bakiye. Gerekli: " + this.fmt(var7) + " EdgePara");
                     return true;
                  } else {
                     int var11 = var6;
                     int var12 = 0;
                     int var13 = var3.getMaxStackSize();

                     while (var11 > 0) {
                        int var14 = Math.min(var11, var13);
                        HashMap var15 = var1.getInventory().addItem(new ItemStack[]{new ItemStack(var3, var14)});
                        int var16 = 0;

                        for (ItemStack var18 : (Iterable<ItemStack>) (Iterable<?>) (var15.values())) {
                           var16 += var18.getAmount();
                        }

                        int var21 = var14 - var16;
                        var12 += var21;
                        var11 -= var21;
                        if (var16 > 0) {
                           break;
                        }
                     }

                     if (var12 == 0) {
                        var1.sendMessage(ChatColor.RED + "Envanterin dolu!");
                        return true;
                     } else {
                        double var20 = var4 * var12 * 1.25;
                        this.econ.withdrawPlayer(var1, var20);
                        if (var12 < var6) {
                           var1.sendMessage(ChatColor.YELLOW + "Sadece " + var12 + "/" + var6 + " eklendi (envanter dolu).");
                        }

                        var1.sendMessage(ChatColor.GREEN + "Akıllı siparis tamamlandi! " + var12 + "x " + var3.name() + " = " + this.fmt(var20) + " EdgePara");
                        return true;
                     }
                  }
               }
            }
         } else {
            var1.sendMessage(ChatColor.RED + "Bilinmeyen esya: " + var2[0]);
            return true;
         }
      }
   }

   void openCategories(Player var1) {
      ConfigurationSection var2 = this.getConfig().getConfigurationSection("categories");
      if (var2 == null) {
         this.openShop(var1, null);
      } else {
         Set var3 = var2.getKeys(false);
         int var4 = Math.min(54, (var3.size() - 1) / 9 * 9 + 9);
         if (var4 < 9) {
            var4 = 9;
         }

         EdgeShop.CatHolder var5 = new EdgeShop.CatHolder();
         Inventory var6 = Bukkit.createInventory(var5, var4, "" + ChatColor.DARK_GREEN + ChatColor.BOLD + "Edge Magaza - Kategoriler");
         var5.inv = var6;
         int var7 = 0;

         for (String var9 : (Iterable<String>) (Iterable<?>) (var3)) {
            if (var7 >= var4) {
               break;
            }

            ConfigurationSection var10 = var2.getConfigurationSection(var9);
            if (var10 != null) {
               Material var11 = Material.matchMaterial(var10.getString("material", "CHEST"));
               if (var11 == null) {
                  var11 = Material.CHEST;
               }

               String var12 = ChatColor.translateAlternateColorCodes('&', var10.getString("name", var9));
               ArrayList var13 = new ArrayList();

               for (String var15 : var10.getStringList("description")) {
                  var13.add(ChatColor.translateAlternateColorCodes('&', var15));
               }

               var13.add("");
               var13.add(ChatColor.YELLOW + "Tikla ve ac!");
               ItemStack var16 = new ItemStack(var11);
               ItemMeta var17 = var16.getItemMeta();
               var17.setDisplayName(var12);
               var17.setLore(var13);
               var16.setItemMeta(var17);
               var6.setItem(var7, var16);
               var7++;
            }
         }

         var1.openInventory(var6);
      }
   }

   void openShop(Player var1, String var2) {
      ConfigurationSection var3 = this.getConfig().getConfigurationSection("products");
      if (var3 == null) {
         var1.sendMessage(ChatColor.RED + "Magaza yapilandirilmamis.");
      } else {
         ArrayList var4 = new ArrayList();

         for (String var6 : var3.getKeys(false)) {
            ConfigurationSection var7 = var3.getConfigurationSection(var6);
            if (var7 != null) {
               String var8 = var7.getString("category", "genel");
               if (var2 == null || var2.equalsIgnoreCase(var8)) {
                  var4.add(var6);
               }
            }
         }

         if (var4.isEmpty()) {
            var1.sendMessage(ChatColor.RED + "Bu kategoride urun yok.");
         } else {
            int var23 = Math.min(54, (var4.size() - 1) / 9 * 9 + 9);
            if (var23 < 9) {
               var23 = 9;
            }

            EdgeShop.ShopHolder var24 = new EdgeShop.ShopHolder();
            var24.catKey = var2;
            Inventory var25 = Bukkit.createInventory(var24, var23, ChatColor.DARK_GREEN + "Edge Magaza - " + (var2 != null ? var2 : "Tumu"));
            var24.inv = var25;
            int var26 = 0;

            for (String var10 : (Iterable<String>) (Iterable<?>) (var4)) {
               if (var26 >= var23) {
                  break;
               }

               ConfigurationSection var11 = var3.getConfigurationSection(var10);
               if (var11 != null) {
                  Material var12 = Material.matchMaterial(var11.getString("material", "STONE"));
                  if (var12 != null) {
                     String var13 = ChatColor.translateAlternateColorCodes('&', var11.getString("name", var12.name()));
                     double var14 = var11.getDouble("price-money", 0.0);
                     double var16 = var11.getDouble("price-points", 0.0);
                     ItemStack var18 = this.buildProduct(var11);
                     ItemMeta var19 = var18.getItemMeta();
                     var19.setDisplayName(var13);
                     ArrayList var20 = new ArrayList();

                     for (String var22 : var11.getStringList("lore")) {
                        var20.add(ChatColor.translateAlternateColorCodes('&', var22));
                     }

                     var20.add("");
                     if (var14 > 0.0) {
                        var20.add(ChatColor.GOLD + "Fiyat: " + this.fmt(var14) + " EdgePara");
                     }

                     if (var16 > 0.0) {
                        var20.add(ChatColor.LIGHT_PURPLE + "Fiyat: " + (int)var16 + " EdgePuan");
                     }

                     var20.add("");
                     var20.add(ChatColor.YELLOW + "Satin almak icin tikla!");
                     var19.setLore(var20);
                     var18.setItemMeta(var19);
                     var25.setItem(var26, var18);
                     var26++;
                  }
               }
            }

            if (var26 < var23 - 1) {
               var25.setItem(var23 - 1, this.makeButton(Material.ARROW, ChatColor.YELLOW + "< Geri (Kategoriler)", null));
            }

            var1.openInventory(var25);
         }
      }
   }

   ItemStack buildProduct(ConfigurationSection var1) {
      Material var2 = Material.matchMaterial(var1.getString("material", "STONE"));
      if (var2 == null) {
         var2 = Material.STONE;
      }

      int var3 = var1.getInt("amount", 1);
      ItemStack var4 = new ItemStack(var2, Math.min(var3, var2.getMaxStackSize()));
      String var5 = var1.getString("spawner-type");
      if (var2 == Material.SPAWNER && var5 != null) {
         try {
            EntityType var6 = EntityType.valueOf(var5.toUpperCase());
            ItemMeta var7 = var4.getItemMeta();
            PersistentDataContainer var8 = var7.getPersistentDataContainer();
            var8.set(new NamespacedKey("dgspawners", "spawner_type"), PersistentDataType.STRING, var6.name());
            var8.set(new NamespacedKey("dgspawners", "mob_count_level"), PersistentDataType.INTEGER, 1);
            var8.set(new NamespacedKey("dgspawners", "range_level"), PersistentDataType.INTEGER, 1);
            var8.set(new NamespacedKey("dgspawners", "speed_level"), PersistentDataType.INTEGER, 1);
            var8.set(new NamespacedKey("dgspawners", "stack_size"), PersistentDataType.INTEGER, 1);
            var8.set(new NamespacedKey("dgspawners", "ac_unlocked"), PersistentDataType.BYTE, (byte)1);
            var8.set(new NamespacedKey("dgspawners", "storage_level"), PersistentDataType.INTEGER, 1);
            var8.set(new NamespacedKey("dgspawners", "xp_unlocked"), PersistentDataType.BYTE, (byte)1);
            var8.set(new NamespacedKey("dgspawners", "xp_level"), PersistentDataType.INTEGER, 1);
            var4.setItemMeta(var7);
         } catch (IllegalArgumentException var12) {
         }
      }

      String var13 = var1.getString("crate-key");
      if (var13 != null) {
         ItemMeta var14 = var4.getItemMeta();
         PersistentDataContainer var15 = var14.getPersistentDataContainer();
         var15.set(new NamespacedKey("edgecrates", "key"), PersistentDataType.STRING, var13.toLowerCase());
         var14.setDisplayName(ChatColor.translateAlternateColorCodes('&', var1.getString("name", var2.name())));
         ArrayList var9 = new ArrayList();

         for (String var11 : var1.getStringList("lore")) {
            var9.add(ChatColor.translateAlternateColorCodes('&', var11));
         }

         var14.setLore(var9);
         var4.setItemMeta(var14);
      }

      return var4;
   }

   @EventHandler
   public void onInventoryClick(InventoryClickEvent var1) {
      InventoryHolder var2 = var1.getInventory().getHolder();
      if (var2 != null) {
         if (var2 instanceof EdgeShop.CatHolder) {
            this.handleCatClick(var1);
         } else if (var2 instanceof EdgeShop.ShopHolder) {
            this.handleShopClick(var1);
         } else if (var2 instanceof EdgeShop.OrderListHolder) {
            this.handleOrderListClick(var1);
         } else if (var2 instanceof EdgeShop.OrderCreateHolder) {
            this.handleOrderCreateClick(var1);
         } else {
            if (var2 instanceof EdgeShop.SmartHolder) {
               this.handleSmartClick(var1);
            }
         }
      }
   }

   void handleCatClick(InventoryClickEvent var1) {
      var1.setCancelled(true);
      if (var1.getWhoClicked() instanceof Player) {
         Player var2 = (Player)var1.getWhoClicked();
         ItemStack var3 = var1.getCurrentItem();
         if (var3 != null && var3.getType() != Material.AIR) {
            ConfigurationSection var4 = this.getConfig().getConfigurationSection("categories");
            if (var4 != null) {
               for (String var6 : var4.getKeys(false)) {
                  ConfigurationSection var7 = var4.getConfigurationSection(var6);
                  if (var7 != null) {
                     Material var8 = Material.matchMaterial(var7.getString("material", "CHEST"));
                     if (var8 != null && var3.getType() == var8) {
                        this.openShop(var2, var6);
                        return;
                     }
                  }
               }
            }
         }
      }
   }

   void handleShopClick(InventoryClickEvent var1) {
      var1.setCancelled(true);
      if (var1.getWhoClicked() instanceof Player) {
         Player var2 = (Player)var1.getWhoClicked();
         EdgeShop.ShopHolder var3 = (EdgeShop.ShopHolder)var1.getInventory().getHolder();
         int var4 = var1.getRawSlot();
         int var5 = var1.getView().getTopInventory().getSize();
         ItemStack var6 = var1.getCurrentItem();
         if (var4 == var5 - 1 && var6 != null && var6.getType() == Material.ARROW) {
            this.openCategories(var2);
         } else if (var6 != null && var6.getType() != Material.AIR) {
            ConfigurationSection var7 = this.getConfig().getConfigurationSection("products");
            if (var7 != null) {
               Iterator var8 = var7.getKeys(false).iterator();

               ConfigurationSection var10;
               Material var12;
               while (true) {
                  while (true) {
                     if (!var8.hasNext()) {
                        return;
                     }

                     String var9 = (String)var8.next();
                     var10 = var7.getConfigurationSection(var9);
                     if (var10 != null) {
                        String var11 = var10.getString("category", "genel");
                        if (var3.catKey == null || var3.catKey.equalsIgnoreCase(var11)) {
                           var12 = Material.matchMaterial(var10.getString("material", "STONE"));
                           if (var6.getType() == var12) {
                              String var13 = var10.getString("spawner-type");
                              if (var13 == null) {
                                 break;
                              }

                              ItemMeta var14 = var6.getItemMeta();
                              if (var14 != null) {
                                 String var15 = (String)var14.getPersistentDataContainer()
                                    .get(new NamespacedKey("dgspawners", "spawner_type"), PersistentDataType.STRING);
                                 if (var15 != null && EntityType.valueOf(var13.toUpperCase()).name().equals(var15)) {
                                    break;
                                 }
                              }
                           }
                        }
                     }
                  }

                  String var23 = var10.getString("crate-key");
                  if (var23 == null) {
                     break;
                  }

                  ItemMeta var24 = var6.getItemMeta();
                  if (var24 != null) {
                     String var16 = (String)var24.getPersistentDataContainer().get(new NamespacedKey("edgecrates", "key"), PersistentDataType.STRING);
                     if (var16 != null && var23.equalsIgnoreCase(var16)) {
                        break;
                     }
                  }
               }

               double var25 = var10.getDouble("price-money", 0.0);
               double var17 = var10.getDouble("price-points", 0.0);
               if (var25 > 0.0 && this.econ.getBalance(var2) < var25) {
                  var2.sendMessage(ChatColor.RED + "Yetersiz EdgePara! Gerekli: " + this.fmt(var25));
               } else if (var17 > 0.0 && this.pointsApi != null && this.pointsApi.look(var2.getUniqueId()) < (int)var17) {
                  var2.sendMessage(ChatColor.RED + "Yetersiz EdgePuan! Gerekli: " + (int)var17);
               } else {
                  if (var25 > 0.0) {
                     this.econ.withdrawPlayer(var2, var25);
                  }

                  if (var17 > 0.0 && this.pointsApi != null) {
                     this.pointsApi.take(var2.getUniqueId(), (int)var17);
                  }

                  ItemStack var19 = this.buildProduct(var10);
                  HashMap var20 = var2.getInventory().addItem(new ItemStack[]{var19});

                  for (ItemStack var22 : (Iterable<ItemStack>) (Iterable<?>) (var20.values())) {
                     var2.getWorld().dropItemNaturally(var2.getLocation(), var22);
                  }

                  String var26 = ChatColor.translateAlternateColorCodes('&', var10.getString("name", var12.name()));
                  var2.sendMessage(ChatColor.GREEN + "Satin alindi: " + var26);
               }
            }
         }
      }
   }

   void handleOrderListClick(InventoryClickEvent var1) {
      var1.setCancelled(true);
      if (var1.getWhoClicked() instanceof Player) {
         Player var2 = (Player)var1.getWhoClicked();
         int var3 = var1.getRawSlot();
         EdgeShop.OrderListHolder var4 = (EdgeShop.OrderListHolder)var1.getInventory().getHolder();
         if (var3 == 45) {
            if (var4.page > 0) {
               this.openOrderListGUI(var2, var4.page - 1);
            }
         } else if (var3 == 53) {
            this.openOrderListGUI(var2, var4.page + 1);
         } else if (var3 == 49) {
            this.openOrderCreateGUI(var2, null, 1, 0.0);
         } else {
            ItemStack var5 = var1.getCurrentItem();
            if (var5 != null && var5.getType() != Material.AIR && var5.getType() != Material.ARROW) {
               ItemMeta var6 = var5.getItemMeta();
               if (var6 != null && var6.hasDisplayName()) {
                  String var7 = ChatColor.stripColor(var6.getDisplayName());
                  if (var7.startsWith("Siparis #")) {
                     try {
                        int var8 = Integer.parseInt(var7.replace("Siparis #", "").trim());
                        this.fillOrder(var2, var8);
                        this.openOrderListGUI(var2, var4.page);
                     } catch (NumberFormatException var10) {
                     }
                  } else if (var7.startsWith("Hazir Siparis #")) {
                     try {
                        int var11 = Integer.parseInt(var7.replace("Hazir Siparis #", "").trim());
                        if (this.pickupOrder(var2, var11)) {
                           this.openOrderListGUI(var2, var4.page);
                        }
                     } catch (NumberFormatException var9) {
                     }
                  }
               }
            }
         }
      }
   }

   void handleOrderCreateClick(InventoryClickEvent var1) {
      if (var1.getWhoClicked() instanceof Player) {
         Player var2 = (Player)var1.getWhoClicked();
         int var3 = var1.getRawSlot();
         int var4 = var1.getView().getTopInventory().getSize();
         EdgeShop.OrderCreateHolder var5 = (EdgeShop.OrderCreateHolder)var1.getInventory().getHolder();
         if (var3 >= var4) {
            if (var1.isShiftClick() && var1.getCurrentItem() != null && var1.getCurrentItem().getType() != Material.AIR) {
               var1.setCancelled(true);
               var5.material = var1.getCurrentItem().getType();
               if (var5.price <= 0.0) {
                  var5.price = this.getWorth(var5.material) * var5.amount * 1.25;
               }

               this.updateCreateAmount(var1.getView().getTopInventory(), var5);
               this.updateCreatePrice(var1.getView().getTopInventory(), var5);
               var2.sendMessage(ChatColor.GREEN + "Mal secildi: " + var5.material.name());
            }
         } else {
            var1.setCancelled(true);
            switch (var3) {
               case 10:
                  var5.amount = Math.max(1, var5.amount - 64);
                  this.updateCreateAmount(var1.getView().getTopInventory(), var5);
                  break;
               case 11:
                  var5.amount = Math.max(1, var5.amount - 8);
                  this.updateCreateAmount(var1.getView().getTopInventory(), var5);
                  break;
               case 12:
                  var5.amount = Math.max(1, var5.amount - 1);
                  this.updateCreateAmount(var1.getView().getTopInventory(), var5);
               case 13:
               case 17:
               case 18:
               case 19:
               case 20:
               case 21:
               case 22:
               case 23:
               case 24:
               case 25:
               case 26:
               case 31:
               case 36:
               case 37:
               case 38:
               case 39:
               case 41:
               case 42:
               case 43:
               case 44:
               case 46:
               case 47:
               case 48:
               case 50:
               case 51:
               case 52:
               default:
                  break;
               case 14:
                  var5.amount++;
                  this.updateCreateAmount(var1.getView().getTopInventory(), var5);
                  break;
               case 15:
                  var5.amount += 8;
                  this.updateCreateAmount(var1.getView().getTopInventory(), var5);
                  break;
               case 16:
                  var5.amount += 64;
                  this.updateCreateAmount(var1.getView().getTopInventory(), var5);
                  break;
               case 27:
                  var5.price = Math.max(0.0, var5.price - 1000.0);
                  this.updateCreatePrice(var1.getView().getTopInventory(), var5);
                  break;
               case 28:
                  var5.price = Math.max(0.0, var5.price - 100.0);
                  this.updateCreatePrice(var1.getView().getTopInventory(), var5);
                  break;
               case 29:
                  var5.price = Math.max(0.0, var5.price - 10.0);
                  this.updateCreatePrice(var1.getView().getTopInventory(), var5);
                  break;
               case 30:
                  var5.price = Math.max(0.0, var5.price - 1.0);
                  this.updateCreatePrice(var1.getView().getTopInventory(), var5);
                  break;
               case 32:
                  var5.price++;
                  this.updateCreatePrice(var1.getView().getTopInventory(), var5);
                  break;
               case 33:
                  var5.price += 10.0;
                  this.updateCreatePrice(var1.getView().getTopInventory(), var5);
                  break;
               case 34:
                  var5.price += 100.0;
                  this.updateCreatePrice(var1.getView().getTopInventory(), var5);
                  break;
               case 35:
                  var5.price += 1000.0;
                  this.updateCreatePrice(var1.getView().getTopInventory(), var5);
                  break;
               case 40:
                  if (var5.material == null) {
                     var2.sendMessage(ChatColor.RED + "Once mal sec!");
                     return;
                  }

                  if (var5.price <= 0.0) {
                     var2.sendMessage(ChatColor.RED + "Fiyat 0'dan buyuk olmali!");
                     return;
                  }

                  if (this.createOrder(var2, var5.material, var5.amount, var5.price)) {
                     var2.closeInventory();
                     this.openOrderListGUI(var2, 0);
                  }
                  break;
               case 45:
                  var2.closeInventory();
                  int var6 = var5.amount;
                  double var7 = var5.price;
                  this.chatHandlers.put(var2.getUniqueId(), var5x -> {
                     Material var6x = Material.matchMaterial(var5x.trim().toUpperCase());
                     if (var6x != null && !var6x.isAir()) {
                        double var7x = this.getWorth(var6x);
                        double var9 = var7x > 0.0 ? var7x * var6 * 1.25 : 100.0;
                        this.getServer().getScheduler().runTask(this, () -> this.openOrderCreateGUI(var2, var6x, var6, var7 > 0.0 ? var7 : var9));
                     } else {
                        var2.sendMessage(ChatColor.RED + "Bilinmeyen mal: " + var5x);
                     }
                  });
                  var2.sendMessage(ChatColor.AQUA + "Chat'e mal adi yazin (orn: diamond, iron_ingot):");
                  break;
               case 49:
                  this.openOrderListGUI(var2, 0);
                  break;
               case 53:
                  var2.closeInventory();
            }
         }
      }
   }

   void handleSmartClick(InventoryClickEvent var1) {
      var1.setCancelled(true);
      if (var1.getWhoClicked() instanceof Player) {
         Player var2 = (Player)var1.getWhoClicked();
         int var3 = var1.getRawSlot();
         EdgeShop.SmartHolder var4 = (EdgeShop.SmartHolder)var1.getInventory().getHolder();
         if (var3 == 45) {
            if (var4.page > 0) {
               this.openSmartGUI(var2, var4.page - 1);
            }
         } else if (var3 == 53) {
            this.openSmartGUI(var2, var4.page + 1);
         } else if (var3 != 49) {
            if (var3 < 45) {
               byte var5 = 45;
               int var6 = var4.page * var5 + var3;
               if (var6 < this.smartItems.size()) {
                  Material var7 = this.smartItems.get(var6);
                  double var8 = this.getWorth(var7);
                  if (!(var8 <= 0.0)) {
                     int var10 = var1.isShiftClick() ? var7.getMaxStackSize() : 1;
                     double var11 = var8 * var10 * 1.25;
                     if (this.econ.getBalance(var2) < var11) {
                        var2.sendMessage(ChatColor.RED + "Yetersiz EdgePara! Gerekli: " + this.fmt(var11));
                     } else {
                        HashMap var13 = var2.getInventory().addItem(new ItemStack[]{new ItemStack(var7, var10)});
                        int var14 = 0;

                        for (ItemStack var16 : (Iterable<ItemStack>) (Iterable<?>) (var13.values())) {
                           var14 += var16.getAmount();
                        }

                        int var18 = var10 - var14;
                        if (var18 == 0) {
                           var2.sendMessage(ChatColor.RED + "Envanterin dolu!");
                        } else {
                           double var19 = var8 * var18 * 1.25;
                           this.econ.withdrawPlayer(var2, var19);
                           var2.sendMessage(ChatColor.GREEN + "Alindi: " + var18 + "x " + var7.name() + " = " + this.fmt(var19) + " EdgePara");
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onChat(AsyncPlayerChatEvent var1) {
      Consumer var2 = this.chatHandlers.get(var1.getPlayer().getUniqueId());
      if (var2 != null) {
         var1.setCancelled(true);
         this.chatHandlers.remove(var1.getPlayer().getUniqueId());
         var2.accept(var1.getMessage());
      }
   }

   @EventHandler
   public void onInventoryClose(InventoryCloseEvent var1) {
   }

   void claimTool(Player var1) {
      String var2 = "claimaleti." + var1.getUniqueId().toString();
      long var3 = this.cds.getLong(var2, 0L);
      long var5 = System.currentTimeMillis();
      long var7 = 3600000L;
      if (var5 - var3 < var7) {
         var1.sendMessage(ChatColor.RED + "Bekleme suresi: " + (var7 - (var5 - var3)) / 1000L + " saniye.");
      } else {
         ItemStack var9 = new ItemStack(Material.GOLDEN_SHOVEL);
         ItemMeta var10 = var9.getItemMeta();
         var10.setDisplayName(ChatColor.GOLD + "Claim Aleti");
         ArrayList var11 = new ArrayList();
         var11.add(ChatColor.GRAY + "Bolge secmek icin kullan.");
         var10.setLore(var11);
         var10.addEnchant(Enchantment.UNBREAKING, 1, true);
         var9.setItemMeta(var10);
         var1.getInventory().addItem(new ItemStack[]{var9});
         this.cds.set(var2, var5);
         this.saveData();
         var1.sendMessage(ChatColor.GREEN + "Claim aleti verildi! (1 saat bekleme)");
      }
   }

   void cmdBaltop(CommandSender var1) {
      HashMap var2 = new HashMap();

      for (OfflinePlayer var6 : this.getServer().getOfflinePlayers()) {
         if (var6 != null && var6.getName() != null) {
            double var7 = this.econ.getBalance(var6);
            if (var7 > 0.0) {
               var2.put(var6, var7);
            }
         }
      }

      ArrayList var9 = new ArrayList(var2.entrySet());
      var9.sort((var0, var1x) -> Double.compare((Double) ((java.util.Map.Entry) var1x).getValue(), (Double) ((java.util.Map.Entry) var0).getValue()));
      var1.sendMessage(ChatColor.GOLD + "=== En Zengin Oyuncular ===");
      int var10 = 1;

      for (Entry var12 : (Iterable<Entry>) (Iterable<?>) (var9)) {
         if (var10 > 10) {
            break;
         }

         var1.sendMessage(
            ""
               + ChatColor.YELLOW
               + var10
               + ". "
               + ChatColor.WHITE
               + ((OfflinePlayer)var12.getKey()).getName()
               + ChatColor.GRAY
               + " - "
               + ChatColor.GOLD
               + this.fmt((Double) ((java.util.Map.Entry) var12).getValue())
               + " EdgePara"
         );
         var10++;
      }

      if (var9.isEmpty()) {
         var1.sendMessage(ChatColor.YELLOW + "Henuz bakiye kaydi yok.");
      }
   }

   void cmdPay(CommandSender var1, String[] var2) {
      if (!(var1 instanceof Player var3)) {
         var1.sendMessage("Bu komut sadece oyuncular icin.");
      } else if (var2.length < 2) {
         var3.sendMessage(ChatColor.RED + "Kullanim: /pay <oyuncu> <miktar>");
      } else {
         Player var4 = this.getServer().getPlayerExact(var2[0]);
         if (var4 == null) {
            var3.sendMessage(ChatColor.RED + "Oyuncu cevrimdisi: " + var2[0]);
         } else if (var4.equals(var3)) {
            var3.sendMessage(ChatColor.RED + "Kendine para gonderemezsin.");
         } else {
            double var5;
            try {
               var5 = Double.parseDouble(var2[1]);
            } catch (NumberFormatException var9) {
               var3.sendMessage(ChatColor.RED + "Gecersiz miktar.");
               return;
            }

            if (var5 <= 0.0) {
               var3.sendMessage(ChatColor.RED + "Miktar 0'dan buyuk olmali.");
            } else {
               double var7 = this.econ.getBalance(var3);
               if (var7 < var5) {
                  var3.sendMessage(ChatColor.RED + "Yetersiz bakiye. Bakiyen: " + this.fmt(var7) + " EdgePara");
               } else {
                  this.econ.withdrawPlayer(var3, var5);
                  this.econ.depositPlayer(var4, var5);
                  var3.sendMessage(
                     ChatColor.GREEN + var4.getName() + " adli oyuncuya " + ChatColor.GOLD + this.fmt(var5) + " EdgePara" + ChatColor.GREEN + " gonderdin."
                  );
                  var4.sendMessage(ChatColor.GREEN + var3.getName() + " sana " + ChatColor.GOLD + this.fmt(var5) + " EdgePara" + ChatColor.GREEN + " gonderdi!");
               }
            }
         }
      }
   }

   void cmdBalance(CommandSender var1, String[] var2) {
      if (var2.length == 0) {
         if (!(var1 instanceof Player)) {
            var1.sendMessage(ChatColor.RED + "Kullanim: /balance <oyuncu>");
         } else {
            double var6 = this.econ.getBalance((Player)var1);
            var1.sendMessage(ChatColor.GREEN + "Bakiyen: " + ChatColor.GOLD + this.fmt(var6) + " EdgePara");
         }
      } else {
         OfflinePlayer var3 = this.getServer().getOfflinePlayer(var2[0]);
         if (var3 != null && (var3.isOnline() || var3.hasPlayedBefore())) {
            double var4 = this.econ.getBalance(var3);
            var1.sendMessage(ChatColor.GREEN + var3.getName() + " Bakiyesi: " + ChatColor.GOLD + this.fmt(var4) + " EdgePara");
         } else {
            var1.sendMessage(ChatColor.RED + "Oyuncu bulunamadi: " + var2[0]);
         }
      }
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      String var5 = var2.getName().toLowerCase();
      if (!var5.equals("magaza")
         && !var5.equals("shop")
         && !var5.equals("sat")
         && !var5.equals("akilliorder")
         && !var5.equals("akillisiparis")
         && !var5.equals("order")
         && !var5.equals("siparis")
         && !var5.equals("claimaleti")) {
         switch (var5) {
            case "edgebal":
            case "edgebalance":
               this.cmdBalance(var1, var4);
               return true;
            case "edgebaltop":
            case "edgebalancetop":
               this.cmdBaltop(var1);
               return true;
            case "edgepay":
               this.cmdPay(var1, var4);
               return true;
            default:
               return false;
         }
      } else if (!(var1 instanceof Player var6)) {
         var1.sendMessage("Bu komut sadece oyuncular icin.");
         return true;
      } else {
         switch (var5) {
            case "magaza":
            case "shop":
               this.openCategories(var6);
               return true;
            case "claimaleti":
               this.claimTool(var6);
               return true;
            case "sat":
               Bukkit.dispatchCommand(var6, "sellgui");
               return true;
            case "order":
            case "siparis":
               return this.cmdOrder(var6, var4);
            case "akilliorder":
            case "akillisiparis":
               return this.cmdSmart(var6, var4);
            default:
               break;
         }
         return false;
      }
   }

   public List<String> onTabComplete(CommandSender var1, Command var2, String var3, String[] var4) {
      String var5 = var2.getName().toLowerCase();
      if (var5.equals("sat") || var5.equals("order") || var5.equals("akilliorder")) {
         if (var5.equals("order")) {
            if (var4.length == 1) {
               return this.filter(var4[0], "listesi", "ac", "doldur", "al", "iptal", "listem", "yardim");
            }

            if (var4.length == 2) {
               if (var4[0].equalsIgnoreCase("ac")) {
                  return this.matTab(var4[1]);
               }

               if (var4[0].equalsIgnoreCase("doldur") || var4[0].equalsIgnoreCase("al") || var4[0].equalsIgnoreCase("iptal")) {
                  return this.orderIds(var4[1]);
               }
            }

            return Collections.emptyList();
         }

         if (var5.equals("akilliorder")) {
            if (var4.length <= 1) {
               return this.matTab(var4.length == 1 ? var4[0] : "");
            }

            return Collections.emptyList();
         }

         if (var5.equals("sat")) {
            if (var4.length <= 1) {
               return this.matTab(var4.length == 1 ? var4[0] : "");
            }

            return Collections.emptyList();
         }
      }

      return null;
   }

   List<String> filter(String var1, String... var2) {
      ArrayList var3 = new ArrayList();

      for (String var7 : var2) {
         if (var7.startsWith(var1.toLowerCase())) {
            var3.add(var7);
         }
      }

      return var3;
   }

   List<String> matTab(String var1) {
      ArrayList var2 = new ArrayList();

      for (Material var6 : Material.values()) {
         String var7 = var6.name().toLowerCase();
         if (var7.startsWith(var1.toLowerCase()) && !var6.isAir() && var2.size() < 64) {
            var2.add(var7);
         }
      }

      return var2;
   }

   List<String> orderIds(String var1) {
      ArrayList var2 = new ArrayList();
      ConfigurationSection var3 = this.orders.getConfigurationSection("orders");
      if (var3 == null) {
         return var2;
      } else {
         for (String var5 : var3.getKeys(false)) {
            if (var5.startsWith(var1) && var2.size() < 20) {
               String var6 = var3.getString(var5 + ".status");
               if ("active".equals(var6) || "fulfilled".equals(var6)) {
                  var2.add(var5);
               }
            }
         }

         return var2;
      }
   }

   public static class CatHolder implements InventoryHolder {
      Inventory inv;

      public Inventory getInventory() {
         return this.inv;
      }
   }

   public static class OrderCreateHolder implements InventoryHolder {
      Inventory inv;
      int amount;
      double price;
      Material material;

      public Inventory getInventory() {
         return this.inv;
      }
   }

   public static class OrderListHolder implements InventoryHolder {
      Inventory inv;
      int page;

      public Inventory getInventory() {
         return this.inv;
      }
   }

   public static class ShopHolder implements InventoryHolder {
      Inventory inv;
      String catKey;

      public Inventory getInventory() {
         return this.inv;
      }
   }

   public static class SmartHolder implements InventoryHolder {
      Inventory inv;
      int page;

      public Inventory getInventory() {
         return this.inv;
      }
   }
}
