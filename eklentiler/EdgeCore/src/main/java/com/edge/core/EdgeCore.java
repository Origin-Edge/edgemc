package com.edge.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.server.ServerListPingEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class EdgeCore extends JavaPlugin implements Listener, CommandExecutor, TabCompleter {
   private FileConfiguration cfg;
   private boolean onlineMode;

   public void onEnable() {
      this.saveDefaultConfig();
      this.cfg = this.getConfig();
      this.onlineMode = this.getServer().getOnlineMode();
      this.getServer().getPluginManager().registerEvents(this, this);
      this.getLogger().info("EdgeCore v1.0 enabled. online-mode=" + this.onlineMode);
   }

   public void onDisable() {
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onPing(ServerListPingEvent var1) {
      String var2 = this.color(this.cfg.getString("motd.line1", "&6&lEdge SMP"));
      String var3 = this.color(this.cfg.getString("motd.line2", "&7Premium &8| &71.21.11 &8| &eSunucuya hos geldiniz!"));
      var1.setMotd(var2 + "\n" + var3);
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onJoin(PlayerJoinEvent var1) {
      Player var2 = var1.getPlayer();
      String var3 = this.cfg.getString("join-message", "&8[&a+&8] &e%player% &7sunucuya katildi!");
      var3 = var3.replace("%player%", var2.getName());
      var1.setJoinMessage(this.color(var3));
      String var4 = this.color(this.cfg.getString("welcome.title", "&6Edge SMP"));
      String var5 = this.color(this.cfg.getString("welcome.subtitle", "&7Hosgeldin, &e%player%&7!").replace("%player%", var2.getName()));
      var2.sendTitle(var4, var5, 10, 60, 10);
      if (!var2.hasPlayedBefore()) {
         String var6 = this.cfg.getString("welcome.first-join", "&6&lEdge SMP'ye hos geldin, &e%player%&6!");
         var2.sendMessage(this.color(var6.replace("%player%", var2.getName())));

         for (String var8 : this.cfg.getStringList("welcome.lines")) {
            var2.sendMessage(this.color(var8.replace("%player%", var2.getName())));
         }
      }

      if (!this.onlineMode && this.cfg.getBoolean("skin-restore.enabled", true)) {
         this.restoreSkin(var2);
      }
   }

   @EventHandler(
      priority = EventPriority.LOWEST
   )
   public void onLogin(PlayerLoginEvent var1) {
      Player var2 = var1.getPlayer();
      this.getLogger().info("Player login: " + var2.getName() + " UUID=" + var2.getUniqueId() + " online=" + this.onlineMode);
   }

   void restoreSkin(Player var1) {
      this.getLogger().fine("Skin restore check for " + var1.getName());
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      String var5 = var2.getName().toLowerCase();
      if (!var5.equals("edgecore") && !var5.equals("edge")) {
         return false;
      } else if (var4.length == 0) {
         var1.sendMessage(ChatColor.GOLD + "=== EdgeCore ===");
         var1.sendMessage(ChatColor.YELLOW + "/edgecore reload" + ChatColor.GRAY + " - Reload config");
         var1.sendMessage(ChatColor.YELLOW + "/edgecore info" + ChatColor.GRAY + " - Server info");
         var1.sendMessage(ChatColor.YELLOW + "/edgecore uuid <player>" + ChatColor.GRAY + " - Show UUID");
         return true;
      } else if (var4[0].equalsIgnoreCase("reload")) {
         this.reloadConfig();
         this.cfg = this.getConfig();
         var1.sendMessage(ChatColor.GREEN + "EdgeCore config reloaded.");
         return true;
      } else if (var4[0].equalsIgnoreCase("info")) {
         var1.sendMessage(ChatColor.GOLD + "=== Edge SMP Server Info ===");
         var1.sendMessage(ChatColor.YELLOW + "Mode: " + ChatColor.WHITE + (this.onlineMode ? "Premium" : "Offline"));
         var1.sendMessage(ChatColor.YELLOW + "Version: " + ChatColor.WHITE + this.getServer().getVersion());
         var1.sendMessage(ChatColor.YELLOW + "Online: " + ChatColor.WHITE + this.getServer().getOnlinePlayers().size() + "/" + this.getServer().getMaxPlayers());
         return true;
      } else if (var4[0].equalsIgnoreCase("uuid") && var4.length >= 2) {
         OfflinePlayer var6 = this.getServer().getOfflinePlayer(var4[1]);
         if (var6 == null) {
            var1.sendMessage(ChatColor.RED + "Player not found.");
            return true;
         } else {
            var1.sendMessage(ChatColor.YELLOW + var4[1] + ": " + ChatColor.WHITE + var6.getUniqueId());
            var1.sendMessage(ChatColor.GRAY + "Type: " + (var6.getUniqueId().version() == 4 ? "Premium (online)" : "Offline"));
            return true;
         }
      } else {
         return true;
      }
   }

   public List<String> onTabComplete(CommandSender var1, Command var2, String var3, String[] var4) {
      if (!var2.getName().equalsIgnoreCase("edgecore") && !var2.getName().equalsIgnoreCase("edge")) {
         return null;
      } else {
         return var4.length == 1 ? this.filter(var4[0], "reload", "info", "uuid") : Collections.emptyList();
      }
   }

   String color(String var1) {
      return ChatColor.translateAlternateColorCodes('&', var1);
   }

   List<String> filter(String var1, String... var2) {
      ArrayList var3 = new ArrayList();

      for (String var7 : var2) {
         if (var7.startsWith(var1.toLowerCase())) {
            var3.add(var7);
         }
      }

      return var3;
   }
}
