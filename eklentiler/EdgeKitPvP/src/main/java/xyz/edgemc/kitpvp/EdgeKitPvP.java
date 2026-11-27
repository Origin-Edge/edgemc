package xyz.edgemc.kitpvp;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Difficulty;
import org.bukkit.GameMode;
import org.bukkit.GameRule;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.WorldType;
import org.bukkit.World.Environment;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.event.player.PlayerLoginEvent.Result;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;
import org.bukkit.util.Vector;

public class EdgeKitPvP extends JavaPlugin implements Listener, CommandExecutor {
   private static final Set<String> WHITELIST = new HashSet<>();
   private static final int ARENA_RADIUS = 16;
   private static final int ARENA_Y = 100;
   private static final int LOBBY_Y = 150;
   private final Map<UUID, EdgeKitPvP.DuelStats> playerStats = new ConcurrentHashMap<>();
   private final Map<EdgeKitPvP.DuelMode, List<UUID>> duelQueues = new ConcurrentHashMap<>();
   private final Map<UUID, EdgeKitPvP.DuelInvite> pendingInvites = new ConcurrentHashMap<>();
   private final Map<UUID, EdgeKitPvP.ActiveDuel> activeDuels = new ConcurrentHashMap<>();
   private final Map<UUID, UUID> targetSelectionMap = new ConcurrentHashMap<>();
   private final Map<UUID, Integer> activeSpectators = new ConcurrentHashMap<>();
   private final List<EdgeKitPvP.MatchRecord> recentMatches = new CopyOnWriteArrayList<>();
   private final List<EdgeKitPvP.RecordedReplay> recordedReplays = new CopyOnWriteArrayList<>();
   private final Map<UUID, EdgeKitPvP.ReplayPlaybackSession> activeReplaySessions = new ConcurrentHashMap<>();
   private final Map<UUID, EdgeKitPvP.Party> playerParties = new ConcurrentHashMap<>();
   private final Map<UUID, Map<UUID, Long>> partyInvites = new ConcurrentHashMap<>();
   private Location spawnLocation;
   private World lobbyWorld;

   static String CFG(String anahtar, String varsayilan) {
      return org.bukkit.plugin.java.JavaPlugin.getProvidingPlugin(EdgeKitPvP.class).getConfig().getString(anahtar, varsayilan);
   }

   static void edgePaket(org.bukkit.entity.Player oyuncu, String url, String sha1) {
      if (url == null || url.isEmpty()) {
         oyuncu.sendMessage("§cKaynak paketi ayarlanmamış (config.yml → kaynak-paketi).");
         return;
      }
      if (sha1 == null || sha1.isEmpty()) oyuncu.setResourcePack(url); else oyuncu.setResourcePack(url, sha1);
   }

   public void onEnable() {
      this.saveDefaultConfig();
      for (String b : this.getConfig().getStringList("beyaz-liste")) WHITELIST.add(b.toLowerCase());
      this.getServer().getPluginManager().registerEvents(this, this);
      this.getServer().getMessenger().registerOutgoingPluginChannel(this, "BungeeCord");

      for (EdgeKitPvP.DuelMode var4 : EdgeKitPvP.DuelMode.values()) {
         this.duelQueues.put(var4, new ArrayList<>());
      }

      if (this.getCommand("duel") != null) {
         this.getCommand("duel").setExecutor(this);
      }

      if (this.getCommand("duello") != null) {
         this.getCommand("duello").setExecutor(this);
      }

      if (this.getCommand("1v1") != null) {
         this.getCommand("1v1").setExecutor(this);
      }

      if (this.getCommand("menu") != null) {
         this.getCommand("menu").setExecutor(this);
      }

      if (this.getCommand("edgemenu") != null) {
         this.getCommand("edgemenu").setExecutor(this);
      }

      if (this.getCommand("spawn") != null) {
         this.getCommand("spawn").setExecutor(this);
      }

      if (this.getCommand("lobi") != null) {
         this.getCommand("lobi").setExecutor(this);
      }

      if (this.getCommand("hub") != null) {
         this.getCommand("hub").setExecutor(this);
      }

      if (this.getCommand("smp") != null) {
         this.getCommand("smp").setExecutor(this);
      }

      if (this.getCommand("edgesmp") != null) {
         this.getCommand("edgesmp").setExecutor(this);
      }

      if (this.getCommand("stats") != null) {
         this.getCommand("stats").setExecutor(this);
      }

      if (this.getCommand("pack") != null) {
         this.getCommand("pack").setExecutor(this);
      }

      if (this.getCommand("doku") != null) {
         this.getCommand("doku").setExecutor(this);
      }

      if (this.getCommand("texturepack") != null) {
         this.getCommand("texturepack").setExecutor(this);
      }

      if (this.getCommand("faithful") != null) {
         this.getCommand("faithful").setExecutor(this);
      }

      if (this.getCommand("replay") != null) {
         this.getCommand("replay").setExecutor(this);
      }

      if (this.getCommand("party") != null) {
         this.getCommand("party").setExecutor(this);
      }

      if (this.getCommand("p") != null) {
         this.getCommand("p").setExecutor(this);
      }

      if (this.getCommand("parti") != null) {
         this.getCommand("parti").setExecutor(this);
      }

      if (this.getCommand("leave") != null) {
         this.getCommand("leave").setExecutor(this);
      }

      if (this.getCommand("l") != null) {
         this.getCommand("l").setExecutor(this);
      }

      if (this.getCommand("ayril") != null) {
         this.getCommand("ayril").setExecutor(this);
      }

      if (this.getCommand("cik") != null) {
         this.getCommand("cik").setExecutor(this);
      }

      this.lobbyWorld = Bukkit.getWorld("world");
      if (this.lobbyWorld == null && !Bukkit.getWorlds().isEmpty()) {
         this.lobbyWorld = (World)Bukkit.getWorlds().get(0);
      }

      if (this.lobbyWorld != null) {
         this.applyWorldGamerules(this.lobbyWorld);
         this.spawnLocation = new Location(this.lobbyWorld, 0.5, 151.0, 0.5, 0.0F, 0.0F);
         this.lobbyWorld.setSpawnLocation(this.spawnLocation);
         this.buildLobbyPlatform(this.lobbyWorld, 0, 150, 0);

         for (Entity var6 : this.lobbyWorld.getNearbyEntities(this.spawnLocation, 35.0, 25.0, 35.0)) {
            if (var6 instanceof ArmorStand) {
               var6.remove();
            }
         }
      }

      Bukkit.getScheduler().runTaskTimer(this, this::updateAllScoreboards, 20L, 20L);
      Bukkit.getScheduler().runTaskTimer(this, () -> {
         for (EdgeKitPvP.ActiveDuel var2 : new HashSet<>(this.activeDuels.values())) {
            if (var2.started && var2.recorder != null) {
               var2.recorder.recordFrame();
            }
         }
      }, 2L, 2L);
      this.getLogger().info("EdgePVP (Multi-World 1v1 Arena Engine & Match Replay Recorder) v10.0 aktif edildi!");
   }

   public void onDisable() {
      for (EdgeKitPvP.ReplayPlaybackSession var2 : new ArrayList<>(this.activeReplaySessions.values())) {
         var2.stop(true);
      }

      this.activeReplaySessions.clear();

      for (EdgeKitPvP.ActiveDuel var7 : new HashSet<>(this.activeDuels.values())) {
         Player var3 = Bukkit.getPlayer(var7.player1);
         Player var4 = Bukkit.getPlayer(var7.player2);
         if (var3 != null && var3.isOnline() && this.spawnLocation != null) {
            var3.teleport(this.spawnLocation);
            this.giveLobbyHotbar(var3);
         }

         if (var4 != null && var4.isOnline() && this.spawnLocation != null) {
            var4.teleport(this.spawnLocation);
            this.giveLobbyHotbar(var4);
         }
      }

      for (UUID var8 : this.activeSpectators.keySet()) {
         Player var9 = Bukkit.getPlayer(var8);
         if (var9 != null && var9.isOnline() && this.spawnLocation != null) {
            var9.setGameMode(GameMode.ADVENTURE);
            var9.teleport(this.spawnLocation);
            this.giveLobbyHotbar(var9);
         }
      }

      this.activeDuels.clear();
      this.activeSpectators.clear();
      this.getLogger().info("EdgePVP disabled.");
   }

