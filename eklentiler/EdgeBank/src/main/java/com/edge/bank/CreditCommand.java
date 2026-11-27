package com.edge.bank;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CreditCommand implements CommandExecutor {
   private final EdgeBank plugin;

   public CreditCommand(EdgeBank var1) {
      this.plugin = var1;
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (!(var1 instanceof Player var5)) {
         return true;
      } else if (var4.length < 1) {
         var5.sendMessage(ChatColor.YELLOW + "Kullanim: /kredi [al/ode/bilgi]");
         return true;
      } else {
         String var6 = var4[0].toLowerCase();
         switch (var6) {
            case "al":
               double var13 = this.plugin.getCredits().getOrDefault(var5.getUniqueId(), 0.0);
               if (var13 > 0.0) {
                  var5.sendMessage(ChatColor.RED + "Zaten kredin var: " + String.format("%.2fTL", var13));
                  return true;
               }

               double var10 = this.plugin.getEconomy().getBalance(var5) * 2.0;
               if (var10 < 100.0) {
                  var5.sendMessage(ChatColor.RED + "Kredi icin bakiyen yetersiz!");
                  return true;
               }

               this.plugin.getCredits().put(var5.getUniqueId(), var10);
               this.plugin.getEconomy().depositPlayer(var5, var10);
               var5.sendMessage(ChatColor.GREEN + String.format("%.2fTL kredi aldin! (Faiz: %%%.0f/saat)", var10, this.plugin.getCreditInterest() * 100.0));
               break;
            case "ode":
               double var12 = this.plugin.getCredits().getOrDefault(var5.getUniqueId(), 0.0);
               if (var12 <= 0.0) {
                  var5.sendMessage(ChatColor.RED + "Aktif kredin yok!");
                  return true;
               }

               if (!this.plugin.getEconomy().has(var5, var12)) {
                  var5.sendMessage(ChatColor.RED + "Krediyi odeyebilecek bakiyen yok! Gerekli: " + String.format("%.2fTL", var12));
                  return true;
               }

               this.plugin.getEconomy().withdrawPlayer(var5, var12);
               this.plugin.getCredits().remove(var5.getUniqueId());
               var5.sendMessage(ChatColor.GREEN + String.format("%.2fTL kredi odendi!", var12));
               break;
            case "bilgi":
               double var8 = this.plugin.getCredits().getOrDefault(var5.getUniqueId(), 0.0);
               var5.sendMessage(ChatColor.GOLD + "=== Kredi Bilgisi ===");
               var5.sendMessage(ChatColor.YELLOW + "Aktif kredi: " + ChatColor.WHITE + String.format("%.2fTL", var8));
               var5.sendMessage(
                  ChatColor.YELLOW + "Faiz orani: " + ChatColor.WHITE + "%" + String.format("%.0f", this.plugin.getCreditInterest() * 100.0) + "/saat"
               );
               break;
            default:
               var5.sendMessage(ChatColor.YELLOW + "Kullanim: /kredi [al/ode/bilgi]");
         }

         return true;
      }
   }
}
