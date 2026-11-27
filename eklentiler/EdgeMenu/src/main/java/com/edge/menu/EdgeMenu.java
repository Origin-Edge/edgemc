package com.edge.menu;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ConcurrentHashMap.KeySetView;
import me.clip.placeholderapi.PlaceholderAPI;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.group.Group;
import net.luckperms.api.model.user.User;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.black_ixx.playerpoints.PlayerPoints;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Chunk;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.Statistic;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.WorldType;
import org.bukkit.BanList.Type;
import org.bukkit.Particle.DustOptions;
import org.bukkit.block.Biome;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.block.data.Ageable;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.EnderDragon;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Explosive;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Ghast;
import org.bukkit.entity.Guardian;
import org.bukkit.entity.Hoglin;
import org.bukkit.entity.Item;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.MagmaCube;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Phantom;
import org.bukkit.entity.PiglinBrute;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Raider;
import org.bukkit.entity.Shulker;
import org.bukkit.entity.Slime;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.entity.Warden;
import org.bukkit.entity.Witch;
import org.bukkit.entity.Wither;
import org.bukkit.entity.Zoglin;
import org.bukkit.entity.Display.Billboard;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.event.player.PlayerFishEvent.State;
import org.bukkit.event.player.PlayerLoginEvent.Result;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.event.server.ServerCommandEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.inventory.meta.BookMeta.Generation;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

public class EdgeMenu extends JavaPlugin implements Listener, CommandExecutor {
   private static final String GUI_TITLE = ChatColor.translateAlternateColorCodes(
      '&', "&x&2&2&C&5&5&E✦ &f&lEdgeSMP &7- &x&1&0&B&9&8&1Merkezi Menü &x&2&2&C&5&5&E✦"
   );
   private static final String PROFILE_GUI_PREFIX = ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &f&lProfil &7- &x&1&0&B&9&8&1");
   private static final String CLAIMS_GUI_TITLE = ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &f&lClaim Yönetim Paneli &x&6&3&6&6&F&1✦");
   public static final String PLAYERS_LIST_GUI_TITLE = ChatColor.translateAlternateColorCodes('&', "&8» &x&6&3&6&6&F&1&lOYUNCULAR");
   public static final String DUEL_MODE_GUI_TITLE = ChatColor.translateAlternateColorCodes('&', "&8⚔️ &x&6&3&6&6&F&1&lDÜELLO MODU SEÇİN");
   public static final String DUEL_PLAYERS_GUI_PREFIX = ChatColor.translateAlternateColorCodes('&', "&8⚔️ &x&6&3&6&6&F&1&lRAKİP SEÇ &8- ");
   private final Map<UUID, EdgeMenu.ThemeMode> playerThemes = new HashMap<>();
   private final Map<UUID, Long> lastSneakTime = new HashMap<>();
   private final Map<UUID, String> lastChunkPos = new HashMap<>();
   private final Map<UUID, OfflinePlayer> openProfileTargets = new HashMap<>();
   private final Set<UUID> adminBypassSet = new HashSet<>();
   private final Set<UUID> vanishedStaff = ConcurrentHashMap.newKeySet();
   private final Map<String, EdgeMenu.ClaimData> claims = new LinkedHashMap<>();
   private File claimsFile;
   private FileConfiguration claimsConfig;
   private static final int ARENA_SPACING = 500;
   private static final int ARENA_RADIUS = 24;
   private static final int FLOOR_Y = 64;
   private final Map<UUID, List<EdgeMenu.TravelPoint>> playerTravelPoints = new ConcurrentHashMap<>();
   private final Map<UUID, EdgeMenu.HotkeyMode> playerHotkeys = new ConcurrentHashMap<>();
   private final Map<EdgeMenu.DuelMode, Queue<UUID>> duelQueues = new HashMap<>();
   private final Map<UUID, EdgeMenu.SavedPlayerState> savedStates = new HashMap<>();
   private final Map<UUID, EdgeMenu.DuelInvite> pendingDuelInvites = new HashMap<>();
   private final Map<UUID, EdgeMenu.DuelStats> playerDuelStats = new ConcurrentHashMap<>();
   private final Map<UUID, String> rankCache = new ConcurrentHashMap<>();
   private final Map<UUID, EdgeMenu.ActiveDuel> activeDuels = new HashMap<>();
   private final Map<UUID, Long> dailyClaims = new HashMap<>();
   private final Set<UUID> welcomeClaimedPlayers = ConcurrentHashMap.newKeySet();
   private final List<UUID> uniquePlayerJoinOrder = new CopyOnWriteArrayList<>();
   private final Map<UUID, Set<EdgeMenu.WingType>> ownedWings = new ConcurrentHashMap<>();
   private final Map<UUID, EdgeMenu.WingType> activeWings = new ConcurrentHashMap<>();
   private World duelWorld;
   public static final String LEADERBOARD_GUI_TITLE = ChatColor.translateAlternateColorCodes('&', "&8\ud83c\udfc6 &x&6&3&6&6&F&1&lLİDERLİK TABLOSU & EN İYİLER");
   public static final String TOP_BALANCE_GUI_TITLE = ChatColor.translateAlternateColorCodes('&', "&8\ud83d\udcb0 &x&6&3&6&6&F&1&lEN ZENGİNLER (TOP 10)");
   public static final String TOP_POINTS_GUI_TITLE = ChatColor.translateAlternateColorCodes('&', "&8\ud83d\udc8e &x&6&3&6&6&F&1&lEDGEPUAN SIRALAMASI (TOP 10)");
   public static final String TOP_DUEL_GUI_TITLE = ChatColor.translateAlternateColorCodes('&', "&8⚔️ &x&6&3&6&6&F&1&lDÜELLO ŞAMPİYONLARI (TOP 10)");
   public static final String TOP_KILLS_GUI_TITLE = ChatColor.translateAlternateColorCodes('&', "&8☠️ &x&6&3&6&6&F&1&lEN ÇOK ÖLDÜRME (TOP 10)");
   public static final String TOP_TEAMS_GUI_TITLE = ChatColor.translateAlternateColorCodes('&', "&8\ud83d\udee1️ &x&6&3&6&6&F&1&lEN GÜÇLÜ TAKIMLAR (TOP 10)");
   public static final String APPEARANCE_GUI_TITLE = ChatColor.translateAlternateColorCodes('&', "&8\ud83c\udfa8 &8&lGÖRÜNÜM AYARLARI");
   public static final String COSMETICS_PETS_TITLE = ChatColor.translateAlternateColorCodes('&', "&8\ud83c\udfad &8&lKOZMETİK, PET & KANATLAR");
   private Location activeAirdropLocation = null;
   private ArmorStand activeAirdropHolo = null;
   private final Map<String, EdgeMenu.QuestDef> allQuests = new LinkedHashMap<>();
   private final Map<UUID, Map<String, Integer>> playerQuestProgress = new HashMap<>();
   private final Map<UUID, Set<String>> playerCompletedQuests = new HashMap<>();
   private final Map<String, EdgeMenu.StockAsset> stockAssets = new LinkedHashMap<>();
   private final Map<UUID, Map<String, Integer>> playerPortfolios = new HashMap<>();
   public static final String STOCKS_GUI_TITLE = ChatColor.translateAlternateColorCodes('&', "&8\ud83d\udcc8 &8&lDİNAMİK BORSA & ŞİRKETLER");
   public static final String TEAM_GUI_TITLE = ChatColor.translateAlternateColorCodes('&', "&8\ud83d\udee1️ &8&lTAKIM YÖNETİM PANELİ");
   private final Map<UUID, EdgeMenu.PetType> activePets = new ConcurrentHashMap<>();
   private final Map<UUID, ItemDisplay> petDisplays = new ConcurrentHashMap<>();
   private final Map<UUID, Set<EdgeMenu.PetType>> ownedPets = new ConcurrentHashMap<>();
   private final Map<UUID, EdgeMenu.KillEffect> activeKillEffects = new HashMap<>();
   private final Map<UUID, EdgeMenu.ArrowTrail> activeArrowTrails = new HashMap<>();
   private final Map<UUID, Long> dailyWheelSpins = new ConcurrentHashMap<>();
   private final Set<UUID> activeSpinners = ConcurrentHashMap.newKeySet();
   private final Map<UUID, Boolean> autoSmeltEnabled = new ConcurrentHashMap<>();
   private final Map<UUID, Boolean> magnetEnabled = new ConcurrentHashMap<>();
   private final Map<UUID, Boolean> hasteAuraEnabled = new ConcurrentHashMap<>();
   private final Map<UUID, Boolean> hammer3x3Enabled = new ConcurrentHashMap<>();
   private final Map<String, EdgeMenu.LinkRequest> pendingLinkCodes = new ConcurrentHashMap<>();
   private final Map<UUID, UUID> linkedBedrockToJava = new ConcurrentHashMap<>();
   private final Map<UUID, String> linkedBedrockToJavaName = new ConcurrentHashMap<>();

   static String CFG(String anahtar, String varsayilan) {
      return org.bukkit.plugin.java.JavaPlugin.getProvidingPlugin(EdgeMenu.class).getConfig().getString(anahtar, varsayilan);
   }

   static void edgePaket(org.bukkit.entity.Player oyuncu, String url, String sha1) {
      if (url == null || url.isEmpty()) {
         oyuncu.sendMessage("§cKaynak paketi ayarlanmamış (config.yml → kaynak-paketi).");
         return;
      }
      if (sha1 == null || sha1.isEmpty()) oyuncu.setResourcePack(url); else oyuncu.setResourcePack(url, sha1);
   }

   static boolean KURUCU(String oyuncu) {
      if (oyuncu == null) return false;
      for (String k : org.bukkit.plugin.java.JavaPlugin.getProvidingPlugin(EdgeMenu.class).getConfig().getStringList("kurucular")) {
         if (k.equalsIgnoreCase(oyuncu)) return true;
      }
      return false;
   }

   static org.bukkit.entity.Player KURUCU_OYUNCU() {
      for (org.bukkit.entity.Player p : org.bukkit.Bukkit.getOnlinePlayers()) {
         if (KURUCU(p.getName())) return p;
      }
      return null;
   }

   public void onEnable() {
      this.saveDefaultConfig();
      this.getServer().getPluginManager().registerEvents(this, this);
      this.getServer().getMessenger().registerOutgoingPluginChannel(this, "BungeeCord");
      this.startWingsParticleEngine();
      if (this.getCommand("edgemenu") != null) {
         this.getCommand("edgemenu").setExecutor(this);
      }

      if (this.getCommand("duel") != null) {
         this.getCommand("duel").setExecutor(this);
      }

      if (this.getCommand("claim") != null) {
         this.getCommand("claim").setExecutor(this);
      }

      if (this.getCommand("unclaim") != null) {
         this.getCommand("unclaim").setExecutor(this);
      }

      if (this.getCommand("profil") != null) {
         this.getCommand("profil").setExecutor(this);
      }

      if (this.getCommand("claims") != null) {
         this.getCommand("claims").setExecutor(this);
      }

      if (this.getCommand("grimautoban") != null) {
         this.getCommand("grimautoban").setExecutor(this);
      }

      if (this.getCommand("gunluk") != null) {
         this.getCommand("gunluk").setExecutor(this);
      }

      if (this.getCommand("kasalar") != null) {
         this.getCommand("kasalar").setExecutor(this);
      }

      if (this.getCommand("airdrop") != null) {
         this.getCommand("airdrop").setExecutor(this);
      }

      if (this.getCommand("gorevler") != null) {
         this.getCommand("gorevler").setExecutor(this);
      }

      if (this.getCommand("borsa") != null) {
         this.getCommand("borsa").setExecutor(this);
      }

      if (this.getCommand("pet") != null) {
         this.getCommand("pet").setExecutor(this);
      }

      if (this.getCommand("kozmetik") != null) {
         this.getCommand("kozmetik").setExecutor(this);
      }

      if (this.getCommand("balik") != null) {
         this.getCommand("balik").setExecutor(this);
      }

      if (this.getCommand("ulasim") != null) {
         this.getCommand("ulasim").setExecutor(this);
      }

      if (this.getCommand("lobi") != null) {
         this.getCommand("lobi").setExecutor(this);
      }

      if (this.getCommand("kitpvp") != null) {
         this.getCommand("kitpvp").setExecutor(this);
      }

      this.loadStocks();
      this.startStockMarketEngine();
      this.startPetAuraEngine();
      this.loadQuests();
      (new BukkitRunnable() {
         public void run() {
            EdgeMenu.this.triggerAirdrop(false);
         }
      }).runTaskTimer(this, 12000L, 36000L);
      this.loadClaims();
      this.loadDuelStats();
      this.setupDuelWorld();
      if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
         new EdgeMenu.EdgePlaceholderExpansion(this).register();
      }

      this.getLogger().info("EdgeMenu v10.0 (4x9 Menü, Gelişmiş Düello & Gerçek Rütbeler) aktif edildi!");
   }

   public void onDisable() {
      this.saveClaims();
      this.saveDuelStats();
      this.saveQuests();
      this.saveStocks();

      for (ItemDisplay var2 : this.petDisplays.values()) {
         if (var2 != null && var2.isValid()) {
            var2.remove();
         }
      }

      this.petDisplays.clear();
   }

   private void loadClaims() {
      this.claimsFile = new File(this.getDataFolder(), "claims.yml");
      if (!this.claimsFile.exists()) {
         this.claimsFile.getParentFile().mkdirs();

         try {
            this.claimsFile.createNewFile();
         } catch (IOException var29) {
         }
      }

      this.claimsConfig = YamlConfiguration.loadConfiguration(this.claimsFile);
      if (this.claimsConfig.contains("claims")) {
         for (String var2 : this.claimsConfig.getConfigurationSection("claims").getKeys(false)) {
            String var3 = "claims." + var2;
            String var4 = this.claimsConfig.getString(var3 + ".owner");
            String var5 = this.claimsConfig.getString(var3 + ".ownerName", "Bilinmeyen");
            if (var4 != null) {
               EdgeMenu.ClaimData var6 = new EdgeMenu.ClaimData(UUID.fromString(var4), var5);
               var6.allowEntry = this.claimsConfig.getBoolean(var3 + ".allowEntry", true);
               var6.allowPvP = this.claimsConfig.getBoolean(var3 + ".allowPvP", false);
               var6.allowMobSpawn = this.claimsConfig.getBoolean(var3 + ".allowMobSpawn", false);
               var6.allowExplosions = this.claimsConfig.getBoolean(var3 + ".allowExplosions", false);

               for (String var9 : this.claimsConfig.getStringList(var3 + ".trusted")) {
                  try {
                     var6.trusted.add(UUID.fromString(var9));
                  } catch (Exception var28) {
                  }
               }

               this.claims.put(var2, var6);
            }
         }
      }

      this.dailyClaims.clear();
      if (this.claimsConfig.contains("daily_claims")) {
         for (String var39 : this.claimsConfig.getConfigurationSection("daily_claims").getKeys(false)) {
            try {
               UUID var45 = UUID.fromString(var39);
               long var49 = this.claimsConfig.getLong("daily_claims." + var39, 0L);
               this.dailyClaims.put(var45, var49);
            } catch (Exception var27) {
            }
         }
      }

      this.ownedPets.clear();
      if (this.claimsConfig.contains("owned_pets")) {
         for (String var40 : this.claimsConfig.getConfigurationSection("owned_pets").getKeys(false)) {
            try {
               UUID var46 = UUID.fromString(var40);
               var var50 = this.claimsConfig.getStringList("owned_pets." + var40);
               KeySetView var53 = ConcurrentHashMap.newKeySet();

               for (String var59 : (Iterable<String>) (Iterable<?>) (var50)) {
                  try {
                     var53.add(EdgeMenu.PetType.valueOf(var59));
                  } catch (Exception var26) {
                  }
               }

               this.ownedPets.put(var46, var53);
            } catch (Exception var32) {
            }
         }
      }

      this.welcomeClaimedPlayers.clear();
      if (this.claimsConfig.contains("welcome_claimed")) {
         for (String var41 : this.claimsConfig.getStringList("welcome_claimed")) {
            try {
               this.welcomeClaimedPlayers.add(UUID.fromString(var41));
            } catch (Exception var25) {
            }
         }
      }

      this.uniquePlayerJoinOrder.clear();
      if (this.claimsConfig.contains("unique_join_order")) {
         for (String var42 : this.claimsConfig.getStringList("unique_join_order")) {
            try {
               this.uniquePlayerJoinOrder.add(UUID.fromString(var42));
            } catch (Exception var24) {
            }
         }
      }

      this.ownedWings.clear();
      if (this.claimsConfig.contains("owned_wings")) {
         for (String var43 : this.claimsConfig.getConfigurationSection("owned_wings").getKeys(false)) {
            try {
               UUID var47 = UUID.fromString(var43);
               var var51 = this.claimsConfig.getStringList("owned_wings." + var43);
               KeySetView var54 = ConcurrentHashMap.newKeySet();

               for (String var60 : (Iterable<String>) (Iterable<?>) (var51)) {
                  try {
                     var54.add(EdgeMenu.WingType.valueOf(var60));
                  } catch (Exception var23) {
                  }
               }

               this.ownedWings.put(var47, var54);
            } catch (Exception var31) {
            }
         }
      }

      this.playerTravelPoints.clear();
      if (this.claimsConfig.contains("travel_points")) {
         for (String var44 : this.claimsConfig.getConfigurationSection("travel_points").getKeys(false)) {
            try {
               UUID var48 = UUID.fromString(var44);
               ArrayList var52 = new ArrayList();
               if (this.claimsConfig.isConfigurationSection("travel_points." + var44)) {
                  for (String var58 : this.claimsConfig.getConfigurationSection("travel_points." + var44).getKeys(false)) {
                     String var61 = "travel_points." + var44 + "." + var58;
                     String var62 = this.claimsConfig.getString(var61 + ".name", "Nokta");
                     String var63 = this.claimsConfig.getString(var61 + ".world", "world");
                     double var10 = this.claimsConfig.getDouble(var61 + ".x");
                     double var12 = this.claimsConfig.getDouble(var61 + ".y");
                     double var14 = this.claimsConfig.getDouble(var61 + ".z");
                     float var16 = (float)this.claimsConfig.getDouble(var61 + ".yaw", 0.0);
                     float var17 = (float)this.claimsConfig.getDouble(var61 + ".pitch", 0.0);
                     int var18 = this.claimsConfig.getInt(var61 + ".blockX", (int)var10);
                     int var19 = this.claimsConfig.getInt(var61 + ".blockY", (int)var12);
                     int var20 = this.claimsConfig.getInt(var61 + ".blockZ", (int)var14);
                     World var21 = Bukkit.getWorld(var63);
                     if (var21 == null && !Bukkit.getWorlds().isEmpty()) {
                        var21 = (World)Bukkit.getWorlds().get(0);
                     }

                     EdgeMenu.TravelPoint var22 = new EdgeMenu.TravelPoint(var48, var62, new Location(var21, var10, var12, var14, var16, var17), null);
                     var22.world = var63;
                     var22.blockX = var18;
                     var22.blockY = var19;
                     var22.blockZ = var20;
                     var52.add(var22);
                  }
               }

               this.playerTravelPoints.put(var48, var52);
            } catch (Exception var30) {
            }
         }
      }

      this.getLogger()
         .info(
            this.claims.size()
               + " adet claim, "
               + this.dailyClaims.size()
               + " adet gunluk odul, "
               + this.ownedPets.size()
               + " adet pet, "
               + this.ownedWings.size()
               + " adet kanat, "
               + this.playerTravelPoints.size()
               + " oyuncu ulasim kaydi yuklendi."
         );
   }

   public void saveClaims() {
      if (this.claimsConfig != null && this.claimsFile != null) {
         this.claimsConfig.set("claims", null);

         for (Entry var2 : this.claims.entrySet()) {
            String var3 = "claims." + (String)var2.getKey();
            EdgeMenu.ClaimData var4 = (EdgeMenu.ClaimData)var2.getValue();
            this.claimsConfig.set(var3 + ".owner", var4.owner.toString());
            this.claimsConfig.set(var3 + ".ownerName", var4.ownerName);
            this.claimsConfig.set(var3 + ".allowEntry", var4.allowEntry);
            this.claimsConfig.set(var3 + ".allowPvP", var4.allowPvP);
            this.claimsConfig.set(var3 + ".allowMobSpawn", var4.allowMobSpawn);
            this.claimsConfig.set(var3 + ".allowExplosions", var4.allowExplosions);
            ArrayList var5 = new ArrayList();

            for (UUID var7 : var4.trusted) {
               var5.add(var7.toString());
            }

            this.claimsConfig.set(var3 + ".trusted", var5);
         }

         this.claimsConfig.set("daily_claims", null);

         for (Entry var13 : this.dailyClaims.entrySet()) {
            this.claimsConfig.set("daily_claims." + ((UUID)var13.getKey()).toString(), var13.getValue());
         }

         this.claimsConfig.set("owned_pets", null);

         for (Entry var14 : this.ownedPets.entrySet()) {
            ArrayList var17 = new ArrayList();

            for (EdgeMenu.PetType var26 : (Iterable<EdgeMenu.PetType>) (Iterable<?>) ((Set)var14.getValue())) {
               var17.add(var26.name());
            }

            this.claimsConfig.set("owned_pets." + ((UUID)var14.getKey()).toString(), var17);
         }

         ArrayList var12 = new ArrayList();

         for (UUID var18 : this.welcomeClaimedPlayers) {
            var12.add(var18.toString());
         }

         this.claimsConfig.set("welcome_claimed", var12);
         ArrayList var16 = new ArrayList();

         for (UUID var23 : this.uniquePlayerJoinOrder) {
            var16.add(var23.toString());
         }

         this.claimsConfig.set("unique_join_order", var16);
         this.claimsConfig.set("owned_wings", null);

         for (Entry var24 : this.ownedWings.entrySet()) {
            ArrayList var27 = new ArrayList();

            for (EdgeMenu.WingType var31 : (Iterable<EdgeMenu.WingType>) (Iterable<?>) ((Set)var24.getValue())) {
               var27.add(var31.name());
            }

            this.claimsConfig.set("owned_wings." + ((UUID)var24.getKey()).toString(), var27);
         }

         this.claimsConfig.set("travel_points", null);

         for (Entry var25 : this.playerTravelPoints.entrySet()) {
            int var28 = 0;

            for (EdgeMenu.TravelPoint var32 : (Iterable<EdgeMenu.TravelPoint>) (Iterable<?>) ((java.util.List) ((java.util.Map.Entry) var25).getValue())) {
               String var8 = "travel_points." + ((UUID)var25.getKey()).toString() + ".pt_" + var28;
               this.claimsConfig.set(var8 + ".name", var32.name);
               this.claimsConfig.set(var8 + ".world", var32.world);
               this.claimsConfig.set(var8 + ".x", var32.x);
               this.claimsConfig.set(var8 + ".y", var32.y);
               this.claimsConfig.set(var8 + ".z", var32.z);
               this.claimsConfig.set(var8 + ".yaw", var32.yaw);
               this.claimsConfig.set(var8 + ".pitch", var32.pitch);
               this.claimsConfig.set(var8 + ".blockX", var32.blockX);
               this.claimsConfig.set(var8 + ".blockY", var32.blockY);
               this.claimsConfig.set(var8 + ".blockZ", var32.blockZ);
               var28++;
            }
         }

         try {
            this.claimsConfig.save(this.claimsFile);
         } catch (IOException var9) {
            this.getLogger().warning("Claimler ve veriler kaydedilirken hata: " + var9.getMessage());
         }
      }
   }

   public String getChunkKey(Chunk var1) {
      return var1.getWorld().getName() + ":" + var1.getX() + ":" + var1.getZ();
   }

   public EdgeMenu.ClaimData getClaim(Chunk var1) {
      return this.claims.get(this.getChunkKey(var1));
   }

   public List<String> getPlayerClaims(UUID var1) {
      ArrayList var2 = new ArrayList();

      for (Entry var4 : this.claims.entrySet()) {
         if (((EdgeMenu.ClaimData)var4.getValue()).owner.equals(var1)) {
            var2.add((String)var4.getKey());
         }
      }

      return var2;
   }

   public boolean isStaffOrOp(Player var1) {
      if (var1 == null) {
         return false;
      } else if (var1.isOp()) {
         return true;
      } else if (!var1.hasPermission("edgemenu.admin") && !var1.hasPermission("edgemenu.bypass") && !var1.hasPermission("*")) {
         String var2 = var1.getName().toLowerCase();
         if (!KURUCU(var2)) {
            String var3 = this.getPlayerRankName(var1).toLowerCase();
            return var3.contains("kurucu")
               || var3.contains("owner")
               || var3.contains("yonetici")
               || var3.contains("admin")
               || var3.contains("developer")
               || var3.contains("mimar")
               || var3.contains("mod")
               || var3.contains("rehber")
               || var3.contains("tester");
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   public boolean isSurvivalWorld(World var1) {
      if (var1 == null) {
         return false;
      } else {
         String var2 = var1.getName().toLowerCase();
         return var2.equals("world") || var2.equals("world_nether") || var2.equals("world_the_end");
      }
   }

   public boolean canBuild(Player var1, Block var2) {
      if (var1 == null || var2 == null) {
         return true;
      } else if (this.isStaffOrOp(var1)) {
         return true;
      } else {
         String var3 = var2.getWorld().getName().toLowerCase();
         if (var3.contains("duel")) {
            EdgeMenu.ActiveDuel var9 = this.activeDuels.get(var1.getUniqueId());
            if (var9 != null) {
               Material var5 = var2.getType();
               if (var5 != Material.BEDROCK && var5 != Material.BARRIER && var5 != Material.SEA_LANTERN) {
                  int var6 = var9.arenaId * 500;
                  int var7 = var2.getX();
                  int var8 = var2.getZ();
                  return var7 >= var6 - 24 && var7 <= var6 + 24 && var8 >= -24 && var8 <= 24;
               } else {
                  return false;
               }
            } else {
               return this.isStaffOrOp(var1);
            }
         } else if (!this.isSurvivalWorld(var2.getWorld())) {
            return this.isStaffOrOp(var1);
         } else {
            EdgeMenu.ClaimData var4 = this.getClaim(var2.getChunk());
            if (var4 == null) {
               return true;
            } else {
               return var4.owner.equals(var1.getUniqueId()) ? true : var4.trusted.contains(var1.getUniqueId());
            }
         }
      }
   }

   public int getMaxClaimsForPlayer(Player var1) {
      if (!var1.isOp() && !var1.hasPermission("edgemenu.claim.unlimited")) {
         String var2 = this.getPlayerRankName(var1).toLowerCase();
         if (var2.contains("kurucu")
            || var2.contains("owner")
            || var2.contains("yonetici")
            || var2.contains("admin")
            || var2.contains("tester")
            || var2.contains("mod")
            || var2.contains("rehber")
            || var2.contains("mimar")
            || var2.contains("developer")
            || var2.contains("yetkili")) {
            return -1;
         } else if (var2.contains("edgevip") || var1.hasPermission("edgemenu.claim.4")) {
            return 4;
         } else if (var2.contains("ultravip") || var1.hasPermission("edgemenu.claim.3")) {
            return 3;
         } else {
            return !var2.contains("vip") && !var1.hasPermission("edgemenu.claim.2") ? 1 : 2;
         }
      } else {
         return -1;
      }
   }

   public String getClaimLimitDisplay(Player var1) {
      int var2 = this.getMaxClaimsForPlayer(var1);
      return var2 == -1 ? "Sınırsız" : String.valueOf(var2);
   }

   private void setupDuelWorld() {
      try {
         this.duelWorld = Bukkit.getWorld("duel");
         if (this.duelWorld == null) {
            WorldCreator var1 = new WorldCreator("duel");
            var1.type(WorldType.FLAT);
            var1.generateStructures(false);
            this.duelWorld = var1.createWorld();
         }

         if (this.duelWorld != null) {
            this.buildArena(this.duelWorld, 0);
         }
      } catch (Exception var2) {
         this.getLogger().warning("Duel dunyasi baslatilirken hata: " + var2.getMessage());
      }
   }

   private void buildArena(World var1, int var2, EdgeMenu.DuelMode var3) {
      int var4 = var2 * 500;
      int var5 = var4 - 24;
      int var6 = var4 + 24;
      byte var7 = -24;
      byte var8 = 24;
      Material[] var9 = new Material[]{
         Material.STONE, Material.COBBLESTONE, Material.STONE_BRICKS, Material.CRACKED_STONE_BRICKS, Material.ANDESITE, Material.POLISHED_ANDESITE
      };
      int var10 = var3 == EdgeMenu.DuelMode.MACE ? 25 : 8;
      int var11 = var3 == EdgeMenu.DuelMode.MACE ? 26 : 14;

      for (int var12 = var5; var12 <= var6; var12++) {
         for (int var13 = var7; var13 <= var8; var13++) {
            var1.getBlockAt(var12, 63, var13).setType(Material.BEDROCK);
            if (var3 == EdgeMenu.DuelMode.AXE) {
               if (var12 != var5 && var12 != var6 && var13 != var7 && var13 != var8) {
                  if (Math.abs(var12 - var4) % 4 != 0 && Math.abs(var13) % 4 != 0) {
                     int var14 = Math.abs((var12 * 37 + var13 * 19) % var9.length);
                     var1.getBlockAt(var12, 64, var13).setType(var9[var14]);
                  } else {
                     var1.getBlockAt(var12, 64, var13).setType(Material.STONE_BRICKS);
                  }
               } else {
                  var1.getBlockAt(var12, 64, var13).setType(Material.POLISHED_ANDESITE);
               }
            } else if (var3 == EdgeMenu.DuelMode.MACE) {
               if (var12 != var5 && var12 != var6 && var13 != var7 && var13 != var8) {
                  if (Math.abs(var12 - var4) % 5 != 0 && Math.abs(var13) % 5 != 0) {
                     var1.getBlockAt(var12, 64, var13).setType(Material.COPPER_BLOCK);
                  } else {
                     var1.getBlockAt(var12, 64, var13).setType(Material.CHISELED_COPPER);
                  }
               } else {
                  var1.getBlockAt(var12, 64, var13).setType(Material.POLISHED_TUFF);
               }
            } else {
               var1.getBlockAt(var12, 64, var13).setType(Material.OBSIDIAN);
            }

            for (int var17 = 65; var17 <= 64 + var11; var17++) {
               var1.getBlockAt(var12, var17, var13).setType(Material.AIR);
            }

            if (var12 == var5 || var12 == var6 || var13 == var7 || var13 == var8) {
               for (int var18 = 65; var18 <= 64 + var10; var18++) {
                  var1.getBlockAt(var12, var18, var13).setType(Material.BARRIER);
               }
            }
         }
      }

      if (var3 == EdgeMenu.DuelMode.MACE) {
         for (int var15 = var5; var15 <= var6; var15++) {
            for (int var16 = var7; var16 <= var8; var16++) {
               var1.getBlockAt(var15, 64 + var10 + 1, var16).setType(Material.BARRIER);
            }
         }
      }

      var1.getBlockAt(var4 - 15, 64, -15).setType(Material.SEA_LANTERN);
      var1.getBlockAt(var4 + 15, 64, 15).setType(Material.SEA_LANTERN);
   }

   private void buildArena(World var1, int var2) {
      this.buildArena(var1, var2, EdgeMenu.DuelMode.CRYSTAL);
   }

   private void cleanArenaEntities(World var1, int var2) {
      if (var1 != null) {
         int var3 = var2 * 500;
         int var4 = var3 - 34;
         int var5 = var3 + 34;
         byte var6 = -34;
         byte var7 = 34;

         for (Entity var9 : var1.getEntities()) {
            if (!(var9 instanceof Player)) {
               Location var10 = var9.getLocation();
               if (var10.getX() >= var4 && var10.getX() <= var5 && var10.getZ() >= var6 && var10.getZ() <= var7) {
                  var9.remove();
               }
            }
         }
      }
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (var3.equalsIgnoreCase("grimautoban") || var3.equalsIgnoreCase("grimbankick")) {
         this.handleGrimAutoBan(var1, var4);
         return true;
      } else if (!var3.equalsIgnoreCase("edgerestoreclaims") && !var3.equalsIgnoreCase("restoreclaims") && !var3.equalsIgnoreCase("claimrestore")) {
         if (!(var1 instanceof Player var5)) {
            var1.sendMessage(ChatColor.RED + "Bu komut sadece oyuncular tarafindan kullanilabilir.");
            return true;
         } else if (var3.equalsIgnoreCase("oyuncular")
            || var3.equalsIgnoreCase("players")
            || var3.equalsIgnoreCase("online")
            || var3.equalsIgnoreCase("oyunculistesi")
            || var3.equalsIgnoreCase("liste")
            || var3.equalsIgnoreCase("onlineoyuncular")
            || var3.equalsIgnoreCase("listegui")
            || var3.equalsIgnoreCase("aktif")) {
            int var15 = 1;
            if (var4.length > 0) {
               try {
                  var15 = Integer.parseInt(var4[0]);
               } catch (Exception var11) {
               }
            }

            this.openPlayersListGUI(var5, var15);
            return true;
         } else if (var3.equalsIgnoreCase("menu") || var3.equalsIgnoreCase("edgemenu") || var3.equalsIgnoreCase("emenu")) {
            this.openMainMenu(var5);
            return true;
         } else if (var3.equalsIgnoreCase("nv")
            || var3.equalsIgnoreCase("fullbright")
            || var3.equalsIgnoreCase("fb")
            || var3.equalsIgnoreCase("gecegorus")
            || var3.equalsIgnoreCase("parlaklik")
            || var3.equalsIgnoreCase("nightvision")) {
            this.toggleNightVision(var5);
            return true;
         } else if (!var3.equalsIgnoreCase("takim")
            && !var3.equalsIgnoreCase("team")
            && !var3.equalsIgnoreCase("takimlar")
            && !var3.equalsIgnoreCase("teams")
            && !var3.equalsIgnoreCase("klan")) {
            if (var3.equalsIgnoreCase("pack") || var3.equalsIgnoreCase("kaynakpaketi")) {
               this.applyResourcePack(var5, EdgeMenu.ThemeMode.DARK);
               return true;
            } else if (var3.equalsIgnoreCase("tema") || var3.equalsIgnoreCase("theme")) {
               this.cycleTheme(var5);
               return true;
            } else if (var3.equalsIgnoreCase("duel") || var3.equalsIgnoreCase("duello") || var3.equalsIgnoreCase("1v1")) {
               var5.sendMessage(
                  ChatColor.translateAlternateColorCodes('&', "&6&lEDGEMC NETWORK &8» &e1v1 Düello ve PvP sistemi &c&lEdgePVP (PvP Sunucusu) &eüzerindedir!")
               );
               var5.sendMessage(ChatColor.translateAlternateColorCodes('&', "&a⚔ Düello atmak için PvP Sunucusuna aktarılıyorsunuz..."));
               this.sendPlayerToServer(var5, "kitpvp");
               var5.playSound(var5.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0F, 1.2F);
               return true;
            } else if (var3.equalsIgnoreCase("claim")) {
               this.handleClaimCommand(var5, var4);
               return true;
            } else if (var3.equalsIgnoreCase("unclaim")) {
               this.handleUnclaimCommand(var5);
               return true;
            } else if (var3.equalsIgnoreCase("profil") || var3.equalsIgnoreCase("profile") || var3.equalsIgnoreCase("p") || var3.equalsIgnoreCase("bilgi")) {
               this.handleProfileCommand(var5, var4);
               return true;
            } else if (var3.equalsIgnoreCase("claims")
               || var3.equalsIgnoreCase("claimayar")
               || var3.equalsIgnoreCase("claimgui")
               || var3.equalsIgnoreCase("arazilerim")) {
               this.openClaimsGUI(var5);
               return true;
            } else if (var3.equalsIgnoreCase("gunluk")
               || var3.equalsIgnoreCase("daily")
               || var3.equalsIgnoreCase("rewards")
               || var3.equalsIgnoreCase("odul")
               || var3.equalsIgnoreCase("gunlukkasa")
               || var3.equalsIgnoreCase("dailykey")
               || var3.equalsIgnoreCase("gunlukodul")
               || var3.equalsIgnoreCase("gunlukal")) {
               this.handleDailyReward(var5);
               return true;
            } else if (var3.equalsIgnoreCase("kasalar") || var3.equalsIgnoreCase("kasa") || var3.equalsIgnoreCase("crates") || var3.equalsIgnoreCase("crate")) {
               World var14 = Bukkit.getWorld("kasalar");
               if (var14 != null) {
                  var5.teleport(new Location(var14, 0.5, 201.0, 0.5, 0.0F, 0.0F));
                  var5.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &aKasalar alanına başarıyla ışınlandınız!"));
                  var5.playSound(var5.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0F, 1.0F);
               } else {
                  var5.performCommand("warp kasa");
               }

               return true;
            } else if (var3.equalsIgnoreCase("afk")
               || var3.equalsIgnoreCase("afkhavuzu")
               || var3.equalsIgnoreCase("afkbilgi")
               || var3.equalsIgnoreCase("afkalan")) {
               World var13 = Bukkit.getWorld("afk");
               if (var13 != null) {
                  var5.teleport(new Location(var13, 0.5, 65.0, 0.5, 0.0F, 0.0F));
               } else {
                  var5.performCommand("warp afk");
               }

               var5.sendMessage(
                  ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &aAFK Havuzuna ışınlandınız! Her 30 saniyede &b+10 EdgePuan &akazanacaksınız.")
               );
               var5.playSound(var5.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0F, 1.2F);
               return true;
            } else if (var3.equalsIgnoreCase("lobi") || var3.equalsIgnoreCase("hub") || var3.equalsIgnoreCase("lobby")) {
               this.sendPlayerToServer(var5, "lobby");
               var5.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &eLobi sunucusuna aktarılıyorsunuz..."));
               var5.playSound(var5.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0F, 1.2F);
               return true;
            } else if (var3.equalsIgnoreCase("kitpvp") || var3.equalsIgnoreCase("edgepvp") || var3.equalsIgnoreCase("pvp")) {
               this.sendPlayerToServer(var5, "kitpvp");
               var5.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &cEdgePVP (PvP Sunucusu) sunucusuna aktarılıyorsunuz..."));
               var5.playSound(var5.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0F, 1.2F);
               return true;
            } else if (var3.equalsIgnoreCase("ulasim")
               || var3.equalsIgnoreCase("hizligecis")
               || var3.equalsIgnoreCase("warps")
               || var3.equalsIgnoreCase("warp")
               || var3.equalsIgnoreCase("isinlanma")) {
               this.openQuickTravelGUI(var5);
               return true;
            } else if (var3.equalsIgnoreCase("airdrop")
               || var3.equalsIgnoreCase("havayardimi")
               || var3.equalsIgnoreCase("drop")
               || var3.equalsIgnoreCase("supplydrop")) {
               this.handleAirdropCommand(var5, var4);
               return true;
            } else if (var3.equalsIgnoreCase("gorevler")
               || var3.equalsIgnoreCase("gorev")
               || var3.equalsIgnoreCase("quests")
               || var3.equalsIgnoreCase("quest")
               || var3.equalsIgnoreCase("gorevpanel")) {
               this.openQuestsMainMenu(var5);
               return true;
            } else if (var3.equalsIgnoreCase("borsa")
               || var3.equalsIgnoreCase("stocks")
               || var3.equalsIgnoreCase("kripto")
               || var3.equalsIgnoreCase("hisse")
               || var3.equalsIgnoreCase("piyasa")) {
               var5.sendMessage(
                  ChatColor.translateAlternateColorCodes(
                     '&', "&x&6&3&6&6&F&1✦ &eBorsa sistemi kaldırılmıştır. Eşya alım-satımı ve ticaret için &a/ah &7veya &a/shop &ekullanabilirsiniz."
                  )
               );
               var5.playSound(var5.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1.0F, 1.0F);
               return true;
            } else if (var3.equalsIgnoreCase("pet") || var3.equalsIgnoreCase("pets") || var3.equalsIgnoreCase("petler") || var3.equalsIgnoreCase("yoldas")) {
               this.openPetGUI(var5);
               return true;
            } else if (var3.equalsIgnoreCase("kozmetik")
               || var3.equalsIgnoreCase("efektler")
               || var3.equalsIgnoreCase("efekt")
               || var3.equalsIgnoreCase("trails")
               || var3.equalsIgnoreCase("killeffects")
               || var3.equalsIgnoreCase("kozmetikler")) {
               this.openCosmeticsGUI(var5);
               return true;
            } else if (var3.equalsIgnoreCase("balik")
               || var3.equalsIgnoreCase("balikci")
               || var3.equalsIgnoreCase("balikpazari")
               || var3.equalsIgnoreCase("fishing")) {
               this.openFishingMarketGUI(var5);
               return true;
            } else if (var3.equalsIgnoreCase("esle")
               || var3.equalsIgnoreCase("link")
               || var3.equalsIgnoreCase("hesap")
               || var3.equalsIgnoreCase("linkaccount")
               || var3.equalsIgnoreCase("hesapesle")) {
               this.handleAccountLinkCommand(var5, var4);
               return true;
            } else if (var3.equalsIgnoreCase("kit") || var3.equalsIgnoreCase("kitler") || var3.equalsIgnoreCase("kits")) {
               this.handleKitCommand(var5, var4);
               return true;
            } else if (var3.equalsIgnoreCase("baslat")
               || var3.equalsIgnoreCase("start")
               || var3.equalsIgnoreCase("acilis")
               || var3.equalsIgnoreCase("serverstart")
               || var3.equalsIgnoreCase("lansman")) {
               this.handleBaslatCommand(var5);
               return true;
            } else if (var3.equalsIgnoreCase("site")
               || var3.equalsIgnoreCase("web")
               || var3.equalsIgnoreCase("website")
               || var3.equalsIgnoreCase("portal")
               || var3.equalsIgnoreCase("magaza")
               || var3.equalsIgnoreCase("webmagaza")) {
               var5.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
               var5.sendMessage(ChatColor.translateAlternateColorCodes('&', "&6&l\ud83c\udf10 EDGEMC RESMİ WEB SİTESİ & MAĞAZA"));
               var5.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● Web Portali: &e" + CFG("site", "https://ornek.com") + ""));
               var5.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● VIP & Kasa Mağazası: &a" + CFG("site", "https://ornek.com") + "/store"));
               var5.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● Oyuncu Sıralaması: &b" + CFG("site", "https://ornek.com") + "/leaderboard"));
               var5.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● Ceza / Ban Listesi: &c" + CFG("site", "https://ornek.com") + "/bans"));
               var5.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
               var5.playSound(var5.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1.0F, 1.5F);
               return true;
            } else if (var3.equalsIgnoreCase("rankshop") || var3.equalsIgnoreCase("rankmagaza")) {
               var5.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &eRütbe atlamak ve rütbe marketi için: &a/rank &7veya &a/menu"));
               var5.playSound(var5.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1.0F, 1.0F);
               return true;
            } else if (var3.equalsIgnoreCase("rehber")
               || var3.equalsIgnoreCase("guide")
               || var3.equalsIgnoreCase("nasiloynanir")
               || var3.equalsIgnoreCase("nasıloynanır")
               || var3.equalsIgnoreCase("egitim")
               || var3.equalsIgnoreCase("akademi")) {
               this.openRehberDashboard(var5);
               return true;
            } else if (var3.equalsIgnoreCase("cark")
               || var3.equalsIgnoreCase("rulet")
               || var3.equalsIgnoreCase("sanscarki")
               || var3.equalsIgnoreCase("sans")
               || var3.equalsIgnoreCase("spin")
               || var3.equalsIgnoreCase("wheel")
               || var3.equalsIgnoreCase("sansruleti")) {
               this.openWheelGUI(var5);
               return true;
            } else if (var3.equalsIgnoreCase("kazma")
               || var3.equalsIgnoreCase("ozelkazma")
               || var3.equalsIgnoreCase("hammer")
               || var3.equalsIgnoreCase("autosmelt")
               || var3.equalsIgnoreCase("madenci")
               || var3.equalsIgnoreCase("magnet")
               || var3.equalsIgnoreCase("pickaxe")) {
               this.openMinerGUI(var5);
               return true;
            } else if (!var3.equalsIgnoreCase("ihale")
               && !var3.equalsIgnoreCase("pazar")
               && !var3.equalsIgnoreCase("acikartirma")
               && !var3.equalsIgnoreCase("ihaleyap")) {
               this.openMainMenu(var5);
               return true;
            } else {
               if (var4.length == 0) {
                  var5.performCommand("ah");
               } else {
                  StringBuilder var12 = new StringBuilder("ah");

                  for (String var19 : var4) {
                     var12.append(" ").append(var19);
                  }

                  var5.performCommand(var12.toString());
               }

               return true;
            }
         } else {
            if (var4.length == 0) {
               this.openTeamGUI(var5);
            } else {
               StringBuilder var6 = new StringBuilder("edgeteams");

               for (String var10 : var4) {
                  var6.append(" ").append(var10);
               }

               var5.performCommand(var6.toString());
            }

            return true;
         }
      } else if (!var1.isOp() && !var1.hasPermission("edgemenu.admin")) {
         var1.sendMessage(ChatColor.RED + "Bu komutu kullanmak için yetkiniz yok.");
         return true;
      } else {
         this.restoreClaimBlocks(var1);
         return true;
      }
   }

   @EventHandler(
      priority = EventPriority.MONITOR
   )
   public void onPlayerToggleSneak(PlayerToggleSneakEvent var1) {
      if (var1.isSneaking()) {
         Player var2 = var1.getPlayer();
         if (!this.activeDuels.containsKey(var2.getUniqueId())) {
            EdgeMenu.HotkeyMode var3 = this.playerHotkeys.getOrDefault(var2.getUniqueId(), EdgeMenu.HotkeyMode.DOUBLE_SHIFT);
            if (var3 == EdgeMenu.HotkeyMode.DOUBLE_SHIFT) {
               long var4 = System.currentTimeMillis();
               Long var6 = this.lastSneakTime.get(var2.getUniqueId());
               if (var6 != null && var4 - var6 <= 450L) {
                  this.openMainMenu(var2);
                  var2.playSound(var2.getLocation(), Sound.UI_BUTTON_CLICK, 0.6F, 1.2F);
                  this.lastSneakTime.remove(var2.getUniqueId());
               } else {
                  this.lastSneakTime.put(var2.getUniqueId(), var4);
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = false
   )
   public void onPlayerSwapHandItems(PlayerSwapHandItemsEvent var1) {
      Player var2 = var1.getPlayer();
      if (!this.activeDuels.containsKey(var2.getUniqueId())) {
         EdgeMenu.HotkeyMode var3 = this.playerHotkeys.getOrDefault(var2.getUniqueId(), EdgeMenu.HotkeyMode.DOUBLE_SHIFT);
         if (var3 == EdgeMenu.HotkeyMode.F_KEY && var2.isSneaking()) {
            var1.setCancelled(true);
            this.openMainMenu(var2);
            var2.playSound(var2.getLocation(), Sound.UI_BUTTON_CLICK, 0.6F, 1.2F);
         }
      }
   }

   public boolean isHostileEntity(Entity var1) {
      return var1 == null
         ? false
         : var1 instanceof Monster
            || var1 instanceof Slime
            || var1 instanceof MagmaCube
            || var1 instanceof Ghast
            || var1 instanceof Phantom
            || var1 instanceof Shulker
            || var1 instanceof EnderDragon
            || var1 instanceof Wither
            || var1 instanceof Warden
            || var1 instanceof Hoglin
            || var1 instanceof Zoglin
            || var1 instanceof PiglinBrute
            || var1 instanceof Raider
            || var1 instanceof Witch
            || var1 instanceof Guardian;
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = false
   )
   public void onCreatureSpawn(CreatureSpawnEvent var1) {
      if (var1.getEntityType() == EntityType.PHANTOM) {
         var1.setCancelled(true);
      } else {
         if (this.isHostileEntity(var1.getEntity())) {
            EdgeMenu.ClaimData var2 = this.getClaim(var1.getLocation().getChunk());
            if (var2 != null && !var2.allowMobSpawn && var1.getSpawnReason() != SpawnReason.SPAWNER_EGG && var1.getSpawnReason() != SpawnReason.CUSTOM) {
               var1.setCancelled(true);
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = false
   )
   public void onEntityTarget(EntityTargetLivingEntityEvent var1) {
      if (var1.getTarget() instanceof Player && this.isHostileEntity(var1.getEntity())) {
         Player var2 = (Player)var1.getTarget();
         EdgeMenu.ClaimData var3 = this.getClaim(var2.getLocation().getChunk());
         if (var3 != null && !var3.allowMobSpawn) {
            var1.setCancelled(true);
            var1.setTarget(null);
            return;
         }

         String var4 = var2.getWorld().getName().toLowerCase();
         if (var4.equals("lobby") || var4.equals("kasalar") || var4.equals("afk") || var4.equals("duel")) {
            var1.setCancelled(true);
            var1.setTarget(null);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = false
   )
   public void onMobDamagePlayer(EntityDamageByEntityEvent var1) {
      if (var1.getEntity() instanceof Player) {
         Player var2 = (Player)var1.getEntity();
         EdgeMenu.ClaimData var3 = this.getClaim(var2.getLocation().getChunk());
         String var4 = var2.getWorld().getName().toLowerCase();
         boolean var5 = var4.equals("lobby") || var4.equals("kasalar") || var4.equals("afk") || var4.equals("duel");
         if (var3 != null && !var3.allowMobSpawn || var5) {
            Entity var6 = var1.getDamager();
            if (this.isHostileEntity(var6)) {
               var1.setCancelled(true);
               return;
            }

            if (var6 instanceof Projectile var7) {
               if (var7.getShooter() instanceof Entity && this.isHostileEntity((Entity)var7.getShooter())) {
                  var1.setCancelled(true);
                  return;
               }

               if (var7.getShooter() == null || !(var7.getShooter() instanceof Player)) {
                  var1.setCancelled(true);
                  return;
               }
            }

            if ((var6 instanceof Explosive || var6 instanceof TNTPrimed || var6 instanceof Fireball) && var3 != null && !var3.allowExplosions) {
               var1.setCancelled(true);
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = false
   )
   public void onMobExplosionDamage(EntityDamageEvent var1) {
      if (var1.getEntity() instanceof Player) {
         Player var2 = (Player)var1.getEntity();
         EdgeMenu.ClaimData var3 = this.getClaim(var2.getLocation().getChunk());
         if (var3 != null
            && (!var3.allowMobSpawn || !var3.allowExplosions)
            && (var1.getCause() == DamageCause.BLOCK_EXPLOSION || var1.getCause() == DamageCause.ENTITY_EXPLOSION)) {
            var1.setCancelled(true);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onAdvancementDone(PlayerAdvancementDoneEvent var1) {
      var1.message(null);
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = false
   )
   public void onNonSurvivalItemDrop(PlayerDropItemEvent var1) {
      if (!this.isSurvivalWorld(var1.getPlayer().getWorld()) && (!var1.getPlayer().isOp() || !this.adminBypassSet.contains(var1.getPlayer().getUniqueId()))) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = false
   )
   public void onNonSurvivalItemPickup(EntityPickupItemEvent var1) {
      if (!this.isSurvivalWorld(var1.getEntity().getWorld())) {
         if (var1.getEntity() instanceof Player) {
            Player var2 = (Player)var1.getEntity();
            if (!var2.isOp() || !this.adminBypassSet.contains(var2.getUniqueId())) {
               var1.setCancelled(true);
            }
         } else {
            var1.setCancelled(true);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = false
   )
   public void onNonSurvivalFoodChange(FoodLevelChangeEvent var1) {
      if (!this.isSurvivalWorld(var1.getEntity().getWorld())) {
         var1.setCancelled(true);
         var1.setFoodLevel(20);
      }
   }

   @EventHandler(
      priority = EventPriority.LOWEST
   )
   public void onBlockBreakLowest(BlockBreakEvent var1) {
      if (!this.canBuild(var1.getPlayer(), var1.getBlock())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = false
   )
   public void onBlockBreakHighest(BlockBreakEvent var1) {
      Block var2 = var1.getBlock();
      if (!this.canBuild(var1.getPlayer(), var2)) {
         var1.setCancelled(true);
         EdgeMenu.ClaimData var10 = this.getClaim(var2.getChunk());
         String var11 = var10 != null ? var10.ownerName : "Yetkili";
         var1.getPlayer().sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &c✖ Bu arazi &e" + var11 + " &cadına kayıtlıdır!"));
      } else {
         if (var2.getState() instanceof Sign) {
            for (Entry var4 : this.playerTravelPoints.entrySet()) {
               UUID var5 = (UUID)var4.getKey();
               List var6 = (List)var4.getValue();
               EdgeMenu.TravelPoint var7 = null;

               for (EdgeMenu.TravelPoint var9 : (Iterable<EdgeMenu.TravelPoint>) (Iterable<?>) (var6)) {
                  if (var9.world.equalsIgnoreCase(var2.getWorld().getName())
                     && var9.blockX == var2.getX()
                     && var9.blockY == var2.getY()
                     && var9.blockZ == var2.getZ()) {
                     var7 = var9;
                     break;
                  }
               }

               if (var7 != null) {
                  if (!var1.getPlayer().getUniqueId().equals(var5) && !var1.getPlayer().isOp() && !this.adminBypassSet.contains(var1.getPlayer().getUniqueId())
                     )
                   {
                     var1.setCancelled(true);
                     var1.getPlayer()
                        .sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &c✖ Bu tabela başka bir oyuncunun ulaşım noktasıdır!"));
                  } else {
                     var6.remove(var7);
                     this.saveClaims();
                     var1.getPlayer()
                        .sendMessage(
                           ChatColor.translateAlternateColorCodes(
                              '&', "&x&6&3&6&6&F&1✦ &e[ULAŞIM] noktası kaldırıldı: &6" + var7.name + " &7(Kalan hak: &a" + (3 - var6.size()) + "/3&7)"
                           )
                        );
                     var1.getPlayer().playSound(var2.getLocation(), Sound.BLOCK_ANVIL_BREAK, 0.8F, 1.2F);
                  }
                  break;
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = false
   )
   public void onPlayerTeleportClaimCheck(PlayerTeleportEvent var1) {
      if (var1.getTo() != null && var1.getTo().getWorld() != null) {
         Player var2 = var1.getPlayer();
         if (!this.isStaffOrOp(var2)) {
            TeleportCause var3 = var1.getCause();
            if (var3 == TeleportCause.ENDER_PEARL || var3 == TeleportCause.CHORUS_FRUIT || var3 == TeleportCause.DISMOUNT) {
               EdgeMenu.ClaimData var4 = this.getClaim(var1.getTo().getChunk());
               if (var4 != null && !var4.owner.equals(var2.getUniqueId()) && !var4.trusted.contains(var2.getUniqueId()) && !var4.allowEntry) {
                  var1.setCancelled(true);
                  var2.sendMessage(
                     ChatColor.translateAlternateColorCodes(
                        '&', "&x&6&3&6&6&F&1✦ &c✖ Bu claim arazisi yabancı girişine kapalıdır! (Ender İncisi / Nakarat Meyvesi engellendi)"
                     )
                  );
                  var2.playSound(var2.getLocation(), Sound.BLOCK_CHEST_LOCKED, 0.8F, 1.0F);
                  return;
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.LOWEST
   )
   public void onBlockPlaceLowest(BlockPlaceEvent var1) {
      if (!this.canBuild(var1.getPlayer(), var1.getBlockPlaced())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = false
   )
   public void onBlockPlaceHighest(BlockPlaceEvent var1) {
      if (!this.canBuild(var1.getPlayer(), var1.getBlockPlaced())) {
         var1.setCancelled(true);
         EdgeMenu.ClaimData var2 = this.getClaim(var1.getBlockPlaced().getChunk());
         String var3 = var2 != null ? var2.ownerName : "Yetkili";
         var1.getPlayer().sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &c✖ Bu arazi &e" + var3 + " &cadına kayıtlıdır!"));
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = false
   )
   public void onBucketEmpty(PlayerBucketEmptyEvent var1) {
      Block var2 = var1.getBlockClicked().getRelative(var1.getBlockFace());
      if (!this.canBuild(var1.getPlayer(), var2)) {
         var1.setCancelled(true);
         var1.getPlayer().sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &c✖ Bu arazide kova kullanamazsınız!"));
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = false
   )
   public void onBucketFill(PlayerBucketFillEvent var1) {
      if (!this.canBuild(var1.getPlayer(), var1.getBlockClicked())) {
         var1.setCancelled(true);
         var1.getPlayer().sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &c✖ Bu araziden sıvı alamazsınız!"));
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = false
   )
   public void onPlayerInteract(PlayerInteractEvent var1) {
      Player var2 = var1.getPlayer();
      if (!this.activeDuels.containsKey(var2.getUniqueId()) && !var2.getWorld().getName().toLowerCase().contains("duel")) {
         if (var1.getClickedBlock() != null) {
            String var3 = var1.getClickedBlock().getWorld().getName().toLowerCase();
            if (var3.contains("kasa") || var3.contains("lobby")) {
               return;
            }
         }

         if (var1.getAction() == Action.PHYSICAL && var1.getClickedBlock() != null) {
            if (var1.getClickedBlock().getType() == Material.FARMLAND && !this.canBuild(var1.getPlayer(), var1.getClickedBlock())) {
               var1.setCancelled(true);
            }
         } else {
            if (var1.getAction() == Action.RIGHT_CLICK_BLOCK && var1.getClickedBlock() != null) {
               Block var7 = var1.getClickedBlock();
               Material var4 = var7.getType();
               ItemStack var5 = var1.getItem();
               if (var5 != null) {
                  String var6 = var5.getType().name();
                  if ((
                        var6.contains("FLINT_AND_STEEL")
                           || var6.contains("SPAWN_EGG")
                           || var6.contains("BONE_MEAL")
                           || var6.contains("_HOE")
                           || var6.contains("_SHOVEL")
                           || var6.contains("_AXE")
                           || var6.contains("DYE")
                           || var6.contains("END_CRYSTAL")
                           || var6.contains("RESPAWN_ANCHOR")
                           || var6.contains("MINECART")
                           || var6.contains("BOAT")
                           || var6.contains("ARMOR_STAND")
                     )
                     && !this.canBuild(var1.getPlayer(), var7.getRelative(var1.getBlockFace()))) {
                     var1.setCancelled(true);
                     var1.getPlayer().sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &c✖ Bu arazide bu işlemi yapamazsınız!"));
                     return;
                  }
               }

               if ((
                     var4.name().contains("CHEST")
                        || var4.name().contains("DOOR")
                        || var4.name().contains("BUTTON")
                        || var4.name().contains("LEVER")
                        || var4.name().contains("FURNACE")
                        || var4.name().contains("SHULKER")
                        || var4.name().contains("BARREL")
                        || var4.name().contains("HOPPER")
                        || var4.name().contains("ANVIL")
                        || var4.name().contains("TRAPDOOR")
                        || var4.name().contains("GATE")
                        || var4.name().contains("BED")
                        || var4.name().contains("BEACON")
                        || var4.name().contains("BREWING")
                        || var4.name().contains("DROPPER")
                        || var4.name().contains("DISPENSER")
                        || var4.name().contains("SMOKER")
                        || var4.name().contains("BLAST_FURNACE")
                        || var4.name().contains("LECTERN")
                        || var4.name().contains("ENCHANTING")
                  )
                  && !this.canBuild(var1.getPlayer(), var7)) {
                  var1.setCancelled(true);
                  var1.getPlayer().sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &c✖ Bu eşyayı kullanma yetkiniz yok!"));
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = false
   )
   public void onArmorStandManipulate(PlayerArmorStandManipulateEvent var1) {
      if (!this.canBuild(var1.getPlayer(), var1.getRightClicked().getLocation().getBlock())) {
         var1.setCancelled(true);
         var1.getPlayer().sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &c✖ Bu arazide zırh askısını değiştiremezsiniz!"));
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = false
   )
   public void onHangingBreak(HangingBreakByEntityEvent var1) {
      if (var1.getRemover() instanceof Player) {
         Player var2 = (Player)var1.getRemover();
         if (!this.canBuild(var2, var1.getEntity().getLocation().getBlock())) {
            var1.setCancelled(true);
            var2.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &c✖ Bu arazide eşya çerçevesini kıramazsınız!"));
         }
      } else if (this.getClaim(var1.getEntity().getLocation().getChunk()) != null) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = false
   )
   public void onPlayerInteractEntity(PlayerInteractEntityEvent var1) {
      Player var2 = var1.getPlayer();
      if (!this.activeDuels.containsKey(var2.getUniqueId()) && !var2.getWorld().getName().toLowerCase().contains("duel")) {
         Entity var3 = var1.getRightClicked();
         String var4 = var3.getCustomName();
         if (var4 != null) {
            String var5 = ChatColor.stripColor(var4).toLowerCase();
            if (var5.contains("crystal") && (var5.contains("pvp") || var5.contains("duel") || var5.contains("düello"))) {
               var1.setCancelled(true);
               this.handleJoinDuelQueue(var2, EdgeMenu.DuelMode.CRYSTAL);
               return;
            }

            if (var5.contains("axe") && (var5.contains("pvp") || var5.contains("duel") || var5.contains("düello") || var5.contains("balta"))) {
               var1.setCancelled(true);
               this.handleJoinDuelQueue(var2, EdgeMenu.DuelMode.AXE);
               return;
            }

            if ((var5.contains("mace") || var5.contains("gürz") || var5.contains("gurz"))
               && (var5.contains("pvp") || var5.contains("duel") || var5.contains("düello"))) {
               var1.setCancelled(true);
               this.handleJoinDuelQueue(var2, EdgeMenu.DuelMode.MACE);
               return;
            }

            if (var5.contains("düello") || var5.contains("duello") || var5.contains("1v1")) {
               var1.setCancelled(true);
               this.openDuelModeSelectionGUI(var2);
               return;
            }

            if (var5.contains("ulaşım") || var5.contains("ulasim") || var5.contains("ışınlanma") || var5.contains("isinlanma")) {
               var1.setCancelled(true);
               this.openQuickTravelGUI(var2);
               return;
            }
         }

         if (!this.canBuild(var1.getPlayer(), var1.getRightClicked().getLocation().getBlock())) {
            String var6 = var1.getRightClicked().getType().name();
            if (var6.contains("ITEM_FRAME") || var6.contains("ARMOR_STAND") || var6.contains("CHEST_BOAT")) {
               var1.setCancelled(true);
               var1.getPlayer().sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &c✖ Bu eşyayla etkileşime giremezsiniz!"));
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = false
   )
   public void onEntityExplode(EntityExplodeEvent var1) {
      if (var1.getEntityType() != EntityType.TNT
         && var1.getEntityType() != EntityType.TNT_MINECART
         && (var1.getEntity() == null || var1.getEntity().getType() != EntityType.TNT)) {
         if (var1.getLocation().getWorld() != null && var1.getLocation().getWorld().getName().toLowerCase().contains("duel")) {
            var1.blockList()
               .removeIf(var0 -> var0.getType() == Material.BEDROCK || var0.getType() == Material.BARRIER || var0.getType() == Material.SEA_LANTERN);
         } else {
            var1.blockList().removeIf(var1x -> {
               EdgeMenu.ClaimData var2 = this.getClaim(var1x.getChunk());
               return var2 != null && !var2.allowExplosions;
            });
         }
      } else {
         var1.setCancelled(true);
         var1.blockList().clear();
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = false
   )
   public void onExplosionPrime(ExplosionPrimeEvent var1) {
      if (var1.getEntityType() == EntityType.TNT || var1.getEntityType() == EntityType.TNT_MINECART) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = false
   )
   public void onBlockExplode(BlockExplodeEvent var1) {
      if (var1.getBlock().getWorld().getName().toLowerCase().contains("duel")) {
         var1.blockList().removeIf(var0 -> var0.getType() == Material.BEDROCK || var0.getType() == Material.BARRIER || var0.getType() == Material.SEA_LANTERN);
      } else {
         var1.blockList().removeIf(var1x -> {
            EdgeMenu.ClaimData var2 = this.getClaim(var1x.getChunk());
            return var2 != null && !var2.allowExplosions;
         });
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onEntityDamage(EntityDamageEvent var1) {
      if (var1.getEntity() instanceof Player) {
         Player var2 = (Player)var1.getEntity();
         if (this.activeDuels.containsKey(var2.getUniqueId()) || var2.getWorld().getName().toLowerCase().contains("duel")) {
            return;
         }

         EdgeMenu.ClaimData var3 = this.getClaim(var2.getLocation().getChunk());
         if (var3 != null && var1.getCause() == DamageCause.FALL) {
            var1.setCancelled(true);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onPvPDamage(EntityDamageByEntityEvent var1) {
      if (var1.getEntity() instanceof Player) {
         Player var2 = (Player)var1.getEntity();
         if (var2.getWorld().getName().toLowerCase().contains("duel")) {
            EdgeMenu.ActiveDuel var6 = this.activeDuels.get(var2.getUniqueId());
            if (var6 == null) {
               var1.setCancelled(true);
               return;
            }

            Player var7 = this.getPlayerAttacker(var1.getDamager());
            if (var7 != null) {
               EdgeMenu.ActiveDuel var5 = this.activeDuels.get(var7.getUniqueId());
               if (var5 == null || var5 != var6) {
                  var1.setCancelled(true);
                  return;
               }
            }

            return;
         }

         if (var1.getDamager() instanceof Player) {
            Player var3 = (Player)var1.getDamager();
            EdgeMenu.ClaimData var4 = this.getClaim(var2.getLocation().getChunk());
            if (var4 != null && !var4.allowPvP) {
               var1.setCancelled(true);
               var3.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &a\ud83d\udee1 Bu claimli arazide PvP koruması aktiftir!"));
            }
         }
      }
   }

   private Player getPlayerAttacker(Entity var1) {
      if (var1 instanceof Player) {
         return (Player)var1;
      } else {
         return var1 instanceof Projectile var2 && var2.getShooter() instanceof Player ? (Player)var2.getShooter() : null;
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onPlayerMove(PlayerMoveEvent var1) {
      Player var2 = var1.getPlayer();
      Chunk var3 = var1.getFrom().getChunk();
      Chunk var4 = var1.getTo().getChunk();
      if (var3.getX() != var4.getX() || var3.getZ() != var4.getZ()) {
         String var5 = var2.getWorld().getName().toLowerCase();
         if (var5.contains("lobby") || var5.contains("afk") || var5.contains("kasa") || var5.contains("duel") || var5.contains("spawn") || var5.contains("rtp")
            )
          {
            return;
         }

         EdgeMenu.ClaimData var6 = this.getClaim(var4);
         if (var6 != null
            && !var6.allowEntry
            && !var6.owner.equals(var2.getUniqueId())
            && !var6.trusted.contains(var2.getUniqueId())
            && !this.isStaffOrOp(var2)) {
            Location var12 = var1.getFrom();
            Location var13 = var1.getTo();
            if (var13 != null) {
               Vector var15 = var12.toVector().subtract(var13.toVector()).normalize().multiply(0.6).setY(0.15);
               var2.setVelocity(var15);
            }

            var1.setTo(var1.getFrom());
            var2.sendMessage(
               ChatColor.translateAlternateColorCodes(
                  '&', "&x&6&3&6&6&F&1✦ &c✖ Bu arazi sahibi (&e" + var6.ownerName + "&c) yabancıların girişini KAPATMIŞTIR! (Özel Mülk)"
               )
            );
            var2.playSound(var2.getLocation(), Sound.BLOCK_CHEST_LOCKED, 0.8F, 1.0F);
            return;
         }

         String var7 = this.getChunkKey(var4);
         String var8 = this.lastChunkPos.get(var2.getUniqueId());
         if (!var7.equals(var8)) {
            this.lastChunkPos.put(var2.getUniqueId(), var7);
            if (var6 != null) {
               String var9 = this.getPlayerTeam(var6.owner);
               String var10 = var6.allowEntry ? "Giriş Açık" : "Özel Bölge";
               String var11;
               if (var9 != null && !var9.isEmpty()) {
                  var11 = ChatColor.YELLOW + "Takım: " + ChatColor.GOLD + var9 + ChatColor.YELLOW + " • " + var10 + " • Korumalı";
               } else {
                  var11 = ChatColor.YELLOW + var10 + " • Korumalı Bölge";
               }

               var2.sendTitle(ChatColor.GREEN + "✦ " + var6.ownerName + " Arazisi ✦", var11, 5, 30, 10);
            } else {
               String var14 = getTurkishBiome(var2.getLocation().getBlock().getBiome());
               var2.sendTitle(ChatColor.GRAY + "✦ Vahşi Doğa ✦", ChatColor.GOLD + "Biyom: " + var14 + " • Tehlikeli Bölge", 5, 25, 5);
            }
         }
      }
   }

   public String getPlayerTeam(UUID var1) {
      if (var1 == null) {
         return null;
      } else {
         File var2 = new File("plugins/EdgeTeams/teams.yml");
         if (var2.exists()) {
            try {
               YamlConfiguration var3 = YamlConfiguration.loadConfiguration(var2);

               for (String var5 : var3.getKeys(false)) {
                  String var6 = var3.getString(var5 + ".leader");
                  if (var6 != null && var6.equalsIgnoreCase(var1.toString())) {
                     return var5;
                  }

                  for (String var9 : var3.getStringList(var5 + ".members")) {
                     if (var9.equalsIgnoreCase(var1.toString())) {
                        return var5;
                     }
                  }
               }
            } catch (Exception var10) {
            }
         }

         Player var11 = Bukkit.getPlayer(var1);
         if (var11 != null && var11.isOnline()) {
            String var12 = this.getPlaceholder(var11, "%edgeteams_team%");
            if (var12 != null && !var12.isEmpty() && !var12.contains("%") && !var12.equalsIgnoreCase("Yok") && !var12.equalsIgnoreCase("Takım Yok")) {
               return var12;
            }
         }

         return null;
      }
   }

   public void openClaimsGUI(Player var1) {
      var var2 = this.getPlayerClaims(var1.getUniqueId());
      Chunk var3 = var1.getLocation().getChunk();
      EdgeMenu.ClaimData var4 = this.getClaim(var3);
      boolean var5 = this.isStaffOrOp(var1);
      boolean var6 = var4 != null && (var4.owner.equals(var1.getUniqueId()) || var5);
      Inventory var7 = Bukkit.createInventory(null, 27, CLAIMS_GUI_TITLE);
      ItemStack var8 = this.createItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);

      for (int var9 = 0; var9 < 27; var9++) {
         var7.setItem(var9, var8);
      }

      String var15 = this.getClaimLimitDisplay(var1);
      var7.setItem(
         4,
         this.createItem(
            Material.GRASS_BLOCK,
            "&x&6&3&6&6&F&1✦ &e&lArazileriniz & Bilgiler",
            Arrays.asList(
               "&7● Toplam Claim: &6" + var2.size() + " / " + var15 + " Chunk",
               "&7● Bulunduğunuz Chunk: &f[" + var3.getX() + ", " + var3.getZ() + "]",
               "&7● Bu Chunk Durumu: "
                  + (
                     var6
                        ? (var5 && !var4.owner.equals(var1.getUniqueId()) ? "&d[Yetkili Yönetimi: " + var4.ownerName + "]" : "&a[Sizin Claiminiz]")
                        : (var4 != null ? "&c[" + var4.ownerName + "]" : "&7[Vahşi Doğa]")
                  ),
               "",
               "&7Aşağıdaki butonlarla claiminizin güvenlik",
               "&7ve erişim ayarlarını yönetebilirsiniz."
            )
         )
      );
      boolean var10 = var6 ? var4.allowEntry : true;
      var7.setItem(
         10,
         this.createItem(
            var10 ? Material.OAK_DOOR : Material.IRON_DOOR,
            "&e&l\ud83d\udeaa Yabancı Giriş İzni",
            Arrays.asList(
               "&7Yabancı oyuncuların claim sınırlarınıza",
               "&7fiziksel olarak girmesini belirler.",
               "",
               "&7Mevcut Durum: " + (var10 ? "&a[● GİRİŞ SERBEST]" : "&c[○ GİRİŞ YASAK]"),
               "",
               var6 ? "&e▶ Tıkla: &fGiriş İznini Değiştir" : "&c✖ Sadece kendi claiminizdeyken değiştirilebilir"
            )
         )
      );
      boolean var11 = var6 ? var4.allowPvP : false;
      var7.setItem(
         12,
         this.createItem(
            Material.NETHERITE_SWORD,
            "&c&l⚔ Arazi İçi PvP İzni",
            Arrays.asList(
               "&7Claim sınırları içinde oyuncuların birbirine",
               "&7vurabilmesini belirler.",
               "",
               "&7Mevcut Durum: " + (var11 ? "&c[● PvP AÇIK]" : "&a[○ PvP KORUMALI / KAPALI]"),
               "",
               var6 ? "&e▶ Tıkla: &fPvP Durumunu Değiştir" : "&c✖ Sadece kendi claiminizdeyken değiştirilebilir"
            )
         )
      );
      boolean var12 = var6 ? var4.allowMobSpawn : false;
      var7.setItem(
         13,
         this.createItem(
            Material.ZOMBIE_HEAD,
            "&a&l\ud83e\udddf Canavar (Mob) Doğma İzni",
            Arrays.asList(
               "&7Zombi, creeper ve canavarların claim",
               "&7içinde doğmasını ve saldırmasını belirler.",
               "",
               "&7Mevcut Durum: " + (var12 ? "&c[● MOBLAR DOĞABİLİR]" : "&a[○ MOBLAR ENGELLİ]"),
               "",
               var6 ? "&e▶ Tıkla: &fMob Durumunu Değiştir" : "&c✖ Sadece kendi claiminizdeyken değiştirilebilir"
            )
         )
      );
      boolean var13 = var6 ? var4.allowExplosions : false;
      var7.setItem(
         14,
         this.createItem(
            Material.TNT,
            "&6&l\ud83d\udca5 Patlama Hasarı İzni",
            Arrays.asList(
               "&7TNT ve kristal patlamalarının claim",
               "&7içinde blok kırmasını belirler.",
               "",
               "&7Mevcut Durum: " + (var13 ? "&c[● PATLAMALAR HASAR VERİR]" : "&a[○ PATLAMALAR ENGELLİ]"),
               "",
               var6 ? "&e▶ Tıkla: &fPatlama İznini Değiştir" : "&c✖ Sadece kendi claiminizdeyken değiştirilebilir"
            )
         )
      );
      int var14 = var6 ? var4.trusted.size() : 0;
      var7.setItem(
         16,
         this.createItem(
            Material.PLAYER_HEAD,
            "&b&l\ud83d\udc65 Güvenilen Ortaklar (/claim trust)",
            Arrays.asList(
               "&7Arazinize ortak ekleyin veya yetki silin.",
               "&7● Mevcut Ortak Sayısı: &e" + var14 + " Kişi",
               "",
               "&7Ekleme: &f/claim trust <oyuncu>",
               "&7Silme: &f/claim untrust <oyuncu>",
               "",
               "&e▶ Tıkla: &fOrtak Listesini Chatte Gör"
            )
         )
      );
      var7.setItem(
         20,
         this.createItem(
            Material.COMPASS, "&a&l\ud83d\udccd Arazime Işınlan", Arrays.asList("&71. Claim arazinizin merkezine ışınlar.", "", "&e▶ Tıkla: &f/claim git")
         )
      );
      var7.setItem(
         22,
         this.createItem(
            Material.BARRIER,
            "&c&l\ud83d\uddd1️ Bu Chunk Claimini Kaldır",
            Arrays.asList(
               "&7Üzerinde bulunduğunuz chunk claimini siler.", "", var6 ? "&e▶ Tıkla: &cClaimi Kaldır (/unclaim)" : "&7Sahip olmadığınız yer silinemez"
            )
         )
      );
      var7.setItem(24, this.createItem(Material.ARROW, "&c&l\ud83d\udd19 Merkezi Menüye Dön", Arrays.asList("&7Ana EdgeMenu arayüzüne döner.")));
      var1.openInventory(var7);
      var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.6F, 1.2F);
   }

   private void handleProfileCommand(Player var1, String[] var2) {
      Object var3 = var1;
      if (var2.length > 0) {
         Player var4 = Bukkit.getPlayer(var2[0]);
         if (var4 != null) {
            var3 = var4;
         } else {
            OfflinePlayer var5 = Bukkit.getOfflinePlayer(var2[0]);
            if (var5 == null || !var5.hasPlayedBefore() && !var5.isOnline() && var5.getName() == null) {
               var1.sendMessage(ChatColor.RED + "Oyuncu bulunamadı: " + var2[0]);
               return;
            }

            var3 = var5;
         }
      }

      this.openProfileGUI(var1, (OfflinePlayer)var3);
   }

   public void openProfileGUI(Player var1, OfflinePlayer var2) {
      String var3 = var2.getName() != null ? var2.getName() : "Bilinmeyen";
      Inventory var4 = Bukkit.createInventory(null, 27, PROFILE_GUI_PREFIX + var3);
      this.openProfileTargets.put(var1.getUniqueId(), var2);
      ItemStack var5 = this.createItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);

      for (int var6 = 0; var6 < 27; var6++) {
         var4.setItem(var6, var5);
      }

      String var28 = this.getPlaceholder(var2, "%vault_eco_balance_formatted%");
      if (var28.isEmpty() || var28.contains("%")) {
         var28 = this.getPlaceholder(var2, "%edgefmt_balance%");
      }

      if (var28.isEmpty() || var28.contains("%")) {
         var28 = "0";
      }

      String var7 = this.getPlaceholder(var2, "%playerpoints_points%");
      if (var7.isEmpty() || var7.contains("%")) {
         var7 = this.getPlaceholder(var2, "%edgefmt_points%");
      }

      if (var7.isEmpty() || var7.contains("%")) {
         var7 = "0";
      }

      String var8 = this.getPlayerTeam(var2.getUniqueId());
      if (var8 == null || var8.isEmpty()) {
         var8 = "Takım Yok";
      }

      String var9 = this.getPlayerRank(var2);
      if (var9.isEmpty() || var9.contains("%")) {
         var9 = "Oyuncu";
      }

      int var10 = this.getPlayerClaims(var2.getUniqueId()).size();
      int var11 = var10 * 256;
      String var12 = var2.isOnline() && var2.getPlayer() != null ? this.getClaimLimitDisplay(var2.getPlayer()) : "5";
      int var13 = 0;
      int var14 = 0;
      int var15 = 0;

      try {
         var13 = var2.getStatistic(Statistic.PLAYER_KILLS);
         var14 = var2.getStatistic(Statistic.DEATHS);
         var15 = var2.getStatistic(Statistic.TRADED_WITH_VILLAGER);
      } catch (Exception var27) {
      }

      double var16 = var14 == 0 ? var13 : Math.round((double)var13 / var14 * 100.0) / 100.0;
      String var18 = var2.isOnline() ? "&aÇevrim İçi" : "&7Çevrim Dışı";
      ItemStack var19 = new ItemStack(Material.PLAYER_HEAD);
      SkullMeta var20 = (SkullMeta)var19.getItemMeta();
      if (var20 != null) {
         try {
            PlayerProfile var21 = Bukkit.createProfile(var3);
            var20.setPlayerProfile(var21);
         } catch (Throwable var26) {
            var20.setOwningPlayer(var2);
         }

         var20.setDisplayName(ChatColor.translateAlternateColorCodes('&', (var2.isOnline() ? "&a✦ &f&l" : "&7✦ &f&l") + var3 + " &7Profili"));
         var20.setLore(
            Arrays.asList(
               ChatColor.translateAlternateColorCodes('&', "&7● Durum: " + var18),
               ChatColor.translateAlternateColorCodes('&', "&7● Rütbe: &f" + var9),
               ChatColor.translateAlternateColorCodes('&', "&7● Takım: &e" + var8),
               ChatColor.translateAlternateColorCodes('&', "&7● Bakiye: &a" + var28 + " ₺"),
               ChatColor.translateAlternateColorCodes('&', "&7● EdgePuan: &b" + var7),
               ChatColor.translateAlternateColorCodes('&', "&7● Sunucu: &aEdgeSMP (1.20 - 1.21.x)")
            )
         );
         var19.setItemMeta(var20);
      }

      var4.setItem(4, var19);
      var4.setItem(
         10,
         this.createItem(
            Material.GOLD_INGOT,
            "&6&l\ud83d\udcb0 Ekonomi & Cüzdan",
            Arrays.asList(
               "&7● Bakiye (Para): &a" + var28 + " ₺",
               "&7● EdgePuan (Kasa Puanı): &b" + var7,
               "",
               "&7Sunucu içi alışveriş, pazar ve",
               "&7kasa açılımlarında kullanılır."
            )
         )
      );
      var4.setItem(
         12,
         this.createItem(
            Material.EMERALD,
            "&a&l\ud83d\udce6 Ticaret & Takas Geçmişi",
            Arrays.asList(
               "&7● Tamamlanan Ticaretler: &e" + var15 + " İşlem",
               "&7● Pazar & Market Durumu: &aAktif Tüccar",
               "&7● Güvenilirlik Derecesi: &f%100 Doğrulanmış",
               "",
               "&7Diğer oyuncularla güvenli ticaret",
               "&7için: &e/trade <oyuncu>"
            )
         )
      );
      var4.setItem(
         14,
         this.createItem(
            Material.GRASS_BLOCK,
            "&e&l\ud83c\udff0 Claim & Arazi Varlığı",
            Arrays.asList(
               "&7● Sahip Olunan: &6" + var10 + " / " + var12 + " Chunk",
               "&7● Toplam Korunan Alan: &f" + var11 + " Blok²",
               "&7● Korumalar: &aÖzel Bölge & Canavar & PvP Korumalı",
               "",
               var1.getUniqueId().equals(var2.getUniqueId()) ? "&e▶ Tıkla: &fClaim Yönetim Panelini Aç (/claims)" : "&7Arazilere Işınlanma: &f/claim git"
            )
         )
      );
      EdgeMenu.DuelStats var29 = this.getDuelStats(var2.getUniqueId());
      int var22 = var29.crystalWins + var29.axeWins + var29.maceWins;
      int var23 = var29.crystalLosses + var29.axeLosses + var29.maceLosses;
      double var24 = var23 == 0 ? var22 : Math.round((double)var22 / var23 * 100.0) / 100.0;
      var4.setItem(
         16,
         this.createItem(
            Material.NETHERITE_SWORD,
            "&c&l⚔ 1v1 Düello & PvP İstatistikleri",
            Arrays.asList(
               "&7● Genel Öldürme (Kills): &a" + var13,
               "&7● Genel Ölüm (Deaths): &c" + var14,
               "&7● Genel K/D: &e" + var16,
               "",
               "&d\ud83d\udd2e Crystal PvP:",
               " &7● Kazanma: &a" + var29.crystalWins + " Galibiyet",
               " &7● Kaybetme: &c" + var29.crystalLosses + " Mağlubiyet",
               "",
               "&6\ud83e\ude93 Axe PvP:",
               " &7● Kazanma: &a" + var29.axeWins + " Galibiyet",
               " &7● Kaybetme: &c" + var29.axeLosses + " Mağlubiyet",
               "",
               "&b\ud83c\udf2a️ Mace PvP:",
               " &7● Kazanma: &a" + var29.maceWins + " Galibiyet",
               " &7● Kaybetme: &c" + var29.maceLosses + " Mağlubiyet",
               "",
               "&f\ud83c\udfc6 Toplam Düello: &a" + var22 + " G &7/ &c" + var23 + " M &8(K/D: &e" + var24 + "&8)",
               "",
               var1.getUniqueId().equals(var2.getUniqueId()) ? "&e▶ Kendi düello geçmişini inceliyorsun." : "&a▶ Tıkla: &f1v1 Düello Teklifi Gönder!"
            )
         )
      );
      var4.setItem(
         20,
         this.createItem(
            Material.FEATHER,
            "&b&l\ud83c\udf10 Profili Web'de Paylaş",
            Arrays.asList("&7Bu oyuncunun profilini internette", "&7görüntülemek için özel web linki üretir.", "", "&e▶ Tıkla: &fWeb Linki Oluştur & Paylaş")
         )
      );
      var4.setItem(22, this.createItem(Material.ARROW, "&c&l\ud83d\udd19 Menüye Dön", Arrays.asList("&7Merkezi EdgeMenu arayüzüne döner.")));
      var1.openInventory(var4);
      var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.6F, 1.2F);
   }

   private void shareProfileToWeb(Player var1, OfflinePlayer var2) {
      String var3 = var2.getName() != null ? var2.getName() : "Oyuncu";
      final String var4 = "mc-" + UUID.randomUUID().toString().substring(0, 6);
      String var5 = var2.isOnline() ? this.getPlaceholder((Player)var2, "%vault_eco_balance_formatted%") : "0";
      if (var5.isEmpty() || var5.contains("%")) {
         var5 = "0";
      }

      String var6 = var2.isOnline() ? this.getPlaceholder((Player)var2, "%playerpoints_points%") : "0";
      if (var6.isEmpty() || var6.contains("%")) {
         var6 = "0";
      }

      String var7 = this.getPlayerTeam(var2.getUniqueId());
      if (var7 == null || var7.isEmpty()) {
         var7 = "Takım Yok";
      }

      String var8 = this.getPlayerRank(var2);
      if (var8.isEmpty() || var8.contains("%")) {
         var8 = "Oyuncu";
      }

      int var9 = this.getPlayerClaims(var2.getUniqueId()).size();
      int var10 = var9 * 256;
      int var11 = 0;
      int var12 = 0;
      int var13 = 0;

      try {
         var11 = var2.getStatistic(Statistic.PLAYER_KILLS);
         var12 = var2.getStatistic(Statistic.DEATHS);
         var13 = var2.getStatistic(Statistic.TRADED_WITH_VILLAGER);
      } catch (Exception var18) {
      }

      double var14 = var12 == 0 ? var11 : Math.round((double)var11 / var12 * 100.0) / 100.0;
      String var16 = new SimpleDateFormat("dd.MM.yyyy HH:mm").format(new Date());
      final String var17 = "<!DOCTYPE html>\n<html lang=\"tr\">\n<head>\n<meta charset=\"UTF-8\">\n<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n<title>"
         + var3
         + " | Origin Edge Minecraft Profili</title>\n<link rel=\"stylesheet\" href=\"https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css\">\n<style>\n:root { --bg: #0b0f19; --card: #111827; --border: #1f293d; --accent: #6366f1; --accent-glow: rgba(99,102,241,0.25); --text: #f3f4f6; --muted: #9ca3af; --green: #10b981; --gold: #f59e0b; }\n* { margin: 0; padding: 0; box-sizing: border-box; font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; }\nbody { background: var(--bg); color: var(--text); min-height: 100vh; display: flex; align-items: center; justify-content: center; padding: 20px; background-image: radial-gradient(circle at top, #1e1b4b 0%, var(--bg) 60%); }\n.profile-card { background: var(--card); border: 1px solid var(--border); border-radius: 20px; width: 100%; max-width: 480px; overflow: hidden; box-shadow: 0 25px 50px -12px rgba(0,0,0,0.5); position: relative; }\n.card-header { background: linear-gradient(135deg, #4f46e5, #7c3aed); padding: 32px 24px 60px; text-align: center; position: relative; }\n.avatar-wrap { position: absolute; bottom: -45px; left: 50%; transform: translateX(-50%); width: 90px; height: 90px; border-radius: 18px; border: 4px solid var(--card); background: #1e293b; overflow: hidden; box-shadow: 0 10px 25px rgba(0,0,0,0.4); }\n.avatar-wrap img { width: 100%; height: 100%; object-fit: cover; image-rendering: pixelated; }\n.card-body { padding: 55px 24px 24px; text-align: center; }\n.player-name { font-size: 24px; font-weight: 800; color: #fff; margin-bottom: 4px; display: flex; align-items: center; justify-content: center; gap: 8px; }\n.badge { display: inline-block; padding: 4px 12px; border-radius: 9999px; font-size: 12px; font-weight: 600; text-transform: uppercase; background: rgba(99,102,241,0.15); color: #818cf8; border: 1px solid rgba(99,102,241,0.3); margin-bottom: 20px; }\n.stats-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; margin-bottom: 24px; text-align: left; }\n.stat-box { background: rgba(255,255,255,0.03); border: 1px solid var(--border); border-radius: 12px; padding: 14px; }\n.stat-label { font-size: 11px; text-transform: uppercase; color: var(--muted); font-weight: 600; margin-bottom: 4px; display: flex; align-items: center; gap: 6px; }\n.stat-val { font-size: 17px; font-weight: 700; color: #fff; }\n.action-btn { width: 100%; background: linear-gradient(135deg, #6366f1, #4f46e5); color: #fff; border: none; padding: 14px; border-radius: 12px; font-weight: 700; font-size: 14px; cursor: pointer; display: flex; align-items: center; justify-content: center; gap: 8px; text-decoration: none; transition: all 0.2s; box-shadow: 0 4px 15px var(--accent-glow); }\n.action-btn:hover { transform: translateY(-2px); box-shadow: 0 8px 25px var(--accent-glow); }\n.footer-text { margin-top: 16px; font-size: 11px; color: var(--muted); }\n</style>\n</head>\n<body>\n<div class=\"profile-card\">\n  <div class=\"card-header\">\n    <h3 style=\"color:rgba(255,255,255,0.8); font-size:13px; text-transform:uppercase; letter-spacing:1.5px;\">Origin Edge Minecraft</h3>\n    <div class=\"avatar-wrap\"><img src=\"https://mc-heads.net/avatar/"
         + var3
         + "/128\" alt=\""
         + var3
         + "\"></div>\n  </div>\n  <div class=\"card-body\">\n    <div class=\"player-name\">"
         + var3
         + " <i class=\"fa-solid fa-circle-check\" style=\"color:var(--green); font-size:16px;\"></i></div>\n    <div class=\"badge\">"
         + var8.replaceAll("§[0-9a-fk-or]", "").trim()
         + "</div>\n    <div class=\"stats-grid\">\n      <div class=\"stat-box\"><div class=\"stat-label\"><i class=\"fa-solid fa-coins\" style=\"color:var(--gold);\"></i> Bakiye</div><div class=\"stat-val\">"
         + var5
         + " ₺</div></div>\n      <div class=\"stat-box\"><div class=\"stat-label\"><i class=\"fa-solid fa-gem\" style=\"color:#38bdf8;\"></i> EdgePuan</div><div class=\"stat-val\">"
         + var6
         + "</div></div>\n      <div class=\"stat-box\"><div class=\"stat-label\"><i class=\"fa-solid fa-shield-halved\" style=\"color:var(--green);\"></i> Claim Arazisi</div><div class=\"stat-val\">"
         + var9
         + " Chunk</div></div>\n      <div class=\"stat-box\"><div class=\"stat-label\"><i class=\"fa-solid fa-handshake\" style=\"color:#a855f7;\"></i> Ticaretler</div><div class=\"stat-val\">"
         + var13
         + " İşlem</div></div>\n      <div class=\"stat-box\"><div class=\"stat-label\"><i class=\"fa-solid fa-skull\" style=\"color:#ef4444;\"></i> Öldürme / Ölüm</div><div class=\"stat-val\">"
         + var11
         + " / "
         + var12
         + " (KDR: "
         + var14
         + ")</div></div>\n      <div class=\"stat-box\"><div class=\"stat-label\"><i class=\"fa-solid fa-users\" style=\"color:#fbbf24;\"></i> Takım</div><div class=\"stat-val\">"
         + var7.replaceAll("§[0-9a-fk-or]", "").trim()
         + "</div></div>\n    </div>\n    <a href=\"" + CFG("site", "https://ornek.com") + "\" class=\"action-btn\"><i class=\"fa-solid fa-gamepad\"></i> Sunucuya Katıl (" + CFG("sunucu-adresi", "oyna.ornek.com") + ")</a>\n    <div class=\"footer-text\">İşlem No: "
         + var4
         + " • Doğrulandı: "
         + var16
         + "</div>\n  </div>\n</div>\n</body>\n</html>";
      (new BukkitRunnable() {
         public void run() {
            try {
               File var1x = new File("/var/www/mc/p");
               if (!var1x.exists()) {
                  var1x.mkdirs();
               }

               File var2x = new File(var1x, var4 + ".html");
               FileWriter var3x = new FileWriter(var2x);
               var3x.write(var17);
               var3x.close();
            } catch (Exception var4x) {
               EdgeMenu.this.getLogger().warning("Web profili yazilirken hata: " + var4x.getMessage());
            }
         }
      }).runTaskAsynchronously(this);
      var1.closeInventory();
      var1.playSound(var1.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.0F);
      var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
      var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &a&lPROFİL WEB PAYLAŞIM LİNKİ HAZIRLANDI!"));
      var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● Oyuncu: &f" + var3));
      var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● Paylaşım Linki: &b" + CFG("profil-kisa-adres", "https://ornek.com/p/") + "" + var4));
      var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● Doğrudan Web: &e" + CFG("profil-adres", "https://ornek.com/p/") + "" + var4 + ".html"));
      var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
   }

   private void handleClaimCommand(Player var1, String[] var2) {
      String var3 = var1.getWorld().getName().toLowerCase();
      if (var2.length > 0) {
         String var4 = var2[0].toLowerCase();
         if (var4.equals("gui") || var4.equals("menu") || var4.equals("panel") || var4.equals("ayar") || var4.equals("ayarlar")) {
            this.openClaimsGUI(var1);
            return;
         }

         if (var4.equals("bypass") || var4.equals("adminbypass")) {
            if (!var1.isOp()) {
               var1.sendMessage(ChatColor.RED + "Bu komutu yalnızca sunucu yöneticileri kullanabilir.");
               return;
            }

            if (this.adminBypassSet.contains(var1.getUniqueId())) {
               this.adminBypassSet.remove(var1.getUniqueId());
               var1.sendMessage(ChatColor.RED + "✦ Admin Claim Koruması Kırma Modu: KAPALI");
            } else {
               this.adminBypassSet.add(var1.getUniqueId());
               var1.sendMessage(ChatColor.GREEN + "✦ Admin Claim Koruması Kırma Modu: AÇIK (Tüm claimleri düzenleyebilirsiniz)");
            }

            return;
         }

         if (var4.equals("git") || var4.equals("tp") || var4.equals("ev") || var4.equals("home")) {
            var var20 = this.getPlayerClaims(var1.getUniqueId());
            if (var20.isEmpty()) {
               var1.sendMessage(ChatColor.RED + "Henüz kayıtlı bir claiminiz bulunmuyor. Bulunduğunuz yerde /claim yazarak sahiplenebilirsiniz.");
               return;
            }

            int var25 = 1;
            if (var2.length >= 2) {
               try {
                  var25 = Integer.parseInt(var2[1]);
               } catch (NumberFormatException var14) {
                  var1.sendMessage(ChatColor.RED + "Geçersiz claim numarası! Örnek: /claim git 1");
                  return;
               }
            }

            if (var25 >= 1 && var25 <= var20.size()) {
               this.teleportToClaim(var1, (String)var20.get(var25 - 1), var25, var20.size());
               return;
            }

            var1.sendMessage(ChatColor.RED + "Geçersiz claim numarası! 1 ile " + var20.size() + " arasında bir sayı girin. Liste için: /claim list");
            return;
         }

         if (var2[0].matches("\\d+")) {
            int var19 = Integer.parseInt(var2[0]);
            var var24 = this.getPlayerClaims(var1.getUniqueId());
            if (var24.isEmpty()) {
               var1.sendMessage(ChatColor.RED + "Henüz kayıtlı bir claiminiz bulunmuyor.");
               return;
            }

            if (var19 >= 1 && var19 <= var24.size()) {
               this.teleportToClaim(var1, (String)var24.get(var19 - 1), var19, var24.size());
               return;
            }

            var1.sendMessage(ChatColor.RED + "Geçersiz claim numarası! 1 ile " + var24.size() + " arasında bir sayı girin. Liste için: /claim list");
            return;
         }

         if (var4.equals("list") || var4.equals("liste") || var4.equals("listele")) {
            var var18 = this.getPlayerClaims(var1.getUniqueId());
            if (var18.isEmpty()) {
               var1.sendMessage(ChatColor.RED + "Henüz kayıtlı herhangi bir claiminiz bulunmuyor.");
               return;
            }

            String var23 = this.getClaimLimitDisplay(var1);
            var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
            var1.sendMessage(
               ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &e&lSAHİP OLDUĞUNUZ ARAZİLER &7(Limit: &a" + var18.size() + " / " + var23 + "&7):")
            );

            for (int var28 = 0; var28 < var18.size(); var28++) {
               String var31 = (String)var18.get(var28);
               String[] var33 = var31.split(":");
               int var34 = Integer.parseInt(var33[1]);
               int var35 = Integer.parseInt(var33[2]);
               int var12 = var34 * 16 + 8;
               int var13 = var35 * 16 + 8;
               var1.sendMessage(
                  ChatColor.translateAlternateColorCodes(
                     '&',
                     " &e"
                        + (var28 + 1)
                        + ". &fChunk ["
                        + var34
                        + ", "
                        + var35
                        + "] &8• &7Konum: &aX: "
                        + var12
                        + ", Z: "
                        + var13
                        + " &8• &b/claim "
                        + (var28 + 1)
                        + " git"
                  )
               );
            }

            var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
            return;
         }

         if (var4.equals("trust") || var4.equals("guven") || var4.equals("ekle")) {
            if (var2.length < 2) {
               var1.sendMessage(ChatColor.RED + "Kullanım: /claim trust <oyuncu_adı>");
               return;
            }

            Player var17 = Bukkit.getPlayer(var2[1]);
            if (var17 == null) {
               var1.sendMessage(ChatColor.RED + "Oyuncu bulunamadı veya çevrim dışı.");
               return;
            }

            int var22 = 0;

            for (EdgeMenu.ClaimData var30 : this.claims.values()) {
               if (var30.owner.equals(var1.getUniqueId())) {
                  var30.trusted.add(var17.getUniqueId());
                  var22++;
               }
            }

            this.saveClaims();
            this.saveDuelStats();
            var1.sendMessage(
               ChatColor.translateAlternateColorCodes(
                  '&', "&x&6&3&6&6&F&1✦ &a" + var17.getName() + " &7adlı oyuncu " + var22 + " claiminize ortak olarak eklendi!"
               )
            );
            return;
         }

         if (var4.equals("untrust") || var4.equals("guvensil") || var4.equals("cikar")) {
            if (var2.length < 2) {
               var1.sendMessage(ChatColor.RED + "Kullanım: /claim untrust <oyuncu_adı>");
               return;
            }

            Player var16 = Bukkit.getPlayer(var2[1]);
            UUID var21 = var16 != null ? var16.getUniqueId() : null;
            if (var21 == null) {
               var1.sendMessage(ChatColor.RED + "Oyuncu bulunamadı.");
               return;
            }

            for (EdgeMenu.ClaimData var29 : this.claims.values()) {
               if (var29.owner.equals(var1.getUniqueId())) {
                  var29.trusted.remove(var21);
               }
            }

            this.saveClaims();
            this.saveDuelStats();
            var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &c" + var2[1] + " &7adlı oyuncunun claim yetkileri kaldırıldı!"));
            return;
         }
      }

      if (!var3.contains("lobby")
         && !var3.contains("afk")
         && !var3.contains("kasa")
         && !var3.contains("duel")
         && !var3.contains("spawn")
         && !var3.contains("rtp")) {
         Chunk var15 = var1.getLocation().getChunk();
         String var5 = this.getChunkKey(var15);
         EdgeMenu.ClaimData var6 = this.claims.get(var5);
         if (var6 != null) {
            if (var6.owner.equals(var1.getUniqueId())) {
               var1.sendMessage(ChatColor.YELLOW + "Bu chunk zaten sizin adınıza kayıtlıdır! Yönetim paneli için: /claims");
            } else {
               var1.sendMessage(ChatColor.RED + "Bu chunk zaten " + var6.ownerName + " adlı oyuncuya aittir!");
            }
         } else {
            var var7 = this.getPlayerClaims(var1.getUniqueId());
            int var8 = this.getMaxClaimsForPlayer(var1);
            if (var8 != -1 && var7.size() >= var8) {
               String var32 = this.getPlayerRankName(var1);
               var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
               var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &c&lCLAIM LİMİTİNİZE ULAŞTINIZ!"));
               var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● Rankınız: &a" + var32 + " &8(Maksimum: &e" + var8 + " Claim&8)"));
               var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● Mevcut Claimleriniz: &c" + var7.size() + " &7/ &e" + var8));
               var1.sendMessage(ChatColor.translateAlternateColorCodes('&', ""));
               var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &e▶ Daha fazla claim hakkı için rütbenizi yükseltebilirsiniz:"));
               var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "   &7▪ &fOyuncu: &e1 Claim   &7▪ &aVIP: &e2 Claim"));
               var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "   &7▪ &bUltraVIP: &e3 Claim &7▪ &dEdgeVIP: &e4 Claim"));
               var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "   &7▪ &6Yetkili / Üst: &aSınırsız"));
               var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
               var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.5F);
            } else {
               EdgeMenu.ClaimData var9 = new EdgeMenu.ClaimData(var1.getUniqueId(), var1.getName());
               this.claims.put(var5, var9);
               this.saveClaims();
               this.saveDuelStats();
               int var10 = this.getPlayerClaims(var1.getUniqueId()).size();
               String var11 = this.getClaimLimitDisplay(var1);
               var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
               var1.sendMessage(
                  ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &a&lCHUNK BAŞARIYLA CLAİMLENDİ! &8(Mevcut: &e" + var10 + " / " + var11 + "&8)")
               );
               var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● Koordinatlar: &fChunk [" + var15.getX() + ", " + var15.getZ() + "]"));
               var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● Claim Yönetim Paneli: &e/claims"));
               var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● Işınlanma: &e/claim " + var10 + " git"));
               var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
               var1.playSound(var1.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.0F);
            }
         }
      } else {
         var1.sendMessage(ChatColor.RED + "Bu dünyada claim oluşturamazsınız!");
      }
   }

   private void teleportToClaim(Player var1, String var2, int var3, int var4) {
      String[] var5 = var2.split(":");
      if (var5.length >= 3) {
         String var6 = var5[0];
         int var7 = Integer.parseInt(var5[1]);
         int var8 = Integer.parseInt(var5[2]);
         World var9 = Bukkit.getWorld(var6);
         if (var9 == null) {
            var1.sendMessage(ChatColor.RED + "Claimin bulunduğu dünya bulunamadı.");
         } else {
            int var10 = var7 * 16 + 8;
            int var11 = var8 * 16 + 8;
            int var12 = var9.getHighestBlockYAt(var10, var11);
            if (var12 <= 0) {
               var12 = 64;
            }

            Location var13 = new Location(var9, var10 + 0.5, ++var12, var11 + 0.5, var1.getLocation().getYaw(), var1.getLocation().getPitch());
            var1.teleport(var13);
            var1.playSound(var1.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0F, 1.1F);
            var1.sendTitle(ChatColor.GREEN + "✦ Claim #" + var3 + " ✦", ChatColor.YELLOW + "Arazinize başarıyla ışınlandınız!", 5, 30, 10);
            var1.sendMessage(
               ChatColor.translateAlternateColorCodes(
                  '&', "&x&6&3&6&6&F&1✦ &aClaim #" + var3 + " &7arazinize ışınlandınız! &8[X: " + var10 + ", Z: " + var11 + "]"
               )
            );
            if (var4 > 1) {
               var1.sendMessage(
                  ChatColor.translateAlternateColorCodes('&', "&7Diğer arazilerinize gitmek için: &e/claim <no> git &7(Tüm liste için: &b/claim list&7)")
               );
            }
         }
      }
   }

   private void handleUnclaimCommand(Player var1) {
      Chunk var2 = var1.getLocation().getChunk();
      String var3 = this.getChunkKey(var2);
      EdgeMenu.ClaimData var4 = this.claims.get(var3);
      if (var4 == null) {
         var1.sendMessage(ChatColor.RED + "Bu chunk sahipsizdir.");
      } else if (var4.owner.equals(var1.getUniqueId()) || var1.isOp() && this.adminBypassSet.contains(var1.getUniqueId())) {
         this.claims.remove(var3);
         this.saveClaims();
         this.saveDuelStats();
         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &cBu chunk üzerindeki claim başarıyla kaldırıldı."));
         var1.playSound(var1.getLocation(), Sound.BLOCK_ANVIL_BREAK, 0.7F, 1.2F);
      } else {
         var1.sendMessage(ChatColor.RED + "Bu claim size ait değildir!");
      }
   }

   public void openGuideBook(Player var1) {
      ItemStack var2 = new ItemStack(Material.WRITTEN_BOOK);
      BookMeta var3 = (BookMeta)var2.getItemMeta();
      if (var3 != null) {
         var3.setTitle("EdgeSMP Rehberi");
         var3.setAuthor("EdgeSMP");
         var3.setGeneration(Generation.ORIGINAL);
         var3.addPage(
            new String[]{
               ChatColor.translateAlternateColorCodes(
                  '&',
                  "&1&lEDGESMP SURVIVAL&r\n&8&m-------------------\n&0EdgeSMP dünyasına hoş geldiniz!\n\n&1● &2/menu &0- Merkezi Menü\n&1● &2/rtp &0- Rastgele Işınlan\n&1● &2/claim &0- Arazi Claimle\n&1● &2/profil &0- İstatistikler\n&1● &2/site &0- Web Portalı\n&1● &2/nv &0- Ultra Gece Görüşü\n\n&8Sayfaları çevirerek sistemleri keşfedin ➔"
               )
            }
         );
         var3.addPage(
            new String[]{
               ChatColor.translateAlternateColorCodes(
                  '&',
                  "&2&lARAZİ CLAIM & GÜVENLİK&r\n&8&m-------------------\n&2● &0Bulunduğunuz chunk'ı korumak için:\n&2➔ &a/claim\n\n&2● &0Claim Yönetim Paneli:\n&2➔ &a/claims\n\n&2● &0Arkadaş Yetkilendirme:\n&2➔ &a/claim yetki <oyuncu>\n\n&2● &4Güvenlik Kalkanı:&0 Dış chunklardan gelen tüm mob saldırıları ve patlamalar otomatik engellenir!"
               )
            }
         );
         var3.addPage(
            new String[]{
               ChatColor.translateAlternateColorCodes(
                  '&',
                  "&6&lEKONOMİ & İHALE EVİ&r\n&8&m-------------------\n&6● &2/ah &0veya &2/ihale&0:\nOyuncu pazarı ve ihale evi. İstediğiniz eşyayı satışa koyun veya teklif verin!\n\n&6● &eAlışveriş Komutları:&0\n&6➔ &2/shop&0: Sunucu Genel Marketi\n&6➔ &2/sell&0: Hızlı Eşya Satış Paneli\n&6➔ &2/trade <oyuncu>&0: Güvenli Takas\n&6➔ &2/takim banka&0: Klan Kasası"
               )
            }
         );
         var3.addPage(
            new String[]{
               ChatColor.translateAlternateColorCodes(
                  '&',
                  "&d&lPETLER & KANATLAR&r\n&8&m-------------------\n&d● &5/pet&0:\n3D Mini Ejderha (Kuvvet), Kaya Golemi (Direnç), Gölge Yarasası (Hız), Savaş Kurdu.\n\n&d● &5/kozmetik &0/ &5/kanat&0:\n5.000 EdgePuan sırt kanatları (Warden, Ejderha, Melek, Yıldırım, İblis).\n&8Tüm doku paketlerinde ve Bedrock'ta görünür!"
               )
            }
         );
         var3.addPage(
            new String[]{
               ChatColor.translateAlternateColorCodes(
                  '&',
                  "&9&lTAKIM & KLAN SİSTEMİ&r\n&8&m-------------------\n&9● &1/takim &0- Takım GUI Paneli\n&9● &1/takim kur <isim>&0: Klan kur\n&9● &1/takim davet <ad>&0: Üye çağır\n&9● &1/takim banka&0: Ortak kasa\n&9● &1/takim pvp&0: Dost ateşi ayarı\n&9● &1/takim us&0: Ortak karargah\n&9● &1/takim liste&0: Sıralama"
               )
            }
         );
         var3.addPage(
            new String[]{
               ChatColor.translateAlternateColorCodes(
                  '&',
                  "&c&lSAVAŞ & DÜELLO (PvP)&r\n&8&m-------------------\n&c● &4/duel <oyuncu>&0:\nNetherite Crystal PvP düellosu. Kazanan 200.000 ₺ büyük ödülü alır!\n\n&c● &4/bounty&0:\nKelle avcılığı ödülleri.\n\n&c● &4Yaşayan Silahlar&0:\nMob kestikçe seviye atlayan 1-5 Yıldızlı silahlar."
               )
            }
         );
         var3.addPage(
            new String[]{
               ChatColor.translateAlternateColorCodes(
                  '&',
                  "&e&lKASALAR & AFK HAVUZU&r\n&8&m-------------------\n&e● &6/kasalar &0- Kasa Alanı\nOrtak, Nadir, Efsanevi, Günlük ve Set Kasaları.\n\n&e● &6/gunluk&0: 24 saatte bir bedava kasa anahtarı!\n\n&e● &6/afk &0veya &6[AFK] Tabelası&0:\nAFK Havuzunda kalarak her 30 saniyede &b+10 EdgePuan &0kazanın!"
               )
            }
         );
         var3.addPage(
            new String[]{
               ChatColor.translateAlternateColorCodes(
                  '&',
                  "&3&lGÖREVLER & BALIKÇILIK&r\n&8&m-------------------\n&3● &1/gorevler&0:\nMadencilik, avcılık ve tarım görevleriyle EdgePuan ve bakiye kazanın.\n\n&3● &1/balik&0:\n&1● &2/ulasim &0- Hızlı Ulaşım\n&1● &2/takim &0- Takım Sistemi\n\n&8Sonraki sayfa için çevirin ▶"
               )
            }
         );
         var2.setItemMeta(var3);
         var1.openBook(var2);
         var1.playSound(var1.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 1.0F, 1.0F);
      } else {
         var1.sendMessage(ChatColor.RED + "Rehber kitabı açılamadı!");
      }
   }

   public void sendPlayerToServer(Player var1, String var2) {
      if (var1 != null && var1.isOnline()) {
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
   }

   public void openQuickTravelGUI(Player var1) {
      Inventory var2 = Bukkit.createInventory(null, 54, ChatColor.translateAlternateColorCodes('&', "&8⚡ &x&6&3&6&6&F&1&lHIZLI ULAŞIM MERKEZİ"));
      ItemStack var3 = this.createItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);

      for (int var4 = 0; var4 < 54; var4++) {
         var2.setItem(var4, var3);
      }

      var2.setItem(
         10,
         this.createItem(
            Material.ENDER_EYE, "&b&l\ud83c\udf10 Lobi Sunucusu", Arrays.asList("&7Ana lobi & geçiş merkezine aktarıl.", "", "&a▶ Tıkla: &fLobiye Geç (/lobi)")
         )
      );
      var2.setItem(
         11,
         this.createItem(
            Material.IRON_SWORD,
            "&c&l⚔️ EdgePVP (PvP Sunucusu)",
            Arrays.asList("&71v1 düellolar, özel kitler ve arena!", "", "&a▶ Tıkla: &fEdgePVP'ye Geç (/pvp)")
         )
      );
      var2.setItem(
         12,
         this.createItem(
            Material.LODESTONE,
            "&a&l\ud83c\udff0 EdgeSMP Ana Spawn",
            Arrays.asList("&7Survival ana doğuş ve ticaret noktası.", "", "&a▶ Tıkla: &fSpawna Işınlan (/spawn)")
         )
      );
      var2.setItem(
         14,
         this.createItem(
            Material.CHEST,
            "&d&l\ud83c\udf81 Kasalar Alanı",
            Arrays.asList("&7Kasa açılımları ve ödül sandıkları.", "", "&a▶ Tıkla: &fKasalara Işınlan (/kasalar)")
         )
      );
      var2.setItem(
         15,
         this.createItem(
            Material.WATER_BUCKET,
            "&e&l\ud83d\udecc AFK Havuzu",
            Arrays.asList("&7AFK kalarak her 30 saniyede &b+10 EP &7kazan.", "", "&a▶ Tıkla: &fAFK Havuzuna Git (/afk)")
         )
      );
      var2.setItem(
         16,
         this.createItem(
            Material.NETHERITE_SWORD,
            "&c&l⚔️ EdgePVP (1v1 Düello Arenası)",
            Arrays.asList("&7Crystal, Mace, Axe ve Bridge 1v1 düelloları!", "", "&a▶ Tıkla: &fDüello Sunucusuna Geç (/pvp)")
         )
      );
      var var9 = this.playerTravelPoints.getOrDefault(var1.getUniqueId(), new ArrayList<>());
      var2.setItem(
         28,
         this.createItem(
            Material.KNOWLEDGE_BOOK,
            "&6&l❓ Kişisel Ulaşım Tabelası Nedir?",
            Arrays.asList(
               "&7İstediğiniz yere bir tabela koyup",
               "&7ilk satıra &a[ULAŞIM] &7yazarak kendi",
               "&7ışınlanma noktanızı kaydedebilirsiniz!",
               "&8(İkinci satıra nokta adı yazabilirsiniz)",
               "",
               "&e● Maksimum Limit: &f3 Nokta",
               "&e● Kayıtlı Noktalarınız: &a" + var9.size() + " / 3"
            )
         )
      );

      for (int var5 = 0; var5 < 3; var5++) {
         int var6 = 30 + var5;
         if (var5 < var9.size()) {
            EdgeMenu.TravelPoint var7 = (EdgeMenu.TravelPoint)var9.get(var5);
            ItemStack var8 = this.createItem(
               Material.OAK_SIGN,
               "&a\ud83d\udccd &6&l" + var7.name,
               Arrays.asList(
                  "&7Dünya: &f" + var7.world,
                  "&7Konum: &aX: " + (int)var7.x + " Y: " + (int)var7.y + " Z: " + (int)var7.z,
                  "",
                  "&a▶ Sol Tık: &fBu noktaya ışınlan",
                  "&c▶ Sağ Tık: &fNoktayı menüden sil"
               )
            );
            var8 = this.addGlow(var8);
            var2.setItem(var6, var8);
         } else {
            var2.setItem(
               var6,
               this.createItem(
                  Material.GRAY_DYE,
                  "&8➕ &7Boş Ulaşım Noktası (" + (var5 + 1) + "/3)",
                  Arrays.asList(
                     "&7Henüz bir tabela kaydetmediniz.",
                     "",
                     "&7Tabela koyup ilk satıra &a[ULAŞIM]",
                     "&7yazarak buraya nokta ekleyin!",
                     "&8(Hak: " + var9.size() + "/3)"
                  )
               )
            );
         }
      }

      var2.setItem(
         34,
         this.createItem(
            Material.MAP,
            "&e&l\ud83d\uddfa️ Mevcut Konumunuz",
            Arrays.asList(
               "&7Dünya: &f" + var1.getWorld().getName(),
               "&7Koordinat: &aX: " + var1.getLocation().getBlockX() + " Y: " + var1.getLocation().getBlockY() + " Z: " + var1.getLocation().getBlockZ()
            )
         )
      );
      var2.setItem(48, this.createItem(Material.ARROW, "&a⬅ Ana Menüye Dön", Arrays.asList("&7Merkezi ana menüye döner.")));
      var2.setItem(49, this.createItem(Material.BARRIER, "&c&l❌ Kapat", Arrays.asList("&7Menüyü kapatır.")));
      var1.openInventory(var2);
      var1.playSound(var1.getLocation(), Sound.BLOCK_CHEST_OPEN, 1.0F, 1.2F);
   }

   public void openMainMenu(Player var1) {
      Inventory var2 = Bukkit.createInventory(null, 36, GUI_TITLE);
      ItemStack var3 = this.createItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);

      for (int var4 = 0; var4 < 36; var4++) {
         var2.setItem(var4, var3);
      }

      String var26 = this.getPlaceholder(var1, "%vault_eco_balance_formatted%");
      if (var26.isEmpty() || var26.contains("%")) {
         var26 = this.getPlaceholder(var1, "%edgefmt_balance%");
      }

      if (var26.isEmpty() || var26.contains("%")) {
         var26 = "0";
      }

      String var5 = this.getPlaceholder(var1, "%playerpoints_points%");
      if (var5.isEmpty() || var5.contains("%")) {
         var5 = this.getPlaceholder(var1, "%edgefmt_points%");
      }

      if (var5.isEmpty() || var5.contains("%")) {
         var5 = "0";
      }

      String var6 = this.getPlayerTeam(var1.getUniqueId());
      if (var6 == null || var6.isEmpty()) {
         var6 = "Takım Yok";
      }

      String var7 = this.getPlayerRank(var1);
      int var8 = this.getPlayerClaims(var1.getUniqueId()).size();
      String var9 = this.getClaimLimitDisplay(var1);
      ItemStack var10 = new ItemStack(Material.PLAYER_HEAD);
      SkullMeta var11 = (SkullMeta)var10.getItemMeta();
      if (var11 != null) {
         try {
            PlayerProfile var12 = Bukkit.createProfile(var1.getName());
            var11.setPlayerProfile(var12);
         } catch (Throwable var25) {
            var11.setOwningPlayer(var1);
         }

         var11.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &f&l" + var1.getName() + " &7Profili"));
         var11.setLore(
            Arrays.asList(
               ChatColor.translateAlternateColorCodes('&', "&7● Bakiye: &a" + var26 + " ₺"),
               ChatColor.translateAlternateColorCodes('&', "&7● EdgePuan: &b" + var5),
               ChatColor.translateAlternateColorCodes('&', "&7● Takım: &e" + var6),
               ChatColor.translateAlternateColorCodes('&', "&7● Rütbe: &f" + var7),
               ChatColor.translateAlternateColorCodes('&', "&7● Claim: &6" + var8 + " / " + var9 + " Chunk"),
               "",
               ChatColor.translateAlternateColorCodes('&', "&e▶ Tıkla: &aDetaylı Profilini Aç (/profil)")
            )
         );
         var10.setItemMeta(var11);
      }

      var2.setItem(4, var10);
      var2.setItem(
         10,
         this.createItem(
            Material.GOLDEN_SHOVEL,
            "&a&l\ud83c\udff0 Claim & Arazi Yönetimi",
            Arrays.asList("&7Arazinizin tüm güvenlik, izin ve", "&7erişim ayarlarını buradan yönetin.", "", "&a▶ Tıkla: &fClaim Ayarlarını Aç (/claims)")
         )
      );
      var2.setItem(
         11,
         this.createItem(
            Material.GOLD_BLOCK,
            "&6&l\ud83e\udd1d Ticaret & Pazar Merkezi",
            Arrays.asList(
               "&7Siparişler, İhale Evi, Oyuncu Pazarı,",
               "&7Takas ve Genel Market tek bir çatı altında!",
               "",
               "&7● &b\ud83d\udce6 Eşya Siparişi Ver & Al (/order)",
               "&7● &e\ud83c\udfdb️ İhale Evi & Açık Artırma (/ah)",
               "&7● &d\ud83d\udd04 Güvenli Oyuncu Takası (/trade)",
               "&7● &a\ud83c\udfea Sunucu Genel Marketi (/shop)",
               "&7● &6\ud83d\udcb0 Hızlı Eşya Satış Paneli (/sell)",
               "",
               "&a▶ Tıkla: &fTicaret Merkezini Aç"
            )
         )
      );
      long var27 = System.currentTimeMillis();
      long var14 = this.dailyClaims.getOrDefault(var1.getUniqueId(), 0L);
      long var16 = 86400000L;
      boolean var18 = var27 - var14 >= var16;
      if (var18) {
         var2.setItem(
            12,
            this.createItem(
               Material.ENDER_CHEST,
               "&d&l\ud83c\udf81 Kasalar Alanı & Günlük Ödül",
               Arrays.asList(
                  "&7Her 24 saatte bir ücretsiz ödülünü al!",
                  "&7Kasa açılımları için kasa alanına git.",
                  "",
                  "&8● &61x Günlük Kasa Anahtarı",
                  "&8● &a250 ₺ Bakiye & &b25 EdgePuan",
                  "",
                  "&e▶ Sol Tık: &aGünlük Ödülü Al (/gunluk)",
                  "&e▶ Sağ Tık: &dKasalar Alanına Git (/kasalar)"
               )
            )
         );
      } else {
         long var19 = var16 - (var27 - var14);
         long var21 = var19 / 3600000L;
         long var23 = var19 / 60000L % 60L;
         var2.setItem(
            12,
            this.createItem(
               Material.ENDER_CHEST,
               "&d&l\ud83c\udf81 Kasalar Alanı & Günlük Ödül",
               Arrays.asList("&7Günlük ödül: &e" + var21 + " saat " + var23 + " dk sonra", "", "&e▶ Tıkla: &dKasalar Alanına Git (/kasalar)")
            )
         );
      }

      var2.setItem(
         13,
         this.createItem(
            Material.NETHERITE_SWORD,
            "&c&l⚔️ EdgePVP (1v1 Düello Arenası)",
            Arrays.asList(
               "&7Crystal, Mace, Axe ve Bridge 1v1",
               "&7düelloları, turnuvalar ve sıralamalar!",
               "&7Özel boşluk dünyaları & anlık replay izleme.",
               "",
               "&a▶ Tıkla: &fPvP / Düello Sunucusuna Geç (/pvp)"
            )
         )
      );
      var2.setItem(
         14,
         this.createItem(
            Material.COMPASS,
            "&a&l⚡ Rastgele Işınlanma (RTP)",
            Arrays.asList("&7Vahşi doğada rastgele güvenli", "&7bir konuma ışınlanın.", "", "&e▶ Tıkla: &fRastgele Işınlan (/rtp)")
         )
      );
      var2.setItem(
         15,
         this.createItem(
            Material.SHIELD,
            "&b&l\ud83d\udee1️ Takım & Klan Yönetimi",
            Arrays.asList(
               "&7Takım kurun, arkadaşlarınızı toplayın,", "&7ortak banka, üs ve dost ateşi ayarları.", "", "&e▶ Tıkla: &fTakım Panelini Aç (/takim)"
            )
         )
      );
      var2.setItem(
         16,
         this.createItem(
            Material.WRITABLE_BOOK,
            "&e&l\ud83d\udcdc Görevler & İlerleme Paneli",
            Arrays.asList(
               "&7Madencilik, Avcılık ve Çiftçilik",
               "&7görevlerini yaparak para ve anahtar kazanın!",
               "",
               "&7● Ödüller: &aBakiye, EdgePuan & Kasa Anahtarı",
               "",
               "&e▶ Tıkla: &fGörevler Menüsünü Aç (/gorevler)"
            )
         )
      );
      var2.setItem(
         19,
         this.createItem(
            Material.BOOK,
            "&6&l\ud83d\udcdc Sunucu Rehberi & Kurallar",
            Arrays.asList("&7Sunucu kuralları, sistem rehberleri,", "&7komut listesi ve başlangıç bilgileri.", "", "&e▶ Tıkla: &fRehber Kitabını Aç (/rehber)")
         )
      );
      var2.setItem(
         20,
         this.createItem(
            Material.PLAYER_HEAD,
            "&a&l\ud83d\udc65 Oyuncular Listesi & Sıralama",
            Arrays.asList(
               "&7Sunucudaki tüm aktif ve kayıtlı", "&7oyuncuları, profillerini ve durumlarını gör.", "", "&e▶ Tıkla: &fOyuncu Listesini Aç (/oyuncular)"
            )
         )
      );
      var2.setItem(
         21,
         this.createItem(
            Material.FISHING_ROD,
            "&b&l\ud83c\udfa3 Balıkçılık & Borsa Pazarı",
            Arrays.asList(
               "&7Tuttuğunuz balıkları satın, anlık",
               "&7hisse/borsa dalgalanmalarından kazanç sağlayın!",
               "",
               "&e▶ Tıkla: &fBalıkçılık Pazarını Aç (/balikpazari)"
            )
         )
      );
      var2.setItem(
         22,
         this.createItem(
            Material.GOLDEN_HELMET,
            "&6&l\ud83c\udfc6 Sıralamalar & Liderlik Tablosu",
            Arrays.asList("&7En zenginler, Düello şampiyonları,", "&7Kills/KDR ve Takım liderlik tablosu!", "", "&e▶ Tıkla: &fLiderlik Tablosunu Aç (/top)")
         )
      );
      var2.setItem(
         23,
         this.createItem(
            Material.ELYTRA,
            "&d&l\ud83c\udfad Kozmetik, Pet & Sırt Kanatları",
            Arrays.asList(
               "&73D Savaş petleri, öldürme efektleri,",
               "&7ok izleri ve 5.000 EP efsanevi sırt kanatları!",
               "",
               "&7● Kanatlar: &3Warden&7, &5Ejderha&7, &fMelek&7, &bYıldırım&7, &4İblis",
               "",
               "&e▶ Tıkla: &fKozmetik Panelini Aç (/kozmetik)"
            )
         )
      );
      var var28 = this.playerTravelPoints.getOrDefault(var1.getUniqueId(), new ArrayList<>());
      var2.setItem(
         24,
         this.createItem(
            Material.RECOVERY_COMPASS,
            "&6&l⚡ Hızlı Ulaşım & Geçiş Merkezi",
            Arrays.asList(
               "&7Lobi, EdgePVP, Spawn, Kasalar, AFK ve",
               "&7özel [ULAŞIM] tabela noktalarınıza tek tıkla ulaşın!",
               "",
               "&e● Kişisel Ulaşım Noktalarınız: &a" + var28.size() + " / 3",
               "",
               "&a▶ Tıkla: &fHızlı Ulaşım Menüsünü Aç (/ulasim)"
            )
         )
      );
      var2.setItem(
         25,
         this.createItem(
            Material.COMPARATOR,
            "&e&l⚙️ Kişisel Ayarlar & Tercihler",
            Arrays.asList(
               "&7Kısayol tuşu, TPA modları, Engellenenler,", "&7Koyu/Açık Tema ve Gece Görüşü ayarları.", "", "&e▶ Tıkla: &fAyarlar Menüsünü Aç (/ayarlar)"
            )
         )
      );
      var2.setItem(
         31, this.createItem(Material.BARRIER, "&c&l❌ Menüyü Kapat", Arrays.asList("&7Menü arayüzünü kapatıp oyuna döner.", "", "&e▶ Tıkla: &fArayüzü Kapat"))
      );
      var1.openInventory(var2);
      var1.playSound(var1.getLocation(), Sound.BLOCK_CHEST_OPEN, 1.0F, 1.0F);
   }

   public void openPlayersListGUI(Player var1, int var2) {
      LinkedHashMap var3 = new LinkedHashMap();
      int var4 = 0;

      for (Player var6 : Bukkit.getOnlinePlayers()) {
         if ((!this.vanishedStaff.contains(var6.getUniqueId()) || this.isStaffOrOwner(var1)) && var6.getName() != null) {
            var3.put(var6.getName().toLowerCase(), var6);
            var4++;
         }
      }

      for (OfflinePlayer var8 : Bukkit.getOfflinePlayers()) {
         if (var8 != null && var8.getName() != null && !var8.getName().trim().isEmpty() && !var8.getName().startsWith(".")) {
            String var9 = var8.getName().toLowerCase();
            if (var3.containsKey(var9)) {
               OfflinePlayer var10 = (OfflinePlayer)var3.get(var9);
               if (!var10.isOnline()) {
                  if (KURUCU(var9)) {
                     String var11 = this.getPlayerTeam(var8.getUniqueId());
                     if ("EdgeSpor".equalsIgnoreCase(var11)) {
                        var3.put(var9, var8);
                     }
                  } else {
                     String var40 = this.getPlayerTeam(var10.getUniqueId());
                     String var12 = this.getPlayerTeam(var8.getUniqueId());
                     if ((var40 == null || var40.isEmpty()) && var12 != null && !var12.isEmpty()) {
                        var3.put(var9, var8);
                     } else if (var8.getLastPlayed() > var10.getLastPlayed()) {
                        var3.put(var9, var8);
                     }
                  }
               }
            } else {
               var3.put(var9, var8);
            }
         }
      }

      ArrayList var33 = new ArrayList(var3.values());
      byte var35 = 45;
      int var36 = var33.size();
      int var37 = Math.max(1, (int)Math.ceil((double)var36 / var35));
      if (var2 < 1) {
         var2 = 1;
      }

      if (var2 > var37) {
         var2 = var37;
      }

      String var38 = ChatColor.translateAlternateColorCodes('&', "&8» &x&6&3&6&6&F&1&lOYUNCULAR &8[" + var2 + "/" + var37 + "]");
      Inventory var39 = Bukkit.createInventory(null, 54, var38);
      ItemStack var41 = this.createItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);

      for (int var42 = 45; var42 < 54; var42++) {
         var39.setItem(var42, var41);
      }

      int var43 = (var2 - 1) * var35;
      int var13 = Math.min(var43 + var35, var36);

      for (int var14 = var43; var14 < var13; var14++) {
         OfflinePlayer var15 = (OfflinePlayer)var33.get(var14);
         int var16 = var14 - var43;
         boolean var17 = var15.isOnline();
         ItemStack var18 = new ItemStack(Material.PLAYER_HEAD);
         SkullMeta var19 = (SkullMeta)var18.getItemMeta();
         if (var19 != null) {
            String var20 = var15.getName() != null ? var15.getName() : "Oyuncu";

            try {
               PlayerProfile var21 = Bukkit.createProfile(var20);
               var19.setPlayerProfile(var21);
            } catch (Throwable var30) {
               var19.setOwningPlayer(var15);
            }

            String var44 = this.getPlaceholder(var15, "%vault_eco_balance_formatted%");
            if (var44.isEmpty() || var44.contains("%")) {
               var44 = this.getPlaceholder(var15, "%edgefmt_balance%");
            }

            if (var44.isEmpty() || var44.contains("%")) {
               var44 = "0";
            }

            String var22 = this.getPlaceholder(var15, "%playerpoints_points%");
            if (var22.isEmpty() || var22.contains("%")) {
               var22 = this.getPlaceholder(var15, "%edgefmt_points%");
            }

            if (var22.isEmpty() || var22.contains("%")) {
               var22 = "0";
            }

            String var23 = this.getPlayerRank(var15);
            String var24 = this.getPlayerTeam(var15.getUniqueId());
            if (var24 == null || var24.isEmpty()) {
               var24 = "Takım Yok";
            }

            EdgeMenu.DuelStats var25 = this.getDuelStats(var15.getUniqueId());
            ArrayList var26 = new ArrayList();
            if (var17 && var15.getPlayer() != null) {
               Player var45 = var15.getPlayer();
               int var28 = 0;

               try {
                  var28 = var45.getPing();
               } catch (Throwable var31) {
               }

               int var46 = (int)Math.round(var45.getHealth());
               var26.add(ChatColor.translateAlternateColorCodes('&', "&a● Durum: &aÇevrimiçi &8(&f" + var28 + " ms&8)"));
               var26.add(ChatColor.translateAlternateColorCodes('&', "&7● Rütbe: &f" + var23));
               var26.add(ChatColor.translateAlternateColorCodes('&', "&7● Bakiye: &a" + var44 + " ₺"));
               var26.add(ChatColor.translateAlternateColorCodes('&', "&7● EdgePuan: &b" + var22));
               var26.add(ChatColor.translateAlternateColorCodes('&', "&7● Takım: &e" + var24));
               var26.add(ChatColor.translateAlternateColorCodes('&', "&7● Can: &c" + var46 + "/20 ❤"));
               var26.add(ChatColor.translateAlternateColorCodes('&', "&d● Crystal PvP: &a" + var25.crystalWins + " G &7/ &c" + var25.crystalLosses + " M"));
               var26.add(ChatColor.translateAlternateColorCodes('&', "&6● Axe PvP: &a" + var25.axeWins + " G &7/ &c" + var25.axeLosses + " M"));
               var26.add(ChatColor.translateAlternateColorCodes('&', "&b● Mace PvP: &a" + var25.maceWins + " G &7/ &c" + var25.maceLosses + " M"));
               var26.add("");
               var26.add(ChatColor.translateAlternateColorCodes('&', "&e▶ Sol Tık: &aDetaylı Profili Aç (/profil)"));
               var26.add(ChatColor.translateAlternateColorCodes('&', "&e▶ Sağ Tık: &bIşınlanma İsteği Gönder (/tpa)"));
            } else {
               long var27 = System.currentTimeMillis() - var15.getLastPlayed();
               String var29;
               if (var15.getLastPlayed() <= 0L) {
                  var29 = "Bilinmiyor";
               } else if (var27 < 60000L) {
                  var29 = "Az önce";
               } else if (var27 < 3600000L) {
                  var29 = var27 / 60000L + " dakika önce";
               } else if (var27 < 86400000L) {
                  var29 = var27 / 3600000L + " saat önce";
               } else {
                  var29 = var27 / 86400000L + " gün önce";
               }

               var26.add(ChatColor.translateAlternateColorCodes('&', "&c● Durum: &cÇevrimdışı"));
               var26.add(ChatColor.translateAlternateColorCodes('&', "&7● Rütbe: &f" + var23));
               var26.add(ChatColor.translateAlternateColorCodes('&', "&7● Bakiye: &a" + var44 + " ₺"));
               var26.add(ChatColor.translateAlternateColorCodes('&', "&7● EdgePuan: &b" + var22));
               var26.add(ChatColor.translateAlternateColorCodes('&', "&7● Takım: &e" + var24));
               var26.add(ChatColor.translateAlternateColorCodes('&', "&7● Son Görülme: &e" + var29));
               var26.add(ChatColor.translateAlternateColorCodes('&', "&d● Crystal PvP: &a" + var25.crystalWins + " G &7/ &c" + var25.crystalLosses + " M"));
               var26.add(ChatColor.translateAlternateColorCodes('&', "&6● Axe PvP: &a" + var25.axeWins + " G &7/ &c" + var25.axeLosses + " M"));
               var26.add(ChatColor.translateAlternateColorCodes('&', "&b● Mace PvP: &a" + var25.maceWins + " G &7/ &c" + var25.maceLosses + " M"));
               var26.add("");
               var26.add(ChatColor.translateAlternateColorCodes('&', "&e▶ Sol Tık: &aDetaylı Profili Aç (/profil)"));
            }

            var19.setDisplayName(ChatColor.translateAlternateColorCodes('&', (var17 ? "&a✦ &f&l" : "&7✦ &f&l") + var20));
            var19.setLore(var26);
            var18.setItemMeta(var19);
         }

         var39.setItem(var16, var18);
      }

      if (var2 > 1) {
         var39.setItem(45, this.createItem(Material.ARROW, "&a◀ Önceki Sayfa &7(" + (var2 - 1) + ")", Arrays.asList("&7Önceki sayfadaki oyuncuları gösterir.")));
      }

      var39.setItem(
         48,
         this.createItem(
            Material.BEACON,
            "&e&l\ud83c\udf10 Sunucu Oyuncu Durumu",
            Arrays.asList(
               ChatColor.translateAlternateColorCodes('&', "&7● Çevrimiçi: &a" + var4 + " Oyuncu"),
               ChatColor.translateAlternateColorCodes('&', "&7● Toplam Kayıtlı: &f" + var36 + " Oyuncu"),
               ChatColor.translateAlternateColorCodes('&', "&7● Sayfa: &e" + var2 + " &7/ &e" + var37)
            )
         )
      );
      var39.setItem(49, this.createItem(Material.NETHER_STAR, "&a&l\ud83c\udfe0 Ana Menüye Dön", Arrays.asList("&7Merkezi oyun menüsünü açar (/menu).")));
      var39.setItem(50, this.createItem(Material.COMPASS, "&b&l\ud83d\udd04 Listeyi Yenile", Arrays.asList("&7Oyuncu listesini günceller.")));
      if (var2 < var37) {
         var39.setItem(
            53, this.createItem(Material.ARROW, "&aSonraki Sayfa ▶ &7(" + (var2 + 1) + ")", Arrays.asList("&7Sonraki sayfadaki oyuncuları gösterir."))
         );
      }

      var1.openInventory(var39);
      var1.playSound(var1.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 0.8F, 1.2F);
   }

   private List<OfflinePlayer> getUniqueOfflinePlayers() {
      LinkedHashMap var1 = new LinkedHashMap();

      for (Player var3 : Bukkit.getOnlinePlayers()) {
         if (var3.getName() != null && !var3.getName().startsWith(".")) {
            var1.put(var3.getName().toLowerCase(), var3);
         }
      }

      for (OfflinePlayer var5 : Bukkit.getOfflinePlayers()) {
         if (var5 != null && var5.getName() != null && !var5.getName().trim().isEmpty() && !var5.getName().startsWith(".")) {
            String var6 = var5.getName().toLowerCase();
            if (var1.containsKey(var6)) {
               OfflinePlayer var7 = (OfflinePlayer)var1.get(var6);
               if (!var7.isOnline()) {
                  if (KURUCU(var6)) {
                     if ("EdgeSpor".equalsIgnoreCase(this.getPlayerTeam(var5.getUniqueId()))) {
                        var1.put(var6, var5);
                     }
                  } else if (var5.getLastPlayed() > var7.getLastPlayed()) {
                     var1.put(var6, var5);
                  }
               }
            } else {
               var1.put(var6, var5);
            }
         }
      }

      return new ArrayList<>(var1.values());
   }

   public void openLeaderboardGUI(Player var1) {
      Inventory var2 = Bukkit.createInventory(null, 27, LEADERBOARD_GUI_TITLE);
      ItemStack var3 = this.createItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);

      for (int var4 = 0; var4 < 27; var4++) {
         var2.setItem(var4, var3);
      }

      var2.setItem(
         10,
         this.createItem(
            Material.GOLD_BLOCK,
            "&6&l\ud83d\udcb0 En Zengin Oyuncular (Bakiye)",
            Arrays.asList("&7Sunucunun en yüksek bakiyesine sahip", "&7milyoner tüccarları ve liderlik sıralaması.", "", "&a▶ Tıkla: &fTOP 10 Sıralamasını Aç")
         )
      );
      var2.setItem(
         11,
         this.createItem(
            Material.DIAMOND,
            "&b&l\ud83d\udc8e En Çok EdgePuan Sahipleri",
            Arrays.asList("&7En çok EdgePuanı biriktiren ve", "&7kasa açan elit oyuncular.", "", "&a▶ Tıkla: &fTOP 10 Sıralamasını Aç")
         )
      );
      var2.setItem(
         13,
         this.createItem(
            Material.NETHERITE_SWORD,
            "&c&l⚔️ Düello Şampiyonları & PvP Kralları",
            Arrays.asList(
               "&7Crystal ve Axe PvP düellolarında",
               "&7en çok galibiyet alan yenilmez savaşçılar!",
               "",
               "&7● Modlar: &dCrystal PvP &7| &6Axe PvP",
               "",
               "&a▶ Tıkla: &fTOP 10 Sıralamasını Aç"
            )
         )
      );
      var2.setItem(
         15,
         this.createItem(
            Material.SKELETON_SKULL,
            "&4&l☠️ En Çok Öldürme (Kills & KDR)",
            Arrays.asList("&7Vahşi doğada en çok oyuncu avlayan", "&7en yüksek KDR oranına sahip savaşçılar.", "", "&a▶ Tıkla: &fTOP 10 Sıralamasını Aç")
         )
      );
      var2.setItem(
         16,
         this.createItem(
            Material.SHIELD,
            "&e&l\ud83d\udee1️ En Güçlü Takımlar & Klanlar",
            Arrays.asList("&7Sunucunun en kalabalık ve en zengin", "&7büyük klan ittifakları.", "", "&a▶ Tıkla: &fTOP 10 Sıralamasını Aç")
         )
      );
      var2.setItem(22, this.createItem(Material.ARROW, "&c&l\ud83d\udd19 Ana Menüye Dön", Arrays.asList("&7Merkezi menüye döner.")));
      var1.openInventory(var2);
      var1.playSound(var1.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 0.8F, 1.2F);
   }

   private void populateTopGUI(Inventory var1, List<OfflinePlayer> var2, String var3, String var4, Material var5, List<String> var6) {
      ItemStack var7 = this.createItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);

      for (int var8 = 0; var8 < 36; var8++) {
         var1.setItem(var8, var7);
      }

      var1.setItem(4, this.createItem(var5, var4, var6));
      int[] var28 = new int[]{10, 11, 12, 13, 14, 15, 16, 20, 21, 22};
      int var9 = Math.min(var2.size(), 10);

      for (int var10 = 0; var10 < var9; var10++) {
         OfflinePlayer var11 = (OfflinePlayer)var2.get(var10);
         int var12 = var28[var10];
         int var13 = var10 + 1;
         String var14 = var11.getName() != null ? var11.getName() : "Oyuncu";
         String var15;
         if (var13 == 1) {
            var15 = "&6&l\ud83e\udd47 1. SIRA";
         } else if (var13 == 2) {
            var15 = "&f&l\ud83e\udd48 2. SIRA";
         } else if (var13 == 3) {
            var15 = "&c&l\ud83e\udd49 3. SIRA";
         } else {
            var15 = "&e● " + var13 + ". Sıra";
         }

         ItemStack var16 = new ItemStack(Material.PLAYER_HEAD);
         SkullMeta var17 = (SkullMeta)var16.getItemMeta();
         if (var17 != null) {
            try {
               PlayerProfile var18 = Bukkit.createProfile(var14);
               var17.setPlayerProfile(var18);
            } catch (Throwable var27) {
               var17.setOwningPlayer(var11);
            }

            String var29 = this.getPlayerRank(var11);
            String var19 = this.getPlayerTeam(var11.getUniqueId());
            if (var19 == null || var19.isEmpty()) {
               var19 = "Takım Yok";
            }

            ArrayList var20 = new ArrayList();
            var20.add(ChatColor.translateAlternateColorCodes('&', "&7● Durum: " + (var11.isOnline() ? "&aÇevrim İçi" : "&7Çevrim Dışı")));
            var20.add(ChatColor.translateAlternateColorCodes('&', "&7● Rütbe: &f" + var29));
            var20.add(ChatColor.translateAlternateColorCodes('&', "&7● Takım: &e" + var19));
            if (var3.equals("BALANCE")) {
               String var32 = this.getPlaceholder(var11, "%vault_eco_balance_formatted%");
               if (var32.isEmpty() || var32.contains("%")) {
                  var32 = this.getPlaceholder(var11, "%edgefmt_balance%");
               }

               if (var32.isEmpty() || var32.contains("%")) {
                  var32 = "0";
               }

               var20.add(ChatColor.translateAlternateColorCodes('&', "&6● Bakiye: &a" + var32 + " ₺"));
            } else if (!var3.equals("POINTS")) {
               if (var3.equals("DUEL")) {
                  EdgeMenu.DuelStats var30 = this.getDuelStats(var11.getUniqueId());
                  int var22 = var30.crystalWins + var30.axeWins + var30.maceWins;
                  int var23 = var30.crystalLosses + var30.axeLosses + var30.maceLosses;
                  double var24 = var23 == 0 ? var22 : Math.round((double)var22 / var23 * 100.0) / 100.0;
                  var20.add(ChatColor.translateAlternateColorCodes('&', "&d● Crystal: &a" + var30.crystalWins + " G &7/ &c" + var30.crystalLosses + " M"));
                  var20.add(ChatColor.translateAlternateColorCodes('&', "&6● Axe PvP: &a" + var30.axeWins + " G &7/ &c" + var30.axeLosses + " M"));
                  var20.add(ChatColor.translateAlternateColorCodes('&', "&b● Mace PvP: &a" + var30.maceWins + " G &7/ &c" + var30.maceLosses + " M"));
                  var20.add(ChatColor.translateAlternateColorCodes('&', "&f● Toplam Galibiyet: &a" + var22 + " &8(K/D: &e" + var24 + "&8)"));
               } else if (var3.equals("KILLS")) {
                  int var31 = 0;
                  int var33 = 0;

                  try {
                     var31 = var11.getStatistic(Statistic.PLAYER_KILLS);
                     var33 = var11.getStatistic(Statistic.DEATHS);
                  } catch (Exception var26) {
                  }

                  double var34 = var33 == 0 ? var31 : Math.round((double)var31 / var33 * 100.0) / 100.0;
                  var20.add(ChatColor.translateAlternateColorCodes('&', "&a● Öldürme: &a" + var31 + " Kills"));
                  var20.add(ChatColor.translateAlternateColorCodes('&', "&c● Ölüm: &c" + var33 + " Deaths"));
                  var20.add(ChatColor.translateAlternateColorCodes('&', "&e● KDR: &e" + var34));
               }
            } else {
               String var21 = this.getPlaceholder(var11, "%playerpoints_points%");
               if (var21.isEmpty() || var21.contains("%")) {
                  var21 = this.getPlaceholder(var11, "%edgefmt_points%");
               }

               if (var21.isEmpty() || var21.contains("%")) {
                  var21 = "0";
               }

               var20.add(ChatColor.translateAlternateColorCodes('&', "&b● EdgePuan: &b" + var21 + " EP"));
            }

            var20.add("");
            var20.add(ChatColor.translateAlternateColorCodes('&', "&e▶ Tıkla: &aDetaylı Profili Aç (/profil)"));
            var17.setDisplayName(ChatColor.translateAlternateColorCodes('&', var15 + " &8- &f&l" + var14));
            var17.setLore(var20);
            var16.setItemMeta(var17);
         }

         var1.setItem(var12, var16);
      }

      var1.setItem(31, this.createItem(Material.ARROW, "&c&l\ud83d\udd19 Sıralama Menüsüne Dön", Arrays.asList("&7Ana liderlik tablosu menüsüne döner.")));
   }

   public void openBalanceLeaderboardGUI(Player var1) {
      var var2 = this.getUniqueOfflinePlayers();
      var2.sort((var1x, var2x) -> {
         double var3x = 0.0;
         double var5 = 0.0;

         try {
            String var7 = this.getPlaceholder(var1x, "%vault_eco_balance%");
            String var8 = this.getPlaceholder(var2x, "%vault_eco_balance%");
            var3x = Double.parseDouble(var7.replace(",", ""));
            var5 = Double.parseDouble(var8.replace(",", ""));
         } catch (Exception var9) {
         }

         return Double.compare(var5, var3x);
      });
      Inventory var3 = Bukkit.createInventory(null, 36, TOP_BALANCE_GUI_TITLE);
      this.populateTopGUI(
         var3,
         var2,
         "BALANCE",
         "&6&l\ud83d\udcb0 EN ZENGİN OYUNCULAR",
         Material.GOLD_BLOCK,
         Arrays.asList("&7Sunucunun en zengin ilk 10 oyuncusu.", "", "&7● Sıralama: &aPara / Bakiye")
      );
      var1.openInventory(var3);
      var1.playSound(var1.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 0.8F, 1.2F);
   }

   public void openPointsLeaderboardGUI(Player var1) {
      var var2 = this.getUniqueOfflinePlayers();
      var2.sort((var1x, var2x) -> {
         int var3x = 0;
         int var4 = 0;

         try {
            String var5 = this.getPlaceholder(var1x, "%playerpoints_points%");
            String var6 = this.getPlaceholder(var2x, "%playerpoints_points%");
            var3x = Integer.parseInt(var5.replace(",", ""));
            var4 = Integer.parseInt(var6.replace(",", ""));
         } catch (Exception var7) {
         }

         return Integer.compare(var4, var3x);
      });
      Inventory var3 = Bukkit.createInventory(null, 36, TOP_POINTS_GUI_TITLE);
      this.populateTopGUI(
         var3,
         var2,
         "POINTS",
         "&b&l\ud83d\udc8e EN ÇOK EDGEPUAN SAHİPLERİ",
         Material.DIAMOND,
         Arrays.asList("&7Sunucunun en çok EdgePuanı olan ilk 10 oyuncusu.", "", "&7● Sıralama: &bEdgePuan (EP)")
      );
      var1.openInventory(var3);
      var1.playSound(var1.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 0.8F, 1.2F);
   }

   public void openDuelLeaderboardGUI(Player var1) {
      var var2 = this.getUniqueOfflinePlayers();
      var2.sort((var1x, var2x) -> {
         EdgeMenu.DuelStats var3x = this.getDuelStats(var1x.getUniqueId());
         EdgeMenu.DuelStats var4 = this.getDuelStats(var2x.getUniqueId());
         int var5 = var3x.crystalWins + var3x.axeWins + var3x.maceWins;
         int var6 = var4.crystalWins + var4.axeWins + var4.maceWins;
         return Integer.compare(var6, var5);
      });
      Inventory var3 = Bukkit.createInventory(null, 36, TOP_DUEL_GUI_TITLE);
      this.populateTopGUI(
         var3,
         var2,
         "DUEL",
         "&c&l⚔️ 1v1 DÜELLO ŞAMPİYONLARI",
         Material.NETHERITE_SWORD,
         Arrays.asList("&7Crystal, Axe ve Mace PvP düellolarında en çok galibiyet alan ilk 10 dövüşçü.", "", "&7● Sıralama: &eToplam Galibiyet")
      );
      var1.openInventory(var3);
      var1.playSound(var1.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 0.8F, 1.2F);
   }

   public void openKillsLeaderboardGUI(Player var1) {
      var var2 = this.getUniqueOfflinePlayers();
      var2.sort((var0, var1x) -> {
         int var2x = 0;
         int var3x = 0;

         try {
            var2x = var0.getStatistic(Statistic.PLAYER_KILLS);
            var3x = var1x.getStatistic(Statistic.DEATHS);
         } catch (Exception var5) {
         }

         return Integer.compare(var3x, var2x);
      });
      Inventory var3 = Bukkit.createInventory(null, 36, TOP_KILLS_GUI_TITLE);
      this.populateTopGUI(
         var3,
         var2,
         "KILLS",
         "&4&l☠️ EN ÇOK ÖLDÜRME (KILLS)",
         Material.SKELETON_SKULL,
         Arrays.asList("&7Vahşi doğada ve PvP'de en çok oyuncu öldüren ilk 10 savaşçı.", "", "&7● Sıralama: &cToplam Öldürme (Kills)")
      );
      var1.openInventory(var3);
      var1.playSound(var1.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 0.8F, 1.2F);
   }

   public void openTeamLeaderboardGUI(Player var1) {
      Inventory var2 = Bukkit.createInventory(null, 36, TOP_TEAMS_GUI_TITLE);
      ItemStack var3 = this.createItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);

      for (int var4 = 0; var4 < 36; var4++) {
         var2.setItem(var4, var3);
      }

      var2.setItem(
         4,
         this.createItem(
            Material.SHIELD,
            "&e&l\ud83d\udee1️ EN GÜÇLÜ TAKIMLAR & KLANLAR",
            Arrays.asList("&7Sunucunun en aktif ve en güçlü klanları.", "", "&7● Sıralama: &6Takım Varlığı & Büyüklüğü")
         )
      );
      HashMap<String, List<UUID>> var14 = new HashMap<>();

      for (OfflinePlayer var6 : this.getUniqueOfflinePlayers()) {
         String var7 = this.getPlayerTeam(var6.getUniqueId());
         if (var7 != null && !var7.isEmpty() && !var7.equalsIgnoreCase("Takım Yok")) {
            var14.computeIfAbsent(var7, var0 -> new ArrayList<>()).add(var6.getUniqueId());
         }
      }

      ArrayList var15 = new ArrayList(var14.entrySet());
      var15.sort((var0, var1x) -> Integer.compare(((java.util.List) ((java.util.Map.Entry) var1x).getValue()).size(), ((java.util.List) ((java.util.Map.Entry) var0).getValue()).size()));
      int[] var16 = new int[]{10, 11, 12, 13, 14, 15, 16, 20, 21, 22};
      int var17 = Math.min(var15.size(), 10);

      for (int var8 = 0; var8 < var17; var8++) {
         Entry var9 = (Entry)var15.get(var8);
         String var10 = (String)var9.getKey();
         List var11 = (List)var9.getValue();
         int var12 = var8 + 1;
         String var13;
         if (var12 == 1) {
            var13 = "&6&l\ud83e\udd47 1. TAKIM";
         } else if (var12 == 2) {
            var13 = "&f&l\ud83e\udd48 2. TAKIM";
         } else if (var12 == 3) {
            var13 = "&c&l\ud83e\udd49 3. TAKIM";
         } else {
            var13 = "&e● " + var12 + ". Takım";
         }

         var2.setItem(
            var16[var8],
            this.createItem(
               Material.SHIELD,
               var13 + " &8- &e&l" + var10,
               Arrays.asList(
                  "&7● Takım Adı: &e" + var10,
                  "&7● Toplam Üye: &a" + var11.size() + " Oyuncu",
                  "&7● Liderlik: &bDoğrulanmış Klan",
                  "",
                  "&e▶ Tıkla: &fTakım Panelini Aç (/takim)"
               )
            )
         );
      }

      if (var15.isEmpty()) {
         var2.setItem(13, this.createItem(Material.BARRIER, "&cHenüz Takım Kurulmadı", Arrays.asList("&7İlk takımı kurmak için: &f/takim kur <isim>")));
      }

      var2.setItem(31, this.createItem(Material.ARROW, "&c&l\ud83d\udd19 Sıralama Menüsüne Dön", Arrays.asList("&7Ana liderlik tablosu menüsüne döner.")));
      var1.openInventory(var2);
      var1.playSound(var1.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 0.8F, 1.2F);
   }

   public void openAppearanceGUI(Player var1) {
      Inventory var2 = Bukkit.createInventory(null, 27, APPEARANCE_GUI_TITLE);
      ItemStack var3 = this.createItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);

      for (int var4 = 0; var4 < 27; var4++) {
         var2.setItem(var4, var3);
      }

      boolean var9 = var1.hasPotionEffect(PotionEffectType.NIGHT_VISION);
      var2.setItem(
         10,
         this.createItem(
            Material.GLOWSTONE,
            "&e&l\ud83d\udca1 Ultra Full Brightness (Gece Görüşü)",
            Arrays.asList(
               "&7En karanlık mağara ve gecelerde bile",
               "&7gündüz gibi kristal netliğinde aydınlık sağlar.",
               "",
               "&7Mevcut Durum: " + (var9 ? "&a[● AÇIK - PARLAK]" : "&c[○ KAPALI]"),
               "&e▶ Tıkla: &fAç / Kapat (/nv)"
            )
         )
      );
      EdgeMenu.ThemeMode var5 = this.playerThemes.getOrDefault(var1.getUniqueId(), EdgeMenu.ThemeMode.DARK);
      boolean var6 = var5 == EdgeMenu.ThemeMode.DARK;
      var2.setItem(
         12,
         this.createItem(
            Material.ENDER_PEARL,
            "&8&l\ud83c\udf19 Koyu Mod (Dark Theme)",
            Arrays.asList(
               "&7Karanlık ve göz yormayan derin",
               "&7taş ve obsidyen tonları arayüzü.",
               "",
               "&7Durum: " + (var6 ? "&a[● SEÇİLİ]" : "&7[○ Seçmek için tıkla]"),
               "&e▶ Tıkla: &fKoyu Temaya Geç"
            )
         )
      );
      boolean var7 = var5 == EdgeMenu.ThemeMode.LIGHT;
      var2.setItem(
         14,
         this.createItem(
            Material.SUNFLOWER,
            "&e&l☀️ Beyaz / Açık Mod (Light Theme)",
            Arrays.asList(
               "&7Aydınlık, ferah ve modern",
               "&7açık renk paleti arayüzü.",
               "",
               "&7Durum: " + (var7 ? "&a[● SEÇİLİ]" : "&7[○ Seçmek için tıkla]"),
               "&e▶ Tıkla: &fAçık Temaya Geç"
            )
         )
      );
      var2.setItem(
         16,
         this.createItem(
            Material.WRITABLE_BOOK,
            "&b&l\ud83d\udcca Scoreboard Aç / Kapat",
            Arrays.asList("&7Ekranda bulunan bilgi tablosunu", "&7gösterir veya gizler.", "", "&e▶ Tıkla: &fDurumu Değiştir")
         )
      );
      EdgeMenu.HotkeyMode var8 = this.playerHotkeys.getOrDefault(var1.getUniqueId(), EdgeMenu.HotkeyMode.DOUBLE_SHIFT);
      var2.setItem(
         22,
         this.createItem(
            Material.REPEATER,
            "&6&l⌨️ Menü Açılış Kısayol Tuşu",
            Arrays.asList(
               "&7Menüyü hızlı açmak için kısayol tuşu.",
               "",
               "&7● Mevcut Kısayol: &e" + var8.title,
               "",
               "&7Seçenekler:",
               " &8● &f1. Çift Shift &7(Hızlıca 2 kez eğil)",
               " &8● &f2. Shift + F &7(Eğilirken F tuşuna bas)",
               " &8● &f3. Devre Dışı &7(Yalnızca /menu yazarak aç)",
               "",
               "&e▶ Tıkla: &fSonraki Kısayol Moduna Geç"
            )
         )
      );
      var2.setItem(18, this.createItem(Material.ARROW, "&c&l◀ Ana Menüye Dön", Arrays.asList("&7EdgeSMP ana menüsüne döner.")));
      var1.openInventory(var2);
      var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.6F, 1.2F);
   }

   public void openCosmeticsAndPetsCategoryGUI(Player var1) {
      Inventory var2 = Bukkit.createInventory(null, 27, COSMETICS_PETS_TITLE);
      ItemStack var3 = this.createItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);

      for (int var4 = 0; var4 < 27; var4++) {
         var2.setItem(var4, var3);
      }

      var2.setItem(
         10,
         this.createItem(
            Material.BONE,
            "&e&l\ud83d\udc3e Savaş Petleri & Yoldaşlar",
            Arrays.asList("&7Ejderha, Golem, Yarasa ve Kurt", "&7yoldaşlarıyla pasif güçler kazanın.", "", "&e▶ Tıkla: &fPet Menüsünü Aç (/pet)")
         )
      );
      var2.setItem(
         12,
         this.createItem(
            Material.ELYTRA,
            "&b&l\ud83e\udebd Efsanevi Sırt Kanatları",
            Arrays.asList(
               "&7Sırtınıza takılan 5 farklı matematiksel",
               "&7animasyonlu parçacık kanadı!",
               "",
               "&7● Çeşitler: &3Warden&7, &5Ejderha&7, &fMelek&7, &bYıldırım&7, &4İblis",
               "&7● Fiyat: &b5.000 EdgePuan",
               "",
               "&e▶ Tıkla: &fKanat Menüsünü Aç (/kozmetik)"
            )
         )
      );
      var2.setItem(
         14,
         this.createItem(
            Material.LIGHTNING_ROD,
            "&c&l⚡ Öldürme Efektleri (Kill Effects)",
            Arrays.asList("&7Rakiplerinizi yendiğinizde ortaya çıkan", "&7şimşek, kan ve havai fişek efektleri.", "", "&e▶ Tıkla: &fÖldürme Efektlerini Seç")
         )
      );
      var2.setItem(
         16,
         this.createItem(
            Material.SPECTRAL_ARROW,
            "&a&l\ud83c\udff9 Ok İzleri & Parçacıklar (Trails)",
            Arrays.asList("&7Yayınızdan fırlayan oklara alev,", "&7büyü rünleri ve gökkuşağı izi ekleyin.", "", "&e▶ Tıkla: &fOk İzi Menüsünü Aç")
         )
      );
      var2.setItem(
         22, this.createItem(Material.BARRIER, "&c&l❌ Tüm Efekt, Kanat & Petleri Kapat", Arrays.asList("&7Aktif tüm pet, kanat ve kozmetikleri kaldırır."))
      );
      var2.setItem(18, this.createItem(Material.ARROW, "&c&l◀ Ana Menüye Dön", Arrays.asList("&7EdgeSMP ana menüsüne döner.")));
      var1.openInventory(var2);
      var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.6F, 1.2F);
   }

   private String getPlayerRankName(Player var1) {
      String var2 = this.getPlaceholder(var1, "%luckperms_primary_group_name%");
      if (var2 != null && !var2.isEmpty() && !var2.contains("%")) {
         return var2.toUpperCase();
      } else {
         return var1.isOp() ? "Kurucu" : "Oyuncu";
      }
   }

   private String getKitForRank(String var1) {
      String var2 = var1.toLowerCase();
      if (var2.contains("kurucu") || var2.contains("owner")) {
         return "kurucu";
      } else if (var2.contains("yonetici") || var2.contains("admin")) {
         return "admin";
      } else if (var2.contains("edgevip")) {
         return "edgevip";
      } else if (var2.contains("ultravip")) {
         return "ultravip";
      } else {
         return var2.contains("vip") ? "vip" : "oyuncu";
      }
   }

   private String getThemeName(EdgeMenu.ThemeMode var1) {
      switch (var1) {
         case DARK:
         default:
            return "&8[● Koyu Obsidyen]";
         case LIGHT:
            return "&f[○ Klasik / Beyaz]";
         case PVP_FAITHFUL:
            return "&d[● Faithful 64x PvP]";
      }
   }

   private void toggleNightVision(Player var1) {
      if (var1.hasPotionEffect(PotionEffectType.NIGHT_VISION)) {
         var1.removePotionEffect(PotionEffectType.NIGHT_VISION);
         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &cGece Görüşü (Fullbright) kapatıldı."));
         var1.playSound(var1.getLocation(), Sound.BLOCK_LEVER_CLICK, 1.0F, 0.8F);
      } else {
         var1.removePotionEffect(PotionEffectType.DARKNESS);
         var1.removePotionEffect(PotionEffectType.BLINDNESS);
         var1.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, Integer.MAX_VALUE, 1, false, false, false));
         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &aUltra Parlak Gece Görüşü (Fullbright) aktif edildi!"));
         var1.playSound(var1.getLocation(), Sound.BLOCK_LEVER_CLICK, 1.0F, 1.5F);
      }
   }

   private void cycleTheme(Player var1) {
      EdgeMenu.ThemeMode var2 = this.playerThemes.getOrDefault(var1.getUniqueId(), EdgeMenu.ThemeMode.DARK);
      EdgeMenu.ThemeMode var3 = var2 == EdgeMenu.ThemeMode.DARK ? EdgeMenu.ThemeMode.LIGHT : EdgeMenu.ThemeMode.DARK;
      this.applyResourcePack(var1, var3);
   }

   private void applyResourcePack(Player var1, EdgeMenu.ThemeMode var2) {
      this.playerThemes.put(var1.getUniqueId(), var2);
      String var3;
      String var4;
      String var5;
      if (var2 == EdgeMenu.ThemeMode.PVP_FAITHFUL) {
         var3 = CFG("kaynak-paketi.pvp-url", "");
         var4 = CFG("kaynak-paketi.pvp-sha1", "");
         var5 = "&dFaithful 64x PvP Özel Görünümü & Fullbright";
         if (!var1.hasPotionEffect(PotionEffectType.NIGHT_VISION)) {
            var1.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, Integer.MAX_VALUE, 0, false, false));
         }
      } else if (var2 == EdgeMenu.ThemeMode.LIGHT) {
         var3 = CFG("kaynak-paketi.acik-url", "");
         var4 = CFG("kaynak-paketi.acik-sha1", "");
         var5 = "&fTool Trims & Klasik Açık / Beyaz Tema";
      } else {
         var3 = CFG("kaynak-paketi.koyu-url", "");
         var4 = CFG("kaynak-paketi.koyu-sha1", "");
         var5 = "&8Tool Trims & Koyu Obsidyen EdgeMC Teması";
      }

      try {
         edgePaket(var1, var3, var4);
         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &a" + var5 + " yükleniyor..."));
      } catch (Exception var7) {
         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &ePaket Linki: &f" + var3));
      }
   }

   @EventHandler
   public void onInventoryClick(InventoryClickEvent var1) {
      String var2 = var1.getView().getTitle();
      String var3 = ChatColor.stripColor(var2).toUpperCase();
      if (var2.equals(CLAIMS_GUI_TITLE) || var3.contains("CLAIM YÖNETİM") || var3.contains("CLAIM YONETIM")) {
         var1.setCancelled(true);
         if (var1.getWhoClicked() instanceof Player) {
            Player var39 = (Player)var1.getWhoClicked();
            int var61 = var1.getRawSlot();
            Chunk var77 = var39.getLocation().getChunk();
            EdgeMenu.ClaimData var84 = this.getClaim(var77);
            boolean var93 = this.isStaffOrOp(var39);
            boolean var102 = var84 != null && (var84.owner.equals(var39.getUniqueId()) || var93);
            if (var61 == 10) {
               if (!var102) {
                  var39.sendMessage(ChatColor.RED + "Bu ayarı değiştirmek için kendi claiminizin içinde olmalısınız!");
                  return;
               }

               var84.allowEntry = !var84.allowEntry;
               this.saveClaims();
               this.saveDuelStats();
               var39.sendMessage(
                  ChatColor.translateAlternateColorCodes(
                     '&', "&x&6&3&6&6&F&1✦ &eYabancı Giriş İzni: " + (var84.allowEntry ? "&a[SERBEST / AÇIK]" : "&c[YASAK / KAPALI]")
                  )
               );
               this.openClaimsGUI(var39);
            } else if (var61 == 12) {
               if (!var102) {
                  var39.sendMessage(ChatColor.RED + "Bu ayarı değiştirmek için kendi claiminizin içinde olmalısınız!");
                  return;
               }

               var84.allowPvP = !var84.allowPvP;
               this.saveClaims();
               this.saveDuelStats();
               var39.sendMessage(
                  ChatColor.translateAlternateColorCodes(
                     '&', "&x&6&3&6&6&F&1✦ &eArazi İçi PvP Durumu: " + (var84.allowPvP ? "&c[AÇIK]" : "&a[KORUMALI / KAPALI]")
                  )
               );
               this.openClaimsGUI(var39);
            } else if (var61 == 13) {
               if (!var102) {
                  var39.sendMessage(ChatColor.RED + "Bu ayarı değiştirmek için kendi claiminizin içinde olmalısınız!");
                  return;
               }

               var84.allowMobSpawn = !var84.allowMobSpawn;
               this.saveClaims();
               this.saveDuelStats();
               var39.sendMessage(
                  ChatColor.translateAlternateColorCodes(
                     '&', "&x&6&3&6&6&F&1✦ &eCanavar (Mob) Doğma Durumu: " + (var84.allowMobSpawn ? "&c[AÇIK]" : "&a[ENGELLİ / KAPALI]")
                  )
               );
               this.openClaimsGUI(var39);
            } else if (var61 == 14) {
               if (!var102) {
                  var39.sendMessage(ChatColor.RED + "Bu ayarı değiştirmek için kendi claiminizin içinde olmalısınız!");
                  return;
               }

               var84.allowExplosions = !var84.allowExplosions;
               this.saveClaims();
               this.saveDuelStats();
               var39.sendMessage(
                  ChatColor.translateAlternateColorCodes(
                     '&', "&x&6&3&6&6&F&1✦ &ePatlama Hasarı Durumu: " + (var84.allowExplosions ? "&c[AÇIK]" : "&a[ENGELLİ / KAPALI]")
                  )
               );
               this.openClaimsGUI(var39);
            } else if (var61 == 16) {
               var39.closeInventory();
               if (!var102) {
                  var39.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &7Ortak eklemek için: &e/claim trust <oyuncu>"));
                  return;
               }

               var39.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
               var39.sendMessage(
                  ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &e&lGÜVENİLEN ORTAKLAR &7(Toplam: &a" + var84.trusted.size() + "&7):")
               );

               for (UUID var108 : var84.trusted) {
                  OfflinePlayer var12 = Bukkit.getOfflinePlayer(var108);
                  String var13 = var12.getName() != null ? var12.getName() : var108.toString();
                  var39.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7▪ &f" + var13 + " &8• &c/claim untrust " + var13));
               }

               var39.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
            } else if (var61 == 20) {
               var39.closeInventory();
               var39.performCommand("claim git");
            } else if (var61 == 22) {
               var39.closeInventory();
               var39.performCommand("unclaim");
            } else if (var61 == 24) {
               this.openMainMenu(var39);
            }
         }
      } else if (var2.startsWith(PROFILE_GUI_PREFIX)) {
         var1.setCancelled(true);
         if (var1.getWhoClicked() instanceof Player) {
            Player var38 = (Player)var1.getWhoClicked();
            int var60 = var1.getRawSlot();
            OfflinePlayer var76 = this.openProfileTargets.getOrDefault(var38.getUniqueId(), var38);
            if (var60 == 14) {
               var38.closeInventory();
               if (this.viewerIsTarget(var38, var76)) {
                  this.openClaimsGUI(var38);
               } else {
                  var38.performCommand("claim git");
               }
            } else {
               if (var60 == 16) {
                  if (!this.viewerIsTarget(var38, var76)) {
                     this.openDuelModeSelectionForTarget(var38, var76);
                  } else {
                     this.openDuelModeSelectionGUI(var38);
                  }

                  return;
               }

               if (var60 == 20) {
                  this.shareProfileToWeb(var38, var76);
               } else if (var60 == 22) {
                  this.openMainMenu(var38);
               }
            }
         }
      } else if (var2.equals(GUI_TITLE)) {
         var1.setCancelled(true);
         if (var1.getWhoClicked() instanceof Player) {
            Player var37 = (Player)var1.getWhoClicked();
            int var59 = var1.getRawSlot();
            if (var59 == 4) {
               this.openProfileGUI(var37, var37);
            } else if (var59 == 8) {
               var37.sendMessage(
                  ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &e&lEdgeMC - EdgeSMP &7- &f" + CFG("sunucu-adresi", "oyna.ornek.com") + " &7- &b" + CFG("site", "https://ornek.com") + "")
               );
               var37.playSound(var37.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1.0F, 1.2F);
            } else {
               if (var59 == 10) {
                  this.openClaimsGUI(var37);
               } else if (var59 == 11) {
                  var37.closeInventory();
                  var37.performCommand("ah");
               } else if (var59 == 12) {
                  if (var1.isRightClick()) {
                     var37.closeInventory();
                     World var75 = Bukkit.getWorld("kasalar");
                     if (var75 != null) {
                        var37.teleport(new Location(var75, 0.5, 201.0, 0.5, 0.0F, 0.0F));
                        var37.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &aKasalar alanına başarıyla ışınlandınız!"));
                        var37.playSound(var37.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0F, 1.0F);
                     } else {
                        var37.performCommand("warp kasa");
                     }
                  } else {
                     this.handleDailyReward(var37);
                     this.openMainMenu(var37);
                  }
               } else if (var59 == 13) {
                  var37.closeInventory();
                  this.sendPlayerToServer(var37, "kitpvp");
                  var37.sendMessage(ChatColor.translateAlternateColorCodes('&', "&6&lEDGEMC NETWORK &8» &a⚔ 1v1 Düello ve PvP Sunucusuna aktarılıyorsunuz..."));
                  var37.playSound(var37.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0F, 1.2F);
               } else if (var59 == 14) {
                  var37.closeInventory();
                  var37.performCommand("rtp");
               } else if (var59 == 15) {
                  this.openTeamGUI(var37);
               } else if (var59 == 16) {
                  this.openQuestsMainMenu(var37);
               } else if (var59 == 19) {
                  this.openGuideBook(var37);
               } else if (var59 == 20) {
                  this.openPlayersListGUI(var37, 1);
               } else if (var59 == 21) {
                  this.openFishingMarketGUI(var37);
               } else if (var59 == 22) {
                  this.openLeaderboardGUI(var37);
               } else if (var59 == 23) {
                  this.openCosmeticsAndPetsCategoryGUI(var37);
               } else if (var59 == 24) {
                  this.openQuickTravelGUI(var37);
               } else if (var59 == 25) {
                  this.openAppearanceGUI(var37);
               } else if (var59 == 31) {
                  var37.closeInventory();
                  var37.playSound(var37.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.0F);
               }
            }
         }
      } else if (var3.contains("HIZLI ULAŞIM") || var3.contains("HIZLI ULASIM")) {
         var1.setCancelled(true);
         if (var1.getWhoClicked() instanceof Player) {
            Player var36 = (Player)var1.getWhoClicked();
            int var58 = var1.getRawSlot();
            if (var58 == 10) {
               var36.closeInventory();
               this.sendPlayerToServer(var36, "lobby");
               var36.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &eLobi sunucusuna aktarılıyorsunuz..."));
            } else if (var58 == 11) {
               var36.closeInventory();
               this.sendPlayerToServer(var36, "kitpvp");
               var36.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &cEdgePVP (PvP Sunucusu) sunucusuna aktarılıyorsunuz..."));
            } else if (var58 == 12) {
               var36.closeInventory();
               var36.performCommand("spawn");
            } else if (var58 == 14) {
               var36.closeInventory();
               var36.performCommand("kasalar");
            } else if (var58 == 15) {
               var36.closeInventory();
               var36.performCommand("afk");
            } else if (var58 == 16) {
               var36.closeInventory();
               this.sendPlayerToServer(var36, "kitpvp");
               var36.sendMessage(ChatColor.translateAlternateColorCodes('&', "&6&lEDGEMC NETWORK &8» &a⚔ 1v1 Düello ve PvP Sunucusuna aktarılıyorsunuz..."));
               var36.playSound(var36.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0F, 1.2F);
            } else if (var58 >= 30 && var58 <= 32) {
               int var74 = var58 - 30;
               var var83 = this.playerTravelPoints.getOrDefault(var36.getUniqueId(), new ArrayList<>());
               if (var74 < var83.size()) {
                  EdgeMenu.TravelPoint var92 = (EdgeMenu.TravelPoint)var83.get(var74);
                  if (var1.isRightClick()) {
                     var83.remove(var74);
                     this.saveClaims();
                     var36.sendMessage(
                        ChatColor.translateAlternateColorCodes(
                           '&', "&x&6&3&6&6&F&1✦ &e[ULAŞIM] noktası silindi: &6" + var92.name + " &7(Kalan hak: &a" + (3 - var83.size()) + "/3&7)"
                        )
                     );
                     var36.playSound(var36.getLocation(), Sound.BLOCK_ANVIL_BREAK, 0.8F, 1.2F);
                     this.openQuickTravelGUI(var36);
                  } else {
                     World var101 = Bukkit.getWorld(var92.world);
                     if (var101 == null && !Bukkit.getWorlds().isEmpty()) {
                        var101 = (World)Bukkit.getWorlds().get(0);
                     }

                     if (var101 != null) {
                        var36.closeInventory();
                        var36.teleport(new Location(var101, var92.x, var92.y, var92.z, var92.yaw, var92.pitch));
                        var36.playSound(var36.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0F, 1.2F);
                        var36.sendTitle(ChatColor.GREEN + "✦ " + var92.name, ChatColor.GRAY + "Ulaşım Noktası", 5, 20, 5);
                        var36.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &aUlaşım noktasına ışınlandınız: &f" + var92.name));
                     } else {
                        var36.sendMessage(ChatColor.RED + "Hedef dünya bulunamadı!");
                     }
                  }
               } else {
                  var36.sendMessage(
                     ChatColor.translateAlternateColorCodes(
                        '&', "&x&6&3&6&6&F&1✦ &eBu slot boştur. Bir yere tabela koyup 1. satıra &a[ULAŞIM] &eyazarak kaydedebilirsiniz. (Max: 3)"
                     )
                  );
                  var36.playSound(var36.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
               }
            } else if (var58 == 48) {
               this.openMainMenu(var36);
            } else if (var58 == 49) {
               var36.closeInventory();
               var36.playSound(var36.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.0F);
            }
         }
      } else if (var2.equals(LEADERBOARD_GUI_TITLE)) {
         var1.setCancelled(true);
         if (var1.getWhoClicked() instanceof Player) {
            Player var35 = (Player)var1.getWhoClicked();
            int var57 = var1.getRawSlot();
            if (var57 == 10) {
               this.openBalanceLeaderboardGUI(var35);
            } else if (var57 == 11) {
               this.openPointsLeaderboardGUI(var35);
            } else if (var57 == 13) {
               this.openDuelLeaderboardGUI(var35);
            } else if (var57 == 15) {
               this.openKillsLeaderboardGUI(var35);
            } else if (var57 == 16) {
               this.openTeamLeaderboardGUI(var35);
            } else if (var57 == 22) {
               this.openMainMenu(var35);
            }
         }
      } else if (var2.startsWith(ChatColor.translateAlternateColorCodes('&', "&8\ud83d\udcb0 &x&6&3&6&6&F&1&lEN ZENGİNLER"))
         || var2.startsWith(ChatColor.translateAlternateColorCodes('&', "&8\ud83d\udc8e &x&6&3&6&6&F&1&lEDGEPUAN"))
         || var2.startsWith(ChatColor.translateAlternateColorCodes('&', "&8⚔️ &x&6&3&6&6&F&1&lDÜELLO ŞAMPİYONLARI"))
         || var3.contains("DÜELLO ŞAMPİYONLARI")
         || var3.contains("DUELLO SAMPIYONLARI")
         || var2.startsWith(ChatColor.translateAlternateColorCodes('&', "&8☠️ &x&6&3&6&6&F&1&lEN ÇOK ÖLDÜRME"))
         || var2.startsWith(ChatColor.translateAlternateColorCodes('&', "&8\ud83d\udee1️ &x&6&3&6&6&F&1&lEN GÜÇLÜ TAKIMLAR"))) {
         var1.setCancelled(true);
         if (var1.getWhoClicked() instanceof Player) {
            Player var34 = (Player)var1.getWhoClicked();
            int var56 = var1.getRawSlot();
            ItemStack var73 = var1.getCurrentItem();
            if (var73 != null && var73.getType() != Material.AIR && var73.getType() != Material.BLACK_STAINED_GLASS_PANE) {
               if (var56 == 31 && var73.getType() == Material.ARROW) {
                  this.openLeaderboardGUI(var34);
               } else {
                  if (var73.getType() == Material.PLAYER_HEAD) {
                     SkullMeta var82 = (SkullMeta)var73.getItemMeta();
                     if (var82 != null) {
                        OfflinePlayer var91 = var82.getOwningPlayer();
                        if (var91 == null && var82.hasDisplayName()) {
                           String var99 = ChatColor.stripColor(var82.getDisplayName());
                           int var106 = var99.indexOf(45);
                           if (var106 != -1) {
                              var99 = var99.substring(var106 + 1);
                           }

                           var99 = var99.replace("✦", "")
                              .replace("\ud83e\udd47", "")
                              .replace("\ud83e\udd48", "")
                              .replace("\ud83e\udd49", "")
                              .replace("●", "")
                              .trim();
                           var91 = Bukkit.getOfflinePlayer(var99);
                        }

                        if (var91 != null) {
                           this.openProfileGUI(var34, var91);
                        }
                     }
                  } else if (var73.getType() == Material.SHIELD) {
                     this.openTeamGUI(var34);
                  }
               }
            }
         }
      } else if (var2.contains("HESAP EŞLEŞTİRME")) {
         var1.setCancelled(true);
         if (var1.getWhoClicked() instanceof Player) {
            Player var33 = (Player)var1.getWhoClicked();
            int var55 = var1.getRawSlot();
            if (var55 == 18) {
               this.openMainMenu(var33);
            } else if (var55 == 22) {
               var33.closeInventory();
               boolean var72 = var33.getName().startsWith(".");
               if (var72) {
                  var33.sendMessage(
                     ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &eKullanım: &b/esle <JavaOyuncuAdınız> &7yazarak 6 haneli kodunuzu alın.")
                  );
               } else {
                  var33.sendMessage(
                     ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &eKullanım: &b/esle onayla <kod> &7yazarak Bedrock hesabınızı bağlayın.")
                  );
               }
            }
         }
      } else if (!var3.contains("DÜELLO MODU") && !var3.contains("DUELLO MODU") && !var2.equals(DUEL_MODE_GUI_TITLE)) {
         if (!var3.contains("DÜELLO -")
            && !var3.contains("DUELLO -")
            && (!var3.contains("DÜELLO") || !var3.contains("-") || var3.contains("RAKİP") || var3.contains("RAKIP"))) {
            if (var3.contains("RAKİP SEÇ") || var3.contains("RAKIP SEC")) {
               var1.setCancelled(true);
               if (var1.getWhoClicked() instanceof Player) {
                  Player var32 = (Player)var1.getWhoClicked();
                  int var54 = var1.getRawSlot();
                  ItemStack var71 = var1.getCurrentItem();
                  if (var71 != null && var71.getType() != Material.AIR && var71.getType() != Material.BLACK_STAINED_GLASS_PANE) {
                     EdgeMenu.DuelMode var81 = var3.contains("MACE")
                        ? EdgeMenu.DuelMode.MACE
                        : (var3.contains("AXE") ? EdgeMenu.DuelMode.AXE : EdgeMenu.DuelMode.CRYSTAL);
                     int var90 = 1;

                     try {
                        int var97 = var3.indexOf(91);
                        int var104 = var3.indexOf(47);
                        if (var97 != -1 && var104 != -1) {
                           var90 = Integer.parseInt(var3.substring(var97 + 1, var104).trim());
                        }
                     } catch (Exception var17) {
                     }

                     if (var54 == 45 && var71.getType() == Material.ARROW) {
                        if (var90 > 1) {
                           this.openDuelPlayerSelectGUI(var32, var81, var90 - 1);
                        } else {
                           this.openDuelModeSelectionGUI(var32);
                        }
                     } else if (var54 == 49) {
                        this.openMainMenu(var32);
                     } else if (var54 == 50) {
                        this.openDuelPlayerSelectGUI(var32, var81, var90);
                     } else if (var54 == 53 && var71.getType() == Material.ARROW) {
                        this.openDuelPlayerSelectGUI(var32, var81, var90 + 1);
                     } else {
                        if (var54 >= 0 && var54 < 45 && var71.getType() == Material.PLAYER_HEAD) {
                           SkullMeta var98 = (SkullMeta)var71.getItemMeta();
                           if (var98 != null && var98.hasDisplayName()) {
                              String var105 = ChatColor.stripColor(var98.getDisplayName()).replace("✦", "").trim();
                              Player var11 = Bukkit.getPlayerExact(var105);
                              if (var11 == null) {
                                 var11 = Bukkit.getPlayer(var105);
                              }

                              if (var11 == null || !var11.isOnline()) {
                                 var32.sendMessage(ChatColor.RED + "Bu oyuncu şu anda çevrim dışı!");
                              } else if (var1.isRightClick()) {
                                 this.openProfileGUI(var32, var11);
                              } else {
                                 var32.closeInventory();
                                 this.sendDuelRequest(var32, var11, var81);
                              }
                           }
                        }
                     }
                  }
               }
            } else if (var2.contains("OYUNCULAR")) {
               var1.setCancelled(true);
               if (var1.getWhoClicked() instanceof Player) {
                  Player var31 = (Player)var1.getWhoClicked();
                  int var53 = var1.getRawSlot();
                  ItemStack var70 = var1.getCurrentItem();
                  if (var70 != null && var70.getType() != Material.AIR && var70.getType() != Material.BLACK_STAINED_GLASS_PANE) {
                     int var80 = 1;

                     try {
                        int var88 = var2.indexOf(91);
                        int var95 = var2.indexOf(47);
                        if (var88 != -1 && var95 != -1) {
                           var80 = Integer.parseInt(var2.substring(var88 + 1, var95).trim());
                        }
                     } catch (Exception var14) {
                     }

                     if (var53 == 45 && var70.getType() == Material.ARROW) {
                        this.openPlayersListGUI(var31, var80 - 1);
                     } else if (var53 == 49) {
                        this.openMainMenu(var31);
                     } else if (var53 == 50) {
                        this.openPlayersListGUI(var31, var80);
                     } else if (var53 == 53 && var70.getType() == Material.ARROW) {
                        this.openPlayersListGUI(var31, var80 + 1);
                     } else {
                        if (var53 >= 0 && var53 < 45 && var70.getType() == Material.PLAYER_HEAD) {
                           SkullMeta var89 = (SkullMeta)var70.getItemMeta();
                           if (var89 != null) {
                              OfflinePlayer var96 = var89.getOwningPlayer();
                              if (var96 == null && var89.hasDisplayName()) {
                                 String var103 = ChatColor.stripColor(var89.getDisplayName()).replace("✦", "").trim();
                                 var96 = Bukkit.getOfflinePlayer(var103);
                              }

                              if (var96 != null) {
                                 if (var1.isRightClick() && var96.isOnline() && var96.getPlayer() != null) {
                                    var31.closeInventory();
                                    var31.performCommand("tpa " + var96.getName());
                                 } else {
                                    this.openProfileGUI(var31, var96);
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            } else if (var2.contains("TAKIM YÖNETİM") || var2.contains("TAKIM")) {
               var1.setCancelled(true);
               if (var1.getWhoClicked() instanceof Player) {
                  Player var30 = (Player)var1.getWhoClicked();
                  int var52 = var1.getRawSlot();
                  String var69 = this.getPlayerTeam(var30.getUniqueId());
                  if (var69 != null && !var69.isEmpty()) {
                     if (var52 == 10) {
                        var30.closeInventory();
                        var30.performCommand("edgeteams bilgi");
                     } else if (var52 == 12) {
                        var30.closeInventory();
                        var30.performCommand("edgeteams banka");
                     } else if (var52 == 14) {
                        var30.closeInventory();
                        var30.performCommand("edgeteams pvp");
                     } else if (var52 == 16) {
                        var30.closeInventory();
                        var30.performCommand("edgeteams us");
                     } else if (var52 == 20) {
                        var30.closeInventory();
                        var30.sendMessage(
                           ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &eArkadaşınızı takıma davet etmek için: &a/takim davet <oyuncu_adı>")
                        );
                     } else if (var52 == 22) {
                        var30.closeInventory();
                        var30.performCommand("edgeteams ayril");
                     } else if (var52 == 18) {
                        this.openMainMenu(var30);
                     }
                  } else if (var52 == 11) {
                     var30.closeInventory();
                     var30.sendMessage(
                        ChatColor.translateAlternateColorCodes(
                           '&', "&x&6&3&6&6&F&1✦ &eYeni bir takım kurmak için: &a/takim kur <isim> &7(Örnek: &e/takim kur Kurtlar&7)"
                        )
                     );
                  } else if (var52 == 13) {
                     var30.closeInventory();
                     var30.performCommand("edgeteams liste");
                  } else if (var52 == 15) {
                     var30.closeInventory();
                     var30.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &eBir takıma katılmak için: &a/takim katil <takım_adı>"));
                  } else if (var52 == 18) {
                     this.openMainMenu(var30);
                  }
               }
            } else if (var2.equals(APPEARANCE_GUI_TITLE)) {
               var1.setCancelled(true);
               if (var1.getWhoClicked() instanceof Player) {
                  Player var29 = (Player)var1.getWhoClicked();
                  int var51 = var1.getRawSlot();
                  EdgeMenu.ThemeMode var68 = this.playerThemes.getOrDefault(var29.getUniqueId(), EdgeMenu.ThemeMode.DARK);
                  boolean var79 = var68 == EdgeMenu.ThemeMode.PVP_FAITHFUL;
                  if (var51 == 10) {
                     this.toggleNightVision(var29);
                     this.openAppearanceGUI(var29);
                  } else if (var51 == 12) {
                     this.applyResourcePack(var29, EdgeMenu.ThemeMode.DARK);
                     this.playerThemes.put(var29.getUniqueId(), EdgeMenu.ThemeMode.DARK);
                     this.openAppearanceGUI(var29);
                  } else if (var51 == 14) {
                     this.applyResourcePack(var29, EdgeMenu.ThemeMode.LIGHT);
                     this.playerThemes.put(var29.getUniqueId(), EdgeMenu.ThemeMode.LIGHT);
                     this.openAppearanceGUI(var29);
                  } else if (var51 == 16) {
                     try {
                        var29.performCommand("sb toggle");
                     } catch (Exception var16) {
                     }

                     try {
                        var29.performCommand("tab scoreboard toggle");
                     } catch (Exception var15) {
                     }

                     var29.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &aScoreboard durumu değiştirildi!"));
                     this.openAppearanceGUI(var29);
                  } else if (var51 == 22) {
                     EdgeMenu.HotkeyMode var87 = this.playerHotkeys.getOrDefault(var29.getUniqueId(), EdgeMenu.HotkeyMode.DOUBLE_SHIFT);
                     EdgeMenu.HotkeyMode var94;
                     if (var87 == EdgeMenu.HotkeyMode.DOUBLE_SHIFT) {
                        var94 = EdgeMenu.HotkeyMode.F_KEY;
                     } else if (var87 == EdgeMenu.HotkeyMode.F_KEY) {
                        var94 = EdgeMenu.HotkeyMode.DISABLED;
                     } else {
                        var94 = EdgeMenu.HotkeyMode.DOUBLE_SHIFT;
                     }

                     this.playerHotkeys.put(var29.getUniqueId(), var94);
                     var29.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &eMenü kısayol modu değiştirildi: &a" + var94.title));
                     var29.playSound(var29.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 1.4F);
                     this.openAppearanceGUI(var29);
                  } else if (var51 == 18) {
                     this.openMainMenu(var29);
                  }
               }
            } else if (var2.equals(COSMETICS_PETS_TITLE)) {
               var1.setCancelled(true);
               if (var1.getWhoClicked() instanceof Player) {
                  Player var28 = (Player)var1.getWhoClicked();
                  int var50 = var1.getRawSlot();
                  if (var50 == 10) {
                     this.openPetGUI(var28);
                  } else if (var50 == 12 || var50 == 14 || var50 == 16) {
                     this.openCosmeticsGUI(var28);
                  } else if (var50 == 22) {
                     this.activeKillEffects.remove(var28.getUniqueId());
                     this.activeArrowTrails.remove(var28.getUniqueId());
                     this.activeWings.remove(var28.getUniqueId());
                     this.selectPet(var28, EdgeMenu.PetType.NONE);
                     var28.sendMessage(ChatColor.RED + "Tüm aktif pet, kanat ve kozmetikler kapatıldı.");
                     this.openCosmeticsAndPetsCategoryGUI(var28);
                  } else if (var50 == 18) {
                     this.openMainMenu(var28);
                  }
               }
            } else if (var2.contains("DİNAMİK BORSA") || var2.contains("BORSA")) {
               var1.setCancelled(true);
               if (var1.getWhoClicked() instanceof Player) {
                  Player var27 = (Player)var1.getWhoClicked();
                  int var49 = var1.getRawSlot();
                  if (var49 == 36 || var49 == 18) {
                     this.openMainMenu(var27);
                  } else if (var49 == 40) {
                     var27.closeInventory();
                     var27.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
                     var27.sendMessage(ChatColor.translateAlternateColorCodes('&', "&6&l\ud83c\udfe2 KENDİ ŞİRKETİNİZİ BORSAYA AÇIN"));
                     var27.sendMessage(ChatColor.translateAlternateColorCodes('&', "&7● Komut: &a/borsa olustur <SEMBOL> <Şirket Adı>"));
                     var27.sendMessage(ChatColor.translateAlternateColorCodes('&', "&7● Örnek: &e/borsa olustur TRK Türk Madencilik A.Ş."));
                     var27.sendMessage(ChatColor.translateAlternateColorCodes('&', "&7● Şirket Kuruluş Bedeli: &e50.000 ₺"));
                     var27.sendMessage(ChatColor.translateAlternateColorCodes('&', "&7● Kurucu Bonusu: &a100 Adet Hediye Hisse"));
                     var27.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
                     var27.playSound(var27.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 1.5F);
                  } else if (var49 != 44 && var49 != 22) {
                     ItemStack var67 = var1.getCurrentItem();
                     if (var67 != null && var67.hasItemMeta() && var67.getItemMeta().hasDisplayName()) {
                        String var78 = var67.getItemMeta().getDisplayName();

                        for (EdgeMenu.StockAsset var9 : this.stockAssets.values()) {
                           if (var78.contains(var9.name) || var78.contains(var9.id)) {
                              this.handleStockTransaction(
                                 var27, var9.id, !var1.isRightClick(), var1.isShiftClick() ? 10 : 1, var1.isShiftClick() && var1.isRightClick()
                              );
                              return;
                           }
                        }
                     }
                  } else {
                     this.openStocksGUI(var27);
                  }
               }
            } else if (var2.contains("SAVAŞ PETLERİ") || var2.contains("PETLER")) {
               var1.setCancelled(true);
               if (var1.getWhoClicked() instanceof Player) {
                  Player var26 = (Player)var1.getWhoClicked();
                  int var48 = var1.getRawSlot();
                  if (var48 == 10) {
                     this.selectPet(var26, EdgeMenu.PetType.DRAGON);
                  } else if (var48 == 12) {
                     this.selectPet(var26, EdgeMenu.PetType.GOLEM);
                  } else if (var48 == 14) {
                     this.selectPet(var26, EdgeMenu.PetType.BAT);
                  } else if (var48 == 16) {
                     this.selectPet(var26, EdgeMenu.PetType.WOLF);
                  } else if (var48 == 22) {
                     this.selectPet(var26, EdgeMenu.PetType.NONE);
                  } else if (var48 == 18) {
                     this.openMainMenu(var26);
                  }
               }
            } else if (var2.contains("KOZMETİKLER") || var2.contains("EFEKTLER")) {
               var1.setCancelled(true);
               if (var1.getWhoClicked() instanceof Player) {
                  Player var25 = (Player)var1.getWhoClicked();
                  int var47 = var1.getRawSlot();
                  if (var47 == 10) {
                     this.activeKillEffects.put(var25.getUniqueId(), EdgeMenu.KillEffect.LIGHTNING);
                     var25.sendMessage(ChatColor.GREEN + "Şimşek öldürme efekti seçildi!");
                     this.openCosmeticsGUI(var25);
                  } else if (var47 == 11) {
                     this.activeKillEffects.put(var25.getUniqueId(), EdgeMenu.KillEffect.BLOOD);
                     var25.sendMessage(ChatColor.GREEN + "Kan patlaması efekti seçildi!");
                     this.openCosmeticsGUI(var25);
                  } else if (var47 == 12) {
                     this.activeKillEffects.put(var25.getUniqueId(), EdgeMenu.KillEffect.FIREWORK);
                     var25.sendMessage(ChatColor.GREEN + "Havai fişek efekti seçildi!");
                     this.openCosmeticsGUI(var25);
                  } else if (var47 == 14) {
                     this.activeArrowTrails.put(var25.getUniqueId(), EdgeMenu.ArrowTrail.FLAME);
                     var25.sendMessage(ChatColor.GREEN + "Alevli ok izi seçildi!");
                     this.openCosmeticsGUI(var25);
                  } else if (var47 == 15) {
                     this.activeArrowTrails.put(var25.getUniqueId(), EdgeMenu.ArrowTrail.ENCHANT);
                     var25.sendMessage(ChatColor.GREEN + "Büyü rünü ok izi seçildi!");
                     this.openCosmeticsGUI(var25);
                  } else if (var47 == 16) {
                     this.activeArrowTrails.put(var25.getUniqueId(), EdgeMenu.ArrowTrail.RAINBOW);
                     var25.sendMessage(ChatColor.GREEN + "Gökkuşağı ok izi seçildi!");
                     this.openCosmeticsGUI(var25);
                  } else if (var47 == 28) {
                     this.handleWingSelection(var25, EdgeMenu.WingType.WARDEN);
                  } else if (var47 == 29) {
                     this.handleWingSelection(var25, EdgeMenu.WingType.DRAGON);
                  } else if (var47 == 30) {
                     this.handleWingSelection(var25, EdgeMenu.WingType.ANGEL);
                  } else if (var47 == 31) {
                     this.handleWingSelection(var25, EdgeMenu.WingType.LIGHTNING);
                  } else if (var47 == 32) {
                     this.handleWingSelection(var25, EdgeMenu.WingType.DEMON);
                  } else if (var47 != 40 && var47 != 22) {
                     if (var47 == 36 || var47 == 18) {
                        this.openMainMenu(var25);
                        return;
                     }

                     if (var47 == 44) {
                        var25.closeInventory();
                        var25.performCommand("site");
                     }
                  } else {
                     this.activeKillEffects.remove(var25.getUniqueId());
                     this.activeArrowTrails.remove(var25.getUniqueId());
                     this.activeWings.remove(var25.getUniqueId());
                     var25.sendMessage(ChatColor.RED + "Tüm efekt ve kanatlar kapatıldı.");
                     this.openCosmeticsGUI(var25);
                  }
               }
            } else if (var2.contains("BALIK PAZARI") || var2.contains("BALIK")) {
               var1.setCancelled(true);
               if (var1.getWhoClicked() instanceof Player) {
                  Player var24 = (Player)var1.getWhoClicked();
                  int var46 = var1.getRawSlot();
                  if (var46 == 18) {
                     this.openMainMenu(var24);
                  }
               }
            } else if (var2.contains("GÖREVLER") && !var2.contains("Madencilik") && !var2.contains("Savaş") && !var2.contains("Çiftçilik")) {
               var1.setCancelled(true);
               if (var1.getWhoClicked() instanceof Player) {
                  Player var23 = (Player)var1.getWhoClicked();
                  int var45 = var1.getRawSlot();
                  if (var45 == 11) {
                     this.openQuestCategoryGUI(var23, "mining", "⛏️ Madencilik Görevleri");
                  } else if (var45 == 13) {
                     this.openQuestCategoryGUI(var23, "combat", "⚔️ Savaş & Avcılık Görevleri");
                  } else if (var45 == 15) {
                     this.openQuestCategoryGUI(var23, "farming", "\ud83c\udf3e Çiftçilik & Toplama Görevleri");
                  } else if (var45 == 22) {
                     this.openMainMenu(var23);
                  }
               }
            } else if (var2.contains("Madencilik Görevleri") || var2.contains("Savaş & Avcılık Görevleri") || var2.contains("Çiftçilik & Toplama Görevleri")) {
               var1.setCancelled(true);
               if (var1.getWhoClicked() instanceof Player) {
                  Player var22 = (Player)var1.getWhoClicked();
                  int var44 = var1.getRawSlot();
                  if (var44 == 31 || var44 == 40) {
                     this.openQuestsMainMenu(var22);
                  }
               }
            } else if (var2.contains("AKADEMİSİ") || var2.contains("REHBER")) {
               var1.setCancelled(true);
               if (var1.getWhoClicked() instanceof Player) {
                  Player var21 = (Player)var1.getWhoClicked();
                  int var43 = var1.getRawSlot();
                  if (var43 == 10 || var43 == 11 || var43 == 12 || var43 == 14 || var43 == 16 || var43 == 22) {
                     this.openGuideBook(var21);
                  } else if (var43 == 15) {
                     this.openPetGUI(var21);
                  } else if (var43 == 20) {
                     this.openWheelGUI(var21);
                  } else if (var43 == 24) {
                     this.openMinerGUI(var21);
                  } else if (var43 == 31) {
                     this.openMainMenu(var21);
                  }
               }
            } else if (var2.contains("ŞANS ÇARKI") || var2.contains("ÇARK DÖNÜYOR")) {
               var1.setCancelled(true);
               if (var1.getWhoClicked() instanceof Player) {
                  Player var20 = (Player)var1.getWhoClicked();
                  int var42 = var1.getRawSlot();
                  if (var42 == 22) {
                     long var66 = System.currentTimeMillis();
                     long var85 = this.dailyWheelSpins.getOrDefault(var20.getUniqueId(), 0L);
                     boolean var10 = var66 - var85 >= 86400000L;
                     this.spinWheel(var20, var10);
                  } else if (var42 == 18) {
                     this.openMainMenu(var20);
                  }
               }
            } else if (var2.contains("ÖZEL MADENCİ") || var2.contains("MADENCİ")) {
               var1.setCancelled(true);
               if (var1.getWhoClicked() instanceof Player) {
                  Player var19 = (Player)var1.getWhoClicked();
                  int var41 = var1.getRawSlot();
                  if (var41 == 10) {
                     boolean var62 = this.autoSmeltEnabled.getOrDefault(var19.getUniqueId(), false);
                     this.autoSmeltEnabled.put(var19.getUniqueId(), !var62);
                     var19.sendMessage(
                        ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &eOtomatik Eritme: " + (!var62 ? "&a[AÇIK]" : "&c[KAPALI]"))
                     );
                     this.openMinerGUI(var19);
                  } else if (var41 == 12) {
                     boolean var63 = this.magnetEnabled.getOrDefault(var19.getUniqueId(), false);
                     this.magnetEnabled.put(var19.getUniqueId(), !var63);
                     var19.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &eMıknatıs Modu: " + (!var63 ? "&a[AÇIK]" : "&c[KAPALI]")));
                     this.openMinerGUI(var19);
                  } else if (var41 == 14) {
                     boolean var64 = this.hasteAuraEnabled.getOrDefault(var19.getUniqueId(), false);
                     this.hasteAuraEnabled.put(var19.getUniqueId(), !var64);
                     var19.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &eAcele Aurası: " + (!var64 ? "&a[AÇIK]" : "&c[KAPALI]")));
                     this.openMinerGUI(var19);
                  } else if (var41 == 16) {
                     boolean var65 = this.hammer3x3Enabled.getOrDefault(var19.getUniqueId(), false);
                     this.hammer3x3Enabled.put(var19.getUniqueId(), !var65);
                     var19.sendMessage(
                        ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &e3x3 Çekiç Kazısı: " + (!var65 ? "&a[AÇIK]" : "&c[KAPALI]"))
                     );
                     this.openMinerGUI(var19);
                  } else if (var41 == 18) {
                     this.openMainMenu(var19);
                  }
               }
            }
         } else {
            var1.setCancelled(true);
            if (var1.getWhoClicked() instanceof Player) {
               Player var18 = (Player)var1.getWhoClicked();
               int var40 = var1.getRawSlot();
               int var6 = var3.lastIndexOf(45);
               String var7 = var3.substring(var6 + 1).trim();
               Player var8 = Bukkit.getPlayerExact(var7);
               if (var8 == null) {
                  var8 = Bukkit.getPlayer(var7);
               }

               if (var8 != null && var8.isOnline()) {
                  if (var40 == 10) {
                     var18.closeInventory();
                     this.sendDuelRequest(var18, var8, EdgeMenu.DuelMode.CRYSTAL);
                  } else if (var40 == 12) {
                     var18.closeInventory();
                     this.sendDuelRequest(var18, var8, EdgeMenu.DuelMode.AXE);
                  } else if (var40 == 14) {
                     var18.closeInventory();
                     this.sendDuelRequest(var18, var8, EdgeMenu.DuelMode.MACE);
                  } else if (var40 == 22) {
                     this.openProfileGUI(var18, var8);
                  }
               } else {
                  var18.sendMessage(ChatColor.RED + "Oyuncu çevrim dışı!");
                  var18.closeInventory();
               }
            }
         }
      } else {
         var1.setCancelled(true);
         if (var1.getWhoClicked() instanceof Player) {
            Player var4 = (Player)var1.getWhoClicked();
            int var5 = var1.getRawSlot();
            if (var5 == 10) {
               if (var1.isRightClick()) {
                  var4.closeInventory();
                  this.handleJoinDuelQueue(var4, EdgeMenu.DuelMode.CRYSTAL);
               } else {
                  this.openDuelPlayerSelectGUI(var4, EdgeMenu.DuelMode.CRYSTAL, 1);
               }
            } else if (var5 == 12) {
               if (var1.isRightClick()) {
                  var4.closeInventory();
                  this.handleJoinDuelQueue(var4, EdgeMenu.DuelMode.AXE);
               } else {
                  this.openDuelPlayerSelectGUI(var4, EdgeMenu.DuelMode.AXE, 1);
               }
            } else if (var5 == 14) {
               if (var1.isRightClick()) {
                  var4.closeInventory();
                  this.handleJoinDuelQueue(var4, EdgeMenu.DuelMode.MACE);
               } else {
                  this.openDuelPlayerSelectGUI(var4, EdgeMenu.DuelMode.MACE, 1);
               }
            } else if (var5 == 22) {
               this.openMainMenu(var4);
            }
         }
      }
   }

   private boolean viewerIsTarget(Player var1, OfflinePlayer var2) {
      return var1 != null && var2 != null && var1.getUniqueId().equals(var2.getUniqueId());
   }

   public void handleJoinDuelQueue(Player var1, EdgeMenu.DuelMode var2) {
      if (this.activeDuels.containsKey(var1.getUniqueId())) {
         var1.sendMessage(ChatColor.RED + "Şu anda zaten bir düellodasınız!");
      } else {
         Queue var3 = this.duelQueues.computeIfAbsent(var2, var0 -> new LinkedList<>());
         if (var3.contains(var1.getUniqueId())) {
            var3.remove(var1.getUniqueId());
            var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &c" + var2.name + " &7eşleşme sırasından ayrıldınız."));
            var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
         } else {
            this.leaveAllDuelQueues(var1);

            while (!var3.isEmpty()) {
               UUID var4 = (UUID)var3.poll();
               if (var4 != null && !var4.equals(var1.getUniqueId())) {
                  Player var5 = Bukkit.getPlayer(var4);
                  if (var5 != null && var5.isOnline() && !this.activeDuels.containsKey(var4)) {
                     var1.sendMessage(
                        ChatColor.translateAlternateColorCodes(
                           '&', "&x&6&3&6&6&F&1✦ &a&lRAKİP BULUNDU! &e" + var5.getName() + " &7ile " + var2.name + " maçı başlıyor!"
                        )
                     );
                     var5.sendMessage(
                        ChatColor.translateAlternateColorCodes(
                           '&', "&x&6&3&6&6&F&1✦ &a&lRAKİP BULUNDU! &e" + var1.getName() + " &7ile " + var2.name + " maçı başlıyor!"
                        )
                     );
                     this.startDuel(var5, var1, var2);
                     return;
                  }
               }
            }

            var3.add(var1.getUniqueId());
            var1.sendTitle(ChatColor.GOLD + "⏳ SIRAYA GİRİLDİ", ChatColor.YELLOW + var2.name + " Rakip Bekleniyor...", 10, 50, 10);
            var1.sendMessage(
               ChatColor.translateAlternateColorCodes(
                  '&', "&x&6&3&6&6&F&1✦ &e" + var2.name + " &7otomatik eşleşme sırasına girdiniz. Sıradan çıkmak için: &c/duel queue leave"
               )
            );
            var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 1.5F);
         }
      }
   }

   public void leaveAllDuelQueues(Player var1) {
      if (var1 != null) {
         for (Queue var3 : this.duelQueues.values()) {
            var3.remove(var1.getUniqueId());
         }
      }
   }

   public void openDuelModeSelectionGUI(Player var1) {
      Inventory var2 = Bukkit.createInventory(null, 27, DUEL_MODE_GUI_TITLE);
      ItemStack var3 = this.createItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);

      for (int var4 = 0; var4 < 27; var4++) {
         var2.setItem(var4, var3);
      }

      var2.setItem(
         10,
         this.createItem(
            Material.END_CRYSTAL,
            "&d&l\ud83d\udd2e CRYSTAL PVP (1v1)",
            Arrays.asList(
               "&7Patlayıcı kristaller, obsidian ve totemlerle",
               "&7yüksek tempolu taktiksel dövüş modu.",
               "",
               "&e&l⚔ Mod Detayları:",
               "&7● Zırh: &fFull Koruma IV Netherite Set",
               "&7● Silahlar: &fNetherite Kılıç & Kazma & Arbalet",
               "&7● Ekipman: &fEnd Crystal, Anchor, Totemler",
               "&7● Arena: &dObsidian Zemin & Bariyer Korumalı",
               "",
               "&a▶ Sol Tık: &eOyuncu Listesinden Rakip Seç",
               "&b▶ Sağ Tık: &6⚡ Hızlı Eşleşme Sırasına Gir"
            )
         )
      );
      var2.setItem(
         12,
         this.createItem(
            Material.NETHERITE_AXE,
            "&6&l\ud83e\ude93 AXE PVP (1v1)",
            Arrays.asList(
               "&7Balta, kalkan, yay ve desenli taş arenada",
               "&7saf bilek ve kalkan kırma dövüşü.",
               "",
               "&e&l⚔ Mod Detayları:",
               "&7● Zırh: &fFull Koruma IV Elmas Set",
               "&7● Silahlar: &fNetherite Balta, Kılıç, Yay/Arbalet",
               "&7● Ekipman: &fKalkan, Altın Elma, İyileşme İksirleri",
               "&7● Arena: &eDesenli Taş & Kırıktaş Arenası",
               "",
               "&a▶ Sol Tık: &eOyuncu Listesinden Rakip Seç",
               "&b▶ Sağ Tık: &6⚡ Hızlı Eşleşme Sırasına Gir"
            )
         )
      );
      var2.setItem(
         14,
         this.createItem(
            Material.MACE,
            "&b&l\ud83d\udd28 MACE PVP (1v1)",
            Arrays.asList(
               "&7Rüzgar Patlaması III, Gürz ve Rüzgar Yükleriyle",
               "&7havada uçuşup yüksekten kritik vurma modu!",
               "",
               "&e&l⚔ Mod Detayları:",
               "&7● Zırh: &fFull Koruma IV Netherite Set",
               "&7● Silah: &fGürz (Wind Burst III, Density V, Breach IV)",
               "&7● Ekipman: &f64x Rüzgar Yükü, Totemler, Büyülü Elma",
               "&7● Arena: &b25 Blok Yüksek Tavanlı Özel Bakır Arena",
               "",
               "&a▶ Sol Tık: &eOyuncu Listesinden Rakip Seç",
               "&b▶ Sağ Tık: &6⚡ Hızlı Eşleşme Sırasına Gir"
            )
         )
      );
      EdgeMenu.DuelStats var13 = this.getDuelStats(var1.getUniqueId());
      int var5 = var13.crystalWins + var13.axeWins + var13.maceWins;
      int var6 = var13.crystalLosses + var13.axeLosses + var13.maceLosses;
      double var7 = var6 == 0 ? var5 : Math.round((double)var5 / var6 * 100.0) / 100.0;
      ItemStack var9 = new ItemStack(Material.PLAYER_HEAD);
      SkullMeta var10 = (SkullMeta)var9.getItemMeta();
      if (var10 != null) {
         try {
            var10.setOwningPlayer(var1);
         } catch (Throwable var12) {
         }

         var10.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&6&l\ud83c\udfc6 SENİN DÜELLO İSTATİSTİKLERİN"));
         var10.setLore(
            Arrays.asList(
               ChatColor.translateAlternateColorCodes('&', "&d\ud83d\udd2e Crystal PvP: &a" + var13.crystalWins + " G &7/ &c" + var13.crystalLosses + " M"),
               ChatColor.translateAlternateColorCodes('&', "&6\ud83e\ude93 Axe PvP: &a" + var13.axeWins + " G &7/ &c" + var13.axeLosses + " M"),
               ChatColor.translateAlternateColorCodes('&', "&b\ud83d\udd28 Mace PvP: &a" + var13.maceWins + " G &7/ &c" + var13.maceLosses + " M"),
               ChatColor.translateAlternateColorCodes('&', "&7● Toplam Galibiyet: &f" + var5),
               ChatColor.translateAlternateColorCodes('&', "&7● K/D Oranı: &e" + var7),
               "",
               ChatColor.translateAlternateColorCodes('&', "&7Ödül: &a+50.000 ₺ &7ve &b+50 EP &7(Kaybedenden kesilmez!)")
            )
         );
         var9.setItemMeta(var10);
      }

      var2.setItem(16, var9);
      var2.setItem(22, this.createItem(Material.ARROW, "&c&l\ud83c\udfe0 Ana Menüye Dön", Arrays.asList("&7Merkezi menüye döner.")));
      var1.openInventory(var2);
      var1.playSound(var1.getLocation(), Sound.ITEM_ARMOR_EQUIP_NETHERITE, 1.0F, 1.0F);
   }

   public void openDuelModeSelectionForTarget(Player var1, OfflinePlayer var2) {
      if (var2 != null && var2.getName() != null) {
         String var3 = var2.getName();
         String var4 = ChatColor.translateAlternateColorCodes('&', "&8⚔️ &x&6&3&6&6&F&1&lDÜELLO &8- &f" + var3);
         Inventory var5 = Bukkit.createInventory(null, 27, var4);
         ItemStack var6 = this.createItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);

         for (int var7 = 0; var7 < 27; var7++) {
            var5.setItem(var7, var6);
         }

         var5.setItem(
            10,
            this.createItem(
               Material.END_CRYSTAL,
               "&d&l\ud83d\udd2e CRYSTAL PVP (1v1)",
               Arrays.asList(
                  "&7Rakip: &f" + var3,
                  "&7Netherite Set, End Crystal, Anchor, Totem",
                  "",
                  "&a▶ Tıkla: &e" + var3 + " &7oyuncusuna &dCrystal PvP &7teklifi gönder!"
               )
            )
         );
         var5.setItem(
            12,
            this.createItem(
               Material.NETHERITE_AXE,
               "&6&l\ud83e\ude93 AXE PVP (1v1)",
               Arrays.asList(
                  "&7Rakip: &f" + var3, "&7Elmas Set, Balta, Kalkan, Altın Elma, Yay", "", "&a▶ Tıkla: &e" + var3 + " &7oyuncusuna &6Axe PvP &7teklifi gönder!"
               )
            )
         );
         var5.setItem(
            14,
            this.createItem(
               Material.MACE,
               "&b&l\ud83d\udd28 MACE PVP (1v1)",
               Arrays.asList(
                  "&7Rakip: &f" + var3,
                  "&7Netherite Set, Gürz (Wind Burst III), Rüzgar Yükü",
                  "",
                  "&a▶ Tıkla: &e" + var3 + " &7oyuncusuna &bMace PvP &7teklifi gönder!"
               )
            )
         );
         EdgeMenu.DuelStats var12 = this.getDuelStats(var2.getUniqueId());
         ItemStack var8 = new ItemStack(Material.PLAYER_HEAD);
         SkullMeta var9 = (SkullMeta)var8.getItemMeta();
         if (var9 != null) {
            try {
               var9.setOwningPlayer(var2);
            } catch (Throwable var11) {
            }

            var9.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &f&l" + var3 + " &7Düello Bilgisi"));
            var9.setLore(
               Arrays.asList(
                  ChatColor.translateAlternateColorCodes('&', "&7● Takım: &e" + this.getPlayerTeam(var2.getUniqueId())),
                  ChatColor.translateAlternateColorCodes('&', "&7● Rütbe: &f" + this.getPlayerRank(var2)),
                  ChatColor.translateAlternateColorCodes('&', "&d\ud83d\udd2e Crystal PvP: &a" + var12.crystalWins + " G &7/ &c" + var12.crystalLosses + " M"),
                  ChatColor.translateAlternateColorCodes('&', "&6\ud83e\ude93 Axe PvP: &a" + var12.axeWins + " G &7/ &c" + var12.axeLosses + " M"),
                  ChatColor.translateAlternateColorCodes('&', "&b\ud83d\udd28 Mace PvP: &a" + var12.maceWins + " G &7/ &c" + var12.maceLosses + " M")
               )
            );
            var8.setItemMeta(var9);
         }

         var5.setItem(16, var8);
         var5.setItem(22, this.createItem(Material.ARROW, "&c&l◀ Geri Dön", Arrays.asList("&7Geri döner.")));
         var1.openInventory(var5);
         var1.playSound(var1.getLocation(), Sound.BLOCK_CHEST_OPEN, 1.0F, 1.2F);
      } else {
         var1.sendMessage(ChatColor.RED + "Geçersiz oyuncu!");
      }
   }

   public void openDuelPlayerSelectGUI(Player var1, EdgeMenu.DuelMode var2, int var3) {
      ArrayList var4 = new ArrayList();

      for (Player var6 : Bukkit.getOnlinePlayers()) {
         if (!var6.getUniqueId().equals(var1.getUniqueId()) && (!this.vanishedStaff.contains(var6.getUniqueId()) || this.isStaffOrOwner(var1))) {
            var4.add(var6);
         }
      }

      byte var25 = 45;
      int var26 = var4.size();
      int var7 = Math.max(1, (int)Math.ceil((double)var26 / var25));
      if (var3 < 1) {
         var3 = 1;
      }

      if (var3 > var7) {
         var3 = var7;
      }

      String var8 = var2 == EdgeMenu.DuelMode.CRYSTAL ? "Crystal" : (var2 == EdgeMenu.DuelMode.MACE ? "Mace" : "Axe");
      String var9 = ChatColor.translateAlternateColorCodes('&', "&8⚔️ &x&6&3&6&6&F&1&lRAKİP SEÇ &8- &e" + var8 + " &8[" + var3 + "/" + var7 + "]");
      Inventory var10 = Bukkit.createInventory(null, 54, var9);
      ItemStack var11 = this.createItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);

      for (int var12 = 45; var12 < 54; var12++) {
         var10.setItem(var12, var11);
      }

      int var27 = (var3 - 1) * var25;
      int var13 = Math.min(var27 + var25, var26);

      for (int var14 = var27; var14 < var13; var14++) {
         Player var15 = (Player)var4.get(var14);
         int var16 = var14 - var27;
         ItemStack var17 = new ItemStack(Material.PLAYER_HEAD);
         SkullMeta var18 = (SkullMeta)var17.getItemMeta();
         if (var18 != null) {
            try {
               var18.setOwningPlayer(var15);
            } catch (Throwable var24) {
            }

            EdgeMenu.DuelStats var19 = this.getDuelStats(var15.getUniqueId());
            int var20 = var19.crystalWins + var19.axeWins + var19.maceWins;
            int var21 = var19.crystalLosses + var19.axeLosses + var19.maceLosses;
            double var22 = var21 == 0 ? var20 : Math.round((double)var20 / var21 * 100.0) / 100.0;
            var18.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &f&l" + var15.getName()));
            var18.setLore(
               Arrays.asList(
                  ChatColor.translateAlternateColorCodes('&', "&7● Takım: &e" + this.getPlayerTeam(var15.getUniqueId())),
                  ChatColor.translateAlternateColorCodes('&', "&7● Rütbe: &f" + this.getPlayerRank(var15)),
                  ChatColor.translateAlternateColorCodes('&', "&7● Ping: &a" + var15.getPing() + " ms"),
                  "",
                  ChatColor.translateAlternateColorCodes('&', "&e&l\ud83d\udcca Düello İstatistikleri:"),
                  ChatColor.translateAlternateColorCodes('&', "&d\ud83d\udd2e Crystal PvP: &a" + var19.crystalWins + " G &7/ &c" + var19.crystalLosses + " M"),
                  ChatColor.translateAlternateColorCodes('&', "&6\ud83e\ude93 Axe PvP: &a" + var19.axeWins + " G &7/ &c" + var19.axeLosses + " M"),
                  ChatColor.translateAlternateColorCodes('&', "&b\ud83d\udd28 Mace PvP: &a" + var19.maceWins + " G &7/ &c" + var19.maceLosses + " M"),
                  ChatColor.translateAlternateColorCodes('&', "&7● Toplam K/D: &e" + var22),
                  "",
                  ChatColor.translateAlternateColorCodes('&', "&a▶ Sol Tık: &eDüello Teklifi Gönder! (&f" + var2.name + "&e)"),
                  ChatColor.translateAlternateColorCodes('&', "&b▶ Sağ Tık: &7Profili Görüntüle")
               )
            );
            var17.setItemMeta(var18);
         }

         var10.setItem(var16, var17);
      }

      if (var4.isEmpty()) {
         var10.setItem(
            22, this.createItem(Material.BARRIER, "&cÇevrim İçi Rakip Bulunamadı", Arrays.asList("&7Şu anda düello yapabileceğiniz başka bir oyuncu yok."))
         );
      }

      if (var3 > 1) {
         var10.setItem(45, this.createItem(Material.ARROW, "&a◀ Önceki Sayfa", null));
      } else {
         var10.setItem(45, this.createItem(Material.ARROW, "&a◀ Mod Seçimine Dön", null));
      }

      var10.setItem(
         48,
         this.createItem(
            Material.BEACON,
            "&e&l⚔ Seçilen Mod: &f" + var2.name,
            Arrays.asList(
               ChatColor.translateAlternateColorCodes('&', "&7● Aktif Adaylar: &a" + var26 + " Oyuncu"),
               ChatColor.translateAlternateColorCodes('&', "&7● Sayfa: &e" + var3 + " &7/ &e" + var7)
            )
         )
      );
      var10.setItem(49, this.createItem(Material.NETHER_STAR, "&a&l\ud83c\udfe0 Ana Menü", Arrays.asList("&7Merkezi menüye döner.")));
      var10.setItem(50, this.createItem(Material.COMPASS, "&b&l\ud83d\udd04 Listeyi Yenile", Arrays.asList("&7Oyuncu listesini yeniler.")));
      if (var3 < var7) {
         var10.setItem(53, this.createItem(Material.ARROW, "&aSonraki Sayfa ▶", null));
      }

      var1.openInventory(var10);
      var1.playSound(var1.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 0.8F, 1.2F);
   }

   public void sendDuelRequest(final Player var1, final Player var2, EdgeMenu.DuelMode var3) {
      if (var1 != null && var2 != null && var1.isOnline() && var2.isOnline()) {
         if (var1.equals(var2)) {
            var1.sendMessage(ChatColor.RED + "Kendinize düello teklif edemezsiniz!");
         } else if (!this.activeDuels.containsKey(var1.getUniqueId()) && !this.activeDuels.containsKey(var2.getUniqueId())) {
            this.pendingDuelInvites.put(var2.getUniqueId(), new EdgeMenu.DuelInvite(var1.getUniqueId(), var3));
            var1.sendMessage(
               ChatColor.translateAlternateColorCodes(
                  '&', "&x&6&3&6&6&F&1✦ &a" + var2.getName() + " &7oyuncusuna &e&l" + var3.name + " &7düello teklifi gönderildi!"
               )
            );
            var1.playSound(var1.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0F, 1.2F);
            var2.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
            var2.sendMessage(
               ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &a&l" + var1.getName() + " &7sana &e&l" + var3.name + " &7düellosu teklif etti!")
            );
            var2.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● Mod Açıklaması: " + var3.desc));
            var2.sendMessage(ChatColor.translateAlternateColorCodes('&', " &e▶ Kabul etmek için: &f/duel accept &7veya &f/duel kabul"));
            var2.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
            var2.playSound(var2.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 1.5F);
            (new BukkitRunnable() {
               public void run() {
                  EdgeMenu.DuelInvite var1x = EdgeMenu.this.pendingDuelInvites.get(var2.getUniqueId());
                  if (var1x != null && var1x.sender.equals(var1.getUniqueId())) {
                     EdgeMenu.this.pendingDuelInvites.remove(var2.getUniqueId());
                     if (var1.isOnline()) {
                        var1.sendMessage(ChatColor.RED + var2.getName() + " için düello teklifinin süresi doldu.");
                     }
                  }
               }
            }).runTaskLater(this, 1200L);
         } else {
            var1.sendMessage(ChatColor.RED + "Oyunculardan biri şu anda zaten bir düelloda!");
         }
      }
   }

   private void handleDuelCommand(Player var1, String[] var2) {
      if (var2.length == 0) {
         this.openDuelModeSelectionGUI(var1);
      } else if (!var2[0].equalsIgnoreCase("queue") && !var2[0].equalsIgnoreCase("sira") && !var2[0].equalsIgnoreCase("siraya")) {
         if (var2[0].equalsIgnoreCase("accept") || var2[0].equalsIgnoreCase("kabul")) {
            EdgeMenu.DuelInvite var8 = this.pendingDuelInvites.get(var1.getUniqueId());
            if (var8 == null) {
               var1.sendMessage(ChatColor.RED + "Bekleyen herhangi bir düello davetiniz bulunmuyor.");
            } else {
               Player var11 = Bukkit.getPlayer(var8.sender);
               this.pendingDuelInvites.remove(var1.getUniqueId());
               if (var11 != null && var11.isOnline()) {
                  this.startDuel(var11, var1, var8.mode);
               } else {
                  var1.sendMessage(ChatColor.RED + "Davet gönderen oyuncu oyunda değil.");
               }
            }
         } else if (!var2[0].equalsIgnoreCase("leave") && !var2[0].equalsIgnoreCase("ayril")) {
            Player var7 = Bukkit.getPlayer(var2[0]);
            if (var7 != null && var7.isOnline()) {
               if (var2.length >= 2) {
                  String var10 = var2[1].toLowerCase();
                  EdgeMenu.DuelMode var12 = EdgeMenu.DuelMode.CRYSTAL;
                  if (var10.contains("mace") || var10.contains("gurz") || var10.contains("gürz")) {
                     var12 = EdgeMenu.DuelMode.MACE;
                  } else if (var10.contains("axe") || var10.contains("balta")) {
                     var12 = EdgeMenu.DuelMode.AXE;
                  }

                  this.sendDuelRequest(var1, var7, var12);
               } else {
                  this.openDuelModeSelectionForTarget(var1, var7);
               }
            } else {
               var1.sendMessage(ChatColor.RED + "Oyuncu bulunamadı veya çevrim dışı.");
            }
         } else {
            EdgeMenu.ActiveDuel var6 = this.activeDuels.get(var1.getUniqueId());
            if (var6 == null) {
               var1.sendMessage(ChatColor.RED + "Şu anda aktif bir düelloda değilsiniz.");
            } else {
               UUID var9 = var6.player1.equals(var1.getUniqueId()) ? var6.player2 : var6.player1;
               Player var5 = Bukkit.getPlayer(var9);
               this.endDuel(var6, var5, var1, "pes etti");
            }
         }
      } else if (var2.length < 2 || !var2[1].equalsIgnoreCase("leave") && !var2[1].equalsIgnoreCase("ayril") && !var2[1].equalsIgnoreCase("cik")) {
         EdgeMenu.DuelMode var3 = EdgeMenu.DuelMode.CRYSTAL;
         if (var2.length >= 2) {
            String var4 = var2[1].toLowerCase();
            if (var4.contains("mace") || var4.contains("gurz") || var4.contains("gürz")) {
               var3 = EdgeMenu.DuelMode.MACE;
            } else if (var4.contains("axe") || var4.contains("balta")) {
               var3 = EdgeMenu.DuelMode.AXE;
            }
         }

         this.handleJoinDuelQueue(var1, var3);
      } else {
         this.leaveAllDuelQueues(var1);
         var1.sendMessage(ChatColor.RED + "Tüm eşleşme sıralarından ayrıldınız.");
      }
   }

   private void startDuel(final Player var1, final Player var2, final EdgeMenu.DuelMode var3) {
      if (this.duelWorld == null) {
         this.setupDuelWorld();
      }

      HashSet var4 = new HashSet();

      for (EdgeMenu.ActiveDuel var6 : this.activeDuels.values()) {
         var4.add(var6.arenaId);
      }

      int var10 = 0;

      while (var4.contains(var10)) {
         var10++;
      }

      this.buildArena(this.duelWorld, var10, var3);
      this.cleanArenaEntities(this.duelWorld, var10);
      this.savePlayerState(var1);
      this.savePlayerState(var2);
      final EdgeMenu.ActiveDuel var11 = new EdgeMenu.ActiveDuel(var10, var1.getUniqueId(), var2.getUniqueId(), var3);
      this.activeDuels.put(var1.getUniqueId(), var11);
      this.activeDuels.put(var2.getUniqueId(), var11);
      int var7 = var10 * 500;
      Location var8 = new Location(this.duelWorld, var7 - 15.5, 65.0, -15.5, -45.0F, 0.0F);
      Location var9 = new Location(this.duelWorld, var7 + 15.5, 65.0, 15.5, 135.0F, 0.0F);
      var1.teleport(var8);
      var2.teleport(var9);
      if (var3 == EdgeMenu.DuelMode.AXE) {
         this.equipAxePvPKit(var1);
         this.equipAxePvPKit(var2);
      } else if (var3 == EdgeMenu.DuelMode.MACE) {
         this.equipMacePvPKit(var1);
         this.equipMacePvPKit(var2);
      } else {
         this.equipCrystalPvPKit(var1);
         this.equipCrystalPvPKit(var2);
      }

      (new BukkitRunnable() {
         int count = 3;

         public void run() {
            if (var1.isOnline() && var2.isOnline()) {
               if (this.count > 0) {
                  var1.sendTitle("" + ChatColor.RED + this.count, ChatColor.YELLOW + var3.name + " Hazırlan!", 0, 25, 5);
                  var2.sendTitle("" + ChatColor.RED + this.count, ChatColor.YELLOW + var3.name + " Hazırlan!", 0, 25, 5);
                  var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 1.0F);
                  var2.playSound(var2.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 1.0F);
                  this.count--;
               } else {
                  var1.sendTitle(ChatColor.GREEN + "DÖVÜŞ BAŞLADI!", ChatColor.GOLD + var3.name, 5, 30, 10);
                  var2.sendTitle(ChatColor.GREEN + "DÖVÜŞ BAŞLADI!", ChatColor.GOLD + var3.name, 5, 30, 10);
                  var1.playSound(var1.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 0.7F, 1.2F);
                  var2.playSound(var2.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 0.7F, 1.2F);
                  var11.started = true;
                  this.cancel();
               }
            } else {
               this.cancel();
            }
         }
      }).runTaskTimer(this, 0L, 20L);
   }

   private void equipAxePvPKit(Player var1) {
      var1.getInventory().clear();

      for (PotionEffect var3 : var1.getActivePotionEffects()) {
         var1.removePotionEffect(var3.getType());
      }

      var1.setGameMode(GameMode.SURVIVAL);
      var1.setHealth(20.0);
      var1.setFoodLevel(20);
      ItemStack var11 = new ItemStack(Material.DIAMOND_HELMET);
      this.addSafeEnchant(var11, "PROTECTION_ENVIRONMENTAL", 4);
      this.addSafeEnchant(var11, "DURABILITY", 3);
      this.addSafeEnchant(var11, "MENDING", 1);
      ItemStack var12 = new ItemStack(Material.DIAMOND_CHESTPLATE);
      this.addSafeEnchant(var12, "PROTECTION_ENVIRONMENTAL", 4);
      this.addSafeEnchant(var12, "DURABILITY", 3);
      this.addSafeEnchant(var12, "MENDING", 1);
      ItemStack var4 = new ItemStack(Material.DIAMOND_LEGGINGS);
      this.addSafeEnchant(var4, "PROTECTION_ENVIRONMENTAL", 4);
      this.addSafeEnchant(var4, "DURABILITY", 3);
      this.addSafeEnchant(var4, "MENDING", 1);
      ItemStack var5 = new ItemStack(Material.DIAMOND_BOOTS);
      this.addSafeEnchant(var5, "PROTECTION_ENVIRONMENTAL", 4);
      this.addSafeEnchant(var5, "PROTECTION_FALL", 4);
      this.addSafeEnchant(var5, "DURABILITY", 3);
      this.addSafeEnchant(var5, "MENDING", 1);
      var1.getInventory().setHelmet(var11);
      var1.getInventory().setChestplate(var12);
      var1.getInventory().setLeggings(var4);
      var1.getInventory().setBoots(var5);
      ItemStack var6 = new ItemStack(Material.NETHERITE_AXE);
      this.addSafeEnchant(var6, "DAMAGE_ALL", 5);
      this.addSafeEnchant(var6, "DURABILITY", 3);
      ItemStack var7 = new ItemStack(Material.NETHERITE_SWORD);
      this.addSafeEnchant(var7, "DAMAGE_ALL", 5);
      this.addSafeEnchant(var7, "DURABILITY", 3);
      ItemStack var8 = new ItemStack(Material.CROSSBOW);
      this.addSafeEnchant(var8, "QUICK_CHARGE", 3);
      this.addSafeEnchant(var8, "PIERCING", 4);
      this.addSafeEnchant(var8, "DURABILITY", 3);
      ItemStack var9 = new ItemStack(Material.SHIELD);
      this.addSafeEnchant(var9, "DURABILITY", 3);
      var1.getInventory().setItem(0, var6);
      var1.getInventory().setItem(1, var7);
      var1.getInventory().setItem(2, var8);
      var1.getInventory().setItem(3, new ItemStack(Material.GOLDEN_APPLE, 16));
      var1.getInventory().setItem(4, this.createPotion(PotionType.HEALING));
      var1.getInventory().setItem(5, this.createPotion(PotionType.SWIFTNESS));
      var1.getInventory().setItem(6, new ItemStack(Material.ARROW, 64));
      var1.getInventory().setItem(7, new ItemStack(Material.ENDER_PEARL, 4));
      var1.getInventory().setItem(8, new ItemStack(Material.GOLDEN_CARROT, 64));
      var1.getInventory().setItemInOffHand(var9);

      for (int var10 = 9; var10 <= 26; var10++) {
         if (var10 % 3 == 0) {
            var1.getInventory().setItem(var10, this.createPotion(PotionType.HEALING));
         } else if (var10 % 3 == 1) {
            var1.getInventory().setItem(var10, new ItemStack(Material.GOLDEN_APPLE, 4));
         } else {
            var1.getInventory().setItem(var10, this.createPotion(PotionType.SWIFTNESS));
         }
      }
   }

   private void savePlayerState(Player var1) {
      EdgeMenu.SavedPlayerState var2 = new EdgeMenu.SavedPlayerState();
      var2.contents = (ItemStack[])var1.getInventory().getContents().clone();
      var2.armor = (ItemStack[])var1.getInventory().getArmorContents().clone();
      var2.extraOffhand = var1.getInventory().getItemInOffHand().clone();
      var2.returnLocation = var1.getLocation().clone();
      var2.gameMode = var1.getGameMode();
      var2.health = var1.getHealth();
      var2.foodLevel = var1.getFoodLevel();
      var2.exp = var1.getExp();
      var2.level = var1.getLevel();
      var2.activeEffects = new ArrayList<>(var1.getActivePotionEffects());
      this.savedStates.put(var1.getUniqueId(), var2);
   }

   private void restorePlayerState(Player var1) {
      EdgeMenu.SavedPlayerState var2 = this.savedStates.remove(var1.getUniqueId());
      if (var2 != null) {
         var1.getInventory().clear();
         var1.getInventory().setContents(var2.contents);
         var1.getInventory().setArmorContents(var2.armor);
         var1.getInventory().setItemInOffHand(var2.extraOffhand);
         var1.setGameMode(var2.gameMode);
         var1.setHealth(Math.min(var2.health, 20.0));
         var1.setFoodLevel(var2.foodLevel);
         var1.setExp(var2.exp);
         var1.setLevel(var2.level);

         for (PotionEffect var4 : var1.getActivePotionEffects()) {
            var1.removePotionEffect(var4.getType());
         }

         for (PotionEffect var6 : var2.activeEffects) {
            var1.addPotionEffect(var6);
         }

         if (var2.returnLocation != null && var2.returnLocation.getWorld() != null) {
            var1.teleport(var2.returnLocation);
         }
      }
   }

   private void equipCrystalPvPKit(Player var1) {
      var1.getInventory().clear();

      for (PotionEffect var3 : var1.getActivePotionEffects()) {
         var1.removePotionEffect(var3.getType());
      }

      var1.setGameMode(GameMode.SURVIVAL);
      var1.setHealth(20.0);
      var1.setFoodLevel(20);
      ItemStack var12 = new ItemStack(Material.NETHERITE_HELMET);
      var12.addEnchantment(Enchantment.PROTECTION, 4);
      var12.addEnchantment(Enchantment.UNBREAKING, 3);
      var12.addEnchantment(Enchantment.MENDING, 1);
      var12.addEnchantment(Enchantment.RESPIRATION, 3);
      var12.addEnchantment(Enchantment.AQUA_AFFINITY, 1);
      ItemStack var13 = new ItemStack(Material.NETHERITE_CHESTPLATE);
      var13.addEnchantment(Enchantment.BLAST_PROTECTION, 4);
      var13.addEnchantment(Enchantment.UNBREAKING, 3);
      var13.addEnchantment(Enchantment.MENDING, 1);
      ItemStack var4 = new ItemStack(Material.NETHERITE_LEGGINGS);
      var4.addEnchantment(Enchantment.BLAST_PROTECTION, 4);
      var4.addEnchantment(Enchantment.UNBREAKING, 3);
      var4.addEnchantment(Enchantment.MENDING, 1);

      try {
         var4.addEnchantment(Enchantment.SWIFT_SNEAK, 3);
      } catch (Exception var11) {
      }

      ItemStack var5 = new ItemStack(Material.NETHERITE_BOOTS);
      var5.addEnchantment(Enchantment.PROTECTION, 4);
      var5.addEnchantment(Enchantment.FEATHER_FALLING, 4);
      var5.addEnchantment(Enchantment.UNBREAKING, 3);
      var5.addEnchantment(Enchantment.MENDING, 1);
      var5.addEnchantment(Enchantment.DEPTH_STRIDER, 3);
      var1.getInventory().setHelmet(var12);
      var1.getInventory().setChestplate(var13);
      var1.getInventory().setLeggings(var4);
      var1.getInventory().setBoots(var5);
      ItemStack var6 = new ItemStack(Material.NETHERITE_SWORD);
      var6.addEnchantment(Enchantment.SHARPNESS, 5);
      var6.addEnchantment(Enchantment.FIRE_ASPECT, 2);
      var6.addEnchantment(Enchantment.UNBREAKING, 3);
      ItemStack var7 = new ItemStack(Material.NETHERITE_PICKAXE);
      var7.addEnchantment(Enchantment.EFFICIENCY, 5);
      var7.addEnchantment(Enchantment.UNBREAKING, 3);
      ItemStack var8 = new ItemStack(Material.CROSSBOW);

      try {
         var8.addEnchantment(Enchantment.QUICK_CHARGE, 3);
         var8.addEnchantment(Enchantment.MULTISHOT, 1);
         var8.addEnchantment(Enchantment.UNBREAKING, 3);
      } catch (Exception var10) {
      }

      var1.getInventory().setItem(0, var6);
      var1.getInventory().setItem(1, new ItemStack(Material.END_CRYSTAL, 64));
      var1.getInventory().setItem(2, new ItemStack(Material.OBSIDIAN, 64));
      var1.getInventory().setItem(3, new ItemStack(Material.RESPAWN_ANCHOR, 64));
      var1.getInventory().setItem(4, new ItemStack(Material.GLOWSTONE, 64));
      var1.getInventory().setItem(5, new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 64));
      var1.getInventory().setItem(6, new ItemStack(Material.ENDER_PEARL, 16));
      var1.getInventory().setItem(7, var7);
      var1.getInventory().setItem(8, var8);
      var1.getInventory().setItemInOffHand(new ItemStack(Material.TOTEM_OF_UNDYING));

      for (int var9 = 9; var9 <= 26; var9++) {
         if (var9 % 2 == 0) {
            var1.getInventory().setItem(var9, new ItemStack(Material.TOTEM_OF_UNDYING));
         } else if (var9 == 9 || var9 == 11) {
            var1.getInventory().setItem(var9, new ItemStack(Material.END_CRYSTAL, 64));
         } else if (var9 != 13 && var9 != 15) {
            var1.getInventory().setItem(var9, this.createPotion(PotionType.STRENGTH));
         } else {
            var1.getInventory().setItem(var9, new ItemStack(Material.OBSIDIAN, 64));
         }
      }
   }

   private void equipMacePvPKit(Player var1) {
      var1.getInventory().clear();

      for (PotionEffect var3 : var1.getActivePotionEffects()) {
         var1.removePotionEffect(var3.getType());
      }

      var1.setGameMode(GameMode.SURVIVAL);
      var1.setHealth(20.0);
      var1.setFoodLevel(20);
      ItemStack var9 = new ItemStack(Material.NETHERITE_HELMET);
      this.addSafeEnchant(var9, "PROTECTION_ENVIRONMENTAL", 4);
      this.addSafeEnchant(var9, "DURABILITY", 3);
      this.addSafeEnchant(var9, "MENDING", 1);
      this.addSafeEnchant(var9, "RESPIRATION", 3);
      ItemStack var10 = new ItemStack(Material.NETHERITE_CHESTPLATE);
      this.addSafeEnchant(var10, "PROTECTION_ENVIRONMENTAL", 4);
      this.addSafeEnchant(var10, "DURABILITY", 3);
      this.addSafeEnchant(var10, "MENDING", 1);
      ItemStack var4 = new ItemStack(Material.NETHERITE_LEGGINGS);
      this.addSafeEnchant(var4, "PROTECTION_ENVIRONMENTAL", 4);
      this.addSafeEnchant(var4, "DURABILITY", 3);
      this.addSafeEnchant(var4, "MENDING", 1);
      ItemStack var5 = new ItemStack(Material.NETHERITE_BOOTS);
      this.addSafeEnchant(var5, "PROTECTION_ENVIRONMENTAL", 4);
      this.addSafeEnchant(var5, "PROTECTION_FALL", 4);
      this.addSafeEnchant(var5, "DURABILITY", 3);
      this.addSafeEnchant(var5, "MENDING", 1);
      var1.getInventory().setHelmet(var9);
      var1.getInventory().setChestplate(var10);
      var1.getInventory().setLeggings(var4);
      var1.getInventory().setBoots(var5);
      ItemStack var6 = new ItemStack(Material.MACE);
      this.addSafeEnchant(var6, "wind_burst", 3);
      this.addSafeEnchant(var6, "density", 5);
      this.addSafeEnchant(var6, "breach", 4);
      this.addSafeEnchant(var6, "DURABILITY", 3);
      this.addSafeEnchant(var6, "MENDING", 1);
      ItemStack var7 = new ItemStack(Material.NETHERITE_SWORD);
      this.addSafeEnchant(var7, "DAMAGE_ALL", 5);
      this.addSafeEnchant(var7, "FIRE_ASPECT", 2);
      this.addSafeEnchant(var7, "DURABILITY", 3);
      var1.getInventory().setItem(0, var6);
      var1.getInventory().setItem(1, var7);
      var1.getInventory().setItem(2, new ItemStack(Material.WIND_CHARGE, 64));
      var1.getInventory().setItem(3, new ItemStack(Material.WIND_CHARGE, 64));
      var1.getInventory().setItem(4, new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 64));
      var1.getInventory().setItem(5, new ItemStack(Material.ENDER_PEARL, 16));
      var1.getInventory().setItem(6, this.createPotion(PotionType.STRENGTH));
      var1.getInventory().setItem(7, this.createPotion(PotionType.SWIFTNESS));
      var1.getInventory().setItem(8, new ItemStack(Material.TOTEM_OF_UNDYING));
      var1.getInventory().setItemInOffHand(new ItemStack(Material.TOTEM_OF_UNDYING));

      for (int var8 = 9; var8 <= 26; var8++) {
         if (var8 % 2 == 0) {
            var1.getInventory().setItem(var8, new ItemStack(Material.TOTEM_OF_UNDYING));
         } else if (var8 != 9 && var8 != 11) {
            var1.getInventory().setItem(var8, this.createPotion(PotionType.HEALING));
         } else {
            var1.getInventory().setItem(var8, new ItemStack(Material.WIND_CHARGE, 64));
         }
      }
   }

   private ItemStack createPotion(PotionType var1) {
      ItemStack var2 = new ItemStack(Material.SPLASH_POTION);
      PotionMeta var3 = (PotionMeta)var2.getItemMeta();
      if (var3 != null) {
         var3.setBasePotionType(var1);
         var2.setItemMeta(var3);
      }

      return var2;
   }

   private void endDuel(EdgeMenu.ActiveDuel var1, Player var2, Player var3, String var4) {
      this.activeDuels.remove(var1.player1);
      this.activeDuels.remove(var1.player2);
      String var5 = var2 != null ? var2.getName() : "Bilinmeyen";
      String var6 = var3 != null ? var3.getName() : "Bilinmeyen";
      UUID var7 = var2 != null ? var2.getUniqueId() : null;
      UUID var8 = var3 != null ? var3.getUniqueId() : null;
      this.recordDuelResult(var7, var8, var1.mode);
      if (var2 != null) {
         try {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "eco give " + var2.getName() + " 50000");
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "points give " + var2.getName() + " 50");
         } catch (Exception var10) {
         }
      }

      Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
      Bukkit.broadcastMessage(
         ChatColor.translateAlternateColorCodes(
            '&',
            "&x&6&3&6&6&F&1✦ &c&l[EdgeDuel] &a&l"
               + var5
               + " &7oyuncusu, &c&l"
               + var6
               + " &7karşısında &e&l"
               + var1.mode.name
               + " &7düellosunu kazandı! &8("
               + var4
               + ")"
         )
      );
      Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', " &7● &a+" + var5 + " &e50.000 ₺ &7ve &b50 EP &7sistem ödülü kazandı!"));
      Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
      if (var2 != null && var2.isOnline()) {
         var2.sendTitle(ChatColor.GOLD + "\ud83c\udfc6 KAZANDIN!", ChatColor.GREEN + "+50.000 ₺ & +50 EP Sistem Ödülü!", 10, 50, 15);
         var2.playSound(var2.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.0F);
         this.restorePlayerState(var2);
      }

      if (var3 != null && var3.isOnline()) {
         var3.sendTitle(ChatColor.RED + "☠ KAYBETTİN!", ChatColor.GRAY + "İyi bir mücadeleydi! (Para kesilmedi)", 10, 50, 15);
         var3.playSound(var3.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 0.8F);
         this.restorePlayerState(var3);
      }

      if (this.duelWorld != null) {
         this.buildArena(this.duelWorld, var1.arenaId, var1.mode);
         this.cleanArenaEntities(this.duelWorld, var1.arenaId);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onPlayerDeath(PlayerDeathEvent var1) {
      final Player var2 = var1.getEntity();
      final EdgeMenu.ActiveDuel var3 = this.activeDuels.get(var2.getUniqueId());
      if (var3 != null) {
         var1.getDrops().clear();
         var1.setDroppedExp(0);
         UUID var4 = var3.player1.equals(var2.getUniqueId()) ? var3.player2 : var3.player1;
         final Player var5 = Bukkit.getPlayer(var4);
         (new BukkitRunnable() {
            public void run() {
               var2.spigot().respawn();
               EdgeMenu.this.endDuel(var3, var5, var2, "öldürüldü");
            }
         }).runTaskLater(this, 2L);
      }
   }

   @EventHandler
   public void onPlayerQuit(PlayerQuitEvent var1) {
      Player var2 = var1.getPlayer();
      this.leaveAllDuelQueues(var2);
      EdgeMenu.ActiveDuel var3 = this.activeDuels.get(var2.getUniqueId());
      if (var3 != null) {
         UUID var4 = var3.player1.equals(var2.getUniqueId()) ? var3.player2 : var3.player1;
         Player var5 = Bukkit.getPlayer(var4);
         this.endDuel(var3, var5, var2, "oyundan ayrıldı");
      }

      this.savedStates.remove(var2.getUniqueId());
      this.openProfileTargets.remove(var2.getUniqueId());
      this.adminBypassSet.remove(var2.getUniqueId());
   }

   @EventHandler(
      priority = EventPriority.LOWEST
   )
   public void onPlayerCommandPreprocess(PlayerCommandPreprocessEvent var1) {
      String var2 = var1.getMessage();
      if (this.activeDuels.containsKey(var1.getPlayer().getUniqueId())) {
         String var3 = var2.toLowerCase();
         if (!var3.startsWith("/duel leave") && !var3.startsWith("/duello ayril")) {
            var1.getPlayer().sendMessage(ChatColor.RED + "Düello sırasında komut kullanamazsınız! Ayrılmak için: /duel leave");
            var1.setCancelled(true);
            return;
         }
      }

      if (this.handleBanIpCommand(var1.getPlayer(), var2)) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.LOWEST
   )
   public void onServerCommand(ServerCommandEvent var1) {
      String var2 = "/" + var1.getCommand();
      if (this.handleBanIpCommand(var1.getSender(), var2)) {
         var1.setCancelled(true);
      }
   }

   private boolean handleBanIpCommand(CommandSender var1, String var2) {
      if (var2 != null && !var2.isEmpty()) {
         String var3 = var2.startsWith("/") ? var2.substring(1) : var2;
         String[] var4 = var3.split("\\s+");
         if (var4.length == 0) {
            return false;
         } else {
            String var5 = var4[0].toLowerCase();
            if (var5.startsWith("minecraft:") || var5.startsWith("essentials:")) {
               var5 = var5.substring(var5.indexOf(58) + 1);
            }

            if (!var5.equals("unban-ip") && !var5.equals("unbanip") && !var5.equals("pardon-ip")) {
               if (!var5.equals("ban-ip") && !var5.equals("ipban") && !var5.equals("banip") && !var5.equals("tempbanip")) {
                  return false;
               } else if (!var1.isOp()
                  && !var1.hasPermission("minecraft.command.ban-ip")
                  && !var1.hasPermission("essentials.banip")
                  && !var1.hasPermission("edgeban.admin")) {
                  var1.sendMessage(ChatColor.RED + "Bu komutu kullanmak için yetkiniz yok.");
                  return true;
               } else if (var4.length < 2) {
                  var1.sendMessage(ChatColor.RED + "Kullanım: /" + var5 + " <oyuncu|ip> [sebep]");
                  return true;
               } else {
                  String var22 = var4[1];
                  StringBuilder var7 = new StringBuilder();

                  for (int var8 = 2; var8 < var4.length; var8++) {
                     if (var7.length() > 0) {
                        var7.append(" ");
                     }

                     var7.append(var4[var8]);
                  }

                  String var23 = var7.length() > 0 ? var7.toString() : "Kurallara aykırı davranış";
                  Player var9 = Bukkit.getPlayer(var22);
                  String var10 = null;
                  String var11 = var22;
                  if (var9 != null && var9.isOnline()) {
                     var11 = var9.getName();
                     if (var9.getAddress() != null && var9.getAddress().getAddress() != null) {
                        var10 = var9.getAddress().getAddress().getHostAddress();
                     }
                  } else if (var22.matches("\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}")) {
                     var10 = var22;
                     var11 = "Bir oyuncu";
                  } else {
                     OfflinePlayer var12 = Bukkit.getOfflinePlayer(var22);
                     if (var12 != null && var12.getName() != null) {
                        var11 = var12.getName();
                     }
                  }

                  if (var10 != null) {
                     try {
                        Bukkit.getBanList(Type.IP).addBan(var10, var23, null, var1.getName());
                     } catch (Exception var19) {
                     }

                     try {
                        Bukkit.banIP(var10);
                     } catch (Exception var18) {
                     }
                  }

                  if (!var11.equals("Bir oyuncu")) {
                     try {
                        Bukkit.getBanList(Type.NAME).addBan(var11, var23, null, var1.getName());
                     } catch (Exception var17) {
                     }
                  }

                  String var24 = ChatColor.translateAlternateColorCodes(
                     '&',
                     "&4&lEdgeMC Network\n&7------------------------\n&cBu hesap sunucudan yasaklanmıştır.\n&7Sebep: &f"
                        + var23
                        + "\n&7------------------------"
                  );

                  for (Player var14 : Bukkit.getOnlinePlayers()) {
                     boolean var15 = false;
                     if (var14.getName().equalsIgnoreCase(var11)) {
                        var15 = true;
                     }

                     if (var10 != null
                        && var14.getAddress() != null
                        && var14.getAddress().getAddress() != null
                        && var10.equals(var14.getAddress().getAddress().getHostAddress())) {
                        var15 = true;
                     }

                     if (var15) {
                        Bukkit.getScheduler().runTask(this, () -> var14.kickPlayer(var24));
                     }
                  }

                  Bukkit.broadcastMessage(
                     ChatColor.translateAlternateColorCodes(
                        '&', "&x&6&3&6&6&F&1✦ &c" + var11 + " &7adlı oyuncu sunucudan yasaklandı! &8(Sebep: &e" + var23 + "&8)"
                     )
                  );
                  var1.sendMessage(ChatColor.GREEN + "✦ " + var11 + " başarıyla IP banlandı.");
                  return true;
               }
            } else if (!var1.isOp()
               && !var1.hasPermission("minecraft.command.unban-ip")
               && !var1.hasPermission("essentials.unbanip")
               && !var1.hasPermission("edgeban.admin")) {
               var1.sendMessage(ChatColor.RED + "Bu komutu kullanmak için yetkiniz yok.");
               return true;
            } else if (var4.length < 2) {
               var1.sendMessage(ChatColor.RED + "Kullanım: /" + var5 + " <ip|oyuncu>");
               return true;
            } else {
               String var6 = var4[1];

               try {
                  Bukkit.getBanList(Type.IP).pardon(var6);
                  Bukkit.unbanIP(var6);
               } catch (Exception var21) {
               }

               try {
                  Bukkit.getBanList(Type.NAME).pardon(var6);
               } catch (Exception var20) {
               }

               Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &a" + var6 + " &7adlı oyuncunun yasağı kaldırıldı."));
               return true;
            }
         }
      } else {
         return false;
      }
   }

   public void handleGrimAutoBan(CommandSender var1, String[] var2) {
      if (var2.length != 0) {
         String var3 = var2[0];
         String var4 = var2.length > 1 ? var2[1] : "Hile Tespiti";
         if (KURUCU(var3)) {
            Player var16 = KURUCU_OYUNCU();
            if (var16 != null && var16.isOnline()) {
               var16.sendMessage(
                  ChatColor.translateAlternateColorCodes(
                     '&', "&x&6&3&6&6&F&1✦ &e[GrimAC Test] &7Hile uyarısı algılandı (&f" + var4 + "&7), ancak yönetici koruması devrede."
                  )
               );
            }
         } else {
            Player var5 = KURUCU_OYUNCU();
            if (var5 != null && var5.isOnline()) {
               var5.sendMessage(
                  ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &c&l[GrimAC] &e" + var3 + " &chile kullanıyor! &8(&7" + var4 + "&8)")
               );
               var5.playSound(var5.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1.0F, 1.5F);
            }

            long var6 = 604800000L;
            Date var8 = new Date(System.currentTimeMillis() + var6);
            String var9 = "Hile Kullanımı (GrimAC: " + var4 + ")";
            Player var10 = Bukkit.getPlayer(var3);
            String var11 = null;
            if (var10 != null && var10.isOnline() && var10.getAddress() != null && var10.getAddress().getAddress() != null) {
               var11 = var10.getAddress().getAddress().getHostAddress();
            }

            try {
               Bukkit.getBanList(Type.NAME).addBan(var3, var9, var8, "GrimAC");
            } catch (Exception var15) {
            }

            if (var11 != null) {
               try {
                  Bukkit.getBanList(Type.IP).addBan(var11, var9, var8, "GrimAC");
               } catch (Exception var14) {
               }

               try {
                  Bukkit.banIP(var11);
               } catch (Exception var13) {
               }
            }

            String var12 = ChatColor.translateAlternateColorCodes(
               '&',
               "&4&lEdgeMC Network\n&7------------------------\n&cOtomatik Hile Koruması: Hesabınız 7 gün süreyle uzaklaştırılmıştır.\n&7Sebep: &f"
                  + var9
                  + "\n&7Bitiş: &e7 Gün Sonra\n&7------------------------"
            );
            if (var10 != null && var10.isOnline()) {
               Bukkit.getScheduler().runTask(this, () -> var10.kickPlayer(var12));
            }

            Bukkit.broadcastMessage(
               ChatColor.translateAlternateColorCodes(
                  '&', "&x&6&3&6&6&F&1✦ &c" + var3 + " &7adlı oyuncu &eGrimAC Hile Tespiti &7nedeniyle &c7 gün &7yasaklandı!"
               )
            );
         }
      }
   }

   private void loadDuelStats() {
      File var1 = new File(this.getDataFolder(), "duel_stats.yml");
      if (var1.exists()) {
         YamlConfiguration var2 = YamlConfiguration.loadConfiguration(var1);

         for (String var4 : var2.getKeys(false)) {
            try {
               UUID var5 = UUID.fromString(var4);
               EdgeMenu.DuelStats var6 = new EdgeMenu.DuelStats();
               var6.crystalWins = var2.getInt(var4 + ".crystalWins", 0);
               var6.crystalLosses = var2.getInt(var4 + ".crystalLosses", 0);
               var6.axeWins = var2.getInt(var4 + ".axeWins", 0);
               var6.axeLosses = var2.getInt(var4 + ".axeLosses", 0);
               var6.maceWins = var2.getInt(var4 + ".maceWins", 0);
               var6.maceLosses = var2.getInt(var4 + ".maceLosses", 0);
               this.playerDuelStats.put(var5, var6);
            } catch (Exception var7) {
            }
         }
      }
   }

   private void saveDuelStats() {
      File var1 = new File(this.getDataFolder(), "duel_stats.yml");
      YamlConfiguration var2 = new YamlConfiguration();

      for (Entry var4 : this.playerDuelStats.entrySet()) {
         String var5 = ((UUID)var4.getKey()).toString();
         EdgeMenu.DuelStats var6 = (EdgeMenu.DuelStats)var4.getValue();
         var2.set(var5 + ".crystalWins", var6.crystalWins);
         var2.set(var5 + ".crystalLosses", var6.crystalLosses);
         var2.set(var5 + ".axeWins", var6.axeWins);
         var2.set(var5 + ".axeLosses", var6.axeLosses);
         var2.set(var5 + ".maceWins", var6.maceWins);
         var2.set(var5 + ".maceLosses", var6.maceLosses);
      }

      try {
         var2.save(var1);
      } catch (Exception var7) {
      }
   }

   public EdgeMenu.DuelStats getDuelStats(UUID var1) {
      return var1 == null ? new EdgeMenu.DuelStats() : this.playerDuelStats.computeIfAbsent(var1, var0 -> new EdgeMenu.DuelStats());
   }

   public void recordDuelResult(UUID var1, UUID var2, EdgeMenu.DuelMode var3) {
      if (var1 != null) {
         EdgeMenu.DuelStats var4 = this.getDuelStats(var1);
         if (var3 == EdgeMenu.DuelMode.CRYSTAL) {
            var4.crystalWins++;
         } else if (var3 == EdgeMenu.DuelMode.AXE) {
            var4.axeWins++;
         } else if (var3 == EdgeMenu.DuelMode.MACE) {
            var4.maceWins++;
         }
      }

      if (var2 != null) {
         EdgeMenu.DuelStats var5 = this.getDuelStats(var2);
         if (var3 == EdgeMenu.DuelMode.CRYSTAL) {
            var5.crystalLosses++;
         } else if (var3 == EdgeMenu.DuelMode.AXE) {
            var5.axeLosses++;
         } else if (var3 == EdgeMenu.DuelMode.MACE) {
            var5.maceLosses++;
         }
      }

      this.saveDuelStats();
   }

   public String getPlayerRank(OfflinePlayer var1) {
      if (var1 == null) {
         return "Oyuncu";
      } else {
         if (var1.isOnline() && var1.getPlayer() != null) {
            String var2 = this.getPlaceholder(var1.getPlayer(), "%luckperms_prefix%");
            if (var2 != null && !var2.isEmpty() && !var2.contains("%")) {
               this.rankCache.put(var1.getUniqueId(), var2.trim());
               return var2.trim();
            }
         }

         if (this.rankCache.containsKey(var1.getUniqueId())) {
            return this.rankCache.get(var1.getUniqueId());
         } else {
            try {
               if (Bukkit.getPluginManager().getPlugin("LuckPerms") != null) {
                  LuckPerms var11 = LuckPermsProvider.get();
                  User var3 = var11.getUserManager().getUser(var1.getUniqueId());
                  if (var3 == null) {
                     try {
                        var3 = (User)var11.getUserManager().loadUser(var1.getUniqueId()).join();
                     } catch (Exception var9) {
                     }
                  }

                  if (var3 != null) {
                     String var4 = var3.getCachedData().getMetaData().getPrefix();
                     if (var4 != null && !var4.trim().isEmpty()) {
                        String var13 = var4.trim();
                        this.rankCache.put(var1.getUniqueId(), var13);
                        return var13;
                     }

                     String var5 = var3.getPrimaryGroup();
                     if (var5 != null && !var5.isEmpty()) {
                        Group var6 = var11.getGroupManager().getGroup(var5);
                        if (var6 != null) {
                           String var7 = var6.getCachedData().getMetaData().getPrefix();
                           if (var7 != null && !var7.trim().isEmpty()) {
                              String var8 = var7.trim();
                              this.rankCache.put(var1.getUniqueId(), var8);
                              return var8;
                           }
                        }

                        String var14 = var5.substring(0, 1).toUpperCase() + var5.substring(1);
                        this.rankCache.put(var1.getUniqueId(), var14);
                        return var14;
                     }
                  }
               }
            } catch (Throwable var10) {
            }

            String var12 = this.getPlaceholder(var1, "%luckperms_prefix%");
            if (var12 != null && !var12.isEmpty() && !var12.contains("%")) {
               this.rankCache.put(var1.getUniqueId(), var12.trim());
               return var12.trim();
            } else {
               return "Oyuncu";
            }
         }
      }
   }

   private String getPlaceholder(OfflinePlayer var1, String var2) {
      try {
         if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            return PlaceholderAPI.setPlaceholders(var1, var2);
         }
      } catch (Exception var4) {
      }

      return "";
   }

   private void addSafeEnchant(ItemStack var1, String var2, int var3) {
      if (var1 != null) {
         try {
            for (Enchantment var7 : Enchantment.values()) {
               if (var7.getName().equalsIgnoreCase(var2) || var7.getKey().getKey().equalsIgnoreCase(var2)) {
                  var1.addUnsafeEnchantment(var7, var3);
                  return;
               }
            }
         } catch (Throwable var8) {
         }
      }
   }

   private String getPlaceholder(Player var1, String var2) {
      try {
         if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            return PlaceholderAPI.setPlaceholders(var1, var2);
         }
      } catch (Exception var4) {
      }

      return "";
   }

   public static String getTurkishBiome(Biome var0) {
      if (var0 == null) {
         return "Bilinmeyen";
      } else {
         String var1 = var0.name();
         switch (var1) {
            case "PLAINS":
               return "Ova";
            case "SUNFLOWER_PLAINS":
               return "Ayçiçeği Ovası";
            case "SNOWY_PLAINS":
               return "Karlı Tundra";
            case "DESERT":
               return "Çöl";
            case "SWAMP":
               return "Bataklık";
            case "MANGROVE_SWAMP":
               return "Mangrov Bataklığı";
            case "FOREST":
               return "Orman";
            case "FLOWER_FOREST":
               return "Çiçek Ormanı";
            case "BIRCH_FOREST":
               return "Huş Ormanı";
            case "OLD_GROWTH_BIRCH_FOREST":
               return "Yaşlı Huş Ormanı";
            case "DARK_FOREST":
               return "Karanlık Orman";
            case "TAIGA":
               return "Tayga";
            case "SNOWY_TAIGA":
               return "Karlı Tayga";
            case "OLD_GROWTH_PINE_TAIGA":
               return "Çam Taygası";
            case "OLD_GROWTH_SPRUCE_TAIGA":
               return "Ladin Taygası";
            case "SAVANNA":
               return "Bozkır (Savana)";
            case "SAVANNA_PLATEAU":
               return "Bozkır Platosu";
            case "WINDSWEPT_SAVANNA":
               return "Rüzgarlı Bozkır";
            case "JUNGLE":
               return "Yağmur Ormanı";
            case "SPARSE_JUNGLE":
               return "Seyrek Orman";
            case "BAMBOO_JUNGLE":
               return "Bambu Ormanı";
            case "BADLANDS":
               return "Kızıl Çöl (Badlands)";
            case "ERODED_BADLANDS":
               return "Aşınmış Kızıl Çöl";
            case "WOODED_BADLANDS":
               return "Ağaçlı Kızıl Çöl";
            case "MEADOW":
               return "Çayır";
            case "CHERRY_GROVE":
               return "Kiraz Bahçesi";
            case "GROVE":
               return "Koru";
            case "SNOWY_SLOPES":
               return "Karlı Yamaçlar";
            case "FROZEN_PEAKS":
               return "Donmuş Zirveler";
            case "JAGGED_PEAKS":
               return "Sivri Zirveler";
            case "STONY_PEAKS":
               return "Taşlı Zirveler";
            case "RIVER":
               return "Nehir";
            case "FROZEN_RIVER":
               return "Donmuş Nehir";
            case "BEACH":
               return "Kumsal";
            case "SNOWY_BEACH":
               return "Karlı Kumsal";
            case "STONY_SHORE":
               return "Taşlı Sahil";
            case "WARM_OCEAN":
               return "Ilık Okyanus";
            case "LUKEWARM_OCEAN":
               return "Ilıman Okyanus";
            case "DEEP_LUKEWARM_OCEAN":
               return "Derin Ilıman Okyanus";
            case "OCEAN":
               return "Okyanus";
            case "DEEP_OCEAN":
               return "Derin Okyanus";
            case "COLD_OCEAN":
               return "Soğuk Okyanus";
            case "DEEP_COLD_OCEAN":
               return "Derin Soğuk Okyanus";
            case "FROZEN_OCEAN":
               return "Donmuş Okyanus";
            case "DEEP_FROZEN_OCEAN":
               return "Derin Donmuş Okyanus";
            case "MUSHROOM_FIELDS":
               return "Mantar Adası";
            case "DRIPSTONE_CAVES":
               return "Damlataş Mağarası";
            case "LUSH_CAVES":
               return "Yemyeşil Mağara";
            case "DEEP_DARK":
               return "Derin Karanlık";
            case "NETHER_WASTES":
               return "Nether Çölü";
            case "WARPED_FOREST":
               return "Çarpık Orman";
            case "CRIMSON_FOREST":
               return "Kızıl Orman";
            case "SOUL_SAND_VALLEY":
               return "Ruh Kumu Vadisi";
            case "BASALT_DELTAS":
               return "Bazalt Deltası";
            case "THE_END":
               return "End Boyutu";
            default:
               return var1.replace("_", " ").toLowerCase();
         }
      }
   }

   private ItemStack createItem(Material var1, String var2, List<String> var3) {
      ItemStack var4 = new ItemStack(var1);
      ItemMeta var5 = var4.getItemMeta();
      if (var5 != null) {
         var5.setDisplayName(ChatColor.translateAlternateColorCodes('&', var2));
         if (var3 != null) {
            ArrayList var6 = new ArrayList();

            for (String var8 : var3) {
               var6.add(ChatColor.translateAlternateColorCodes('&', var8));
            }

            var5.setLore(var6);
         }

         var4.setItemMeta(var5);
      }

      return var4;
   }

   private ItemStack addGlow(ItemStack var1) {
      if (var1 == null) {
         return null;
      } else {
         ItemMeta var2 = var1.getItemMeta();
         if (var2 != null) {
            var2.addEnchant(Enchantment.UNBREAKING, 1, true);
            var2.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
            var1.setItemMeta(var2);
         }

         return var1;
      }
   }

   private ItemStack createEnchantedItem(Material var1, String var2, int var3, Map<String, Integer> var4) {
      ItemStack var5 = new ItemStack(var1, var3);
      ItemMeta var6 = var5.getItemMeta();
      if (var6 != null) {
         var6.setDisplayName(ChatColor.translateAlternateColorCodes('&', var2));
         if (var4 != null) {
            for (Entry var8 : var4.entrySet()) {
               Enchantment var9 = Enchantment.getByKey(NamespacedKey.minecraft(((String)var8.getKey()).toLowerCase()));
               if (var9 == null) {
                  var9 = Enchantment.getByName(((String)var8.getKey()).toUpperCase());
               }

               if (var9 != null) {
                  var6.addEnchant(var9, (Integer) ((java.util.Map.Entry) var8).getValue(), true);
               }
            }
         }

         var5.setItemMeta(var6);
      }

      return var5;
   }

   public boolean isExcludedFromStarterCount(Player var1) {
      if (var1.isOp()) {
         return true;
      } else {
         String var2 = var1.getName();
         String var3 = var2.startsWith(".") ? var2.substring(1) : var2;
         return !KURUCU(var3)
            ? var1.hasPermission("edgemenu.admin")
               || var1.hasPermission("edgemenu.kurucu")
               || var1.hasPermission("edgemenu.yonetici")
               || var1.hasPermission("group.kurucu")
               || var1.hasPermission("group.yonetici")
               || var1.hasPermission("group.admin")
            : true;
      }
   }

   public Location getLobbySpawnLocation() {
      World var1 = Bukkit.getWorld("lobby");
      if (var1 != null) {
         return new Location(var1, 621.5, 107.0, 850.5, 0.0F, 0.0F);
      } else {
         World var2 = Bukkit.getWorld("world");
         return var2 != null ? var2.getSpawnLocation() : null;
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onPlayerRespawn(PlayerRespawnEvent var1) {
      Location var2 = this.getLobbySpawnLocation();
      if (var2 != null) {
         var1.setRespawnLocation(var2);
      }
   }

   @EventHandler
   public void onPlayerJoin(PlayerJoinEvent var1) {
      Player var2 = var1.getPlayer();
      UUID var3 = var2.getUniqueId();
      long var4 = System.currentTimeMillis();
      long var6 = this.dailyClaims.getOrDefault(var3, 0L);
      long var8 = 86400000L;
      boolean var10 = this.isExcludedFromStarterCount(var2);
      Location var11 = this.getLobbySpawnLocation();
      if (var11 != null) {
         var2.teleport(var11);
      }

      if (!var10) {
         Bukkit.getScheduler().runTaskLater(this, () -> {
            try {
               Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lp user " + var2.getName() + " parent set vip");
            } catch (Exception var2x) {
            }
         }, 20L);
      }

      if (!var10 && !this.welcomeClaimedPlayers.contains(var3)) {
         this.welcomeClaimedPlayers.add(var3);
         if (!this.uniquePlayerJoinOrder.contains(var3)) {
            this.uniquePlayerJoinOrder.add(var3);
         }

         int var12 = this.uniquePlayerJoinOrder.indexOf(var3) + 1;
         this.saveClaims();
         this.saveDuelStats();
         Bukkit.getScheduler().runTaskLater(this, () -> {
            if (var2.isOnline()) {
               this.giveWelcomePackage(var2, var12);
            }
         }, 40L);
      }

      try {
         var2.sendTitle(
            ChatColor.translateAlternateColorCodes('&', "&6&lEDGEMC"),
            ChatColor.translateAlternateColorCodes('&', "&fHoş geldin, &e" + var2.getName() + " &8| &aİyi Oyunlar!"),
            10,
            90,
            25
         );
      } catch (Exception var13) {
      }

      Bukkit.getScheduler()
         .runTaskLater(
            this,
            () -> {
               if (var2.isOnline()) {
                  try {
                     var2.spigot()
                        .sendMessage(
                           ChatMessageType.ACTION_BAR,
                           TextComponent.fromLegacyText(
                              ChatColor.translateAlternateColorCodes(
                                 '&', "&x&6&3&6&6&F&1✦ &eMenü: &a/menu &8| &bKitler: &a/kit &8| &dEşleme: &a/esle &8| &6Pazar: &a/ah"
                              )
                           )
                        );
                  } catch (Exception var8x) {
                  }

                  var2.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
                  var2.sendMessage(ChatColor.translateAlternateColorCodes('&', "&6&l\ud83c\udf1f EDGEMC SUNUCUSUNA HOŞ GELDİN, &e&l" + var2.getName() + "!"));
                  var2.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● Sunucu IP: &f" + CFG("sunucu-adresi", "oyna.ornek.com") + " &7| Port: &e19132"));
                  var2.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● Merkezi Kontrol Menüsü: &a/menu"));
                  var2.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● Kitler & Ödüller: &b/kit"));
                  var2.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● Bedrock & Java Hesap Eşleme: &d/esle"));
                  if (var4 - var6 >= var8) {
                     var2.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● &aGünlük Kasa Anahtarı hazır! Almak için: &e/gunluk"));
                  }

                  var2.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
                  var2.playSound(var2.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.2F);
               }
            },
            30L
         );
   }

   private void giveWelcomePackage(Player var1, int var2) {
      if (var2 <= 5) {
         Map var3 = Collections.singletonMap("protection", 4);
         HashMap var4 = new HashMap();
         var4.put("protection", 4);
         var4.put("feather_falling", 4);
         var4.put("unbreaking", 3);
         HashMap var5 = new HashMap();
         var5.put("sharpness", 5);
         var5.put("unbreaking", 3);
         var5.put("fire_aspect", 2);
         var5.put("looting", 3);
         HashMap var6 = new HashMap();
         var6.put("efficiency", 5);
         var6.put("unbreaking", 3);
         var6.put("fortune", 3);
         ItemStack var7 = this.createEnchantedItem(Material.NETHERITE_HELMET, "&5&lNetherite Savaş Başlığı", 1, var3);
         ItemStack var8 = this.createEnchantedItem(Material.NETHERITE_CHESTPLATE, "&5&lNetherite Savaş Zırhı", 1, var3);
         ItemStack var9 = this.createEnchantedItem(Material.NETHERITE_LEGGINGS, "&5&lNetherite Savaş Pantolonu", 1, var3);
         ItemStack var10 = this.createEnchantedItem(Material.NETHERITE_BOOTS, "&5&lNetherite Savaş Çizmesi", 1, var4);
         ItemStack var11 = this.createEnchantedItem(Material.NETHERITE_SWORD, "&5&lNetherite Katleden Kılıç", 1, var5);
         ItemStack var12 = this.createEnchantedItem(Material.NETHERITE_PICKAXE, "&5&lNetherite Kıran Kazma", 1, var6);
         ItemStack var13 = new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 16);
         ItemStack var14 = new ItemStack(Material.TOTEM_OF_UNDYING, 2);
         ItemStack var15 = new ItemStack(Material.COOKED_BEEF, 64);
         var1.getInventory().addItem(new ItemStack[]{var7, var8, var9, var10, var11, var12, var13, var14, var15});

         try {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "eco give " + var1.getName() + " 100000");
         } catch (Exception var23) {
         }

         try {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "points give " + var1.getName() + " 250");
         } catch (Exception var22) {
         }

         ItemStack var16 = new ItemStack(Material.TRIPWIRE_HOOK, 5);
         ItemMeta var17 = var16.getItemMeta();
         if (var17 != null) {
            var17.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&6&lGünlük Kasa Anahtarı"));
            var16.setItemMeta(var17);
         }

         ItemStack var18 = new ItemStack(Material.PRISMARINE_SHARD, 3);
         ItemMeta var19 = var18.getItemMeta();
         if (var19 != null) {
            var19.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&d&lSet Kasa Anahtarı"));
            var18.setItemMeta(var19);
         }

         var1.getInventory().addItem(new ItemStack[]{var16, var18});
         var1.sendTitle(
            ChatColor.translateAlternateColorCodes('&', "&6&l\ud83c\udf1f İLK 5 ÖZEL KİTİ!"),
            ChatColor.translateAlternateColorCodes('&', "&dNetherite Set Kiti &7ve &6VIP Rütbesi &akazandınız!"),
            10,
            80,
            20
         );
         var1.playSound(var1.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.2F, 1.0F);
         Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
         Bukkit.broadcastMessage(
            ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &e&l" + var1.getName() + " &asunucuya ilk katılan &6&l#" + var2 + ". &akişi oldu!")
         );
         Bukkit.broadcastMessage(
            ChatColor.translateAlternateColorCodes(
               '&', "&x&6&3&6&6&F&1✦ &d&lÖZEL ÖDÜL: &5&lNetherite Set Kiti &7+ &6&lVIP Rütbesi &7+ &a100.000 ₺ &akazandı! &7(&e" + var2 + "&7/5)"
            )
         );
         Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
      } else {
         Map var24 = Collections.singletonMap("protection", 3);
         HashMap var25 = new HashMap();
         var25.put("protection", 3);
         var25.put("feather_falling", 3);
         HashMap var26 = new HashMap();
         var26.put("sharpness", 4);
         var26.put("unbreaking", 2);
         var26.put("fire_aspect", 1);
         HashMap var27 = new HashMap();
         var27.put("efficiency", 4);
         var27.put("unbreaking", 2);
         ItemStack var28 = this.createEnchantedItem(Material.DIAMOND_HELMET, "&b&lVIP Elmas Kask", 1, var24);
         ItemStack var29 = this.createEnchantedItem(Material.DIAMOND_CHESTPLATE, "&b&lVIP Elmas Zırh", 1, var24);
         ItemStack var30 = this.createEnchantedItem(Material.DIAMOND_LEGGINGS, "&b&lVIP Elmas Pantolon", 1, var24);
         ItemStack var31 = this.createEnchantedItem(Material.DIAMOND_BOOTS, "&b&lVIP Elmas Çizme", 1, var25);
         ItemStack var32 = this.createEnchantedItem(Material.DIAMOND_SWORD, "&b&lVIP Elmas Kılıç", 1, var26);
         ItemStack var33 = this.createEnchantedItem(Material.DIAMOND_PICKAXE, "&b&lVIP Elmas Kazma", 1, var27);
         ItemStack var34 = new ItemStack(Material.GOLDEN_APPLE, 16);
         ItemStack var35 = new ItemStack(Material.TOTEM_OF_UNDYING, 1);
         ItemStack var36 = new ItemStack(Material.COOKED_BEEF, 64);
         var1.getInventory().addItem(new ItemStack[]{var28, var29, var30, var31, var32, var33, var34, var35, var36});

         try {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "eco give " + var1.getName() + " 50000");
         } catch (Exception var21) {
         }

         try {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "points give " + var1.getName() + " 100");
         } catch (Exception var20) {
         }

         ItemStack var37 = new ItemStack(Material.TRIPWIRE_HOOK, 2);
         ItemMeta var38 = var37.getItemMeta();
         if (var38 != null) {
            var38.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&6&lGünlük Kasa Anahtarı"));
            var37.setItemMeta(var38);
         }

         var1.getInventory().addItem(new ItemStack[]{var37});
         var1.sendTitle(
            ChatColor.translateAlternateColorCodes('&', "&6&l\ud83c\udf1f VIP HOŞ GELDİN KİTİ!"),
            ChatColor.translateAlternateColorCodes('&', "&aVIP Rütbesi &7ve &bVIP Kiti &atanımlandı!"),
            10,
            80,
            20
         );
         var1.playSound(var1.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.2F);
         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
         var1.sendMessage(
            ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &a&lHoş Geldin! &6&lVIP Rütbesi &ave &b&lVIP Kiti &ahesabınıza tanımlandı!")
         );
         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● VIP Elmas Zırh & Silah Seti envanterinize eklendi."));
         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● &a+50.000 ₺ &7Bakiye ve &b+100 EdgePuan &7hediye edildi."));
         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
      }
   }

   public void handleDailyReward(Player var1) {
      UUID var2 = var1.getUniqueId();
      long var3 = System.currentTimeMillis();
      long var5 = this.dailyClaims.getOrDefault(var2, 0L);
      long var7 = 86400000L;
      if (var3 - var5 < var7) {
         long var9 = var7 - (var3 - var5);
         long var11 = var9 / 3600000L;
         long var13 = var9 / 60000L % 60L;
         var1.sendMessage(
            ChatColor.translateAlternateColorCodes(
               '&', "&x&6&3&6&6&F&1✦ &cGünlük ödülünü zaten teslim aldın! Kalan süre: &e" + var11 + " saat " + var13 + " dakika"
            )
         );
         var1.playSound(var1.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
      } else {
         this.dailyClaims.put(var2, var3);
         this.saveClaims();
         this.saveDuelStats();

         try {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "eco give " + var1.getName() + " 250");
         } catch (Exception var18) {
         }

         try {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "p give " + var1.getName() + " 25");
         } catch (Exception var17) {
         }

         try {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "crates key give " + var1.getName() + " daily 1");
         } catch (Exception var16) {
         }

         try {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "crate key give " + var1.getName() + " daily 1");
         } catch (Exception var15) {
         }

         var1.sendTitle(ChatColor.GOLD + "✦ GÜNLÜK ÖDÜL ✦", ChatColor.GREEN + "1x Günlük Kasa Anahtarı + 250 ₺ + 25 Puan", 10, 60, 20);
         var1.sendMessage(
            ChatColor.translateAlternateColorCodes(
               '&',
               "&x&6&3&6&6&F&1✦ &a&lTebrikler! Günlük ödülünü başarıyla aldın:\n &8● &61x Günlük Kasa Anahtarı &7(/kasalar)\n &8● &a250 ₺ Bakiye &7(Vault)\n &8● &b25 EdgePuan &7(PlayerPoints)"
            )
         );
         var1.playSound(var1.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.2F);
      }
   }

   public ItemStack createDailyKeyItem() {
      ItemStack var1 = new ItemStack(Material.TRIAL_KEY);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&6&lGünlük Kasa Anahtarı"));
         var2.setLore(
            Arrays.asList(
               ChatColor.translateAlternateColorCodes('&', "&7Lobi ve Kasa alanındaki"),
               ChatColor.translateAlternateColorCodes('&', "&6Günlük Kasayı &7açmak için kullanılır."),
               "",
               ChatColor.translateAlternateColorCodes('&', "&e▶ /kasalar &7ile kasa alanına gidebilirsin.")
            )
         );
         var1.setItemMeta(var2);
      }

      return var1;
   }

   public void triggerAirdrop(boolean var1) {
      World var2 = Bukkit.getWorld("world");
      if (var2 != null) {
         if (this.activeAirdropLocation != null) {
            try {
               this.activeAirdropLocation.getBlock().setType(Material.AIR);
               if (this.activeAirdropHolo != null && !this.activeAirdropHolo.isDead()) {
                  this.activeAirdropHolo.remove();
               }
            } catch (Exception var11) {
            }

            this.activeAirdropLocation = null;
         }

         Random var3 = new Random();
         int var4 = var3.nextInt(2000) - 1000;
         int var5 = var3.nextInt(2000) - 1000;
         int var6 = var2.getHighestBlockYAt(var4, var5);
         if (var6 < 50) {
            var6 = 64;
         }

         Location var7 = new Location(var2, var4, var6 + 1, var5);
         var7.getBlock().setType(Material.CHEST);
         this.activeAirdropLocation = var7;
         Location var8 = new Location(var2, var4 + 0.5, var6 + 2.2, var5 + 0.5);
         this.activeAirdropHolo = (ArmorStand)var2.spawn(var8, ArmorStand.class, var0 -> {
            var0.setVisible(false);
            var0.setGravity(false);
            var0.setMarker(true);
            var0.setCustomName(ChatColor.translateAlternateColorCodes('&', "&x&e&1&1&d&4&8&l\ud83d\udce6 &f&lİKMAL SANDIĞI &x&e&1&1&d&4&8&l\ud83d\udce6"));
            var0.setCustomNameVisible(true);
         });
         Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
         Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &c&l[İkmal Sandığı] &eGökten gizemli bir İkmal Sandığı düştü!"));
         Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', " &7● Dünya: &aHAYATTA KALMA (Overworld)"));
         Bukkit.broadcastMessage(
            ChatColor.translateAlternateColorCodes('&', " &7● Koordinatlar: &eX: " + var4 + " &7| &eY: " + (var6 + 1) + " &7| &eZ: " + var5)
         );
         Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', " &7● Bilgi: &fSandığa ilk sağ tıklayan tüm ganimeti kapar!"));
         Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));

         for (Player var10 : Bukkit.getOnlinePlayers()) {
            var10.playSound(var10.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 0.7F, 1.2F);
            var10.sendTitle(ChatColor.RED + "\ud83d\udce6 İKMAL SANDIĞI DÜŞTÜ!", ChatColor.YELLOW + "X: " + var4 + " Z: " + var5, 10, 50, 15);
         }
      }
   }

   private void handleAirdropCommand(Player var1, String[] var2) {
      if (var2.length > 0 && var2[0].equalsIgnoreCase("spawn") && var1.isOp()) {
         this.triggerAirdrop(true);
         var1.sendMessage(ChatColor.GREEN + "Hava yardımı anında doğrulandı!");
      } else if (this.activeAirdropLocation == null) {
         var1.sendMessage(
            ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &7Şu anda aktif bir hava yardımı bulunmuyor. Bir sonraki drop yakında düşecek!")
         );
      } else {
         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &e&lAktif Hava Yardımı Konumu:"));
         var1.sendMessage(
            ChatColor.translateAlternateColorCodes(
               '&',
               " &7● Koordinat: &aX: "
                  + this.activeAirdropLocation.getBlockX()
                  + " &7| &aY: "
                  + this.activeAirdropLocation.getBlockY()
                  + " &7| &aZ: "
                  + this.activeAirdropLocation.getBlockZ()
            )
         );
         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● Dünya: &f" + this.activeAirdropLocation.getWorld().getName()));
         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onAirdropInteract(PlayerInteractEvent var1) {
      if (var1.getAction() == Action.RIGHT_CLICK_BLOCK) {
         if (var1.getClickedBlock() != null) {
            if (this.activeAirdropLocation != null) {
               Block var2 = var1.getClickedBlock();
               if (var2.getLocation().getBlockX() == this.activeAirdropLocation.getBlockX()
                  && var2.getLocation().getBlockY() == this.activeAirdropLocation.getBlockY()
                  && var2.getLocation().getBlockZ() == this.activeAirdropLocation.getBlockZ()) {
                  var1.setCancelled(true);
                  Player var3 = var1.getPlayer();
                  var2.setType(Material.AIR);
                  if (this.activeAirdropHolo != null && !this.activeAirdropHolo.isDead()) {
                     this.activeAirdropHolo.remove();
                  }

                  this.activeAirdropLocation = null;
                  ItemStack var4 = new ItemStack(Material.PRISMARINE_SHARD, 1);
                  ItemMeta var5 = var4.getItemMeta();
                  if (var5 != null) {
                     var5.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&d&lSet Kasa Anahtarı"));
                     var5.setLore(Arrays.asList(ChatColor.translateAlternateColorCodes('&', "&7Kasalar alanındaki &dSet Kasası&7'nı açar.")));
                     var4.setItemMeta(var5);
                  }

                  var3.getInventory().addItem(new ItemStack[]{var4});
                  ItemStack var6 = new ItemStack(Material.TRIPWIRE_HOOK, 2);
                  ItemMeta var7 = var6.getItemMeta();
                  if (var7 != null) {
                     var7.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&6&lGünlük Kasa Anahtarı"));
                     var7.setLore(Arrays.asList(ChatColor.translateAlternateColorCodes('&', "&7Kasalar alanındaki &eGünlük Kasa&7'yı açar.")));
                     var6.setItemMeta(var7);
                  }

                  var3.getInventory().addItem(new ItemStack[]{var6});
                  var3.getInventory().addItem(new ItemStack[]{new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 4)});
                  var3.getInventory().addItem(new ItemStack[]{new ItemStack(Material.NETHERITE_INGOT, 2)});
                  var3.getInventory().addItem(new ItemStack[]{new ItemStack(Material.DIAMOND_BLOCK, 8)});

                  try {
                     Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "eco give " + var3.getName() + " 100000");
                     Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "points give " + var3.getName() + " 100");
                  } catch (Exception var9) {
                  }

                  var3.playSound(var3.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.2F, 1.0F);
                  var3.sendTitle(
                     ChatColor.GOLD + "\ud83d\udc51 GANİMETİ KAPTIĞIN!", ChatColor.GREEN + "+1 Set Anahtarı, +2 Günlük, +100k ₺ & 100 Puan", 10, 60, 20
                  );
                  Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
                  Bukkit.broadcastMessage(
                     ChatColor.translateAlternateColorCodes(
                        '&', "&x&6&3&6&6&F&1✦ &c&l[Hava Yardımı] &a&l" + var3.getName() + " &7adlı oyuncu Hava Yardımını ele geçirip tüm ganimetleri topladı!"
                     )
                  );
                  Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
               }
            }
         }
      }
   }

   private void initQuestDefinitions() {
      this.allQuests.clear();
      this.allQuests
         .put(
            "mine_stone_150",
            new EdgeMenu.QuestDef("mine_stone_150", "Taş Ustası", "mining", Material.STONE, 150, 20000.0, 25, 0, 0, "150 adet Taş veya Derin Taş kır.")
         );
      this.allQuests
         .put(
            "mine_coal_128",
            new EdgeMenu.QuestDef("mine_coal_128", "Kömür Ocağı", "mining", Material.COAL_ORE, 128, 30000.0, 30, 1, 0, "128 adet Kömür Cevheri kaz.")
         );
      this.allQuests
         .put(
            "mine_copper_64",
            new EdgeMenu.QuestDef("mine_copper_64", "Bakır Madencisi", "mining", Material.COPPER_ORE, 64, 25000.0, 25, 0, 0, "64 adet Bakır Cevheri kaz.")
         );
      this.allQuests
         .put(
            "mine_iron_64",
            new EdgeMenu.QuestDef("mine_iron_64", "Demir Madencisi", "mining", Material.IRON_ORE, 64, 40000.0, 50, 1, 0, "64 adet Demir Cevheri kaz.")
         );
      this.allQuests
         .put(
            "mine_gold_48",
            new EdgeMenu.QuestDef("mine_gold_48", "Altın Damarı", "mining", Material.GOLD_ORE, 48, 60000.0, 75, 1, 0, "48 adet Altın Cevheri kaz.")
         );
      this.allQuests
         .put(
            "mine_redstone_64",
            new EdgeMenu.QuestDef(
               "mine_redstone_64", "Kızıltaş Mühendisi", "mining", Material.REDSTONE_ORE, 64, 35000.0, 40, 0, 0, "64 adet Kızıltaş Cevheri kaz."
            )
         );
      this.allQuests
         .put(
            "mine_lapis_64",
            new EdgeMenu.QuestDef("mine_lapis_64", "Büyü Taşı", "mining", Material.LAPIS_ORE, 64, 40000.0, 40, 1, 0, "64 adet Lapis Cevheri kaz.")
         );
      this.allQuests
         .put(
            "mine_diamond_25",
            new EdgeMenu.QuestDef("mine_diamond_25", "Elmas Avcısı", "mining", Material.DIAMOND_ORE, 25, 100000.0, 100, 1, 0, "25 adet Elmas Cevheri kaz.")
         );
      this.allQuests
         .put(
            "mine_emerald_10",
            new EdgeMenu.QuestDef("mine_emerald_10", "Zümrüt Zirvesi", "mining", Material.EMERALD_ORE, 10, 150000.0, 150, 0, 1, "10 adet Zümrüt Cevheri kaz.")
         );
      this.allQuests
         .put(
            "mine_obsidian_30",
            new EdgeMenu.QuestDef("mine_obsidian_30", "Obsidyen Duvar", "mining", Material.OBSIDIAN, 30, 80000.0, 80, 1, 0, "30 adet Obsidyen Bloğu kaz.")
         );
      this.allQuests
         .put(
            "mine_debris_4",
            new EdgeMenu.QuestDef(
               "mine_debris_4", "Antik Hazine", "mining", Material.ANCIENT_DEBRIS, 4, 250000.0, 200, 0, 1, "4 adet Antik Kalıntı (Netherite) bul."
            )
         );
      this.allQuests
         .put(
            "kill_zombie_30",
            new EdgeMenu.QuestDef("kill_zombie_30", "Zombi Avı", "combat", Material.ZOMBIE_HEAD, 30, 25000.0, 30, 0, 0, "30 adet Zombi katlet.")
         );
      this.allQuests
         .put(
            "kill_skeleton_30",
            new EdgeMenu.QuestDef("kill_skeleton_30", "İskelet Nişancısı", "combat", Material.SKELETON_SKULL, 30, 25000.0, 30, 0, 0, "30 adet İskelet katlet.")
         );
      this.allQuests
         .put(
            "kill_spider_25",
            new EdgeMenu.QuestDef("kill_spider_25", "Mağara Örümceği", "combat", Material.SPIDER_EYE, 25, 30000.0, 35, 0, 0, "25 adet Örümcek öldür.")
         );
      this.allQuests
         .put(
            "kill_creeper_15",
            new EdgeMenu.QuestDef("kill_creeper_15", "Patlama Uzmanı", "combat", Material.CREEPER_HEAD, 15, 40000.0, 50, 1, 0, "15 adet Creeper yok et.")
         );
      this.allQuests
         .put(
            "kill_enderman_15",
            new EdgeMenu.QuestDef("kill_enderman_15", "Ender Avcısı", "combat", Material.ENDER_PEARL, 15, 75000.0, 75, 1, 0, "15 adet Enderman katlet.")
         );
      this.allQuests
         .put(
            "kill_blaze_20",
            new EdgeMenu.QuestDef("kill_blaze_20", "Alev Muhafızı", "combat", Material.BLAZE_ROD, 20, 80000.0, 80, 1, 0, "20 adet Blaze katlet.")
         );
      this.allQuests
         .put(
            "kill_wither_skel_15",
            new EdgeMenu.QuestDef(
               "kill_wither_skel_15",
               "Kömürleşmiş Kemikler",
               "combat",
               Material.WITHER_SKELETON_SKULL,
               15,
               120000.0,
               100,
               0,
               1,
               "15 adet Wither İskeleti katlet."
            )
         );
      this.allQuests
         .put(
            "kill_guardian_10",
            new EdgeMenu.QuestDef(
               "kill_guardian_10", "Okyanus Muhafızı", "combat", Material.PRISMARINE_SHARD, 10, 100000.0, 90, 1, 0, "10 adet Guardian öldür."
            )
         );
      this.allQuests
         .put("kill_witch_10", new EdgeMenu.QuestDef("kill_witch_10", "Cadı Avı", "combat", Material.POTION, 10, 60000.0, 60, 1, 0, "10 adet Cadı katlet."));
      this.allQuests
         .put(
            "kill_player_3",
            new EdgeMenu.QuestDef(
               "kill_player_3", "Gladyatör", "combat", Material.NETHERITE_SWORD, 3, 200000.0, 150, 0, 1, "3 adet Oyuncuyu PvP ile mağlup et."
            )
         );
      this.allQuests
         .put(
            "farm_wood_100",
            new EdgeMenu.QuestDef("farm_wood_100", "Usta Oduncu", "farming", Material.OAK_LOG, 100, 30000.0, 35, 0, 0, "100 adet Ağaç Kütüğü kes.")
         );
      this.allQuests
         .put(
            "farm_wheat_100",
            new EdgeMenu.QuestDef("farm_wheat_100", "Bolluk Hasadı", "farming", Material.WHEAT, 100, 25000.0, 30, 1, 0, "100 adet Olgun Buğday topla.")
         );
      this.allQuests
         .put(
            "farm_carrot_100",
            new EdgeMenu.QuestDef("farm_carrot_100", "Havuç Tarlası", "farming", Material.CARROT, 100, 25000.0, 30, 0, 0, "100 adet Havuç topla.")
         );
      this.allQuests
         .put(
            "farm_potato_100",
            new EdgeMenu.QuestDef("farm_potato_100", "Patates Üreticisi", "farming", Material.POTATO, 100, 25000.0, 30, 0, 0, "100 adet Patates topla.")
         );
      this.allQuests
         .put(
            "farm_sugarcane_100",
            new EdgeMenu.QuestDef("farm_sugarcane_100", "Şeker Kamışı", "farming", Material.SUGAR_CANE, 100, 30000.0, 35, 0, 0, "100 adet Şeker Kamışı topla.")
         );
      this.allQuests
         .put(
            "farm_cactus_64",
            new EdgeMenu.QuestDef("farm_cactus_64", "Çöl Bitkisi", "farming", Material.CACTUS, 64, 30000.0, 30, 0, 0, "64 adet Kaktüs topla.")
         );
      this.allQuests
         .put(
            "farm_melon_64",
            new EdgeMenu.QuestDef("farm_melon_64", "Karpuz Dilimi", "farming", Material.MELON_SLICE, 64, 35000.0, 35, 0, 0, "64 adet Karpuz Dilimi topla.")
         );
      this.allQuests
         .put(
            "farm_pumpkin_64",
            new EdgeMenu.QuestDef("farm_pumpkin_64", "Balkabağı Hasadı", "farming", Material.PUMPKIN, 64, 35000.0, 35, 0, 0, "64 adet Balkabağı topla.")
         );
      this.allQuests
         .put(
            "farm_fish_20",
            new EdgeMenu.QuestDef("farm_fish_20", "Deniz Kurdu", "farming", Material.FISHING_ROD, 20, 45000.0, 60, 1, 0, "20 adet Balık yakala.")
         );
      this.allQuests
         .put(
            "farm_cow_30",
            new EdgeMenu.QuestDef("farm_cow_30", "Hayvancılık", "farming", Material.LEATHER, 30, 35000.0, 40, 0, 0, "30 adet Çiftlik Hayvanı kes.")
         );
   }

   private void loadQuests() {
      this.initQuestDefinitions();
      File var1 = new File(this.getDataFolder(), "quests.json");
      if (var1.exists()) {
         try (FileReader var2 = new FileReader(var1)) {
            java.lang.reflect.Type var3 = (new TypeToken<Map<String, Map<String, Object>>>() {}).getType();
            Map var4 = (Map)new Gson().fromJson(var2, var3);
            if (var4 != null) {
               for (Entry var6 : (Iterable<Entry>) (Iterable<?>) (var4.entrySet())) {
                  UUID var7 = UUID.fromString((String)var6.getKey());
                  Map var8 = (Map)var6.getValue();
                  if (var8.containsKey("progress")) {
                     Map var9 = (Map)var8.get("progress");
                     HashMap var10 = new HashMap();

                     for (Entry var12 : (Iterable<Entry>) (Iterable<?>) (var9.entrySet())) {
                        var10.put((String)var12.getKey(), ((Number)var12.getValue()).intValue());
                     }

                     this.playerQuestProgress.put(var7, var10);
                  }

                  if (var8.containsKey("completed")) {
                     List var16 = (List)var8.get("completed");
                     this.playerCompletedQuests.put(var7, new HashSet<>(var16));
                  }
               }
            }
         } catch (Exception var15) {
            this.getLogger().warning("Quests yuklenemedi: " + var15.getMessage());
         }
      }
   }

   private void saveQuests() {
      File var1 = new File(this.getDataFolder(), "quests.json");

      try {
         if (!this.getDataFolder().exists()) {
            this.getDataFolder().mkdirs();
         }

         HashMap var2 = new HashMap();
         HashSet var3 = new HashSet();
         var3.addAll(this.playerQuestProgress.keySet());
         var3.addAll(this.playerCompletedQuests.keySet());

         for (UUID var5 : (Iterable<UUID>) (Iterable<?>) (var3)) {
            HashMap var6 = new HashMap();
            var6.put("progress", this.playerQuestProgress.getOrDefault(var5, Collections.emptyMap()));
            var6.put("completed", new ArrayList<>(this.playerCompletedQuests.getOrDefault(var5, Collections.emptySet())));
            var2.put(var5.toString(), var6);
         }

         try (FileWriter var10 = new FileWriter(var1)) {
            new GsonBuilder().setPrettyPrinting().create().toJson(var2, var10);
         }
      } catch (Exception var9) {
         this.getLogger().warning("Quests kaydedilemedi: " + var9.getMessage());
      }
   }

   public void incrementQuest(Player var1, String var2, int var3) {
      if (var1 != null && var1.isOnline()) {
         EdgeMenu.QuestDef var4 = this.allQuests.get(var2);
         if (var4 != null) {
            UUID var5 = var1.getUniqueId();
            var var6 = this.playerCompletedQuests.computeIfAbsent(var5, var0 -> new HashSet<>());
            if (!var6.contains(var2)) {
               var var7 = this.playerQuestProgress.computeIfAbsent(var5, var0 -> new HashMap<>());
               int var8 = var7.getOrDefault(var2, 0) + var3;
               var7.put(var2, var8);
               if (var8 >= var4.targetAmount) {
                  var6.add(var2);
                  this.giveQuestReward(var1, var4);
                  this.saveQuests();
               }
            }
         }
      }
   }

   private void giveQuestReward(Player var1, EdgeMenu.QuestDef var2) {
      if (var2.moneyReward > 0.0) {
         try {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "eco give " + var1.getName() + " " + (long)var2.moneyReward);
         } catch (Exception var6) {
         }
      }

      if (var2.pointsReward > 0) {
         try {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "points give " + var1.getName() + " " + var2.pointsReward);
         } catch (Exception var5) {
         }
      }

      if (var2.dailyKeyReward > 0) {
         ItemStack var3 = new ItemStack(Material.TRIPWIRE_HOOK, var2.dailyKeyReward);
         ItemMeta var4 = var3.getItemMeta();
         if (var4 != null) {
            var4.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&6&lGünlük Kasa Anahtarı"));
            var3.setItemMeta(var4);
         }

         var1.getInventory().addItem(new ItemStack[]{var3});
      }

      if (var2.setKeyReward > 0) {
         ItemStack var7 = new ItemStack(Material.PRISMARINE_SHARD, var2.setKeyReward);
         ItemMeta var8 = var7.getItemMeta();
         if (var8 != null) {
            var8.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&d&lSet Kasa Anahtarı"));
            var7.setItemMeta(var8);
         }

         var1.getInventory().addItem(new ItemStack[]{var7});
      }

      var1.sendTitle(ChatColor.GOLD + "\ud83c\udf1f GÖREV TAMAMLANDI!", ChatColor.GREEN + var2.title + " Başarıyla Bitirildi!", 10, 50, 15);
      var1.playSound(var1.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.2F, 1.0F);
      var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
      var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &a&lTebrikler! &e" + var2.title + " &7görevini tamamladınız!"));
      var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● Kazanılan Bakiye: &a+" + (long)var2.moneyReward + " ₺"));
      var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● Kazanılan Puan: &b+" + var2.pointsReward + " EdgePuan"));
      if (var2.dailyKeyReward > 0) {
         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● Kasa Anahtarı: &e+" + var2.dailyKeyReward + " Günlük Kasa Anahtarı"));
      }

      if (var2.setKeyReward > 0) {
         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● Kasa Anahtarı: &d+" + var2.setKeyReward + " Set Kasa Anahtarı"));
      }

      var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
   }

   public void openQuestsMainMenu(Player var1) {
      Inventory var2 = Bukkit.createInventory(null, 27, ChatColor.translateAlternateColorCodes('&', "&8&l\ud83d\udcdc EDGEMC - GÖREVLER"));
      ItemStack var3 = this.createItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);

      for (int var4 = 0; var4 < 27; var4++) {
         var2.setItem(var4, var3);
      }

      var2.setItem(
         11,
         this.createItem(
            Material.DIAMOND_PICKAXE,
            "&b&l⛏️ Madencilik Görevleri",
            Arrays.asList("&7Taş, Kömür, Demir, Elmas, Obsidyen", "&7ve Netherite kazma görevleri.", "", "&e▶ Tıkla: &fMadencilik Görevlerini Aç")
         )
      );
      var2.setItem(
         13,
         this.createItem(
            Material.NETHERITE_SWORD,
            "&c&l⚔️ Savaş & Avcılık Görevleri",
            Arrays.asList("&7Zombi, İskelet, Enderman, Blaze ve", "&7PvP düello zaferleriyle ödül kazanın.", "", "&e▶ Tıkla: &fSavaş Görevlerini Aç")
         )
      );
      var2.setItem(
         15,
         this.createItem(
            Material.GOLDEN_HOE,
            "&a&l\ud83c\udf3e Çiftçilik & Toplama Görevleri",
            Arrays.asList("&7Odun kesme, buğday hasadı, kaktüs,", "&7karpuz ve balıkçılık görevleri.", "", "&e▶ Tıkla: &fÇiftçilik Görevlerini Aç")
         )
      );
      var2.setItem(22, this.createItem(Material.ARROW, "&c&l◀ Ana Menüye Dön", Arrays.asList("&7EdgeSMP ana menüsüne döner.")));
      var1.openInventory(var2);
      var1.playSound(var1.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 1.0F, 1.0F);
   }

   public void openQuestCategoryGUI(Player var1, String var2, String var3) {
      Inventory var4 = Bukkit.createInventory(null, 45, ChatColor.translateAlternateColorCodes('&', "&8" + var3));
      ItemStack var5 = this.createItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);

      for (int var6 = 0; var6 < 45; var6++) {
         var4.setItem(var6, var5);
      }

      UUID var15 = var1.getUniqueId();
      var var7 = this.playerQuestProgress.getOrDefault(var15, Collections.emptyMap());
      var var8 = this.playerCompletedQuests.getOrDefault(var15, Collections.emptySet());
      int var9 = 10;

      for (EdgeMenu.QuestDef var11 : this.allQuests.values()) {
         if (var11.category.equalsIgnoreCase(var2)) {
            int var12 = var7.getOrDefault(var11.id, 0);
            if (var12 > var11.targetAmount) {
               var12 = var11.targetAmount;
            }

            boolean var13 = var8.contains(var11.id);
            ArrayList var14 = new ArrayList();
            var14.add("&7" + var11.description);
            var14.add("");
            var14.add("&7● İlerleme: " + (var13 ? "&a&lTAMAMLANDI (100%)" : "&e" + var12 + " / " + var11.targetAmount));
            var14.add(this.getProgressBar(var12, var11.targetAmount));
            var14.add("");
            var14.add("&7● Ödüller:");
            var14.add("  &a▪ " + (long)var11.moneyReward + " ₺ Nakit");
            var14.add("  &b▪ " + var11.pointsReward + " EdgePuan");
            if (var11.dailyKeyReward > 0) {
               var14.add("  &e▪ " + var11.dailyKeyReward + "x Günlük Kasa Anahtarı");
            }

            if (var11.setKeyReward > 0) {
               var14.add("  &d▪ " + var11.setKeyReward + "x Set Kasa Anahtarı");
            }

            var14.add("");
            var14.add(var13 ? "&a✔ Bu görev tamamlandı!" : "&e▶ Görevi tamamlamak için hedefe ulaşın.");
            var4.setItem(var9, this.createItem(var13 ? Material.LIME_DYE : var11.icon, (var13 ? "&a&l✔ " : "&e&l● ") + var11.title, var14));
            if (++var9 == 17) {
               var9 = 19;
            } else if (var9 == 26) {
               var9 = 28;
            }
         }
      }

      var4.setItem(40, this.createItem(Material.ARROW, "&c&l◀ Görevler Menüsüne Dön", Arrays.asList("&7Kategori seçimine döner.")));
      var1.openInventory(var4);
      var1.playSound(var1.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 1.0F, 1.0F);
   }

   private String getProgressBar(int var1, int var2) {
      byte var3 = 10;
      int var4 = (int)((double)var1 / var2 * var3);
      if (var4 > var3) {
         var4 = var3;
      }

      StringBuilder var5 = new StringBuilder("&a");

      for (int var6 = 0; var6 < var4; var6++) {
         var5.append("■");
      }

      var5.append("&7");

      for (int var7 = var4; var7 < var3; var7++) {
         var5.append("□");
      }

      return var5.toString();
   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onQuestBlockBreak(BlockBreakEvent var1) {
      Player var2 = var1.getPlayer();
      Material var3 = var1.getBlock().getType();
      String var4 = var3.name();
      if (var4.contains("STONE") || var4.contains("DEEPSLATE")) {
         this.incrementQuest(var2, "mine_stone_150", 1);
      }

      if (var4.contains("COAL_ORE")) {
         this.incrementQuest(var2, "mine_coal_128", 1);
      }

      if (var4.contains("COPPER_ORE")) {
         this.incrementQuest(var2, "mine_copper_64", 1);
      }

      if (var4.contains("IRON_ORE")) {
         this.incrementQuest(var2, "mine_iron_64", 1);
      }

      if (var4.contains("GOLD_ORE")) {
         this.incrementQuest(var2, "mine_gold_48", 1);
      }

      if (var4.contains("REDSTONE_ORE")) {
         this.incrementQuest(var2, "mine_redstone_64", 1);
      }

      if (var4.contains("LAPIS_ORE")) {
         this.incrementQuest(var2, "mine_lapis_64", 1);
      }

      if (var4.contains("DIAMOND_ORE")) {
         this.incrementQuest(var2, "mine_diamond_25", 1);
      }

      if (var4.contains("EMERALD_ORE")) {
         this.incrementQuest(var2, "mine_emerald_10", 1);
      }

      if (var3 == Material.OBSIDIAN) {
         this.incrementQuest(var2, "mine_obsidian_30", 1);
      }

      if (var3 == Material.ANCIENT_DEBRIS) {
         this.incrementQuest(var2, "mine_debris_4", 1);
      }

      if (var4.contains("_LOG") || var4.contains("_WOOD")) {
         this.incrementQuest(var2, "farm_wood_100", 1);
      }

      if (var3 == Material.WHEAT && var1.getBlock().getBlockData() instanceof Ageable var6 && var6.getAge() >= var6.getMaximumAge()) {
         this.incrementQuest(var2, "farm_wheat_100", 1);
      }

      if (var3 == Material.CARROTS && var1.getBlock().getBlockData() instanceof Ageable var9 && var9.getAge() >= var9.getMaximumAge()) {
         this.incrementQuest(var2, "farm_carrot_100", 1);
      }

      if (var3 == Material.POTATOES && var1.getBlock().getBlockData() instanceof Ageable var10 && var10.getAge() >= var10.getMaximumAge()) {
         this.incrementQuest(var2, "farm_potato_100", 1);
      }

      if (var3 == Material.SUGAR_CANE) {
         this.incrementQuest(var2, "farm_sugarcane_100", 1);
      }

      if (var3 == Material.CACTUS) {
         this.incrementQuest(var2, "farm_cactus_64", 1);
      }

      if (var3 == Material.MELON) {
         this.incrementQuest(var2, "farm_melon_64", 1);
      }

      if (var3 == Material.PUMPKIN) {
         this.incrementQuest(var2, "farm_pumpkin_64", 1);
      }
   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onQuestEntityDeath(EntityDeathEvent var1) {
      Player var2 = var1.getEntity().getKiller();
      if (var2 != null) {
         EntityType var3 = var1.getEntityType();
         if (var3 == EntityType.ZOMBIE || var3 == EntityType.HUSK || var3 == EntityType.DROWNED) {
            this.incrementQuest(var2, "kill_zombie_30", 1);
         } else if (var3 == EntityType.SKELETON || var3 == EntityType.STRAY) {
            this.incrementQuest(var2, "kill_skeleton_30", 1);
         } else if (var3 == EntityType.SPIDER || var3 == EntityType.CAVE_SPIDER) {
            this.incrementQuest(var2, "kill_spider_25", 1);
         } else if (var3 == EntityType.CREEPER) {
            this.incrementQuest(var2, "kill_creeper_15", 1);
         } else if (var3 == EntityType.ENDERMAN) {
            this.incrementQuest(var2, "kill_enderman_15", 1);
         } else if (var3 == EntityType.BLAZE) {
            this.incrementQuest(var2, "kill_blaze_20", 1);
         } else if (var3 == EntityType.WITHER_SKELETON) {
            this.incrementQuest(var2, "kill_wither_skel_15", 1);
         } else if (var3 == EntityType.GUARDIAN || var3 == EntityType.ELDER_GUARDIAN) {
            this.incrementQuest(var2, "kill_guardian_10", 1);
         } else if (var3 == EntityType.WITCH) {
            this.incrementQuest(var2, "kill_witch_10", 1);
         } else if (var3 == EntityType.COW || var3 == EntityType.SHEEP || var3 == EntityType.PIG || var3 == EntityType.CHICKEN) {
            this.incrementQuest(var2, "farm_cow_30", 1);
         } else if (var3 == EntityType.PLAYER) {
            this.incrementQuest(var2, "kill_player_3", 1);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onQuestFish(PlayerFishEvent var1) {
      if (var1.getState() == State.CAUGHT_FISH) {
         this.incrementQuest(var1.getPlayer(), "farm_fish_20", 1);
      }
   }

   private void initStocks() {
      this.stockAssets.clear();
      this.stockAssets.put("EDG", new EdgeMenu.StockAsset("EDG", "EdgeCoin (EDG)", 10000.0, Material.GOLD_NUGGET));
      this.stockAssets.put("DMF", new EdgeMenu.StockAsset("DMF", "Elmas Fonu (DMF)", 2500.0, Material.DIAMOND));
      this.stockAssets.put("NTX", new EdgeMenu.StockAsset("NTX", "Netherite Endeksi (NTX)", 25000.0, Material.NETHERITE_SCRAP));
   }

   private void loadStocks() {
      this.initStocks();
      File var1 = new File(this.getDataFolder(), "stocks.json");
      if (var1.exists()) {
         try (FileReader var2 = new FileReader(var1)) {
            java.lang.reflect.Type var3 = (new TypeToken<Map<String, Object>>() {}).getType();
            Map var4 = (Map)new Gson().fromJson(var2, var3);
            if (var4 != null && var4.containsKey("assets")) {
               for (Map var29 : (Iterable<Map>) (Iterable<?>) ((List)var4.get("assets"))) {
                  try {
                     String var31 = (String)var29.get("id");
                     String var9 = (String)var29.get("name");
                     double var10 = ((Number)var29.get("basePrice")).doubleValue();
                     double var12 = ((Number)var29.get("currentPrice")).doubleValue();
                     double var14 = ((Number)var29.get("previousPrice")).doubleValue();
                     Material var16 = Material.matchMaterial((String)var29.get("icon"));
                     if (var16 == null) {
                        var16 = Material.PAPER;
                     }

                     String var17 = (String)var29.get("creatorUuid");
                     String var18 = (String)var29.get("creatorName");
                     int var19 = var29.containsKey("totalShares") ? ((Number)var29.get("totalShares")).intValue() : 10000;
                     EdgeMenu.StockAsset var20 = new EdgeMenu.StockAsset(var31, var9, var10, var16, var17, var18, var19);
                     var20.currentPrice = var12;
                     var20.previousPrice = var14;
                     this.stockAssets.put(var31, var20);
                  } catch (Exception var22) {
                  }
               }
            } else if (var4 != null && var4.containsKey("prices")) {
               Map var5 = (Map)var4.get("prices");

               for (Entry var7 : (Iterable<Entry>) (Iterable<?>) (var5.entrySet())) {
                  if (this.stockAssets.containsKey(var7.getKey())) {
                     EdgeMenu.StockAsset var8 = this.stockAssets.get(var7.getKey());
                     var8.previousPrice = var8.currentPrice;
                     var8.currentPrice = ((Number)var7.getValue()).doubleValue();
                  }
               }
            }

            if (var4 != null && var4.containsKey("portfolios")) {
               Map var26 = (Map)var4.get("portfolios");

               for (Entry var30 : (Iterable<Entry>) (Iterable<?>) (var26.entrySet())) {
                  UUID var32 = UUID.fromString((String)var30.getKey());
                  HashMap var33 = new HashMap();

                  for (Entry var11 : (Iterable<Entry>) (Iterable<?>) (((Map)var30.getValue()).entrySet())) {
                     var33.put((String)var11.getKey(), ((Number)var11.getValue()).intValue());
                  }

                  this.playerPortfolios.put(var32, var33);
               }
            }
         } catch (Exception var24) {
            this.getLogger().warning("Borsa verileri yuklenemedi: " + var24.getMessage());
         }
      }
   }

   private void saveStocks() {
      File var1 = new File(this.getDataFolder(), "stocks.json");

      try {
         if (!this.getDataFolder().exists()) {
            this.getDataFolder().mkdirs();
         }

         HashMap var2 = new HashMap();
         ArrayList var3 = new ArrayList();

         for (EdgeMenu.StockAsset var5 : this.stockAssets.values()) {
            HashMap var6 = new HashMap();
            var6.put("id", var5.id);
            var6.put("name", var5.name);
            var6.put("basePrice", var5.basePrice);
            var6.put("currentPrice", var5.currentPrice);
            var6.put("previousPrice", var5.previousPrice);
            var6.put("icon", var5.icon.name());
            var6.put("creatorUuid", var5.creatorUuid);
            var6.put("creatorName", var5.creatorName);
            var6.put("totalShares", var5.totalShares);
            var3.add(var6);
         }

         var2.put("assets", var3);
         var2.put("portfolios", this.playerPortfolios);

         try (FileWriter var10 = new FileWriter(var1)) {
            new GsonBuilder().setPrettyPrinting().create().toJson(var2, var10);
         }
      } catch (Exception var9) {
         this.getLogger().warning("Borsa verileri kaydedilemedi: " + var9.getMessage());
      }
   }

   private void startStockMarketEngine() {
      (new BukkitRunnable() {
         public void run() {
            Random var1 = new Random();

            for (EdgeMenu.StockAsset var3 : EdgeMenu.this.stockAssets.values()) {
               var3.previousPrice = var3.currentPrice;
               double var4;
               if (var3.id.equals("EDG")) {
                  var4 = var1.nextDouble() * 0.4 - 0.18;
               } else if (var3.id.equals("DMF")) {
                  var4 = var1.nextDouble() * 0.24 - 0.11;
               } else if (var3.id.equals("NTX")) {
                  var4 = var1.nextDouble() * 0.16 - 0.07;
               } else {
                  var4 = var1.nextDouble() * 0.12 - 0.05;
               }

               double var6 = var3.currentPrice * (1.0 + var4);
               if (var6 < var3.basePrice * 0.1) {
                  var6 = var3.basePrice * 0.1;
               }

               if (var6 > var3.basePrice * 10.0) {
                  var6 = var3.basePrice * 10.0;
               }

               var3.currentPrice = Math.round(var6);
            }

            EdgeMenu.this.saveStocks();
         }
      }).runTaskTimer(this, 12000L, 12000L);
   }

   public void handleCreateStock(Player var1, String var2, String var3) {
      if (var2 != null && var2.trim().length() >= 3 && var2.trim().length() <= 5) {
         String var4 = var2.trim().toUpperCase().replaceAll("[^A-Z0-9]", "");
         if (var4.length() < 3) {
            var1.sendMessage(ChatColor.RED + "Geçersiz sembol! Sadece harf ve rakam kullanın.");
         } else if (this.stockAssets.containsKey(var4)) {
            var1.sendMessage(ChatColor.RED + "Bu hisse sembolü (" + var4 + ") zaten borsada mevcut!");
            var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.5F);
         } else if (var3 != null && !var3.trim().isEmpty()) {
            double var5 = 0.0;

            try {
               String var7 = PlaceholderAPI.setPlaceholders(var1, "%vault_eco_balance%");
               var5 = Double.parseDouble(var7);
            } catch (Exception var14) {
            }

            double var15 = 50000.0;
            if (var5 < var15) {
               var1.sendMessage(ChatColor.RED + "Şirket kurmak için 50.000 ₺ gereklidir! Mevcut: " + (long)var5 + " ₺");
               var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.5F);
            } else {
               try {
                  Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "eco take " + var1.getName() + " 50000");
               } catch (Exception var13) {
               }

               EdgeMenu.StockAsset var9 = new EdgeMenu.StockAsset(
                  var4, var3.trim() + " (" + var4 + ")", 500.0, Material.PAPER, var1.getUniqueId().toString(), var1.getName(), 10000
               );
               this.stockAssets.put(var4, var9);
               var var10 = this.playerPortfolios.computeIfAbsent(var1.getUniqueId(), var0 -> new HashMap<>());
               var10.put(var4, var10.getOrDefault(var4, 0) + 100);
               this.saveStocks();
               Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
               Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', "&6&l\ud83d\udcc8 YENİ HALKA ARZ & ŞİRKET BORSADA!"));
               Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', "&7● Şirket Adı: &e" + var3.trim() + " &8(&a" + var4 + "&8)"));
               Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', "&7● Kurucu: &f" + var1.getName()));
               Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', "&7● Başlangıç Fiyatı: &a500 ₺ / Adet"));
               Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', "&7● Yatırım Yapmak İçin: &b/borsa"));
               Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));

               for (Player var12 : Bukkit.getOnlinePlayers()) {
                  var12.playSound(var12.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.8F, 1.2F);
               }

               this.openStocksGUI(var1);
            }
         } else {
            var1.sendMessage(ChatColor.RED + "Lütfen geçerli bir şirket ismi belirtin!");
         }
      } else {
         var1.sendMessage(ChatColor.RED + "Hisse sembolü 3 ila 5 karakter uzunluğunda olmalıdır! (Örn: TRK, KFY)");
         var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.5F);
      }
   }

   public void openStocksGUI(Player var1) {
      Inventory var2 = Bukkit.createInventory(null, 45, STOCKS_GUI_TITLE);
      ItemStack var3 = this.createItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);

      for (int var4 = 0; var4 < 45; var4++) {
         var2.setItem(var4, var3);
      }

      UUID var21 = var1.getUniqueId();
      var var5 = this.playerPortfolios.getOrDefault(var21, Collections.emptyMap());
      DecimalFormat var6 = new DecimalFormat("#,###");
      int[] var7 = new int[]{10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34};
      double var8 = 0.0;
      int var10 = 0;

      for (EdgeMenu.StockAsset var12 : this.stockAssets.values()) {
         if (var10 >= var7.length) {
            break;
         }

         int var13 = var5.getOrDefault(var12.id, 0);
         double var14 = var13 * var12.currentPrice;
         var8 += var14;
         double var16 = var12.getChangePercent();
         String var18 = var16 >= 0.0
            ? "&a\ud83d\udcc8 +" + String.format("%.1f", var16) + "% (Yükselişte)"
            : "&c\ud83d\udcc9 " + String.format("%.1f", var16) + "% (Düşüşte)";
         ArrayList var19 = new ArrayList();
         var19.add("&7Şirket Kodu: &e" + var12.id);
         var19.add("&7Kurucu / Hazine: &f" + (var12.creatorName != null ? var12.creatorName : "EdgeMC Hazine"));
         var19.add("&7Anlık Değer: &e" + var6.format(var12.currentPrice) + " ₺ / adet");
         var19.add("&7Piyasa Durumu: " + var18);
         var19.add("");
         var19.add("&7● Sahip Olduğun: &b" + var13 + " Adet &8(" + var6.format(var14) + " ₺)");
         var19.add("");
         var19.add("&e▶ Sol Tık: &a1 Adet Satın Al (&f" + var6.format(var12.currentPrice) + " ₺&a)");
         var19.add("&e▶ Shift+Sol Tık: &a10 Adet Satın Al");
         var19.add("&e▶ Sağ Tık: &c1 Adet Sat");
         var19.add("&e▶ Shift+Sağ Tık: &cTümünü Sat");
         int var20 = var7[var10];
         var2.setItem(var20, this.createItem(var12.icon, "&6&l" + var12.name, var19));
         var10++;
      }

      var2.setItem(
         40,
         this.createItem(
            Material.EMERALD_BLOCK,
            "&a&l\ud83c\udfe2 Kendi Şirketini / Hisse Senedini Kur",
            Arrays.asList(
               "&7Kendi şirketinizi borsaya açın!",
               "&7Diğer oyuncular hisselerinize yatırım yapabilir.",
               "",
               "&7● Kuruluş Ücreti: &e50.000 ₺",
               "&7● Başlangıç Hissesi: &a100 Adet Hediye",
               "",
               "&e▶ Komut: &a/borsa olustur <SEMBOL> <Şirket Adı>",
               "&7(Örnek: &e/borsa olustur TRK Türk Madencilik A.Ş.&7)"
            )
         )
      );
      var2.setItem(
         44,
         this.createItem(
            Material.CHEST,
            "&a&l\ud83d\udcbc Portföy Özeti",
            Arrays.asList(
               "&7Toplam Yatırım Değeriniz: &a" + var6.format(var8) + " ₺",
               "",
               "&7Fiyatlar her 10 dakikada bir ve",
               "&7yapılan alım-satımlara göre güncellenir.",
               "",
               "&e▶ Tıkla: &fFiyatları Yenile"
            )
         )
      );
      var2.setItem(36, this.createItem(Material.ARROW, "&c&l◀ Ana Menüye Dön", Arrays.asList("&7Menüye geri döner.")));
      var1.openInventory(var2);
      var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 1.2F);
   }

   public void handleStockTransaction(Player var1, String var2, boolean var3, int var4, boolean var5) {
      EdgeMenu.StockAsset var6 = this.stockAssets.get(var2);
      if (var6 != null) {
         UUID var7 = var1.getUniqueId();
         var var8 = this.playerPortfolios.computeIfAbsent(var7, var0 -> new HashMap<>());
         int var9 = var8.getOrDefault(var2, 0);
         if (var3) {
            double var10 = var6.currentPrice * var4;
            double var12 = 0.0;

            try {
               String var14 = PlaceholderAPI.setPlaceholders(var1, "%vault_eco_balance%");
               var12 = Double.parseDouble(var14);
            } catch (Exception var17) {
            }

            if (var12 < var10) {
               var1.sendMessage(ChatColor.RED + "Yetersiz bakiye! Gerekli: " + (long)var10 + " ₺");
               var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.5F);
               return;
            }

            try {
               Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "eco take " + var1.getName() + " " + (long)var10);
            } catch (Exception var16) {
            }

            var8.put(var2, var9 + var4);
            var6.previousPrice = var6.currentPrice;
            var6.currentPrice = Math.round(var6.currentPrice * (1.0 + 0.005 * Math.min(var4, 20)));
            this.saveStocks();
            var1.sendMessage(
               ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &a" + var4 + " adet " + var6.name + " satın alındı! &7(-" + (long)var10 + " ₺)")
            );
            var1.playSound(var1.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0F, 1.5F);
            this.openStocksGUI(var1);
         } else {
            int var18 = var5 ? var9 : var4;
            if (var18 <= 0 || var9 < var18) {
               var1.sendMessage(ChatColor.RED + "Satacak kadar hisseniz yok!");
               var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.5F);
               return;
            }

            double var11 = var6.currentPrice * var18;
            var8.put(var2, var9 - var18);
            var6.previousPrice = var6.currentPrice;
            var6.currentPrice = Math.max(10.0, (double)Math.round(var6.currentPrice * (1.0 - 0.005 * Math.min(var18, 20))));
            this.saveStocks();

            try {
               Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "eco give " + var1.getName() + " " + (long)var11);
            } catch (Exception var15) {
            }

            var1.sendMessage(
               ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &a" + var18 + " adet " + var6.name + " satıldı! &7(+" + (long)var11 + " ₺)")
            );
            var1.playSound(var1.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.8F);
            this.openStocksGUI(var1);
         }
      }
   }

   public void openTeamGUI(Player var1) {
      Inventory var2 = Bukkit.createInventory(null, 27, TEAM_GUI_TITLE);
      ItemStack var3 = this.createItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);

      for (int var4 = 0; var4 < 27; var4++) {
         var2.setItem(var4, var3);
      }

      String var5 = this.getPlayerTeam(var1.getUniqueId());
      if (var5 != null && !var5.isEmpty()) {
         var2.setItem(
            4,
            this.createItem(
               Material.SHIELD,
               "&6&l\ud83d\udee1️ Takım: &e" + var5,
               Arrays.asList(
                  "&7Takımınız aktif ve savaşa hazır!",
                  "&7Birlikte claim koruması, ortak sandıklar",
                  "&7ve klan savaşlarında mücadele edin.",
                  "",
                  "&7● Durum: &a[AKTİF ÜYE]"
               )
            )
         );
         var2.setItem(
            10,
            this.createItem(
               Material.PLAYER_HEAD,
               "&a&l\ud83d\udc65 Takım Bilgisi & Üyeler",
               Arrays.asList("&7Takım üyelerini, rütbelerini ve", "&7aktiflik durumlarını listeler.", "", "&e▶ Tıkla: &f/takim bilgi")
            )
         );
         var2.setItem(
            12,
            this.createItem(
               Material.GOLD_INGOT,
               "&6&l\ud83c\udfe6 Takım Bankası & Kasa",
               Arrays.asList("&7Takım ortak hesabına para yatırın", "&7veya yetkiniz varsa para çekin.", "", "&e▶ Tıkla: &f/takim banka")
            )
         );
         var2.setItem(
            14,
            this.createItem(
               Material.DIAMOND_SWORD,
               "&c&l⚔️ Dost Ateşi (PvP Ayarı)",
               Arrays.asList("&7Takım arkadaşlarınızla savaş hasarını", "&7açar veya kapatır.", "", "&e▶ Tıkla: &f/takim pvp")
            )
         );
         var2.setItem(
            16,
            this.createItem(
               Material.CAMPFIRE,
               "&e&l\ud83c\udfe0 Takım Üssü & HQ",
               Arrays.asList("&7Takımınızın ortak toplanma üssüne", "&7hızlıca ışınlanın.", "", "&e▶ Tıkla: &f/takim us")
            )
         );
         var2.setItem(
            20,
            this.createItem(
               Material.WRITABLE_BOOK, "&b&l➕ Üye Davet Et", Arrays.asList("&7Yeni bir arkadaşınızı takıma çağırın.", "", "&e▶ Komut: &a/takim davet <oyuncu>")
            )
         );
         var2.setItem(
            22,
            this.createItem(
               Material.TNT,
               "&c&l\ud83d\udea9 Takımdan Ayrıl / Dağıt",
               Arrays.asList("&7Takım lideriyseniz takımı dağıtır,", "&7üyeyseniz takımdan ayrılır.", "", "&e▶ Tıkla: &c/takim ayril")
            )
         );
      } else {
         var2.setItem(
            4,
            this.createItem(
               Material.CHAINMAIL_HELMET,
               "&7&l\ud83d\udee1️ Takım Durumu: &c[Takımınız Yok]",
               Arrays.asList(
                  "&7Henüz bir takıma veya klana dahil değilsiniz.", "&7Kendi takımınızı kurabilir veya gelen", "&7davetleri kabul ederek katılabilirsiniz."
               )
            )
         );
         var2.setItem(
            11,
            this.createItem(
               Material.NETHER_STAR,
               "&a&l➕ Yeni Takım Kur",
               Arrays.asList(
                  "&7Kendi takımınızı kurup arkadaşlarınızı toplayın!",
                  "&7● Kurulum Komutu: &e/takim kur <isim>",
                  "&7(Örnek: &e/takim kur Kurtlar&7)",
                  "",
                  "&e▶ Tıkla: &fKomut Bilgisini Göster"
               )
            )
         );
         var2.setItem(
            13,
            this.createItem(
               Material.BOOK,
               "&6&l\ud83d\udcdc Takım Sıralaması & Listesi",
               Arrays.asList("&7Sunucudaki tüm aktif takımları,", "&7üye sayılarını ve güçlerini görün.", "", "&e▶ Tıkla: &f/takim liste")
            )
         );
         var2.setItem(
            15,
            this.createItem(
               Material.PAPER,
               "&b&l\ud83d\udce9 Takım Davetlerini Kabul Et",
               Arrays.asList("&7Bir arkadaşınız sizi takıma davet ettiyse", "&7daveti kabul edip takıma katılın.", "", "&e▶ Komut: &a/takim katil <takım_adı>")
            )
         );
      }

      var2.setItem(18, this.createItem(Material.ARROW, "&c&l◀ Ana Menüye Dön", Arrays.asList("&7EdgeSMP ana menüsüne döner.")));
      var1.openInventory(var2);
      var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 1.2F);
   }

   private void despawnPetModel(UUID var1) {
      ItemDisplay var2 = this.petDisplays.remove(var1);
      if (var2 != null && var2.isValid()) {
         try {
            var2.remove();
         } catch (Exception var4) {
         }
      }
   }

   private void spawnPetModel(Player var1, EdgeMenu.PetType var2) {
      this.despawnPetModel(var1.getUniqueId());
      if (var2 != EdgeMenu.PetType.NONE) {
         Location var3 = var1.getLocation();

         try {
            ItemDisplay var4 = (ItemDisplay)var1.getWorld()
               .spawn(
                  var3.clone().add(0.0, 1.3, 0.0),
                  ItemDisplay.class,
                  var1x -> {
                     var1x.setItemStack(new ItemStack(var2.icon));
                     var1x.setTransformation(
                        new Transformation(new Vector3f(0.0F, 0.0F, 0.0F), new AxisAngle4f(), new Vector3f(0.35F, 0.35F, 0.35F), new AxisAngle4f())
                     );
                     var1x.setBillboard(Billboard.CENTER);
                     var1x.setInterpolationDuration(2);
                     var1x.setInterpolationDelay(0);
                     var1x.setCustomNameVisible(true);
                     var1x.setCustomName(ChatColor.translateAlternateColorCodes('&', var2.tag));
                     var1x.setInvulnerable(true);
                     var1x.setGravity(false);
                  }
               );
            this.petDisplays.put(var1.getUniqueId(), var4);
         } catch (Exception var5) {
            this.getLogger().warning("Pet Display modeli olusturulamadi: " + var5.getMessage());
         }
      }
   }

   private void startPetAuraEngine() {
      (new BukkitRunnable() {
         private int tickCount = 0;

         public void run() {
            this.tickCount++;

            for (Entry var2 : EdgeMenu.this.activePets.entrySet()) {
               Player var3 = Bukkit.getPlayer((UUID)var2.getKey());
               if (var3 != null && var3.isOnline()) {
                  EdgeMenu.PetType var4 = (EdgeMenu.PetType)var2.getValue();
                  if (var4 == EdgeMenu.PetType.NONE) {
                     EdgeMenu.this.despawnPetModel((UUID)var2.getKey());
                  } else {
                     ItemDisplay var5 = EdgeMenu.this.petDisplays.get(var3.getUniqueId());
                     if (var5 == null || !var5.isValid() || !var5.getWorld().equals(var3.getWorld())) {
                        EdgeMenu.this.spawnPetModel(var3, var4);
                        var5 = EdgeMenu.this.petDisplays.get(var3.getUniqueId());
                     }

                     if (var5 != null && var5.isValid()) {
                        double var6 = Math.toRadians(var3.getLocation().getYaw() + 120.0F);
                        double var8 = var3.getLocation().getX() + 0.85 * Math.cos(var6);
                        double var10 = var3.getLocation().getZ() + 0.85 * Math.sin(var6);
                        double var12 = 0.1 * Math.sin(System.currentTimeMillis() % 10000L / 180.0);
                        double var14 = var3.getLocation().getY() + 1.25 + var12;
                        Location var16 = new Location(var3.getWorld(), var8, var14, var10, var3.getLocation().getYaw(), 0.0F);
                        var5.teleport(var16);
                        Location var17 = var5.getLocation().add(0.0, 0.2, 0.0);
                        if (var4 == EdgeMenu.PetType.DRAGON) {
                           var3.getWorld().spawnParticle(Particle.FLAME, var17, 2, 0.03, 0.03, 0.03, 0.01);
                        } else if (var4 == EdgeMenu.PetType.GOLEM) {
                           var3.getWorld().spawnParticle(Particle.CRIT, var17, 2, 0.03, 0.03, 0.03, 0.01);
                        } else if (var4 == EdgeMenu.PetType.BAT) {
                           var3.getWorld().spawnParticle(Particle.PORTAL, var17, 3, 0.05, 0.05, 0.05, 0.01);
                        } else if (var4 == EdgeMenu.PetType.WOLF) {
                           var3.getWorld().spawnParticle(Particle.HEART, var17, 1, 0.03, 0.03, 0.03, 0.01);
                        }
                     }

                     if (this.tickCount % 5 == 0) {
                        if (var4 == EdgeMenu.PetType.DRAGON) {
                           var3.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 200, 0, false, false, true));
                        } else if (var4 == EdgeMenu.PetType.GOLEM) {
                           var3.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 200, 0, false, false, true));
                        } else if (var4 == EdgeMenu.PetType.BAT) {
                           var3.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 300, 0, false, false, true));
                           var3.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 200, 1, false, false, true));
                        } else if (var4 == EdgeMenu.PetType.WOLF) {
                           var3.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 200, 0, false, false, true));
                           var3.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 200, 0, false, false, true));
                        }
                     }
                  }
               } else {
                  EdgeMenu.this.despawnPetModel((UUID)var2.getKey());
               }
            }
         }
      }).runTaskTimer(this, 2L, 2L);
   }

   public void openPetGUI(Player var1) {
      Inventory var2 = Bukkit.createInventory(null, 27, ChatColor.translateAlternateColorCodes('&', "&8&l\ud83d\udc3e EDGEMC - SAVAŞ PETLERİ"));
      ItemStack var3 = this.createItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);

      for (int var4 = 0; var4 < 27; var4++) {
         var2.setItem(var4, var3);
      }

      EdgeMenu.PetType var10 = this.activePets.getOrDefault(var1.getUniqueId(), EdgeMenu.PetType.NONE);
      var var5 = this.ownedPets.getOrDefault(var1.getUniqueId(), Collections.emptySet());
      boolean var6 = var1.isOp() || var1.hasPermission("edgemenu.pet.*") || var5.contains(EdgeMenu.PetType.DRAGON);
      var2.setItem(
         10,
         this.createItem(
            Material.DRAGON_HEAD,
            "&c&l\ud83d\udc09 Mini Ejderha (Ateş Ruhu)",
            Arrays.asList(
               "&7Aktif olduğu süre boyunca sahibine",
               "&7sınırsız &cKuvvet I &7ve alevli saldırı kazandırır.",
               "",
               "&7● Sınırsız Etki: &cAlevli Güç (Sınırsız Kuvvet I)",
               "&7● Görünüm: &fMinik 3D Ejderha (0.35x)",
               "&7● Sahiplik: " + (var6 ? "&a[● SAHİPSİN]" : "&c[○ SATIN ALINMAMIŞ]"),
               "&7● Fiyat: &e100.000 ₺",
               "&7● Durum: " + (var10 == EdgeMenu.PetType.DRAGON ? "&a[● AKTİF]" : "&7[○ Pasif]"),
               "",
               "&e▶ Tıkla: &f"
                  + (var6 ? (var10 == EdgeMenu.PetType.DRAGON ? "Peti Geri Çek" : "Peti Çağır & Sınırsız Kuvvet I Aç") : "&aSatın Al ve Sınırsız Aktif Et")
            )
         )
      );
      boolean var7 = var1.isOp() || var1.hasPermission("edgemenu.pet.*") || var5.contains(EdgeMenu.PetType.GOLEM);
      var2.setItem(
         12,
         this.createItem(
            Material.IRON_BLOCK,
            "&6&l\ud83e\udea8 Kaya Golemi (Koruyucu)",
            Arrays.asList(
               "&7Aktif olduğu süre boyunca sahibine",
               "&7sınırsız &6Direnç I &7ve %15 hasar emilimi kazandırır.",
               "",
               "&7● Sınırsız Etki: &6Kaya Kalkanı (Sınırsız Direnç I)",
               "&7● Görünüm: &fMinik 3D Kaya Golemi (0.35x)",
               "&7● Sahiplik: " + (var7 ? "&a[● SAHİPSİN]" : "&c[○ SATIN ALINMAMIŞ]"),
               "&7● Fiyat: &e75.000 ₺",
               "&7● Durum: " + (var10 == EdgeMenu.PetType.GOLEM ? "&a[● AKTİF]" : "&7[○ Pasif]"),
               "",
               "&e▶ Tıkla: &f"
                  + (var7 ? (var10 == EdgeMenu.PetType.GOLEM ? "Peti Geri Çek" : "Peti Çağır & Sınırsız Direnç I Aç") : "&aSatın Al ve Sınırsız Aktif Et")
            )
         )
      );
      boolean var8 = var1.isOp() || var1.hasPermission("edgemenu.pet.*") || var5.contains(EdgeMenu.PetType.BAT);
      var2.setItem(
         14,
         this.createItem(
            Material.FEATHER,
            "&b&l\ud83e\udd87 Gölge Yarasası (Gece Avcısı)",
            Arrays.asList(
               "&7Aktif olduğu süre boyunca sahibine",
               "&7sınırsız &bGece Görüşü &7ve &bHız II &7kazandırır.",
               "",
               "&7● Sınırsız Etki: &bGece Görüşü + Hız II",
               "&7● Görünüm: &fMinik 3D Gölge Yarasası (0.35x)",
               "&7● Sahiplik: " + (var8 ? "&a[● SAHİPSİN]" : "&c[○ SATIN ALINMAMIŞ]"),
               "&7● Fiyat: &e50.000 ₺",
               "&7● Durum: " + (var10 == EdgeMenu.PetType.BAT ? "&a[● AKTİF]" : "&7[○ Pasif]"),
               "",
               "&e▶ Tıkla: &f"
                  + (var8 ? (var10 == EdgeMenu.PetType.BAT ? "Peti Geri Çek" : "Peti Çağır & Sınırsız Hız II Aç") : "&aSatın Al ve Sınırsız Aktif Et")
            )
         )
      );
      boolean var9 = var1.isOp() || var1.hasPermission("edgemenu.pet.*") || var5.contains(EdgeMenu.PetType.WOLF);
      var2.setItem(
         16,
         this.createItem(
            Material.BONE,
            "&e&l\ud83d\udc3a Savaş Kurdu (Kurt Pençesi)",
            Arrays.asList(
               "&7Aktif olduğu süre boyunca sahibine",
               "&7sınırsız &eAcele I (Hızlı Kazma) &7ve %20 canavar hasarı kazandırır.",
               "",
               "&7● Sınırsız Etki: &eHızlı Kazma I + %20 Canavar Hasarı",
               "&7● Görünüm: &fMinik 3D Savaş Kurdu (0.35x)",
               "&7● Sahiplik: " + (var9 ? "&a[● SAHİPSİN]" : "&c[○ SATIN ALINMAMIŞ]"),
               "&7● Fiyat: &e60.000 ₺",
               "&7● Durum: " + (var10 == EdgeMenu.PetType.WOLF ? "&a[● AKTİF]" : "&7[○ Pasif]"),
               "",
               "&e▶ Tıkla: &f"
                  + (var9 ? (var10 == EdgeMenu.PetType.WOLF ? "Peti Geri Çek" : "Peti Çağır & Sınırsız Acele I Aç") : "&aSatın Al ve Sınırsız Aktif Et")
            )
         )
      );
      var2.setItem(22, this.createItem(Material.BARRIER, "&c&l✖ Aktif Peti Kaldır", Arrays.asList("&7Aktif yoldaşınızı geri çeker ve pet güçlerini kapatır.")));
      var2.setItem(18, this.createItem(Material.ARROW, "&c&l◀ Ana Menüye Dön", Arrays.asList("&7Menüye geri döner.")));
      var1.openInventory(var2);
      var1.playSound(var1.getLocation(), Sound.ENTITY_WOLF_AMBIENT, 1.0F, 1.2F);
   }

   public void selectPet(Player var1, EdgeMenu.PetType var2) {
      if (var2 == EdgeMenu.PetType.NONE) {
         this.activePets.remove(var1.getUniqueId());
         this.despawnPetModel(var1.getUniqueId());
         this.removePetEffects(var1);
         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &cAktif yoldaşınız geri çağrıldı ve pet güçleri kapatıldı."));
         var1.playSound(var1.getLocation(), Sound.ENTITY_ITEM_BREAK, 1.0F, 1.0F);
         this.openPetGUI(var1);
      } else {
         var var3 = this.ownedPets.getOrDefault(var1.getUniqueId(), Collections.emptySet());
         boolean var4 = var1.isOp() || var1.hasPermission("edgemenu.pet.*") || var3.contains(var2);
         if (!var4) {
            double var5 = 0.0;

            try {
               String var7 = this.getPlaceholder(var1, "%vault_eco_balance%");
               if (var7 != null && !var7.isEmpty()) {
                  var5 = Double.parseDouble(var7.replace(",", ""));
               }
            } catch (Exception var9) {
            }

            if (!(var5 >= var2.price)) {
               var1.sendMessage(
                  ChatColor.translateAlternateColorCodes(
                     '&', "&x&6&3&6&6&F&1✦ &cYetersiz Bakiye! Bu yoldaşı satın almak için &e" + String.format("%,d", (long)var2.price) + " ₺ &cgereklidir."
                  )
               );
               var1.playSound(var1.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
               this.openPetGUI(var1);
               return;
            }

            try {
               Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "eco take " + var1.getName() + " " + (long)var2.price);
            } catch (Exception var8) {
            }

            this.ownedPets.computeIfAbsent(var1.getUniqueId(), var0 -> ConcurrentHashMap.newKeySet()).add(var2);
            this.saveClaims();
            this.saveDuelStats();
            var1.sendMessage(
               ChatColor.translateAlternateColorCodes(
                  '&',
                  "&x&6&3&6&6&F&1✦ &aTebrikler! &e"
                     + var2.name
                     + " &ayoldaşını &e"
                     + String.format("%,d", (long)var2.price)
                     + " ₺ &akarşılığında başarıyla satın aldınız!"
               )
            );
            var1.playSound(var1.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.2F);
         }

         if (this.activePets.get(var1.getUniqueId()) == var2) {
            this.activePets.remove(var1.getUniqueId());
            this.despawnPetModel(var1.getUniqueId());
            this.removePetEffects(var1);
            var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &cAktif yoldaşınız geri çağrıldı ve pet güçleri kapatıldı."));
            var1.playSound(var1.getLocation(), Sound.ENTITY_ITEM_BREAK, 1.0F, 1.0F);
         } else {
            this.removePetEffects(var1);
            this.activePets.put(var1.getUniqueId(), var2);
            this.spawnPetModel(var1, var2);
            this.applyPetBuffs(var1, var2);
            var1.sendMessage(
               ChatColor.translateAlternateColorCodes(
                  '&', "&x&6&3&6&6&F&1✦ &a" + var2.name + " &7yoldaşınız yanınıza çağrıldı! &e" + var2.buffName + " &7etkisi sınırsız aktif!"
               )
            );
            var1.playSound(var1.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.5F);
         }

         this.openPetGUI(var1);
      }
   }

   private void removePetEffects(Player var1) {
      try {
         var1.removePotionEffect(PotionEffectType.STRENGTH);
         var1.removePotionEffect(PotionEffectType.RESISTANCE);
         var1.removePotionEffect(PotionEffectType.SPEED);
         var1.removePotionEffect(PotionEffectType.HASTE);
         var1.removePotionEffect(PotionEffectType.REGENERATION);
      } catch (Exception var3) {
      }
   }

   private void applyPetBuffs(Player var1, EdgeMenu.PetType var2) {
      if (var2 == EdgeMenu.PetType.DRAGON) {
         var1.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 6000, 0, false, false, true));
      } else if (var2 == EdgeMenu.PetType.GOLEM) {
         var1.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 6000, 0, false, false, true));
      } else if (var2 == EdgeMenu.PetType.BAT) {
         var1.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 6000, 0, false, false, true));
         var1.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 6000, 1, false, false, true));
      } else if (var2 == EdgeMenu.PetType.WOLF) {
         var1.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 6000, 0, false, false, true));
         var1.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 6000, 0, false, false, true));
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onPetCombat(EntityDamageByEntityEvent var1) {
      if (var1.getDamager() instanceof Player) {
         Player var2 = (Player)var1.getDamager();
         EdgeMenu.PetType var3 = this.activePets.get(var2.getUniqueId());
         if (var3 == EdgeMenu.PetType.DRAGON) {
            if (var1.getEntity() instanceof LivingEntity) {
               ((LivingEntity)var1.getEntity()).setFireTicks(60);
               var2.getWorld().spawnParticle(Particle.FLAME, var1.getEntity().getLocation().add(0.0, 1.0, 0.0), 8, 0.2, 0.2, 0.2, 0.05);
            }
         } else if (var3 == EdgeMenu.PetType.WOLF) {
            var1.setDamage(var1.getDamage() * 1.2);
            var2.getWorld().spawnParticle(Particle.CRIT, var1.getEntity().getLocation().add(0.0, 1.0, 0.0), 6, 0.2, 0.2, 0.2, 0.05);
         }
      }

      if (var1.getEntity() instanceof Player) {
         Player var4 = (Player)var1.getEntity();
         EdgeMenu.PetType var5 = this.activePets.get(var4.getUniqueId());
         if (var5 == EdgeMenu.PetType.GOLEM) {
            var1.setDamage(var1.getDamage() * 0.85);
            var4.getWorld().spawnParticle(Particle.CRIT, var4.getLocation().add(0.0, 1.0, 0.0), 4, 0.2, 0.2, 0.2, 0.01);
         }
      }
   }

   @EventHandler
   public void onPetPlayerQuit(PlayerQuitEvent var1) {
      this.despawnPetModel(var1.getPlayer().getUniqueId());
   }

   @EventHandler
   public void onPetPlayerDeath(PlayerDeathEvent var1) {
      this.despawnPetModel(var1.getEntity().getUniqueId());
   }

   @EventHandler
   public void onPetPlayerRespawn(PlayerRespawnEvent var1) {
      final Player var2 = var1.getPlayer();
      final EdgeMenu.PetType var3 = this.activePets.get(var2.getUniqueId());
      if (var3 != null && var3 != EdgeMenu.PetType.NONE) {
         (new BukkitRunnable() {
            public void run() {
               if (var2.isOnline()) {
                  EdgeMenu.this.spawnPetModel(var2, var3);
               }
            }
         }).runTaskLater(this, 10L);
      }
   }

   @EventHandler
   public void onPetPlayerTeleport(PlayerTeleportEvent var1) {
      final Player var2 = var1.getPlayer();
      final EdgeMenu.PetType var3 = this.activePets.get(var2.getUniqueId());
      if (var3 != null && var3 != EdgeMenu.PetType.NONE) {
         this.despawnPetModel(var2.getUniqueId());
         (new BukkitRunnable() {
            public void run() {
               if (var2.isOnline()) {
                  EdgeMenu.this.spawnPetModel(var2, var3);
               }
            }
         }).runTaskLater(this, 6L);
      }
   }

   @EventHandler
   public void onPetPlayerChangedWorld(PlayerChangedWorldEvent var1) {
      final Player var2 = var1.getPlayer();
      final EdgeMenu.PetType var3 = this.activePets.get(var2.getUniqueId());
      if (var3 != null && var3 != EdgeMenu.PetType.NONE) {
         this.despawnPetModel(var2.getUniqueId());
         (new BukkitRunnable() {
            public void run() {
               if (var2.isOnline()) {
                  EdgeMenu.this.spawnPetModel(var2, var3);
               }
            }
         }).runTaskLater(this, 6L);
      }
   }

   public static boolean isUlasimSignText(String var0) {
      if (var0 == null) {
         return false;
      } else {
         String var1 = ChatColor.stripColor(var0).trim().toLowerCase(Locale.ROOT);
         var1 = var1.replace('ı', 'i')
            .replace('İ', 'i')
            .replace('ş', 's')
            .replace('Ş', 's')
            .replace('ğ', 'g')
            .replace('Ğ', 'g')
            .replace('ü', 'u')
            .replace('Ü', 'u')
            .replace('ö', 'o')
            .replace('Ö', 'o')
            .replace('ç', 'c')
            .replace('Ç', 'c');
         var1 = var1.replace("[", "").replace("]", "");
         return var1.contains("ulasim");
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onSignChange(SignChangeEvent var1) {
      boolean var2 = false;
      boolean var3 = false;
      boolean var4 = false;
      boolean var5 = false;
      boolean var6 = false;
      boolean var7 = false;

      for (int var8 = 0; var8 < 4; var8++) {
         String var9 = var1.getLine(var8);
         if (var9 != null) {
            String var10 = ChatColor.stripColor(var9)
               .trim()
               .toLowerCase(Locale.ROOT)
               .replace('ı', 'i')
               .replace('İ', 'i')
               .replace('ş', 's')
               .replace('Ş', 's')
               .replace('ğ', 'g')
               .replace('Ğ', 'g')
               .replace('ü', 'u')
               .replace('Ü', 'u')
               .replace('ö', 'o')
               .replace('Ö', 'o')
               .replace('ç', 'c')
               .replace('Ç', 'c');
            String var11 = var10.replace("[", "").replace("]", "");
            if (var11.contains("asansor") || var11.contains("elevator") || var11.contains("lift")) {
               var2 = true;
            } else if (var11.contains("afk") || var11.contains("afkhavuzu")) {
               var3 = true;
            } else if (var11.contains("takim") || var11.contains("klan") || var11.contains("team")) {
               var4 = true;
            } else if (var11.contains("site") || var11.contains("web")) {
               var5 = true;
            } else if (var11.contains("ulasim")) {
               var6 = true;
            } else if (var11.contains("lobi") || var11.contains("lobby") || var11.contains("hub")) {
               var7 = true;
            }

            var1.setLine(var8, ChatColor.translateAlternateColorCodes('&', var9));
         }
      }

      if (var6) {
         Player var14 = var1.getPlayer();
         var var15 = this.playerTravelPoints.computeIfAbsent(var14.getUniqueId(), var0 -> new ArrayList<>());
         if (var15.size() >= 3) {
            var1.setCancelled(true);
            var14.sendMessage(
               ChatColor.translateAlternateColorCodes(
                  '&',
                  "&x&6&3&6&6&F&1✦ &c✖ En fazla 3 adet [ULAŞIM] noktası oluşturabilirsiniz! (3/3)\n&7Yeni bir nokta oluşturmak için önce eski bir ulaşım tabelanızı kırmalısınız veya menüden silmelisiniz."
               )
            );
            var14.playSound(var1.getBlock().getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
            return;
         }

         String var16 = null;

         for (int var17 = 0; var17 < 4; var17++) {
            String var12 = var1.getLine(var17);
            if (var12 != null && !var12.trim().isEmpty() && !isUlasimSignText(var12)) {
               var16 = ChatColor.stripColor(var12).trim();
               break;
            }
         }

         if (var16 == null) {
            for (int var18 = 0; var18 < 4; var18++) {
               String var20 = var1.getLine(var18);
               if (var20 != null && !var20.trim().isEmpty() && isUlasimSignText(var20)) {
                  String var13 = ChatColor.stripColor(var20).replaceAll("(?i)\\[?ula[sş][iıİI]m\\]?", "").trim();
                  if (!var13.isEmpty()) {
                     var16 = var13;
                     break;
                  }
               }
            }
         }

         if (var16 == null || var16.trim().isEmpty()) {
            var16 = "Nokta #" + (var15.size() + 1);
         }

         if (var16.length() > 16) {
            var16 = var16.substring(0, 16);
         }

         var1.setLine(0, ChatColor.translateAlternateColorCodes('&', "&6&l[ULAŞIM]"));
         var1.setLine(1, ChatColor.translateAlternateColorCodes('&', "&e" + var16));
         var1.setLine(2, ChatColor.translateAlternateColorCodes('&', "&7" + var14.getName()));
         var1.setLine(3, ChatColor.translateAlternateColorCodes('&', "&a✔ " + (var15.size() + 1) + "/3 Aktif"));
         Location var19 = var1.getBlock().getLocation().add(0.5, 0.0, 0.5);
         var19.setYaw(var14.getLocation().getYaw());
         var19.setPitch(var14.getLocation().getPitch());
         EdgeMenu.TravelPoint var21 = new EdgeMenu.TravelPoint(var14.getUniqueId(), (String)var16, var19, var1.getBlock());
         var15.add(var21);
         this.saveClaims();
         var14.sendTitle(ChatColor.GOLD + "[ULAŞIM] Kaydedildi", ChatColor.YELLOW + var16 + ChatColor.GRAY + " (Menüye Eklendi)", 10, 40, 10);
         var14.sendMessage(
            ChatColor.translateAlternateColorCodes(
               '&', "&x&6&3&6&6&F&1✦ &a[ULAŞIM] noktası başarıyla kaydedildi! &e(&f" + var16 + "&e, Kayıtlı: &a" + var15.size() + "/3&e)"
            )
         );
         var14.playSound(var1.getBlock().getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 2.0F);
      } else if (var7) {
         var1.setLine(0, ChatColor.translateAlternateColorCodes('&', "&b&l[LOBİ]"));
         var1.setLine(1, ChatColor.translateAlternateColorCodes('&', "&7Hub Sunucusu"));
         var1.setLine(2, ChatColor.translateAlternateColorCodes('&', "&aMerkezi Geçiş"));
         var1.setLine(3, ChatColor.translateAlternateColorCodes('&', "&e▶ Tıkla: Geç"));
         var1.getPlayer().sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &aLobi tabelası oluşturuldu!"));
         var1.getPlayer().playSound(var1.getBlock().getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 2.0F);
      } else if (var2) {
         var1.setLine(0, ChatColor.translateAlternateColorCodes('&', "&1&l[ASANSÖR]"));
         var1.setLine(1, ChatColor.translateAlternateColorCodes('&', "&7Sağ: &a▲ Yukarı"));
         var1.setLine(2, ChatColor.translateAlternateColorCodes('&', "&7Shift+Sağ: &c▼ Aşağı"));
         var1.setLine(3, ChatColor.translateAlternateColorCodes('&', "&8Kat Y: " + var1.getBlock().getY()));
         var1.getPlayer()
            .sendMessage(
               ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &aAsansör tabelası oluşturuldu! &7(Kat Y: " + var1.getBlock().getY() + ")")
            );
         var1.getPlayer().playSound(var1.getBlock().getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 2.0F);
      } else if (var3) {
         var1.setLine(0, ChatColor.translateAlternateColorCodes('&', "&e&l[AFK HAVUZU]"));
         var1.setLine(1, ChatColor.translateAlternateColorCodes('&', "&aOtomatik Puan"));
         var1.setLine(2, ChatColor.translateAlternateColorCodes('&', "&b+10 EdgePuan"));
         var1.setLine(3, ChatColor.translateAlternateColorCodes('&', "&e▶ Tıkla: Işınlan"));
         var1.getPlayer().sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &aAFK Havuzu tabelası oluşturuldu!"));
         var1.getPlayer().playSound(var1.getBlock().getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 2.0F);
      } else if (var4) {
         var1.setLine(0, ChatColor.translateAlternateColorCodes('&', "&b&l[TAKIM PANELİ]"));
         var1.setLine(1, ChatColor.translateAlternateColorCodes('&', "&7Klan & Takımlar"));
         var1.setLine(2, ChatColor.translateAlternateColorCodes('&', "&aYönetim & Banka"));
         var1.setLine(3, ChatColor.translateAlternateColorCodes('&', "&e▶ Tıkla: Menü"));
         var1.getPlayer().sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &aTakım Paneli tabelası oluşturuldu!"));
         var1.getPlayer().playSound(var1.getBlock().getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 2.0F);
      } else if (var5) {
         var1.setLine(0, ChatColor.translateAlternateColorCodes('&', "&6&l[WEB SİTESİ]"));
         var1.setLine(1, ChatColor.translateAlternateColorCodes('&', "&e" + CFG("sunucu-adresi", "oyna.ornek.com") + ""));
         var1.setLine(2, ChatColor.translateAlternateColorCodes('&', "&aMağaza & Sıralama"));
         var1.setLine(3, ChatColor.translateAlternateColorCodes('&', "&e▶ Tıkla: Aç"));
         var1.getPlayer().sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &aWeb Sitesi tabelası oluşturuldu!"));
         var1.getPlayer().playSound(var1.getBlock().getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 2.0F);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onSignClick(PlayerInteractEvent var1) {
      if (var1.getAction() == Action.RIGHT_CLICK_BLOCK) {
         Block var2 = var1.getClickedBlock();
         if (var2 != null && var2.getState() instanceof Sign) {
            Sign var3 = (Sign)var2.getState();
            Player var4 = var1.getPlayer();
            StringBuilder var5 = new StringBuilder();

            for (String var9 : var3.getLines()) {
               var5.append(ChatColor.stripColor(var9).toLowerCase(Locale.ROOT)).append(" ");
            }

            String var19 = var5.toString();
            if (var19.contains("[asansor]")
               || var19.contains("[asansör]")
               || var19.contains("[elevator]")
               || var19.contains("[lift]")
               || var19.contains("asansör")
               || var19.contains("asansor")) {
               var1.setCancelled(true);
               boolean var24 = var4.isSneaking();
               World var27 = var2.getWorld();
               int var30 = var2.getX();
               int var33 = var2.getY();
               int var35 = var2.getZ();
               if (var24) {
                  int var36 = var27.getMinHeight();
                  boolean var38 = false;

                  for (int var14 = var33 - 1; var14 >= var36; var14--) {
                     Block var15 = var27.getBlockAt(var30, var14, var35);
                     if (var15.getState() instanceof Sign) {
                        Sign var16 = (Sign)var15.getState();
                        String var17 = (var16.getLine(0) + " " + var16.getLine(1)).toLowerCase();
                        if (var17.contains("asansor") || var17.contains("asansör") || var17.contains("elevator") || var17.contains("lift")) {
                           Location var18 = var15.getLocation().add(0.5, 0.0, 0.5);
                           var18.setYaw(var4.getLocation().getYaw());
                           var18.setPitch(var4.getLocation().getPitch());
                           var4.teleport(var18);
                           var4.playSound(var4.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0F, 1.2F);
                           var4.sendTitle(ChatColor.RED + "▼ AŞAĞI KAT", ChatColor.GRAY + "Kat Y: " + var14, 5, 20, 5);
                           var38 = true;
                           break;
                        }
                     }
                  }

                  if (!var38) {
                     var4.sendMessage(ChatColor.RED + "Aşağıda başka bir asansör katı bulunamadı!");
                     var4.playSound(var4.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                  }
               } else {
                  int var37 = var27.getMaxHeight();
                  boolean var39 = false;

                  for (int var40 = var33 + 1; var40 <= var37; var40++) {
                     Block var41 = var27.getBlockAt(var30, var40, var35);
                     if (var41.getState() instanceof Sign) {
                        Sign var42 = (Sign)var41.getState();
                        String var43 = (var42.getLine(0) + " " + var42.getLine(1)).toLowerCase();
                        if (var43.contains("asansor") || var43.contains("asansör") || var43.contains("elevator") || var43.contains("lift")) {
                           Location var44 = var41.getLocation().add(0.5, 0.0, 0.5);
                           var44.setYaw(var4.getLocation().getYaw());
                           var44.setPitch(var4.getLocation().getPitch());
                           var4.teleport(var44);
                           var4.playSound(var4.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0F, 1.2F);
                           var4.sendTitle(ChatColor.GREEN + "▲ YUKARI KAT", ChatColor.GRAY + "Kat Y: " + var40, 5, 20, 5);
                           var39 = true;
                           break;
                        }
                     }
                  }

                  if (!var39) {
                     var4.sendMessage(ChatColor.RED + "Yukarıda başka bir asansör katı bulunamadı!");
                     var4.playSound(var4.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                  }
               }
            } else if (isUlasimSignText(var19)) {
               var1.setCancelled(true);
               var var23 = this.playerTravelPoints.computeIfAbsent(var4.getUniqueId(), var0 -> new ArrayList<>());
               boolean var26 = false;

               for (EdgeMenu.TravelPoint var10 : (Iterable<EdgeMenu.TravelPoint>) (Iterable<?>) (var23)) {
                  if (var10.world.equalsIgnoreCase(var2.getWorld().getName())
                     && var10.blockX == var2.getX()
                     && var10.blockY == var2.getY()
                     && var10.blockZ == var2.getZ()) {
                     var26 = true;
                     break;
                  }
               }

               if (!var26 && var23.size() < 3) {
                  String var29 = null;

                  for (String var13 : var3.getLines()) {
                     if (var13 != null && !var13.trim().isEmpty() && !isUlasimSignText(var13)) {
                        var29 = ChatColor.stripColor(var13).trim();
                        break;
                     }
                  }

                  if (var29 == null || var29.trim().isEmpty()) {
                     var29 = "Nokta #" + (var23.size() + 1);
                  }

                  if (var29.length() > 16) {
                     var29 = var29.substring(0, 16);
                  }

                  var3.setLine(0, ChatColor.translateAlternateColorCodes('&', "&6&l[ULAŞIM]"));
                  var3.setLine(1, ChatColor.translateAlternateColorCodes('&', "&e" + var29));
                  var3.setLine(2, ChatColor.translateAlternateColorCodes('&', "&7" + var4.getName()));
                  var3.setLine(3, ChatColor.translateAlternateColorCodes('&', "&a✔ " + (var23.size() + 1) + "/3 Aktif"));
                  var3.update(true);
                  Location var32 = var2.getLocation().add(0.5, 0.0, 0.5);
                  var32.setYaw(var4.getLocation().getYaw());
                  var32.setPitch(var4.getLocation().getPitch());
                  EdgeMenu.TravelPoint var34 = new EdgeMenu.TravelPoint(var4.getUniqueId(), (String)var29, var32, var2);
                  var23.add(var34);
                  this.saveClaims();
                  var4.sendTitle(ChatColor.GOLD + "[ULAŞIM] Kaydedildi", ChatColor.YELLOW + var29 + ChatColor.GRAY + " (Menüye Eklendi)", 10, 40, 10);
                  var4.sendMessage(
                     ChatColor.translateAlternateColorCodes(
                        '&', "&x&6&3&6&6&F&1✦ &a[ULAŞIM] noktası kaydedildi ve menüye eklendi! &e(&f" + var29 + "&e, Kayıtlı: &a" + var23.size() + "/3&e)"
                     )
                  );
                  var4.playSound(var2.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 2.0F);
               }

               this.openQuickTravelGUI(var4);
            } else if (var19.contains("[lobi]") || var19.contains("[lobby]") || var19.contains("[hub]")) {
               var1.setCancelled(true);
               this.sendPlayerToServer(var4, "lobby");
               var4.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &eLobi sunucusuna aktarılıyorsunuz..."));
            } else if (!var19.contains("[kitpvp]") && !var19.contains("[pvp]") && !var19.contains("[edgepvp]")) {
               if (var19.contains("[afk]") || var19.contains("afk havuzu") || var19.contains("[afkhavuzu]")) {
                  var1.setCancelled(true);
                  World var22 = Bukkit.getWorld("afk");
                  if (var22 != null) {
                     var4.teleport(new Location(var22, 0.5, 65.0, 0.5, 0.0F, 0.0F));
                  } else {
                     var4.performCommand("warp afk");
                  }

                  var4.sendMessage(
                     ChatColor.translateAlternateColorCodes(
                        '&', "&x&6&3&6&6&F&1✦ &aAFK Havuzuna ışınlandınız! Her 30 saniyede &b+10 EdgePuan &akazanacaksınız."
                     )
                  );
                  var4.playSound(var4.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0F, 1.2F);
               } else if (var19.contains("[menu]") || var19.contains("[menü]")) {
                  var1.setCancelled(true);
                  this.openMainMenu(var4);
               } else if (var19.contains("[takim]") || var19.contains("[klan]") || var19.contains("[team]")) {
                  var1.setCancelled(true);
                  this.openTeamGUI(var4);
               } else if (var19.contains("[site]") || var19.contains("[web]")) {
                  var1.setCancelled(true);
                  var4.performCommand("site");
               } else if (var19.contains("[rtp]")) {
                  var1.setCancelled(true);
                  var4.performCommand("rtp");
               } else if (var19.contains("[kasa]") || var19.contains("[kasalar]")) {
                  var1.setCancelled(true);
                  var4.performCommand("warp kasa");
               } else if (var19.contains("[borsa]")) {
                  var1.setCancelled(true);
                  this.openStocksGUI(var4);
               } else if (var19.contains("[pet]") || var19.contains("[petler]")) {
                  var1.setCancelled(true);
                  this.openPetGUI(var4);
               } else if (var19.contains("[gorev]") || var19.contains("[görev]") || var19.contains("[quests]")) {
                  var1.setCancelled(true);
                  this.openQuestsMainMenu(var4);
               } else if (var19.contains("[cop]") || var19.contains("[çöp]") || var19.contains("[trash]")) {
                  var1.setCancelled(true);
                  Inventory var21 = Bukkit.createInventory(
                     null, 27, ChatColor.translateAlternateColorCodes('&', "&8&l\ud83d\uddd1️ ÇÖP KUTUSU (Eşyalar Silinir)")
                  );
                  var4.openInventory(var21);
                  var4.playSound(var4.getLocation(), Sound.BLOCK_CHEST_OPEN, 1.0F, 1.0F);
               } else if (var19.contains("[tamir]") || var19.contains("[repair]")) {
                  var1.setCancelled(true);
                  ItemStack var20 = var4.getInventory().getItemInMainHand();
                  if (var20 == null || var20.getType() == Material.AIR || !(var20.getItemMeta() instanceof Damageable)) {
                     var4.sendMessage(ChatColor.RED + "Elinizde tamir edilebilir bir eşya yok!");
                     return;
                  }

                  Damageable var25 = (Damageable)var20.getItemMeta();
                  if (var25.getDamage() == 0) {
                     var4.sendMessage(ChatColor.YELLOW + "Bu eşyanın canı zaten dolu!");
                     return;
                  }

                  var25.setDamage(0);
                  var20.setItemMeta(var25);
                  var4.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &aEşyanız başarıyla tamir edildi!"));
                  var4.playSound(var4.getLocation(), Sound.BLOCK_ANVIL_USE, 1.0F, 1.2F);
               } else if (var19.contains("[gecegorus]") || var19.contains("[nv]")) {
                  var1.setCancelled(true);
                  this.toggleNightVision(var4);
               } else if (var19.contains("[rehber]") || var19.contains("[kitap]")) {
                  var1.setCancelled(true);
                  this.openGuideBook(var4);
               }
            } else {
               var1.setCancelled(true);
               this.sendPlayerToServer(var4, "kitpvp");
               var4.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &cEdgePVP (PvP Sunucusu) sunucusuna aktarılıyorsunuz..."));
            }
         }
      }
   }

   public void openCosmeticsGUI(Player var1) {
      Inventory var2 = Bukkit.createInventory(null, 45, ChatColor.translateAlternateColorCodes('&', "&8&l\ud83c\udfad ORIGIN EDGE - KOZMETİKLER"));
      ItemStack var3 = this.createItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);

      for (int var4 = 0; var4 < 45; var4++) {
         var2.setItem(var4, var3);
      }

      EdgeMenu.KillEffect var8 = this.activeKillEffects.getOrDefault(var1.getUniqueId(), EdgeMenu.KillEffect.LIGHTNING);
      EdgeMenu.ArrowTrail var5 = this.activeArrowTrails.getOrDefault(var1.getUniqueId(), EdgeMenu.ArrowTrail.FLAME);
      EdgeMenu.WingType var6 = this.activeWings.getOrDefault(var1.getUniqueId(), EdgeMenu.WingType.NONE);
      var var7 = this.ownedWings.computeIfAbsent(var1.getUniqueId(), var0 -> ConcurrentHashMap.newKeySet());
      var2.setItem(
         4,
         this.createItem(
            Material.NETHER_STAR,
            "&d&l\ud83c\udfad Kozmetik & Kanat Paneli",
            Arrays.asList(
               "&7Sunucu içi öldürme efektleri, ok izleri",
               "&7ve efsanevi kanat parçacık efektleri.",
               "",
               "&7● Mevcut EdgePuan: &b" + this.getPlaceholder(var1, "%playerpoints_points%") + " EP"
            )
         )
      );
      var2.setItem(
         10,
         this.createItem(
            Material.LIGHTNING_ROD,
            "&e&l⚡ Şimşek Öldürme Efekti",
            Arrays.asList(
               "&7Rakip katledildiğinde şimşek çakar.",
               "",
               "&7Durum: " + (var8 == EdgeMenu.KillEffect.LIGHTNING ? "&a[SEÇİLİ]" : "&7[Seç]"),
               "&e▶ Tıkla: &fSeç"
            )
         )
      );
      var2.setItem(
         11,
         this.createItem(
            Material.REDSTONE,
            "&c&l\ud83e\ude78 Kan Patlaması Efekti",
            Arrays.asList(
               "&7Rakip katledildiğinde kan parçacıkları saçılır.",
               "",
               "&7Durum: " + (var8 == EdgeMenu.KillEffect.BLOOD ? "&a[SEÇİLİ]" : "&7[Seç]"),
               "&e▶ Tıkla: &fSeç"
            )
         )
      );
      var2.setItem(
         12,
         this.createItem(
            Material.FIREWORK_ROCKET,
            "&d&l\ud83c\udf86 Havai Fişek Efekti",
            Arrays.asList(
               "&7Rakip katledildiğinde zafer fişeği patlar.",
               "",
               "&7Durum: " + (var8 == EdgeMenu.KillEffect.FIREWORK ? "&a[SEÇİLİ]" : "&7[Seç]"),
               "&e▶ Tıkla: &fSeç"
            )
         )
      );
      var2.setItem(
         14,
         this.createItem(
            Material.BLAZE_POWDER,
            "&6&l\ud83d\udd25 Alevli Ok İzi",
            Arrays.asList(
               "&7Fırlattığınız okların arkasında alev izi kalır.",
               "",
               "&7Durum: " + (var5 == EdgeMenu.ArrowTrail.FLAME ? "&a[SEÇİLİ]" : "&7[Seç]"),
               "&e▶ Tıkla: &fSeç"
            )
         )
      );
      var2.setItem(
         15,
         this.createItem(
            Material.EXPERIENCE_BOTTLE,
            "&b&l✨ Büyü Rünü Ok İzi",
            Arrays.asList(
               "&7Fırlattığınız okların arkasında büyü parıltıları kalır.",
               "",
               "&7Durum: " + (var5 == EdgeMenu.ArrowTrail.ENCHANT ? "&a[SEÇİLİ]" : "&7[Seç]"),
               "&e▶ Tıkla: &fSeç"
            )
         )
      );
      var2.setItem(
         16,
         this.createItem(
            Material.CYAN_DYE,
            "&a&l\ud83c\udf08 Gökkuşağı Ok İzi",
            Arrays.asList(
               "&7Fırlattığınız okların arkasında renkli partiküller süzülür.",
               "",
               "&7Durum: " + (var5 == EdgeMenu.ArrowTrail.RAINBOW ? "&a[SEÇİLİ]" : "&7[Seç]"),
               "&e▶ Tıkla: &fSeç"
            )
         )
      );
      var2.setItem(
         28,
         this.createWingItem(
            Material.SCULK_CATALYST,
            EdgeMenu.WingType.WARDEN,
            "&3&l\ud83c\udf0c Warden Kanatları",
            "&7Antik Şehir derinliklerinden gelen Sculk ruhu kanatları.",
            var7,
            var6
         )
      );
      var2.setItem(
         29,
         this.createWingItem(
            Material.DRAGON_BREATH,
            EdgeMenu.WingType.DRAGON,
            "&5&l\ud83d\udc09 Ejderha Kanatları",
            "&7Ender Ejderhasının mor aleviyle parlayan devasa kanatlar.",
            var7,
            var6
         )
      );
      var2.setItem(
         30,
         this.createWingItem(
            Material.FEATHER, EdgeMenu.WingType.ANGEL, "&f&l\ud83d\udc7c Melek Kanatları", "&7Kutsal parıltılar yayan saf beyaz melek kanatları.", var7, var6
         )
      );
      var2.setItem(
         31,
         this.createWingItem(
            Material.AMETHYST_SHARD,
            EdgeMenu.WingType.LIGHTNING,
            "&b&l⚡ Yıldırım Kanatları",
            "&7Fırtına kıvılcımları ve ruh alevleriyle parlayan elektrik kanatları.",
            var7,
            var6
         )
      );
      var2.setItem(
         32,
         this.createWingItem(
            Material.MAGMA_CREAM,
            EdgeMenu.WingType.DEMON,
            "&4&l\ud83e\ude78 İblis Kanatları",
            "&7Nether lavları ve kızıl alevlerden doğan cehennem kanatları.",
            var7,
            var6
         )
      );
      var2.setItem(36, this.createItem(Material.ARROW, "&c&l◀ Ana Menüye Dön", Arrays.asList("&7Menüye geri döner.")));
      var2.setItem(40, this.createItem(Material.BARRIER, "&c&l✖ Tüm Efekt & Kanatları Kapat", Arrays.asList("&7Tüm aktif kozmetikleri ve kanatları kapatır.")));
      var2.setItem(
         44, this.createItem(Material.SUNFLOWER, "&e&l⭐ Mağazadan Puan Al", Arrays.asList("&7Kanat almak için EdgePuan yükleyin.", "&e▶ Tıkla: /site"))
      );
      var1.openInventory(var2);
      var1.playSound(var1.getLocation(), Sound.ITEM_ARMOR_EQUIP_GENERIC, 1.0F, 1.0F);
   }

   private ItemStack createWingItem(Material var1, EdgeMenu.WingType var2, String var3, String var4, Set<EdgeMenu.WingType> var5, EdgeMenu.WingType var6) {
      boolean var7 = var5.contains(var2);
      boolean var8 = var6 == var2;
      ArrayList var9 = new ArrayList();
      var9.add(ChatColor.translateAlternateColorCodes('&', var4));
      var9.add("");
      var9.add(ChatColor.translateAlternateColorCodes('&', "&7● Fiyat: &b5.000 EdgePuan"));
      var9.add(ChatColor.translateAlternateColorCodes('&', "&7● Sahip Olma: " + (var7 ? "&a[✔ SAHİPSİNİZ]" : "&c[✖ SAHİP DEĞİLSİNİZ]")));
      var9.add(ChatColor.translateAlternateColorCodes('&', "&7● Durum: " + (var8 ? "&a[● AKTİF / TAKILI]" : "&7[○ TAKILI DEĞİL]")));
      var9.add("");
      if (var7) {
         var9.add(ChatColor.translateAlternateColorCodes('&', var8 ? "&c▶ Tıkla: &fKanatları Çıkar" : "&a▶ Tıkla: &fKanatları Tak"));
      } else {
         var9.add(ChatColor.translateAlternateColorCodes('&', "&e▶ Tıkla: &f5.000 EdgePuan ile Satın Al & Tak"));
      }

      return this.createItem(var1, var3, var9);
   }

   public void handleWingSelection(Player var1, EdgeMenu.WingType var2) {
      UUID var3 = var1.getUniqueId();
      var var4 = this.ownedWings.computeIfAbsent(var3, var0 -> ConcurrentHashMap.newKeySet());
      if (var4.contains(var2)) {
         if (this.activeWings.get(var3) == var2) {
            this.activeWings.remove(var3);
            var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &c" + var2.title + " &7çıkarıldı."));
            var1.playSound(var1.getLocation(), Sound.ENTITY_ITEM_BREAK, 1.0F, 1.0F);
         } else {
            this.activeWings.put(var3, var2);
            var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &a" + var2.title + " &7sırtınıza takıldı!"));
            var1.playSound(var1.getLocation(), Sound.ITEM_ARMOR_EQUIP_ELYTRA, 1.0F, 1.2F);
         }
      } else {
         int var5 = 0;

         try {
            String var6 = this.getPlaceholder(var1, "%playerpoints_points%");
            if (var6 != null && !var6.isEmpty()) {
               var5 = Integer.parseInt(var6.replace(",", ""));
            }
         } catch (Exception var8) {
         }

         if (var5 >= 5000) {
            try {
               Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "points take " + var1.getName() + " 5000");
            } catch (Exception var7) {
            }

            var4.add(var2);
            this.activeWings.put(var3, var2);
            this.saveClaims();
            this.saveDuelStats();
            var1.sendMessage(
               ChatColor.translateAlternateColorCodes(
                  '&', "&x&6&3&6&6&F&1✦ &aTebrikler! &e" + var2.title + " &a5.000 EdgePuan karşılığında satın alındı ve takıldı!"
               )
            );
            var1.playSound(var1.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.2F);
         } else {
            var1.sendMessage(
               ChatColor.translateAlternateColorCodes(
                  '&', "&x&6&3&6&6&F&1✦ &cYetersiz EdgePuan! Kanat satın almak için &e5.000 EdgePuan &cgereklidir. (Mevcut: &e" + var5 + " EP&c)"
               )
            );
            var1.playSound(var1.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
         }
      }

      this.openCosmeticsGUI(var1);
   }

   public void startWingsParticleEngine() {
      (new BukkitRunnable() {
         public void run() {
            for (Entry var2 : EdgeMenu.this.activeWings.entrySet()) {
               Player var3 = Bukkit.getPlayer((UUID)var2.getKey());
               if (var3 != null && var3.isOnline() && var2.getValue() != EdgeMenu.WingType.NONE) {
                  EdgeMenu.this.renderWings(var3, (EdgeMenu.WingType)var2.getValue());
               }
            }
         }
      }).runTaskTimer(this, 10L, 2L);
   }

   private void renderWings(Player var1, EdgeMenu.WingType var2) {
      Location var3 = var1.getLocation();
      World var4 = var3.getWorld();
      if (var4 != null) {
         float var5 = var3.getYaw();
         double var6 = Math.toRadians(var5);
         double var8 = Math.sin(var6);
         double var10 = Math.cos(var6);
         double var12 = var3.getX();
         double var14 = var3.getY() + 0.95;
         double var16 = var3.getZ();
         double var18 = 0.28;
         double var20 = var12 + var8 * var18;
         double var22 = var16 - var10 * var18;
         double[][] var24 = new double[][]{
            {0.12, 0.05, 0.02},
            {0.2, 0.2, 0.03},
            {0.3, 0.38, 0.05},
            {0.45, 0.58, 0.08},
            {0.65, 0.82, 0.11},
            {0.9, 1.05, 0.15},
            {1.15, 1.25, 0.2},
            {1.4, 1.4, 0.25},
            {1.65, 1.5, 0.3},
            {1.85, 1.4, 0.32},
            {1.7, 1.1, 0.27},
            {1.45, 0.8, 0.22},
            {1.2, 0.5, 0.17},
            {0.95, 0.2, 0.12},
            {0.5, 0.28, 0.07},
            {0.75, 0.42, 0.11},
            {1.0, 0.55, 0.15},
            {1.25, 0.68, 0.19},
            {0.35, -0.1, 0.04},
            {0.6, -0.05, 0.08},
            {0.85, 0.0, 0.11},
            {1.1, -0.05, 0.14},
            {0.45, -0.28, 0.05},
            {0.7, -0.32, 0.08},
            {0.95, -0.38, 0.11}
         };

         for (double[] var28 : var24) {
            double var29 = var28[0];
            double var31 = var28[1];
            double var33 = var28[2];
            double var35 = var20 + var10 * var29 + var8 * var33;
            double var37 = var22 + var8 * var29 - var10 * var33;
            double var39 = var14 + var31;
            double var41 = var20 - var10 * var29 + var8 * var33;
            double var43 = var22 - var8 * var29 - var10 * var33;
            double var45 = var14 + var31;
            this.spawnWingParticle(var4, var35, var39, var37, var2);
            this.spawnWingParticle(var4, var41, var45, var43, var2);
         }
      }
   }

   private void spawnUniversalParticle(World var1, Location var2, Particle var3, double var4, Object var6) {
      try {
         var1.spawnParticle(var3, var2, 1, 0.0, 0.0, 0.0, var4, var6, true);
      } catch (Exception var10) {
         try {
            var1.spawnParticle(var3, var2, 1, 0.0, 0.0, 0.0, var4, var6);
         } catch (Exception var9) {
         }
      }
   }

   private void spawnWingParticle(World var1, double var2, double var4, double var6, EdgeMenu.WingType var8) {
      Location var9 = new Location(var1, var2, var4, var6);
      switch (var8) {
         case WARDEN:
            this.spawnUniversalParticle(var1, var9, Particle.SOUL_FIRE_FLAME, 0.0, null);
            this.spawnUniversalParticle(var1, var9, Particle.SCULK_SOUL, 0.0, null);
            this.spawnUniversalParticle(var1, var9, Particle.DUST, 0.0, new DustOptions(Color.fromRGB(0, 230, 255), 1.5F));
            break;
         case DRAGON:
            this.spawnUniversalParticle(var1, var9, Particle.DRAGON_BREATH, 0.01, null);
            this.spawnUniversalParticle(var1, var9, Particle.PORTAL, 0.04, null);
            this.spawnUniversalParticle(var1, var9, Particle.DUST, 0.0, new DustOptions(Color.fromRGB(200, 30, 255), 1.5F));
            break;
         case ANGEL:
            this.spawnUniversalParticle(var1, var9, Particle.END_ROD, 0.0, null);
            this.spawnUniversalParticle(var1, var9, Particle.FIREWORK, 0.02, null);
            this.spawnUniversalParticle(var1, var9, Particle.DUST, 0.0, new DustOptions(Color.fromRGB(255, 255, 255), 1.5F));
            break;
         case LIGHTNING:
            this.spawnUniversalParticle(var1, var9, Particle.SOUL_FIRE_FLAME, 0.0, null);
            this.spawnUniversalParticle(var1, var9, Particle.ELECTRIC_SPARK, 0.0, null);
            this.spawnUniversalParticle(var1, var9, Particle.ENCHANTED_HIT, 0.05, null);
            break;
         case DEMON:
            this.spawnUniversalParticle(var1, var9, Particle.FLAME, 0.0, null);
            this.spawnUniversalParticle(var1, var9, Particle.LAVA, 0.0, null);
            this.spawnUniversalParticle(var1, var9, Particle.DUST, 0.0, new DustOptions(Color.fromRGB(255, 20, 20), 1.5F));
      }
   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onCosmeticKill(EntityDeathEvent var1) {
      Player var2 = var1.getEntity().getKiller();
      if (var2 != null) {
         EdgeMenu.KillEffect var3 = this.activeKillEffects.getOrDefault(var2.getUniqueId(), EdgeMenu.KillEffect.LIGHTNING);
         Location var4 = var1.getEntity().getLocation();
         if (var3 == EdgeMenu.KillEffect.LIGHTNING) {
            var4.getWorld().strikeLightningEffect(var4);
         } else if (var3 == EdgeMenu.KillEffect.BLOOD) {
            var4.getWorld().spawnParticle(Particle.DUST, var4.add(0.0, 1.0, 0.0), 30, 0.4, 0.4, 0.4, new DustOptions(Color.RED, 2.0F));
            var4.getWorld().playSound(var4, Sound.ENTITY_ZOMBIE_BREAK_WOODEN_DOOR, 1.0F, 0.8F);
         } else if (var3 == EdgeMenu.KillEffect.FIREWORK) {
            var4.getWorld().spawnParticle(Particle.FIREWORK, var4.add(0.0, 1.5, 0.0), 40, 0.5, 0.5, 0.5, 0.1);
            var4.getWorld().playSound(var4, Sound.ENTITY_FIREWORK_ROCKET_BLAST, 1.0F, 1.2F);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onArrowLaunch(ProjectileLaunchEvent var1) {
      if (var1.getEntity() instanceof Arrow && var1.getEntity().getShooter() instanceof Player) {
         Player var2 = (Player)var1.getEntity().getShooter();
         final Arrow var3 = (Arrow)var1.getEntity();
         final EdgeMenu.ArrowTrail var4 = this.activeArrowTrails.getOrDefault(var2.getUniqueId(), EdgeMenu.ArrowTrail.FLAME);
         if (var4 == EdgeMenu.ArrowTrail.NONE) {
            return;
         }

         (new BukkitRunnable() {
            public void run() {
               if (!var3.isDead() && !var3.isOnGround() && var3.isValid()) {
                  Location var1x = var3.getLocation();
                  if (var4 == EdgeMenu.ArrowTrail.FLAME) {
                     var3.getWorld().spawnParticle(Particle.FLAME, var1x, 2, 0.02, 0.02, 0.02, 0.01);
                  } else if (var4 == EdgeMenu.ArrowTrail.ENCHANT) {
                     var3.getWorld().spawnParticle(Particle.ENCHANT, var1x, 4, 0.05, 0.05, 0.05, 0.05);
                  } else if (var4 == EdgeMenu.ArrowTrail.RAINBOW) {
                     var3.getWorld().spawnParticle(Particle.DUST, var1x, 3, 0.05, 0.05, 0.05, new DustOptions(Color.FUCHSIA, 1.5F));
                  }
               } else {
                  this.cancel();
               }
            }
         }).runTaskTimer(this, 1L, 1L);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onWeaponLevelingKill(EntityDeathEvent var1) {
      Player var2 = var1.getEntity().getKiller();
      if (var2 != null) {
         ItemStack var3 = var2.getInventory().getItemInMainHand();
         if (var3 != null && var3.getType() != Material.AIR) {
            String var4 = var3.getType().name();
            if (var4.contains("_SWORD") || var4.contains("_AXE") || var4.contains("BOW")) {
               ItemMeta var5 = var3.getItemMeta();
               if (var5 != null) {
                  ArrayList var6 = var5.hasLore() ? new ArrayList(var5.getLore()) : new ArrayList();
                  int var7 = 1;
                  int var8 = 0;
                  int var9 = 200;
                  int var10 = -1;

                  for (int var11 = 0; var11 < var6.size(); var11++) {
                     String var12 = ChatColor.stripColor((String)var6.get(var11));
                     if (var12.contains("Silah Seviyesi:")) {
                        try {
                           String[] var13 = var12.split("Seviyesi:")[1].trim().split(" ");
                           var7 = Integer.parseInt(var13[0].replace("⭐", ""));
                        } catch (Exception var16) {
                        }

                        var10 = var11;
                        break;
                     }
                  }

                  int var18 = var1.getEntity() instanceof Player ? 50 : 10;
                  var8 += var18;
                  if (var10 != -1) {
                     try {
                        String var19 = ChatColor.stripColor((String)var6.get(var10 + 1));
                        if (var19.contains("XP:")) {
                           String[] var21 = var19.split("XP:")[1].trim().split("/");
                           var8 = Integer.parseInt(var21[0].trim()) + var18;
                           var9 = Integer.parseInt(var21[1].trim());
                        }
                     } catch (Exception var15) {
                     }
                  }

                  if (var8 >= var9 && var7 < 5) {
                     var7++;
                     var8 = 0;
                     var9 = var7 * 300;
                     var2.sendTitle(ChatColor.GOLD + "⚔️ SİLAH SEVİYE ATLADI!", ChatColor.GREEN + "Silahınız Seviye " + var7 + " Oldu!", 10, 50, 15);
                     var2.playSound(var2.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.2F, 1.2F);
                  }

                  ArrayList var20 = new ArrayList();

                  for (int var22 = 0; var22 < var6.size(); var22++) {
                     if (var10 == -1 || var22 < var10 || var22 > var10 + 3) {
                        var20.add((String)var6.get(var22));
                     }
                  }

                  StringBuilder var23 = new StringBuilder();

                  for (int var14 = 0; var14 < var7; var14++) {
                     var23.append("⭐");
                  }

                  int var24 = var7 * 5;
                  var20.add(ChatColor.translateAlternateColorCodes('&', "&6&l⚔ Silah Seviyesi: &e" + var23.toString() + " (" + var7 + "/5)"));
                  var20.add(ChatColor.translateAlternateColorCodes('&', " &7● XP: &a" + var8 + " &7/ &a" + var9));
                  var20.add(ChatColor.translateAlternateColorCodes('&', " &7● Bonus Hasar: &c+" + var24 + "% Güç"));
                  if (var7 == 5) {
                     var20.add(ChatColor.translateAlternateColorCodes('&', " &7● Efsanevi Yetenek: &e⚡ Şimşek Darbesi"));
                  }

                  var5.setLore(var20);
                  var3.setItemMeta(var5);
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onCustomFish(PlayerFishEvent var1) {
      if (var1.getState() == State.CAUGHT_FISH) {
         if (var1.getCaught() instanceof Item) {
            Player var2 = var1.getPlayer();
            Item var3 = (Item)var1.getCaught();
            Random var4 = new Random();
            int var5 = var4.nextInt(100);
            if (var5 < 20) {
               ItemStack var6 = new ItemStack(Material.CHEST);
               ItemMeta var7 = var6.getItemMeta();
               if (var7 != null) {
                  var7.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&6&l\ud83c\udf81 Batık Hazine Sandığı"));
                  var7.setLore(
                     Arrays.asList(
                        ChatColor.translateAlternateColorCodes('&', "&7Okyanus derinliklerinden çıkarıldı."),
                        ChatColor.translateAlternateColorCodes('&', "&eSağ tık ile açarak ganimeti topla!")
                     )
                  );
                  var6.setItemMeta(var7);
               }

               var3.setItemStack(var6);
               var2.playSound(var2.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.0F);
               var2.sendTitle(ChatColor.GOLD + "\ud83c\udf81 BATIK HAZİNE!", ChatColor.YELLOW + "Oltana bir hazine sandığı takıldı!", 10, 40, 10);
            } else if (var5 < 55) {
               ItemStack var11 = new ItemStack(Material.SALMON);
               ItemMeta var12 = var11.getItemMeta();
               if (var12 != null) {
                  int var8 = var4.nextInt(15) + 3;
                  long var9 = var8 * 4000L;
                  var12.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&6&l\ud83c\udf1f Altın Kral Somonu &7(" + var8 + " KG)"));
                  var12.setLore(
                     Arrays.asList(
                        ChatColor.translateAlternateColorCodes('&', "&7Nadir okyanus balığı."),
                        ChatColor.translateAlternateColorCodes('&', "&7Değeri: &a+" + var9 + " ₺"),
                        ChatColor.translateAlternateColorCodes('&', "&eSağ tık ile anında sat!")
                     )
                  );
                  var11.setItemMeta(var12);
               }

               var3.setItemStack(var11);
               var2.playSound(var2.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0F, 1.5F);
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onFishTreasureOpen(PlayerInteractEvent var1) {
      if (var1.getAction() == Action.RIGHT_CLICK_AIR || var1.getAction() == Action.RIGHT_CLICK_BLOCK) {
         ItemStack var2 = var1.getItem();
         if (var2 != null && var2.getType() != Material.AIR && var2.hasItemMeta()) {
            ItemMeta var3 = var2.getItemMeta();
            if (var3 != null && var3.hasDisplayName()) {
               String var4 = ChatColor.stripColor(var3.getDisplayName());
               Player var5 = var1.getPlayer();
               if (var4.contains("Batık Hazine Sandığı")) {
                  var1.setCancelled(true);
                  var2.setAmount(var2.getAmount() - 1);

                  try {
                     Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "eco give " + var5.getName() + " 75000");
                     Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "points give " + var5.getName() + " 50");
                  } catch (Exception var9) {
                  }

                  ItemStack var6 = new ItemStack(Material.TRIPWIRE_HOOK, 1);
                  ItemMeta var7 = var6.getItemMeta();
                  if (var7 != null) {
                     var7.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&6&lGünlük Kasa Anahtarı"));
                     var6.setItemMeta(var7);
                  }

                  var5.getInventory().addItem(new ItemStack[]{var6});
                  var5.getInventory().addItem(new ItemStack[]{new ItemStack(Material.DIAMOND, 4)});
                  var5.playSound(var5.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.0F);
                  var5.sendTitle(ChatColor.GOLD + "\ud83d\udc8e HAZİNE AÇILDI!", ChatColor.GREEN + "+75.000 ₺, +50 Puan & 1x Günlük Kasa Anahtarı", 10, 50, 15);
               } else if (var4.contains("Altın Kral Somonu")) {
                  var1.setCancelled(true);
                  var2.setAmount(var2.getAmount() - 1);

                  try {
                     Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "eco give " + var5.getName() + " 35000");
                  } catch (Exception var8) {
                  }

                  var5.playSound(var5.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0F, 1.8F);
                  var5.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &aNadir balık başarıyla satıldı! &7(+35.000 ₺)"));
               }
            }
         }
      }
   }

   public void openFishingMarketGUI(Player var1) {
      Inventory var2 = Bukkit.createInventory(null, 27, ChatColor.translateAlternateColorCodes('&', "&8&l\ud83c\udfa3 ORIGIN EDGE - BALIK PAZARI"));
      ItemStack var3 = this.createItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);

      for (int var4 = 0; var4 < 27; var4++) {
         var2.setItem(var4, var3);
      }

      var2.setItem(
         11,
         this.createItem(
            Material.FISHING_ROD,
            "&b&l\ud83c\udfa3 Özel Balıkçılık Rehberi",
            Arrays.asList(
               "&7Okyanus ve göllerde balık tutarak",
               "&7Batık Hazine Sandıkları ve Nadir",
               "&7Altın Somonlar yakalayabilirsiniz.",
               "",
               "&7● Batık Hazine: &e75.000 ₺ + Anahtar + Elmas",
               "&7● Altın Somon: &a35.000 ₺ / adet"
            )
         )
      );
      var2.setItem(
         15,
         this.createItem(
            Material.CHEST, "&6&l\ud83c\udf81 Hazine Sandıklarını Aç", Arrays.asList("&7Tuttuğunuz sandıkları elinize", "&7alarak sağ tıkla açabilirsiniz.")
         )
      );
      var2.setItem(18, this.createItem(Material.ARROW, "&c&l◀ Ana Menüye Dön", Arrays.asList("&7Menüye döner.")));
      var1.openInventory(var2);
      var1.playSound(var1.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 1.0F, 1.0F);
   }

   public void openRehberDashboard(Player var1) {
      Inventory var2 = Bukkit.createInventory(null, 36, ChatColor.translateAlternateColorCodes('&', "&8&l\ud83d\udcd6 ORIGIN EDGE AKADEMİSİ & REHBER"));
      ItemStack var3 = this.createItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);

      for (int var4 = 0; var4 < 36; var4++) {
         var2.setItem(var4, var3);
      }

      var2.setItem(
         4,
         this.createItem(
            Material.KNOWLEDGE_BOOK,
            "&e&l⭐ ORIGIN EDGE SUNUCU REHBERİ",
            Arrays.asList(
               "&7Sunucumuzun tüm mekaniklerini, para kazanma", "&7yollarını ve taktiklerini buradan öğrenin!", "", "&a● 6 Ana Kategori & 20+ Özel Sistem"
            )
         )
      );
      var2.setItem(
         10,
         this.createItem(
            Material.GRASS_BLOCK,
            "&a&l\ud83d\udd30 1. Başlangıç & İlk Adımlar",
            Arrays.asList(
               "&7Sunucuya ilk girdiğinizde ne yapmalısınız?",
               "",
               "&7● &f/rtp &7ile güvenli vahşi doğaya ışınlanın.",
               "&7● &f/kit &7ile başlangıç eşyalarınızı alın.",
               "&7● &f/claim &7ile evinizi ve chunkınızı koruyun.",
               "",
               "&e▶ Tıkla: &fDetaylı Başlangıç Kitabını Oku"
            )
         )
      );
      var2.setItem(
         11,
         this.createItem(
            Material.GOLD_INGOT,
            "&6&l\ud83d\udcb0 2. Para Kazanma & Ekonomi",
            Arrays.asList(
               "&7En hızlı nasıl zengin olunur?",
               "",
               "&7● &f/sell &7ile maden ve tarım ürünlerini satın.",
               "&7● &f/borsa &7hisselerine yatırım yapıp kâr edin.",
               "&7● &f/balik &7ile batık hazineleri avlayın (75.000 ₺).",
               "&7● &f/ah &7ile kendi oyuncu mağazanızı açın.",
               "",
               "&e▶ Tıkla: &fEkonomi Rehberini Oku"
            )
         )
      );
      var2.setItem(
         12,
         this.createItem(
            Material.SHIELD,
            "&b&l\ud83d\udee1️ 3. Claim & Güvenlik Sistemi",
            Arrays.asList(
               "&7Arazinizi hırsızlara ve patlamalara karşı koruyun.",
               "",
               "&7● &f/claims &7ile arazi ayar panelini açın.",
               "&7● &f/claim trust <isim> &7ile arkadaş ekleyin.",
               "&7● Chunk içinde sandıklar ve yapılar %100 güvendedir.",
               "",
               "&e▶ Tıkla: &fClaim Rehberini Oku"
            )
         )
      );
      var2.setItem(
         14,
         this.createItem(
            Material.NETHERITE_SWORD,
            "&c&l⚔️ 4. Savaş, Düello & Silah Seviyesi",
            Arrays.asList(
               "&7PvP ve düellolarda rakiplerinizi alt edin.",
               "",
               "&7● &f/duel <oyuncu> &7(200k Ödüllü Kristal PvP).",
               "&7● &fYaşayan Silahlar: &7Kılıç ve yay mob kestikçe 5 yıldıza yükselir.",
               "&7● &f/bounty &7ile düşmanların başına ödül koyun.",
               "",
               "&e▶ Tıkla: &fSavaş Rehberini Oku"
            )
         )
      );
      var2.setItem(
         15,
         this.createItem(
            Material.DRAGON_HEAD,
            "&d&l\ud83d\udc3e 5. Savaş Petleri & Kozmetikler",
            Arrays.asList(
               "&7Omzunuzda süzülen 3D canlı yoldaşlar.",
               "",
               "&7● &c\ud83d\udc09 Mini Ejderha: &7Kuvvet I + Alev Vuruşu",
               "&7● &6\ud83e\udea8 Kaya Golemi: &7Direnç I + %15 Zırh Emilimi",
               "&7● &b\ud83e\udd87 Gölge Yarasası: &7Gece Görüşü + Hız I",
               "&7● &e\ud83d\udc36 Savaş Kurdu: &7+%20 Canavar Hasarı",
               "",
               "&e▶ Tıkla: &fPet Menüsünü Aç (/pet)"
            )
         )
      );
      var2.setItem(
         16,
         this.createItem(
            Material.OAK_SIGN,
            "&9&l\ud83d\uded7 6. Tabelalar & Asansör Sistemi",
            Arrays.asList(
               "&7Özel tabela sistemlerini kullanarak pratik yapın.",
               "",
               "&7● &1[Asansör] &7Tabelası (Sağ: Yukarı, Shift+Sağ: Aşağı)",
               "&7● &f[Menu], [RTP], [Kasa], [Borsa], [Cop], [Tamir]",
               "&7● Tabelalara &a, &c vb. renk kodları yazabilirsiniz.",
               "",
               "&e▶ Tıkla: &fTabela Rehberini Oku"
            )
         )
      );
      var2.setItem(
         20,
         this.createItem(
            Material.FIREWORK_ROCKET,
            "&e&l\ud83c\udfa1 Günlük Şans Çarkı & Rulet",
            Arrays.asList("&7Günde 1 kez ücretsiz çark çevirin!", "&7100.000 ₺, Efsanevi Anahtarlar ve Ödüller.", "", "&e▶ Tıkla: &fŞans Çarkını Aç (/cark)")
         )
      );
      var2.setItem(
         22,
         this.createItem(
            Material.WRITTEN_BOOK,
            "&6&l\ud83d\udcd6 TÜM REHBER KİTABINI AÇ",
            Arrays.asList("&7Tüm sayfaları içeren orijinal Minecraft", "&7rehber kitabını ekranınızda açar.", "", "&a▶ TIKLA: Kitabı Oku")
         )
      );
      var2.setItem(
         24,
         this.createItem(
            Material.DIAMOND_PICKAXE,
            "&b&l⛏️ Özel Madenci Yetenekleri",
            Arrays.asList("&7Otomatik Eritme, Mıknatıs, Haste ve 3x3 Kazı.", "", "&e▶ Tıkla: &fMadenci Panelini Aç (/kazma)")
         )
      );
      var2.setItem(31, this.createItem(Material.ARROW, "&c&l◀ Ana Menüye Dön", Arrays.asList("&7Merkezi menüye geri döner.")));
      var1.openInventory(var2);
      var1.playSound(var1.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 1.0F, 1.0F);
   }

   public void openWheelGUI(Player var1) {
      Inventory var2 = Bukkit.createInventory(null, 27, ChatColor.translateAlternateColorCodes('&', "&8&l\ud83c\udfa1 ORIGIN EDGE - ŞANS ÇARKI"));
      ItemStack var3 = this.createItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);

      for (int var4 = 0; var4 < 27; var4++) {
         var2.setItem(var4, var3);
      }

      var2.setItem(10, this.createItem(Material.GOLD_INGOT, "&625.000 ₺ Nakit", Arrays.asList("&7Anında cüzdana aktarılır.")));
      var2.setItem(11, this.createItem(Material.TRIPWIRE_HOOK, "&d1x Efsanevi Kasa Anahtarı", Arrays.asList("&7Kasalar alanında açılabilir.")));
      var2.setItem(12, this.createItem(Material.DIAMOND, "&b250 EdgePuan", Arrays.asList("&7Mağazada kullanılabilir.")));
      var2.setItem(13, this.createItem(Material.NETHERITE_INGOT, "&6&l⭐ BÜYÜK İKRAMİYE: 100.000 ₺ + Netherite", Arrays.asList("&7En değerli büyük ödül!")));
      var2.setItem(14, this.createItem(Material.CHEST, "&e1x Batık Hazine Sandığı", Arrays.asList("&7İçinden 75k ₺ ve ganimet çıkar.")));
      var2.setItem(15, this.createItem(Material.DRAGON_HEAD, "&c\ud83d\udc09 1 Günlük Ejderha Peti", Arrays.asList("&7Kuvvet I ve Alev gücü.")));
      var2.setItem(16, this.createItem(Material.COOKED_SALMON, "&6Altın Kral Somon (35.000 ₺)", Arrays.asList("&7Balık pazarında bozdurulur.")));
      long var17 = System.currentTimeMillis();
      long var6 = this.dailyWheelSpins.getOrDefault(var1.getUniqueId(), 0L);
      long var8 = 86400000L;
      boolean var10 = var17 - var6 >= var8;
      if (var10) {
         var2.setItem(
            22,
            this.createItem(
               Material.EMERALD_BLOCK, "&a&l▶ ÜCRETSİZ ÇARKI ÇEVİR!", Arrays.asList("&7Günün ücretsiz şans çarkı hakkı!", "", "&a▶ TIKLA: Hemen Çevir")
            )
         );
      } else {
         long var11 = var8 - (var17 - var6);
         long var13 = var11 / 3600000L;
         long var15 = var11 / 60000L % 60L;
         var2.setItem(
            22,
            this.createItem(
               Material.GOLD_BLOCK,
               "&e&l▶ 100 EdgePuan ile Çevir",
               Arrays.asList(
                  "&7Ücretsiz hak için kalan süre: &e" + var13 + " sa " + var15 + " dk", "", "&7● Ücret: &b100 EdgePuan", "&e▶ TIKLA: Puan ile Çevir"
               )
            )
         );
      }

      var2.setItem(18, this.createItem(Material.ARROW, "&c&l◀ Ana Menüye Dön", Arrays.asList("&7Menüye geri döner.")));
      var1.openInventory(var2);
      var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 1.2F);
   }

   public void spinWheel(final Player var1, boolean var2) {
      if (this.activeSpinners.contains(var1.getUniqueId())) {
         var1.sendMessage(ChatColor.RED + "Zaten bir çark çeviriyorsunuz!");
      } else {
         if (!var2) {
            int var3 = 0;

            try {
               if (Bukkit.getPluginManager().isPluginEnabled("PlayerPoints")) {
                  var3 = PlayerPoints.getInstance().getAPI().look(var1.getUniqueId());
               }
            } catch (Exception var7) {
            }

            if (var3 < 100) {
               var1.sendMessage(ChatColor.RED + "Çarkı çevirmek için 100 EdgePuanınız olmalıdır! (Mevcut: " + var3 + ")");
               var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.5F);
               return;
            }

            try {
               PlayerPoints.getInstance().getAPI().take(var1.getUniqueId(), 100);
            } catch (Exception var6) {
            }
         } else {
            this.dailyWheelSpins.put(var1.getUniqueId(), System.currentTimeMillis());
         }

         this.activeSpinners.add(var1.getUniqueId());
         final Inventory var8 = Bukkit.createInventory(null, 27, ChatColor.translateAlternateColorCodes('&', "&8&l\ud83c\udfa1 ÇARK DÖNÜYOR..."));
         ItemStack var4 = this.createItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);

         for (int var5 = 0; var5 < 27; var5++) {
            var8.setItem(var5, var4);
         }

         var8.setItem(4, this.createItem(Material.HOPPER, "&e&l▼ KAZANILAN ÖDÜL ▼", Arrays.asList("&7Ok işaretinin altındaki ödülü alırsınız.")));
         var1.openInventory(var8);
         final Material[] var9 = new Material[]{
            Material.GOLD_INGOT,
            Material.TRIPWIRE_HOOK,
            Material.DIAMOND,
            Material.NETHERITE_INGOT,
            Material.CHEST,
            Material.DRAGON_HEAD,
            Material.COOKED_SALMON
         };
         (new BukkitRunnable() {
               int ticks = 0;
               int maxTicks = 25;
               int offset = (int)(Math.random() * var9.length);

               public void run() {
                  if (!var1.isOnline()) {
                     EdgeMenu.this.activeSpinners.remove(var1.getUniqueId());
                     this.cancel();
                  } else {
                     this.ticks++;
                     this.offset = (this.offset + 1) % var9.length;

                     for (int var1x = 9; var1x <= 17; var1x++) {
                        int var2x = (this.offset + (var1x - 9)) % var9.length;
                        Material var3 = var9[var2x];
                        var8.setItem(var1x, EdgeMenu.this.createItem(var3, "&e&l" + var3.name(), Arrays.asList("&7Dönüyor...")));
                     }

                     var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 1.0F + this.ticks * 0.04F);
                     if (this.ticks >= this.maxTicks) {
                        this.cancel();
                        EdgeMenu.this.activeSpinners.remove(var1.getUniqueId());
                        int var9x = (this.offset + 4) % var9.length;
                        Material var10 = var9[var9x];
                        var1.playSound(var1.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.0F);
                        var1.spawnParticle(Particle.FIREWORK, var1.getLocation().add(0.0, 1.5, 0.0), 25, 0.5, 0.5, 0.5, 0.1);
                        if (var10 == Material.NETHERITE_INGOT) {
                           try {
                              Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "eco give " + var1.getName() + " 100000");
                           } catch (Exception var8x) {
                           }

                           var1.getInventory().addItem(new ItemStack[]{new ItemStack(Material.NETHERITE_INGOT, 1)});
                           Bukkit.broadcastMessage(
                              ChatColor.translateAlternateColorCodes(
                                 '&', "&x&6&3&6&6&F&1★ &e" + var1.getName() + " &aŞans Çarkından &6&lBÜYÜK İKRAMİYEYİ &a(100.000 ₺ + Netherite) kazandı!"
                              )
                           );
                        } else if (var10 == Material.GOLD_INGOT) {
                           try {
                              Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "eco give " + var1.getName() + " 25000");
                           } catch (Exception var7x) {
                           }

                           var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &aTebrikler! Şans Çarkından &625.000 ₺ &akazandınız!"));
                        } else if (var10 == Material.TRIPWIRE_HOOK) {
                           try {
                              Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "crates key give " + var1.getName() + " legendary 1");
                           } catch (Exception var6) {
                           }

                           var1.sendMessage(
                              ChatColor.translateAlternateColorCodes(
                                 '&', "&x&6&3&6&6&F&1✦ &aTebrikler! Şans Çarkından &d1x Efsanevi Kasa Anahtarı &akazandınız!"
                              )
                           );
                        } else if (var10 == Material.DIAMOND) {
                           try {
                              PlayerPoints.getInstance().getAPI().give(var1.getUniqueId(), 250);
                           } catch (Exception var5) {
                           }

                           var1.sendMessage(
                              ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &aTebrikler! Şans Çarkından &b250 EdgePuan &akazandınız!")
                           );
                        } else if (var10 == Material.CHEST) {
                           ItemStack var11 = EdgeMenu.this.createItem(
                              Material.CHEST, "&6&l⚓ BATIK HAZİNE SANDIĞI", Arrays.asList("&7İçinde 75.000 ₺ ve özel ödüller var!", "&e▶ Sağ Tıkla: &fAç")
                           );
                           var1.getInventory().addItem(new ItemStack[]{var11});
                           var1.sendMessage(
                              ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &aTebrikler! Şans Çarkından &6Batık Hazine Sandığı &akazandınız!")
                           );
                        } else if (var10 == Material.COOKED_SALMON) {
                           ItemStack var12 = EdgeMenu.this.createItem(
                              Material.COOKED_SALMON, "&6&l⭐ ALTIN KRAL SOMON", Arrays.asList("&7Balık pazarında 35.000 ₺ değerindedir.")
                           );
                           var1.getInventory().addItem(new ItemStack[]{var12});
                           var1.sendMessage(
                              ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &aTebrikler! Şans Çarkından &6Altın Kral Somon &akazandınız!")
                           );
                        } else {
                           try {
                              Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "eco give " + var1.getName() + " 15000");
                           } catch (Exception var4x) {
                           }

                           var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &aTebrikler! Şans Çarkından &e15.000 ₺ &akazandınız!"));
                        }
                     }
                  }
               }
            })
            .runTaskTimer(this, 3L, 3L);
      }
   }

   public void openMinerGUI(Player var1) {
      Inventory var2 = Bukkit.createInventory(null, 27, ChatColor.translateAlternateColorCodes('&', "&8&l⛏️ ÖZEL MADENCİ YETENEKLERİ"));
      ItemStack var3 = this.createItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);

      for (int var4 = 0; var4 < 27; var4++) {
         var2.setItem(var4, var3);
      }

      boolean var8 = this.autoSmeltEnabled.getOrDefault(var1.getUniqueId(), false);
      boolean var5 = this.magnetEnabled.getOrDefault(var1.getUniqueId(), false);
      boolean var6 = this.hasteAuraEnabled.getOrDefault(var1.getUniqueId(), false);
      boolean var7 = this.hammer3x3Enabled.getOrDefault(var1.getUniqueId(), false);
      var2.setItem(
         10,
         this.createItem(
            Material.FURNACE,
            "&6&l\ud83d\udd25 Otomatik Eritme (Auto-Smelt)",
            Arrays.asList(
               "&7Demir, Altın ve Bakır cevherlerini",
               "&7kırdığınızda direkt külçe olarak düşer.",
               "",
               "&7Durum: " + (var8 ? "&a[AÇIK]" : "&c[KAPALI]"),
               "&e▶ Tıkla: &fAç / Kapat"
            )
         )
      );
      var2.setItem(
         12,
         this.createItem(
            Material.HOPPER,
            "&b&l\ud83e\uddf2 Mıknatıs Modu (Magnet)",
            Arrays.asList(
               "&7Kırdığınız tüm madenler ve bloklar",
               "&7yere düşmeden doğrudan envanterinize gelir.",
               "",
               "&7Durum: " + (var5 ? "&a[AÇIK]" : "&c[KAPALI]"),
               "&e▶ Tıkla: &fAç / Kapat"
            )
         )
      );
      var2.setItem(
         14,
         this.createItem(
            Material.GOLDEN_PICKAXE,
            "&e&l⚡ Acele Aurası (Haste Modu)",
            Arrays.asList(
               "&7Madenlerde kazma tutarken size",
               "&7otomatik Haste I (Acele) etkisi verir.",
               "",
               "&7Durum: " + (var6 ? "&a[AÇIK]" : "&c[KAPALI]"),
               "&e▶ Tıkla: &fAç / Kapat"
            )
         )
      );
      var2.setItem(
         16,
         this.createItem(
            Material.TNT,
            "&c&l\ud83d\udca5 3x3 Çekiç Kazısı (Hammer Modu)",
            Arrays.asList(
               "&7Shift basarak kazarken etrafındaki",
               "&73x3 taş ve maden alanını tekte kazar.",
               "",
               "&7Durum: " + (var7 ? "&a[AÇIK]" : "&c[KAPALI]"),
               "&e▶ Tıkla: &fAç / Kapat"
            )
         )
      );
      var2.setItem(18, this.createItem(Material.ARROW, "&c&l◀ Ana Menüye Dön", Arrays.asList("&7Menüye geri döner.")));
      var1.openInventory(var2);
      var1.playSound(var1.getLocation(), Sound.BLOCK_ANVIL_USE, 1.0F, 1.5F);
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onMinerBlockBreak(BlockBreakEvent var1) {
      Player var2 = var1.getPlayer();
      Block var3 = var1.getBlock();
      Material var4 = var3.getType();
      if (this.autoSmeltEnabled.getOrDefault(var2.getUniqueId(), false)) {
         if (var4 == Material.IRON_ORE || var4 == Material.DEEPSLATE_IRON_ORE) {
            var1.setDropItems(false);
            var3.getWorld().dropItemNaturally(var3.getLocation(), new ItemStack(Material.IRON_INGOT, 1));
            var3.getWorld().spawnParticle(Particle.FLAME, var3.getLocation().add(0.5, 0.5, 0.5), 5, 0.2, 0.2, 0.2, 0.02);
         } else if (var4 == Material.GOLD_ORE || var4 == Material.DEEPSLATE_GOLD_ORE || var4 == Material.NETHER_GOLD_ORE) {
            var1.setDropItems(false);
            var3.getWorld().dropItemNaturally(var3.getLocation(), new ItemStack(Material.GOLD_INGOT, 1));
            var3.getWorld().spawnParticle(Particle.FLAME, var3.getLocation().add(0.5, 0.5, 0.5), 5, 0.2, 0.2, 0.2, 0.02);
         } else if (var4 == Material.COPPER_ORE || var4 == Material.DEEPSLATE_COPPER_ORE) {
            var1.setDropItems(false);
            var3.getWorld().dropItemNaturally(var3.getLocation(), new ItemStack(Material.COPPER_INGOT, 1));
            var3.getWorld().spawnParticle(Particle.FLAME, var3.getLocation().add(0.5, 0.5, 0.5), 5, 0.2, 0.2, 0.2, 0.02);
         }
      }

      if (this.magnetEnabled.getOrDefault(var2.getUniqueId(), false) && var1.isDropItems()) {
         var1.setDropItems(false);

         for (ItemStack var6 : var3.getDrops(var2.getInventory().getItemInMainHand(), var2)) {
            HashMap var7 = var2.getInventory().addItem(new ItemStack[]{var6});

            for (ItemStack var9 : (Iterable<ItemStack>) (Iterable<?>) (var7.values())) {
               var3.getWorld().dropItemNaturally(var3.getLocation(), var9);
            }
         }
      }

      if (this.hammer3x3Enabled.getOrDefault(var2.getUniqueId(), false) && var2.isSneaking()) {
         ItemStack var13 = var2.getInventory().getItemInMainHand();
         if (var13.getType().name().endsWith("_PICKAXE")) {
            for (int var14 = -1; var14 <= 1; var14++) {
               for (int var15 = -1; var15 <= 1; var15++) {
                  for (int var16 = -1; var16 <= 1; var16++) {
                     if (var14 != 0 || var15 != 0 || var16 != 0) {
                        Block var17 = var3.getRelative(var14, var15, var16);
                        Material var10 = var17.getType();
                        if (var10 == Material.STONE
                           || var10 == Material.DEEPSLATE
                           || var10 == Material.ANDESITE
                           || var10 == Material.DIORITE
                           || var10 == Material.GRANITE
                           || var10 == Material.TUFF
                           || var10.name().endsWith("_ORE")) {
                           Chunk var11 = var17.getChunk();
                           EdgeMenu.ClaimData var12 = this.getClaim(var11);
                           if (var12 == null || var12.owner.equals(var2.getUniqueId()) || var12.trusted.contains(var2.getUniqueId())) {
                              var17.breakNaturally(var13);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void handleAccountLinkCommand(Player var1, String[] var2) {
      boolean var3 = var1.getName().startsWith(".");
      if (var2.length == 0) {
         this.openAccountLinkGUI(var1);
      } else if (!var2[0].equalsIgnoreCase("onayla") && !var2[0].equalsIgnoreCase("confirm")) {
         String var7 = var2[0].trim();
         if (var7.startsWith(".")) {
            var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &cLütfen geçerli bir Java oyuncu adı girin!"));
         } else {
            int var8 = 100000 + new Random().nextInt(900000);
            String var9 = String.valueOf(var8);
            this.pendingLinkCodes.put(var9, new EdgeMenu.LinkRequest(var1.getUniqueId(), var1.getName(), var7, System.currentTimeMillis() + 600000L));
            var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
            var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &a&lHESAP EŞLEŞTİRME KODUNUZ: &e&l" + var9));
            var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &71. &f" + var7 + " &7Java hesabınızla sunucuya giriş yapın."));
            var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &72. Chat'e &b/esle onayla " + var9 + " &7yazın."));
            var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● Kod 10 dakika boyunca geçerlidir."));
            var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
            var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 1.5F);
         }
      } else if (var3) {
         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &cOnaylama işlemini Java (PC) hesabınızdan yapmalısınız!"));
      } else if (var2.length < 2) {
         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &eKullanım: &f/esle onayla <6_haneli_kod>"));
      } else {
         String var4 = var2[1].trim();
         EdgeMenu.LinkRequest var5 = this.pendingLinkCodes.get(var4);
         if (var5 == null || System.currentTimeMillis() > var5.expiry) {
            var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &cGeçersiz veya süresi dolmuş eşleştirme kodu!"));
            var1.playSound(var1.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
         } else if (!var5.javaName.equalsIgnoreCase(var1.getName())) {
            var1.sendMessage(
               ChatColor.translateAlternateColorCodes(
                  '&', "&x&6&3&6&6&F&1✦ &cBu kod sizin kullanıcı adınız için oluşturulmamış! (Hedef: " + var5.javaName + ")"
               )
            );
         } else {
            this.linkedBedrockToJava.put(var5.bedrockUuid, var1.getUniqueId());
            this.linkedBedrockToJavaName.put(var5.bedrockUuid, var1.getName());
            this.pendingLinkCodes.remove(var4);
            var1.sendTitle(ChatColor.GOLD + "\ud83d\udd17 HESAPLAR EŞLEŞTİRİLDİ!", ChatColor.GREEN + var5.bedrockName + " ➔ " + var1.getName(), 10, 60, 20);
            var1.playSound(var1.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.2F);
            var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
            var1.sendMessage(
               ChatColor.translateAlternateColorCodes(
                  '&',
                  "&x&6&3&6&6&F&1✦ &a&lTebrikler! &e" + var5.bedrockName + " &7Bedrock hesabı, &e" + var1.getName() + " &7Java hesabınıza başarıyla bağlandı!"
               )
            );
            var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● Artık her iki cihazdan girdiğinizde tek bir ortak hesapla oynayacaksınız."));
            var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
            Player var6 = Bukkit.getPlayer(var5.bedrockUuid);
            if (var6 != null && var6.isOnline()) {
               var6.sendTitle(ChatColor.GOLD + "\ud83d\udd17 HESAPLAR EŞLEŞTİRİLDİ!", ChatColor.GREEN + "Java: " + var1.getName(), 10, 60, 20);
               var6.playSound(var6.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.2F);
               var6.sendMessage(
                  ChatColor.translateAlternateColorCodes(
                     '&', "&x&6&3&6&6&F&1✦ &aHesabınız &e" + var1.getName() + " &aJava hesabına bağlandı! Senkronizasyon aktif."
                  )
               );
            }
         }
      }
   }

   public void openAccountLinkGUI(Player var1) {
      Inventory var2 = Bukkit.createInventory(null, 27, ChatColor.translateAlternateColorCodes('&', "&8\ud83d\udd17 &8&lHESAP EŞLEŞTİRME (JAVA - BEDROCK)"));
      ItemStack var3 = this.createItem(Material.BLACK_STAINED_GLASS_PANE, " ", null);

      for (int var4 = 0; var4 < 27; var4++) {
         var2.setItem(var4, var3);
      }

      boolean var8 = var1.getName().startsWith(".");
      UUID var5 = var1.getUniqueId();
      UUID var6 = this.linkedBedrockToJava.get(var5);
      String var7 = this.linkedBedrockToJavaName.get(var5);
      var2.setItem(
         11,
         this.createItem(
            Material.DIAMOND_SWORD,
            "&b&l\ud83d\udcbb Java Edition Hesabı",
            Arrays.asList(
               "&7PC / Bilgisayar üzerinden oynanan",
               "&7orijinal Java Minecraft hesabı.",
               "",
               "&7● Mevcut İsim: &f" + (var8 ? (var7 != null ? var7 : "Bağlı Değil") : var1.getName()),
               "&7● Cihaz Türü: " + (!var8 ? "&a[Bu Cihaz - Java]" : "&7[Uzak]")
            )
         )
      );
      var2.setItem(
         13,
         this.createItem(
            Material.ANVIL,
            "&e&l\ud83d\udd17 Bağlantı & Eşleşme Durumu",
            Arrays.asList(
               "&7Her iki cihazda tek bakiye, aynı",
               "&7envanter, rank ve claimlerle oynayın.",
               "",
               "&7● Durum: " + (var7 == null && var8 ? "&c[○ BAĞLI DEĞİL]" : "&a[● AKTİF / BAĞLANABİLİR]"),
               "",
               var8 ? "&e▶ Tıkla: &fChatte Eşleştirme Rehberini Aç" : "&a✔ Java hesabındasınız. Onay için: /esle onayla <kod>"
            )
         )
      );
      var2.setItem(
         15,
         this.createItem(
            Material.COMPASS,
            "&6&l\ud83d\udcf1 Bedrock / Mobil Hesabı",
            Arrays.asList(
               "&7Telefon, Tablet veya Konsol",
               "&7üzerinden bağlanan Bedrock hesabı.",
               "",
               "&7● Mevcut İsim: &f" + (var8 ? var1.getName() : "Eşleştirme Bekleniyor"),
               "&7● Cihaz Türü: " + (var8 ? "&a[Bu Cihaz - Bedrock]" : "&7[Mobil/Konsol]")
            )
         )
      );
      var2.setItem(
         22,
         this.createItem(
            Material.EMERALD,
            "&a&l⚡ Yeni Eşleştirme Başlat",
            Arrays.asList(
               "&7Bedrock üzerinden Java hesabınızı",
               "&7bağlamak için komut girin:",
               "",
               "&e▶ Bedrock'tan: &f/esle <JavaOyuncuAdı>",
               "&e▶ Java'dan: &f/esle onayla <kod>",
               "",
               "&a▶ Tıkla: Chat Komutunu Hazırla"
            )
         )
      );
      var2.setItem(18, this.createItem(Material.ARROW, "&c&l◀ Ana Menüye Dön", Arrays.asList("&7EdgeSMP ana menüsüne döner.")));
      var1.openInventory(var2);
      var1.playSound(var1.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 1.0F, 1.0F);
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onBedrockWhitelistCheck(PlayerLoginEvent var1) {
      if (var1.getResult() == Result.KICK_WHITELIST) {
         String var2 = var1.getPlayer().getName();
         String var3 = var2.startsWith(".") ? var2.substring(1) : var2;

         for (OfflinePlayer var5 : Bukkit.getWhitelistedPlayers()) {
            if (var5.getName() != null && (var5.getName().equalsIgnoreCase(var2) || var5.getName().equalsIgnoreCase(var3))) {
               var1.allow();
               var1.getPlayer().setWhitelisted(true);
               return;
            }
         }
      }
   }

   public boolean isStaffOrOwner(Player var1) {
      if (var1.isOp()) {
         return true;
      } else {
         String var2 = var1.getName().startsWith(".") ? var1.getName().substring(1) : var1.getName();
         return !KURUCU(var2)
            ? var1.hasPermission("edgemenu.admin")
               || var1.hasPermission("edgemenu.kurucu")
               || var1.hasPermission("edgemenu.yonetici")
               || var1.hasPermission("group.kurucu")
               || var1.hasPermission("group.yonetici")
               || var1.hasPermission("group.admin")
            : true;
      }
   }

   private ItemStack createGodItem(Material var1, String var2, int var3, String... var4) {
      ItemStack var5 = new ItemStack(var1, var3);
      ItemMeta var6 = var5.getItemMeta();
      if (var6 != null) {
         var6.setDisplayName(ChatColor.translateAlternateColorCodes('&', var2));
         var6.setUnbreakable(true);
         ArrayList var7 = new ArrayList();
         var7.add(ChatColor.translateAlternateColorCodes('&', "&d✦ &lYÖNETİCİ & KURUCU ÖZEL EKİPMANI"));
         var7.add(ChatColor.translateAlternateColorCodes('&', "&7Tüm Büyüler Seviye &d&l255 &7ile güçlendirildi!"));
         var6.setLore(var7);

         for (String var11 : var4) {
            Enchantment var12 = Enchantment.getByKey(NamespacedKey.minecraft(var11.toLowerCase()));
            if (var12 == null) {
               var12 = Enchantment.getByName(var11.toUpperCase());
            }

            if (var12 != null) {
               short var13 = 255;
               if (var11.equalsIgnoreCase("mending")
                  || var11.equalsIgnoreCase("silk_touch")
                  || var11.equalsIgnoreCase("infinity")
                  || var11.equalsIgnoreCase("multishot")) {
                  var13 = 1;
               }

               var6.addEnchant(var12, var13, true);
            }
         }

         var5.setItemMeta(var6);
      }

      return var5;
   }

   public void giveGodStaffKit(Player var1, String var2) {
      ItemStack var3 = this.createGodItem(
         Material.NETHERITE_HELMET,
         "&4&l\ud83d\udc51 " + var2 + " &c&lKaskı (Lv.255)",
         1,
         "protection",
         "fire_protection",
         "blast_protection",
         "projectile_protection",
         "respiration",
         "aqua_affinity",
         "unbreaking",
         "mending",
         "thorns"
      );
      ItemStack var4 = this.createGodItem(
         Material.NETHERITE_CHESTPLATE,
         "&4&l\ud83d\udc51 " + var2 + " &c&lZırhı (Lv.255)",
         1,
         "protection",
         "fire_protection",
         "blast_protection",
         "projectile_protection",
         "unbreaking",
         "mending",
         "thorns"
      );
      ItemStack var5 = this.createGodItem(
         Material.NETHERITE_LEGGINGS,
         "&4&l\ud83d\udc51 " + var2 + " &c&lPantolonu (Lv.255)",
         1,
         "protection",
         "fire_protection",
         "blast_protection",
         "projectile_protection",
         "swift_sneak",
         "unbreaking",
         "mending",
         "thorns"
      );
      ItemStack var6 = this.createGodItem(
         Material.NETHERITE_BOOTS,
         "&4&l\ud83d\udc51 " + var2 + " &c&lÇizmesi (Lv.255)",
         1,
         "protection",
         "fire_protection",
         "blast_protection",
         "projectile_protection",
         "feather_falling",
         "soul_speed",
         "depth_strider",
         "unbreaking",
         "mending",
         "thorns"
      );
      ItemStack var7 = this.createGodItem(
         Material.NETHERITE_SWORD,
         "&4&l\ud83d\udc51 " + var2 + " &c&lKılıcı (Lv.255)",
         1,
         "sharpness",
         "smite",
         "bane_of_arthropods",
         "fire_aspect",
         "knockback",
         "looting",
         "sweeping_edge",
         "unbreaking",
         "mending"
      );
      ItemStack var8 = this.createGodItem(
         Material.NETHERITE_PICKAXE, "&4&l\ud83d\udc51 " + var2 + " &c&lKazması (Lv.255)", 1, "efficiency", "fortune", "unbreaking", "mending"
      );
      ItemStack var9 = this.createGodItem(
         Material.NETHERITE_AXE, "&4&l\ud83d\udc51 " + var2 + " &c&lBaltası (Lv.255)", 1, "efficiency", "sharpness", "fortune", "unbreaking", "mending"
      );
      ItemStack var10 = this.createGodItem(
         Material.BOW, "&4&l\ud83d\udc51 " + var2 + " &c&lYayı (Lv.255)", 1, "power", "flame", "punch", "infinity", "unbreaking", "mending"
      );
      ItemStack var11 = this.createGodItem(Material.ELYTRA, "&4&l\ud83d\udc51 " + var2 + " &c&lKanadı", 1, "unbreaking", "mending");
      ItemStack var12 = new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 64);
      ItemStack var13 = new ItemStack(Material.TOTEM_OF_UNDYING, 16);
      ItemStack var14 = new ItemStack(Material.FIREWORK_ROCKET, 64);
      ItemStack var15 = new ItemStack(Material.END_CRYSTAL, 64);
      ItemStack var16 = new ItemStack(Material.OBSIDIAN, 64);
      ItemStack var17 = new ItemStack(Material.RESPAWN_ANCHOR, 64);
      ItemStack var18 = new ItemStack(Material.GLOWSTONE, 64);
      var1.getInventory().addItem(new ItemStack[]{var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13, var14, var15, var16, var17, var18});

      try {
         Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "eco give " + var1.getName() + " 10000000");
      } catch (Exception var24) {
      }

      try {
         Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "points give " + var1.getName() + " 50000");
      } catch (Exception var23) {
      }

      ItemStack var19 = new ItemStack(Material.PRISMARINE_SHARD, 64);
      ItemMeta var20 = var19.getItemMeta();
      if (var20 != null) {
         var20.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&d&lSet Kasa Anahtarı"));
         var19.setItemMeta(var20);
      }

      ItemStack var21 = new ItemStack(Material.TRIPWIRE_HOOK, 64);
      ItemMeta var22 = var21.getItemMeta();
      if (var22 != null) {
         var22.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&6&lGünlük Kasa Anahtarı"));
         var21.setItemMeta(var22);
      }

      var1.getInventory().addItem(new ItemStack[]{var19, var21});
      var1.sendTitle(
         ChatColor.translateAlternateColorCodes('&', "&4&l\ud83d\udc51 " + var2.toUpperCase() + " KİTİ!"),
         ChatColor.translateAlternateColorCodes('&', "&cTüm Büyüler &4&lLv.255 &cNetherite Set Teslim Edildi!"),
         10,
         80,
         20
      );
      var1.playSound(var1.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.5F, 1.0F);
      var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&4━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
      var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&4✦ &c&l" + var2.toUpperCase() + " KİTİ AKTİF EDİLDİ!"));
      var1.sendMessage(
         ChatColor.translateAlternateColorCodes('&', " &7● &fFull Level 255 Büyülü Netherite Zırh Seti &7(Koruma 255, Kırılmazlık 255, Dikenler 255)")
      );
      var1.sendMessage(
         ChatColor.translateAlternateColorCodes('&', " &7● &fFull Level 255 Büyülü Kılıç & Kazma & Balta & Yay &7(Keskinlik 255, Verimlilik 255)")
      );
      var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● &e64x Büyülü Elma, 16x Totem, 64x Elytra & Havai Fişek, 64x Crystal & Anchor"));
      var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● &a+10.000.000 ₺ &7Bakiye ve &b+50.000 EdgePuan &7tanımlandı."));
      var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&4━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
   }

   public void giveFlightPackage(Player var1) {
      if (!var1.getWorld().getName().toLowerCase().contains("lobby") && !this.isStaffOrOwner(var1)) {
         var1.sendMessage(
            ChatColor.translateAlternateColorCodes(
               '&', "&x&6&3&6&6&F&1✦ &c✖ Gezgin Uçuş Kiti sadece &eLobi &cdünyasında geçerlidir! Normal dünyada hayatta kalma dengesi için kullanılamaz."
            )
         );
         var1.playSound(var1.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
      } else {
         ItemStack var2 = new ItemStack(Material.ELYTRA);
         ItemMeta var3 = var2.getItemMeta();
         if (var3 != null) {
            var3.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&6&l⚡ ORIGIN EDGE EFSANEVİ GEZGİN ELYTRASI"));
            var3.setLore(
               Arrays.asList(
                  ChatColor.translateAlternateColorCodes('&', "&7Lobi dünyasını özgürce uçarak keşfetmeniz için"),
                  ChatColor.translateAlternateColorCodes('&', "&7özel efsunlanmış sınırsız dayanıklı lobi elytrası."),
                  "",
                  ChatColor.translateAlternateColorCodes('&', "&e● Kırılmazlık: &bSeviye 255 (Sonsuz Dayanıklılık)"),
                  ChatColor.translateAlternateColorCodes('&', "&e● Tamir: &aSeviye 1 (Otomatik Onarım)"),
                  ChatColor.translateAlternateColorCodes('&', "&6● Bölge: &fSadece Lobi Dünyasında Geçerlidir")
               )
            );
            var3.addEnchant(Enchantment.UNBREAKING, 255, true);
            var3.addEnchant(Enchantment.MENDING, 1, true);
            var3.setUnbreakable(true);
            var2.setItemMeta(var3);
         }

         if (var1.getInventory().getChestplate() != null && var1.getInventory().getChestplate().getType() != Material.AIR) {
            var1.getInventory().addItem(new ItemStack[]{var2});
         } else {
            var1.getInventory().setChestplate(var2);
         }

         ItemStack var4 = new ItemStack(Material.FIREWORK_ROCKET, 64);
         FireworkMeta var5 = (FireworkMeta)var4.getItemMeta();
         if (var5 != null) {
            var5.setPower(3);
            var5.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&c&l\ud83d\ude80 Süper Gezgin Havai Fişeği &7(Uçuş Gücü: 3)"));
            var5.setLore(
               Arrays.asList(
                  ChatColor.translateAlternateColorCodes('&', "&7Uçuş Süresi: &a3 Saniye (Maksimum Hız)"),
                  ChatColor.translateAlternateColorCodes('&', "&eGöklerde sınırsız süzülün!")
               )
            );
            var4.setItemMeta(var5);
         }

         for (int var6 = 0; var6 < 36; var6++) {
            ItemStack var7 = var1.getInventory().getItem(var6);
            if (var7 == null || var7.getType() == Material.AIR) {
               var1.getInventory().setItem(var6, var4.clone());
            }
         }

         if (var1.getInventory().getItemInOffHand() == null || var1.getInventory().getItemInOffHand().getType() == Material.AIR) {
            var1.getInventory().setItemInOffHand(var4.clone());
         }

         var1.sendTitle(
            ChatColor.translateAlternateColorCodes('&', "&6&l⚡ GEZGİN UÇUŞ KİTİ ⚡"),
            ChatColor.translateAlternateColorCodes('&', "&aElytra (Kırılmazlık 255) + Full Envanter Süre 3 Fişek!"),
            10,
            60,
            20
         );
         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&6&l⚡ GEZGİN UÇUŞ KİTİ TANIMLANDI!"));
         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&7● &eElytra: &bKırılmazlık 255 &7(Sonsuz Dayanıklı Gezgin Kanadı)"));
         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&7● &cFişekler: &fTüm envanter 64'lük &aUçuş Süresi 3 &fhavai fişek ile dolduruldu."));
         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
         var1.playSound(var1.getLocation(), Sound.ITEM_ARMOR_EQUIP_ELYTRA, 1.0F, 1.0F);
         var1.playSound(var1.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 1.0F, 1.2F);
      }
   }

   public boolean isTester(Player var1) {
      if (this.isStaffOrOwner(var1)) {
         return true;
      } else if (!var1.hasPermission("edgemenu.tester") && !var1.hasPermission("group.tester")) {
         String var2 = this.getPlayerRank(var1).toLowerCase();
         return var2.contains("tester");
      } else {
         return true;
      }
   }

   public void giveTesterKit(Player var1) {
      ItemStack var2 = new ItemStack(Material.NETHERITE_HELMET);
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         var3.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&e&l\ud83d\udee0️ TESTER NETHERITE KASK"));
         var3.addEnchant(Enchantment.PROTECTION, 4, true);
         var3.addEnchant(Enchantment.UNBREAKING, 3, true);
         var3.addEnchant(Enchantment.MENDING, 1, true);
         var3.addEnchant(Enchantment.RESPIRATION, 3, true);
         var3.addEnchant(Enchantment.AQUA_AFFINITY, 1, true);
         var2.setItemMeta(var3);
      }

      ItemStack var4 = new ItemStack(Material.NETHERITE_CHESTPLATE);
      ItemMeta var5 = var4.getItemMeta();
      if (var5 != null) {
         var5.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&e&l\ud83d\udee0️ TESTER NETHERITE ZIRH"));
         var5.addEnchant(Enchantment.PROTECTION, 4, true);
         var5.addEnchant(Enchantment.UNBREAKING, 3, true);
         var5.addEnchant(Enchantment.MENDING, 1, true);
         var4.setItemMeta(var5);
      }

      ItemStack var6 = new ItemStack(Material.NETHERITE_LEGGINGS);
      ItemMeta var7 = var6.getItemMeta();
      if (var7 != null) {
         var7.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&e&l\ud83d\udee0️ TESTER NETHERITE PANTOLON"));
         var7.addEnchant(Enchantment.PROTECTION, 4, true);
         var7.addEnchant(Enchantment.UNBREAKING, 3, true);
         var7.addEnchant(Enchantment.MENDING, 1, true);
         var6.setItemMeta(var7);
      }

      ItemStack var8 = new ItemStack(Material.NETHERITE_BOOTS);
      ItemMeta var9 = var8.getItemMeta();
      if (var9 != null) {
         var9.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&e&l\ud83d\udee0️ TESTER NETHERITE BOT"));
         var9.addEnchant(Enchantment.PROTECTION, 4, true);
         var9.addEnchant(Enchantment.UNBREAKING, 3, true);
         var9.addEnchant(Enchantment.MENDING, 1, true);
         var9.addEnchant(Enchantment.FEATHER_FALLING, 4, true);
         var9.addEnchant(Enchantment.DEPTH_STRIDER, 3, true);
         var8.setItemMeta(var9);
      }

      var1.getInventory().setHelmet(var2);
      var1.getInventory().setChestplate(var4);
      var1.getInventory().setLeggings(var6);
      var1.getInventory().setBoots(var8);
      ItemStack var10 = new ItemStack(Material.NETHERITE_SWORD);
      ItemMeta var11 = var10.getItemMeta();
      if (var11 != null) {
         var11.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&e&l\ud83d\udee0️ TESTER NETHERITE KILIÇ"));
         var11.addEnchant(Enchantment.SHARPNESS, 5, true);
         var11.addEnchant(Enchantment.UNBREAKING, 3, true);
         var11.addEnchant(Enchantment.MENDING, 1, true);
         var11.addEnchant(Enchantment.LOOTING, 3, true);
         var11.addEnchant(Enchantment.FIRE_ASPECT, 2, true);
         var11.addEnchant(Enchantment.SWEEPING_EDGE, 3, true);
         var10.setItemMeta(var11);
      }

      var1.getInventory().addItem(new ItemStack[]{var10});
      ItemStack var12 = new ItemStack(Material.NETHERITE_PICKAXE);
      ItemMeta var13 = var12.getItemMeta();
      if (var13 != null) {
         var13.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&e&l\ud83d\udee0️ TESTER NETHERITE KAZMA"));
         var13.addEnchant(Enchantment.EFFICIENCY, 5, true);
         var13.addEnchant(Enchantment.FORTUNE, 3, true);
         var13.addEnchant(Enchantment.UNBREAKING, 3, true);
         var13.addEnchant(Enchantment.MENDING, 1, true);
         var12.setItemMeta(var13);
      }

      var1.getInventory().addItem(new ItemStack[]{var12});
      ItemStack var14 = new ItemStack(Material.NETHERITE_AXE);
      ItemMeta var15 = var14.getItemMeta();
      if (var15 != null) {
         var15.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&e&l\ud83d\udee0️ TESTER NETHERITE BALTA"));
         var15.addEnchant(Enchantment.EFFICIENCY, 5, true);
         var15.addEnchant(Enchantment.SHARPNESS, 5, true);
         var15.addEnchant(Enchantment.UNBREAKING, 3, true);
         var15.addEnchant(Enchantment.MENDING, 1, true);
         var14.setItemMeta(var15);
      }

      var1.getInventory().addItem(new ItemStack[]{var14});
      ItemStack var16 = new ItemStack(Material.NETHERITE_SHOVEL);
      ItemMeta var17 = var16.getItemMeta();
      if (var17 != null) {
         var17.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&e&l\ud83d\udee0️ TESTER NETHERITE KÜREK"));
         var17.addEnchant(Enchantment.EFFICIENCY, 5, true);
         var17.addEnchant(Enchantment.UNBREAKING, 3, true);
         var17.addEnchant(Enchantment.MENDING, 1, true);
         var16.setItemMeta(var17);
      }

      var1.getInventory().addItem(new ItemStack[]{var16});
      ItemStack var18 = new ItemStack(Material.BOW);
      ItemMeta var19 = var18.getItemMeta();
      if (var19 != null) {
         var19.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&e&l\ud83d\udee0️ TESTER YAY"));
         var19.addEnchant(Enchantment.POWER, 5, true);
         var19.addEnchant(Enchantment.FLAME, 1, true);
         var19.addEnchant(Enchantment.PUNCH, 2, true);
         var19.addEnchant(Enchantment.INFINITY, 1, true);
         var19.addEnchant(Enchantment.UNBREAKING, 3, true);
         var18.setItemMeta(var19);
      }

      var1.getInventory().addItem(new ItemStack[]{var18});
      var1.getInventory().addItem(new ItemStack[]{new ItemStack(Material.ARROW, 64)});
      var1.getInventory().addItem(new ItemStack[]{new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 32)});
      var1.getInventory().addItem(new ItemStack[]{new ItemStack(Material.COOKED_BEEF, 64)});
      var1.getInventory().addItem(new ItemStack[]{new ItemStack(Material.TOTEM_OF_UNDYING, 3)});
      var1.getInventory().setItemInOffHand(new ItemStack(Material.TOTEM_OF_UNDYING, 1));
      var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
      var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&e&l\ud83d\udee0️ TESTER KİTİ VERİLDİ!"));
      var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● &fFull Netherite Zırh Seti &7(Koruma IV, Kırılmazlık III, Tamir)"));
      var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● &fNetherite Alet Seti &7(Kılıç, Kazma, Balta, Kürek, Yay)"));
      var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &7● &e32x Büyülü Elma, 64x Biftek, 4x Totem"));
      var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
      var1.playSound(var1.getLocation(), Sound.ITEM_ARMOR_EQUIP_NETHERITE, 1.0F, 1.0F);
      var1.playSound(var1.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.2F);
   }

   private void handleKitCommand(Player var1, String[] var2) {
      if (var2.length == 0) {
         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &e&lEDGEMC KİT LİSTESİ"));
         if (this.isStaffOrOwner(var1)) {
            var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &4\ud83d\udc51 &c/kit kurucu &7- Tüm Büyüler Lv.255 Netherite Tanrı Kiti"));
            var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &4\ud83d\udc51 &c/kit yonetici &7- Tüm Büyüler Lv.255 Netherite Yönetici Kiti"));
         }

         if (this.isTester(var1)) {
            var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &e\ud83d\udee0️ &f/kit tester &7- Tester Özel Full Netherite Zırh & Ekipman Kiti"));
         }

         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &b\ud83d\udc8e &f/kit vip &7- VIP Elmas Zırh & Ekipman Kiti"));
         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', " &5\ud83d\udee1️ &f/kit netherite &7- İlk 5 Oyuncuya Özel Netherite Kiti"));
         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
      } else {
         String var3 = var2[0].toLowerCase();
         if (!var3.equalsIgnoreCase("kurucu") && !var3.equalsIgnoreCase("owner")) {
            if (!var3.equalsIgnoreCase("yonetici") && !var3.equalsIgnoreCase("admin") && !var3.equalsIgnoreCase("manager")) {
               if (!var3.equalsIgnoreCase("tester") && !var3.equalsIgnoreCase("test")) {
                  if (var3.equalsIgnoreCase("vip")) {
                     this.giveWelcomePackage(var1, 999);
                  } else if (!var3.equalsIgnoreCase("netherite") && !var3.equalsIgnoreCase("neth")) {
                     var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &cBöyle bir kit bulunamadı! Kit listesi için: &e/kit"));
                  } else if (this.isStaffOrOwner(var1)) {
                     this.giveWelcomePackage(var1, 1);
                  } else {
                     var1.sendMessage(
                        ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &cBu kit sunucuya ilk katılan 5 oyuncuya özel olarak verilir!")
                     );
                  }
               } else {
                  if (!this.isTester(var1)) {
                     var1.sendMessage(
                        ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &c✖ Bu kit sadece Tester yetkisine sahip oyunculara özeldir!")
                     );
                     var1.playSound(var1.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
                     return;
                  }

                  this.giveTesterKit(var1);
               }
            } else {
               if (!this.isStaffOrOwner(var1)) {
                  var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &c✖ Bu kit sadece Kurucu ve Yöneticilere özeldir!"));
                  var1.playSound(var1.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
                  return;
               }

               this.giveGodStaffKit(var1, "Yönetici");
            }
         } else {
            if (!this.isStaffOrOwner(var1)) {
               var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &c✖ Bu kit sadece Kurucu ve Yöneticilere özeldir!"));
               var1.playSound(var1.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
               return;
            }

            this.giveGodStaffKit(var1, "Kurucu");
         }
      }
   }

   public void handleBaslatCommand(Player var1) {
      String var2 = var1.getName();
      String var3 = var2.startsWith(".") ? var2.substring(1) : var2;
      if (!KURUCU(var3) && !var1.isOp()) {
         var1.sendMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1✦ &c✖ Bu komut yalnızca Kurucu tarafından kullanılabilir!"));
         var1.playSound(var1.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
      } else {
         Bukkit.setWhitelist(false);

         try {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "whitelist off");
         } catch (Exception var9) {
         }

         for (Player var5 : Bukkit.getOnlinePlayers()) {
            var5.sendTitle(
               ChatColor.translateAlternateColorCodes('&', "&6&l\ud83c\udf1f EDGEMC RESMİ AÇILIŞ \ud83c\udf1f"),
               ChatColor.translateAlternateColorCodes('&', "&aSunucu kapıları tüm oyunculara açıldı!"),
               10,
               100,
               20
            );
            var5.playSound(var5.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.5F, 1.0F);

            try {
               Firework var6 = (Firework)var5.getWorld().spawn(var5.getLocation().add(0.0, 1.0, 0.0), Firework.class);
               FireworkMeta var7 = var6.getFireworkMeta();
               var7.addEffect(
                  FireworkEffect.builder()
                     .withColor(new Color[]{Color.ORANGE, Color.YELLOW, Color.PURPLE})
                     .withFade(Color.WHITE)
                     .with(org.bukkit.FireworkEffect.Type.BALL_LARGE)
                     .trail(true)
                     .build()
               );
               var7.setPower(1);
               var6.setFireworkMeta(var7);
            } catch (Exception var8) {
            }
         }

         Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
         Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', "&6&l\ud83c\udf1f EDGEMC RESMİ OLARAK AÇILDI! \ud83c\udf1f"));
         Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', "&aKurucu tarafından sunucu kilidi (whitelist) kaldırıldı!"));
         Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', "&d✦ Sunucuya ilk katılan 5 şanslı kişiye Full Netherite Set Kiti & VIP hediye!"));
         Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', "&e✦ Ana Menü: &f/menu &8| &bKitler: &f/kit &8| &dHesap Eşleme: &f/esle"));
         Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', "&x&6&3&6&6&F&1━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
      }
   }

   public void restoreClaimBlocks(CommandSender var1) {
      File var2 = new File(this.getDataFolder().getParentFile(), "CoreProtect/database.db");
      if (!var2.exists()) {
         var1.sendMessage(ChatColor.RED + "CoreProtect database.db bulunamadı!");
      } else {
         var1.sendMessage(ChatColor.YELLOW + "✦ Claim blokları CoreProtect veritabanından taranıyor ve geri yükleniyor...");
         Bukkit.getScheduler()
            .runTaskAsynchronously(
               this,
               () -> {
                  try (Connection var3 = DriverManager.getConnection("jdbc:sqlite:" + var2.getAbsolutePath())) {
                     HashMap<Integer, String> var4 = new HashMap<>();

                     try (
                        Statement var5 = var3.createStatement();
                        ResultSet var6 = var5.executeQuery("SELECT rowid, material FROM co_material_map");
                     ) {
                        while (var6.next()) {
                           var4.put(var6.getInt(1), var6.getString(2));
                        }
                     }

                     HashMap var36 = new HashMap();

                     try (
                        Statement var37 = var3.createStatement();
                        ResultSet var7 = var37.executeQuery("SELECT rowid, data FROM co_blockdata_map");
                     ) {
                        while (var7.next()) {
                           var36.put(var7.getInt(1), var7.getString(2));
                        }
                     }

                     String var38 = "SELECT time, user, action, type, blockdata, x, y, z FROM co_block WHERE x BETWEEN 1150 AND 1320 AND z BETWEEN 730 AND 830 AND y BETWEEN 40 AND 120 ORDER BY time ASC";
                     LinkedHashMap var39 = new LinkedHashMap();

                     try (
                        Statement var8 = var3.createStatement();
                        ResultSet var9 = var8.executeQuery(var38);
                     ) {
                        while (var9.next()) {
                           int var10 = var9.getInt("action");
                           int var11 = var9.getInt("type");
                           int var12 = var9.getInt("blockdata");
                           int var13 = var9.getInt("x");
                           int var14 = var9.getInt("y");
                           int var15 = var9.getInt("z");
                           String var16 = var13 + "," + var14 + "," + var15;
                           var39.put(var16, new int[]{var10, var11, var12, var13, var14, var15});
                        }
                     }

                     HashMap var40 = new HashMap();

                     try (
                        Statement var41 = var3.createStatement();
                        ResultSet var43 = var41.executeQuery(
                           "SELECT line_1, line_2, line_3, line_4, x, y, z FROM co_sign WHERE x BETWEEN 1150 AND 1320 AND z BETWEEN 730 AND 830 AND y BETWEEN 40 AND 120 ORDER BY time ASC"
                        );
                     ) {
                        while (var43.next()) {
                           String var45 = var43.getInt("x") + "," + var43.getInt("y") + "," + var43.getInt("z");
                           var40.put(var45, new String[]{var43.getString(1), var43.getString(2), var43.getString(3), var43.getString(4)});
                        }
                     }

                     ArrayList<int[]> var42 = new ArrayList<>();
                     ArrayList<int[]> var44 = new ArrayList<>();

                     for (int[] var47 : (Iterable<int[]>) (Iterable<?>) (var39.values())) {
                        if (var47[0] == 1) {
                           String var48 = var4.getOrDefault(var47[1], "minecraft:air");
                           if (!var48.equals("minecraft:air") && !var48.equals("minecraft:cave_air")) {
                              if (!var48.contains("sign")
                                 && !var48.contains("door")
                                 && !var48.contains("torch")
                                 && !var48.contains("lantern")
                                 && !var48.contains("button")
                                 && !var48.contains("lever")
                                 && !var48.contains("repeater")
                                 && !var48.contains("rail")
                                 && !var48.contains("carpet")
                                 && !var48.contains("flower")
                                 && !var48.contains("glass")
                                 && !var48.contains("banner")
                                 && !var48.contains("head")
                                 && !var48.contains("skull")) {
                                 var42.add(var47);
                              } else {
                                 var44.add(var47);
                              }
                           }
                        }
                     }

                     var42.sort(Comparator.comparingInt(var0 -> var0[4]));
                     var44.sort(Comparator.comparingInt(var0 -> var0[4]));
                     Bukkit.getScheduler().runTask(this, () -> {
                        World var6x = Bukkit.getWorld("world");
                        if (var6x == null) {
                           var1.sendMessage(ChatColor.RED + "World bulunamadı!");
                        } else {
                           int var7x = 0;

                           for (int[] var9x : (Iterable<int[]>) (Iterable<?>) (var42)) {
                              String var10x = (String)var4.get(var9x[1]);
                              String var11x = (String)var36.get(var9x[2]);

                              try {
                                 Block var12x = var6x.getBlockAt(var9x[3], var9x[4], var9x[5]);
                                 if (var11x != null && !var11x.isEmpty() && !var11x.equals("null")) {
                                    var12x.setBlockData(Bukkit.createBlockData(var10x + "[" + var11x + "]"), false);
                                 } else {
                                    Material var13x = Material.matchMaterial(var10x);
                                    if (var13x != null) {
                                       var12x.setType(var13x, false);
                                    }
                                 }

                                 var7x++;
                              } catch (Exception var18) {
                              }
                           }

                           for (int[] var20 : (Iterable<int[]>) (Iterable<?>) (var44)) {
                              String var21 = (String)var4.get(var20[1]);
                              String var22 = (String)var36.get(var20[2]);

                              try {
                                 Block var23 = var6x.getBlockAt(var20[3], var20[4], var20[5]);
                                 if (var22 != null && !var22.isEmpty() && !var22.equals("null")) {
                                    var23.setBlockData(Bukkit.createBlockData(var21 + "[" + var22 + "]"), false);
                                 } else {
                                    Material var24 = Material.matchMaterial(var21);
                                    if (var24 != null) {
                                       var23.setType(var24, false);
                                    }
                                 }

                                 String var25 = var20[3] + "," + var20[4] + "," + var20[5];
                                 if (var40.containsKey(var25) && var23.getState() instanceof Sign var14x) {
                                    String[] var26 = (String[])var40.get(var25);

                                    for (int var16x = 0; var16x < 4; var16x++) {
                                       if (var26[var16x] != null && !var26[var16x].equals("null")) {
                                          var14x.setLine(var16x, var26[var16x]);
                                       }
                                    }

                                    var14x.update(true, false);
                                 }

                                 var7x++;
                              } catch (Exception var17) {
                              }
                           }

                           var1.sendMessage(ChatColor.GREEN + "✦ Başarılı! Toplam " + var7x + " adet blok ve tabela eksiksiz geri yüklendi!");
                        }
                     });
                  } catch (Exception var35) {
                     var1.sendMessage(ChatColor.RED + "Geri yükleme hatası: " + var35.getMessage());
                     var35.printStackTrace();
                  }
               }
            );
      }
   }

   private static class ActiveDuel {
      public final int arenaId;
      public final UUID player1;
      public final UUID player2;
      public final EdgeMenu.DuelMode mode;
      public boolean started = false;

      public ActiveDuel(int var1, UUID var2, UUID var3, EdgeMenu.DuelMode var4) {
         this.arenaId = var1;
         this.player1 = var2;
         this.player2 = var3;
         this.mode = var4;
      }
   }

   public static enum ArrowTrail {
      NONE,
      FLAME,
      RAINBOW,
      ENCHANT,
      SMOKE;
   }

   public static class ClaimData {
      public UUID owner;
      public String ownerName;
      public Set<UUID> trusted = new HashSet<>();
      public boolean allowEntry = true;
      public boolean allowPvP = false;
      public boolean allowMobSpawn = false;
      public boolean allowExplosions = false;

      public ClaimData(UUID var1, String var2) {
         this.owner = var1;
         this.ownerName = var2;
      }
   }

   public static class DuelInvite {
      public final UUID sender;
      public final EdgeMenu.DuelMode mode;
      public final long timestamp;

      public DuelInvite(UUID var1, EdgeMenu.DuelMode var2) {
         this.sender = var1;
         this.mode = var2;
         this.timestamp = System.currentTimeMillis();
      }
   }

   public static enum DuelMode {
      CRYSTAL("Crystal PvP", Material.END_CRYSTAL, "&d&l\ud83d\udd2e CRYSTAL PVP", "&7Netherite Set, End Crystal, Anchor, Totem"),
      AXE("Axe PvP", Material.NETHERITE_AXE, "&6&l\ud83e\ude93 AXE PVP", "&7Elmas Set, Balta, Kalkan, Altın Elma, Yay"),
      MACE("Mace PvP", Material.MACE, "&b&l\ud83d\udd28 MACE PVP", "&7Netherite Set, Gürz (Wind Burst III), Rüzgar Yükü, Totem");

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
      public int crystalWins = 0;
      public int crystalLosses = 0;
      public int axeWins = 0;
      public int axeLosses = 0;
      public int maceWins = 0;
      public int maceLosses = 0;
   }

   public static class EdgePlaceholderExpansion extends PlaceholderExpansion {
      private final EdgeMenu plugin;

      public EdgePlaceholderExpansion(EdgeMenu var1) {
         this.plugin = var1;
      }

      public String getIdentifier() {
         return "edgemenu";
      }

      public String getAuthor() {
         return "EdgeMC";
      }

      public String getVersion() {
         return "4.6";
      }

      public boolean persist() {
         return true;
      }

      public String onPlaceholderRequest(Player var1, String var2) {
         if (var1 == null) {
            return "";
         } else if (var2.equalsIgnoreCase("arazi")) {
            String var3 = var1.getWorld().getName().toLowerCase();
            if (!var3.contains("lobby")
               && !var3.contains("afk")
               && !var3.contains("kasa")
               && !var3.contains("duel")
               && !var3.contains("spawn")
               && !var3.contains("rtp")) {
               EdgeMenu.ClaimData var4 = this.plugin.getClaim(var1.getLocation().getChunk());
               return var4 != null ? ChatColor.GREEN + var4.ownerName : ChatColor.YELLOW + EdgeMenu.getTurkishBiome(var1.getLocation().getBlock().getBiome());
            } else {
               return "";
            }
         } else {
            return null;
         }
      }
   }

   public static enum HotkeyMode {
      DOUBLE_SHIFT("Çift Shift (Eğilme x2)"),
      F_KEY("Shift + F (El Değiştirme)"),
      DISABLED("Devre Dışı (Sadece /menu)");

      public final String title;

      private HotkeyMode(String nullxx) {
         this.title = nullxx;
      }
   }

   public static enum KillEffect {
      NONE,
      LIGHTNING,
      BLOOD,
      FIREWORK,
      SOUL;
   }

   public static class LinkRequest {
      public UUID bedrockUuid;
      public String bedrockName;
      public String javaName;
      public long expiry;

      public LinkRequest(UUID var1, String var2, String var3, long var4) {
         this.bedrockUuid = var1;
         this.bedrockName = var2;
         this.javaName = var3;
         this.expiry = var4;
      }
   }

   public static enum PetType {
      NONE("Yok", null, Material.BARRIER, null, 0.0, ""),
      DRAGON(
         "Mini Ejderha (Ateş Ruhu)",
         "&cAlevli Güç &7(Sınırsız Kuvvet I + Alev Hasarı)",
         Material.DRAGON_HEAD,
         "&c&l\ud83d\udc09 MİNİ EJDERHA",
         100000.0,
         "Kuvvet I"
      ),
      GOLEM(
         "Kaya Golemi (Koruyucu)",
         "&6Kaya Kalkanı &7(Sınırsız Direnç I + %15 Hasar Emilimi)",
         Material.IRON_BLOCK,
         "&6&l\ud83e\udea8 KAYA GOLEMİ",
         75000.0,
         "Direnç I"
      ),
      BAT(
         "Gölge Yarasası (Gece Avcısı)",
         "&bGece Kanadı &7(Sınırsız Gece Görüşü + Hız II)",
         Material.FEATHER,
         "&b&l\ud83e\udd87 GÖLGE YARASASI",
         50000.0,
         "Hız II & Gece Görüşü"
      ),
      WOLF(
         "Savaş Kurdu (Kurt Pençesi)",
         "&eKurt Pençesi &7(Sınırsız Acele I + %20 Canavar Hasarı)",
         Material.BONE,
         "&e&l\ud83d\udc3a SAVAŞ KURDU",
         60000.0,
         "Acele I (Hızlı Kazma)"
      );

      public final String name;
      public final String perk;
      public final Material icon;
      public final String tag;
      public final double price;
      public final String buffName;

      private PetType(String nullxx, String nullxxx, Material nullxxxx, String nullxxxxx, double nullxxxxxx, String nullxxxxxxx) {
         this.name = nullxx;
         this.perk = nullxxx;
         this.icon = nullxxxx;
         this.tag = nullxxxxx;
         this.price = nullxxxxxx;
         this.buffName = nullxxxxxxx;
      }
   }

   public static class QuestDef {
      public String id;
      public String title;
      public String category;
      public Material icon;
      public int targetAmount;
      public double moneyReward;
      public int pointsReward;
      public int dailyKeyReward;
      public int setKeyReward;
      public String description;

      public QuestDef(String var1, String var2, String var3, Material var4, int var5, double var6, int var8, int var9, int var10, String var11) {
         this.id = var1;
         this.title = var2;
         this.category = var3;
         this.icon = var4;
         this.targetAmount = var5;
         this.moneyReward = var6;
         this.pointsReward = var8;
         this.dailyKeyReward = var9;
         this.setKeyReward = var10;
         this.description = var11;
      }
   }

   public static class SavedPlayerState {
      public ItemStack[] contents;
      public ItemStack[] armor;
      public ItemStack extraOffhand;
      public Location returnLocation;
      public GameMode gameMode;
      public double health;
      public int foodLevel;
      public float exp;
      public int level;
      public Collection<PotionEffect> activeEffects;
   }

   public static class StockAsset {
      public String id;
      public String name;
      public double currentPrice;
      public double previousPrice;
      public double basePrice;
      public Material icon;
      public String creatorUuid;
      public String creatorName;
      public int totalShares;

      public StockAsset(String var1, String var2, double var3, Material var5) {
         this(var1, var2, var3, var5, null, "EdgeMC Hazine", 100000);
      }

      public StockAsset(String var1, String var2, double var3, Material var5, String var6, String var7, int var8) {
         this.id = var1;
         this.name = var2;
         this.basePrice = var3;
         this.currentPrice = var3;
         this.previousPrice = var3;
         this.icon = var5;
         this.creatorUuid = var6;
         this.creatorName = var7 != null ? var7 : "EdgeMC Hazine";
         this.totalShares = var8;
      }

      public double getChangePercent() {
         return this.previousPrice <= 0.0 ? 0.0 : (this.currentPrice - this.previousPrice) / this.previousPrice * 100.0;
      }
   }

   public static enum ThemeMode {
      DARK,
      LIGHT,
      PVP_FAITHFUL;
   }

   public static class TravelPoint {
      public UUID owner;
      public String name;
      public String world;
      public double x;
      public double y;
      public double z;
      public float yaw;
      public float pitch;
      public int blockX;
      public int blockY;
      public int blockZ;

      public TravelPoint(UUID var1, String var2, Location var3, Block var4) {
         this.owner = var1;
         this.name = var2;
         this.world = var3 != null && var3.getWorld() != null ? var3.getWorld().getName() : "world";
         this.x = var3 != null ? var3.getX() : 0.0;
         this.y = var3 != null ? var3.getY() : 0.0;
         this.z = var3 != null ? var3.getZ() : 0.0;
         this.yaw = var3 != null ? var3.getYaw() : 0.0F;
         this.pitch = var3 != null ? var3.getPitch() : 0.0F;
         if (var4 != null) {
            this.blockX = var4.getX();
            this.blockY = var4.getY();
            this.blockZ = var4.getZ();
         }
      }
   }

   public static enum WingType {
      NONE("Yok"),
      WARDEN("\ud83c\udf0c Warden Kanatları"),
      DRAGON("\ud83d\udc09 Ejderha Kanatları"),
      ANGEL("\ud83d\udc7c Melek Kanatları"),
      LIGHTNING("⚡ Yıldırım Kanatları"),
      DEMON("\ud83e\ude78 İblis Kanatları");

      public final String title;

      private WingType(String nullxx) {
         this.title = nullxx;
      }
   }
}