   private void applyWorldGamerules(World var1) {
      if (var1 != null) {
         var1.setPVP(true);
         var1.setDifficulty(Difficulty.NORMAL);
         var1.setGameRule(GameRule.KEEP_INVENTORY, true);
         var1.setGameRule(GameRule.DO_IMMEDIATE_RESPAWN, true);
         var1.setGameRule(GameRule.DO_MOB_SPAWNING, false);
         var1.setGameRule(GameRule.DO_WEATHER_CYCLE, false);
         var1.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);
         var1.setGameRule(GameRule.ANNOUNCE_ADVANCEMENTS, false);
         var1.setGameRule(GameRule.SHOW_DEATH_MESSAGES, false);
         var1.setTime(6000L);
         var1.setStorm(false);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onPlayerLogin(PlayerLoginEvent var1) {
      Player var2 = var1.getPlayer();
      String var3 = var2.getName().toLowerCase();
      if (!WHITELIST.contains(var3) && !var2.isOp() && !var2.isWhitelisted()) {
         var1.disallow(
            Result.KICK_WHITELIST,
            "§c§lEDGEPVP 1.21.x\n\n§eSunucumuz şu anda bakım ve test aşamasındadır!\n§aÇok yakında tüm oyuncularımıza açılacaktır.\n\n§b" + CFG("site", "https://ornek.com") + ""
         );
      }
   }

   public EdgeKitPvP.DuelStats getStats(UUID var1) {
      return this.playerStats.computeIfAbsent(var1, var0 -> new EdgeKitPvP.DuelStats());
   }

   public EdgeKitPvP.BridgeRank getRank(UUID var1) {
      EdgeKitPvP.DuelStats var2 = this.getStats(var1);
      int var3 = var2.goals;
      int var4 = var2.getTotalWins();
      int var5 = var2.kills;
      EdgeKitPvP.BridgeRank[] var6 = EdgeKitPvP.BridgeRank.values();

      for (int var7 = var6.length - 1; var7 >= 0; var7--) {
         EdgeKitPvP.BridgeRank var8 = var6[var7];
         if (var3 >= var8.reqGoals && var4 >= var8.reqWins && var5 >= var8.reqKills) {
            return var8;
         }
      }

      return EdgeKitPvP.BridgeRank.CAYLAK;
   }

   public EdgeKitPvP.BridgeRank getNextRank(EdgeKitPvP.BridgeRank var1) {
      EdgeKitPvP.BridgeRank[] var2 = EdgeKitPvP.BridgeRank.values();

      for (int var3 = 0; var3 < var2.length - 1; var3++) {
         if (var2[var3] == var1) {
            return var2[var3 + 1];
         }
      }

      return var1;
   }

   public boolean isInSafeZone(Location var1) {
      return this.spawnLocation != null && var1 != null && var1.getWorld().equals(this.spawnLocation.getWorld())
         ? var1.getY() >= 145.0 && var1.distance(this.spawnLocation) <= 35.0
         : false;
   }

   public boolean isInDuel(Player var1) {
      return this.activeDuels.containsKey(var1.getUniqueId());
   }

   public boolean isSpectating(Player var1) {
      return this.activeSpectators.containsKey(var1.getUniqueId());
   }

   private void buildLobbyPlatform(World var1, int var2, int var3, int var4) {
      byte var5 = 12;

      for (int var6 = -var5; var6 <= var5; var6++) {
         for (int var7 = -var5; var7 <= var5; var7++) {
            double var8 = Math.sqrt(var6 * var6 + var7 * var7);
            if (var8 <= var5) {
               Material var10 = var8 <= 3.0 ? Material.GOLD_BLOCK : (var8 <= 7.0 ? Material.SMOOTH_QUARTZ : Material.DEEPSLATE_TILES);
               var1.getBlockAt(var2 + var6, var3, var4 + var7).setType(var10);
               var1.getBlockAt(var2 + var6, var3 - 1, var4 + var7).setType(Material.BEDROCK);
               var1.getBlockAt(var2 + var6, var3 - 2, var4 + var7).setType(Material.BLACK_CONCRETE);
               var1.getBlockAt(var2 + var6, var3 - 3, var4 + var7).setType(Material.BLACK_CONCRETE);

               for (int var11 = 1; var11 <= 8; var11++) {
                  var1.getBlockAt(var2 + var6, var3 + var11, var4 + var7).setType(Material.AIR);
               }

               if (var8 > var5 - 1.2) {
                  var1.getBlockAt(var2 + var6, var3 + 1, var4 + var7).setType(Material.TINTED_GLASS);
                  var1.getBlockAt(var2 + var6, var3 + 2, var4 + var7).setType(Material.LIGHT_BLUE_STAINED_GLASS_PANE);

                  for (int var12 = 1; var12 <= 8; var12++) {
                     var1.getBlockAt(var2 + var6, var3 + var12, var4 + var7).setType(Material.BARRIER);
                  }
               }
            }
         }
      }

      var1.getBlockAt(var2, var3, var4).setType(Material.BEACON);
      var1.getBlockAt(var2 + 4, var3 + 1, var4 + 4).setType(Material.SEA_LANTERN);
      var1.getBlockAt(var2 - 4, var3 + 1, var4 + 4).setType(Material.SEA_LANTERN);
      var1.getBlockAt(var2 + 4, var3 + 1, var4 - 4).setType(Material.SEA_LANTERN);
      var1.getBlockAt(var2 - 4, var3 + 1, var4 - 4).setType(Material.SEA_LANTERN);
      var1.getBlockAt(7, var3, 7).setType(Material.OBSIDIAN);
      var1.getBlockAt(-7, var3, 7).setType(Material.POLISHED_TUFF);
      var1.getBlockAt(-7, var3, -7).setType(Material.POLISHED_ANDESITE);
      var1.getBlockAt(7, var3, -7).setType(Material.SMOOTH_QUARTZ);
   }

   public World getOrCreateArenaWorld(int var1, EdgeKitPvP.DuelMode var2) {
      String var3 = "arena_" + var2.name().toLowerCase().replace(" ", "_") + "_" + var1;
      World var4 = Bukkit.getWorld(var3);
      if (var4 == null) {
         WorldCreator var5 = new WorldCreator(var3);
         var5.generator(new EdgeKitPvP.VoidChunkGenerator());
         var5.environment(Environment.NORMAL);
         var5.type(WorldType.FLAT);
         var4 = var5.createWorld();
      }

      this.applyWorldGamerules(var4);
      return var4;
   }

   private void buildArenaInWorld(World var1, EdgeKitPvP.DuelMode var2) {
      byte var3 = 0;
      byte var4 = 0;
      if (var2 == EdgeKitPvP.DuelMode.BRIDGE) {
         this.buildBridgeArenaInWorld(var1);
      } else {
         int var5 = var3 - 16;
         int var6 = var3 + 16;
         int var7 = var4 - 16;
         int var8 = var4 + 16;
         int var9 = var2 == EdgeKitPvP.DuelMode.MACE ? 26 : 12;
         Material var10;
         if (var2 == EdgeKitPvP.DuelMode.CRYSTAL) {
            var10 = Material.OBSIDIAN;
         } else if (var2 == EdgeKitPvP.DuelMode.MACE) {
            var10 = Material.POLISHED_TUFF;
         } else {
            var10 = Material.POLISHED_ANDESITE;
         }

         for (int var11 = var5; var11 <= var6; var11++) {
            for (int var12 = var7; var12 <= var8; var12++) {
               var1.getBlockAt(var11, 97, var12).setType(Material.BLACK_CONCRETE);
               var1.getBlockAt(var11, 98, var12).setType(Material.BLACK_CONCRETE);
               var1.getBlockAt(var11, 99, var12).setType(Material.BEDROCK);
               var1.getBlockAt(var11, 100, var12).setType(var10);

               for (int var13 = 101; var13 <= 100 + var9 + 2; var13++) {
                  var1.getBlockAt(var11, var13, var12).setType(Material.AIR);
               }

               if (var11 == var5 || var11 == var6 || var12 == var7 || var12 == var8) {
                  for (int var16 = 101; var16 <= 100 + var9; var16++) {
                     var1.getBlockAt(var11, var16, var12).setType(Material.BARRIER);
                  }
               }
            }
         }

         for (int var14 = var5; var14 <= var6; var14++) {
            for (int var15 = var7; var15 <= var8; var15++) {
               var1.getBlockAt(var14, 100 + var9 + 1, var15).setType(Material.BARRIER);
            }
         }

         var1.getBlockAt(var3 - 10, 100, var4 - 10).setType(Material.SEA_LANTERN);
         var1.getBlockAt(var3 + 10, 100, var4 + 10).setType(Material.SEA_LANTERN);
         var1.getBlockAt(var3 - 10, 100, var4 + 10).setType(Material.SEA_LANTERN);
         var1.getBlockAt(var3 + 10, 100, var4 - 10).setType(Material.SEA_LANTERN);
      }
   }

   private void buildBridgeArenaInWorld(World var1) {
      byte var2 = 0;
      byte var3 = 0;

      for (int var4 = var2 - 26; var4 <= var2 - 14; var4++) {
         for (int var5 = var3 - 5; var5 <= var3 + 5; var5++) {
            var1.getBlockAt(var4, 100, var5).setType(Material.RED_TERRACOTTA);
            var1.getBlockAt(var4, 99, var5).setType(Material.BEDROCK);
            var1.getBlockAt(var4, 98, var5).setType(Material.BLACK_CONCRETE);
         }
      }

      for (int var9 = -1; var9 <= 0; var9++) {
         for (int var14 = -1; var14 <= 0; var14++) {
            int var6 = var2 - 23 + var9;
            int var7 = var3 + var14;

            for (int var8 = 100; var8 >= 94; var8--) {
               var1.getBlockAt(var6, var8, var7).setType(Material.AIR);
            }

            var1.getBlockAt(var6, 93, var7).setType(Material.RED_GLAZED_TERRACOTTA);
            var1.getBlockAt(var6, 94, var7).setType(Material.WATER);
         }
      }

      var1.getBlockAt(var2 - 25, 100, var3).setType(Material.SEA_LANTERN);
      var1.getBlockAt(var2 - 22, 100, var3).setType(Material.SEA_LANTERN);

      for (int var10 = var2 + 14; var10 <= var2 + 26; var10++) {
         for (int var15 = var3 - 5; var15 <= var3 + 5; var15++) {
            var1.getBlockAt(var10, 100, var15).setType(Material.BLUE_TERRACOTTA);
            var1.getBlockAt(var10, 99, var15).setType(Material.BEDROCK);
            var1.getBlockAt(var10, 98, var15).setType(Material.BLACK_CONCRETE);
         }
      }

      for (int var11 = 0; var11 <= 1; var11++) {
         for (int var16 = -1; var16 <= 0; var16++) {
            int var18 = var2 + 23 + var11;
            int var20 = var3 + var16;

            for (int var21 = 100; var21 >= 94; var21--) {
               var1.getBlockAt(var18, var21, var20).setType(Material.AIR);
            }

            var1.getBlockAt(var18, 93, var20).setType(Material.BLUE_GLAZED_TERRACOTTA);
            var1.getBlockAt(var18, 94, var20).setType(Material.WATER);
         }
      }

      var1.getBlockAt(var2 + 25, 100, var3).setType(Material.SEA_LANTERN);
      var1.getBlockAt(var2 + 22, 100, var3).setType(Material.SEA_LANTERN);

      for (int var12 = var2 - 13; var12 <= var2 + 13; var12++) {
         var1.getBlockAt(var12, 100, var3).setType(Material.SMOOTH_STONE);
         var1.getBlockAt(var12, 99, var3).setType(Material.BEDROCK);
         var1.getBlockAt(var12, 98, var3).setType(Material.BLACK_CONCRETE);
      }

      for (int var13 = var2 - 30; var13 <= var2 + 30; var13++) {
         for (int var17 = var3 - 14; var17 <= var3 + 14; var17++) {
            if (var17 == var3 - 14 || var17 == var3 + 14 || var13 == var2 - 30 || var13 == var2 + 30) {
               for (int var19 = 95; var19 <= 116; var19++) {
                  var1.getBlockAt(var13, var19, var17).setType(Material.BARRIER);
               }
            }

            var1.getBlockAt(var13, 117, var17).setType(Material.BARRIER);
         }
      }
   }

   private void cleanArenaEntitiesAndBlocks(EdgeKitPvP.ActiveDuel var1) {
      if (var1 != null) {
         World var2 = Bukkit.getWorld(var1.worldName);
         if (var2 != null) {
            for (Entity var4 : var2.getEntities()) {
               if (!(var4 instanceof Player)) {
                  var4.remove();
               }
            }

            for (Location var6 : var1.placedBlocks) {
               if (var6 != null && var6.getWorld().equals(var2)) {
                  var6.getBlock().setType(Material.AIR);
               }
            }

            var1.placedBlocks.clear();
         }
      }
   }

   public void giveLobbyHotbar(Player var1) {
      var1.getInventory().clear();
      var1.getInventory().setArmorContents(null);
      var1.getInventory().setItemInOffHand(null);
      var1.setGameMode(GameMode.ADVENTURE);
      var1.setHealth(20.0);
      var1.setFoodLevel(20);
      var1.setWalkSpeed(0.2F);
      var1.setFlySpeed(0.1F);
      var1.setMaximumNoDamageTicks(20);

      try {
         for (Attribute var5 : Attribute.values()) {
            if (var5.name().contains("ATTACK_SPEED")) {
               AttributeInstance var6 = var1.getAttribute(var5);
               if (var6 != null) {
                  var6.setBaseValue(4.0);
               }
               break;
            }
         }
      } catch (Throwable var7) {
      }

      for (PotionEffect var9 : var1.getActivePotionEffects()) {
         var1.removePotionEffect(var9.getType());
      }

      var1.getInventory().setItem(0, this.createItem(Material.NETHER_STAR, "§6§l✦ EdgeMenu §7(Tıkla)", "§7Ana menüyü, profilini ve doku paketini açar."));
      var1.getInventory()
         .setItem(1, this.createItem(Material.DIAMOND_SWORD, "§a§l⚔ 1v1 Düello Menüsü §7(Tıkla)", "§7Bir düello moduna gir veya bir oyuncuya meydan oku."));
      var1.getInventory()
         .setItem(
            2,
            this.createItem(Material.PLAYER_HEAD, "§e§l\ud83d\udc64 Oyuncuya Meydan Oku §7(Tıkla)", "§7Çevrim içi bir oyuncu seçip hemen 1v1 düello teklif et!")
         );
      var1.getInventory()
         .setItem(
            3,
            this.createItem(Material.ENDER_EYE, "§b§l\ud83d\udcfa Canlı Maçlar & Replay §7(Tıkla)", "§7Aktif düelloları canlı izle veya son maçları incele!")
         );
      var1.getInventory()
         .setItem(4, this.createItem(Material.END_CRYSTAL, "§d§l\ud83d\udd2e Crystal PvP Sırası §7(Tıkla)", "§7Hızlıca Crystal PvP sırasına gir."));
      var1.getInventory().setItem(5, this.createItem(Material.MACE, "§b§l\ud83d\udd28 Mace PvP Sırası §7(Tıkla)", "§7Hızlıca 1.21 Gürz PvP sırasına gir."));
      var1.getInventory()
         .setItem(6, this.createItem(Material.DIAMOND_AXE, "§6§l\ud83e\ude93 Axe PvP Sırası §7(Tıkla)", "§7Hızlıca Kalkan & Balta PvP sırasına gir."));
      var1.getInventory()
         .setItem(
            7, this.createItem(Material.RED_TERRACOTTA, "§e§l\ud83c\udf09 Bridge PvP Sırası §7(Tıkla)", "§7Hızlıca Köprü & Kuyuya Atlama PvP sırasına gir.")
         );
      var1.getInventory().setItem(8, this.createItem(Material.OAK_SAPLING, "§2§l\ud83c\udf32 EdgeSMP'ye Dön §7(Tıkla)", "§7Survival dünyasına geçiş yap."));
   }

   public void handlePlayerLeave(Player var1) {
      boolean var2 = false;
      if (this.isInDuel(var1)) {
         EdgeKitPvP.ActiveDuel var3 = this.activeDuels.get(var1.getUniqueId());
         if (var3 != null) {
            UUID var4 = var3.getOpponent(var1.getUniqueId());
            Player var5 = Bukkit.getPlayer(var4);
            var1.sendMessage("§6§lEDGEMC DÜELLO §8» §cDüellodan ayrıldınız! Hükmen mağlup sayıldınız.");
            if (var5 != null && var5.isOnline()) {
               var5.sendMessage("§6§lEDGEMC DÜELLO §8» §a" + var1.getName() + " düellodan ayrıldığı için kazandınız!");
               this.endDuel(var5, var1.getUniqueId(), var3.mode);
            } else {
               this.activeDuels.remove(var1.getUniqueId());
               this.activeDuels.remove(var4);
               this.cleanArenaEntitiesAndBlocks(var3);
            }
         }

         var2 = true;
      }

      for (Entry var8 : this.duelQueues.entrySet()) {
         if (((java.util.List) ((java.util.Map.Entry) var8).getValue()).remove(var1.getUniqueId())) {
            var1.sendMessage("§6§lEDGEMC SIRA §8» §e" + ((EdgeKitPvP.DuelMode)var8.getKey()).name + " sırasından ayrıldınız.");
            var2 = true;
         }
      }

      if (this.activeReplaySessions.containsKey(var1.getUniqueId())) {
         this.activeReplaySessions.get(var1.getUniqueId()).stop(true);
         var1.sendMessage("§6§lREPLAY §8» §eReplay izleme durduruldu.");
         var2 = true;
      }

      if (this.isSpectating(var1)) {
         this.activeSpectators.remove(var1.getUniqueId());
         var1.setGameMode(GameMode.ADVENTURE);
         var1.sendMessage("§6§lİZLEYİCİ §8» §eİzleme modundan ayrıldınız.");
         var2 = true;
      }

      for (PotionEffect var9 : var1.getActivePotionEffects()) {
         var1.removePotionEffect(var9.getType());
      }

      var1.setWalkSpeed(0.2F);
      var1.setFlySpeed(0.1F);
      var1.setGameMode(GameMode.ADVENTURE);
      var1.setHealth(20.0);
      var1.setFoodLevel(20);
      if (this.spawnLocation != null) {
         var1.teleport(this.spawnLocation);
      }

      this.giveLobbyHotbar(var1);
      this.updateScoreboard(var1);
      if (!var2) {
         var1.sendMessage("§6§lEDGEMC §8» §aBaşlangıç lobisine dönüldü.");
      }
   }

   public EdgeKitPvP.Party getParty(UUID var1) {
      return this.playerParties.get(var1);
   }

   public void createParty(Player var1) {
      if (this.playerParties.containsKey(var1.getUniqueId())) {
         var1.sendMessage("§cZaten bir partidesiniz! Yeni parti açmak için önce ayrılmalısınız: /party leave");
      } else {
         EdgeKitPvP.Party var2 = new EdgeKitPvP.Party(var1.getUniqueId());
         this.playerParties.put(var1.getUniqueId(), var2);
         var1.sendMessage("§6§lEDGEMC PARTİ §8» §a✔ Başarıyla yeni bir parti oluşturdunuz!");
         var1.sendMessage("§7Oyuncuları davet etmek için: §e/party invite <oyuncu>");
         var1.playSound(var1.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.8F, 1.2F);
      }
   }

   public void inviteToParty(Player var1, Player var2) {
      if (var1.equals(var2)) {
         var1.sendMessage("§cKendinizi partiye davet edemezsiniz!");
      } else {
         EdgeKitPvP.Party var3 = this.getParty(var1.getUniqueId());
         if (var3 == null) {
            var3 = new EdgeKitPvP.Party(var1.getUniqueId());
            this.playerParties.put(var1.getUniqueId(), var3);
            var1.sendMessage("§6§lEDGEMC PARTİ §8» §aOtomatik olarak bir parti oluşturuldu.");
         } else if (!var3.isLeader(var1.getUniqueId())) {
            var1.sendMessage("§cSadece parti lideri yeni üye davet edebilir!");
            return;
         }

         if (var3.members.contains(var2.getUniqueId())) {
            var1.sendMessage("§c" + var2.getName() + " zaten partinizde!");
         } else if (this.playerParties.containsKey(var2.getUniqueId())) {
            var1.sendMessage("§c" + var2.getName() + " şu anda başka bir partide bulunuyor!");
         } else {
            this.partyInvites.computeIfAbsent(var2.getUniqueId(), var0 -> new ConcurrentHashMap<>()).put(var1.getUniqueId(), System.currentTimeMillis());
            var1.sendMessage("§6§lEDGEMC PARTİ §8» §a" + var2.getName() + " §7adlı oyuncuya parti daveti gönderildi (60s).");
            var2.sendMessage("§6§l========================================");
            var2.sendMessage(" §d§l✦ PARTİ DAVETİ ALINDI ✦");
            var2.sendMessage(" §e" + var1.getName() + " §7sizi partisine davet etti!");
            var2.sendMessage(" §aKatılmak için: §e/party accept " + var1.getName());
            var2.sendMessage(" §cReddetmek için: §e/party leave");
            var2.sendMessage("§6§l========================================");
            var2.playSound(var2.getLocation(), Sound.BLOCK_NOTE_BLOCK_CHIME, 1.0F, 1.4F);
         }
      }
   }

   public void acceptPartyInvite(Player var1, String var2) {
      if (this.playerParties.containsKey(var1.getUniqueId())) {
         var1.sendMessage("§cZaten bir partidesiniz! Önce mevcut partinizden ayrılmalısınız: /party leave");
      } else {
         Player var3 = Bukkit.getPlayerExact(var2);
         if (var3 != null && var3.isOnline()) {
            var var4 = this.partyInvites.get(var1.getUniqueId());
            if (var4 != null && var4.containsKey(var3.getUniqueId())) {
               long var5 = (Long)var4.get(var3.getUniqueId());
               if (System.currentTimeMillis() - var5 > 60000L) {
                  var4.remove(var3.getUniqueId());
                  var1.sendMessage("§cParti davetinin süresi dolmuş (60 saniye)!");
               } else {
                  var4.remove(var3.getUniqueId());
                  EdgeKitPvP.Party var7 = this.getParty(var3.getUniqueId());
                  if (var7 == null) {
                     var1.sendMessage("§cBu parti artık mevcut değil!");
                  } else {
                     var7.members.add(var1.getUniqueId());
                     this.playerParties.put(var1.getUniqueId(), var7);
                     this.broadcastToParty(var7, "§6§lPARTİ §8» §a" + var1.getName() + " §7partiye katıldı! §8(" + var7.members.size() + " Üye)");

                     for (UUID var9 : var7.members) {
                        Player var10 = Bukkit.getPlayer(var9);
                        if (var10 != null && var10.isOnline()) {
                           var10.playSound(var10.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.8F, 1.2F);
                        }
                     }
                  }
               }
            } else {
               var1.sendMessage("§c" + var2 + " adlı oyuncudan aktif bir parti davetiniz yok!");
            }
         } else {
            var1.sendMessage("§c" + var2 + " çevrimdışı veya bulunamadı!");
         }
      }
   }

   public void leaveParty(Player var1) {
      EdgeKitPvP.Party var2 = this.getParty(var1.getUniqueId());
      if (var2 == null) {
         var1.sendMessage("§cHerhangi bir partide değilsiniz.");
      } else {
         this.playerParties.remove(var1.getUniqueId());
         var2.members.remove(var1.getUniqueId());
         var1.sendMessage("§6§lPARTİ §8» §ePartiden ayrıldınız.");
         if (!var2.members.isEmpty()) {
            if (var2.isLeader(var1.getUniqueId())) {
               UUID var3 = var2.members.get(0);
               var2.leader = var3;
               Player var4 = Bukkit.getPlayer(var3);
               String var5 = var4 != null ? var4.getName() : "Yeni Lider";
               this.broadcastToParty(var2, "§6§lPARTİ §8» §c" + var1.getName() + " §7partiden ayrıldı. Yeni parti lideri: §e" + var5);
            } else {
               this.broadcastToParty(var2, "§6§lPARTİ §8» §c" + var1.getName() + " §7partiden ayrıldı.");
            }
         }
      }
   }

   public void disbandParty(Player var1) {
      EdgeKitPvP.Party var2 = this.getParty(var1.getUniqueId());
      if (var2 == null) {
         var1.sendMessage("§cHerhangi bir partide değilsiniz.");
      } else if (!var2.isLeader(var1.getUniqueId())) {
         var1.sendMessage("§cPartiyi sadece parti lideri dağıtabilir! Ayrılmak için: /party leave");
      } else {
         for (UUID var4 : var2.members) {
            this.playerParties.remove(var4);
            Player var5 = Bukkit.getPlayer(var4);
            if (var5 != null && var5.isOnline()) {
               var5.sendMessage("§6§lPARTİ §8» §cParti lideri tarafından parti dağıtıldı.");
               var5.playSound(var5.getLocation(), Sound.ENTITY_ITEM_BREAK, 0.8F, 0.8F);
            }
         }
      }
   }

   public void kickFromParty(Player var1, String var2) {
      EdgeKitPvP.Party var3 = this.getParty(var1.getUniqueId());
      if (var3 != null && var3.isLeader(var1.getUniqueId())) {
         Player var4 = Bukkit.getPlayerExact(var2);
         UUID var5 = var4 != null ? var4.getUniqueId() : null;
         if (var5 == null) {
            for (UUID var7 : var3.members) {
               OfflinePlayer var8 = Bukkit.getOfflinePlayer(var7);
               if (var2.equalsIgnoreCase(var8.getName())) {
                  var5 = var7;
                  break;
               }
            }
         }

         if (var5 == null || !var3.members.contains(var5)) {
            var1.sendMessage("§c" + var2 + " partinizde bulunamadı!");
         } else if (var5.equals(var1.getUniqueId())) {
            var1.sendMessage("§cKendinizi atamazsınız! Partiyi kapatmak için: /party disband");
         } else {
            var3.members.remove(var5);
            this.playerParties.remove(var5);
            this.broadcastToParty(var3, "§6§lPARTİ §8» §c" + var2 + " §7partiden atıldı.");
            if (var4 != null && var4.isOnline()) {
               var4.sendMessage("§6§lPARTİ §8» §cPartiden atıldınız.");
               var4.playSound(var4.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
            }
         }
      } else {
         var1.sendMessage("§cSadece parti lideri üye atabilir!");
      }
   }

   public void showPartyInfo(Player var1) {
      EdgeKitPvP.Party var2 = this.getParty(var1.getUniqueId());
      if (var2 == null) {
         var1.sendMessage("§6§l========================================");
         var1.sendMessage(" §e§l✦ EDGEMC PARTİ SİSTEMİ ✦");
         var1.sendMessage(" §7Şu anda bir partide değilsiniz.");
         var1.sendMessage(" §fParti oluşturmak için: §a/party create");
         var1.sendMessage(" §fBirini davet etmek için: §a/party invite <oyuncu>");
         var1.sendMessage("§6§l========================================");
      } else {
         Player var3 = Bukkit.getPlayer(var2.leader);
         String var4 = var3 != null ? var3.getName() : "Bilinmiyor";
         var1.sendMessage("§6§l========================================");
         var1.sendMessage(" §e§l✦ PARTİ BİLGİSİ (" + var2.members.size() + " Üye) ✦");
         var1.sendMessage(" §6\ud83d\udc51 Lider: §e" + var4 + (var2.isLeader(var1.getUniqueId()) ? " §a(Sen)" : ""));
         var1.sendMessage(" §f\ud83d\udc65 Üyeler:");

         for (UUID var6 : var2.members) {
            Player var7 = Bukkit.getPlayer(var6);
            String var8 = var7 != null
               ? (var7.isOnline() ? "§a" + var7.getName() + " §7(Çevrim içi)" : "§7" + var7.getName() + " (Çevrim dışı)")
               : "§7" + Bukkit.getOfflinePlayer(var6).getName();
            var1.sendMessage("   §8• " + var8 + (var6.equals(var2.leader) ? " §6★" : ""));
         }

         var1.sendMessage(" §7Parti Sohbeti: §d/p <mesaj> §8| §7Ayrılmak: §c/p leave");
         var1.sendMessage("§6§l========================================");
      }
   }

   public void sendPartyChat(Player var1, String var2) {
      EdgeKitPvP.Party var3 = this.getParty(var1.getUniqueId());
      if (var3 == null) {
         var1.sendMessage("§cParti sohbetini kullanmak için bir partide olmalısınız.");
      } else {
         String var4 = "§d§l[PARTİ] §e" + var1.getName() + " §8» §f" + var2;

         for (UUID var6 : var3.members) {
            Player var7 = Bukkit.getPlayer(var6);
            if (var7 != null && var7.isOnline()) {
               var7.sendMessage(var4);
            }
         }
      }
   }

   public void broadcastToParty(EdgeKitPvP.Party var1, String var2) {
      for (UUID var4 : var1.members) {
         Player var5 = Bukkit.getPlayer(var4);
         if (var5 != null && var5.isOnline()) {
            var5.sendMessage(var2);
         }
      }
   }

   public void handlePartyCommand(Player var1, String[] var2) {
      if (var2.length == 0) {
         this.showPartyInfo(var1);
      } else {
         String var3 = var2[0].toLowerCase();
         if (var3.equals("create") || var3.equals("olustur") || var3.equals("kur")) {
            this.createParty(var1);
         } else if (var3.equals("invite") || var3.equals("davet") || var3.equals("ekle") || var3.equals("add")) {
            if (var2.length < 2) {
               var1.sendMessage("§cKullanım: /party invite <oyuncu>");
            } else {
               Player var9 = Bukkit.getPlayerExact(var2[1]);
               if (var9 != null && var9.isOnline()) {
                  this.inviteToParty(var1, var9);
               } else {
                  var1.sendMessage("§c" + var2[1] + " adlı oyuncu bulunamadı veya çevrimdışı!");
               }
            }
         } else if (var3.equals("accept") || var3.equals("kabul") || var3.equals("katil") || var3.equals("join")) {
            if (var2.length < 2) {
               var var8 = this.partyInvites.get(var1.getUniqueId());
               if (var8 != null && !var8.isEmpty()) {
                  UUID var11 = (UUID)var8.keySet().iterator().next();
                  Player var6 = Bukkit.getPlayer(var11);
                  if (var6 != null) {
                     this.acceptPartyInvite(var1, var6.getName());
                     return;
                  }
               }

               var1.sendMessage("§cKullanım: /party accept <lider_adı>");
            } else {
               this.acceptPartyInvite(var1, var2[1]);
            }
         } else if (var3.equals("leave") || var3.equals("ayril") || var3.equals("cik")) {
            this.leaveParty(var1);
         } else if (var3.equals("disband") || var3.equals("dagit") || var3.equals("kapat") || var3.equals("sil")) {
            this.disbandParty(var1);
         } else if (!var3.equals("kick") && !var3.equals("at") && !var3.equals("kov")) {
            if (!var3.equals("list") && !var3.equals("info") && !var3.equals("liste") && !var3.equals("bilgi") && !var3.equals("goster")) {
               if (!var3.equals("chat") && !var3.equals("mesaj") && !var3.equals("c")) {
                  if (this.getParty(var1.getUniqueId()) != null) {
                     StringBuilder var7 = new StringBuilder();

                     for (int var10 = 0; var10 < var2.length; var10++) {
                        if (var10 > 0) {
                           var7.append(" ");
                        }

                        var7.append(var2[var10]);
                     }

                     this.sendPartyChat(var1, var7.toString());
                  } else {
                     this.showPartyInfo(var1);
                  }
               } else if (var2.length < 2) {
                  var1.sendMessage("§cKullanım: /party chat <mesajınız>");
               } else {
                  StringBuilder var4 = new StringBuilder();

                  for (int var5 = 1; var5 < var2.length; var5++) {
                     if (var5 > 1) {
                        var4.append(" ");
                     }

                     var4.append(var2[var5]);
                  }

                  this.sendPartyChat(var1, var4.toString());
               }
            } else {
               this.showPartyInfo(var1);
            }
         } else if (var2.length < 2) {
            var1.sendMessage("§cKullanım: /party kick <oyuncu>");
         } else {
            this.kickFromParty(var1, var2[1]);
         }
      }
   }

   public void clearPlayerPacks(Player var1) {
      try {
         var1.clearResourcePacks();
      } catch (Throwable var4) {
      }

      try {
         var1.removeResourcePacks();
      } catch (Throwable var3) {
      }
   }

   public void sendToServer(Player var1, String var2) {
      this.clearPlayerPacks(var1);
      var1.sendMessage("§6§lEDGEMC NETWORK §8» §a" + var2.toUpperCase() + " sunucusuna aktarılıyorsunuz...");

      try {
         ByteArrayOutputStream var3 = new ByteArrayOutputStream();
         DataOutputStream var4 = new DataOutputStream(var3);
         var4.writeUTF("Connect");
         var4.writeUTF(var2);
         var1.sendPluginMessage(this, "BungeeCord", var3.toByteArray());
      } catch (Exception var5) {
         var1.performCommand("server " + var2);
      }
   }

   public void sendFaithfulPack(Player var1) {
      try {
         edgePaket(var1, CFG("kaynak-paketi.pvp-url", ""), CFG("kaynak-paketi.pvp-sha1", ""));
         var1.sendMessage("§6§lEDGEMC PVP §8» §bFaithful 32x PvP Doku Paketi yükleme isteği gönderildi! §7(İsteğe bağlıdır, onaylayarak kullanabilirsiniz)");
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 1.2F);
      } catch (Exception var3) {
         var1.sendMessage("§cDoku paketi gönderilirken bir hata oluştu: " + var3.getMessage());
      }
   }

   public void openReplayMenu(Player var1) {
      Inventory var2 = Bukkit.createInventory(null, 45, "§8EdgePVP » Canlı Maçlar & Replay");
      ItemStack var3 = this.createItem(Material.GRAY_STAINED_GLASS_PANE, "§r");

      for (int var4 = 0; var4 < 45; var4++) {
         var2.setItem(var4, var3);
      }

      HashSet var19 = new HashSet<>(this.activeDuels.values());
      if (var19.isEmpty()) {
         var2.setItem(
            13,
            this.createItem(
               Material.BARRIER, "§cŞu Anda Aktif Maç Yok", "§7Şu anda devam eden 1v1 düello bulunmuyor.", "§7Sıraya girerek ilk maçı siz başlatabilirsiniz!"
            )
         );
      } else {
         int var5 = 10;

         for (EdgeKitPvP.ActiveDuel var7 : (Iterable<EdgeKitPvP.ActiveDuel>) (Iterable<?>) (var19)) {
            if (var5 == 17) {
               var5 = 19;
            }

            if (var5 >= 26) {
               break;
            }

            Player var8 = Bukkit.getPlayer(var7.player1);
            Player var9 = Bukkit.getPlayer(var7.player2);
            String var10 = var8 != null ? var8.getName() : "Oyuncu 1";
            String var11 = var9 != null ? var9.getName() : "Oyuncu 2";
            double var12 = var8 != null && var8.isOnline() ? Math.max(0.0, var8.getHealth()) : 0.0;
            double var14 = var9 != null && var9.isOnline() ? Math.max(0.0, var9.getHealth()) : 0.0;
            long var16 = Math.max(0L, (System.currentTimeMillis() - var7.startTime) / 1000L);
            ArrayList var18 = new ArrayList();
            var18.add("§7Mod: §e" + var7.mode.name);
            var18.add("§7Arena: §f#" + var7.arenaId);
            var18.add("§7Süre: §b" + var16 + " saniye");
            var18.add("");
            if (var7.mode == EdgeKitPvP.DuelMode.BRIDGE) {
               var18.add("§7Skor: §c" + var7.p1Score + " §7- §9" + var7.p2Score + " §7(Hedef: 5 Gol)");
            } else {
               var18.add("§7Canlar: §a" + String.format(Locale.US, "%.1f", var12) + "❤ §7vs §c" + String.format(Locale.US, "%.1f", var14) + "❤");
            }

            var18.add("");
            var18.add("§a▶ Maçı Canlı İzlemek İçin Tıkla (Spectator)!");
            var2.setItem(var5++, this.createItem(var7.mode.icon, "§e§l" + var10 + " §7vs §c§l" + var11, (String[]) var18.toArray(new String[0])));
         }
      }

      var2.setItem(27, this.createItem(Material.BOOK, "§6§l\ud83d\udcdc Son Tamamlanan Maçlar", "§7Son oynanan maçların skorları ve sonuçları:"));
      int var20 = 28;

      for (int var21 = this.recentMatches.size() - 1; var21 >= 0 && var20 <= 34; var21--) {
         EdgeKitPvP.MatchRecord var22 = this.recentMatches.get(var21);
         long var23 = Math.max(0L, (System.currentTimeMillis() - var22.timestamp) / 1000L);
         String var24 = var23 < 60L ? var23 + "sn önce" : var23 / 60L + "dk önce";
         var2.setItem(
            var20++,
            this.createItem(
               Material.PAPER,
               "§f§l" + var22.winnerName + " §a(Kazandı) §7vs §c" + var22.loserName,
               "§7Mod: §e" + var22.modeName,
               "§7Sonuç / Skor: §6" + var22.scoreOrHp,
               "§7Maç Süresi: §f" + var22.durationSec + "s",
               "§7Oynandı: §8" + var24,
               "",
               "§e▶ Tıkla: Detaylı Maç İnceleme & Raporu"
            )
         );
      }

      var2.setItem(40, this.createItem(Material.ARROW, "§c◀ Geri Dön", "§7Ana menüye döner."));
      var1.openInventory(var2);
      var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 1.2F);
   }

