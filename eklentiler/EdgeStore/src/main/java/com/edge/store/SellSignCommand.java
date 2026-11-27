package com.edge.store;

import org.bukkit.ChatColor;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SellSignCommand implements CommandExecutor {
   private final EdgeStore plugin;

   public SellSignCommand(EdgeStore var1) {
      this.plugin = var1;
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (!(var1 instanceof Player var5)) {
         return true;
      } else {
         Block var6 = var5.getTargetBlockExact(5);
         if (var6 != null && var6.getState() instanceof Sign) {
            Sign var7 = (Sign)var6.getState();
            String var8 = var7.getLine(0);
            if (!var8.contains("[SATICI]") && !var8.contains("[ALICI]")) {
               var5.sendMessage(ChatColor.RED + "Bu bir dükkan tabelası değil!");
               return true;
            } else {
               String var9 = var7.getLine(1);
               if (!var9.equals(var5.getName()) && !var5.hasPermission("edgestore.admin")) {
                  var5.sendMessage(ChatColor.RED + "Bu dükkân sana ait değil!");
                  return true;
               } else if (var4.length < 1) {
                  var5.sendMessage(ChatColor.RED + "Kullanım: /dukkansat <fiyat>");
                  return true;
               } else {
                  int var10;
                  try {
                     var10 = Integer.parseInt(var4[0]);
                  } catch (NumberFormatException var12) {
                     var5.sendMessage(ChatColor.RED + "Geçersiz fiyat!");
                     return true;
                  }

                  if (var10 <= 0) {
                     var5.sendMessage(ChatColor.RED + "Pozitif bir fiyat gir!");
                     return true;
                  } else {
                     var7.setLine(2, var10 + "₺");
                     var7.update();
                     var5.sendMessage(ChatColor.GREEN + "Fiyat güncellendi: " + var10 + "₺");
                     return true;
                  }
               }
            }
         } else {
            var5.sendMessage(ChatColor.RED + "Bir tabela bakmalısın!");
            return true;
         }
      }
   }
}
