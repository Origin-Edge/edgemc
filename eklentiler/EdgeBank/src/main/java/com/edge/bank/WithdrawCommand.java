package com.edge.bank;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class WithdrawCommand implements CommandExecutor {
   private final EdgeBank plugin;

   public WithdrawCommand(EdgeBank var1) {
      this.plugin = var1;
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (!(var1 instanceof Player var5)) {
         return true;
      } else if (var4.length < 1) {
         var5.sendMessage(ChatColor.RED + "Kullanim: /cek <miktar>");
         return true;
      } else {
         double var6;
         try {
            var6 = Double.parseDouble(var4[0]);
         } catch (NumberFormatException var10) {
            var5.sendMessage(ChatColor.RED + "Gecersiz miktar!");
            return true;
         }

         if (var6 <= 0.0) {
            var5.sendMessage(ChatColor.RED + "Pozitif miktar gir!");
            return true;
         } else {
            double var8 = this.plugin.getDeposits().getOrDefault(var5.getUniqueId(), 0.0);
            if (var8 < var6) {
               var5.sendMessage(ChatColor.RED + "Yatiriminda yeterli para yok! Mevcut: " + String.format("%.2fTL", var8));
               return true;
            } else {
               this.plugin.getDeposits().merge(var5.getUniqueId(), -var6, Double::sum);
               this.plugin.getEconomy().depositPlayer(var5, var6);
               var5.sendMessage(
                  ChatColor.GREEN + String.format("%.2fTL cekildi! Kalan yatirim: %.2fTL", var6, this.plugin.getDeposits().get(var5.getUniqueId()))
               );
               this.plugin.saveData();
               return true;
            }
         }
      }
   }
}