   public void openMatchDetailsMenu(Player var1, EdgeKitPvP.MatchRecord var2) {
      Inventory var3 = Bukkit.createInventory(null, 27, "§8\ud83d\udcdc Maç İnceleme & Detaylar");
      ItemStack var4 = this.createItem(Material.GRAY_STAINED_GLASS_PANE, "§r");

      for (int var5 = 0; var5 < 27; var5++) {
         var3.setItem(var5, var4);
      }

      var3.setItem(
         11,
         this.createItem(
            Material.GOLD_BLOCK, "§a§lKazanan: §f" + var2.winnerName, "§7Sonuç: §aGalibiyet", "§7Kazanılan Coin: §6+100 Coin", "", "§a\ud83c\udfc6 Tebrikler!"
         )
      );
      long var8 = Math.max(0L, (System.currentTimeMillis() - var2.timestamp) / 1000L);
      String var7 = var8 < 60L ? var8 + "sn önce" : var8 / 60L + "dk önce";
      var3.setItem(
         13,
         this.createItem(
            Material.NETHER_STAR,
            "§e§lMaç Özeti & Replay (" + var2.modeName + ")",
            "§fMod: §e" + var2.modeName,
            "§fSonuç / Can: §6" + var2.scoreOrHp,
            "§fMaç Süresi: §b" + var2.durationSec + " saniye",
            "§fOynanma Zamanı: §8" + var7,
            "§8ID: " + var2.replayId,
            "",
            "§a▶ \ud83c\udfac Bu Maçın Replay'ini İzle (Tıkla!)"
         )
      );
      var3.setItem(
         15, this.createItem(Material.IRON_BLOCK, "§c§lKaybeden: §f" + var2.loserName, "§7Sonuç: §cMağlubiyet", "", "§e▶ Tekrar rövanş için meydan oku!")
      );
      var3.setItem(22, this.createItem(Material.ARROW, "§c◀ Geri Dön", "§7Replay menüsüne döner."));
      var1.openInventory(var3);
      var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.2F);
   }

   public void startReplayPlayback(Player var1, EdgeKitPvP.RecordedReplay var2) {
      if (this.isInDuel(var1)) {
         var1.sendMessage("§cDüello sırasında replay izleyemezsiniz!");
      } else if (var2 != null && !var2.frames.isEmpty()) {
         if (this.activeReplaySessions.containsKey(var1.getUniqueId())) {
            this.activeReplaySessions.get(var1.getUniqueId()).stop(false);
         }

         EdgeKitPvP.ReplayPlaybackSession var3 = new EdgeKitPvP.ReplayPlaybackSession(var1, var2);
         var3.start();
      } else {
         var1.sendMessage("§cBu maçın kayıtlı replay verisi bulunamadı!");
      }
   }

   public void giveReplayControls(Player var1) {
      var1.getInventory().clear();
      var1.getInventory().setItem(0, this.createItem(Material.CLOCK, "§e§l⏸ Duraklat / ▶ Oynat §7(Tıkla)", "§7Replay oynatımını durdur veya devam ettir."));
      var1.getInventory().setItem(1, this.createItem(Material.FEATHER, "§b§l⏩ Oynatma Hızı §7(Tıkla)", "§7Hızı değiştir: 0.5x » 1.0x » 1.5x » 2.0x"));
      var1.getInventory().setItem(2, this.createItem(Material.REDSTONE, "§c§l⏪ 5s Geri Sar §7(Tıkla)", "§75 saniye geriye sarar."));
      var1.getInventory().setItem(3, this.createItem(Material.EMERALD, "§a§l⏩ 5s İleri Sar §7(Tıkla)", "§75 saniye ileriye sarar."));
      var1.getInventory().setItem(8, this.createItem(Material.BARRIER, "§c§l❌ Replay'den Çık §7(Tıkla)", "§7Lobiye geri döner."));
      var1.updateInventory();
   }

   public World getOrCreateReplayWorld(String var1, EdgeKitPvP.DuelMode var2) {
      World var3 = Bukkit.getWorld(var1);
      if (var3 == null) {
         WorldCreator var4 = new WorldCreator(var1);
         var4.generator(new EdgeKitPvP.VoidChunkGenerator());
         var4.environment(Environment.NORMAL);
         var4.type(WorldType.FLAT);
         var3 = var4.createWorld();
      }

      this.applyWorldGamerules(var3);
      return var3;
   }

   public void updateReplayScoreboard(Player var1, EdgeKitPvP.ReplayFrame var2) {
      Scoreboard var3 = var1.getScoreboard();
      if (var3.equals(Bukkit.getScoreboardManager().getMainScoreboard())) {
         var3 = Bukkit.getScoreboardManager().getNewScoreboard();
         var1.setScoreboard(var3);
      }

      Objective var4 = var3.getObjective("edge_replay");
      if (var4 == null) {
         var4 = var3.registerNewObjective("edge_replay", "dummy", "§6§l REPLAY İZLENİYOR §r");
         var4.setDisplaySlot(DisplaySlot.SIDEBAR);
      }

      for (String var6 : var3.getEntries()) {
         var3.resetScores(var6);
      }

      EdgeKitPvP.ReplayPlaybackSession var9 = this.activeReplaySessions.get(var1.getUniqueId());
      if (var9 != null) {
         int var10 = 15;
         var4.getScore("§7§m---------------------").setScore(var10--);
         var4.getScore("§fMod: §e" + var9.replay.mode.name).setScore(var10--);
         var4.getScore(" ").setScore(var10--);
         var4.getScore("§a" + var9.replay.p1Name + ": §c" + String.format(Locale.US, "%.1f", var2.p1Hp) + "❤").setScore(var10--);
         var4.getScore("§c" + var9.replay.p2Name + ": §c" + String.format(Locale.US, "%.1f", var2.p2Hp) + "❤").setScore(var10--);
         var4.getScore("  ").setScore(var10--);
         int var7 = (int)(var9.currentFrameIndex * 0.1);
         int var8 = (int)(var9.replay.frames.size() * 0.1);
         var4.getScore("§f⏱ Süre: §b" + String.format("%02d:%02d / %02d:%02d", var7 / 60, var7 % 60, var8 / 60, var8 % 60)).setScore(var10--);
         var4.getScore("§f⚡ Hız: §a" + var9.speed + "x" + (var9.paused ? " §c(Duraklatıldı)" : "")).setScore(var10--);
         var4.getScore("   ").setScore(var10--);
         var4.getScore("§7Çıkış: §c/lobi").setScore(var10--);
         var4.getScore("§7§m---------------------§r").setScore(var10--);
      }
   }

   public void spectateDuel(Player var1, EdgeKitPvP.ActiveDuel var2) {
      if (this.isInDuel(var1)) {
         var1.sendMessage("§cDüello sırasında maç izleyemezsiniz!");
      } else {
         World var3 = Bukkit.getWorld(var2.worldName);
         if (var3 == null) {
            var1.sendMessage("§cBu maçın dünyası bulunamadı!");
         } else {
            var1.closeInventory();
            this.activeSpectators.put(var1.getUniqueId(), var2.arenaId);
            var1.setGameMode(GameMode.SPECTATOR);
            Location var4 = new Location(var3, 0.5, 107.0, 0.5, 0.0F, 45.0F);
            var1.teleport(var4);
            Player var5 = Bukkit.getPlayer(var2.player1);
            Player var6 = Bukkit.getPlayer(var2.player2);
            String var7 = var5 != null ? var5.getName() : "P1";
            String var8 = var6 != null ? var6.getName() : "P2";
            var1.sendTitle("§e§lCANLI İZLENİYOR", "§a" + var7 + " §7vs §c" + var8, 10, 50, 15);
            var1.sendMessage("§6§lEDGEMC İZLEYİCİ §8» §a" + var7 + " §7ile §c" + var8 + " §earasındaki §b" + var2.mode.name + " §emaçını izliyorsunuz!");
            var1.sendMessage("§7(Lobiye dönmek için: §b/lobi §7veya §b/spawn§7)");
            var1.playSound(var1.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0F, 1.2F);
            this.updateScoreboard(var1);
         }
      }
   }

   public void openEdgeMenu(Player var1) {
      Inventory var2 = Bukkit.createInventory(null, 45, "§8EdgePVP » Ana Menü & Profil");
      ItemStack var3 = this.createItem(Material.GRAY_STAINED_GLASS_PANE, "§r");

      for (int var4 = 0; var4 < 45; var4++) {
         var2.setItem(var4, var3);
      }

      EdgeKitPvP.DuelStats var13 = this.getStats(var1.getUniqueId());
      EdgeKitPvP.BridgeRank var5 = this.getRank(var1.getUniqueId());
      EdgeKitPvP.BridgeRank var6 = this.getNextRank(var5);
      double var7 = var13.getTotalLosses() == 0 ? var13.kills : (double)var13.kills / Math.max(1, var13.getTotalLosses());
      double var9 = var13.getTotalWins() + var13.getTotalLosses() == 0
         ? 0.0
         : (double)var13.getTotalWins() / (var13.getTotalWins() + var13.getTotalLosses()) * 100.0;
      ItemStack var11 = new ItemStack(Material.PLAYER_HEAD);
      SkullMeta var12 = (SkullMeta)var11.getItemMeta();
      if (var12 != null) {
         var12.setOwningPlayer(var1);
         var12.setDisplayName("§e§l" + var1.getName() + " §7(Profil & PvP İstatistikleri)");
         var12.setLore(
            Arrays.asList(
               "§7Mevcut Rütbe: " + var5.title,
               "§7Köprü Golü: §e" + var13.goals + " Gol ⚽",
               "§7Toplam Galibiyet: §a" + var13.getTotalWins() + " Win \ud83c\udfc6",
               "§7Toplam Öldürme: §c" + var13.kills + " Kill ⚔",
               "§7K/D Oranı: §b" + String.format(Locale.US, "%.2f", var7) + " KDR",
               "§7Kazanma Oranı: §a%" + String.format(Locale.US, "%.1f", var9),
               "§7Kazanma Serisi: §6" + var13.streak + " Seri \ud83d\udd25",
               "§7EdgeCoin: §6" + var13.coins + " ⛃",
               "",
               "§fSonraki Rütbe: " + var6.title,
               "§7Gereken: §e"
                  + Math.max(0, var6.reqGoals - var13.goals)
                  + " Gol §7| §a"
                  + Math.max(0, var6.reqWins - var13.getTotalWins())
                  + " Win §7| §c"
                  + Math.max(0, var6.reqKills - var13.kills)
                  + " Kill"
            )
         );
         var11.setItemMeta(var12);
      }

      var2.setItem(13, var11);
      var2.setItem(
         20,
         this.createItem(
            Material.END_CRYSTAL,
            "§d§l\ud83d\udd2e Crystal PvP",
            "§7Galibiyet: §a" + var13.crystalWins + " §7| Mağlubiyet: §c" + var13.crystalLosses,
            "",
            "§a▶ Sıraya Katılmak İçin Tıkla"
         )
      );
      var2.setItem(
         21,
         this.createItem(
            Material.MACE,
            "§b§l\ud83d\udd28 Mace PvP",
            "§7Galibiyet: §a" + var13.maceWins + " §7| Mağlubiyet: §c" + var13.maceLosses,
            "",
            "§a▶ Sıraya Katılmak İçin Tıkla"
         )
      );
      var2.setItem(
         22,
         this.createItem(
            Material.ENDER_EYE,
            "§e§l\ud83d\udcfa Canlı Maçları İzle & Replay §7(Tıkla)",
            "§7Şu anda oynanmakta olan tüm 1v1 düelloları",
            "§7ve son tamamlanan maç özetlerini görüntüleyin!",
            "",
            "§7Aktif Maçlar: §a" + this.activeDuels.size() / 2 + " Maç",
            "§7Tamamlanan Kayıtlar: §b" + this.recentMatches.size() + " Maç",
            "",
            "§e▶ İzleme & Replay Menüsünü Aç (Tıkla)"
         )
      );
      var2.setItem(
         23,
         this.createItem(
            Material.DIAMOND_AXE,
            "§6§l\ud83e\ude93 Axe & Sword PvP",
            "§7Galibiyet: §a" + var13.axeWins + " §7| Mağlubiyet: §c" + var13.axeLosses,
            "",
            "§a▶ Sıraya Katılmak İçin Tıkla"
         )
      );
      var2.setItem(
         24,
         this.createItem(
            Material.RED_TERRACOTTA,
            "§e§l\ud83c\udf09 Bridge PvP",
            "§7Galibiyet: §a" + var13.bridgeWins + " §7| Goller: §e" + var13.goals,
            "",
            "§a▶ Sıraya Katılmak İçin Tıkla"
         )
      );
      var2.setItem(
         30,
         this.createItem(
            Material.PAINTING,
            "§b§l\ud83c\udfa8 Edge Faithful 32x PvP Paketi §7(İsteğe Bağlı)",
            "§7Sunucu için özel optimize edilmiş doku paketi:",
            "§8• §aKısa kılıçlar & net ferah görüş alanı",
            "§8• §aDüşük ateş ve şeffaf arayüzler",
            "§8• §aFaithful 32x HD net bloklar & eşyalar",
            "§8• §eZorunlu DEĞİLDİR (İsteğe bağlı yüklenir)",
            "",
            "§e▶ Paketi Yüklemek / İndirmek İçin Tıkla!"
         )
      );
      var2.setItem(
         31,
         this.createItem(
            Material.BOOK,
            "§6§l\ud83c\udfc6 Rütbe Hiyerarşisi & Seviyeler",
            "§7[Çaylak] §8» Başlangıç",
            "§8[Taş Ustası] §8» 15 Gol, 5 Win, 20 Kill",
            "§a[Köprü İşçisi] §8» 50 Gol, 15 Win, 60 Kill",
            "§2[Muhafız] §8» 120 Gol, 40 Win, 150 Kill",
            "§3[Akıncı] §8» 250 Gol, 80 Win, 300 Kill",
            "§b[Köprü Şövalyesi] §8» 500 Gol, 150 Win, 600 Kill",
            "§d[Mimar] §8» 1.000 Gol, 300 Win, 1.200 Kill",
            "§e[Hız Delisi] §8» 2.000 Gol, 500 Win, 2.500 Kill",
            "§6[Köprü Efendisi] §8» 3.500 Gol, 800 Win, 4.000 Kill",
            "§c§l[İLÂH] §8» 5.000 Gol, 1.200 Win, 6.500 Kill",
            "§4§l[EFSANE] §8» 7.500 Gol, 2.000 Win, 10.000 Kill",
            "§6§l\ud83d\udc51 [KÖPRÜ KRALI] §8» En Yüksek Seviye"
         )
      );
      var2.setItem(
         32,
         this.createItem(
            Material.REDSTONE,
            "§c§l❤ Can & Vuruş Detayları",
            "§7Düellolarda vurduğunuzda rakibin",
            "§7kalan canı, hasar miktarı ve can barı",
            "§7ekranın altındaki Action Bar'da",
            "§7anlık olarak canlı gösterilir.",
            "§7Maç sonunda detaylı vuruş/hasar raporu verilir.",
            "",
            "§a✔ Sistem Tüm Düellolarda Canlı Olarak Aktiftir!"
         )
      );
      var2.setItem(38, this.createItem(Material.OAK_SAPLING, "§2§l\ud83c\udf32 EdgeSMP Sunucusuna Geç", "§7Survival dünyasına bağlan."));
      var2.setItem(42, this.createItem(Material.COMPASS, "§f§l\ud83c\udf1f Ana Hub / Lobiye Dön", "§7Lobi sunucusuna bağlan."));
      var1.openInventory(var2);
      var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 1.2F);
   }

   public void openDuelMainMenu(Player var1) {
      Inventory var2 = Bukkit.createInventory(null, 36, "§8EdgePVP » 1v1 Düello Arenası");
      ItemStack var3 = this.createItem(Material.GRAY_STAINED_GLASS_PANE, "§r");

      for (int var4 = 0; var4 < 36; var4++) {
         var2.setItem(var4, var3);
      }

      int[] var12 = new int[]{10, 12, 14, 16};
      EdgeKitPvP.DuelMode[] var5 = EdgeKitPvP.DuelMode.values();

      for (int var6 = 0; var6 < var5.length; var6++) {
         EdgeKitPvP.DuelMode var7 = var5[var6];
         var var8 = this.duelQueues.get(var7);
         int var9 = var8 != null ? var8.size() : 0;
         boolean var10 = var8 != null && var8.contains(var1.getUniqueId());
         ArrayList var11 = new ArrayList();
         var11.add(var7.desc);
         var11.add("");
         var11.add("§7Sırada Bekleyen: §e" + var9 + " Oyuncu");
         var11.add("");
         if (var10) {
            var11.add("§c▶ Sıradasınız! Tıklayarak Sıradan Ayrıl");
         } else {
            var11.add("§a▶ Hızlı Eşleşme Sırasına Gir (Tıkla)");
         }

         var2.setItem(var12[var6], this.createItem(var7.icon, var7.title, (String[]) var11.toArray(new String[0])));
      }

      var2.setItem(
         30,
         this.createItem(
            Material.PLAYER_HEAD,
            "§e§l\ud83d\udc64 Bir Oyuncuya Meydan Oku",
            "§7Çevrim içi oyunculardan birini seçip",
            "§7özel 1v1 düelloya davet et.",
            "",
            "§a▶ Oyuncu Listesini Aç"
         )
      );
      var2.setItem(
         31,
         this.createItem(
            Material.BOOK,
            "§6§l\ud83d\udcca Düello İstatistiklerin",
            "§7Rütbe: " + this.getRank(var1.getUniqueId()).title,
            "§7Köprü Golü: §e" + this.getStats(var1.getUniqueId()).goals,
            "§7Toplam Galibiyet: §a" + this.getStats(var1.getUniqueId()).getTotalWins(),
            "§7Toplam Öldürme: §c" + this.getStats(var1.getUniqueId()).kills,
            "§7EdgeCoin: §6" + this.getStats(var1.getUniqueId()).coins + " ⛃"
         )
      );
      var2.setItem(32, this.createItem(Material.BARRIER, "§c§l❌ Sıralardan Ayrıl", "§7Aktif beklediğin tüm eşleşme sıralarını iptal eder."));
      var1.openInventory(var2);
      var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 1.2F);
   }

   public void openDuelPlayersMenu(Player var1) {
      ArrayList var2 = new ArrayList();

      for (Player var4 : Bukkit.getOnlinePlayers()) {
         if (!var4.equals(var1) && !this.isInDuel(var4) && !this.isSpectating(var4)) {
            var2.add(var4);
         }
      }

      Inventory var12 = Bukkit.createInventory(null, 36, "§8Düello » Rakip Oyuncu Seç");
      ItemStack var13 = this.createItem(Material.GRAY_STAINED_GLASS_PANE, "§r");

      for (int var5 = 0; var5 < 36; var5++) {
         var12.setItem(var5, var13);
      }

      if (var2.isEmpty()) {
         var12.setItem(13, this.createItem(Material.BARRIER, "§cMüsait Oyuncu Yok", "§7Şu anda düello atabileceğin başka bir oyuncu yok."));
      } else {
         int var14 = 10;

         for (Player var7 : (Iterable<Player>) (Iterable<?>) (var2)) {
            if (var14 == 17) {
               var14 = 19;
            }

            if (var14 >= 26) {
               break;
            }

            ItemStack var8 = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta var9 = (SkullMeta)var8.getItemMeta();
            if (var9 != null) {
               var9.setOwningPlayer(var7);
               var9.setDisplayName("§e§l" + var7.getName());
               EdgeKitPvP.DuelStats var10 = this.getStats(var7.getUniqueId());
               EdgeKitPvP.BridgeRank var11 = this.getRank(var7.getUniqueId());
               var9.setLore(
                  Arrays.asList(
                     "§7Rütbe: " + var11.title,
                     "§7Toplam Galibiyet: §a" + var10.getTotalWins(),
                     "§7Köprü Golü: §e" + var10.goals,
                     "",
                     "§a▶ Bu Oyuncuya Meydan Oku (Tıkla)"
                  )
               );
               var8.setItemMeta(var9);
            }

            var12.setItem(var14++, var8);
         }
      }

      var12.setItem(31, this.createItem(Material.ARROW, "§c◀ Geri Dön", "§7Ana düello menüsüne döner."));
      var1.openInventory(var12);
      var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 1.2F);
   }

   public void openDuelModeSelectionForTarget(Player var1, Player var2) {
      this.targetSelectionMap.put(var1.getUniqueId(), var2.getUniqueId());
      Inventory var3 = Bukkit.createInventory(null, 27, "§8Düello Modu Seç » " + var2.getName());
      ItemStack var4 = this.createItem(Material.GRAY_STAINED_GLASS_PANE, "§r");

      for (int var5 = 0; var5 < 27; var5++) {
         var3.setItem(var5, var4);
      }

      int[] var9 = new int[]{10, 12, 14, 16};
      EdgeKitPvP.DuelMode[] var6 = EdgeKitPvP.DuelMode.values();

      for (int var7 = 0; var7 < var6.length; var7++) {
         EdgeKitPvP.DuelMode var8 = var6[var7];
         var3.setItem(var9[var7], this.createItem(var8.icon, var8.title, var8.desc, "", "§a▶ Bu Mod ile Davet Gönder!"));
      }

      var1.openInventory(var3);
   }

   public void handleJoinQueue(Player var1, EdgeKitPvP.DuelMode var2) {
      if (!this.isInDuel(var1) && !this.isSpectating(var1)) {
         var var3 = this.duelQueues.get(var2);
         if (var3.contains(var1.getUniqueId())) {
            var3.remove(var1.getUniqueId());
            var1.sendMessage("§c§lEDGEMC DÜELLO §8» §e" + var2.name + " sırasından ayrıldınız.");
            var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 1.0F);
            var1.closeInventory();
         } else {
            for (List var5 : this.duelQueues.values()) {
               var5.remove(var1.getUniqueId());
            }

            var3.add(var1.getUniqueId());
            var1.sendMessage("§6§lEDGEMC DÜELLO §8» §a" + var2.name + " §eeşleşme sırasına girdiniz! (" + var3.size() + "/2)");
            var1.playSound(var1.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0F, 1.2F);
            var1.closeInventory();
            this.checkQueueMatch(var2);
         }
      } else {
         var1.sendMessage("§cZaten bir düelloda veya izleyici modundasın!");
      }
   }

   private void checkQueueMatch(EdgeKitPvP.DuelMode var1) {
      var var2 = this.duelQueues.get(var1);
      if (var2 != null && var2.size() >= 2) {
         UUID var3 = null;
         UUID var4 = null;
         Iterator var5 = var2.iterator();

         while (var5.hasNext() && (var3 == null || var4 == null)) {
            UUID var6 = (UUID)var5.next();
            Player var7 = Bukkit.getPlayer(var6);
            if (var7 == null || !var7.isOnline() || this.isInDuel(var7) || this.isSpectating(var7)) {
               var5.remove();
            } else if (var3 == null) {
               var3 = var6;
               var5.remove();
            } else {
               var4 = var6;
               var5.remove();
            }
         }

         if (var3 != null && var4 != null) {
            Player var8 = Bukkit.getPlayer(var3);
            Player var9 = Bukkit.getPlayer(var4);
            if (var8 != null && var9 != null) {
               this.startDuel(var8, var9, var1);
            }
         }
      }
   }

   public void sendDuelRequest(Player var1, Player var2, EdgeKitPvP.DuelMode var3) {
      if (var1.equals(var2)) {
         var1.sendMessage("§cKendine düello teklifi gönderemezsin!");
      } else if (this.isInDuel(var1) || this.isSpectating(var1)) {
         var1.sendMessage("§cZaten bir düellodasın veya izleyicisin!");
      } else if (this.isInDuel(var2)) {
         var1.sendMessage("§cBu oyuncu şu anda başka bir düelloda!");
      } else {
         this.pendingInvites.put(var2.getUniqueId(), new EdgeKitPvP.DuelInvite(var1.getUniqueId(), var3));
         var1.sendMessage("§6§lEDGEMC DÜELLO §8» §a" + var2.getName() + " §eadlı oyuncuya §b" + var3.name + " §1v1 teklifi gönderildi! §7(60sn geçerli)");
         var1.playSound(var1.getLocation(), Sound.ENTITY_ARROW_HIT_PLAYER, 1.0F, 1.2F);
         var2.sendMessage("§6§l========================================");
         var2.sendMessage(" §e⚔ §6§l1v1 DÜELLO TEKLİFİ GELDİ! §e⚔");
         var2.sendMessage(" §fMeydan Okuyan: §a§l" + var1.getName());
         var2.sendMessage(" §fDüello Modu: §b§l" + var3.name);
         var2.sendMessage(" §a▶ Kabul etmek için: §e/duel accept " + var1.getName());
         var2.sendMessage(" §c▶ Reddetmek için: §e/duel deny " + var1.getName());
         var2.sendMessage("§6§l========================================");
         var2.playSound(var2.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1.0F, 1.0F);
         var2.sendTitle("§6§lDÜELLO TEKLİFİ!", "§a" + var1.getName() + " §7(" + var3.name + ")", 10, 50, 15);
      }
   }

   public void acceptDuel(Player var1, String var2) {
      Player var3 = Bukkit.getPlayerExact(var2);
      if (var3 != null && var3.isOnline()) {
         EdgeKitPvP.DuelInvite var4 = this.pendingInvites.get(var1.getUniqueId());
         if (var4 == null || !var4.sender.equals(var3.getUniqueId())) {
            var1.sendMessage("§c" + var2 + " adlı oyuncudan aktif bir düello davetiniz bulunmuyor!");
         } else if (System.currentTimeMillis() - var4.timestamp > 60000L) {
            var1.sendMessage("§cBu düello davetinin süresi dolmuş!");
            this.pendingInvites.remove(var1.getUniqueId());
         } else {
            this.pendingInvites.remove(var1.getUniqueId());
            this.startDuel(var3, var1, var4.mode);
         }
      } else {
         var1.sendMessage("§cBu oyuncu artık çevrimdışı!");
      }
   }

   public void denyDuel(Player var1, String var2) {
      Player var3 = Bukkit.getPlayerExact(var2);
      this.pendingInvites.remove(var1.getUniqueId());
      var1.sendMessage("§6§lEDGEMC DÜELLO §8» §cDüello davetini reddettiniz.");
      if (var3 != null && var3.isOnline()) {
         var3.sendMessage("§6§lEDGEMC DÜELLO §8» §c" + var1.getName() + " düello davetinizi reddetti.");
      }
   }

   public Location getBridgeSpawnLocation(World var1, boolean var2) {
      return var2 ? new Location(var1, -20.5, 101.0, 0.5, -90.0F, 0.0F) : new Location(var1, 20.5, 101.0, 0.5, 90.0F, 0.0F);
   }

   public void startDuel(final Player var1, final Player var2, final EdgeKitPvP.DuelMode var3) {
      HashSet var4 = new HashSet();

      for (EdgeKitPvP.ActiveDuel var6 : this.activeDuels.values()) {
         var4.add(var6.arenaId);
      }

      int var11 = 0;

      while (var4.contains(var11)) {
         var11++;
      }

      World var12 = this.getOrCreateArenaWorld(var11, var3);
      this.buildArenaInWorld(var12, var3);
      final EdgeKitPvP.ActiveDuel var7 = new EdgeKitPvP.ActiveDuel(var11, var12.getName(), var1.getUniqueId(), var2.getUniqueId(), var3);
      String var8 = "rep_" + System.currentTimeMillis() % 100000L;
      var7.recorder = new EdgeKitPvP.ReplayRecorder(var8, var3, var1, var2);
      this.activeDuels.put(var1.getUniqueId(), var7);
      this.activeDuels.put(var2.getUniqueId(), var7);

      for (List var10 : this.duelQueues.values()) {
         var10.remove(var1.getUniqueId());
         var10.remove(var2.getUniqueId());
      }

      Location var13;
      Location var14;
      if (var3 == EdgeKitPvP.DuelMode.BRIDGE) {
         var13 = this.getBridgeSpawnLocation(var12, true);
         var14 = this.getBridgeSpawnLocation(var12, false);
      } else {
         var13 = new Location(var12, -10.5, 101.0, -10.5, -45.0F, 0.0F);
         var14 = new Location(var12, 10.5, 101.0, 10.5, 135.0F, 0.0F);
      }

      var1.teleport(var13);
      var2.teleport(var14);
      this.equipKit(var1, var3, true);
      this.equipKit(var2, var3, false);
      var1.setWalkSpeed(0.2F);
      var2.setWalkSpeed(0.2F);
      Bukkit.broadcastMessage(
         "§6§lEDGEMC DÜELLO §8» §a"
            + var1.getName()
            + " §7ile §c"
            + var2.getName()
            + " §7arasında §e"
            + var3.name
            + " §7düellosu başladı! §8(İzlemek için: §e/replay§8)"
      );
      (new BukkitRunnable() {
         int count;

         {
            Objects.requireNonNull(EdgeKitPvP.this);
            this.count = 3;
         }

         public void run() {
            if (var1.isOnline() && var2.isOnline()) {
               if (this.count > 0) {
                  String var1x = this.count == 3 ? "§c" : (this.count == 2 ? "§e" : "§a");
                  var1.sendTitle(var1x + "§l" + this.count, "§e" + var3.name + " §7Hazırlan!", 0, 25, 5);
                  var2.sendTitle(var1x + "§l" + this.count, "§e" + var3.name + " §7Hazırlan!", 0, 25, 5);
                  var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 1.0F);
                  var2.playSound(var2.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 1.0F);
                  this.count--;
               } else {
                  var1.removePotionEffect(PotionEffectType.SLOWNESS);
                  var1.removePotionEffect(PotionEffectType.JUMP_BOOST);
                  var2.removePotionEffect(PotionEffectType.SLOWNESS);
                  var2.removePotionEffect(PotionEffectType.JUMP_BOOST);
                  var1.setWalkSpeed(0.2F);
                  var2.setWalkSpeed(0.2F);
                  var7.started = true;
                  var1.sendTitle("§a§lDÖVÜŞ BAŞLADI!", "§6" + var3.name, 5, 30, 10);
                  var2.sendTitle("§a§lDÖVÜŞ BAŞLADI!", "§6" + var3.name, 5, 30, 10);
                  var1.playSound(var1.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 0.7F, 1.3F);
                  var2.playSound(var2.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 0.7F, 1.3F);
                  this.cancel();
               }
            } else {
               this.cancel();
               EdgeKitPvP.this.endDuel(var1.isOnline() ? var1 : var2, var1.isOnline() ? var2.getUniqueId() : var1.getUniqueId(), var3);
            }
         }
      }).runTaskTimer(this, 0L, 20L);
   }

   public void handleBridgeGoal(EdgeKitPvP.ActiveDuel var1, boolean var2) {
      if (!var1.roundResetting) {
         var1.roundResetting = true;
         if (var2) {
            var1.p1Score++;
            this.getStats(var1.player1).goals++;
         } else {
            var1.p2Score++;
            this.getStats(var1.player2).goals++;
         }

         Player var3 = Bukkit.getPlayer(var1.player1);
         Player var4 = Bukkit.getPlayer(var1.player2);
         String var5 = "§c§l" + var1.p1Score + " §7- §9§l" + var1.p2Score;
         if (var3 != null && var3.isOnline()) {
            var3.sendTitle(var2 ? "§a§lSAYI YAPTIK! \ud83c\udfaf" : "§c§lRAKİP SAYI YAPTI!", var5, 5, 50, 15);
            var3.playSound(var3.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.2F);
         }

         if (var4 != null && var4.isOnline()) {
            var4.sendTitle(!var2 ? "§a§lSAYI YAPTIK! \ud83c\udfaf" : "§c§lRAKİP SAYI YAPTI!", var5, 5, 50, 15);
            var4.playSound(var4.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.2F);
         }

         if (var1.p1Score >= 5) {
            if (var3 != null && var3.isOnline()) {
               this.endDuel(var3, var1.player2, EdgeKitPvP.DuelMode.BRIDGE);
            }
         } else if (var1.p2Score >= 5) {
            if (var4 != null && var4.isOnline()) {
               this.endDuel(var4, var1.player1, EdgeKitPvP.DuelMode.BRIDGE);
            }
         } else {
            Bukkit.getScheduler().runTaskLater(this, () -> {
               if (var1.started) {
                  World var5x = Bukkit.getWorld(var1.worldName);
                  if (var5x != null) {
                     for (Location var7 : var1.placedBlocks) {
                        if (var7 != null && var7.getWorld().equals(var5x)) {
                           var7.getBlock().setType(Material.AIR);
                        }
                     }
                  }

                  var1.placedBlocks.clear();
                  if (var5x != null) {
                     Location var8 = this.getBridgeSpawnLocation(var5x, true);
                     Location var9 = this.getBridgeSpawnLocation(var5x, false);
                     if (var3 != null && var3.isOnline()) {
                        var3.teleport(var8);
                        var3.setVelocity(new Vector(0, 0, 0));
                        var3.setFallDistance(0.0F);
                        this.equipKit(var3, EdgeKitPvP.DuelMode.BRIDGE, true);
                        var3.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 60, 255, false, false, false));
                        var3.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 60, 200, false, false, false));
                     }

                     if (var4 != null && var4.isOnline()) {
                        var4.teleport(var9);
                        var4.setVelocity(new Vector(0, 0, 0));
                        var4.setFallDistance(0.0F);
                        this.equipKit(var4, EdgeKitPvP.DuelMode.BRIDGE, false);
                        var4.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 60, 255, false, false, false));
                        var4.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 60, 200, false, false, false));
                     }
                  }

                  (new BukkitRunnable() {
                     int c;

                     {
                        Objects.requireNonNull(EdgeKitPvP.this);
                        this.c = 3;
                     }

                     public void run() {
                        if (this.c > 0) {
                           String var1x = this.c == 3 ? "§c" : (this.c == 2 ? "§e" : "§a");
                           if (var3 != null && var3.isOnline()) {
                              var3.sendTitle(var1x + "§l" + this.c, var5, 0, 20, 5);
                           }

                           if (var4 != null && var4.isOnline()) {
                              var4.sendTitle(var1x + "§l" + this.c, var5, 0, 20, 5);
                           }

                           this.c--;
                        } else {
                           if (var3 != null && var3.isOnline()) {
                              var3.removePotionEffect(PotionEffectType.SLOWNESS);
                              var3.removePotionEffect(PotionEffectType.JUMP_BOOST);
                              var3.sendTitle("§a§lHÜCUM ET!", var5, 5, 20, 10);
                           }

                           if (var4 != null && var4.isOnline()) {
                              var4.removePotionEffect(PotionEffectType.SLOWNESS);
                              var4.removePotionEffect(PotionEffectType.JUMP_BOOST);
                              var4.sendTitle("§a§lHÜCUM ET!", var5, 5, 20, 10);
                           }

                           var1.roundResetting = false;
                           this.cancel();
                        }
                     }
                  }).runTaskTimer(this, 0L, 20L);
               }
            }, 50L);
         }
      }
   }

   public void endDuel(Player var1, UUID var2, EdgeKitPvP.DuelMode var3) {
      EdgeKitPvP.ActiveDuel var4 = this.activeDuels.remove(var1.getUniqueId());
      if (var4 != null) {
         this.activeDuels.remove(var4.player1);
         this.activeDuels.remove(var4.player2);
         this.cleanArenaEntitiesAndBlocks(var4);
      }

      EdgeKitPvP.DuelStats var5 = this.getStats(var1.getUniqueId());
      var5.coins += 100;
      var5.streak++;
      EdgeKitPvP.DuelStats var6 = this.getStats(var2);
      var6.streak = 0;
      if (var3 == EdgeKitPvP.DuelMode.CRYSTAL) {
         var5.crystalWins++;
         var6.crystalLosses++;
      } else if (var3 == EdgeKitPvP.DuelMode.MACE) {
         var5.maceWins++;
         var6.maceLosses++;
      } else if (var3 == EdgeKitPvP.DuelMode.AXE) {
         var5.axeWins++;
         var6.axeLosses++;
      } else if (var3 == EdgeKitPvP.DuelMode.BRIDGE) {
         var5.bridgeWins++;
         var6.bridgeLosses++;
      }

      OfflinePlayer var7 = Bukkit.getOfflinePlayer(var2);
      String var8 = var7.getName() != null ? var7.getName() : "Rakip";
      Bukkit.broadcastMessage(
         "§6§lEDGEMC DÜELLO §8» §a" + var1.getName() + "§7, §c" + var8 + " §7karşısındaki §e" + var3.name + " §7düellosunu kazandı! §6(+100 Coin)"
      );
      double var9 = Math.min(20.0, Math.max(0.0, var1.getHealth()));
      int var11 = var4 != null ? (var4.isPlayer1(var1.getUniqueId()) ? var4.p1Hits : var4.p2Hits) : 0;
      int var12 = var4 != null ? (var4.isPlayer1(var2) ? var4.p1Hits : var4.p2Hits) : 0;
      double var13 = var4 != null ? (var4.isPlayer1(var1.getUniqueId()) ? var4.p1Damage : var4.p2Damage) : 0.0;
      double var15 = var4 != null ? (var4.isPlayer1(var2) ? var4.p1Damage : var4.p2Damage) : 0.0;
      long var17 = var4 != null ? Math.max(1L, (System.currentTimeMillis() - var4.startTime) / 1000L) : 0L;
      String var19 = var3 == EdgeKitPvP.DuelMode.BRIDGE && var4 != null
         ? var4.p1Score + " - " + var4.p2Score
         : String.format(Locale.US, "%.1f", var9) + "❤ Can";
      String var20 = var4 != null && var4.recorder != null ? var4.recorder.replay.id : "";
      if (var4 != null && var4.recorder != null) {
         EdgeKitPvP.RecordedReplay var21 = var4.recorder.replay;
         var21.winnerName = var1.getName();
         var21.loserName = var8;
         var21.scoreOrHp = var19;
         var21.durationMs = System.currentTimeMillis() - var4.startTime;
         this.recordedReplays.add(0, var21);

         while (this.recordedReplays.size() > 20) {
            this.recordedReplays.remove(this.recordedReplays.size() - 1);
         }
      }

      this.recentMatches.add(0, new EdgeKitPvP.MatchRecord(var20, var3.name, var1.getName(), var8, var19, var17));

      while (this.recentMatches.size() > 15) {
         this.recentMatches.remove(this.recentMatches.size() - 1);
      }

      String var27 = "§8§m━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━";
      String[] var22 = new String[]{
         var27,
         "§6§l           ✦ DÜELLO SAVAŞ RAPORU ✦",
         " §f\ud83c\udfc6 Kazanan: §a" + var1.getName() + " §7(Kalan Can: §c❤ " + String.format(Locale.US, "%.1f", var9) + "/20.0§7)",
         " §f\ud83d\udc80 Kaybeden: §c" + var8,
         " §7Mod: §e" + var3.name + " §8| §7Süre: §f" + var17 + "s",
         "",
         " §f⚔ İsabet / Darbe: §a" + var1.getName() + " §e" + var11 + " §8vs §c" + var12 + " §7" + var8,
         " §f\ud83d\udca5 Verilen Hasar: §a"
            + var1.getName()
            + " §c"
            + String.format(Locale.US, "%.1f", var13)
            + "❤ §8vs §c"
            + String.format(Locale.US, "%.1f", var15)
            + "❤ §7"
            + var8,
         var27
      };

      for (String var26 : var22) {
         var1.sendMessage(var26);
         if (var7.isOnline() && var7.getPlayer() != null) {
            var7.getPlayer().sendMessage(var26);
         }
      }

      if (var4 != null) {
         for (Entry var30 : new HashMap<>(this.activeSpectators).entrySet()) {
            if ((Integer) ((java.util.Map.Entry) var30).getValue() == var4.arenaId) {
               UUID var31 = (UUID)var30.getKey();
               this.activeSpectators.remove(var31);
               Player var32 = Bukkit.getPlayer(var31);
               if (var32 != null && var32.isOnline()) {
                  var32.setGameMode(GameMode.ADVENTURE);
                  if (this.spawnLocation != null) {
                     var32.teleport(this.spawnLocation);
                  }

                  this.giveLobbyHotbar(var32);
                  var32.sendMessage("§6§lEDGEMC İZLEYİCİ §8» §eİzlediğiniz maç tamamlandı! Lobiye aktarıldınız.");
                  this.updateScoreboard(var32);
               }
            }
         }
      }

      var1.sendTitle("§a§lKAZANDIN! \ud83c\udfc6", "§e+100 EdgeCoin kazandın!", 10, 60, 20);
      var1.playSound(var1.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.0F);
      Player var29 = var7.isOnline() && var7.getPlayer() != null ? var7.getPlayer() : null;
      if (var29 != null) {
         var29.sendTitle("§c§lKAYBETTİN!", "§7Bir dahaki sefere daha iyi şanslar!", 10, 60, 20);
         var29.playSound(var29.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
         this.giveLobbyHotbar(var29);
      }

      Bukkit.getScheduler().runTaskLater(this, () -> {
         if (var1.isOnline()) {
            if (this.spawnLocation != null) {
               var1.teleport(this.spawnLocation);
            }

            this.giveLobbyHotbar(var1);
            this.updateScoreboard(var1);
         }

         if (var29 != null && var29.isOnline()) {
            if (this.spawnLocation != null) {
               var29.teleport(this.spawnLocation);
            }

            this.giveLobbyHotbar(var29);
            this.updateScoreboard(var29);
         }
      }, 30L);
   }

   public void equipKit(Player var1, EdgeKitPvP.DuelMode var2, boolean var3) {
      var1.getInventory().clear();
      var1.getInventory().setArmorContents(null);
      var1.getInventory().setItemInOffHand(null);

      for (PotionEffect var5 : var1.getActivePotionEffects()) {
         var1.removePotionEffect(var5.getType());
      }

      var1.setGameMode(GameMode.SURVIVAL);
      var1.setHealth(20.0);
      var1.setFoodLevel(20);
      var1.setMaximumNoDamageTicks(10);
      var1.setNoDamageTicks(0);

      try {
         for (Attribute var7 : Attribute.values()) {
            if (var7.name().contains("ATTACK_SPEED")) {
               AttributeInstance var8 = var1.getAttribute(var7);
               if (var8 != null) {
                  var8.setBaseValue(16.0);
               }
               break;
            }
         }
      } catch (Throwable var9) {
      }

      if (var2 == EdgeKitPvP.DuelMode.CRYSTAL) {
         this.equipCrystalKit(var1);
      } else if (var2 == EdgeKitPvP.DuelMode.MACE) {
         this.equipMaceKit(var1);
      } else if (var2 == EdgeKitPvP.DuelMode.AXE) {
         this.equipAxeKit(var1);
      } else if (var2 == EdgeKitPvP.DuelMode.BRIDGE) {
         this.equipBridgeKit(var1, var3);
      }
   }

   private void equipCrystalKit(Player var1) {
      ItemStack var2 = new ItemStack(Material.NETHERITE_HELMET);
      var2.addEnchantment(Enchantment.PROTECTION, 4);
      var2.addEnchantment(Enchantment.UNBREAKING, 3);
      var2.addEnchantment(Enchantment.RESPIRATION, 3);
      ItemStack var3 = new ItemStack(Material.NETHERITE_CHESTPLATE);
      var3.addEnchantment(Enchantment.BLAST_PROTECTION, 4);
      var3.addEnchantment(Enchantment.UNBREAKING, 3);
      ItemStack var4 = new ItemStack(Material.NETHERITE_LEGGINGS);
      var4.addEnchantment(Enchantment.BLAST_PROTECTION, 4);
      var4.addEnchantment(Enchantment.UNBREAKING, 3);
      ItemStack var5 = new ItemStack(Material.NETHERITE_BOOTS);
      var5.addEnchantment(Enchantment.PROTECTION, 4);
      var5.addEnchantment(Enchantment.FEATHER_FALLING, 4);
      var5.addEnchantment(Enchantment.UNBREAKING, 3);
      var1.getInventory().setHelmet(var2);
      var1.getInventory().setChestplate(var3);
      var1.getInventory().setLeggings(var4);
      var1.getInventory().setBoots(var5);
      ItemStack var6 = new ItemStack(Material.NETHERITE_SWORD);
      var6.addEnchantment(Enchantment.SHARPNESS, 5);
      var6.addEnchantment(Enchantment.UNBREAKING, 3);
      var1.getInventory().setItem(0, var6);
      var1.getInventory().setItem(1, new ItemStack(Material.END_CRYSTAL, 64));
      var1.getInventory().setItem(2, new ItemStack(Material.OBSIDIAN, 64));
      var1.getInventory().setItem(3, new ItemStack(Material.RESPAWN_ANCHOR, 64));
      var1.getInventory().setItem(4, new ItemStack(Material.GLOWSTONE, 64));
      var1.getInventory().setItem(5, new ItemStack(Material.ENDER_PEARL, 16));
      ItemStack var7 = new ItemStack(Material.CROSSBOW);
      var7.addEnchantment(Enchantment.QUICK_CHARGE, 3);
      var7.addEnchantment(Enchantment.UNBREAKING, 3);
      var1.getInventory().setItem(6, var7);
      ItemStack var8 = new ItemStack(Material.NETHERITE_PICKAXE);
      var8.addEnchantment(Enchantment.EFFICIENCY, 5);
      var8.addEnchantment(Enchantment.UNBREAKING, 3);
      var1.getInventory().setItem(7, var8);
      var1.getInventory().setItem(8, new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 8));
      var1.getInventory().setItemInOffHand(new ItemStack(Material.TOTEM_OF_UNDYING));

      for (int var9 = 9; var9 <= 11; var9++) {
         var1.getInventory().setItem(var9, new ItemStack(Material.TOTEM_OF_UNDYING));
      }

      var1.getInventory().setItem(12, new ItemStack(Material.GOLDEN_APPLE, 16));
      var1.getInventory().setItem(18, this.createSplashPotion("§b§lHız II (1:30)", PotionEffectType.SPEED, 1800, 1, Color.fromRGB(124, 175, 198)));
      var1.getInventory().setItem(19, this.createSplashPotion("§b§lHız II (1:30)", PotionEffectType.SPEED, 1800, 1, Color.fromRGB(124, 175, 198)));

      for (int var10 = 20; var10 <= 26; var10++) {
         var1.getInventory().setItem(var10, this.createSplashPotion("§d§lAnında Can II", PotionEffectType.INSTANT_HEALTH, 1, 1, Color.fromRGB(248, 36, 35)));
      }

      var1.getInventory().setItem(27, new ItemStack(Material.END_CRYSTAL, 64));
      var1.getInventory().setItem(28, new ItemStack(Material.END_CRYSTAL, 64));
      var1.getInventory().setItem(29, new ItemStack(Material.OBSIDIAN, 64));
      var1.getInventory().setItem(30, new ItemStack(Material.OBSIDIAN, 64));
      var1.getInventory().setItem(31, new ItemStack(Material.GLOWSTONE, 64));
      var1.getInventory().setItem(32, new ItemStack(Material.RESPAWN_ANCHOR, 64));
      var1.getInventory().setItem(33, new ItemStack(Material.ENDER_PEARL, 16));
      var1.getInventory().setItem(34, this.createSplashPotion("§d§lAnında Can II", PotionEffectType.INSTANT_HEALTH, 1, 1, Color.fromRGB(248, 36, 35)));
      var1.getInventory().setItem(35, this.createSplashPotion("§d§lAnında Can II", PotionEffectType.INSTANT_HEALTH, 1, 1, Color.fromRGB(248, 36, 35)));
   }

   private void equipMaceKit(Player var1) {
      ItemStack var2 = new ItemStack(Material.NETHERITE_HELMET);
      var2.addEnchantment(Enchantment.PROTECTION, 3);
      var2.addEnchantment(Enchantment.UNBREAKING, 3);
      ItemStack var3 = new ItemStack(Material.NETHERITE_CHESTPLATE);
      var3.addEnchantment(Enchantment.PROTECTION, 3);
      var3.addEnchantment(Enchantment.UNBREAKING, 3);
      ItemStack var4 = new ItemStack(Material.NETHERITE_LEGGINGS);
      var4.addEnchantment(Enchantment.PROTECTION, 3);
      var4.addEnchantment(Enchantment.UNBREAKING, 3);
      ItemStack var5 = new ItemStack(Material.NETHERITE_BOOTS);
      var5.addEnchantment(Enchantment.PROTECTION, 3);
      var5.addEnchantment(Enchantment.FEATHER_FALLING, 4);
      var5.addEnchantment(Enchantment.UNBREAKING, 3);
      var1.getInventory().setHelmet(var2);
      var1.getInventory().setChestplate(var3);
      var1.getInventory().setLeggings(var4);
      var1.getInventory().setBoots(var5);
      ItemStack var6 = new ItemStack(Material.MACE);

      try {
         var6.addEnchantment(Enchantment.WIND_BURST, 2);
         var6.addEnchantment(Enchantment.BREACH, 4);
         var6.addEnchantment(Enchantment.DENSITY, 5);
         var6.addEnchantment(Enchantment.UNBREAKING, 3);
      } catch (Throwable var9) {
      }

      var1.getInventory().setItem(0, var6);
      ItemStack var7 = new ItemStack(Material.NETHERITE_SWORD);
      var7.addEnchantment(Enchantment.SHARPNESS, 5);
      var7.addEnchantment(Enchantment.UNBREAKING, 3);
      var1.getInventory().setItem(1, var7);
      var1.getInventory().setItem(2, new ItemStack(Material.WIND_CHARGE, 64));
      var1.getInventory().setItem(3, new ItemStack(Material.ENDER_PEARL, 16));
      var1.getInventory().setItem(4, new ItemStack(Material.GOLDEN_APPLE, 16));
      var1.getInventory().setItem(5, new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 2));
      var1.getInventory().setItem(6, this.createSplashPotion("§b§lHız II (1:30)", PotionEffectType.SPEED, 1800, 1, Color.fromRGB(124, 175, 198)));
      var1.getInventory().setItem(7, this.createSplashPotion("§d§lAnında Can II", PotionEffectType.INSTANT_HEALTH, 1, 1, Color.fromRGB(248, 36, 35)));
      var1.getInventory().setItem(8, this.createSplashPotion("§c§lKuvvet II (1:30)", PotionEffectType.STRENGTH, 1800, 1, Color.fromRGB(147, 36, 35)));
      var1.getInventory().setItemInOffHand(new ItemStack(Material.WIND_CHARGE, 64));

      for (int var8 = 18; var8 <= 26; var8++) {
         var1.getInventory().setItem(var8, this.createSplashPotion("§d§lAnında Can II", PotionEffectType.INSTANT_HEALTH, 1, 1, Color.fromRGB(248, 36, 35)));
      }

      for (int var10 = 27; var10 <= 31; var10++) {
         var1.getInventory().setItem(var10, new ItemStack(Material.WIND_CHARGE, 64));
      }

      var1.getInventory().setItem(32, new ItemStack(Material.ENDER_PEARL, 16));
      var1.getInventory().setItem(33, this.createSplashPotion("§b§lHız II (1:30)", PotionEffectType.SPEED, 1800, 1, Color.fromRGB(124, 175, 198)));
      var1.getInventory().setItem(34, this.createSplashPotion("§c§lKuvvet II (1:30)", PotionEffectType.STRENGTH, 1800, 1, Color.fromRGB(147, 36, 35)));
      var1.getInventory().setItem(35, this.createSplashPotion("§d§lAnında Can II", PotionEffectType.INSTANT_HEALTH, 1, 1, Color.fromRGB(248, 36, 35)));
   }

   private void equipAxeKit(Player var1) {
      ItemStack var2 = new ItemStack(Material.DIAMOND_HELMET);
      var2.addEnchantment(Enchantment.PROTECTION, 3);
      var2.addEnchantment(Enchantment.UNBREAKING, 3);
      ItemStack var3 = new ItemStack(Material.DIAMOND_CHESTPLATE);
      var3.addEnchantment(Enchantment.PROTECTION, 3);
      var3.addEnchantment(Enchantment.UNBREAKING, 3);
      ItemStack var4 = new ItemStack(Material.DIAMOND_LEGGINGS);
      var4.addEnchantment(Enchantment.PROTECTION, 3);
      var4.addEnchantment(Enchantment.UNBREAKING, 3);
      ItemStack var5 = new ItemStack(Material.DIAMOND_BOOTS);
      var5.addEnchantment(Enchantment.PROTECTION, 3);
      var5.addEnchantment(Enchantment.FEATHER_FALLING, 4);
      var5.addEnchantment(Enchantment.UNBREAKING, 3);
      var1.getInventory().setHelmet(var2);
      var1.getInventory().setChestplate(var3);
      var1.getInventory().setLeggings(var4);
      var1.getInventory().setBoots(var5);
      ItemStack var6 = new ItemStack(Material.DIAMOND_AXE);
      var6.addEnchantment(Enchantment.SHARPNESS, 5);
      var6.addEnchantment(Enchantment.EFFICIENCY, 5);
      var6.addEnchantment(Enchantment.UNBREAKING, 3);
      var1.getInventory().setItem(0, var6);
      ItemStack var7 = new ItemStack(Material.DIAMOND_SWORD);
      var7.addEnchantment(Enchantment.SHARPNESS, 5);
      var7.addEnchantment(Enchantment.UNBREAKING, 3);
      var1.getInventory().setItem(1, var7);
      ItemStack var8 = new ItemStack(Material.BOW);
      var8.addEnchantment(Enchantment.POWER, 4);
      var8.addEnchantment(Enchantment.PUNCH, 1);
      var8.addEnchantment(Enchantment.UNBREAKING, 3);
      var1.getInventory().setItem(2, var8);
      var1.getInventory().setItem(3, new ItemStack(Material.GOLDEN_APPLE, 12));
      ItemStack var9 = new ItemStack(Material.CROSSBOW);
      var9.addEnchantment(Enchantment.QUICK_CHARGE, 3);
      var9.addEnchantment(Enchantment.UNBREAKING, 3);
      var1.getInventory().setItem(4, var9);
      var1.getInventory().setItem(5, new ItemStack(Material.ARROW, 64));
      var1.getInventory().setItem(6, this.createSplashPotion("§b§lHız II (1:30)", PotionEffectType.SPEED, 1800, 1, Color.fromRGB(124, 175, 198)));
      var1.getInventory().setItem(7, this.createSplashPotion("§d§lAnında Can II", PotionEffectType.INSTANT_HEALTH, 1, 1, Color.fromRGB(248, 36, 35)));
      var1.getInventory().setItem(8, this.createSplashPotion("§d§lAnında Can II", PotionEffectType.INSTANT_HEALTH, 1, 1, Color.fromRGB(248, 36, 35)));
      ItemStack var10 = new ItemStack(Material.SHIELD);
      var10.addEnchantment(Enchantment.UNBREAKING, 3);
      var1.getInventory().setItemInOffHand(var10);

      for (int var11 = 9; var11 <= 11; var11++) {
         var1.getInventory().setItem(var11, new ItemStack(Material.SHIELD));
      }

      for (int var12 = 18; var12 <= 26; var12++) {
         var1.getInventory().setItem(var12, this.createSplashPotion("§d§lAnında Can II", PotionEffectType.INSTANT_HEALTH, 1, 1, Color.fromRGB(248, 36, 35)));
      }

      var1.getInventory().setItem(33, this.createSplashPotion("§b§lHız II (1:30)", PotionEffectType.SPEED, 1800, 1, Color.fromRGB(124, 175, 198)));
      var1.getInventory().setItem(34, new ItemStack(Material.ARROW, 64));
      var1.getInventory().setItem(35, this.createSplashPotion("§d§lAnında Can II", PotionEffectType.INSTANT_HEALTH, 1, 1, Color.fromRGB(248, 36, 35)));
   }

   private void equipBridgeKit(Player var1, boolean var2) {
      Color var3 = var2 ? Color.RED : Color.BLUE;
      Material var4 = var2 ? Material.RED_TERRACOTTA : Material.BLUE_TERRACOTTA;
      ItemStack var5 = new ItemStack(Material.LEATHER_HELMET);
      LeatherArmorMeta var6 = (LeatherArmorMeta)var5.getItemMeta();
      if (var6 != null) {
         var6.setColor(var3);
         var5.setItemMeta(var6);
      }

      var5.addEnchantment(Enchantment.PROTECTION, 2);
      var5.addEnchantment(Enchantment.UNBREAKING, 3);
      ItemStack var7 = new ItemStack(Material.LEATHER_CHESTPLATE);
      LeatherArmorMeta var8 = (LeatherArmorMeta)var7.getItemMeta();
      if (var8 != null) {
         var8.setColor(var3);
         var7.setItemMeta(var8);
      }

      var7.addEnchantment(Enchantment.PROTECTION, 2);
      var7.addEnchantment(Enchantment.UNBREAKING, 3);
      ItemStack var9 = new ItemStack(Material.LEATHER_LEGGINGS);
      LeatherArmorMeta var10 = (LeatherArmorMeta)var9.getItemMeta();
      if (var10 != null) {
         var10.setColor(var3);
         var9.setItemMeta(var10);
      }

      var9.addEnchantment(Enchantment.PROTECTION, 2);
      var9.addEnchantment(Enchantment.UNBREAKING, 3);
      ItemStack var11 = new ItemStack(Material.IRON_BOOTS);
      var11.addEnchantment(Enchantment.PROTECTION, 2);
      var11.addEnchantment(Enchantment.FEATHER_FALLING, 4);
      var11.addEnchantment(Enchantment.UNBREAKING, 3);
      var1.getInventory().setHelmet(var5);
      var1.getInventory().setChestplate(var7);
      var1.getInventory().setLeggings(var9);
      var1.getInventory().setBoots(var11);
      ItemStack var12 = new ItemStack(Material.IRON_SWORD);
      var12.addEnchantment(Enchantment.SHARPNESS, 2);
      var12.addEnchantment(Enchantment.UNBREAKING, 3);
      var1.getInventory().setItem(0, var12);
      var1.getInventory().setItem(1, new ItemStack(var4, 64));
      var1.getInventory().setItem(2, new ItemStack(var4, 64));
      ItemStack var13 = new ItemStack(Material.BOW);
      var13.addEnchantment(Enchantment.POWER, 2);
      var13.addEnchantment(Enchantment.PUNCH, 1);
      var13.addEnchantment(Enchantment.UNBREAKING, 3);
      var1.getInventory().setItem(3, var13);
      var1.getInventory().setItem(4, new ItemStack(Material.ARROW, 64));
      ItemStack var14 = new ItemStack(Material.DIAMOND_PICKAXE);
      var14.addEnchantment(Enchantment.EFFICIENCY, 3);
      var14.addEnchantment(Enchantment.UNBREAKING, 3);
      var1.getInventory().setItem(5, var14);
      var1.getInventory().setItem(6, new ItemStack(Material.GOLDEN_APPLE, 8));
      var1.getInventory().setItem(7, null);
      var1.getInventory().setItem(8, null);
      var1.getInventory().setItemInOffHand(null);
      var1.getInventory().setItem(9, new ItemStack(Material.WATER_BUCKET));
      var1.getInventory().setItem(10, new ItemStack(Material.WATER_BUCKET));
      var1.getInventory().setItem(11, new ItemStack(Material.GOLDEN_APPLE, 8));
      var1.getInventory().setItem(18, this.createDrinkPotion("§b§lHız II İksiri (1:30)", PotionEffectType.SPEED, 1800, 1, Color.fromRGB(124, 175, 198)));
      var1.getInventory().setItem(19, this.createDrinkPotion("§b§lHız II İksiri (1:30)", PotionEffectType.SPEED, 1800, 1, Color.fromRGB(124, 175, 198)));
      var1.getInventory().setItem(20, this.createDrinkPotion("§a§lZıplama II İksiri (1:30)", PotionEffectType.JUMP_BOOST, 1800, 1, Color.fromRGB(34, 255, 76)));
      var1.getInventory().setItem(21, this.createDrinkPotion("§a§lZıplama II İksiri (1:30)", PotionEffectType.JUMP_BOOST, 1800, 1, Color.fromRGB(34, 255, 76)));
      var1.getInventory().setItem(27, new ItemStack(var4, 64));
      var1.getInventory().setItem(28, new ItemStack(var4, 64));
      var1.getInventory().setItem(29, new ItemStack(var4, 64));
      var1.getInventory().setItem(30, new ItemStack(var4, 64));
      var1.getInventory().setItem(31, new ItemStack(Material.ARROW, 64));
      var1.getInventory().setItem(32, new ItemStack(Material.ARROW, 64));
   }

   private ItemStack createSplashPotion(String var1, PotionEffectType var2, int var3, int var4, Color var5) {
      ItemStack var6 = new ItemStack(Material.SPLASH_POTION);
      PotionMeta var7 = (PotionMeta)var6.getItemMeta();
      if (var7 != null) {
         var7.setDisplayName(var1);
         var7.addCustomEffect(new PotionEffect(var2, var3, var4, false, true, true), true);
         if (var5 != null) {
            try {
               var7.setColor(var5);
            } catch (Throwable var9) {
            }
         }

         var6.setItemMeta(var7);
      }

      return var6;
   }

   private ItemStack createDrinkPotion(String var1, PotionEffectType var2, int var3, int var4, Color var5) {
      ItemStack var6 = new ItemStack(Material.POTION);
      PotionMeta var7 = (PotionMeta)var6.getItemMeta();
      if (var7 != null) {
         var7.setDisplayName(var1);
         var7.addCustomEffect(new PotionEffect(var2, var3, var4, false, true, true), true);
         if (var5 != null) {
            try {
               var7.setColor(var5);
            } catch (Throwable var9) {
            }
         }

         var6.setItemMeta(var7);
      }

      return var6;
   }

   private ItemStack createItem(Material var1, String var2, String... var3) {
      ItemStack var4 = new ItemStack(var1);
      ItemMeta var5 = var4.getItemMeta();
      if (var5 != null) {
         var5.setDisplayName(var2);
         var5.setLore(Arrays.asList(var3));
         var5.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ATTRIBUTES});
         var4.setItemMeta(var5);
      }

      return var4;
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (!(var1 instanceof Player var5)) {
         var1.sendMessage("Bu komut yalnızca oyuncular içindir.");
         return true;
      } else {
         String var6 = var2.getName().toLowerCase();
         if (!var6.equals("menu") && !var6.equals("edgemenu")) {
            if (!var6.equals("replay") && !var6.equals("izle") && !var6.equals("spectate") && !var6.equals("watch") && !var6.equals("replayler")) {
               if (var6.equals("pack") || var6.equals("doku") || var6.equals("texturepack") || var6.equals("faithful")) {
                  this.sendFaithfulPack(var5);
                  return true;
               } else if (var6.equals("spawn")) {
                  if (this.isInDuel(var5)) {
                     var5.sendMessage("§cDüello sırasında spawn komutunu kullanamazsın!");
                     return true;
                  } else if (this.activeReplaySessions.containsKey(var5.getUniqueId())) {
                     this.activeReplaySessions.get(var5.getUniqueId()).stop(true);
                     return true;
                  } else {
                     if (this.isSpectating(var5)) {
                        this.activeSpectators.remove(var5.getUniqueId());
                        var5.setGameMode(GameMode.ADVENTURE);
                     }

                     if (this.spawnLocation != null) {
                        var5.teleport(this.spawnLocation);
                     }

                     this.giveLobbyHotbar(var5);
                     this.updateScoreboard(var5);
                     var5.sendMessage("§6§lEDGEMC §8» §ePvP başlangıç alanına ışınlandınız.");
                     return true;
                  }
               } else if (!var6.equals("lobi") && !var6.equals("hub")) {
                  if (!var6.equals("smp") && !var6.equals("edgesmp")) {
                     if (!var6.equals("duel") && !var6.equals("duello") && !var6.equals("1v1")) {
                        if (var6.equals("stats")) {
                           EdgeKitPvP.DuelStats var16 = this.getStats(var5.getUniqueId());
                           EdgeKitPvP.BridgeRank var20 = this.getRank(var5.getUniqueId());
                           double var23 = var16.getTotalLosses() == 0 ? var16.kills : (double)var16.kills / Math.max(1, var16.getTotalLosses());
                           double var26 = var16.getTotalWins() + var16.getTotalLosses() == 0
                              ? 0.0
                              : (double)var16.getTotalWins() / (var16.getTotalWins() + var16.getTotalLosses()) * 100.0;
                           var5.sendMessage("§6§l========================================");
                           var5.sendMessage(" §e\ud83d\udcca " + var5.getName() + " §7(Rütbe: " + var20.title + "§7)");
                           var5.sendMessage(" §e⚽ Köprü Golü: §a" + var16.goals + " Gol");
                           var5.sendMessage(" §c⚔ Toplam Öldürme: §a" + var16.kills + " Kill §7(K/D: §b" + String.format(Locale.US, "%.2f", var23) + "§7)");
                           var5.sendMessage(
                              " §f\ud83c\udfc6 Toplam Galibiyet: §a"
                                 + var16.getTotalWins()
                                 + " Win §7(Kazanma: §a%"
                                 + String.format(Locale.US, "%.1f", var26)
                                 + "§7)"
                           );
                           var5.sendMessage(" §d\ud83d\udd2e Crystal PvP: §a" + var16.crystalWins + " G §7/ §c" + var16.crystalLosses + " M");
                           var5.sendMessage(" §b\ud83d\udd28 Mace PvP: §a" + var16.maceWins + " G §7/ §c" + var16.maceLosses + " M");
                           var5.sendMessage(" §6\ud83e\ude93 Axe PvP: §a" + var16.axeWins + " G §7/ §c" + var16.axeLosses + " M");
                           var5.sendMessage(" §e\ud83c\udf09 Bridge PvP: §a" + var16.bridgeWins + " G §7/ §c" + var16.bridgeLosses + " M");
                           var5.sendMessage(" §fEdgeCoin: §6" + var16.coins + " ⛃ §7(Seri: §e" + var16.streak + "\ud83d\udd25§7)");
                           var5.sendMessage("§6§l========================================");
                           return true;
                        } else if (var6.equals("party") || var6.equals("p") || var6.equals("parti")) {
                           this.handlePartyCommand(var5, var4);
                           return true;
                        } else if (!var6.equals("leave") && !var6.equals("l") && !var6.equals("ayril") && !var6.equals("cik")) {
                           return false;
                        } else {
                           this.handlePlayerLeave(var5);
                           return true;
                        }
                     } else if (var4.length == 0) {
                        this.openDuelMainMenu(var5);
                        return true;
                     } else if (!var4[0].equalsIgnoreCase("accept") && !var4[0].equalsIgnoreCase("kabul")) {
                        if (!var4[0].equalsIgnoreCase("deny") && !var4[0].equalsIgnoreCase("reddet")) {
                           if (!var4[0].equalsIgnoreCase("queue") && !var4[0].equalsIgnoreCase("sira")) {
                              Player var15 = Bukkit.getPlayerExact(var4[0]);
                              if (var15 == null) {
                                 var5.sendMessage("§c" + var4[0] + " adlı oyuncu bulunamadı veya çevrimdışı!");
                                 return true;
                              } else {
                                 if (var4.length >= 2) {
                                    String var19 = var4[1].toLowerCase();
                                    EdgeKitPvP.DuelMode var22 = EdgeKitPvP.DuelMode.CRYSTAL;
                                    if (var19.contains("mace") || var19.contains("gurz") || var19.contains("gürz")) {
                                       var22 = EdgeKitPvP.DuelMode.MACE;
                                    } else if (var19.contains("axe") || var19.contains("balta")) {
                                       var22 = EdgeKitPvP.DuelMode.AXE;
                                    } else if (var19.contains("bridge") || var19.contains("kopru") || var19.contains("köprü")) {
                                       var22 = EdgeKitPvP.DuelMode.BRIDGE;
                                    }

                                    this.sendDuelRequest(var5, var15, var22);
                                 } else {
                                    this.openDuelModeSelectionForTarget(var5, var15);
                                 }

                                 return true;
                              }
                           } else if (var4.length < 2) {
                              this.openDuelMainMenu(var5);
                              return true;
                           } else {
                              String var14 = var4[1].toLowerCase();
                              EdgeKitPvP.DuelMode var18 = EdgeKitPvP.DuelMode.CRYSTAL;
                              if (var14.contains("mace") || var14.contains("gurz") || var14.contains("gürz")) {
                                 var18 = EdgeKitPvP.DuelMode.MACE;
                              } else if (var14.contains("axe") || var14.contains("balta")) {
                                 var18 = EdgeKitPvP.DuelMode.AXE;
                              } else if (var14.contains("bridge") || var14.contains("kopru") || var14.contains("köprü")) {
                                 var18 = EdgeKitPvP.DuelMode.BRIDGE;
                              }

                              this.handleJoinQueue(var5, var18);
                              return true;
                           }
                        } else if (var4.length < 2) {
                           var5.sendMessage("§cKullanım: /duel deny <oyuncu>");
                           return true;
                        } else {
                           this.denyDuel(var5, var4[1]);
                           return true;
                        }
                     } else if (var4.length < 2) {
                        var5.sendMessage("§cKullanım: /duel accept <oyuncu>");
                        return true;
                     } else {
                        this.acceptDuel(var5, var4[1]);
                        return true;
                     }
                  } else if (this.isInDuel(var5)) {
                     var5.sendMessage("§cDüello sırasında sunucu değiştiremezsin!");
                     return true;
                  } else {
                     if (this.activeReplaySessions.containsKey(var5.getUniqueId())) {
                        this.activeReplaySessions.get(var5.getUniqueId()).stop(false);
                     }

                     if (this.isSpectating(var5)) {
                        this.activeSpectators.remove(var5.getUniqueId());
                        var5.setGameMode(GameMode.ADVENTURE);
                     }

                     this.sendToServer(var5, "smp");
                     return true;
                  }
               } else if (this.isInDuel(var5)) {
                  var5.sendMessage("§cDüello sırasında lobiye dönemezsin!");
                  return true;
               } else {
                  if (this.activeReplaySessions.containsKey(var5.getUniqueId())) {
                     this.activeReplaySessions.get(var5.getUniqueId()).stop(false);
                  }

                  if (this.isSpectating(var5)) {
                     this.activeSpectators.remove(var5.getUniqueId());
                     var5.setGameMode(GameMode.ADVENTURE);
                  }

                  this.sendToServer(var5, "lobby");
                  return true;
               }
            } else if (this.isInDuel(var5)) {
               var5.sendMessage("§cDüello oynarken başka maçları izleyemezsiniz!");
               return true;
            } else if (var4.length <= 0) {
               HashSet var13 = new HashSet<>(this.activeDuels.values());
               if (var13.size() == 1) {
                  EdgeKitPvP.ActiveDuel var17 = (EdgeKitPvP.ActiveDuel)var13.iterator().next();
                  this.spectateDuel(var5, var17);
                  return true;
               } else {
                  this.openReplayMenu(var5);
                  return true;
               }
            } else {
               String var7 = var4[0].toLowerCase();
               if (!var7.equals("durdur") && !var7.equals("cik") && !var7.equals("stop") && !var7.equals("exit") && !var7.equals("ayril")) {
                  String var8 = var4[0];
                  if (var7.equals("izle") && var4.length > 1) {
                     var8 = var4[1];
                  }

                  for (EdgeKitPvP.RecordedReplay var10 : this.recordedReplays) {
                     if (var10.id.equalsIgnoreCase(var8)) {
                        this.startReplayPlayback(var5, var10);
                        return true;
                     }
                  }

                  Player var21 = Bukkit.getPlayerExact(var8);
                  if (var21 != null && var21.isOnline()) {
                     EdgeKitPvP.ActiveDuel var24 = this.activeDuels.get(var21.getUniqueId());
                     if (var24 != null) {
                        this.spectateDuel(var5, var24);
                        return true;
                     }
                  }

                  for (EdgeKitPvP.RecordedReplay var11 : this.recordedReplays) {
                     if (var11.p1Name.equalsIgnoreCase(var8) || var11.p2Name.equalsIgnoreCase(var8)) {
                        this.startReplayPlayback(var5, var11);
                        return true;
                     }
                  }

                  var5.sendMessage("§cBelirtilen oyuncu veya replay (" + var8 + ") bulunamadı!");
                  return true;
               } else if (this.activeReplaySessions.containsKey(var5.getUniqueId())) {
                  this.activeReplaySessions.get(var5.getUniqueId()).stop(true);
                  var5.sendMessage("§6§lREPLAY §8» §eReplay durduruldu, lobiye dönüldü.");
                  return true;
               } else if (this.isSpectating(var5)) {
                  this.activeSpectators.remove(var5.getUniqueId());
                  var5.setGameMode(GameMode.ADVENTURE);
                  if (this.spawnLocation != null) {
                     var5.teleport(this.spawnLocation);
                  }

                  this.giveLobbyHotbar(var5);
                  this.updateScoreboard(var5);
                  var5.sendMessage("§6§lİZLEYİCİ §8» §eİzleme modundan çıkıldı.");
                  return true;
               } else {
                  var5.sendMessage("§cŞu anda aktif bir izleme veya replay oturumunda değilsiniz.");
                  return true;
               }
            }
         } else if (this.isInDuel(var5)) {
            var5.sendMessage("§cDüello sırasında ana menüyü açamazsın!");
            return true;
         } else if (this.isSpectating(var5)) {
            var5.sendMessage("§eİzleme modundan çıkıp lobi menüsüne dönmek için: §b/lobi");
            return true;
         } else {
            this.openEdgeMenu(var5);
            return true;
         }
      }
   }

   @EventHandler
   public void onInventoryClick(InventoryClickEvent var1) {
      if (var1.getWhoClicked() instanceof Player) {
         Player var2 = (Player)var1.getWhoClicked();
         String var3 = var1.getView().getTitle();
         if (var3.contains("EdgePVP » Ana Menü & Profil")) {
            var1.setCancelled(true);
            ItemStack var4 = var1.getCurrentItem();
            if (var4 == null || !var4.hasItemMeta() || !var4.getItemMeta().hasDisplayName()) {
               return;
            }

            String var5 = var4.getItemMeta().getDisplayName();
            Material var6 = var4.getType();
            String var7 = var5.toUpperCase();
            if (var6 == Material.END_CRYSTAL || var7.contains("CRYSTAL")) {
               this.handleJoinQueue(var2, EdgeKitPvP.DuelMode.CRYSTAL);
            } else if (var6 == Material.MACE || var7.contains("MACE") || var7.contains("GÜRZ") || var7.contains("GURZ")) {
               this.handleJoinQueue(var2, EdgeKitPvP.DuelMode.MACE);
            } else if (var6 == Material.DIAMOND_AXE
               || var6 == Material.NETHERITE_AXE
               || var7.contains("AXE")
               || var7.contains("BALTA")
               || var7.contains("SWORD")) {
               this.handleJoinQueue(var2, EdgeKitPvP.DuelMode.AXE);
            } else if (var6 == Material.RED_TERRACOTTA
               || var6 == Material.BLUE_TERRACOTTA
               || var7.contains("BRIDGE")
               || var7.contains("KÖPRÜ")
               || var7.contains("KOPRU")) {
               this.handleJoinQueue(var2, EdgeKitPvP.DuelMode.BRIDGE);
            } else if (var7.contains("CANLI MAÇLAR") || var7.contains("REPLAY")) {
               this.openReplayMenu(var2);
            } else if (var7.contains("FAITHFUL") || var7.contains("PVP PAKETİ") || var7.contains("PVP PAKETI")) {
               var2.closeInventory();
               this.sendFaithfulPack(var2);
            } else if (var7.contains("EDGESMP") || var7.contains("SMP")) {
               this.sendToServer(var2, "smp");
            } else if (var7.contains("ANA HUB") || var7.contains("LOBİYE DÖN") || var7.contains("LOBIYE DON")) {
               this.sendToServer(var2, "lobby");
            }
         } else if (var3.contains("EdgePVP » Canlı Maçlar & Replay")) {
            var1.setCancelled(true);
            ItemStack var13 = var1.getCurrentItem();
            if (var13 == null || !var13.hasItemMeta() || !var13.getItemMeta().hasDisplayName()) {
               return;
            }

            String var19 = var13.getItemMeta().getDisplayName();
            if (var19.contains("Geri Dön")) {
               this.openEdgeMenu(var2);
               return;
            }

            if (var19.contains("vs") && !var19.contains("Kazandı")) {
               String var25 = ChatColor.stripColor(var19);

               for (EdgeKitPvP.ActiveDuel var36 : new HashSet<>(this.activeDuels.values())) {
                  Player var9 = Bukkit.getPlayer(var36.player1);
                  Player var10 = Bukkit.getPlayer(var36.player2);
                  String var11 = var9 != null ? var9.getName() : "";
                  String var12 = var10 != null ? var10.getName() : "";
                  if (!var11.isEmpty() && var25.contains(var11) || !var12.isEmpty() && var25.contains(var12)) {
                     this.spectateDuel(var2, var36);
                     return;
                  }
               }

               var2.sendMessage("§cBu maç az önce sona erdi veya bulunamadı!");
               this.openReplayMenu(var2);
               return;
            }

            if (var13.getType() == Material.PAPER && var19.contains("Kazandı")) {
               String var24 = ChatColor.stripColor(var19);

               for (EdgeKitPvP.MatchRecord var8 : this.recentMatches) {
                  if (var24.contains(var8.winnerName) && var24.contains(var8.loserName)) {
                     this.openMatchDetailsMenu(var2, var8);
                     return;
                  }
               }
            }
         } else if (var3.contains("Maç İnceleme & Detaylar")) {
            var1.setCancelled(true);
            ItemStack var14 = var1.getCurrentItem();
            if (var14 != null && var14.hasItemMeta() && var14.getItemMeta().hasDisplayName()) {
               String var20 = var14.getItemMeta().getDisplayName();
               if (var20.contains("Geri Dön")) {
                  this.openReplayMenu(var2);
               } else if (var20.contains("Replay") || var20.contains("Maç Özeti")) {
                  List var26 = var14.getItemMeta().getLore();
                  String var32 = "";
                  if (var26 != null) {
                     for (String var41 : (Iterable<String>) (Iterable<?>) (var26)) {
                        if (var41.contains("ID: ")) {
                           var32 = ChatColor.stripColor(var41).replace("ID: ", "").trim();
                           break;
                        }
                     }
                  }

                  EdgeKitPvP.RecordedReplay var38 = null;
                  if (!var32.isEmpty()) {
                     for (EdgeKitPvP.RecordedReplay var45 : this.recordedReplays) {
                        if (var45.id.equals(var32)) {
                           var38 = var45;
                           break;
                        }
                     }
                  }

                  if (var38 == null && !this.recordedReplays.isEmpty()) {
                     var38 = this.recordedReplays.get(0);
                  }

                  if (var38 != null) {
                     var2.closeInventory();
                     this.startReplayPlayback(var2, var38);
                  } else {
                     var2.sendMessage("§cBu maça ait replay kaydı bulunamadı!");
                  }
               }
            }
         } else if (var3.contains("EdgePVP » 1v1 Düello Arenası")) {
            var1.setCancelled(true);
            ItemStack var15 = var1.getCurrentItem();
            if (var15 == null || !var15.hasItemMeta() || !var15.getItemMeta().hasDisplayName()) {
               return;
            }

            String var21 = var15.getItemMeta().getDisplayName();
            Material var27 = var15.getType();
            String var33 = var21.toUpperCase();
            if (var27 == Material.END_CRYSTAL || var33.contains("CRYSTAL")) {
               this.handleJoinQueue(var2, EdgeKitPvP.DuelMode.CRYSTAL);
            } else if (var27 == Material.MACE || var33.contains("MACE") || var33.contains("GÜRZ") || var33.contains("GURZ")) {
               this.handleJoinQueue(var2, EdgeKitPvP.DuelMode.MACE);
            } else if (var27 == Material.DIAMOND_AXE
               || var27 == Material.NETHERITE_AXE
               || var33.contains("AXE")
               || var33.contains("BALTA")
               || var33.contains("SWORD")) {
               this.handleJoinQueue(var2, EdgeKitPvP.DuelMode.AXE);
            } else if (var27 == Material.RED_TERRACOTTA
               || var27 == Material.BLUE_TERRACOTTA
               || var33.contains("BRIDGE")
               || var33.contains("KÖPRÜ")
               || var33.contains("KOPRU")) {
               this.handleJoinQueue(var2, EdgeKitPvP.DuelMode.BRIDGE);
            } else if (var33.contains("MEYDAN OKU") || var33.contains("BİR OYUNCUYA")) {
               this.openDuelPlayersMenu(var2);
            } else if (var33.contains("AYRIL") || var33.contains("SIRALARDAN")) {
               for (List var43 : this.duelQueues.values()) {
                  var43.remove(var2.getUniqueId());
               }

               var2.sendMessage("§c§lEDGEMC DÜELLO §8» §eTüm sıralardan ayrıldınız.");
               this.openDuelMainMenu(var2);
            }
         } else if (var3.contains("Düello » Rakip Oyuncu Seç")) {
            var1.setCancelled(true);
            ItemStack var16 = var1.getCurrentItem();
            if (var16 == null || !var16.hasItemMeta() || !var16.getItemMeta().hasDisplayName()) {
               return;
            }

            String var22 = var16.getItemMeta().getDisplayName();
            if (var22.contains("Geri Dön")) {
               this.openDuelMainMenu(var2);
               return;
            }

            if (var22.startsWith("§e§l")) {
               String var28 = ChatColor.stripColor(var22);
               Player var34 = Bukkit.getPlayerExact(var28);
               if (var34 != null) {
                  this.openDuelModeSelectionForTarget(var2, var34);
               }
            }
         } else if (var3.contains("Düello Modu Seç »")) {
            var1.setCancelled(true);
            ItemStack var17 = var1.getCurrentItem();
            if (var17 == null || !var17.hasItemMeta()) {
               return;
            }

            UUID var23 = this.targetSelectionMap.remove(var2.getUniqueId());
            if (var23 == null) {
               var2.closeInventory();
               return;
            }

            Player var29 = Bukkit.getPlayer(var23);
            if (var29 == null || !var29.isOnline()) {
               var2.sendMessage("§cSeçilen oyuncu artık çevrimdışı!");
               var2.closeInventory();
               return;
            }

            Material var35 = var17.getType();
            String var40 = var17.hasItemMeta() && var17.getItemMeta().hasDisplayName() ? var17.getItemMeta().getDisplayName().toUpperCase() : "";
            EdgeKitPvP.DuelMode var44 = EdgeKitPvP.DuelMode.CRYSTAL;
            if (var35 == Material.MACE || var40.contains("MACE") || var40.contains("GÜRZ") || var40.contains("GURZ")) {
               var44 = EdgeKitPvP.DuelMode.MACE;
            } else if (var35 == Material.DIAMOND_AXE
               || var35 == Material.NETHERITE_AXE
               || var40.contains("AXE")
               || var40.contains("BALTA")
               || var40.contains("SWORD")) {
               var44 = EdgeKitPvP.DuelMode.AXE;
            } else if (var35 == Material.RED_TERRACOTTA
               || var35 == Material.BLUE_TERRACOTTA
               || var40.contains("BRIDGE")
               || var40.contains("KÖPRÜ")
               || var40.contains("KOPRU")) {
               var44 = EdgeKitPvP.DuelMode.BRIDGE;
            } else if (var35 == Material.END_CRYSTAL || var40.contains("CRYSTAL") || var40.contains("KRİSTAL")) {
               var44 = EdgeKitPvP.DuelMode.CRYSTAL;
            }

            var2.closeInventory();
            this.sendDuelRequest(var2, var29, var44);
         } else if (!this.isInDuel(var2)) {
            var1.setCancelled(true);
            ItemStack var18 = var1.getCurrentItem();
            if (var18 != null && var18.getType() != Material.AIR && this.handleHotbarItemClick(var2, var18)) {
               var2.closeInventory();
            }
         }
      }
   }

   public boolean handleHotbarItemClick(Player var1, ItemStack var2) {
      if (var2 != null && var2.getType() != Material.AIR) {
         Material var3 = var2.getType();
         String var4 = var2.hasItemMeta() && var2.getItemMeta().hasDisplayName() ? var2.getItemMeta().getDisplayName() : "";
         if (var3 == Material.NETHER_STAR || var4.contains("EdgeMenu") || var4.contains("Menü")) {
            this.openEdgeMenu(var1);
            return true;
         } else if (var3 == Material.DIAMOND_SWORD || var4.contains("1v1 Düello") || var4.contains("Düello Menüsü")) {
            this.openDuelMainMenu(var1);
            return true;
         } else if (var3 == Material.PLAYER_HEAD || var4.contains("Meydan Oku") || var4.contains("Oyuncuya")) {
            this.openDuelPlayersMenu(var1);
            return true;
         } else if (var3 == Material.ENDER_EYE || var4.contains("Canlı Maçlar") || var4.contains("Replay")) {
            this.openReplayMenu(var1);
            return true;
         } else if (var3 == Material.END_CRYSTAL || var4.contains("Crystal PvP")) {
            this.handleJoinQueue(var1, EdgeKitPvP.DuelMode.CRYSTAL);
            return true;
         } else if (var3 == Material.MACE || var4.contains("Mace PvP")) {
            this.handleJoinQueue(var1, EdgeKitPvP.DuelMode.MACE);
            return true;
         } else if (var3 == Material.DIAMOND_AXE || var4.contains("Axe PvP") || var4.contains("Axe & Sword")) {
            this.handleJoinQueue(var1, EdgeKitPvP.DuelMode.AXE);
            return true;
         } else if (var3 == Material.RED_TERRACOTTA || var3 == Material.BLUE_TERRACOTTA || var4.contains("Bridge PvP")) {
            this.handleJoinQueue(var1, EdgeKitPvP.DuelMode.BRIDGE);
            return true;
         } else if (var3 == Material.OAK_SAPLING || var4.contains("EdgeSMP") || var4.contains("Survival")) {
            this.sendToServer(var1, "smp");
            return true;
         } else if (!var4.contains("Ana Lobi") && !var4.contains("Lobi")) {
            return false;
         } else {
            this.sendToServer(var1, "lobby");
            return true;
         }
      } else {
         return false;
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onPlayerInteract(PlayerInteractEvent var1) {
      Player var2 = var1.getPlayer();
      if (!this.isInDuel(var2)) {
         if (this.activeReplaySessions.containsKey(var2.getUniqueId())) {
            var1.setCancelled(true);
            EdgeKitPvP.ReplayPlaybackSession var6 = this.activeReplaySessions.get(var2.getUniqueId());
            ItemStack var4 = var1.getItem() != null ? var1.getItem() : var2.getInventory().getItemInMainHand();
            if (var4 != null && var4.hasItemMeta() && var4.getItemMeta().hasDisplayName()) {
               String var5 = var4.getItemMeta().getDisplayName();
               if (var5.contains("Duraklat") || var5.contains("Oynat")) {
                  var6.paused = !var6.paused;
                  var2.sendMessage("§6§lREPLAY §8» " + (var6.paused ? "§e⏸ Replay duraklatıldı." : "§a▶ Replay devam ettiriliyor."));
                  var2.playSound(var2.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.2F);
               } else if (var5.contains("Hız")) {
                  var6.speed = var6.speed == 1.0 ? 1.5 : (var6.speed == 1.5 ? 2.0 : (var6.speed == 2.0 ? 0.5 : 1.0));
                  var2.sendMessage("§6§lREPLAY §8» §fOynatma hızı: §a" + var6.speed + "x");
                  var2.playSound(var2.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.4F);
               } else if (var5.contains("Geri Sar")) {
                  var6.currentFrameIndex = Math.max(0, var6.currentFrameIndex - 50);
                  var2.sendMessage("§6§lREPLAY §8» §c⏪ 5 saniye geri sarıldı.");
                  var2.playSound(var2.getLocation(), Sound.ITEM_ARMOR_EQUIP_GENERIC, 1.0F, 1.0F);
               } else if (var5.contains("İleri Sar")) {
                  var6.currentFrameIndex = Math.min(var6.replay.frames.size() - 1, var6.currentFrameIndex + 50);
                  var2.sendMessage("§6§lREPLAY §8» §a⏩ 5 saniye ileri sarıldı.");
                  var2.playSound(var2.getLocation(), Sound.ITEM_ARMOR_EQUIP_GENERIC, 1.0F, 1.5F);
               } else if (var5.contains("Replay'den Çık") || var5.contains("Lobiye")) {
                  var6.stop(true);
                  var2.sendMessage("§6§lREPLAY §8» §eReplay sonlandırıldı, lobiye dönüldü.");
               }
            }
         } else {
            ItemStack var3 = var1.getItem() != null ? var1.getItem() : var2.getInventory().getItemInMainHand();
            if (var3 != null && var3.getType() != Material.AIR && this.handleHotbarItemClick(var2, var3)) {
               var1.setCancelled(true);
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onPlayerInteractEntity(PlayerInteractEntityEvent var1) {
      Player var2 = var1.getPlayer();
      if (!this.isInDuel(var2)) {
         ItemStack var3 = var2.getInventory().getItemInMainHand();
         if (var3 != null && var3.getType() != Material.AIR && this.handleHotbarItemClick(var2, var3)) {
            var1.setCancelled(true);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onPlayerInteractAtEntity(PlayerInteractAtEntityEvent var1) {
      Player var2 = var1.getPlayer();
      if (!this.isInDuel(var2)) {
         ItemStack var3 = var2.getInventory().getItemInMainHand();
         if (var3 != null && var3.getType() != Material.AIR && this.handleHotbarItemClick(var2, var3)) {
            var1.setCancelled(true);
         }
      }
   }

   @EventHandler
   public void onPlayerDropItem(PlayerDropItemEvent var1) {
      Player var2 = var1.getPlayer();
      if (!this.isInDuel(var2)) {
         var1.setCancelled(true);
      }
   }

   @EventHandler
   public void onPlayerSwapHand(PlayerSwapHandItemsEvent var1) {
      Player var2 = var1.getPlayer();
      if (!this.isInDuel(var2)) {
         var1.setCancelled(true);
      }
   }

   @EventHandler
   public void onPlayerMove(PlayerMoveEvent var1) {
      Player var2 = var1.getPlayer();
      Location var3 = var1.getTo();
      if (var3 != null) {
         if (!this.isInDuel(var2)) {
            if (!this.isSpectating(var2) && var3.getY() < 145.0 && this.spawnLocation != null) {
               var2.teleport(this.spawnLocation);
               var2.setVelocity(new Vector(0, 0, 0));
               var2.setFallDistance(0.0F);
               var2.playSound(var2.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 0.8F, 1.2F);
            }
         } else {
            EdgeKitPvP.ActiveDuel var4 = this.activeDuels.get(var2.getUniqueId());
            if (var4 != null) {
               if ((!var4.started || var4.roundResetting)
                  && (var1.getFrom().getX() != var3.getX() || var1.getFrom().getZ() != var3.getZ() || var3.getY() > var1.getFrom().getY())) {
                  Location var12 = var1.getFrom().clone();
                  var12.setPitch(var3.getPitch());
                  var12.setYaw(var3.getYaw());
                  var1.setTo(var12);
                  return;
               }

               if (var4.mode == EdgeKitPvP.DuelMode.BRIDGE) {
                  World var5 = Bukkit.getWorld(var4.worldName);
                  if (var5 == null || !var3.getWorld().equals(var5)) {
                     return;
                  }

                  byte var6 = 0;
                  byte var7 = 0;
                  boolean var8 = var4.isPlayer1(var2.getUniqueId());
                  if (var4.started && !var4.roundResetting) {
                     if (var8) {
                        double var9 = Math.hypot(var3.getX() - (var6 + 23.0), var3.getZ() - var7);
                        if (var9 <= 2.2 && var3.getY() <= 98.0) {
                           this.handleBridgeGoal(var4, true);
                           return;
                        }
                     } else {
                        double var16 = Math.hypot(var3.getX() - (var6 - 23.0), var3.getZ() - var7);
                        if (var16 <= 2.2 && var3.getY() <= 98.0) {
                           this.handleBridgeGoal(var4, false);
                           return;
                        }
                     }
                  }

                  if (var3.getY() < 85.0) {
                     UUID var17 = var8 ? var4.lastDamagerOfP1 : var4.lastDamagerOfP2;
                     if (var17 != null) {
                        Player var10 = Bukkit.getPlayer(var17);
                        if (var10 != null && var10.isOnline()) {
                           this.getStats(var10.getUniqueId()).kills++;
                           var10.sendMessage("§e§lBRIDGE §8» §a" + var2.getName() + " §7boşluğa düştü! §6(+1 Kill)");
                           var10.playSound(var10.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.8F, 1.5F);
                           this.updateScoreboard(var10);
                        }

                        if (var8) {
                           var4.lastDamagerOfP1 = null;
                        } else {
                           var4.lastDamagerOfP2 = null;
                        }
                     }

                     Location var18 = this.getBridgeSpawnLocation(var5, var8);
                     var2.teleport(var18);
                     var2.setVelocity(new Vector(0, 0, 0));
                     var2.setFallDistance(0.0F);
                     var2.setHealth(20.0);
                     var2.playSound(var2.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 0.8F, 1.2F);
                     var2.sendMessage("§e§lBRIDGE §8» §cBoşluğa düştünüz, üssünüzde yeniden doğdunuz!");
                  }
               } else if (var3.getY() < 88.0) {
                  UUID var11 = var4.getOpponent(var2.getUniqueId());
                  Player var13 = Bukkit.getPlayer(var11);

                  for (PotionEffect var15 : var2.getActivePotionEffects()) {
                     var2.removePotionEffect(var15.getType());
                  }

                  var2.setWalkSpeed(0.2F);
                  var2.setFlySpeed(0.1F);
                  var2.setVelocity(new Vector(0, 0, 0));
                  var2.setFallDistance(0.0F);
                  if (var13 != null && var13.isOnline()) {
                     var13.sendMessage("§6§lEDGEMC DÜELLO §8» §a" + var2.getName() + " §7boşluğa düştü!");
                     this.endDuel(var13, var2.getUniqueId(), var4.mode);
                  } else {
                     if (this.spawnLocation != null) {
                        var2.teleport(this.spawnLocation);
                     }

                     this.giveLobbyHotbar(var2);
                     this.activeDuels.remove(var2.getUniqueId());
                     this.activeDuels.remove(var11);
                     this.cleanArenaEntitiesAndBlocks(var4);
                  }
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onEntityDamage(EntityDamageEvent var1) {
      if (var1.getEntity() instanceof Player) {
         Player var2 = (Player)var1.getEntity();
         if (this.isInDuel(var2)) {
            EdgeKitPvP.ActiveDuel var3 = this.activeDuels.get(var2.getUniqueId());
            if (var3 != null) {
               if (!var3.started || var3.roundResetting) {
                  var1.setCancelled(true);
                  return;
               }

               double var4 = var2.getHealth() - var1.getFinalDamage();
               if (var4 <= 0.0) {
                  if (var3.mode == EdgeKitPvP.DuelMode.BRIDGE) {
                     var1.setCancelled(true);
                     var2.setHealth(20.0);
                     var2.setFallDistance(0.0F);
                     var2.setVelocity(new Vector(0, 0, 0));
                     boolean var11 = var3.isPlayer1(var2.getUniqueId());
                     UUID var12 = var11 ? var3.lastDamagerOfP1 : var3.lastDamagerOfP2;
                     if (var12 != null) {
                        Player var13 = Bukkit.getPlayer(var12);
                        if (var13 != null && var13.isOnline()) {
                           this.getStats(var13.getUniqueId()).kills++;
                           var13.sendMessage("§e§lBRIDGE §8» §a" + var2.getName() + " §7öldürüldü! §6(+1 Kill)");
                           var13.playSound(var13.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.8F, 1.5F);
                           this.updateScoreboard(var13);
                        }

                        if (var11) {
                           var3.lastDamagerOfP1 = null;
                        } else {
                           var3.lastDamagerOfP2 = null;
                        }
                     }

                     World var14 = Bukkit.getWorld(var3.worldName);
                     if (var14 != null) {
                        Location var15 = this.getBridgeSpawnLocation(var14, var11);
                        var2.teleport(var15);
                        this.equipKit(var2, EdgeKitPvP.DuelMode.BRIDGE, var11);
                     }

                     return;
                  }

                  ItemStack var6 = var2.getInventory().getItemInMainHand();
                  ItemStack var7 = var2.getInventory().getItemInOffHand();
                  boolean var8 = var6 != null && var6.getType() == Material.TOTEM_OF_UNDYING || var7 != null && var7.getType() == Material.TOTEM_OF_UNDYING;
                  if (!var8) {
                     UUID var9 = var3.getOpponent(var2.getUniqueId());
                     Player var10 = Bukkit.getPlayer(var9);
                     if (var10 != null && var10.isOnline()) {
                        var1.setCancelled(true);
                        var2.setHealth(20.0);
                        var2.getInventory().clear();
                        var2.getInventory().setArmorContents(null);
                        var2.getInventory().setItemInOffHand(null);
                        this.getStats(var10.getUniqueId()).kills++;
                        this.endDuel(var10, var2.getUniqueId(), var3.mode);
                        return;
                     }
                  }
               }
            }
         } else if (this.isInSafeZone(var2.getLocation())) {
            var1.setCancelled(true);
            if (var1.getCause() == DamageCause.VOID && this.spawnLocation != null) {
               var2.teleport(this.spawnLocation);
               var2.setFallDistance(0.0F);
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.LOW
   )
   public void onEntityDamageByEntity(EntityDamageByEntityEvent var1) {
      if (var1.getEntity() instanceof Player) {
         Player var2 = (Player)var1.getEntity();
         Player var3 = null;
         if (var1.getDamager() instanceof Player) {
            var3 = (Player)var1.getDamager();
         } else if (var1.getDamager() instanceof Projectile && ((Projectile)var1.getDamager()).getShooter() instanceof Player) {
            var3 = (Player)((Projectile)var1.getDamager()).getShooter();
         }

         if (var3 != null) {
            boolean var4 = this.isInDuel(var2);
            boolean var5 = this.isInDuel(var3);
            if (var4 || var5) {
               if (var4 && var5) {
                  EdgeKitPvP.ActiveDuel var6 = this.activeDuels.get(var2.getUniqueId());
                  EdgeKitPvP.ActiveDuel var7 = this.activeDuels.get(var3.getUniqueId());
                  if (var6 != null && var7 != null && var6.arenaId == var7.arenaId && var6.started && !var6.roundResetting) {
                     double var8 = var1.getFinalDamage();
                     double var10 = Math.max(0.0, var2.getHealth() - var8);
                     if (var6.isPlayer1(var3.getUniqueId())) {
                        var6.p1Hits++;
                        var6.p1Damage += var8;
                     } else {
                        var6.p2Hits++;
                        var6.p2Damage += var8;
                     }

                     if (var6.mode == EdgeKitPvP.DuelMode.BRIDGE) {
                        if (var6.isPlayer1(var2.getUniqueId())) {
                           var6.lastDamagerOfP1 = var3.getUniqueId();
                        } else {
                           var6.lastDamagerOfP2 = var3.getUniqueId();
                        }
                     }

                     int var12 = (int)Math.round(var10 / 2.0);
                     if (var12 < 0) {
                        var12 = 0;
                     }

                     if (var12 > 10) {
                        var12 = 10;
                     }

                     StringBuilder var13 = new StringBuilder();

                     for (int var14 = 0; var14 < 10; var14++) {
                        if (var14 < var12) {
                           var13.append("§c❤");
                        } else {
                           var13.append("§8❤");
                        }
                     }

                     var3.spigot()
                        .sendMessage(
                           ChatMessageType.ACTION_BAR,
                           TextComponent.fromLegacyText(
                              "§c\ud83d\udde1 §f"
                                 + var2.getName()
                                 + " §8| "
                                 + var13.toString()
                                 + " §e"
                                 + String.format(Locale.US, "%.1f", var10)
                                 + "§c/20 §8| §b⚔ "
                                 + String.format(Locale.US, "%.1f", var8)
                                 + " Hasar"
                           )
                        );
                     var2.spigot()
                        .sendMessage(
                           ChatMessageType.ACTION_BAR,
                           TextComponent.fromLegacyText(
                              "§4\ud83d\udee1 §f"
                                 + var3.getName()
                                 + " §7vurdu! §8| §cKalan Canın: §e"
                                 + String.format(Locale.US, "%.1f", var10)
                                 + "§c/20 §8| §c-"
                                 + String.format(Locale.US, "%.1f", var8)
                                 + " ❤"
                           )
                        );
                  } else {
                     var1.setCancelled(true);
                     if (var6 != null && !var6.started) {
                        var3.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText("§e⏳ Geri sayım bitmeden vuramazsınız!"));
                     } else if (var6 != null && var6.roundResetting) {
                        var3.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText("§e⏳ Yeni tur hazırlanıyor!"));
                     }
                  }
               } else {
                  var1.setCancelled(true);
               }

               return;
            }

            if (this.isInSafeZone(var2.getLocation()) || this.isInSafeZone(var3.getLocation())) {
               var1.setCancelled(true);
            }
         }
      }
   }

   @EventHandler
   public void onExplode(EntityExplodeEvent var1) {
      var1.blockList().clear();

      for (EdgeKitPvP.ActiveDuel var3 : this.activeDuels.values()) {
         if (var3.recorder != null && var1.getLocation().getWorld() != null && var1.getLocation().getWorld().getName().equals(var3.worldName)) {
            var3.recorder.addEvent(EdgeKitPvP.ReplayEvent.Type.EXPLOSION, var1.getLocation(), null, true);
         }
      }
   }

   @EventHandler
   public void onResurrect(EntityResurrectEvent var1) {
      if (var1.getEntity() instanceof Player) {
         Player var2 = (Player)var1.getEntity();
         if (this.isInDuel(var2)) {
            EdgeKitPvP.ActiveDuel var3 = this.activeDuels.get(var2.getUniqueId());
            if (var3 != null && var3.recorder != null) {
               var3.recorder.addEvent(EdgeKitPvP.ReplayEvent.Type.TOTEM_POP, var2.getLocation(), null, var3.isPlayer1(var2.getUniqueId()));
            }
         }
      }
   }

   @EventHandler
   public void onBlockBreak(BlockBreakEvent var1) {
      Player var2 = var1.getPlayer();
      if (this.isInDuel(var2)) {
         EdgeKitPvP.ActiveDuel var3 = this.activeDuels.get(var2.getUniqueId());
         if (var3 != null) {
            if (var3.recorder != null) {
               var3.recorder.addEvent(EdgeKitPvP.ReplayEvent.Type.BLOCK_BREAK, var1.getBlock().getLocation(), Material.AIR, var3.isPlayer1(var2.getUniqueId()));
            }

            if (var3.mode == EdgeKitPvP.DuelMode.BRIDGE) {
               Material var4 = var1.getBlock().getType();
               if (var4 == Material.RED_TERRACOTTA || var4 == Material.BLUE_TERRACOTTA || var4 == Material.RED_WOOL || var4 == Material.BLUE_WOOL) {
                  return;
               }
            }
         }
      }

      if (!var2.isOp()) {
         var1.setCancelled(true);
      }
   }

   @EventHandler
   public void onBlockPlace(BlockPlaceEvent var1) {
      Player var2 = var1.getPlayer();
      if (this.isInDuel(var2)) {
         EdgeKitPvP.ActiveDuel var3 = this.activeDuels.get(var2.getUniqueId());
         if (var3 != null) {
            Material var4 = var1.getBlock().getType();
            if (var3.recorder != null) {
               var3.recorder.addEvent(EdgeKitPvP.ReplayEvent.Type.BLOCK_PLACE, var1.getBlock().getLocation(), var4, var3.isPlayer1(var2.getUniqueId()));
            }

            if (var3.mode == EdgeKitPvP.DuelMode.CRYSTAL) {
               if (var4 == Material.OBSIDIAN || var4 == Material.RESPAWN_ANCHOR || var4 == Material.GLOWSTONE) {
                  return;
               }
            } else if (var3.mode == EdgeKitPvP.DuelMode.BRIDGE
               && (var4 == Material.RED_TERRACOTTA || var4 == Material.BLUE_TERRACOTTA || var4 == Material.WATER)) {
               var3.placedBlocks.add(var1.getBlock().getLocation());
               return;
            }
         }
      }

      if (!var2.isOp()) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onPlayerJoin(PlayerJoinEvent var1) {
      Player var2 = var1.getPlayer();
      var1.setJoinMessage(null);
      if (this.spawnLocation != null) {
         var2.teleport(this.spawnLocation);
      }

      this.giveLobbyHotbar(var2);
      this.updateScoreboard(var2);
      var2.sendTitle("§c§lEDGEPVP 1.21.x", "§e1v1 Düello & Arena Dünyası", 15, 60, 20);
      var2.sendMessage("§6§l========================================");
      var2.sendMessage("   §c§lEDGEMC EDGEPVP (1v1 DÜELLO ARENASI)");
      var2.sendMessage("   §fAna Menü & Profil: §6§l/menu §7(Nether Yıldızı)");
      var2.sendMessage("   §fCanlı Maç & Replay: §e§l/replay §7(Göz / Menü)");
      var2.sendMessage("   §fFaithful PvP Paketi: §b§l/pack §7(İsteğe Bağlı)");
      var2.sendMessage("   §fDüello Menüsü: §a§l/duel §7(Kılıç / NPC)");
      var2.sendMessage("   §fHızlı Sıra: §d§l/duel queue <crystal|mace|axe|bridge>");
      var2.sendMessage("   §fLobiye dönmek için: §b§l/lobi");
      var2.sendMessage("   §fEdgeSMP'ye geçmek için: §a§l/smp");
      var2.sendMessage("   §fWeb: §b" + CFG("site", "https://ornek.com") + "");
      var2.sendMessage("§6§l========================================");
   }

   @EventHandler
   public void onPlayerQuit(PlayerQuitEvent var1) {
      Player var2 = var1.getPlayer();
      var1.setQuitMessage(null);
      this.clearPlayerPacks(var2);

      for (List var4 : this.duelQueues.values()) {
         var4.remove(var2.getUniqueId());
      }

      this.pendingInvites.remove(var2.getUniqueId());
      this.activeSpectators.remove(var2.getUniqueId());
      this.partyInvites.remove(var2.getUniqueId());

      for (Map var8 : this.partyInvites.values()) {
         var8.remove(var2.getUniqueId());
      }

      if (this.playerParties.containsKey(var2.getUniqueId())) {
         this.leaveParty(var2);
      }

      if (this.isInDuel(var2)) {
         EdgeKitPvP.ActiveDuel var7 = this.activeDuels.get(var2.getUniqueId());
         if (var7 != null) {
            UUID var9 = var7.getOpponent(var2.getUniqueId());
            Player var5 = Bukkit.getPlayer(var9);
            if (var5 != null && var5.isOnline()) {
               var5.sendMessage("§6§lEDGEMC DÜELLO §8» §c" + var2.getName() + " oyundan çıktığı için düelloyu kazandınız!");
               this.endDuel(var5, var2.getUniqueId(), var7.mode);
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onCommandPreprocess(PlayerCommandPreprocessEvent var1) {
      String var2 = var1.getMessage().trim();
      String var3 = var2.toLowerCase();
      Player var4 = var1.getPlayer();
      if (var3.startsWith("/leave") || var3.equals("/l") || var3.startsWith("/l ") || var3.startsWith("/ayril") || var3.startsWith("/cik")) {
         var1.setCancelled(true);
         this.handlePlayerLeave(var4);
      } else if (var3.startsWith("/party") || var3.startsWith("/p") || var3.startsWith("/parti")) {
         var1.setCancelled(true);
         String[] var7 = var2.substring(1).split("\\s+");
         String[] var8 = new String[Math.max(0, var7.length - 1)];
         System.arraycopy(var7, 1, var8, 0, var8.length);
         this.handlePartyCommand(var4, var8);
      } else if (!var3.startsWith("/replay")
         && !var3.startsWith("/izle")
         && !var3.startsWith("/spectate")
         && !var3.startsWith("/watch")
         && !var3.startsWith("/tekrar")
         && !var3.startsWith("/replayler")) {
         if (var3.startsWith("/pack") || var3.startsWith("/doku") || var3.startsWith("/faithful") || var3.startsWith("/texturepack")) {
            var1.setCancelled(true);
            if (!var3.contains("reset") && !var3.contains("sifirla") && !var3.contains("sil") && !var3.contains("kaldir")) {
               this.sendFaithfulPack(var4);
            } else {
               this.clearPlayerPacks(var4);
               var4.sendMessage("§6§lEDGEMC NETWORK §8» §a✔ Doku paketleri sıfırlandı ve kaldırıldı.");
               var4.playSound(var4.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0F, 1.5F);
            }
         } else if (var3.equals("/menu") || var3.equals("/menü") || var3.equals("/edgemenu")) {
            var1.setCancelled(true);
            if (this.isInDuel(var4)) {
               var4.sendMessage("§cDüello sırasında ana menüyü açamazsın!");
               return;
            }

            this.openEdgeMenu(var4);
         }
      } else {
         var1.setCancelled(true);
         String[] var5 = var2.substring(1).split("\\s+");
         String[] var6 = new String[Math.max(0, var5.length - 1)];
         System.arraycopy(var5, 1, var6, 0, var6.length);
         this.onCommand(var4, this.getCommand("replay") != null ? this.getCommand("replay") : null, "replay", var6);
      }
   }

   @EventHandler
   public void onPlayerDeath(PlayerDeathEvent var1) {
      Player var2 = var1.getEntity();
      var1.getDrops().clear();
      var1.setDroppedExp(0);
      var1.setDeathMessage(null);
      if (this.isInDuel(var2)) {
         EdgeKitPvP.ActiveDuel var3 = this.activeDuels.get(var2.getUniqueId());
         if (var3 != null) {
            UUID var4 = var3.getOpponent(var2.getUniqueId());
            Player var5 = Bukkit.getPlayer(var4);
            if (var5 != null && var5.isOnline()) {
               this.getStats(var5.getUniqueId()).kills++;
               this.updateScoreboard(var5);
            }

            if (var3.mode == EdgeKitPvP.DuelMode.BRIDGE) {
               World var6 = Bukkit.getWorld(var3.worldName);
               if (var6 != null) {
                  boolean var7 = var3.isPlayer1(var2.getUniqueId());
                  Location var8 = this.getBridgeSpawnLocation(var6, var7);
                  var2.teleport(var8);
                  this.equipKit(var2, EdgeKitPvP.DuelMode.BRIDGE, var7);
               }

               return;
            }

            var2.getInventory().clear();
            var2.getInventory().setArmorContents(null);
            var2.getInventory().setItemInOffHand(null);
            if (var5 != null && var5.isOnline()) {
               this.endDuel(var5, var2.getUniqueId(), var3.mode);
            }
         }
      }
   }

   @EventHandler
   public void onPlayerRespawn(PlayerRespawnEvent var1) {
      Player var2 = var1.getPlayer();
      if (this.spawnLocation != null) {
         var1.setRespawnLocation(this.spawnLocation);
      }

      Bukkit.getScheduler().runTaskLater(this, () -> {
         if (var2.isOnline() && !this.isInDuel(var2)) {
            this.giveLobbyHotbar(var2);
            this.updateScoreboard(var2);
         }
      }, 2L);
      Bukkit.getScheduler().runTaskLater(this, () -> {
         if (var2.isOnline() && !this.isInDuel(var2)) {
            this.giveLobbyHotbar(var2);
            this.updateScoreboard(var2);
         }
      }, 10L);
   }

   @EventHandler
   public void onFoodLevelChange(FoodLevelChangeEvent var1) {
      if (var1.getEntity() instanceof Player) {
         Player var2 = (Player)var1.getEntity();
         if (this.isInSafeZone(var2.getLocation()) && !this.isInDuel(var2)) {
            var1.setCancelled(true);
            var1.setFoodLevel(20);
         }
      }
   }

   private void updateAllScoreboards() {
      for (Player var2 : Bukkit.getOnlinePlayers()) {
         this.updateScoreboard(var2);
      }
   }

   private void updateScoreboard(Player var1) {
      EdgeKitPvP.BridgeRank var2 = this.getRank(var1.getUniqueId());
      var1.setPlayerListName(var2.title + " §f" + var1.getName());
      var1.setPlayerListHeaderFooter(
         "\n§6§lEDGEMC NETWORK\n§cEdgePVP Düello Dünyası • 1.20 - 1.21.x\n", "\n§fRütben: " + var2.title + " §7| §fWeb: §e" + CFG("site", "https://ornek.com") + "\n"
      );
      ScoreboardManager var3 = Bukkit.getScoreboardManager();
      if (var3 != null) {
         Scoreboard var4 = var1.getScoreboard();
         if (var4.equals(var3.getMainScoreboard())) {
            var4 = var3.getNewScoreboard();
            var1.setScoreboard(var4);
         }

         Objective var5 = var4.getObjective("edgepvp");
         if (var5 == null) {
            var5 = var4.registerNewObjective("edgepvp", Criteria.DUMMY, "§c§l EDGEPVP §r");
            var5.setDisplaySlot(DisplaySlot.SIDEBAR);
         }

         for (String var7 : var4.getEntries()) {
            var4.resetScores(var7);
         }

         int var20 = 15;
         if (this.isInDuel(var1)) {
            EdgeKitPvP.ActiveDuel var93 = this.activeDuels.get(var1.getUniqueId());
            if (var93 != null) {
               Player var97 = Bukkit.getPlayer(var93.getOpponent(var1.getUniqueId()));
               String var100 = var97 != null && var97.isOnline() ? var97.getName() : "Rakip";
               double var103 = var97 != null && var97.isOnline() ? Math.max(0.0, var97.getHealth()) : 0.0;
               double var105 = Math.max(0.0, var1.getHealth());
               long var14 = Math.max(0L, (System.currentTimeMillis() - var93.startTime) / 1000L);
               boolean var16 = var93.isPlayer1(var1.getUniqueId());
               int var106 = var16 ? var93.p1Hits : var93.p2Hits;
               int var18 = var16 ? var93.p2Hits : var93.p1Hits;
               if (var93.mode == EdgeKitPvP.DuelMode.CRYSTAL) {
                  var5.setDisplayName("§d§l CRYSTAL PVP 1v1 §r");
                  var5.getScore("§7§m---------------------").setScore(var20--);
                  var5.getScore("§fRakip: §c" + var100).setScore(var20--);
                  var5.getScore(" ").setScore(var20--);
                  var5.getScore("§c❤ Rakip Canı: §e" + String.format(Locale.US, "%.1f", var103) + "§c/20").setScore(var20--);
                  var5.getScore("§a❤ Senin Canın: §e" + String.format(Locale.US, "%.1f", var105) + "§a/20").setScore(var20--);
                  var5.getScore("  ").setScore(var20--);
                  var5.getScore("§f⚔ Vuruş: §a" + var106 + " §8vs §c" + var18).setScore(var20--);
                  var5.getScore("§f⏱ Süre: §e" + var14 + "s").setScore(var20--);
                  var5.getScore("   ").setScore(var20--);
                  var5.getScore("§eedgemc.com.tr").setScore(var20--);
                  var5.getScore("§7§m---------------------§r").setScore(var20--);
               } else if (var93.mode == EdgeKitPvP.DuelMode.MACE) {
                  var5.setDisplayName("§b§l MACE PVP 1v1 §r");
                  var5.getScore("§7§m---------------------").setScore(var20--);
                  var5.getScore("§fRakip: §c" + var100).setScore(var20--);
                  var5.getScore(" ").setScore(var20--);
                  var5.getScore("§c❤ Rakip Canı: §e" + String.format(Locale.US, "%.1f", var103) + "§c/20").setScore(var20--);
                  var5.getScore("§a❤ Senin Canın: §e" + String.format(Locale.US, "%.1f", var105) + "§a/20").setScore(var20--);
                  var5.getScore("  ").setScore(var20--);
                  var5.getScore("§b\ud83c\udf00 Gürz Darbesi: §a" + var106 + " §8vs §c" + var18).setScore(var20--);
                  var5.getScore("§f⏱ Süre: §e" + var14 + "s").setScore(var20--);
                  var5.getScore("   ").setScore(var20--);
                  var5.getScore("§eedgemc.com.tr").setScore(var20--);
                  var5.getScore("§7§m---------------------§r").setScore(var20--);
               } else if (var93.mode == EdgeKitPvP.DuelMode.AXE) {
                  var5.setDisplayName("§6§l AXE & SWORD PVP §r");
                  var5.getScore("§7§m---------------------").setScore(var20--);
                  var5.getScore("§fRakip: §c" + var100).setScore(var20--);
                  var5.getScore(" ").setScore(var20--);
                  var5.getScore("§c❤ Rakip Canı: §e" + String.format(Locale.US, "%.1f", var103) + "§c/20").setScore(var20--);
                  var5.getScore("§a❤ Senin Canın: §e" + String.format(Locale.US, "%.1f", var105) + "§a/20").setScore(var20--);
                  var5.getScore("  ").setScore(var20--);
                  var5.getScore("§6\ud83e\ude93 Vuruş: §a" + var106 + " §8vs §c" + var18).setScore(var20--);
                  var5.getScore("§f⏱ Süre: §e" + var14 + "s").setScore(var20--);
                  var5.getScore("   ").setScore(var20--);
                  var5.getScore("§eedgemc.com.tr").setScore(var20--);
                  var5.getScore("§7§m---------------------§r").setScore(var20--);
               } else if (var93.mode == EdgeKitPvP.DuelMode.BRIDGE) {
                  var5.setDisplayName("§e§l THE BRIDGE (5 Tur) §r");
                  var5.getScore("§7§m---------------------").setScore(var20--);
                  var5.getScore("§fTakımın: " + (var16 ? "§c§l[KIRMIZI]" : "§9§l[MAVİ]")).setScore(var20--);
                  var5.getScore("§fRakip: §e" + var100 + (var16 ? " §9[Mavi]" : " §c[Kırmızı]")).setScore(var20--);
                  var5.getScore(" ").setScore(var20--);
                  String var19 = var16 ? "§c§l" + var93.p1Score + " §7- §9§l" + var93.p2Score : "§9§l" + var93.p2Score + " §7- §c§l" + var93.p1Score;
                  var5.getScore("§f\ud83c\udfaf Skor: " + var19).setScore(var20--);
                  var5.getScore("§7Hedef: §a5 Gol ile Win").setScore(var20--);
                  var5.getScore("  ").setScore(var20--);
                  var5.getScore("§f⚔ Maç Golün: §a" + (var16 ? var93.p1Score : var93.p2Score) + " Gol").setScore(var20--);
                  var5.getScore("§f⏱ Süre: §e" + var14 + "s").setScore(var20--);
                  var5.getScore("   ").setScore(var20--);
                  var5.getScore("§eedgemc.com.tr").setScore(var20--);
                  var5.getScore("§7§m---------------------§r").setScore(var20--);
               }

               return;
            }
         }

         if (this.isSpectating(var1)) {
            int var95 = this.activeSpectators.get(var1.getUniqueId());
            EdgeKitPvP.ActiveDuel var96 = null;

            for (EdgeKitPvP.ActiveDuel var101 : this.activeDuels.values()) {
               if (var101.arenaId == var95) {
                  var96 = var101;
                  break;
               }
            }

            var5.setDisplayName("§e§l CANLI İZLİYORSUNUZ §r");
            var5.getScore("§7§m---------------------").setScore(var20--);
            if (var96 != null) {
               Player var99 = Bukkit.getPlayer(var96.player1);
               Player var102 = Bukkit.getPlayer(var96.player2);
               String var104 = var99 != null ? var99.getName() : "P1";
               String var12 = var102 != null ? var102.getName() : "P2";
               double var13 = var99 != null ? Math.max(0.0, var99.getHealth()) : 0.0;
               double var15 = var102 != null ? Math.max(0.0, var102.getHealth()) : 0.0;
               long var17 = Math.max(0L, (System.currentTimeMillis() - var96.startTime) / 1000L);
               var5.getScore("§7Mod: §e" + var96.mode.name).setScore(var20--);
               var5.getScore("§7Arena: §f#" + var96.arenaId).setScore(var20--);
               var5.getScore(" ").setScore(var20--);
               var5.getScore("§a" + var104 + ": §c" + String.format(Locale.US, "%.1f", var13) + "❤").setScore(var20--);
               var5.getScore("§c" + var12 + ": §c" + String.format(Locale.US, "%.1f", var15) + "❤").setScore(var20--);
               if (var96.mode == EdgeKitPvP.DuelMode.BRIDGE) {
                  var5.getScore("§fSkor: §c" + var96.p1Score + " §7- §9" + var96.p2Score).setScore(var20--);
               }

               var5.getScore("  ").setScore(var20--);
               var5.getScore("§f⏱ Süre: §e" + var17 + "s").setScore(var20--);
            } else {
               var5.getScore("§cMaç Bitti").setScore(var20--);
            }

            var5.getScore("   ").setScore(var20--);
            var5.getScore("§7Çıkış: §b/lobi").setScore(var20--);
            var5.getScore("§7§m---------------------§r").setScore(var20--);
         } else {
            var5.setDisplayName("§c§l EDGEPVP §7(Lobi) §r");
            EdgeKitPvP.DuelStats var94 = this.getStats(var1.getUniqueId());
            int var8 = this.activeDuels.size() / 2;
            int var9 = 0;

            for (List var11 : this.duelQueues.values()) {
               var9 += var11.size();
            }

            var5.getScore("§7§m---------------------").setScore(var20--);
            var5.getScore("§fOyuncu: §a" + var1.getName()).setScore(var20--);
            var5.getScore("§fRütbe: " + var2.title).setScore(var20--);
            var5.getScore(" ").setScore(var20--);
            var5.getScore("§e⚽ Goller: §f" + var94.goals + " §7| §c⚔ Kill: §f" + var94.kills).setScore(var20--);
            var5.getScore("§f\ud83c\udfc6 Galibiyet: §a" + var94.getTotalWins() + " §7(Seri: §e" + var94.streak + "\ud83d\udd25§7)").setScore(var20--);
            var5.getScore("§fEdgeCoin: §6" + var94.coins + " ⛃").setScore(var20--);
            var5.getScore("  ").setScore(var20--);
            var5.getScore("§d\ud83d\udd2e Crystal: §f" + var94.crystalWins + "G §7/ §c" + var94.crystalLosses + "M").setScore(var20--);
            var5.getScore("§b\ud83d\udd28 Mace: §f" + var94.maceWins + "G §7/ §c" + var94.maceLosses + "M").setScore(var20--);
            var5.getScore("§6\ud83e\ude93 Axe: §f" + var94.axeWins + "G §7/ §c" + var94.axeLosses + "M").setScore(var20--);
            var5.getScore("§e\ud83c\udf09 Bridge: §f" + var94.bridgeWins + "G §7/ §c" + var94.bridgeLosses + "M").setScore(var20--);
            var5.getScore("   ").setScore(var20--);
            var5.getScore("§7Canlı Maç: §e" + var8 + " §7| Sıra: §b" + var9).setScore(var20--);
            var5.getScore("§eedgemc.com.tr").setScore(var20--);
            var5.getScore("§7§m---------------------§r").setScore(var20--);
         }
      }
   }

   public static class ActiveDuel {
      public final int arenaId;
      public final String worldName;
      public final UUID player1;
      public final UUID player2;
      public final EdgeKitPvP.DuelMode mode;
      public boolean started = false;
      public int p1Score = 0;
      public int p2Score = 0;
      public final int targetScore = 5;
      public boolean roundResetting = false;
      public UUID lastDamagerOfP1 = null;
      public UUID lastDamagerOfP2 = null;
      public final Set<Location> placedBlocks = Collections.synchronizedSet(new HashSet<>());
      public long startTime = System.currentTimeMillis();
      public int p1Hits = 0;
      public int p2Hits = 0;
      public double p1Damage = 0.0;
      public double p2Damage = 0.0;
      public EdgeKitPvP.ReplayRecorder recorder = null;

      public ActiveDuel(int var1, String var2, UUID var3, UUID var4, EdgeKitPvP.DuelMode var5) {
         this.arenaId = var1;
         this.worldName = var2;
         this.player1 = var3;
         this.player2 = var4;
         this.mode = var5;
         this.startTime = System.currentTimeMillis();
      }

      public boolean contains(UUID var1) {
         return this.player1.equals(var1) || this.player2.equals(var1);
      }

      public UUID getOpponent(UUID var1) {
         return this.player1.equals(var1) ? this.player2 : this.player1;
      }

      public boolean isPlayer1(UUID var1) {
         return this.player1.equals(var1);
      }

      @Override
      public boolean equals(Object var1) {
         if (this == var1) {
            return true;
         } else if (var1 != null && this.getClass() == var1.getClass()) {
            EdgeKitPvP.ActiveDuel var2 = (EdgeKitPvP.ActiveDuel)var1;
            return this.arenaId == var2.arenaId && Objects.equals(this.worldName, var2.worldName);
         } else {
            return false;
         }
      }

      @Override
      public int hashCode() {
         return Objects.hash(this.arenaId, this.worldName);
      }
   }

   public static enum BridgeRank {
      CAYLAK("§7[Çaylak]", 0, 0, 0),
      TAS_USTASI("§8[Taş Ustası]", 15, 5, 20),
      KOPRU_ISCISI("§a[Köprü İşçisi]", 50, 15, 60),
      MUHAFIZ("§2[Muhafız]", 120, 40, 150),
      AKINCI("§3[Akıncı]", 250, 80, 300),
      KOPRU_SOVALYESI("§b[Köprü Şövalyesi]", 500, 150, 600),
      MIMAR("§d[Mimar]", 1000, 300, 1200),
      HIZ_DELISI("§e[Hız Delisi]", 2000, 500, 2500),
      KOPRU_EFENDISI("§6[Köprü Efendisi]", 3500, 800, 4000),
      ILAH("§c§l[İLÂH]", 5000, 1200, 6500),
      EFSANE("§4§l[EFSANE]", 7500, 2000, 10000),
      KOPRU_KRALI("§6§l\ud83d\udc51 [KÖPRÜ KRALI]", 10000, 3000, 15000);

      public final String title;
      public final int reqGoals;
      public final int reqWins;
      public final int reqKills;

      private BridgeRank(String nullxx, int nullxxx, int nullxxxx, int nullxxxxx) {
         this.title = nullxx;
         this.reqGoals = nullxxx;
         this.reqWins = nullxxxx;
         this.reqKills = nullxxxxx;
      }
   }

   public static class DuelInvite {
      public final UUID sender;
      public final EdgeKitPvP.DuelMode mode;
      public final long timestamp;

      public DuelInvite(UUID var1, EdgeKitPvP.DuelMode var2) {
         this.sender = var1;
         this.mode = var2;
         this.timestamp = System.currentTimeMillis();
      }
   }

   public static enum DuelMode {
      CRYSTAL("Crystal PvP", Material.END_CRYSTAL, "§d§l\ud83d\udd2e CRYSTAL PVP", "§7Netherite Set, End Crystal, Anchor, Totem"),
      MACE("Mace PvP", Material.MACE, "§b§l\ud83d\udd28 MACE PVP", "§7Netherite Set, Gürz (Wind Burst & Breach), Wind Charge"),
      AXE("Axe & Sword PvP", Material.DIAMOND_AXE, "§6§l\ud83e\ude93 AXE & SWORD PVP", "§7Elmas Set, Balta, Kılıç, Kalkan, Altın Elma, İksirler"),
      BRIDGE("Bridge PvP", Material.RED_TERRACOTTA, "§e§l\ud83c\udf09 BRIDGE PVP", "§75 Tur Kuyuya Atlama, Takım Terakotası, Yay, Su Kovası");

      public final String name;
      public final Material icon;
      public final String title;
      public final String desc;

      private DuelMode(String nullxx, Material nullxxx, String nullxxxx, String nullxxxxx) {
         this.name = nullxx;
         this.icon = nullxxx;
         this.title = nullxxxx;
         this.desc = nullxxxxx;
      }
   }

   public static class DuelStats {
      public int goals = 0;
      public int kills = 0;
      public int crystalWins = 0;
      public int crystalLosses = 0;
      public int maceWins = 0;
      public int maceLosses = 0;
      public int axeWins = 0;
      public int axeLosses = 0;
      public int bridgeWins = 0;
      public int bridgeLosses = 0;
      public int coins = 0;
      public int streak = 0;

      public int getTotalWins() {
         return this.crystalWins + this.maceWins + this.axeWins + this.bridgeWins;
      }

      public int getTotalLosses() {
         return this.crystalLosses + this.maceLosses + this.axeLosses + this.bridgeLosses;
      }
   }

   public static class MatchRecord {
      public final String replayId;
      public final String modeName;
      public final String winnerName;
      public final String loserName;
      public final String scoreOrHp;
      public final long durationSec;
      public final long timestamp;

      public MatchRecord(String var1, String var2, String var3, String var4, String var5, long var6) {
         this.replayId = var1;
         this.modeName = var2;
         this.winnerName = var3;
         this.loserName = var4;
         this.scoreOrHp = var5;
         this.durationSec = var6;
         this.timestamp = System.currentTimeMillis();
      }
   }

   public static class Party {
      public UUID leader;
      public final List<UUID> members = new CopyOnWriteArrayList<>();
      public long createdAt = System.currentTimeMillis();

      public Party(UUID var1) {
         this.leader = var1;
         this.members.add(var1);
      }

      public boolean isLeader(UUID var1) {
         return this.leader.equals(var1);
      }
   }

   public static class RecordedReplay {
      public final String id;
      public final EdgeKitPvP.DuelMode mode;
      public final UUID p1UUID;
      public final String p1Name;
      public final UUID p2UUID;
      public final String p2Name;
      public String winnerName = "Bilinmiyor";
      public String loserName = "Bilinmiyor";
      public String scoreOrHp = "-";
      public final long timestamp;
      public long durationMs = 0L;
      public final List<EdgeKitPvP.ReplayFrame> frames = new ArrayList<>();

      public RecordedReplay(String var1, EdgeKitPvP.DuelMode var2, UUID var3, String var4, UUID var5, String var6) {
         this.id = var1;
         this.mode = var2;
         this.p1UUID = var3;
         this.p1Name = var4;
         this.p2UUID = var5;
         this.p2Name = var6;
         this.timestamp = System.currentTimeMillis();
      }
   }

   public static class ReplayEvent {
      public final EdgeKitPvP.ReplayEvent.Type type;
      public final double x;
      public final double y;
      public final double z;
      public final Material material;
      public final boolean isP1;

      public ReplayEvent(EdgeKitPvP.ReplayEvent.Type var1, Location var2, Material var3, boolean var4) {
         this.type = var1;
         this.x = var2 != null ? var2.getX() : 0.0;
         this.y = var2 != null ? var2.getY() : 0.0;
         this.z = var2 != null ? var2.getZ() : 0.0;
         this.material = var3;
         this.isP1 = var4;
      }

      public static enum Type {
         BLOCK_PLACE,
         BLOCK_BREAK,
         EXPLOSION,
         TOTEM_POP,
         DAMAGE;
      }
   }

   public static class ReplayFrame {
      public final double p1X;
      public final double p1Y;
      public final double p1Z;
      public final float p1Yaw;
      public final float p1Pitch;
      public final double p1Hp;
      public final boolean p1Sneaking;
      public final ItemStack p1Main;
      public final ItemStack p1Off;
      public final ItemStack[] p1Armor;
      public final double p2X;
      public final double p2Y;
      public final double p2Z;
      public final float p2Yaw;
      public final float p2Pitch;
      public final double p2Hp;
      public final boolean p2Sneaking;
      public final ItemStack p2Main;
      public final ItemStack p2Off;
      public final ItemStack[] p2Armor;
      public final List<EdgeKitPvP.ReplayEvent> events;

      public ReplayFrame(Player var1, Player var2, List<EdgeKitPvP.ReplayEvent> var3) {
         Location var4 = var1 != null && var1.isOnline() ? var1.getLocation() : new Location(null, 0.0, 0.0, 0.0);
         Location var5 = var2 != null && var2.isOnline() ? var2.getLocation() : new Location(null, 0.0, 0.0, 0.0);
         this.p1X = var4.getX();
         this.p1Y = var4.getY();
         this.p1Z = var4.getZ();
         this.p1Yaw = var4.getYaw();
         this.p1Pitch = var4.getPitch();
         this.p1Hp = var1 != null && var1.isOnline() ? var1.getHealth() : 0.0;
         this.p1Sneaking = var1 != null && var1.isOnline() && var1.isSneaking();
         this.p1Main = var1 != null && var1.isOnline() ? cloneItem(var1.getInventory().getItemInMainHand()) : null;
         this.p1Off = var1 != null && var1.isOnline() ? cloneItem(var1.getInventory().getItemInOffHand()) : null;
         this.p1Armor = var1 != null && var1.isOnline() ? cloneArmor(var1.getInventory().getArmorContents()) : new ItemStack[4];
         this.p2X = var5.getX();
         this.p2Y = var5.getY();
         this.p2Z = var5.getZ();
         this.p2Yaw = var5.getYaw();
         this.p2Pitch = var5.getPitch();
         this.p2Hp = var2 != null && var2.isOnline() ? var2.getHealth() : 0.0;
         this.p2Sneaking = var2 != null && var2.isOnline() && var2.isSneaking();
         this.p2Main = var2 != null && var2.isOnline() ? cloneItem(var2.getInventory().getItemInMainHand()) : null;
         this.p2Off = var2 != null && var2.isOnline() ? cloneItem(var2.getInventory().getItemInOffHand()) : null;
         this.p2Armor = var2 != null && var2.isOnline() ? cloneArmor(var2.getInventory().getArmorContents()) : new ItemStack[4];
         this.events = (List<EdgeKitPvP.ReplayEvent>)(var3 != null && !var3.isEmpty() ? new ArrayList<>(var3) : Collections.emptyList());
      }

      private static ItemStack cloneItem(ItemStack var0) {
         return var0 != null && var0.getType() != Material.AIR ? var0.clone() : new ItemStack(Material.AIR);
      }

      private static ItemStack[] cloneArmor(ItemStack[] var0) {
         ItemStack[] var1 = new ItemStack[4];
         if (var0 != null) {
            for (int var2 = 0; var2 < Math.min(4, var0.length); var2++) {
               var1[var2] = cloneItem(var0[var2]);
            }
         }

         return var1;
      }
   }

   public class ReplayPlaybackSession {
      public final UUID watcherUUID;
      public final EdgeKitPvP.RecordedReplay replay;
      public final String worldName;
      public World replayWorld;
      public ArmorStand stand1;
      public ArmorStand stand2;
      public int currentFrameIndex;
      public boolean paused;
      public double speed;
      public BukkitTask task;

      public ReplayPlaybackSession(Player nullx, EdgeKitPvP.RecordedReplay nullxx) {
         super();
         this.currentFrameIndex = 0;
         this.paused = false;
         this.speed = 1.0;
         this.watcherUUID = nullx.getUniqueId();
         this.replay = nullxx;
         this.worldName = "repworld_" + (nullxx.id != null ? nullxx.id : System.currentTimeMillis() % 10000L);
      }

      public void start() {
         Player var1 = Bukkit.getPlayer(this.watcherUUID);
         if (var1 != null && var1.isOnline()) {
            this.replayWorld = EdgeKitPvP.this.getOrCreateReplayWorld(this.worldName, this.replay.mode);
            EdgeKitPvP.this.buildArenaInWorld(this.replayWorld, this.replay.mode);
            var1.closeInventory();
            EdgeKitPvP.this.activeReplaySessions.put(this.watcherUUID, this);
            var1.setGameMode(GameMode.ADVENTURE);
            var1.setAllowFlight(true);
            var1.setFlying(true);
            Location var2 = new Location(this.replayWorld, 0.5, 107.0, -12.0, 0.0F, 25.0F);
            var1.teleport(var2);
            EdgeKitPvP.this.giveReplayControls(var1);
            Location var3 = this.replay.frames.size() > 0
               ? new Location(this.replayWorld, this.replay.frames.get(0).p1X, this.replay.frames.get(0).p1Y, this.replay.frames.get(0).p1Z)
               : var2;
            Location var4 = this.replay.frames.size() > 0
               ? new Location(this.replayWorld, this.replay.frames.get(0).p2X, this.replay.frames.get(0).p2Y, this.replay.frames.get(0).p2Z)
               : var2;
            this.stand1 = this.spawnGhostStand(var3, this.replay.p1Name, true);
            this.stand2 = this.spawnGhostStand(var4, this.replay.p2Name, false);
            var1.sendTitle("§6§lREPLAY BAŞLADI", "§a" + this.replay.p1Name + " §7vs §c" + this.replay.p2Name, 10, 50, 15);
            var1.sendMessage("§6§lEDGEMC REPLAY §8» §a" + this.replay.p1Name + " §7ile §c" + this.replay.p2Name + " §7maçının tekrar kaydı oynatılıyor!");
            var1.sendMessage("§eKontroller: §fSlot 1: Duraklat | Slot 2: Hız | Slot 3/4: İleri/Geri Sar | Slot 9: Çıkış");
            var1.playSound(var1.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0F, 1.2F);
            this.task = (new BukkitRunnable() {
                  {
                     Objects.requireNonNull(ReplayPlaybackSession.this);
                  }

                  public void run() {
                     Player var1x = Bukkit.getPlayer(ReplayPlaybackSession.this.watcherUUID);
                     if (var1x == null
                        || !var1x.isOnline()
                        || ReplayPlaybackSession.this.stand1 == null
                        || !ReplayPlaybackSession.this.stand1.isValid()
                        || ReplayPlaybackSession.this.stand2 == null
                        || !ReplayPlaybackSession.this.stand2.isValid()) {
                        ReplayPlaybackSession.this.stop(false);
                        this.cancel();
                     } else if (ReplayPlaybackSession.this.paused) {
                        var1x.spigot()
                           .sendMessage(
                              ChatMessageType.ACTION_BAR,
                              TextComponent.fromLegacyText(
                                 "§e⏸ REPLAY DURAKLATILDI §8| §fİlerleme: §b" + ReplayPlaybackSession.this.getProgressString() + " §8| §eDevam: Slot 1 (Saat)"
                              )
                           );
                     } else if (ReplayPlaybackSession.this.currentFrameIndex >= ReplayPlaybackSession.this.replay.frames.size()) {
                        ReplayPlaybackSession.this.finishPlayback(var1x);
                        this.cancel();
                     } else {
                        int var2x = (int)Math.max(1L, Math.round(ReplayPlaybackSession.this.speed));
                        EdgeKitPvP.ReplayFrame var3x = ReplayPlaybackSession.this.replay.frames.get(ReplayPlaybackSession.this.currentFrameIndex);
                        ReplayPlaybackSession.this.applyFrame(var3x);
                        ReplayPlaybackSession.this.currentFrameIndex += var2x;
                        int var4x = (int)(ReplayPlaybackSession.this.currentFrameIndex * 0.1);
                        int var5 = (int)(ReplayPlaybackSession.this.replay.frames.size() * 0.1);
                        var1x.spigot()
                           .sendMessage(
                              ChatMessageType.ACTION_BAR,
                              TextComponent.fromLegacyText(
                                 "§e▶ REPLAY: §a"
                                    + ReplayPlaybackSession.this.getProgressString()
                                    + " §8(§b"
                                    + ReplayPlaybackSession.this.formatTime(var4x)
                                    + " §7/ §f"
                                    + ReplayPlaybackSession.this.formatTime(var5)
                                    + "§8) §8| §fHız: §a"
                                    + ReplayPlaybackSession.this.speed
                                    + "x §8| §c/lobi"
                              )
                           );
                        EdgeKitPvP.this.updateReplayScoreboard(var1x, var3x);
                     }
                  }
               })
               .runTaskTimer(EdgeKitPvP.this, 2L, 2L);
         }
      }

      private String getProgressString() {
         if (this.replay.frames.isEmpty()) {
            return "[--------------------]";
         } else {
            byte var1 = 20;
            int var2 = Math.min(var1, (int)((double)this.currentFrameIndex / this.replay.frames.size() * var1));
            StringBuilder var3 = new StringBuilder("§a[");

            for (int var4 = 0; var4 < var1; var4++) {
               if (var4 < var2) {
                  var3.append("=");
               } else if (var4 == var2) {
                  var3.append("§e>");
               } else {
                  var3.append("§7-");
               }
            }

            var3.append("§a]");
            return var3.toString();
         }
      }

      private String formatTime(int var1) {
         int var2 = var1 / 60;
         int var3 = var1 % 60;
         return String.format("%02d:%02d", var2, var3);
      }

      private ArmorStand spawnGhostStand(Location var1, String var2, boolean var3) {
         ArmorStand var4 = (ArmorStand)var1.getWorld().spawn(var1, ArmorStand.class);
         var4.setArms(true);
         var4.setBasePlate(false);
         var4.setGravity(false);
         var4.setInvulnerable(true);
         var4.setCustomNameVisible(true);
         var4.setCustomName((var3 ? "§a" : "§c") + var2 + " §c❤ 20.0");
         ItemStack var5 = new ItemStack(Material.PLAYER_HEAD);
         SkullMeta var6 = (SkullMeta)var5.getItemMeta();
         if (var6 != null) {
            var6.setOwner(var2);
            var5.setItemMeta(var6);
         }

         var4.getEquipment().setHelmet(var5);
         return var4;
      }

      public void applyFrame(EdgeKitPvP.ReplayFrame var1) {
         Location var2 = new Location(this.replayWorld, var1.p1X, var1.p1Y, var1.p1Z, var1.p1Yaw, var1.p1Pitch);
         Location var3 = new Location(this.replayWorld, var1.p2X, var1.p2Y, var1.p2Z, var1.p2Yaw, var1.p2Pitch);
         this.stand1.teleport(var2);
         this.stand2.teleport(var3);
         this.stand1.setCustomName("§a" + this.replay.p1Name + " §c❤ " + String.format(Locale.US, "%.1f", var1.p1Hp));
         this.stand2.setCustomName("§c" + this.replay.p2Name + " §c❤ " + String.format(Locale.US, "%.1f", var1.p2Hp));
         this.stand1.getEquipment().setItemInMainHand(var1.p1Main);
         this.stand1.getEquipment().setItemInOffHand(var1.p1Off);
         this.stand1.getEquipment().setChestplate(var1.p1Armor[2]);
         this.stand1.getEquipment().setLeggings(var1.p1Armor[1]);
         this.stand1.getEquipment().setBoots(var1.p1Armor[0]);
         this.stand2.getEquipment().setItemInMainHand(var1.p2Main);
         this.stand2.getEquipment().setItemInOffHand(var1.p2Off);
         this.stand2.getEquipment().setChestplate(var1.p2Armor[2]);
         this.stand2.getEquipment().setLeggings(var1.p2Armor[1]);
         this.stand2.getEquipment().setBoots(var1.p2Armor[0]);

         for (EdgeKitPvP.ReplayEvent var5 : var1.events) {
            Location var6 = new Location(this.replayWorld, var5.x, var5.y, var5.z);
            if (var5.type == EdgeKitPvP.ReplayEvent.Type.BLOCK_PLACE && var5.material != null) {
               var6.getBlock().setType(var5.material);
            } else if (var5.type == EdgeKitPvP.ReplayEvent.Type.BLOCK_BREAK) {
               var6.getBlock().setType(Material.AIR);
            } else if (var5.type == EdgeKitPvP.ReplayEvent.Type.EXPLOSION) {
               this.replayWorld.spawnParticle(Particle.EXPLOSION_EMITTER, var6, 1);
               this.replayWorld.playSound(var6, Sound.ENTITY_GENERIC_EXPLODE, 1.0F, 1.0F);
            } else if (var5.type == EdgeKitPvP.ReplayEvent.Type.TOTEM_POP) {
               this.replayWorld.spawnParticle(Particle.TOTEM_OF_UNDYING, var6, 35, 0.5, 0.8, 0.5, 0.2);
               this.replayWorld.playSound(var6, Sound.ITEM_TOTEM_USE, 1.0F, 1.0F);
            } else if (var5.type == EdgeKitPvP.ReplayEvent.Type.DAMAGE) {
               this.replayWorld.spawnParticle(Particle.DAMAGE_INDICATOR, var6, 6, 0.2, 0.3, 0.2, 0.1);
               this.replayWorld.playSound(var6, Sound.ENTITY_PLAYER_HURT, 0.8F, 1.0F);
            }
         }
      }

      public void finishPlayback(Player var1) {
         var1.sendTitle("§a§lREPLAY BİTTİ!", "§eKazanan: §a" + this.replay.winnerName + " §8(§6" + this.replay.scoreOrHp + "§8)", 10, 60, 20);
         var1.playSound(var1.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.0F);
         var1.sendMessage("");
         var1.sendMessage("§6§l========================================");
         var1.sendMessage("   §e§lREPLAY TAMAMLANDI (" + this.replay.mode.name + ")");
         var1.sendMessage("   §aKazanan: §f" + this.replay.winnerName);
         var1.sendMessage("   §cKaybeden: §f" + this.replay.loserName);
         var1.sendMessage("   §fSonuç / Can: §6" + this.replay.scoreOrHp);
         var1.sendMessage("§6§l========================================");
         Bukkit.getScheduler().runTaskLater(EdgeKitPvP.this, () -> this.stop(true), 60L);
      }

      public void stop(boolean var1) {
         if (this.task != null) {
            try {
               this.task.cancel();
            } catch (Exception var3) {
            }
         }

         if (this.stand1 != null && this.stand1.isValid()) {
            this.stand1.remove();
         }

         if (this.stand2 != null && this.stand2.isValid()) {
            this.stand2.remove();
         }

         EdgeKitPvP.this.activeReplaySessions.remove(this.watcherUUID);
         Player var2 = Bukkit.getPlayer(this.watcherUUID);
         if (var2 != null && var2.isOnline()) {
            var2.setGameMode(GameMode.ADVENTURE);
            var2.setAllowFlight(false);
            var2.setFlying(false);
            if (var1 && EdgeKitPvP.this.spawnLocation != null) {
               var2.teleport(EdgeKitPvP.this.spawnLocation);
            }

            EdgeKitPvP.this.giveLobbyHotbar(var2);
            EdgeKitPvP.this.updateScoreboard(var2);
         }
      }
   }

   public static class ReplayRecorder {
      public final EdgeKitPvP.RecordedReplay replay;
      private final List<EdgeKitPvP.ReplayEvent> pendingEvents = Collections.synchronizedList(new ArrayList<>());
      private final UUID p1UUID;
      private final UUID p2UUID;

      public ReplayRecorder(String var1, EdgeKitPvP.DuelMode var2, Player var3, Player var4) {
         this.p1UUID = var3.getUniqueId();
         this.p2UUID = var4.getUniqueId();
         this.replay = new EdgeKitPvP.RecordedReplay(var1, var2, this.p1UUID, var3.getName(), this.p2UUID, var4.getName());
      }

      public void addEvent(EdgeKitPvP.ReplayEvent.Type var1, Location var2, Material var3, boolean var4) {
         this.pendingEvents.add(new EdgeKitPvP.ReplayEvent(var1, var2, var3, var4));
      }

      public void recordFrame() {
         Player var1 = Bukkit.getPlayer(this.p1UUID);
         Player var2 = Bukkit.getPlayer(this.p2UUID);
         ArrayList var3;
         synchronized (this.pendingEvents) {
            var3 = new ArrayList<>(this.pendingEvents);
            this.pendingEvents.clear();
         }

         this.replay.frames.add(new EdgeKitPvP.ReplayFrame(var1, var2, var3));
      }
   }

   public static class VoidChunkGenerator extends ChunkGenerator {
      public boolean shouldGenerateNoise() {
         return false;
      }

      public boolean shouldGenerateSurface() {
         return false;
      }

      public boolean shouldGenerateBedrock() {
         return false;
      }

      public boolean shouldGenerateCaves() {
         return false;
      }

      public boolean shouldGenerateDecorations() {
         return false;
      }

      public boolean shouldGenerateMobs() {
         return false;
      }

      public boolean shouldGenerateStructures() {
         return false;
      }
   }
}
