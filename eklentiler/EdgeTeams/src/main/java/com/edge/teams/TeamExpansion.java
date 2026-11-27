package com.edge.teams;

import me.clip.placeholderapi.PlaceholderAPI;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;

public class TeamExpansion extends PlaceholderExpansion {
   private final EdgeTeams plugin;

   public TeamExpansion(EdgeTeams var1) {
      this.plugin = var1;
   }

   public String getIdentifier() {
      return "edgeteams";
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

   public String onPlaceholderRequest(Player var1, String var2) {
      if (var1 == null) {
         return "";
      } else if (var2.equals("team")) {
         String var7 = this.plugin.getTeamName(var1.getUniqueId());
         return var7 != null ? var7 : "Yok";
      } else if (!var2.equals("team_leader")) {
         if (var2.equals("name") || var2.equals("name_colored")) {
            String var6 = PlaceholderAPI.setPlaceholders(var1, "%luckperms_primary_group_name%");
            String var4 = this.getRankColor(var6);
            return var4 + var1.getName();
         } else if (var2.equals("rank_color")) {
            String var5 = PlaceholderAPI.setPlaceholders(var1, "%luckperms_primary_group_name%");
            return this.getRankColor(var5);
         } else {
            return null;
         }
      } else {
         EdgeTeams.Team var3 = this.plugin.getTeamByPlayer(var1.getUniqueId());
         return var3 != null && var3.leader.equals(var1.getUniqueId()) ? "true" : "false";
      }
   }

   private String getRankColor(String var1) {
      if (var1 == null) {
         return "&f";
      } else {
         String var2 = var1.toLowerCase();
         switch (var2) {
            case "kurucu":
               return "&4&l";
            case "yonetici":
               return "&5&l";
            case "admin":
               return "&b&l";
            case "tester":
               return "&e&l";
            case "edgevip":
               return "&9&l";
            case "ultravip":
               return "&d&l";
            case "vip":
               return "&6&l";
            default:
               return "&f";
         }
      }
   }
}
