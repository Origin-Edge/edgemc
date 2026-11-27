package com.edge.cash;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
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

public class EdgeCash extends JavaPlugin implements Listener, CommandExecutor, TabCompleter {
   private Economy econ;
   private final NamespacedKey KEY_CASH = new NamespacedKey(this, "cash_amount");
   private final NamespacedKey KEY_CASH_ITEM = new NamespacedKey(this, "is_cash");

   public void onEnable() {
      if (!this.setupEconomy()) {
         this.getLogger().warning("Vault economy bulunamadi!");
         this.getServer().getPluginManager().disablePlugin(this);
      } else {
         this.saveDefaultConfig();
         this.getServer().getPluginManager().registerEvents(this, this);
         this.getCommand("nakit").setExecutor(this);
         this.getCommand("nakit").setTabCompleter(this);
         this.getCommand("banka").setExecutor(this);
         this.getLogger().info("EdgeCash v1.0 enabled!");
      }
   }

   private boolean setupEconomy() {
      RegisteredServiceProvider var1 = this.getServer().getServicesManager().getRegistration(Economy.class);
      if (var1 == null) {
         return false;
      } else {
         this.econ = (Economy)var1.getProvider();
         return true;
      }
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (var2.getName().equalsIgnoreCase("banka")) {
         if (!(var1 instanceof Player var15)) {
            var1.sendMessage("§cSadece oyuncular kullanabilir!");
            return true;
         } else {
            double var16 = this.econ.getBalance(var15);
            var15.sendMessage(this.colorize("&6§l=== BANKA ==="));
            var15.sendMessage(this.colorize("&7Bakiyen: &e" + this.formatMoney(var16)));
            var15.sendMessage(this.colorize("&7Nakit cekmek icin: &e/nakit cek <miktar>"));
            return true;
         }
      } else if (!var2.getName().equalsIgnoreCase("nakit")) {
         return false;
      } else if (!(var1 instanceof Player var5)) {
         var1.sendMessage("§cSadece oyuncular kullanabilir!");
         return true;
      } else if (var4.length == 0) {
         this.sendHelp(var5);
         return true;
      } else {
         String var6 = var4[0].toLowerCase();
         if (var6.equals("cek")) {
            if (var4.length < 2) {
               var5.sendMessage(this.colorize("&cKullanim: /nakit cek <miktar>"));
               return true;
            } else {
               int var17;
               try {
                  var17 = Integer.parseInt(var4[1]);
               } catch (NumberFormatException var13) {
                  var5.sendMessage(this.colorize("&cGecersiz miktar!"));
                  return true;
               }

               if (var17 <= 0) {
                  var5.sendMessage(this.colorize("&cMiktar sifirdan buyuk olmali!"));
                  return true;
               } else if (!this.econ.has(var5, var17)) {
                  var5.sendMessage(this.colorize("&cYetersiz bakiye! Bakiyen: &e" + this.formatMoney(this.econ.getBalance(var5))));
                  return true;
               } else {
                  this.econ.withdrawPlayer(var5, var17);
                  ItemStack var18 = this.createCashItem(var17);
                  var var19 = var5.getInventory().addItem(new ItemStack[]{var18});
                  if (!var19.isEmpty()) {
                     for (ItemStack var21 : var19.values()) {
                        var5.getWorld().dropItemNaturally(var5.getLocation(), var21);
                     }
                  }

                  var5.sendMessage(this.colorize("&a§l" + this.formatMoney(var17) + " §anakit olarak cekildi!"));
                  var5.sendMessage(this.colorize("&7Kullanmak icin iteme &esag tikla&7."));
                  var5.playSound(var5.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0F, 1.2F);
                  return true;
               }
            }
         } else if (!var6.equals("ver")) {
            this.sendHelp(var5);
            return true;
         } else if (var4.length < 3) {
            var5.sendMessage(this.colorize("&cKullanim: /nakit ver <oyuncu> <miktar>"));
            return true;
         } else {
            Player var7 = Bukkit.getPlayer(var4[1]);
            if (var7 == null) {
               var5.sendMessage(this.colorize("&c" + var4[1] + " adli oyuncu cevrimdisi!"));
               return true;
            } else if (var7.getUniqueId().equals(var5.getUniqueId())) {
               var5.sendMessage(this.colorize("&cKendine para veremezsin!"));
               return true;
            } else {
               int var8;
               try {
                  var8 = Integer.parseInt(var4[2]);
               } catch (NumberFormatException var14) {
                  var5.sendMessage(this.colorize("&cGecersiz miktar!"));
                  return true;
               }

               if (var8 <= 0) {
                  var5.sendMessage(this.colorize("&cMiktar sifirdan buyuk olmali!"));
                  return true;
               } else if (!this.econ.has(var5, var8)) {
                  var5.sendMessage(this.colorize("&cYetersiz bakiye! Bakiyen: &e" + this.formatMoney(this.econ.getBalance(var5))));
                  return true;
               } else {
                  this.econ.withdrawPlayer(var5, var8);
                  ItemStack var9 = this.createCashItem(var8);
                  var var10 = var7.getInventory().addItem(new ItemStack[]{var9});
                  if (!var10.isEmpty()) {
                     for (ItemStack var12 : var10.values()) {
                        var7.getWorld().dropItemNaturally(var7.getLocation(), var12);
                     }
                  }

                  var5.sendMessage(this.colorize("&a§l" + this.formatMoney(var8) + " &a" + var7.getName() + " adli oyuncuya gonderildi!"));
                  var7.sendMessage(this.colorize("&6§l* &e" + var5.getName() + " &7sana &e" + this.formatMoney(var8) + " &7nakit gonderdi! &6§l*"));
                  var7.sendMessage(this.colorize("&7Kullanmak icin iteme &esag tikla&7."));
                  var7.playSound(var7.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0F, 1.2F);
                  return true;
               }
            }
         }
      }
   }

