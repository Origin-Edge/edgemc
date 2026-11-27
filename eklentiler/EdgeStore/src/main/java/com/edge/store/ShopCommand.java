package com.edge.store;

import org.bukkit.ChatColor;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ShopCommand implements CommandExecutor {
   private final EdgeStore plugin;

   public ShopCommand(EdgeStore var1) {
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
               } else {
                  var5.sendMessage(ChatColor.GREEN + "Dükkan bilgileri:");
                  var5.sendMessage(ChatColor.GRAY + "Tür: " + (var8.contains("[SATICI]") ? "Satıcı" : "Alıcı"));
                  var5.sendMessage(ChatColor.GRAY + "Fiyat: " + var7.getLine(2));
                  var5.sendMessage(ChatColor.GRAY + "Eşya: " + var7.getLine(3));
                  var5.sendMessage(ChatColor.GRAY + "Tabelayı yıkarak dükkânı kapatabilirsin.");
                  return true;
               }
            }
         } else {
            var5.sendMessage(ChatColor.RED + "Bir tabela bakmalısın!");
            return true;
         }
      }
   }
}
