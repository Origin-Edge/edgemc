package com.edge.store;

import java.util.Arrays;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public class EdgeStore extends JavaPlugin implements Listener {
   private Economy economy;

   public void onEnable() {
      if (!this.setupEconomy()) {
         this.getLogger().severe("Vault bulunamadi!");
         this.getServer().getPluginManager().disablePlugin(this);
      } else {
         this.getServer().getPluginManager().registerEvents(this, this);
         this.getCommand("dukkan").setExecutor(new ShopCommand(this));
         this.getCommand("dukkansat").setExecutor(new SellSignCommand(this));
         this.getLogger().info("EdgeStore aktif!");
      }
   }

   private boolean setupEconomy() {
      RegisteredServiceProvider var1 = this.getServer().getServicesManager().getRegistration(Economy.class);
      if (var1 == null) {
         return false;
      } else {
         this.economy = (Economy)var1.getProvider();
         return this.economy != null;
      }
   }

   public Economy getEconomy() {
      return this.economy;
   }

   @EventHandler
   public void onSignChange(SignChangeEvent var1) {
      String var2 = var1.getLine(0);
      if (var2 != null) {
         if (var2.equalsIgnoreCase("[satici]") || var2.equalsIgnoreCase("[alici]")) {
            Player var3 = var1.getPlayer();
            if (!var3.hasPermission("edgestore.create")) {
               var3.sendMessage(ChatColor.RED + "Tabela olusturma yetkin yok!");
               var1.setCancelled(true);
               return;
            }

            if (var2.equalsIgnoreCase("[satici]")) {
               var1.setLine(0, ChatColor.DARK_GREEN + "[SATICI]");
            } else {
               var1.setLine(0, ChatColor.DARK_RED + "[ALICI]");
            }

            var1.setLine(1, var3.getName());
            var3.sendMessage(ChatColor.GREEN + "Dukkan tablasi olusturuldu!");
         }
      }
   }

   @EventHandler
   public void onPlayerInteract(PlayerInteractEvent var1) {
      if (var1.getAction() == Action.RIGHT_CLICK_BLOCK) {
         Block var2 = var1.getClickedBlock();
         if (var2 != null) {
            if (var2.getState() instanceof Sign) {
               Sign var3 = (Sign)var2.getState();
               String var4 = this.stripColor(var3.getLine(0));
               Player var5 = var1.getPlayer();
               if (var4.contains("SATICI")) {
                  this.openSellerShop(var5, var3);
               } else if (var4.contains("ALICI")) {
                  this.openBuyerShop(var5, var3);
               }
            }
         }
      }
   }

   private String stripColor(String var1) {
      return var1.replaceAll("§[0-9a-fk-or]", "").replaceAll("&[0-9a-fk-or]", "");
   }

   private void openSellerShop(Player var1, Sign var2) {
      Object var3 = this.stripColor(var2.getLine(1));

      int var4;
      try {
         var4 = Integer.parseInt(this.stripColor(var2.getLine(2)).replace("₺", "").trim());
      } catch (NumberFormatException var9) {
         return;
      }

      Material var5 = Material.matchMaterial(this.stripColor(var2.getLine(3)));
      if (var5 != null) {
         Inventory var6 = Bukkit.createInventory(null, 27, ChatColor.GOLD.toString() + var3 + " Magazasi");
         ItemStack var7 = new ItemStack(var5, 1);
         ItemMeta var8 = var7.getItemMeta();
         var8.setDisplayName(ChatColor.GREEN + var5.name());
         var8.setLore(
            Arrays.asList(
               ChatColor.GRAY + "Fiyat: " + ChatColor.GREEN + var4 + "₺",
               ChatColor.GRAY + "Satici: " + ChatColor.WHITE + var3,
               "",
               ChatColor.YELLOW + "Satin almak icin tikla"
            )
         );
         var7.setItemMeta(var8);
         var6.setItem(13, var7);
         var1.openInventory(var6);
      }
   }

   private void openBuyerShop(Player var1, Sign var2) {
      Object var3 = this.stripColor(var2.getLine(1));

      int var4;
      try {
         var4 = Integer.parseInt(this.stripColor(var2.getLine(2)).replace("₺", "").trim());
      } catch (NumberFormatException var9) {
         return;
      }

      Material var5 = Material.matchMaterial(this.stripColor(var2.getLine(3)));
      if (var5 != null) {
         Inventory var6 = Bukkit.createInventory(null, 27, ChatColor.GOLD.toString() + var3 + " Alim Magazasi");
         ItemStack var7 = new ItemStack(var5, 1);
         ItemMeta var8 = var7.getItemMeta();
         var8.setDisplayName(ChatColor.GREEN + var5.name());
         var8.setLore(
            Arrays.asList(
               ChatColor.GRAY + "Alim fiyati: " + ChatColor.GREEN + var4 + "₺",
               ChatColor.GRAY + "Satan: " + ChatColor.WHITE + var3,
               "",
               ChatColor.YELLOW + "Saticak icin tikla"
            )
         );
         var7.setItemMeta(var8);
         var6.setItem(13, var7);
         var1.openInventory(var6);
      }
   }
}