   private void sendHelp(Player var1) {
      var1.sendMessage(this.colorize("&6§l=== NAKIT YARDIM ==="));
      var1.sendMessage(this.colorize("&e/nakit cek <miktar> &7- Bankadan nakit cek"));
      var1.sendMessage(this.colorize("&e/nakit ver <oyuncu> <miktar> &7- Nakit gonder"));
      var1.sendMessage(this.colorize("&e/banka &7- Bakiye goster"));
      var1.sendMessage(this.colorize("&7Iteme sag tikla: Parayi hesabina ekle"));
   }

   private int extractCashAmount(ItemStack var1) {
      if (var1 != null && var1.hasItemMeta()) {
         ItemMeta var2 = var1.getItemMeta();
         PersistentDataContainer var3 = var2.getPersistentDataContainer();
         Boolean var4 = (Boolean)var3.get(this.KEY_CASH_ITEM, PersistentDataType.BOOLEAN);
         if (var4 != null && var4) {
            Integer var5 = (Integer)var3.get(this.KEY_CASH, PersistentDataType.INTEGER);
            if (var5 != null && var5 > 0) {
               return var5;
            }
         }

         if (var2.hasDisplayName()) {
            String var9 = var2.getDisplayName();
            if (var9.contains("Nakit:")) {
               try {
                  String var6 = var9.replaceAll("&[0-9a-fk-or]", "").replaceAll("§[0-9a-fk-or]", "");
                  String var7 = var6.replaceAll("[^0-9]", "").trim();
                  if (!var7.isEmpty()) {
                     return Integer.parseInt(var7);
                  }
               } catch (Exception var8) {
                  return -1;
               }
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   @EventHandler
   public void onPlayerInteract(PlayerInteractEvent var1) {
      if (var1.getAction() == Action.RIGHT_CLICK_AIR || var1.getAction() == Action.RIGHT_CLICK_BLOCK) {
         if (var1.getHand() == EquipmentSlot.HAND) {
            Player var2 = var1.getPlayer();
            ItemStack var3 = var2.getInventory().getItemInMainHand();
            if (var3 != null && var3.getType() != Material.AIR) {
               int var4 = this.extractCashAmount(var3);
               if (var4 > 0) {
                  var1.setCancelled(true);
                  this.econ.depositPlayer(var2, var4);
                  var2.getInventory().getItemInMainHand().setAmount(0);
                  var2.sendMessage(this.colorize("&a§l" + this.formatMoney(var4) + " &ahesabina eklendi!"));
                  var2.sendMessage(this.colorize("&7Yeni bakiyen: &e" + this.formatMoney(this.econ.getBalance(var2))));
                  var2.playSound(var2.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0F, 1.5F);
               }
            }
         }
      }
   }

   private ItemStack createCashItem(int var1) {
      ItemStack var2 = new ItemStack(Material.PAPER);
      ItemMeta var3 = var2.getItemMeta();
      var3.setDisplayName(this.colorize("&6§lNakit: " + this.formatMoney(var1)));
      ArrayList var4 = new ArrayList();
      var4.add(this.colorize("&7Miktar: &e" + this.formatMoney(var1)));
      var4.add("");
      var4.add(this.colorize("&7Kullanmak icin: &eSag tikla"));
      var4.add(this.colorize("&7Vermek icin: &e/nakit ver <oyuncu>"));
      var3.setLore(var4);
      var3.setItemName(this.colorize("&6§lNakit: " + this.formatMoney(var1)));
      var3.setEnchantmentGlintOverride(true);
      PersistentDataContainer var5 = var3.getPersistentDataContainer();
      var5.set(this.KEY_CASH, PersistentDataType.INTEGER, var1);
      var5.set(this.KEY_CASH_ITEM, PersistentDataType.BOOLEAN, true);
      var2.setItemMeta(var3);
      return var2;
   }

   private String formatMoney(double var1) {
      NumberFormat var3 = NumberFormat.getNumberInstance(new Locale("tr", "TR"));
      var3.setMaximumFractionDigits(0);
      return var3.format(var1) + " TL";
   }

   private String colorize(String var1) {
      return ChatColor.translateAlternateColorCodes('&', var1);
   }

   public List<String> onTabComplete(CommandSender var1, Command var2, String var3, String[] var4) {
      ArrayList var5 = new ArrayList();
      if (var2.getName().equalsIgnoreCase("nakit")) {
         if (var4.length == 1) {
            String var6 = var4[0].toLowerCase();

            for (String var8 : Arrays.asList("cek", "ver")) {
               if (var8.startsWith(var6)) {
                  var5.add(var8);
               }
            }
         } else if (var4.length == 2 && var4[0].equalsIgnoreCase("ver")) {
            String var9 = var4[1].toLowerCase();

            for (Player var11 : Bukkit.getOnlinePlayers()) {
               if (var11.getName().toLowerCase().startsWith(var9)) {
                  var5.add(var11.getName());
               }
            }
         }
      }

      return var5;
   }
}
