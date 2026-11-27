package com.edge.ban;

import com.destroystokyo.paper.event.server.ServerTickEndEvent;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Deque;
import java.util.UUID;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerLoginEvent.Result;
import org.bukkit.plugin.java.JavaPlugin;

public class EdgeBan extends JavaPlugin implements Listener, CommandExecutor {
   private static final String VERSION = "2.0";
   private File dataFile;
   private FileConfiguration data;
   private final SimpleDateFormat fmt = new SimpleDateFormat("dd.MM.yyyy HH:mm");
   private final Deque<Long> intervals = new ArrayDeque<>();
   private long lastTickNanos = -1L;

   public void onEnable() {
      this.saveDefaultConfig();
      this.dataFile = new File(this.getDataFolder(), "data.yml");
      if (!this.dataFile.exists()) {
         this.saveResource("data.yml", false);
      }

      this.data = YamlConfiguration.loadConfiguration(this.dataFile);
      this.getServer().getPluginManager().registerEvents(this, this);

      for (String var4 : new String[]{"edgeban", "edgeban-strict", "edgeunban", "edgebanlist"}) {
         if (this.getCommand(var4) != null) {
            this.getCommand(var4).setExecutor(this);
         }
      }

      this.getLogger().info("EdgeBan v2.0 enabled. Lag korumali otomatik ban aktif.");
   }

   public void onDisable() {
      this.saveData();
   }

   private void saveData() {
      try {
         this.data.save(this.dataFile);
      } catch (IOException var2) {
         this.getLogger().severe("data.yml kaydedilemedi: " + var2.getMessage());
      }
   }

   @EventHandler
   public void onServerTick(ServerTickEndEvent var1) {
      long var2 = System.nanoTime();
      if (this.lastTickNanos != -1L) {
         long var4 = Math.max(20, this.getConfig().getInt("lag-window-seconds", 15) * 20);
         this.intervals.addLast(var2 - this.lastTickNanos);

         while (this.intervals.size() > var4) {
            this.intervals.pollFirst();
         }
      }

      this.lastTickNanos = var2;
   }

   private double currentTps() {
      long var1 = System.nanoTime();
      if (this.lastTickNanos != -1L) {
         long var3 = var1 - this.lastTickNanos;
         if (var3 > 250000000L) {
            double var10 = 1.0E9 / var3;
            return Math.max(0.5, Math.min(20.0, var10));
         }
      }

      if (this.intervals.size() < 20) {
         return 20.0;
      } else {
         long var8 = 0L;

         for (long var6 : this.intervals) {
            var8 += var6;
         }

         double var9 = (double)var8 / this.intervals.size();
         return Math.min(20.0, 1.0E9 / var9);
      }
   }

   @EventHandler(
      priority = EventPriority.LOWEST
   )
   public void onLogin(PlayerLoginEvent var1) {
      String var2 = var1.getPlayer().getUniqueId().toString();
      ConfigurationSection var3 = this.data.getConfigurationSection("bans." + var2);
      if (var3 != null) {
         long var4 = var3.getLong("expiresAt", -1L);
         if (var4 != -1L && System.currentTimeMillis() > var4) {
            this.data.set("bans." + var2, null);
            this.saveData();
            this.getLogger().info("Ban suresi doldu, kaldirildi: " + var3.getString("name", var2));
         } else {
            String var6 = var3.getString("name", var1.getPlayer().getName());
            String var7 = var3.getString("reason", "Belirtilmedi");
            String var8 = this.color(this.getConfig().getString("kick-message"))
               .replace("%player%", var6)
               .replace("%reason%", var7)
               .replace("%expires%", var4 == -1L ? "Suresiz" : this.fmt.format(new Date(var4)));
            var1.disallow(Result.KICK_BANNED, var8);
            this.getLogger().info("EdgeBan login engelledi: " + var6 + " sebep: " + var7);
         }
      }
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      String var5 = var2.getName().toLowerCase();
      switch (var5) {
         case "edgeban":
            return this.ban(var1, var4, false);
         case "edgeban-strict":
            return this.ban(var1, var4, true);
         case "edgeunban":
            return this.unban(var1, var4);
         case "edgebanlist":
            return this.list(var1, var4);
         default:
            return false;
      }
   }

