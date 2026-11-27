package com.edge.afk;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class EdgeAFK extends JavaPlugin implements CommandExecutor, TabCompleter, Listener {
   private int rewardTaskId = -1;
   private int afkCheckTaskId = -1;
   private String afkWorld;
   private long intervalSeconds;
   private int points;
   private long afkTimeoutSeconds;
   private final Map<UUID, Long> lastActivity = new HashMap<>();
   private final Map<UUID, Boolean> isAfk = new HashMap<>();

   public void onEnable() {
      this.saveDefaultConfig();
      this.reloadCfg();
      this.getCommand("afk").setExecutor(this);
      this.getCommand("afk").setTabCompleter(this);
      this.getCommand("edgepuan").setExecutor(this);
      this.getCommand("edgepuan").setTabCompleter(this);
      this.getServer().getPluginManager().registerEvents(this, this);
      this.startRewardTask();
      this.startAfkCheckTask();
      this.getLogger()
         .info("EdgeAFK v2.0 enabled. AFK timeout: " + this.afkTimeoutSeconds + "s, reward interval: " + this.intervalSeconds + "s, points: " + this.points);
   }

   public void onDisable() {
      if (this.rewardTaskId != -1) {
         Bukkit.getScheduler().cancelTask(this.rewardTaskId);
      }

      if (this.afkCheckTaskId != -1) {
         Bukkit.getScheduler().cancelTask(this.afkCheckTaskId);
      }
   }

   private void reloadCfg() {
      this.afkWorld = this.getConfig().getString("world", "afk");
      this.intervalSeconds = this.getConfig().getLong("interval-seconds", 30L);
      this.points = this.getConfig().getInt("points", 10);
      this.afkTimeoutSeconds = this.getConfig().getLong("afk-timeout-seconds", 60L);
   }

   private void startRewardTask() {
      if (this.rewardTaskId != -1) {
         Bukkit.getScheduler().cancelTask(this.rewardTaskId);
      }

      if (this.intervalSeconds > 0L && this.points > 0) {
         this.rewardTaskId = Bukkit.getScheduler().scheduleSyncRepeatingTask(this, this::rewardAll, this.intervalSeconds * 20L, this.intervalSeconds * 20L);
      }
   }

   private void startAfkCheckTask() {
      if (this.afkCheckTaskId != -1) {
         Bukkit.getScheduler().cancelTask(this.afkCheckTaskId);
      }

      this.afkCheckTaskId = Bukkit.getScheduler().scheduleSyncRepeatingTask(this, this::checkAfk, 20L, 20L);
   }

   private void rewardAll() {
      World var1 = Bukkit.getWorld(this.afkWorld);
      if (var1 != null) {
         for (Player var3 : var1.getPlayers()) {
            if (var3.hasPermission("edgeafk.earn") && !Boolean.TRUE.equals(this.isAfk.getOrDefault(var3.getUniqueId(), false))) {
               String var4 = this.getConfig().getString("points-command", "points give %player% " + this.points + " -s").replace("%player%", var3.getName());
               Bukkit.dispatchCommand(Bukkit.getConsoleSender(), var4);
               String var5 = this.getConfig().getString("message-earn", "&a+%pts% puan! (AFK bölgesi)");
               var3.sendMessage(ChatColor.translateAlternateColorCodes('&', var5.replace("%pts%", String.valueOf(this.points))));
            }
         }
      }
   }

   private void checkAfk() {
      long var1 = System.currentTimeMillis();
      long var3 = this.afkTimeoutSeconds * 1000L;

      for (Player var6 : Bukkit.getOnlinePlayers()) {
         if (var6.hasPermission("edgeafk.afk")) {
            World var7 = Bukkit.getWorld(this.afkWorld);
            if (var7 != null && !var6.getWorld().equals(var7)) {
               Long var8 = this.lastActivity.getOrDefault(var6.getUniqueId(), var1);
               if (var1 - var8 >= var3) {
                  this.teleportToAfk(var6);
                  this.lastActivity.put(var6.getUniqueId(), var1);
               }
            }
         }
      }
   }

   private void teleportToAfk(Player var1) {
      World var2 = Bukkit.getWorld(this.afkWorld);
      if (var2 == null) {
         var1.sendMessage(ChatColor.RED + "AFK dunyasi yok!");
      } else {
         double var3 = this.getConfig().getDouble("platform.x", 0.0);
         double var5 = this.getConfig().getDouble("platform.y", 92.0);
         double var7 = this.getConfig().getDouble("platform.z", 0.0);
         var1.teleport(new Location(var2, var3 + 0.5, var5, var7 + 0.5));
         this.isAfk.put(var1.getUniqueId(), false);
         String var9 = this.getConfig().getString("message-auto-afk", "&e1 dakika hareketsiz kaldin! AFK bolgesine islationldin.");
         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', var9));
      }
   }

   @EventHandler
   public void onPlayerMove(PlayerMoveEvent var1) {
      this.updateActivity(var1.getPlayer());
   }

   @EventHandler
   public void onPlayerInteract(PlayerInteractEvent var1) {
      this.updateActivity(var1.getPlayer());
   }

   @EventHandler
   public void onBlockBreak(BlockBreakEvent var1) {
      this.updateActivity(var1.getPlayer());
   }

   @EventHandler
   public void onBlockPlace(BlockPlaceEvent var1) {
      this.updateActivity(var1.getPlayer());
   }

   @EventHandler
   public void onInventoryClick(InventoryClickEvent var1) {
      if (var1.getWhoClicked() instanceof Player) {
         this.updateActivity((Player)var1.getWhoClicked());
      }
   }

   @EventHandler
   public void onChat(AsyncPlayerChatEvent var1) {
      this.updateActivity(var1.getPlayer());
   }

   @EventHandler
   public void onCommand(PlayerCommandPreprocessEvent var1) {
      this.updateActivity(var1.getPlayer());
   }

   @EventHandler
   public void onDamage(EntityDamageEvent var1) {
      if (var1.getEntity() instanceof Player) {
         this.updateActivity((Player)var1.getEntity());
      }
   }

   private void updateActivity(Player var1) {
      this.lastActivity.put(var1.getUniqueId(), System.currentTimeMillis());
      this.isAfk.put(var1.getUniqueId(), false);
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (var2.getName().equalsIgnoreCase("afk")) {
         return this.handleAfkCommand(var1);
      } else {
         return var2.getName().equalsIgnoreCase("edgepuan") ? this.handleEdgePuanCommand(var1, var4) : false;
      }
   }

   private boolean handleAfkCommand(CommandSender var1) {
      if (!(var1 instanceof Player)) {
         var1.sendMessage("Sadece oyuncular.");
         return true;
      } else if (!var1.hasPermission("edgeafk.afk")) {
         var1.sendMessage(ChatColor.RED + "Yetkin yok.");
         return true;
      } else {
         Player var2 = (Player)var1;
         World var3 = Bukkit.getWorld(this.afkWorld);
         if (var3 == null) {
            var1.sendMessage(ChatColor.RED + "AFK dunyasi yok.");
            return true;
         } else {
            double var4 = this.getConfig().getDouble("platform.x", 0.0);
            double var6 = this.getConfig().getDouble("platform.y", 92.0);
            double var8 = this.getConfig().getDouble("platform.z", 0.0);
            var2.teleport(new Location(var3, var4 + 0.5, var6, var8 + 0.5));
            this.isAfk.put(var2.getUniqueId(), false);
            String var10 = this.getConfig()
               .getString(
                  "message-afk-teleport",
                  "&aAFK dunyasina isinlandin! Burada durarak her " + this.intervalSeconds + " saniyede " + this.points + " puan kazaniyorsun."
               );
            var2.sendMessage(ChatColor.translateAlternateColorCodes('&', var10));
            return true;
         }
      }
   }

   private boolean handleEdgePuanCommand(CommandSender var1, String[] var2) {
      if (var2.length == 0) {
         if (!(var1 instanceof Player var9)) {
            var1.sendMessage("Kullanim: /edgepuan <oyuncu> <deger>");
            return true;
         } else {
            String var11 = this.getConfig().getString("points-check-command", "points balance %player%").replace("%player%", var9.getName());
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), var11);
            return true;
         }
      } else if (var2.length == 1) {
         if (!(var1 instanceof Player)) {
            var1.sendMessage("Kullanim: /edgepuan <oyuncu> <deger>");
            return true;
         } else {
            try {
               int var8 = Integer.parseInt(var2[0]);
               Player var10 = (Player)var1;
               String var12 = this.getConfig()
                  .getString("points-give-command", "points give %player% %amount%")
                  .replace("%player%", var10.getName())
                  .replace("%amount%", String.valueOf(var8));
               Bukkit.dispatchCommand(Bukkit.getConsoleSender(), var12);
               var10.sendMessage("" + ChatColor.GREEN + var8 + " puan eklendi!");
            } catch (NumberFormatException var6) {
               var1.sendMessage(ChatColor.RED + "Gecersiz sayi: " + var2[0]);
            }

            return true;
         }
      } else if (var2.length >= 2) {
         if (!var1.hasPermission("edgeafk.admin")) {
            var1.sendMessage(ChatColor.RED + "Yetkin yok.");
            return true;
         } else {
            Player var3 = Bukkit.getPlayer(var2[0]);
            if (var3 == null) {
               var1.sendMessage(ChatColor.RED + "Oyuncu bulunamadi: " + var2[0]);
               return true;
            } else {
               try {
                  int var4 = Integer.parseInt(var2[1]);
                  String var5 = this.getConfig()
                     .getString("points-give-command", "points give %player% %amount%")
                     .replace("%player%", var3.getName())
                     .replace("%amount%", String.valueOf(var4));
                  Bukkit.dispatchCommand(Bukkit.getConsoleSender(), var5);
                  var1.sendMessage(ChatColor.GREEN + var3.getName() + " oyuncusuna " + var4 + " puan verildi!");
               } catch (NumberFormatException var7) {
                  var1.sendMessage(ChatColor.RED + "Gecersiz sayi: " + var2[1]);
               }

               return true;
            }
         }
      } else {
         var1.sendMessage("Kullanim: /edgepuan [oyuncu] [deger]");
         return true;
      }
   }

   public List<String> onTabComplete(CommandSender var1, Command var2, String var3, String[] var4) {
      if (var2.getName().equalsIgnoreCase("edgepuan") && var4.length == 1 && var1.hasPermission("edgeafk.admin")) {
         ArrayList var5 = new ArrayList();

         for (Player var7 : Bukkit.getOnlinePlayers()) {
            var5.add(var7.getName());
         }

         return var5;
      } else {
         return Collections.emptyList();
      }
   }
}
