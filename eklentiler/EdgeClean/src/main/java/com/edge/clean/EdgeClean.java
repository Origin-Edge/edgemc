package com.edge.clean;

import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.plugin.java.JavaPlugin;

public class EdgeClean extends JavaPlugin implements CommandExecutor {
   private static final String VERSION = "1.0";
   private int taskId = -1;
   private long removedTotal = 0L;

   public void onEnable() {
      this.saveDefaultConfig();
      if (this.getCommand("edgeclean") != null) {
         this.getCommand("edgeclean").setExecutor(this);
      }

      this.startTask();
      this.getLogger().info("EdgeClean v1.0 enabled. Yer temizleyici aktif.");
   }

   public void onDisable() {
      this.stopTask();
   }

   private void startTask() {
      this.stopTask();
      if (this.getConfig().getBoolean("cleanup.enabled", true)) {
         long var1 = this.getConfig().getLong("cleanup.interval-seconds", 120L);
         if (var1 > 0L) {
            this.taskId = this.getServer().getScheduler().scheduleSyncRepeatingTask(this, this::cleanAll, var1 * 20L, var1 * 20L);
         }
      }
   }

   private void stopTask() {
      if (this.taskId != -1) {
         this.getServer().getScheduler().cancelTask(this.taskId);
         this.taskId = -1;
      }
   }

   private int cleanAll() {
      int var1 = 0;
      int var2 = this.getConfig().getInt("cleanup.max-clear-per-pass", 0);
      int var3 = this.getConfig().getInt("cleanup.grace-ticks", 40);
      var var4 = this.getConfig().getStringList("cleanup.excluded-items");

      for (World var6 : this.getServer().getWorlds()) {
         for (Entity var8 : var6.getEntities()) {
            if (var8 instanceof Item var9) {
               String var10 = var9.getItemStack().getType().name();
               if (!this.isExcluded(var10, var4) && var9.getTicksLived() >= var3) {
                  var9.remove();
                  if (var2 > 0 && ++var1 >= var2) {
                     return var1;
                  }
               }
            }
         }
      }

      return var1;
   }

   private boolean isExcluded(String var1, List<String> var2) {
      if (var1.endsWith("_BOAT")) {
         return true;
      } else {
         for (String var4 : var2) {
            if (var4.equalsIgnoreCase(var1)) {
               return true;
            }
         }

         return false;
      }
   }

   private void logRemoved(int var1) {
      this.removedTotal += var1;
      this.getLogger().info("Temizlik: " + var1 + " esya kaldirildi (toplam: " + this.removedTotal + ").");
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (var4.length > 0 && var4[0].equalsIgnoreCase("info")) {
         var1.sendMessage(this.color("&6&lEdgeClean v1.0"));
         var1.sendMessage(
            this.color(
               "&7Periyodik: &e"
                  + (this.taskId != -1 ? "Aktif" : "Kapali")
                  + " &7(Aralik: &e"
                  + this.getConfig().getLong("cleanup.interval-seconds", 120L)
                  + "sn&7)"
            )
         );
         var1.sendMessage(this.color("&7Toplam temizlenen: &e" + this.removedTotal));
         var1.sendMessage(this.color("&7Hariç: &etekneler &7ve &ecanlilar&7."));
         return true;
      } else if (var4.length > 0 && var4[0].equalsIgnoreCase("toggle")) {
         if (this.taskId != -1) {
            this.stopTask();
            var1.sendMessage(this.color("&ePeriyodik temizlik &ckapatildi&e. Manuel: &7/edgeclean"));
         } else {
            this.startTask();
            var1.sendMessage(this.color("&ePeriyodik temizlik &aacildi&e."));
         }

         return true;
      } else {
         int var5 = this.cleanAll();
         this.logRemoved(var5);
         var1.sendMessage(this.color("&aTemizlik tamamlandi. &e" + var5 + "&a esya kaldirildi."));
         return true;
      }
   }

   private String color(String var1) {
      return ChatColor.translateAlternateColorCodes('&', var1);
   }
}