   private boolean ban(CommandSender var1, String[] var2, boolean var3) {
      if (var2.length < 2) {
         var1.sendMessage(this.color("&cKullanim: /" + (var3 ? "edgeban-strict" : "edgeban") + " <oyuncu> <sure> [sebep]"));
         var1.sendMessage(this.color("&7Sure ornekleri: &e7d&7, &e24h&7, &e60m&7, &eperm&7, &esuresiz"));
         var1.sendMessage(this.color("&7Otomatik sistemler icin sebebe &e[AUTO]&7 eklenir, lag korumasi uygulanir."));
         return true;
      } else {
         OfflinePlayer var4 = this.getServer().getOfflinePlayer(var2[0]);
         if (var4 != null && var4.getUniqueId() != null) {
            boolean var5 = false;
            String var6 = "";

            for (int var7 = 2; var7 < var2.length; var7++) {
               if (var2[var7].equalsIgnoreCase("[AUTO]")) {
                  var5 = true;
               } else if (var6.isEmpty()) {
                  var6 = var2[var7];
               } else {
                  var6 = var6 + " " + var2[var7];
               }
            }

            if (var6.isEmpty()) {
               var6 = var3 ? "Belirtilmedi" : "Belirtilmedi";
            }

            if (var5 && !var3 && this.getConfig().getBoolean("auto-ban-lag-protection", true)) {
               double var15 = this.currentTps();
               double var9 = this.getConfig().getDouble("lag-tps-threshold", 17.0);
               if (var15 < var9) {
                  String var18 = var4.getUniqueId().toString();
                  this.data
                     .set("skippedAutoBans." + var18 + "." + System.currentTimeMillis(), var2[0] + " | " + var6 + " | TPS=" + String.format("%.1f", var15));
                  this.saveData();
                  String var19 = "EdgeBan: OTOMATIK BAN LAG YUZUNDEN ATLANDI: "
                     + var2[0]
                     + " sebep: "
                     + var6
                     + " TPS="
                     + String.format("%.1f", var15)
                     + " (esik: "
                     + var9
                     + ") - manuel inceleme gerekli";
                  this.getLogger().warning(var19);
                  this.alertOps(
                     "&6[EdgeBan] &e"
                        + var2[0]
                        + " &cotomatik ban lag yuzunden atlanildi&7 (TPS="
                        + String.format("%.1f", var15)
                        + "). &6Sebep: &f"
                        + var6
                        + " &6- manuel incele!"
                  );
                  var1.sendMessage(
                     this.color(
                        "&6[EdgeBan] &e"
                           + var2[0]
                           + " &cotomatik ban lag yuzunden atlanildi &7(TPS="
                           + String.format("%.1f", var15)
                           + "). &6Manuel inceleme gerekli."
                     )
                  );
                  return true;
               }
            }

            long var16 = this.parseDuration(var2[1]);
            UUID var17 = var4.getUniqueId();
            String var10 = var17.toString();
            ConfigurationSection var11 = this.data.createSection("bans." + var10);
            var11.set("name", var2[0]);
            var11.set("reason", var6);
            var11.set("expiresAt", var16);
            var11.set("adminRemovable", !var3);
            var11.set("auto", var5);
            var11.set("bannedAt", System.currentTimeMillis());
            this.saveData();
            String var12 = var16 == -1L ? "Suresiz" : this.fmt.format(new Date(var16));
            var1.sendMessage(
               this.color(
                  "&aBanlandi: &e"
                     + var2[0]
                     + " &a| Sebep: &f"
                     + var6
                     + " &a| Bitis: &f"
                     + var12
                     + (var5 ? " &e| (OTOMATIK)" : "")
                     + (var3 ? " &c| (STRICT - admin kaldiramaz)" : "")
               )
            );
            Player var13 = this.getServer().getPlayer(var17);
            if (var13 != null && var13.isOnline()) {
               String var14 = this.color(this.getConfig().getString("kick-message"))
                  .replace("%player%", var2[0])
                  .replace("%reason%", var6)
                  .replace("%expires%", var12);
               var13.kickPlayer(var14);
            }

            this.getLogger().info("EdgeBan: " + var2[0] + " banlandi (strict=" + var3 + " auto=" + var5 + ") sebep: " + var6 + " bitis: " + var12);
            return true;
         } else {
            var1.sendMessage(this.color("&cOyuncu bulunamadi: " + var2[0]));
            return true;
         }
      }
   }

