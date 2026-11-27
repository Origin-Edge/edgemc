package com.edge.format;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class EdgeFormat extends JavaPlugin {
   public void onEnable() {
      if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") == null) {
         this.getLogger().severe("PlaceholderAPI bulunamadi, kapatiliyor.");
         Bukkit.getPluginManager().disablePlugin(this);
      } else {
         EdgeFmtExpansion var1 = new EdgeFmtExpansion();
         if (var1.register()) {
            this.getLogger().info("EdgeFormat v1.0 enabled. %edgefmt_balance% ve %edgefmt_points% hazir.");
         } else {
            this.getLogger().severe("Expansion kayit edilemedi.");
         }
      }
   }
}
