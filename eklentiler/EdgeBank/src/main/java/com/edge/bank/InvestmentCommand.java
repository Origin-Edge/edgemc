package com.edge.bank;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class InvestmentCommand implements CommandExecutor {
   private final EdgeBank plugin;

   public InvestmentCommand(EdgeBank var1) {
      this.plugin = var1;
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (!(var1 instanceof Player var5)) {
         return true;
      } else if (var4.length < 1) {
         var5.sendMessage(ChatColor.YELLOW + "Kullanim: /yatirim [al/sat/bilgi]");
         return true;
      } else {
         String var6 = var4[0].toLowerCase();
         switch (var6) {
            case "al":
               double var13 = this.plugin.getEconomy().getBalance(var5);
               if (var13 < 500.0) {
                  var5.sendMessage(ChatColor.RED + "Yatirim icin minimum 500TL gerekli!");
                  return true;
               }

               double var10 = var13 * 0.5;
               this.plugin.getEconomy().withdrawPlayer(var5, var10);
               this.plugin.getInvestments().merge(var5.getUniqueId(), var10, Double::sum);
               var5.sendMessage(ChatColor.GREEN + String.format("%.2fTL yatirim yaptin! (Getiri: %%%.0f/saat)", var10, this.plugin.getInvestReturn() * 100.0));
               break;
            case "sat":
               double var12 = this.plugin.getInvestments().getOrDefault(var5.getUniqueId(), 0.0);
               if (var12 <= 0.0) {
                  var5.sendMessage(ChatColor.RED + "Aktif yatirimin yok!");
                  return true;
               }

               this.plugin.getEconomy().depositPlayer(var5, var12);
               this.plugin.getInvestments().remove(var5.getUniqueId());
               var5.sendMessage(ChatColor.GREEN + String.format("%.2fTL yatirim cekildi!", var12));
               break;
            case "bilgi":
               double var8 = this.plugin.getInvestments().getOrDefault(var5.getUniqueId(), 0.0);
               var5.sendMessage(ChatColor.GOLD + "=== Yatirim Bilgisi ===");
               var5.sendMessage(ChatColor.YELLOW + "Aktif yatirim: " + ChatColor.WHITE + String.format("%.2fTL", var8));
               var5.sendMessage(
                  ChatColor.YELLOW + "Getiri orani: " + ChatColor.WHITE + "%" + String.format("%.0f", this.plugin.getInvestReturn() * 100.0) + "/saat"
               );
               break;
            default:
               var5.sendMessage(ChatColor.YELLOW + "Kullanim: /yatirim [al/sat/bilgi]");
         }

         return true;
      }
   }
}
