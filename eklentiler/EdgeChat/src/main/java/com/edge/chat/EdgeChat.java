package com.edge.chat;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.model.user.User;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class EdgeChat extends JavaPlugin implements Listener {
   private boolean silenceJoin;
   private boolean silenceQuit;
   private boolean silenceDeath;
   private final Map<String, String> groupColors = new HashMap<>();
   private File joinMessagesFile;
   private YamlConfiguration joinMessagesConfig;
   private boolean filterEnabled = false;
   private String apiUrl = "";
   private String apiKey = "";
   private final Set<String> bypassGroups = new HashSet<>(Arrays.asList("kurucu", "tester"));
   private final Set<String> blockedLevels = new HashSet<>(Arrays.asList("kufur", "hakaret", "tehdit"));
   private final Map<String, Long> cooldowns = new ConcurrentHashMap<>();

   public void onEnable() {
      this.saveDefaultConfig();
      this.reloadSettings();
      this.loadJoinMessages();
      this.loadFilterConfig();
      this.getServer().getPluginManager().registerEvents(this, this);
      this.getLogger().info("EdgeChat v2.1 enabled. moderasyon filtresi hazır.");
   }

   private void reloadSettings() {
      this.reloadConfig();
      this.silenceJoin = this.getConfig().getBoolean("silence-join", true);
      this.silenceQuit = this.getConfig().getBoolean("silence-quit", true);
      this.silenceDeath = this.getConfig().getBoolean("silence-death", true);
      this.groupColors.clear();
      if (this.getConfig().contains("group-colors")) {
         for (String var2 : this.getConfig().getConfigurationSection("group-colors").getKeys(false)) {
            this.groupColors.put(var2, this.getConfig().getString("group-colors." + var2, "&7"));
         }
      }
   }

   private void loadJoinMessages() {
      this.joinMessagesFile = new File(this.getDataFolder(), "join-messages.yml");
      if (!this.joinMessagesFile.exists()) {
         try {
            this.joinMessagesFile.createNewFile();
         } catch (IOException var2) {
            var2.printStackTrace();
         }
      }

      this.joinMessagesConfig = YamlConfiguration.loadConfiguration(this.joinMessagesFile);
   }

   private void loadFilterConfig() {
      File var1 = new File(this.getDataFolder(), "filter.yml");
      if (!var1.exists()) {
         this.saveResource("filter.yml", false);
      }

      YamlConfiguration var2 = YamlConfiguration.loadConfiguration(var1);
      this.filterEnabled = var2.getBoolean("enabled", false);
      this.apiUrl = var2.getString("api-url", "");
      this.apiKey = var2.getString("api-key", "");
      this.bypassGroups.clear();

      for (String var5 : var2.getStringList("bypass-groups")) {
         this.bypassGroups.add(var5.toLowerCase());
      }

      this.blockedLevels.clear();

      for (String var6 : var2.getStringList("blocked-levels")) {
         this.blockedLevels.add(var6.toLowerCase());
      }

      this.getLogger().info("Moderasyon filtresi: enabled=" + this.filterEnabled + ", url=" + this.apiUrl + ", blocked=" + this.blockedLevels);
   }

   private Map<String, Object> checkWithApi(String var1) {
      if (this.apiUrl == null || this.apiUrl.isEmpty()) return new HashMap<>();
      HashMap var2 = new HashMap();
      var2.put("seviye", "temiz");
      var2.put("skor", 0.0);
      var2.put("error", true);

      try {
         URL var3 = new URL(this.apiUrl);
         HttpURLConnection var4 = (HttpURLConnection)var3.openConnection();
         var4.setRequestMethod("POST");
         var4.setRequestProperty("Content-Type", "application/json");
         var4.setRequestProperty("Accept", "application/json");
         if (this.apiKey != null && !this.apiKey.isEmpty()) {
            var4.setRequestProperty("X-API-Key", this.apiKey);
         }

         var4.setDoOutput(true);
         var4.setConnectTimeout(5000);
         var4.setReadTimeout(5000);
         String var5 = "{\"text\":\"" + var1.replace("\"", "\\\"").replace("\\", "\\\\") + "\"}";

         try (OutputStream var6 = var4.getOutputStream()) {
            var6.write(var5.getBytes(StandardCharsets.UTF_8));
         }

         int var12 = var4.getResponseCode();
         if (var12 == 200) {
            InputStream var7 = var4.getInputStream();
            String var8 = this.readStream(var7);
            var2.putAll(this.parseApiResponse(var8));
            var2.put("error", false);
         } else {
            this.getLogger().warning("Moderasyon API hatası: HTTP " + var12);
         }

         var4.disconnect();
      } catch (Exception var11) {
         this.getLogger().warning("Moderasyon API bağlantı hatası: " + var11.getMessage());
      }

      return var2;
   }

   private String readStream(InputStream var1) throws IOException {
      BufferedReader var2 = new BufferedReader(new InputStreamReader(var1, StandardCharsets.UTF_8));
      StringBuilder var3 = new StringBuilder();

      String var4;
      while ((var4 = var2.readLine()) != null) {
         var3.append(var4);
      }

      var2.close();
      return var3.toString();
   }

   private Map<String, Object> parseApiResponse(String var1) {
      HashMap var2 = new HashMap();
      String var3 = this.extractJsonString(var1, "seviye");
      if (var3 != null) {
         var2.put("seviye", var3);
      }

      String var4 = this.extractJsonValue(var1, "skor");
      if (var4 != null) {
         try {
            var2.put("skor", Double.parseDouble(var4));
         } catch (Exception var8) {
         }
      }

      String var5 = this.extractJsonString(var1, "durum");
      if (var5 != null) {
         var2.put("durum", var5);
      }

      String var6 = this.extractJsonArray(var1, "onemli_kelimeler");
      if (var6 != null) {
         var2.put("onemli_kelimeler", var6);
      }

      String var7 = this.extractJsonString(var1, "aciklama");
      if (var7 != null) {
         var2.put("aciklama", var7);
      }

      return var2;
   }

   private String extractJsonString(String var1, String var2) {
      String var3 = "\"" + var2 + "\"";
      int var4 = var1.indexOf(var3);
      if (var4 == -1) {
         return null;
      } else {
         int var5 = var1.indexOf(58, var4 + var3.length());
         if (var5 == -1) {
            return null;
         } else {
            int var6 = var1.indexOf(34, var5 + 1);
            if (var6 == -1) {
               return null;
            } else {
               int var7 = var1.indexOf(34, var6 + 1);
               return var7 == -1 ? null : var1.substring(var6 + 1, var7);
            }
         }
      }
   }

   private String extractJsonValue(String var1, String var2) {
      String var3 = "\"" + var2 + "\"";
      int var4 = var1.indexOf(var3);
      if (var4 == -1) {
         return null;
      } else {
         int var5 = var1.indexOf(58, var4 + var3.length());
         if (var5 == -1) {
            return null;
         } else {
            int var6 = var5 + 1;

            while (var6 < var1.length() && (var1.charAt(var6) == ' ' || var1.charAt(var6) == '\t')) {
               var6++;
            }

            int var7 = var6;

            while (var7 < var1.length() && var1.charAt(var7) != ',' && var1.charAt(var7) != '}' && var1.charAt(var7) != ']') {
               var7++;
            }

            return var1.substring(var6, var7).trim();
         }
      }
   }

   private String extractJsonArray(String var1, String var2) {
      String var3 = "\"" + var2 + "\"";
      int var4 = var1.indexOf(var3);
      if (var4 == -1) {
         return null;
      } else {
         int var5 = var1.indexOf(58, var4 + var3.length());
         if (var5 == -1) {
            return null;
         } else {
            int var6 = var1.indexOf(91, var5);
            if (var6 == -1) {
               return null;
            } else {
               int var7 = var1.indexOf(93, var6);
               return var7 == -1 ? null : var1.substring(var6 + 1, var7);
            }
         }
      }
   }

   private String getPlayerGroup(Player var1) {
      try {
         LuckPerms var2 = (LuckPerms)this.getServer().getServicesManager().getRegistration(LuckPerms.class).getProvider();
         User var3 = var2.getUserManager().getUser(var1.getUniqueId());
         if (var3 != null) {
            String var4 = var3.getPrimaryGroup();
            return var4 != null ? var4 : "default";
         }
      } catch (Exception var5) {
      }

      return "default";
   }

   @EventHandler(
      priority = EventPriority.LOWEST
   )
   public void onChat(AsyncPlayerChatEvent var1) {
      Player var2 = var1.getPlayer();
      String var3 = this.getPlayerGroup(var2);
      String var4 = this.groupColors.getOrDefault(var3, "&7");
      String var5 = "";

      try {
         LuckPerms var6 = (LuckPerms)this.getServer().getServicesManager().getRegistration(LuckPerms.class).getProvider();
         User var7 = var6.getUserManager().getUser(var2.getUniqueId());
         if (var7 != null) {
            String var8 = var7.getCachedData().getMetaData().getPrefix();
            if (var8 != null) {
               var5 = var8;
            }
         }
      } catch (Exception var15) {
      }

      String var16 = var1.getMessage();
      String var17 = var3.toLowerCase();
      if (this.filterEnabled && !this.bypassGroups.contains(var17)) {
         String var18 = var2.getName() + ":" + var16.toLowerCase();
         long var9 = System.currentTimeMillis();
         if (this.cooldowns.containsKey(var18) && var9 - this.cooldowns.get(var18) < 3000L) {
            var2.sendMessage(ChatColor.RED + "[Chat] " + ChatColor.GRAY + "Cok hizli yaziyorsunuz!");
            var1.setCancelled(true);
            return;
         }

         this.cooldowns.put(var18, var9);
         this.cooldowns.entrySet().removeIf(var2x -> var9 - var2x.getValue() > 10000L);
         var var11 = this.checkWithApi(var16);
         String var12 = (String) var11.getOrDefault("seviye", "temiz");
         if (this.blockedLevels.contains(var12)) {
            var1.setCancelled(true);
            String var13 = String.valueOf(var11.getOrDefault("durum", var12)).toUpperCase();
            var2.sendMessage(ChatColor.RED + "[Chat] " + ChatColor.GRAY + "Mesajiniz engellendi! (" + var13 + ")");
            String var14 = (String) var11.getOrDefault("onemli_kelimeler", "");
            this.getLogger().info("[FILTRE] " + var2.getName() + ": \"" + var16 + "\" -> " + var13 + (var14.isEmpty() ? "" : " [" + var14 + "]"));
            return;
         }
      }

      var1.setMessage(var16);
      String var19 = ChatColor.translateAlternateColorCodes('&', var5 + var4 + var2.getName() + "&r: " + var4 + var16);
      var1.setFormat(var19);
   }

   @EventHandler
   public void onJoin(PlayerJoinEvent var1) {
      if (this.silenceJoin) {
         var1.setJoinMessage(null);
      }

      Player var2 = var1.getPlayer();
      String var3 = this.getPlayerGroup(var2);
      String var4 = this.joinMessagesConfig.getString("messages." + var3);
      if (var4 == null) {
         var4 = this.joinMessagesConfig.getString("messages.default", "&7Sunucuya katildi");
      }

      String var5 = ChatColor.translateAlternateColorCodes('&', var4.replace("{player}", var2.getName()));

      for (Player var7 : this.getServer().getOnlinePlayers()) {
         var7.sendMessage(var5);
      }
   }

   @EventHandler
   public void onQuit(PlayerQuitEvent var1) {
      if (this.silenceQuit) {
         var1.setQuitMessage(null);
      }
   }

   @EventHandler
   public void onDeath(PlayerDeathEvent var1) {
      if (this.silenceDeath) {
         var1.setDeathMessage(null);
      }
   }
}
