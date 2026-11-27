package com.edge.armor;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class GiveCommand implements CommandExecutor {
   private final EdgeArmorSets plugin;

   public GiveCommand(EdgeArmorSets var1) {
      this.plugin = var1;
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (var4.length < 1) {
         var1.sendMessage("§cKullanım: /zirhver <desert|abyssal|void|miner> [oyuncu]");
         return true;
      } else {
         String var5 = var4[0].toLowerCase();
         if (!this.isValidSet(var5)) {
            var1.sendMessage("§cGeçersiz set! desert, abyssal, void, miner");
            return true;
         } else {
            Player var6;
            if (var4.length >= 2) {
               var6 = Bukkit.getPlayer(var4[1]);
               if (var6 == null) {
                  var1.sendMessage("§cOyuncu bulunamadı: " + var4[1]);
                  return true;
               }
            } else {
               if (!(var1 instanceof Player var7)) {
                  var1.sendMessage("§cKonsoldan hedef belirtmelisin.");
                  return true;
               }

               var6 = var7;
            }

            ItemStack var8 = this.plugin.createShulker(var5);
            var6.getInventory().addItem(new ItemStack[]{var8});
            var6.sendMessage(this.plugin.getShulkerName(var5) + " §7seti verildi!");
            if (!var1.equals(var6)) {
               var1.sendMessage(var6.getName() + " oyuncusuna " + this.plugin.getShulkerName(var5) + " §7seti verildi.");
            }

            return true;
         }
      }
   }

   private boolean isValidSet(String var1) {
      return "desert".equals(var1) || "abyssal".equals(var1) || "void".equals(var1) || "miner".equals(var1);
   }
}
