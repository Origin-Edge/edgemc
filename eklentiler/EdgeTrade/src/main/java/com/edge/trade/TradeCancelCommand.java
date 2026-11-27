package com.edge.trade;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TradeCancelCommand implements CommandExecutor {
   private final EdgeTrade plugin;

   public TradeCancelCommand(EdgeTrade var1) {
      this.plugin = var1;
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (!(var1 instanceof Player var5)) {
         return true;
      } else {
         EdgeTrade.TradeSession var6 = this.plugin.getSessions().get(var5.getUniqueId());
         if (var6 == null) {
            var5.sendMessage(ChatColor.RED + "Aktif takasın yok!");
            return true;
         } else {
            this.plugin.cancelSession(var6);
            return true;
         }
      }
   }
}
