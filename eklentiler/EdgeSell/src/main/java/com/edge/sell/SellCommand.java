package com.edge.sell;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map.Entry;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.RegisteredServiceProvider;

public class SellCommand implements CommandExecutor {
   private final EdgeSell plugin;
   private Economy economy;

   public SellCommand(EdgeSell var1) {
      this.plugin = var1;
      this.setupEconomy();
   }

   private boolean setupEconomy() {
      RegisteredServiceProvider var1 = this.plugin.getServer().getServicesManager().getRegistration(Economy.class);
      if (var1 == null) {
         return false;
      } else {
         this.economy = (Economy)var1.getProvider();
         return this.economy != null;
      }
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (!(var1 instanceof Player var5)) {
         var1.sendMessage(ChatColor.RED + "Bu komut sadece oyuncular icin!");
         return true;
      } else if (var4.length == 0) {
         var5.performCommand("sellgui");
         return true;
      } else if (this.economy == null) {
         var5.sendMessage(ChatColor.RED + "Ekonomi sistemi bulunamadi!");
         return true;
      } else {
         return this.handleSpecificItem(var5, var4);
      }
   }

   private boolean handleSpecificItem(Player var1, String[] var2) {
      String var3 = var2[0].toUpperCase();

      Material var4;
      try {
         var4 = Material.valueOf(var3);
      } catch (IllegalArgumentException var20) {
         var1.sendMessage(ChatColor.RED + "Gecersiz esya: " + var2[0]);
         return true;
      }

      int var5 = -1;
      if (var2.length >= 2) {
         try {
            var5 = Integer.parseInt(var2[1]);
            if (var5 <= 0) {
               var1.sendMessage(ChatColor.RED + "Gecersiz adet!");
               return true;
            }
         } catch (NumberFormatException var19) {
            var1.sendMessage(ChatColor.RED + "Gecersiz adet: " + var2[1]);
            return true;
         }
      }

      double var6 = this.plugin.getPriceManager().getPrice(var4);
      PlayerInventory var8 = var1.getInventory();
      int var9 = 0;

      for (ItemStack var13 : var8.getContents()) {
         if (var13 != null && var13.getType() == var4) {
            var9 += var13.getAmount();
         }
      }

      if (var9 == 0) {
         var1.sendMessage(ChatColor.RED + this.envanterindeBulunamadi(var4));
         return true;
      } else {
         int var21 = var5 == -1 ? var9 : Math.min(var5, var9);
         double var22 = var21 * var6;
         int var23 = var21;

         for (ItemStack var17 : var8.getContents()) {
            if (var17 != null && var17.getType() == var4 && var23 > 0) {
               int var18 = Math.min(var17.getAmount(), var23);
               var17.setAmount(var17.getAmount() - var18);
               var23 -= var18;
            }
         }

         this.economy.depositPlayer(var1, var22);
         var1.sendMessage(
            ""
               + ChatColor.GREEN
               + var21
               + "x "
               + ChatColor.WHITE
               + var4.name()
               + ChatColor.GREEN
               + " sattin! "
               + ChatColor.GOLD
               + String.format("%.0f", var22)
               + " TL"
         );
         return true;
      }
   }

   private String envanterindeBulunamadi(Material var1) {
      return var1.name() + " envanterinde bulunamadi!";
   }

   private boolean sellAll(Player var1) {
      PlayerInventory var2 = var1.getInventory();
      LinkedHashMap var3 = new LinkedHashMap();
      double var4 = 0.0;

      for (ItemStack var9 : var2.getContents()) {
         if (var9 != null && var9.getType() != Material.AIR) {
            Material var10 = var9.getType();
            int var11 = var9.getAmount();
            double var12 = this.plugin.getPriceManager().getPrice(var10);
            var3.merge(var10, var11, (a, b) -> (Integer) a + (Integer) b);
            var4 += var11 * var12;
         }
      }

      if (var3.isEmpty()) {
         var1.sendMessage(ChatColor.RED + "Envanteriniz bos!");
         return true;
      } else {
         var2.clear();
         this.economy.depositPlayer(var1, var4);
         StringBuilder var14 = new StringBuilder();
         var14.append(ChatColor.GREEN).append("== Satin Ozet ==\n");
         ArrayList var15 = new ArrayList(var3.entrySet());
         var15.sort(
            (var1x, var2x) -> Double.compare(
               ((Integer) ((java.util.Map.Entry) var2x).getValue()).intValue() * this.plugin.getPriceManager().getPrice((Material) ((java.util.Map.Entry) var2x).getKey()),
               ((Integer) ((java.util.Map.Entry) var1x).getValue()).intValue() * this.plugin.getPriceManager().getPrice((Material) ((java.util.Map.Entry) var1x).getKey())
            )
         );
         int var16 = 0;

         for (Entry var18 : (Iterable<Entry>) (Iterable<?>) (var15)) {
            if (var16 >= 10) {
               var14.append(ChatColor.GRAY).append("  ... ve ").append(var15.size() - 10).append(" cesit daha\n");
               break;
            }

            double var19 = ((Integer) ((java.util.Map.Entry) var18).getValue()).intValue() * this.plugin.getPriceManager().getPrice((Material) ((java.util.Map.Entry) var18).getKey());
            var14.append(ChatColor.WHITE)
               .append("  ")
               .append(((Material) ((java.util.Map.Entry) var18).getKey()).name())
               .append(ChatColor.GRAY)
               .append(" x")
               .append(var18.getValue())
               .append(ChatColor.GOLD)
               .append(" ")
               .append(String.format("%.0f", var19))
               .append(" TL\n");
            var16++;
         }

         var14.append(ChatColor.GREEN).append("Toplam: ").append(ChatColor.GOLD).append(String.format("%.0f", var4)).append(" TL");
         var1.sendMessage(var14.toString());
         return true;
      }
   }
}
