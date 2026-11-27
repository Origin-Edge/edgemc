package com.edge.format;

import java.util.Locale;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.milkbowl.vault.economy.Economy;
import org.black_ixx.playerpoints.PlayerPoints;
import org.black_ixx.playerpoints.PlayerPointsAPI;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

public class EdgeFmtExpansion extends PlaceholderExpansion {
   public String getIdentifier() {
      return "edgefmt";
   }

   public String getAuthor() {
      return "Edge";
   }

   public String getVersion() {
      return "1.0";
   }

   public boolean persist() {
      return true;
   }

   public String onRequest(OfflinePlayer var1, String var2) {
      if (var1 == null) {
         return "0";
      } else {
         String var3 = var2.toLowerCase(Locale.ROOT);
         switch (var3) {
            case "para":
            case "balance":
               Economy var7 = (Economy)Bukkit.getServicesManager().getRegistration(Economy.class).getProvider();
               if (var7 == null) {
                  return "0";
               }

               return this.fmt(var7.getBalance(var1));
            case "puan":
            case "points":
               PlayerPoints var5 = (PlayerPoints)Bukkit.getPluginManager().getPlugin("PlayerPoints");
               if (var5 == null) {
                  return "0";
               }

               PlayerPointsAPI var6 = var5.getAPI();
               return this.fmt(var6.look(var1.getUniqueId()));
            default:
               return null;
         }
      }
   }

   private String fmt(double var1) {
      long var3 = (long)Math.floor(var1);
      long var5 = Math.abs(var3);
      if (var5 >= 1000000000L) {
         return this.trim(var3 / 1.0E9) + "b";
      } else if (var5 >= 1000000L) {
         return this.trim(var3 / 1000000.0) + "m";
      } else {
         return var5 >= 1000L ? this.trim(var3 / 1000.0) + "k" : String.valueOf(var3);
      }
   }

   private String trim(double var1) {
      double var3 = Math.round(var1 * 10.0) / 10.0;
      return var3 == Math.floor(var3) ? String.valueOf((long)var3) : String.format(Locale.ROOT, "%.1f", var3);
   }
}