   private boolean unban(CommandSender var1, String[] var2) {
      if (var2.length < 1) {
         var1.sendMessage(this.color("&cKullanim: /edgeunban <oyuncu> [--force]"));
         return true;
      } else {
         String var3 = var2[0];
         boolean var4 = false;

         for (String var8 : var2) {
            if (var8.equalsIgnoreCase("--force")) {
               var4 = true;
            }
         }

         if (var3.equalsIgnoreCase("--force")) {
            var1.sendMessage(this.color("&cKullanim: /edgeunban <oyuncu> [--force]"));
            return true;
         } else {
            OfflinePlayer var9 = this.getServer().getOfflinePlayer(var3);
            if (var9 != null && var9.getUniqueId() != null) {
               String var10 = var9.getUniqueId().toString();
               ConfigurationSection var11 = this.data.getConfigurationSection("bans." + var10);
               if (var11 == null) {
                  var1.sendMessage(this.color("&cBu oyuncu banli degil: " + var3));
                  return true;
               } else if (var11.getBoolean("adminRemovable", true)) {
                  this.data.set("bans." + var10, null);
                  this.saveData();
                  var1.sendMessage(this.color("&aBan kaldirildi: " + var3));
                  this.getLogger().info("EdgeBan: " + var3 + " ban kaldirildi (" + var1.getName() + ")");
                  return true;
               } else {
                  boolean var12 = var1 instanceof ConsoleCommandSender
                     || this.getConfig().getBoolean("force-unban-enabled", true) && var1.hasPermission("edgeban.admin");
                  if (var4 && var12) {
                     this.data.set("bans." + var10, null);
                     this.saveData();
                     var1.sendMessage(this.color("&aSTRICT ban &e(force)&a ile kaldirildi: " + var3));
                     this.getLogger().info("EdgeBan: " + var3 + " STRICT ban --force ile kaldirildi (" + var1.getName() + ")");
                     return true;
                  } else {
                     var1.sendMessage(this.color("&4&lBu ban kaldirilamaz!"));
                     var1.sendMessage(this.color("&7Bu ban &cSTRICT&7 olarak isaretlenmis."));
                     var1.sendMessage(this.color("&7Kaldirmak icin: &e/edgeunban " + var3 + " --force"));
                     var1.sendMessage(this.color("&7(v2.0: konsol veya edgeban.admin izinli kullanici kullanabilir)"));
                     return true;
                  }
               }
            } else {
               var1.sendMessage(this.color("&cOyuncu bulunamadi: " + var3));
               return true;
            }
         }
      }
   }

   private boolean list(CommandSender var1, String[] var2) {
      ConfigurationSection var3 = this.data.getConfigurationSection("bans");
      if (var3 != null && !var3.getKeys(false).isEmpty()) {
         var1.sendMessage(this.color("&6&l=== EdgeBan Listesi ==="));

         for (String var5 : var3.getKeys(false)) {
            ConfigurationSection var6 = var3.getConfigurationSection(var5);
            if (var6 != null) {
               long var7 = var6.getLong("expiresAt", -1L);
               if (var7 == -1L || System.currentTimeMillis() <= var7) {
                  var1.sendMessage(
                     this.color(
                        "&7- &e"
                           + var6.getString("name", var5)
                           + " &7| Sebep: &f"
                           + var6.getString("reason", "-")
                           + " &7| Bitis: &f"
                           + (var7 == -1L ? "Suresiz" : this.fmt.format(new Date(var7)))
                           + (var6.getBoolean("auto", false) ? " &e[OTO]" : "")
                           + (var6.getBoolean("adminRemovable", true) ? "" : " &c[STRICT]")
                     )
                  );
               }
            }
         }

         return true;
      } else {
         var1.sendMessage(this.color("&aAktif ban yok."));
         return true;
      }
   }

   private void alertOps(String var1) {
      String var2 = this.color(var1);

      for (Player var4 : this.getServer().getOnlinePlayers()) {
         if (var4.isOp() || var4.hasPermission("edgeban.admin")) {
            var4.sendMessage(var2);
         }
      }
   }

   private long parseDuration(String var1) {
      String var2 = var1.toLowerCase();
      if (!var2.equals("perm") && !var2.equals("suresiz") && !var2.equals("0")) {
         try {
            char var3 = var2.charAt(var2.length() - 1);
            long var4 = Long.parseLong(var2.substring(0, var2.length() - 1));
            switch (var3) {
               case 'd':
                  return System.currentTimeMillis() + var4 * 86400000L;
               case 'h':
                  return System.currentTimeMillis() + var4 * 3600000L;
               case 'm':
                  return System.currentTimeMillis() + var4 * 60000L;
               case 's':
                  return System.currentTimeMillis() + var4 * 1000L;
               case 'w':
                  return System.currentTimeMillis() + var4 * 604800000L;
               default:
                  return System.currentTimeMillis() + var4 * 60000L;
            }
         } catch (NumberFormatException var6) {
            return System.currentTimeMillis() + 60000L;
         }
      } else {
         return -1L;
      }
   }

   private String color(String var1) {
      return ChatColor.translateAlternateColorCodes('&', var1);
   }
}
