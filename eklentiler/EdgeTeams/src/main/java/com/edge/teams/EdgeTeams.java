package com.edge.teams;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class EdgeTeams extends JavaPlugin {
   private Map<String, EdgeTeams.Team> teams = new HashMap<>();
   private Map<UUID, String> playerTeam = new HashMap<>();
   private Map<UUID, String> invites = new HashMap<>();
   private File dataFile;

   public void onEnable() {
      this.dataFile = new File(this.getDataFolder(), "teams.yml");
      this.loadData();
      if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
         try {
            new TeamExpansion(this).register();
            this.getLogger().info("PlaceholderAPI hooklandi: %edgeteams_team%");
         } catch (Exception var2) {
            this.getLogger().warning("PAPI hook hatasi: " + var2.getMessage());
         }
      }

      this.getLogger().info("EdgeTeams etkin - /takim");
   }

   public void onDisable() {
      this.saveData();
   }

   void loadData() {
      if (this.dataFile.exists()) {
         YamlConfiguration var1 = YamlConfiguration.loadConfiguration(this.dataFile);

         for (String var3 : var1.getKeys(false)) {
            String var4 = var1.getString(var3 + ".leader");
            if (var4 != null) {
               UUID var5 = UUID.fromString(var4);
               List var6 = var1.getStringList(var3 + ".members");
               HashSet var7 = new HashSet();

               for (String var9 : (Iterable<String>) (Iterable<?>) (var6)) {
                  try {
                     var7.add(UUID.fromString(var9));
                  } catch (Exception var12) {
                  }
               }

               EdgeTeams.Team var13 = new EdgeTeams.Team(var3, var5, var7);
               String var14 = var3.toLowerCase();
               this.teams.put(var14, var13);

               for (UUID var11 : (Iterable<UUID>) (Iterable<?>) (var7)) {
                  this.playerTeam.put(var11, var14);
               }

               this.playerTeam.put(var5, var14);
            }
         }
      }
   }

   void saveData() {
      try {
         this.getDataFolder().mkdirs();
         YamlConfiguration var1 = new YamlConfiguration();

         for (EdgeTeams.Team var3 : this.teams.values()) {
            var1.set(var3.name + ".leader", var3.leader.toString());
            ArrayList var4 = new ArrayList();

            for (UUID var6 : var3.members) {
               var4.add(var6.toString());
            }

            var1.set(var3.name + ".members", var4);
         }

         var1.save(this.dataFile);
      } catch (IOException var7) {
         this.getLogger().warning("Kayit hatasi: " + var7.getMessage());
      }
   }

   public String getTeamName(UUID var1) {
      String var2 = this.playerTeam.get(var1);
      if (var2 == null) {
         return null;
      } else {
         EdgeTeams.Team var3 = this.teams.get(var2);
         return var3 != null ? var3.name : null;
      }
   }

   public EdgeTeams.Team getTeam(String var1) {
      return this.teams.get(var1.toLowerCase());
   }

   public EdgeTeams.Team getTeamByPlayer(UUID var1) {
      String var2 = this.playerTeam.get(var1);
      return var2 == null ? null : this.teams.get(var2);
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (!(var1 instanceof Player var5)) {
         var1.sendMessage("Oyun ici komut.");
         return true;
      } else if (var4.length == 0) {
         this.help(var5);
         return true;
      } else {
         String var6 = var4[0].toLowerCase();
         switch (var6) {
            case "olustur":
            case "oluştur":
            case "create":
               if (var4.length < 2) {
                  var5.sendMessage(this.color("&cKullanim: /takim olustur <isim>"));
                  return true;
               }

               String var24 = var4[1];
               if (!var24.matches("[a-zA-Z0-9_]{3,16}")) {
                  var5.sendMessage(this.color("&cIsim 3-16 karakter, sadece harf/rakam/_"));
                  return true;
               }

               if (this.getTeamByPlayer(var5.getUniqueId()) != null) {
                  var5.sendMessage(this.color("&cZaten bir takimdasin!"));
                  return true;
               }

               if (this.teams.containsKey(var24.toLowerCase())) {
                  var5.sendMessage(this.color("&cBu isimde takim var!"));
                  return true;
               }

               EdgeTeams.Team var32 = new EdgeTeams.Team(var24, var5.getUniqueId(), new HashSet<>());
               var32.members.add(var5.getUniqueId());
               this.teams.put(var24.toLowerCase(), var32);
               this.playerTeam.put(var5.getUniqueId(), var24.toLowerCase());
               this.saveData();
               var5.sendMessage(this.color("&aTakim olusturuldu: &e" + var24));
               break;
            case "davet":
            case "invite":
               if (var4.length < 2) {
                  var5.sendMessage(this.color("&cKullanim: /takim davet <oyuncu>"));
                  return true;
               }

               EdgeTeams.Team var23 = this.getTeamByPlayer(var5.getUniqueId());
               if (var23 == null) {
                  var5.sendMessage(this.color("&cBir takimda degilsin!"));
                  return true;
               }

               if (!var23.leader.equals(var5.getUniqueId())) {
                  var5.sendMessage(this.color("&cSadece lider davet edebilir!"));
                  return true;
               }

               Player var31 = Bukkit.getPlayer(var4[1]);
               if (var31 == null) {
                  var5.sendMessage(this.color("&cOyuncu bulunamadi / cevrimici degil."));
                  return true;
               }

               if (this.getTeamByPlayer(var31.getUniqueId()) != null) {
                  var5.sendMessage(this.color("&cOyuncu zaten bir takimda!"));
                  return true;
               }

               this.invites.put(var31.getUniqueId(), var23.name.toLowerCase());
               var5.sendMessage(this.color("&a" + var31.getName() + " davet edildi."));
               var31.sendMessage(this.color("&e" + var23.name + " &atakimina davet edildin! &a/takim kabul &7veya &c/takim reddet"));
               break;
            case "kabul":
            case "accept":
               String var22 = this.invites.get(var5.getUniqueId());
               if (var22 == null) {
                  var5.sendMessage(this.color("&cDavetiniz yok!"));
                  return true;
               }

               EdgeTeams.Team var30 = this.teams.get(var22);
               if (var30 == null) {
                  this.invites.remove(var5.getUniqueId());
                  var5.sendMessage(this.color("&cTakim artik yok."));
                  return true;
               }

               var30.members.add(var5.getUniqueId());
               this.playerTeam.put(var5.getUniqueId(), var22);
               this.invites.remove(var5.getUniqueId());
               this.saveData();
               var5.sendMessage(this.color("&a" + var30.name + " takimina katildin!"));

               for (UUID var41 : var30.members) {
                  Player var45 = Bukkit.getPlayer(var41);
                  if (var45 != null && !var45.equals(var5)) {
                     var45.sendMessage(this.color("&e" + var5.getName() + " &atakima katildi!"));
                  }
               }
               break;
            case "reddet":
            case "reject":
            case "red":
               if (!this.invites.containsKey(var5.getUniqueId())) {
                  var5.sendMessage(this.color("&cDavetiniz yok!"));
                  return true;
               }

               this.invites.remove(var5.getUniqueId());
               var5.sendMessage(this.color("&7Davet reddedildi."));
               break;
            case "ayril":
            case "ayrıl":
            case "leave":
               EdgeTeams.Team var21 = this.getTeamByPlayer(var5.getUniqueId());
               if (var21 == null) {
                  var5.sendMessage(this.color("&cBir takimda degilsin!"));
                  return true;
               }

               if (var21.leader.equals(var5.getUniqueId())) {
                  var5.sendMessage(this.color("&cLider ayrilamaz! /takim dagit kullanin."));
                  return true;
               }

               var21.members.remove(var5.getUniqueId());
               this.playerTeam.remove(var5.getUniqueId());
               this.saveData();
               var5.sendMessage(this.color("&7Takimdan ayrildin."));

               for (UUID var36 : var21.members) {
                  Player var40 = Bukkit.getPlayer(var36);
                  if (var40 != null) {
                     var40.sendMessage(this.color("&7" + var5.getName() + " takimdan ayrildi."));
                  }
               }
               break;
            case "at":
            case "kick":
               if (var4.length < 2) {
                  var5.sendMessage(this.color("&cKullanim: /takim at <oyuncu>"));
                  return true;
               }

               EdgeTeams.Team var20 = this.getTeamByPlayer(var5.getUniqueId());
               if (var20 == null) {
                  var5.sendMessage(this.color("&cBir takimda degilsin!"));
                  return true;
               }

               if (!var20.leader.equals(var5.getUniqueId())) {
                  var5.sendMessage(this.color("&cSadece lider atabilir!"));
                  return true;
               }

               Player var28 = Bukkit.getPlayer(var4[1]);
               UUID var35 = null;
               Object var39 = null;
               if (var28 != null) {
                  var35 = var28.getUniqueId();
               } else {
                  for (Entry var47 : this.playerTeam.entrySet()) {
                     if (((String)var47.getValue()).equals(var20.name.toLowerCase())) {
                        Player var15 = Bukkit.getOfflinePlayer((UUID)var47.getKey()).getPlayer();
                     }
                  }

                  try {
                     var35 = Bukkit.getOfflinePlayer(var4[1]).getUniqueId();
                  } catch (Exception var16) {
                  }
               }

               if (var35 == null || !this.playerTeam.getOrDefault(var35, "").equals(var20.name.toLowerCase())) {
                  var5.sendMessage(this.color("&cOyuncu takiminda degil!"));
                  return true;
               }

               if (var35.equals(var20.leader)) {
                  var5.sendMessage(this.color("&cLideri atamazsin!"));
                  return true;
               }

               var20.members.remove(var35);
               this.playerTeam.remove(var35);
               this.saveData();
               var5.sendMessage(this.color("&aOyuncu takimdan atildi."));
               Player var44 = Bukkit.getPlayer(var35);
               if (var44 != null) {
                  var44.sendMessage(this.color("&c" + var20.name + " takimindan atildin!"));
               }
               break;
            case "dagit":
            case "dağıt":
            case "disband":
            case "sil":
               EdgeTeams.Team var19 = this.getTeamByPlayer(var5.getUniqueId());
               if (var19 == null) {
                  var5.sendMessage(this.color("&cBir takimda degilsin!"));
                  return true;
               }

               if (!var19.leader.equals(var5.getUniqueId())) {
                  var5.sendMessage(this.color("&cSadece lider dagitabilir!"));
                  return true;
               }

               for (UUID var34 : new HashSet<>(var19.members)) {
                  this.playerTeam.remove(var34);
               }

               this.playerTeam.remove(var19.leader);
               this.teams.remove(var19.name.toLowerCase());
               this.invites.entrySet().removeIf(var1x -> var1x.getValue().equals(var19.name.toLowerCase()));
               this.saveData();
               var5.sendMessage(this.color("&cTakim dagitildi: " + var19.name));
               break;
            case "bilgi":
            case "info":
               EdgeTeams.Team var18;
               if (var4.length >= 2) {
                  var18 = this.getTeam(var4[1]);
               } else {
                  var18 = this.getTeamByPlayer(var5.getUniqueId());
               }

               if (var18 == null) {
                  var5.sendMessage(this.color("&cTakim bulunamadi!"));
                  return true;
               }

               var5.sendMessage(this.color("&8&m                    "));
               var5.sendMessage(this.color("&6&lTakim: &e" + var18.name));
               String var26 = Bukkit.getOfflinePlayer(var18.leader).getName();
               if (var26 == null) {
                  var26 = var18.leader.toString().substring(0, 8);
               }

               var5.sendMessage(this.color("&7Lider: &f" + var26));
               var5.sendMessage(this.color("&7Uyeler (" + var18.members.size() + "):"));

               for (UUID var38 : var18.members) {
                  String var42 = Bukkit.getOfflinePlayer(var38).getName();
                  if (var42 == null) {
                     var42 = var38.toString().substring(0, 8);
                  }

                  String var46 = var38.equals(var18.leader) ? " &6[Lider]" : "";
                  var5.sendMessage(this.color(" &7- &f" + var42 + var46));
               }

               var5.sendMessage(this.color("&8&m                    "));
               break;
            case "liste":
            case "list":
               if (this.teams.isEmpty()) {
                  var5.sendMessage(this.color("&7Hic takim yok."));
                  return true;
               }

               var5.sendMessage(this.color("&6&lTakimlar (" + this.teams.size() + "):"));

               for (EdgeTeams.Team var25 : this.teams.values()) {
                  var5.sendMessage(
                     this.color(
                        " &7- &e" + var25.name + " &7(" + var25.members.size() + " uye) &8- Lider: &f" + Bukkit.getOfflinePlayer(var25.leader).getName()
                     )
                  );
               }
               break;
            case "chat":
            case "c":
            case "mesaj":
               EdgeTeams.Team var9 = this.getTeamByPlayer(var5.getUniqueId());
               if (var9 == null) {
                  var5.sendMessage(this.color("&cBir takimda degilsin!"));
                  return true;
               }

               if (var4.length < 2) {
                  var5.sendMessage(this.color("&cKullanim: /takim chat <mesaj>"));
                  return true;
               }

               String var10 = String.join(" ", Arrays.copyOfRange(var4, 1, var4.length));
               String var11 = this.color("&8[&6Takim&8] &e" + var5.getName() + "&8: &f" + var10);

               for (UUID var13 : var9.members) {
                  Player var14 = Bukkit.getPlayer(var13);
                  if (var14 != null) {
                     var14.sendMessage(var11);
                  }
               }
               break;
            default:
               this.help(var5);
         }

         return true;
      }
   }

   void help(Player var1) {
      var1.sendMessage(this.color("&8&m                    "));
      var1.sendMessage(this.color("&6&lTakim Komutlari:"));
      var1.sendMessage(this.color("&e/takim olustur <isim> &7- Takim kur"));
      var1.sendMessage(this.color("&e/takim davet <oyuncu> &7- Davet et (lider)"));
      var1.sendMessage(this.color("&e/takim kabul &7- Daveti kabul et"));
      var1.sendMessage(this.color("&e/takim reddet &7- Daveti reddet"));
      var1.sendMessage(this.color("&e/takim ayril &7- Takimdan ayril"));
      var1.sendMessage(this.color("&e/takim at <oyuncu> &7- Uye at (lider)"));
      var1.sendMessage(this.color("&e/takim dagit &7- Takimi dagit (lider)"));
      var1.sendMessage(this.color("&e/takim bilgi [takim] &7- Bilgi gor"));
      var1.sendMessage(this.color("&e/takim liste &7- Takimlari listele"));
      var1.sendMessage(this.color("&e/takim chat <mesaj> &7- Takim sohbeti"));
      var1.sendMessage(this.color("&8&m                    "));
   }

   String color(String var1) {
      return ChatColor.translateAlternateColorCodes('&', var1);
   }

   public static class Team {
      String name;
      UUID leader;
      Set<UUID> members;

      Team(String var1, UUID var2, Set<UUID> var3) {
         this.name = var1;
         this.leader = var2;
         this.members = var3;
      }
   }
}
