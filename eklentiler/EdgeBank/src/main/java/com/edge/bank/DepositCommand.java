package com.edge.bank;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class DepositCommand implements CommandExecutor {
   private final EdgeBank plugin;

   public DepositCommand(EdgeBank var1) {
      this.plugin = var1;
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (!(var1 instanceof Player var5)) {
         return true;
      } else if (var4.length < 1) {
         var5.sendMessage(ChatColor.RED + "Kullanim: /yatir <miktar>");
         return true;
      } else {
         double var6;
         try {
            var6 = Double.parseDouble(var4[0]);
         } catch (NumberFormatException var11) {
            var5.sendMessage(ChatColor.RED + "Gecersiz miktar!");
            return true;
         }

         if (var6 <= 0.0) {
            var5.sendMessage(ChatColor.RED + "Pozitif miktar gir!");
            return true;
         } else {
            Economy var8 = this.plugin.getEconomy();
            if (!var8.has(var5, var6)) {
               var5.sendMessage(ChatColor.RED + "Yeterli bakiyen yok!");
               return true;
            } else {
               var8.withdrawPlayer(var5, var6);
               this.plugin.getDeposits().merge(var5.getUniqueId(), var6, Double::sum);
               double var9 = this.plugin.getDeposits().get(var5.getUniqueId());
               var5.sendMessage(ChatColor.GREEN + String.format("%.2fTL yatirildi! Toplam yatirim: %.2fTL", var6, var9));
               this.plugin.saveData();
               return true;
            }
         }
      }
   }
}
