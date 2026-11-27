package xyz.oedge.lobby;

import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Type;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.entity.Tameable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.event.weather.WeatherChangeEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;
import us.ajg0702.parkour.api.events.PlayerEndParkourEvent;
import us.ajg0702.parkour.api.events.PlayerJumpEvent;

public class EdgeLobby extends JavaPlugin implements Listener, CommandExecutor {
   private static EdgeLobby instance;
   private final Gson gson = new Gson();
   private final Map<UUID, EdgeLobby.PlayerData> playerDataMap = new ConcurrentHashMap<>();
   private File dataFile;
   private final Map<UUID, Mob> activePets = new ConcurrentHashMap<>();
   private final Map<UUID, Long> parkourStartTimes = new ConcurrentHashMap<>();
   private BukkitTask particleTask;
   private BukkitTask petFollowTask;
   private BukkitTask playtimeRewardTask;
   private final List<Location> secretChests = new ArrayList<>();
   private Location parkourStart;
   private Location parkourEnd;
   private final String smpRconPass = "Esg3SmpRCON";
   private final String kitpvpRconPass = "RwgpMAufGktKv2sF";
   private File locationsFile;
   private Location spawnLocation;

   public static EdgeLobby getInstance() {
      return instance;
   }

   static String CFG(String anahtar, String varsayilan) {
      return org.bukkit.plugin.java.JavaPlugin.getProvidingPlugin(EdgeLobby.class).getConfig().getString(anahtar, varsayilan);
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
      instance = this;
      this.saveDefaultConfig();
      this.getServer().getMessenger().registerOutgoingPluginChannel(this, "BungeeCord");
      this.dataFile = new File(this.getDataFolder(), "dinar_data.json");
      this.locationsFile = new File(this.getDataFolder(), "lobby_locations.json");
      this.loadData();
      this.loadLocations();
      this.getServer().getPluginManager().registerEvents(this, this);
      String[] var1 = new String[]{"menu", "smp", "kitpvp", "pvp", "site", "lobi", "dinar", "donustur", "gunluk", "parkur", "kozmetik", "edgelobby", "sandik"};

      for (String var5 : var1) {
         if (this.getCommand(var5) != null) {
            this.getCommand(var5).setExecutor(this);
         }
      }

      if (this.getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
         new EdgeLobby.EdgeLobbyExpansion(this).register();
         this.getLogger().info(" [EdgeLobby 5.0] PlaceholderAPI hooked (%edgelobby_dinar%)");
      }

      this.startParticleEngine();
      this.startPetFollowEngine();
      this.startPlaytimeRewardEngine();
      this.getLogger().info("==================================================");
      this.getLogger().info(" [EdgeLobby 5.0] EdgeDinar Economy & Cosmetics Online!");
      this.getLogger().info(" [EdgeLobby 5.0] Secret Chests: " + this.secretChests.size());
      this.getLogger().info(" [EdgeLobby 5.0] Loaded Players: " + this.playerDataMap.size());
      this.getLogger().info("==================================================");
   }

   public void onDisable() {
      this.saveData();

      for (Mob var2 : this.activePets.values()) {
         if (var2 != null && var2.isValid()) {
            var2.remove();
         }
      }

      this.activePets.clear();
      if (this.particleTask != null) {
         this.particleTask.cancel();
      }

      if (this.petFollowTask != null) {
         this.petFollowTask.cancel();
      }

      if (this.playtimeRewardTask != null) {
         this.playtimeRewardTask.cancel();
      }
   }

   private void initSecretChests() {
      World var1 = Bukkit.getWorld("world");
      if (var1 == null && !Bukkit.getWorlds().isEmpty()) {
         var1 = (World)Bukkit.getWorlds().get(0);
      }

      if (var1 != null) {
         if (this.secretChests.isEmpty()) {
            this.secretChests.add(new Location(var1, 621.0, 107.0, 865.0));
            this.secretChests.add(new Location(var1, 621.0, 107.0, 835.0));
            this.secretChests.add(new Location(var1, 608.0, 104.0, 850.0));
            this.secretChests.add(new Location(var1, 635.0, 107.0, 850.0));
            this.secretChests.add(new Location(var1, 600.0, 115.0, 850.0));
            this.secretChests.add(new Location(var1, 642.0, 112.0, 850.0));
            this.secretChests.add(new Location(var1, 621.0, 120.0, 850.0));
            this.secretChests.add(new Location(var1, 608.0, 102.0, 868.0));
            this.secretChests.add(new Location(var1, 634.0, 102.0, 832.0));
            this.secretChests.add(new Location(var1, 621.0, 100.0, 850.0));
         }
      }
   }

   private void initParkour() {
      World var1 = Bukkit.getWorld("world");
      if (var1 == null && !Bukkit.getWorlds().isEmpty()) {
         var1 = (World)Bukkit.getWorlds().get(0);
      }

      if (var1 != null) {
         if (this.parkourStart == null) {
            this.parkourStart = new Location(var1, 630.5, 107.0, 860.5);
         }

         if (this.parkourEnd == null) {
            this.parkourEnd = new Location(var1, 645.5, 115.0, 860.5);
         }
      }
   }

   public void loadLocations() {
      if (this.locationsFile != null && this.locationsFile.exists()) {
         try (FileReader var1 = new FileReader(this.locationsFile, StandardCharsets.UTF_8)) {
            EdgeLobby.LocationsConfig var2 = (EdgeLobby.LocationsConfig)this.gson.fromJson(var1, EdgeLobby.LocationsConfig.class);
            if (var2 != null) {
               if (var2.spawn != null) {
                  this.spawnLocation = var2.spawn.toLocation();
               }

               if (var2.parkourStart != null) {
                  this.parkourStart = var2.parkourStart.toLocation();
               }

               if (var2.parkourEnd != null) {
                  this.parkourEnd = var2.parkourEnd.toLocation();
               }

               if (var2.chests != null && !var2.chests.isEmpty()) {
                  this.secretChests.clear();

                  for (EdgeLobby.LocationDto var4 : var2.chests) {
                     Location var5 = var4.toLocation();
                     if (var5 != null) {
                        this.secretChests.add(var5);
                     }
                  }
               }
            }
         } catch (Exception var8) {
            this.getLogger().warning("[EdgeLobby] Error loading lobby_locations.json: " + var8.getMessage());
         }
      }

      this.initSecretChests();
      this.initParkour();
   }

   public synchronized void saveLocations() {
      try {
         if (!this.getDataFolder().exists()) {
            this.getDataFolder().mkdirs();
         }

         EdgeLobby.LocationsConfig var1 = new EdgeLobby.LocationsConfig();
         if (this.spawnLocation != null) {
            var1.spawn = new EdgeLobby.LocationDto(this.spawnLocation);
         }

         if (this.parkourStart != null) {
            var1.parkourStart = new EdgeLobby.LocationDto(this.parkourStart);
         }

         if (this.parkourEnd != null) {
            var1.parkourEnd = new EdgeLobby.LocationDto(this.parkourEnd);
         }

         for (Location var3 : this.secretChests) {
            var1.chests.add(new EdgeLobby.LocationDto(var3));
         }

         try (FileWriter var8 = new FileWriter(this.locationsFile, StandardCharsets.UTF_8)) {
            this.gson.toJson(var1, var8);
         }
      } catch (Exception var7) {
         this.getLogger().warning("[EdgeLobby] Error saving lobby_locations.json: " + var7.getMessage());
      }
   }

   public EdgeLobby.PlayerData getData(UUID var1) {
      return this.playerDataMap.computeIfAbsent(var1, var0 -> new EdgeLobby.PlayerData());
   }

   private void loadData() {
      if (this.dataFile.exists()) {
         try (FileReader var1 = new FileReader(this.dataFile, StandardCharsets.UTF_8)) {
            Type var2 = (new TypeToken<Map<UUID, EdgeLobby.PlayerData>>() {}).getType();
            Map var3 = (Map)this.gson.fromJson(var1, var2);
            if (var3 != null) {
               this.playerDataMap.putAll(var3);
            }
         } catch (Exception var6) {
            this.getLogger().warning("[EdgeLobby] Error loading dinar_data.json: " + var6.getMessage());
         }
      }
   }

   public synchronized void saveData() {
      try {
         if (!this.getDataFolder().exists()) {
            this.getDataFolder().mkdirs();
         }

         try (FileWriter var1 = new FileWriter(this.dataFile, StandardCharsets.UTF_8)) {
            this.gson.toJson(this.playerDataMap, var1);
         }
      } catch (Exception var6) {
         this.getLogger().warning("[EdgeLobby] Error saving dinar_data.json: " + var6.getMessage());
      }
   }

   public Location getSpawnLocation() {
      if (this.spawnLocation != null) {
         return this.spawnLocation;
      } else {
         World var1 = Bukkit.getWorld("world");
         return new Location(var1 != null ? var1 : (World)Bukkit.getWorlds().get(0), 621.5, 107.0, 850.5, 0.0F, 0.0F);
      }
   }

   public void giveLobbyItems(Player var1) {
      var1.getInventory().clear();
      var1.getInventory()
         .setItem(
            0,
            this.createItem(Material.NETHER_STAR, "§6§l⭐ Lobi Menüsü (EdgeMenu)", "§7Kozmetikler, Dinar Marketi & Sunucular", "§eSağ tıklayarak menüyü açın!")
         );
      var1.getInventory()
         .setItem(1, this.createItem(Material.COMPASS, "§a§l\ud83c\udf10 Sunucu Seçici", "§7EdgeSMP ve EdgePVP dünyalarına bağlanın!", "§eSağ tıklayın!"));
      var1.getInventory()
         .setItem(
            4,
            this.createItem(
               Material.ENDER_CHEST, "§e§l\ud83e\ude99 EdgeDinar & Kozmetikler", "§7Kanatlar, Auralar ve Evcil Hayvanlar", "§eDinar Harcama & Yönetim Menüsü"
            )
         );
      var1.getInventory()
         .setItem(
            7,
            this.createItem(Material.GOLD_INGOT, "§d§l\ud83c\udf81 Günlük Ödül", "§7Her gün ücretsiz EdgeDinar kazanın!", "§eSağ tıklayarak ödülünüzü alın!")
         );
      var1.getInventory().setItem(8, this.createItem(Material.REDSTONE, "§c§l\ud83d\udd04 Doku Paketini Sıfırla", "§7Doku paketini temizler ve yeniler."));
   }

   public void connectToServer(Player var1, String var2, String var3) {
      var1.sendMessage("§a[EdgeMC] §e" + var3 + " §asunucusuna aktarılıyorsunuz...");
      var1.playSound(var1.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0F, 1.2F);

      try {
         ByteArrayDataOutput var4 = ByteStreams.newDataOutput();
         var4.writeUTF("Connect");
         var4.writeUTF(var2);
         var1.sendPluginMessage(this, "BungeeCord", var4.toByteArray());
      } catch (Exception var5) {
         var1.sendMessage("§cAktarma sırasında bir hata oluştu!");
      }
   }

   public boolean executeRemoteRcon(String var1, int var2, String var3, String var4) {
      try {
         boolean var13;
         try (Socket var5 = new Socket(var1, var2)) {
            var5.setSoTimeout(4000);
            OutputStream var6 = var5.getOutputStream();
            InputStream var7 = var5.getInputStream();
            byte[] var8 = var3.getBytes(StandardCharsets.UTF_8);
            ByteArrayOutputStream var9 = new ByteArrayOutputStream();
            var9.write(this.intToBytesLE(var8.length + 10));
            var9.write(this.intToBytesLE(1));
            var9.write(this.intToBytesLE(3));
            var9.write(var8);
            var9.write(new byte[]{0, 0});
            var6.write(var9.toByteArray());
            var6.flush();
            byte[] var10 = new byte[4096];
            var7.read(var10);
            byte[] var11 = var4.getBytes(StandardCharsets.UTF_8);
            ByteArrayOutputStream var12 = new ByteArrayOutputStream();
            var12.write(this.intToBytesLE(var11.length + 10));
            var12.write(this.intToBytesLE(2));
            var12.write(this.intToBytesLE(2));
            var12.write(var11);
            var12.write(new byte[]{0, 0});
            var6.write(var12.toByteArray());
            var6.flush();
            var7.read(var10);
            var13 = true;
         }

         return var13;
      } catch (Exception var16) {
         this.getLogger().warning("[EdgeLobby] RCON execution error (" + var1 + ":" + var2 + "): " + var16.getMessage());
         return false;
      }
   }

   private byte[] intToBytesLE(int var1) {
      return new byte[]{(byte)(var1 & 0xFF), (byte)(var1 >> 8 & 0xFF), (byte)(var1 >> 16 & 0xFF), (byte)(var1 >> 24 & 0xFF)};
   }

   private void startParticleEngine() {
      this.particleTask = (new BukkitRunnable() {
         int tick = 0;

         public void run() {
            this.tick++;

            for (Player var2 : Bukkit.getOnlinePlayers()) {
               EdgeLobby.PlayerData var3 = EdgeLobby.this.getData(var2.getUniqueId());
               if (!var3.activeWings.equals("NONE")) {
                  EdgeLobby.this.drawWings(var2, var3.activeWings, this.tick);
               }

               if (!var3.activeAura.equals("NONE")) {
                  EdgeLobby.this.drawAura(var2, var3.activeAura, this.tick);
               }
            }
         }
      }).runTaskTimer(this, 10L, 2L);
   }

   private void drawWings(Player var1, String var2, int var3) {
      Location var4 = var1.getLocation();
      double var5 = Math.toRadians(-var4.getYaw() - 90.0F);
      double[][] var7 = new double[][]{
         {0.2, 0.8},
         {0.4, 1.0},
         {0.6, 1.2},
         {0.8, 1.4},
         {1.0, 1.3},
         {1.2, 1.1},
         {1.4, 0.8},
         {0.3, 0.6},
         {0.5, 0.8},
         {0.7, 1.0},
         {0.9, 0.9},
         {1.1, 0.7},
         {1.2, 0.5},
         {0.4, 0.4},
         {0.6, 0.6},
         {0.8, 0.6},
         {1.0, 0.4}
      };
      Particle var8 = Particle.END_ROD;
      if (var2.equalsIgnoreCase("ANGEL")) {
         var8 = Particle.FIREWORK;
      } else if (var2.equalsIgnoreCase("DEMON")) {
         var8 = Particle.FLAME;
      } else if (var2.equalsIgnoreCase("EMERALD")) {
         var8 = Particle.HAPPY_VILLAGER;
      } else if (var2.equalsIgnoreCase("ENDER")) {
         var8 = Particle.PORTAL;
      }

      for (double[] var12 : var7) {
         double var13 = var12[0];
         double var15 = var12[1];

         for (byte var17 = -1; var17 <= 1; var17 += 2) {
            double var18 = var17 * var13 * Math.cos(var5) - -0.25 * Math.sin(var5);
            double var20 = var17 * var13 * Math.sin(var5) + -0.25 * Math.cos(var5);
            Location var22 = var4.clone().add(var18, var15 + 0.3, var20);
            var1.getWorld().spawnParticle(var8, var22, 1, 0.0, 0.0, 0.0, 0.01);
         }
      }
   }

   private void drawAura(Player var1, String var2, int var3) {
      Location var4 = var1.getLocation();
      if (var2.equalsIgnoreCase("HEART")) {
         double var5 = var3 % 40 * (Math.PI / 20);
         double var7 = 0.8 * Math.cos(var5);
         double var9 = 0.8 * Math.sin(var5);
         var1.getWorld().spawnParticle(Particle.HEART, var4.clone().add(var7, 1.2, var9), 1, 0.0, 0.0, 0.0, 0.0);
      } else if (var2.equalsIgnoreCase("STORM")) {
         var1.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, var4.clone().add(0.0, 1.0, 0.0), 3, 0.4, 0.6, 0.4, 0.05);
      } else if (var2.equalsIgnoreCase("SNOW")) {
         var1.getWorld().spawnParticle(Particle.SNOWFLAKE, var4.clone().add(0.0, 2.0, 0.0), 2, 0.5, 0.2, 0.5, 0.02);
      } else if (var2.equalsIgnoreCase("CROWN")) {
         double var11 = var3 % 30 * (Math.PI / 15);
         double var12 = 0.4 * Math.cos(var11);
         double var13 = 0.4 * Math.sin(var11);
         var1.getWorld().spawnParticle(Particle.WAX_OFF, var4.clone().add(var12, 2.2, var13), 1, 0.0, 0.0, 0.0, 0.0);
      }
   }

   private void startPetFollowEngine() {
      this.petFollowTask = (new BukkitRunnable() {
         public void run() {
            for (Entry var2 : EdgeLobby.this.activePets.entrySet()) {
               Player var3 = Bukkit.getPlayer((UUID)var2.getKey());
               Mob var4 = (Mob)var2.getValue();
               if (var3 != null && var3.isOnline() && var4 != null && var4.isValid()) {
                  double var5 = var3.getLocation().distance(var4.getLocation());
                  if (var5 > 25.0) {
                     var4.teleport(var3.getLocation());
                  } else if (var5 > 3.0) {
                     var4.getPathfinder().moveTo(var3.getLocation(), 1.3);
                  }
               } else {
                  if (var4 != null && var4.isValid()) {
                     var4.remove();
                  }

                  EdgeLobby.this.activePets.remove(var2.getKey());
               }
            }
         }
      }).runTaskTimer(this, 20L, 10L);
   }

   public void spawnPet(Player var1, String var2) {
      this.despawnPet(var1);
      EdgeLobby.PlayerData var3 = this.getData(var1.getUniqueId());
      var3.activePet = var2;
      EntityType var4 = EntityType.WOLF;
      String var5 = "§e" + var1.getName() + "'in Peti";
      if (var2.equalsIgnoreCase("WOLF")) {
         var4 = EntityType.WOLF;
         var5 = "§b\ud83d\udc36 " + var1.getName() + "'in Kurtçuğu";
      } else if (var2.equalsIgnoreCase("CAT")) {
         var4 = EntityType.CAT;
         var5 = "§d\ud83d\udc31 " + var1.getName() + "'in Mırnavı";
      } else if (var2.equalsIgnoreCase("FOX")) {
         var4 = EntityType.FOX;
         var5 = "§6\ud83e\udd8a " + var1.getName() + "'in Tilkisi";
      } else if (var2.equalsIgnoreCase("PANDA")) {
         var4 = EntityType.PANDA;
         var5 = "§f\ud83d\udc3c " + var1.getName() + "'in Pandası";
      } else if (var2.equalsIgnoreCase("GOLEM")) {
         var4 = EntityType.IRON_GOLEM;
         var5 = "§7\ud83e\udd16 " + var1.getName() + "'in Mini Golemi";
      }

      Mob var6 = (Mob)var1.getWorld().spawnEntity(var1.getLocation(), var4);
      var6.setCustomName(var5);
      var6.setCustomNameVisible(true);
      var6.setInvulnerable(true);
      var6.setCollidable(false);
      var6.setSilent(true);
      if (var6 instanceof Ageable) {
         ((Ageable)var6).setBaby();
         ((Ageable)var6).setAgeLock(true);
      }

      if (var6 instanceof Tameable) {
         ((Tameable)var6).setTamed(true);
         ((Tameable)var6).setOwner(var1);
      }

      this.activePets.put(var1.getUniqueId(), var6);
      var1.sendMessage("§a[EdgeLobby] §e" + var5 + " §ayanınıza çağrıldı!");
      var1.playSound(var1.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.5F);
   }

   public void despawnPet(Player var1) {
      Mob var2 = this.activePets.remove(var1.getUniqueId());
      if (var2 != null && var2.isValid()) {
         var2.remove();
      }

      this.getData(var1.getUniqueId()).activePet = "NONE";
   }

   private void startPlaytimeRewardEngine() {
      this.playtimeRewardTask = (new BukkitRunnable() {
         public void run() {
            for (Player var2 : Bukkit.getOnlinePlayers()) {
               EdgeLobby.PlayerData var3 = EdgeLobby.this.getData(var2.getUniqueId());
               var3.totalLobbyMinutes += 10L;
               var3.dinar += 10;
               var2.sendMessage("§8[§6EdgeDinar§8] §aLobide 10 dakika geçirdiğiniz için §e+10 EdgeDinar §akazandınız!");
               var2.playSound(var2.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0F, 1.2F);
            }
         }
      }).runTaskTimer(this, 12000L, 12000L);
   }

   public void claimDailyReward(Player var1) {
      EdgeLobby.PlayerData var2 = this.getData(var1.getUniqueId());
      String var3 = LocalDate.now().toString();
      if (var3.equals(var2.lastDailyClaimDate)) {
         var1.sendMessage("§c[EdgeLobby] Günlük ödülünüzü bugün zaten aldınız! Yarın tekrar gelin.");
         var1.playSound(var1.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
      } else {
         var2.dailyStreak++;
         if (var2.dailyStreak > 7) {
            var2.dailyStreak = 1;
         }

         var2.lastDailyClaimDate = var3;
         short var4 = 25;
         if (var2.dailyStreak == 2) {
            var4 = 35;
         } else if (var2.dailyStreak == 3) {
            var4 = 50;
         } else if (var2.dailyStreak == 4) {
            var4 = 65;
         } else if (var2.dailyStreak == 5) {
            var4 = 80;
         } else if (var2.dailyStreak == 6) {
            var4 = 100;
         } else if (var2.dailyStreak == 7) {
            var4 = 200;
         }

         var2.dinar += var4;
         this.saveData();
         var1.sendMessage("§8§m--------------------------------------------------");
         var1.sendMessage("§6§l        GÜNLÜK GİRİŞ ÖDÜLÜ ALINDI!");
         var1.sendMessage("§f  Günlük Seri: §e" + var2.dailyStreak + ". Gün \ud83d\udd25");
         var1.sendMessage("§f  Kazanılan: §a+" + var4 + " EdgeDinar \ud83e\ude99");
         var1.sendMessage("§f  Mevcut Bakiye: §e" + var2.dinar + " ED");
         var1.sendMessage("§8§m--------------------------------------------------");
         var1.playSound(var1.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.0F);
         var1.sendTitle("§6§lGÜNLÜK ÖDÜL", "§e+" + var4 + " EdgeDinar (" + var2.dailyStreak + ". Gün)", 10, 50, 10);
      }
   }

   public void checkSecretChest(Player var1, Location var2) {
      String var3 = LocalDate.now().toString();
      EdgeLobby.PlayerData var4 = this.getData(var1.getUniqueId());
      if (!var3.equals(var4.lastChestClaimDate)) {
         var4.claimedChestsToday.clear();
         var4.lastChestClaimDate = var3;
      }

      for (int var5 = 0; var5 < this.secretChests.size(); var5++) {
         Location var6 = this.secretChests.get(var5);
         if (var6.getWorld().equals(var2.getWorld()) && var6.distance(var2) <= 2.2) {
            String var7 = "CHEST_" + (var5 + 1);
            if (var4.claimedChestsToday.contains(var7)) {
               var1.sendMessage("§e[Keşif] §7Bu gizli hazineyi bugün zaten topladınız! (" + var4.claimedChestsToday.size() + "/10)");
               var1.playSound(var1.getLocation(), Sound.BLOCK_CHEST_LOCKED, 1.0F, 1.0F);
               return;
            }

            var4.claimedChestsToday.add(var7);
            var4.dinar += 25;
            this.saveData();
            var1.sendMessage("§6§l[GİZLİ HAZİNE BULUNDU!] §a+25 EdgeDinar §7kazandınız! (§e" + var4.claimedChestsToday.size() + "§7/§e10§7)");
            var1.playSound(var1.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.2F);
            var1.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, var2.clone().add(0.5, 1.0, 0.5), 25, 0.3, 0.5, 0.3, 0.1);
            return;
         }
      }
   }

   public void openMainMenu(Player var1) {
      EdgeLobby.PlayerData var2 = this.getData(var1.getUniqueId());
      Inventory var3 = Bukkit.createInventory(null, 54, "§8⭐ EdgeMC Lobi Menüsü");
      ItemStack var4 = this.createItem(Material.BLACK_STAINED_GLASS_PANE, " ");
      ItemStack var5 = this.createItem(Material.CYAN_STAINED_GLASS_PANE, " ");

      for (int var6 = 0; var6 < 54; var6++) {
         if (var6 < 9 || var6 >= 45 || var6 % 9 == 0 || var6 % 9 == 8) {
            var3.setItem(var6, var4);
         }
      }

      var3.setItem(4, var5);
      ItemStack var8 = new ItemStack(Material.PLAYER_HEAD);
      SkullMeta var7 = (SkullMeta)var8.getItemMeta();
      var7.setOwningPlayer(var1);
      var7.setDisplayName("§e§l\ud83d\udc64 " + var1.getName());
      var7.setLore(
         Arrays.asList(
            "§7\ud83e\ude99 EdgeDinar Bakiyeniz: §6§l" + var2.dinar + " ED",
            "§7\ud83c\udf81 Günlük Giriş Serisi: §a" + var2.dailyStreak + " Gün",
            "§7\ud83e\udded Gizli Sandıklar: §b" + var2.claimedChestsToday.size() + "/10",
            "§7⏱️ Lobi Süresi: §d" + var2.totalLobbyMinutes + " dk"
         )
      );
      var8.setItemMeta(var7);
      var3.setItem(4, var8);
      var3.setItem(
         20, this.createItem(Material.COMPASS, "§a§l\ud83c\udf32 EDGESMP SUNUCUSU", "§7Özel yetenekler, krallıklar ve ekonomi!", "§eKatılmak için tıklayın!")
      );
      var3.setItem(
         22, this.createItem(Material.DIAMOND_SWORD, "§c§l⚔️ EDGEPVP SUNUCUSU", "§7Köprü, Düellolar ve Liderlik Rekabeti!", "§eKatılmak için tıklayın!")
      );
      var3.setItem(
         24,
         this.createItem(
            Material.SLIME_BALL,
            "§a§l\ud83c\udfc3 SONSUZ PARKUR (ajParkour)",
            "§7Rastgele oluşan sonsuz parkurda yeteneğini göster!",
            "§fÖdül: §eHer zıplamada +5 EdgeDinar \ud83e\ude99",
            "§eBaşlamak için tıklayın!"
         )
      );
      var3.setItem(
         29,
         this.createItem(
            Material.ENDER_CHEST,
            "§6§l\ud83e\ude99 KOZMETİK & DİNAR MARKETİ",
            "§7Kanatlar, Auralar ve Sevimli Petler!",
            "§fMevcut Bakiye: §e" + var2.dinar + " ED",
            "§eMenüyü açmak için tıklayın!"
         )
      );
      var3.setItem(
         31,
         this.createItem(
            Material.EMERALD,
            "§b§l\ud83d\udd04 DİNAR DÖNÜŞTÜRÜCÜ",
            "§7EdgeDinar'larınızı SMP veya PvP parasına çevirin!",
            "§f10 Dinar §7= §a1 SMP Parası",
            "§f10 Dinar §7= §c100 PvP Parası",
            "§eDönüştürmek için tıklayın!"
         )
      );
      var3.setItem(
         33, this.createItem(Material.GOLD_BLOCK, "§e§l\ud83c\udf81 GÜNLÜK GİRİŞ ÖDÜLÜ", "§7Her gün bedava EdgeDinar kazanın!", "§eÖdülü almak için tıklayın!")
      );
      var3.setItem(49, this.createItem(Material.BARRIER, "§cMenüyü Kapat"));
      var1.openInventory(var3);
      var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.0F);
   }

   public void openCosmeticsMenu(Player var1) {
      EdgeLobby.PlayerData var2 = this.getData(var1.getUniqueId());
      Inventory var3 = Bukkit.createInventory(null, 45, "§8\ud83e\udebd Kozmetikler & Dinar Marketi");
      ItemStack var4 = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ");

      for (int var5 = 0; var5 < 45; var5++) {
         if (var5 < 9 || var5 >= 36 || var5 % 9 == 0 || var5 % 9 == 8) {
            var3.setItem(var5, var4);
         }
      }

      var3.setItem(
         19,
         this.createItem(
            Material.FEATHER,
            "§f§l\ud83e\udebd Melek Kanatları",
            "§7Işıltılı beyaz parçacık kanatları.",
            "§fFiyat: §e150 ED",
            var2.unlockedCosmetics.contains("WING_ANGEL")
               ? (var2.activeWings.equals("ANGEL") ? "§a✔ Kuşanıldı" : "§eTıkla ve Kuşan")
               : "§cSatın Almak İçin Tıkla"
         )
      );
      var3.setItem(
         20,
         this.createItem(
            Material.BLAZE_POWDER,
            "§c§l\ud83d\udd25 Alev Kanatları",
            "§7Ejderha alevi parçacıkları.",
            "§fFiyat: §e200 ED",
            var2.unlockedCosmetics.contains("WING_DEMON")
               ? (var2.activeWings.equals("DEMON") ? "§a✔ Kuşanıldı" : "§eTıkla ve Kuşan")
               : "§cSatın Almak İçin Tıkla"
         )
      );
      var3.setItem(
         21,
         this.createItem(
            Material.EMERALD,
            "§a§l\ud83d\udc8e Zümrüt Kanatları",
            "§7Yeşil ve sihirli doğa yıldızları.",
            "§fFiyat: §e250 ED",
            var2.unlockedCosmetics.contains("WING_EMERALD")
               ? (var2.activeWings.equals("EMERALD") ? "§a✔ Kuşanıldı" : "§eTıkla ve Kuşan")
               : "§cSatın Almak İçin Tıkla"
         )
      );
      var3.setItem(
         22,
         this.createItem(
            Material.ENDER_EYE,
            "§5§l\ud83d\udd2e Ender Kanatları",
            "§7Mor boyut kapısı parçacıkları.",
            "§fFiyat: §e300 ED",
            var2.unlockedCosmetics.contains("WING_ENDER")
               ? (var2.activeWings.equals("ENDER") ? "§a✔ Kuşanıldı" : "§eTıkla ve Kuşan")
               : "§cSatın Almak İçin Tıkla"
         )
      );
      var3.setItem(
         23,
         this.createItem(
            Material.POPPY,
            "§d§l❤️ Aşk Aurası",
            "§7Etrafınızda dönen kalpler.",
            "§fFiyat: §e75 ED",
            var2.unlockedCosmetics.contains("AURA_HEART")
               ? (var2.activeAura.equals("HEART") ? "§a✔ Kuşanıldı" : "§eTıkla ve Kuşan")
               : "§cSatın Almak İçin Tıkla"
         )
      );
      var3.setItem(
         24,
         this.createItem(
            Material.LIGHTNING_ROD,
            "§b§l⚡ Fırtına Aurası",
            "§7Vücudunuzdan çıkan elektrik kıvılcımları.",
            "§fFiyat: §e100 ED",
            var2.unlockedCosmetics.contains("AURA_STORM")
               ? (var2.activeAura.equals("STORM") ? "§a✔ Kuşanıldı" : "§eTıkla ve Kuşan")
               : "§cSatın Almak İçin Tıkla"
         )
      );
      var3.setItem(
         25,
         this.createItem(
            Material.SNOWBALL,
            "§f§l❄️ Kar Fırtınası",
            "§7Buz ve kar taneleri.",
            "§fFiyat: §e100 ED",
            var2.unlockedCosmetics.contains("AURA_SNOW") ? (var2.activeAura.equals("SNOW") ? "§a✔ Kuşanıldı" : "§eTıkla ve Kuşan") : "§cSatın Almak İçin Tıkla"
         )
      );
      var3.setItem(31, this.createItem(Material.BONE, "§6§l\ud83d\udc3e Evcil Hayvanlar (Pets)", "§7Pet kulübesini açmak için tıklayın!"));
      var3.setItem(40, this.createItem(Material.LAVA_BUCKET, "§c§lTüm Efektleri Çıkar", "§7Aktif kanat ve auraları kaldırır."));
      var3.setItem(36, this.createItem(Material.ARROW, "§7Geri Dön"));
      var1.openInventory(var3);
      var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.0F);
   }

   public void openPetsMenu(Player var1) {
      EdgeLobby.PlayerData var2 = this.getData(var1.getUniqueId());
      Inventory var3 = Bukkit.createInventory(null, 36, "§8\ud83d\udc3e Evcil Hayvan Kulübesi");
      var3.setItem(
         11,
         this.createItem(
            Material.BONE,
            "§b§l\ud83d\udc36 Sadık Kurtçuk",
            "§7Peşinizden koşan sevimli yavru kurt.",
            "§fFiyat: §e150 ED",
            var2.unlockedCosmetics.contains("PET_WOLF") ? (var2.activePet.equals("WOLF") ? "§a✔ Yanınızda" : "§eTıkla ve Çağır") : "§cSatın Almak İçin Tıkla"
         )
      );
      var3.setItem(
         12,
         this.createItem(
            Material.COD,
            "§d§l\ud83d\udc31 Mırnav Kedi",
            "§7Sevimli küçük kedi.",
            "§fFiyat: §e150 ED",
            var2.unlockedCosmetics.contains("PET_CAT") ? (var2.activePet.equals("CAT") ? "§a✔ Yanınızda" : "§eTıkla ve Çağır") : "§cSatın Almak İçin Tıkla"
         )
      );
      var3.setItem(
         13,
         this.createItem(
            Material.SWEET_BERRIES,
            "§6§l\ud83e\udd8a Kızıl Tilki",
            "§7Çevik yavru tilki.",
            "§fFiyat: §e200 ED",
            var2.unlockedCosmetics.contains("PET_FOX") ? (var2.activePet.equals("FOX") ? "§a✔ Yanınızda" : "§eTıkla ve Çağır") : "§cSatın Almak İçin Tıkla"
         )
      );
      var3.setItem(
         14,
         this.createItem(
            Material.BAMBOO,
            "§f§l\ud83d\udc3c Tembel Panda",
            "§7Bambu seven tatlı yavru panda.",
            "§fFiyat: §e250 ED",
            var2.unlockedCosmetics.contains("PET_PANDA") ? (var2.activePet.equals("PANDA") ? "§a✔ Yanınızda" : "§eTıkla ve Çağır") : "§cSatın Almak İçin Tıkla"
         )
      );
      var3.setItem(
         15,
         this.createItem(
            Material.IRON_BLOCK,
            "§7§l\ud83e\udd16 Mini Muhafız",
            "§7Sizi koruyan minik demir golem.",
            "§fFiyat: §e300 ED",
            var2.unlockedCosmetics.contains("PET_GOLEM") ? (var2.activePet.equals("GOLEM") ? "§a✔ Yanınızda" : "§eTıkla ve Çağır") : "§cSatın Almak İçin Tıkla"
         )
      );
      var3.setItem(22, this.createItem(Material.LEAD, "§c§lPeti Gönder", "§7Aktif peti kulübesine geri yollar."));
      var3.setItem(27, this.createItem(Material.ARROW, "§7Geri Dön"));
      var1.openInventory(var3);
      var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.0F);
   }

   public void openConvertMenu(Player var1) {
      EdgeLobby.PlayerData var2 = this.getData(var1.getUniqueId());
      Inventory var3 = Bukkit.createInventory(null, 27, "§8\ud83d\udd04 EdgeDinar Dönüştürücü");
      var3.setItem(
         11,
         this.createItem(
            Material.GOLD_INGOT,
            "§a§l\ud83c\udf32 EdgeSMP Parasına Dönüştür",
            "§7Oran: §e10 EdgeDinar §7= §a1 SMP Parası",
            "§fMevcut Dinar: §e" + var2.dinar + " ED",
            "§8---------------------------",
            "§e[Tıkla] 50 Dinar -> 5 SMP Parası",
            "§e[Sağ Tıkla] 100 Dinar -> 10 SMP Parası"
         )
      );
      var3.setItem(
         15,
         this.createItem(
            Material.DIAMOND,
            "§c§l⚔️ EdgePVP Parasına Dönüştür",
            "§7Oran: §e10 EdgeDinar §7= §c100 PvP Parası",
            "§fMevcut Dinar: §e" + var2.dinar + " ED",
            "§8---------------------------",
            "§e[Tıkla] 50 Dinar -> 500 PvP Parası",
            "§e[Sağ Tıkla] 100 Dinar -> 1000 PvP Parası"
         )
      );
      var3.setItem(18, this.createItem(Material.ARROW, "§7Geri Dön"));
      var1.openInventory(var3);
      var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.0F);
   }

   private ItemStack createItem(Material var1, String var2, String... var3) {
      ItemStack var4 = new ItemStack(var1);
      ItemMeta var5 = var4.getItemMeta();
      var5.setDisplayName(var2);
      if (var3 != null && var3.length > 0) {
         var5.setLore(Arrays.asList(var3));
      }

      var5.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ATTRIBUTES});
      var4.setItemMeta(var5);
      return var4;
   }

   @EventHandler
   public void onInventoryClick(InventoryClickEvent var1) {
      if (var1.getWhoClicked() instanceof Player) {
         Player var2 = (Player)var1.getWhoClicked();
         String var3 = var1.getView().getTitle();
         if (var2.getGameMode() != GameMode.CREATIVE) {
            if (var1.getSlot() == -999 || var1.getRawSlot() < 0) {
               var1.setCancelled(true);
               return;
            }

            if (var1.getView().getTitle().equalsIgnoreCase("Crafting") || var1.getClickedInventory() == var2.getInventory()) {
               var1.setCancelled(true);
            }
         }

         if (var3.contains("EdgeMC Lobi Menüsü") || var3.contains("Kozmetikler") || var3.contains("Evcil Hayvan") || var3.contains("Dönüştürücü")) {
            var1.setCancelled(true);
            ItemStack var4 = var1.getCurrentItem();
            if (var4 == null || var4.getType() == Material.AIR) {
               return;
            }

            EdgeLobby.PlayerData var5 = this.getData(var2.getUniqueId());
            Material var6 = var4.getType();
            if (var3.contains("EdgeMC Lobi Menüsü")) {
               if (var6 == Material.COMPASS) {
                  this.connectToServer(var2, "smp", "EdgeSMP");
               } else if (var6 == Material.DIAMOND_SWORD) {
                  this.connectToServer(var2, "kitpvp", "EdgePVP");
               } else if (var6 == Material.SLIME_BALL || var6 == Material.DIAMOND_BOOTS) {
                  var2.closeInventory();
                  var2.performCommand("ajp start");
               } else if (var6 == Material.ENDER_CHEST) {
                  this.openCosmeticsMenu(var2);
               } else if (var6 == Material.EMERALD) {
                  this.openConvertMenu(var2);
               } else if (var6 == Material.GOLD_BLOCK) {
                  var2.closeInventory();
                  this.claimDailyReward(var2);
               } else if (var6 == Material.BARRIER) {
                  var2.closeInventory();
               }
            } else if (var3.contains("Kozmetikler")) {
               if (var6 == Material.ARROW) {
                  this.openMainMenu(var2);
               } else if (var6 == Material.BONE) {
                  this.openPetsMenu(var2);
               } else if (var6 == Material.LAVA_BUCKET) {
                  var5.activeWings = "NONE";
                  var5.activeAura = "NONE";
                  this.despawnPet(var2);
                  var2.sendMessage("§c[EdgeLobby] Tüm aktif kozmetikler kaldırıldı.");
                  var2.playSound(var2.getLocation(), Sound.BLOCK_FIRE_EXTINGUISH, 1.0F, 1.0F);
                  this.openCosmeticsMenu(var2);
               } else {
                  this.handleCosmeticPurchaseOrEquip(var2, var4);
               }
            } else if (var3.contains("Evcil Hayvan")) {
               if (var6 == Material.ARROW) {
                  this.openCosmeticsMenu(var2);
               } else if (var6 == Material.LEAD) {
                  this.despawnPet(var2);
                  var2.sendMessage("§c[EdgeLobby] Evcil hayvanınız kulübeye geri döndü.");
                  var2.playSound(var2.getLocation(), Sound.ENTITY_CHICKEN_EGG, 1.0F, 1.0F);
                  this.openPetsMenu(var2);
               } else {
                  this.handlePetPurchaseOrEquip(var2, var4);
               }
            } else if (var3.contains("Dönüştürücü")) {
               if (var6 == Material.ARROW) {
                  this.openMainMenu(var2);
               } else if (var6 == Material.GOLD_INGOT) {
                  int var7 = var1.isRightClick() ? 100 : 50;
                  this.convertCurrencyToSMP(var2, var7);
               } else if (var6 == Material.DIAMOND) {
                  int var8 = var1.isRightClick() ? 100 : 50;
                  this.convertCurrencyToPvP(var2, var8);
               }
            }
         }
      }
   }

   private void handleCosmeticPurchaseOrEquip(Player var1, ItemStack var2) {
      EdgeLobby.PlayerData var3 = this.getData(var1.getUniqueId());
      Material var4 = var2.getType();
      String var5 = "";
      String var6 = "";
      short var7 = 0;
      if (var4 == Material.FEATHER) {
         var5 = "WING_ANGEL";
         var6 = "ANGEL";
         var7 = 150;
      } else if (var4 == Material.BLAZE_POWDER) {
         var5 = "WING_DEMON";
         var6 = "DEMON";
         var7 = 200;
      } else if (var4 == Material.EMERALD) {
         var5 = "WING_EMERALD";
         var6 = "EMERALD";
         var7 = 250;
      } else if (var4 == Material.ENDER_EYE) {
         var5 = "WING_ENDER";
         var6 = "ENDER";
         var7 = 300;
      } else if (var4 == Material.POPPY) {
         var5 = "AURA_HEART";
         var6 = "HEART";
         var7 = 75;
      } else if (var4 == Material.LIGHTNING_ROD) {
         var5 = "AURA_STORM";
         var6 = "STORM";
         var7 = 100;
      } else if (var4 == Material.SNOWBALL) {
         var5 = "AURA_SNOW";
         var6 = "SNOW";
         var7 = 100;
      }

      if (!var5.isEmpty()) {
         if (var3.unlockedCosmetics.contains(var5)) {
            if (var5.startsWith("WING_")) {
               var3.activeWings = var3.activeWings.equals(var6) ? "NONE" : var6;
            } else if (var5.startsWith("AURA_")) {
               var3.activeAura = var3.activeAura.equals(var6) ? "NONE" : var6;
            }

            var1.sendMessage("§a[Kozmetik] §eKozmetik durumu güncellendi!");
            var1.playSound(var1.getLocation(), Sound.ITEM_ARMOR_EQUIP_DIAMOND, 1.0F, 1.2F);
         } else if (var3.dinar >= var7) {
            var3.dinar -= var7;
            var3.unlockedCosmetics.add(var5);
            if (var5.startsWith("WING_")) {
               var3.activeWings = var6;
            } else if (var5.startsWith("AURA_")) {
               var3.activeAura = var6;
            }

            this.saveData();
            var1.sendMessage("§a[Kozmetik] §eTebrikler! Kozmetik satın alındı ve kuşanıldı. (-" + var7 + " ED)");
            var1.playSound(var1.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.2F);
         } else {
            var1.sendMessage("§c[Kozmetik] Yetersiz bakiye! Bu kozmetik için §e" + var7 + " ED §cgerekiyor. (Mevcut: " + var3.dinar + " ED)");
            var1.playSound(var1.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
         }

         this.openCosmeticsMenu(var1);
      }
   }

   private void handlePetPurchaseOrEquip(Player var1, ItemStack var2) {
      EdgeLobby.PlayerData var3 = this.getData(var1.getUniqueId());
      Material var4 = var2.getType();
      String var5 = "";
      String var6 = "";
      short var7 = 0;
      if (var4 == Material.BONE) {
         var5 = "PET_WOLF";
         var6 = "WOLF";
         var7 = 150;
      } else if (var4 == Material.COD) {
         var5 = "PET_CAT";
         var6 = "CAT";
         var7 = 150;
      } else if (var4 == Material.SWEET_BERRIES) {
         var5 = "PET_FOX";
         var6 = "FOX";
         var7 = 200;
      } else if (var4 == Material.BAMBOO) {
         var5 = "PET_PANDA";
         var6 = "PANDA";
         var7 = 250;
      } else if (var4 == Material.IRON_BLOCK) {
         var5 = "PET_GOLEM";
         var6 = "GOLEM";
         var7 = 300;
      }

      if (!var5.isEmpty()) {
         if (var3.unlockedCosmetics.contains(var5)) {
            this.spawnPet(var1, var6);
         } else if (var3.dinar >= var7) {
            var3.dinar -= var7;
            var3.unlockedCosmetics.add(var5);
            this.saveData();
            this.spawnPet(var1, var6);
            var1.sendMessage("§a[Pet] §eTebrikler! Evcil hayvan satın alındı. (-" + var7 + " ED)");
         } else {
            var1.sendMessage("§c[Pet] Yetersiz bakiye! Bu pet için §e" + var7 + " ED §cgerekiyor.");
            var1.playSound(var1.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
         }

         this.openPetsMenu(var1);
      }
   }

   private void convertCurrencyToSMP(Player var1, int var2) {
      EdgeLobby.PlayerData var3 = this.getData(var1.getUniqueId());
      if (var3.dinar < var2) {
         var1.sendMessage("§c[Dönüştürücü] Yetersiz EdgeDinar bakiyesi! (Gereken: " + var2 + " ED)");
         var1.playSound(var1.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
      } else {
         int var4 = var2 / 10;
         var3.dinar -= var2;
         this.saveData();
         Bukkit.getScheduler().runTaskAsynchronously(this, () -> {
            boolean var5 = this.executeRemoteRcon("213.142.159.20", 25575, "Esg3SmpRCON", "eco give " + var1.getName() + " " + var4);
            Bukkit.getScheduler().runTask(this, () -> {
               if (var5) {
                  var1.sendMessage("§8§m--------------------------------------------------");
                  var1.sendMessage("§a§l  DÖNÜŞTÜRME BAŞARILI! \ud83c\udf32");
                  var1.sendMessage("§f  Harcanan: §e" + var2 + " EdgeDinar");
                  var1.sendMessage("§f  Kazanılan: §a+" + var4 + " SMP Parası");
                  var1.sendMessage("§7  (Bakiye EdgeSMP hesabınıza eklendi!)");
                  var1.sendMessage("§8§m--------------------------------------------------");
                  var1.playSound(var1.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.2F);
               } else {
                  var1.sendMessage("§c[Dönüştürücü] SMP sunucusuna bağlanırken hata oluştu. Dinarınız iade edildi.");
                  var3.dinar += var2;
                  this.saveData();
               }
            });
         });
         this.openConvertMenu(var1);
      }
   }

   private void convertCurrencyToPvP(Player var1, int var2) {
      EdgeLobby.PlayerData var3 = this.getData(var1.getUniqueId());
      if (var3.dinar < var2) {
         var1.sendMessage("§c[Dönüştürücü] Yetersiz EdgeDinar bakiyesi! (Gereken: " + var2 + " ED)");
         var1.playSound(var1.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
      } else {
         int var4 = var2 / 10 * 100;
         var3.dinar -= var2;
         this.saveData();
         Bukkit.getScheduler().runTaskAsynchronously(this, () -> {
            boolean var5 = this.executeRemoteRcon("87.76.146.25", 25576, "RwgpMAufGktKv2sF", "edgecoin give " + var1.getName() + " " + var4);
            Bukkit.getScheduler().runTask(this, () -> {
               if (var5) {
                  var1.sendMessage("§8§m--------------------------------------------------");
                  var1.sendMessage("§a§l  DÖNÜŞTÜRME BAŞARILI! ⚔️");
                  var1.sendMessage("§f  Harcanan: §e" + var2 + " EdgeDinar");
                  var1.sendMessage("§f  Kazanılan: §c+" + var4 + " PvP Parası");
                  var1.sendMessage("§7  (Bakiye EdgePVP hesabınıza eklendi!)");
                  var1.sendMessage("§8§m--------------------------------------------------");
                  var1.playSound(var1.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.2F);
               } else {
                  var1.sendMessage("§c[Dönüştürücü] PvP sunucusuna bağlanırken hata oluştu. Dinarınız iade edildi.");
                  var3.dinar += var2;
                  this.saveData();
               }
            });
         });
         this.openConvertMenu(var1);
      }
   }

   @EventHandler
   public void onPlayerJoin(PlayerJoinEvent var1) {
      Player var2 = var1.getPlayer();
      var2.teleport(this.getSpawnLocation());
      this.giveLobbyItems(var2);
      var2.setGameMode(GameMode.ADVENTURE);
      var2.setFoodLevel(20);
      var2.setHealth(20.0);
      EdgeLobby.PlayerData var3 = this.getData(var2.getUniqueId());
      var3.username = var2.getName();
      var2.setAllowFlight(true);
      var2.setFlying(false);
      var2.sendTitle("§6§lEDGEMC NETWORK", "§eLobiye Hoş Geldiniz! \ud83e\ude99 Bakiye: " + var3.dinar + " ED", 10, 50, 10);
   }

   @EventHandler
   public void onPlayerToggleFlight(PlayerToggleFlightEvent var1) {
      Player var2 = var1.getPlayer();
      if (var2.getGameMode() != GameMode.CREATIVE && var2.getGameMode() != GameMode.SPECTATOR) {
         var1.setCancelled(true);
         var2.setAllowFlight(false);
         var2.setFlying(false);
         Vector var3 = var2.getLocation().getDirection().multiply(1.25).setY(0.85);
         var2.setVelocity(var3);
         var2.playSound(var2.getLocation(), Sound.ENTITY_BAT_TAKEOFF, 1.0F, 0.8F);
         var2.playSound(var2.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 0.6F, 1.2F);
         var2.getWorld().spawnParticle(Particle.CLOUD, var2.getLocation(), 15, 0.2, 0.1, 0.2, 0.1);
         var2.getWorld().spawnParticle(Particle.FIREWORK, var2.getLocation(), 10, 0.2, 0.2, 0.2, 0.05);
      }
   }

   @EventHandler
   public void onPlayerQuit(PlayerQuitEvent var1) {
      this.despawnPet(var1.getPlayer());
      this.saveData();
   }

   @EventHandler
   public void onPlayerInteract(PlayerInteractEvent var1) {
      Player var2 = var1.getPlayer();
      ItemStack var3 = var1.getItem();
      if (var1.getAction() == Action.RIGHT_CLICK_BLOCK && var1.getClickedBlock() != null) {
         this.checkSecretChest(var2, var1.getClickedBlock().getLocation());
      }

      if (var3 != null && var3.getType() != Material.AIR) {
         if (var1.getAction() == Action.RIGHT_CLICK_AIR || var1.getAction() == Action.RIGHT_CLICK_BLOCK) {
            Material var4 = var3.getType();
            if (var4 == Material.NETHER_STAR || var4 == Material.COMPASS) {
               this.openMainMenu(var2);
               var1.setCancelled(true);
            } else if (var4 == Material.ENDER_CHEST) {
               this.openCosmeticsMenu(var2);
               var1.setCancelled(true);
            } else if (var4 == Material.GOLD_INGOT) {
               this.claimDailyReward(var2);
               var1.setCancelled(true);
            } else if (var4 == Material.REDSTONE) {
               var2.removeResourcePacks();
               var2.sendMessage("§a[EdgeLobby] Doku paketleri sıfırlandı!");
               var1.setCancelled(true);
            }
         }
      }
   }

   @EventHandler
   public void onPlayerMove(PlayerMoveEvent var1) {
      Player var2 = var1.getPlayer();
      Location var3 = var1.getTo();
      if (var3 != null) {
         if (var2.getGameMode() != GameMode.CREATIVE && var2.getGameMode() != GameMode.SPECTATOR && var2.isOnGround() && !var2.getAllowFlight()) {
            var2.setAllowFlight(true);
         }

         if (var3.getY() < 50.0) {
            var2.teleport(this.getSpawnLocation());
            var2.playSound(var2.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0F, 1.0F);
         }
      }
   }

   @EventHandler
   public void onPlayerAjpJump(PlayerJumpEvent var1) {
      Player var2 = var1.getPlayer();
      if (var2 != null) {
         EdgeLobby.PlayerData var3 = this.getData(var2.getUniqueId());
         var3.dinar += 5;
         if (var1.getCurrentScore() > var3.parkourBestScore) {
            var3.parkourBestScore = var1.getCurrentScore();
         }

         this.saveData();
         var2.sendMessage("§a§l+5 EdgeDinar §7(Skor: §e" + var1.getCurrentScore() + "§7)");
         var2.playSound(var2.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.6F, 1.8F);
      }
   }

   @EventHandler
   public void onPlayerAjpEnd(PlayerEndParkourEvent var1) {
      Player var2 = var1.getPlayer();
      if (var2 != null) {
         int var3 = var1.getFallScore();
         if (var3 > 0) {
            int var4 = var3 * 5;
            var2.sendMessage("§8§m--------------------------------------------------");
            var2.sendMessage("§6§l           PARKUR TAMAMLANDI! \ud83c\udfc6");
            var2.sendMessage("§f  Toplam Zıplama: §e" + var3);
            var2.sendMessage("§f  Kazanılan Ödül: §a+" + var4 + " EdgeDinar \ud83e\ude99");
            var2.sendMessage("§8§m--------------------------------------------------");
            var2.playSound(var2.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.2F);
         }
      }
   }

   @EventHandler
   public void onBlockBreak(BlockBreakEvent var1) {
      if (var1.getPlayer().getGameMode() != GameMode.CREATIVE) {
         var1.setCancelled(true);
      }
   }

   @EventHandler
   public void onBlockPlace(BlockPlaceEvent var1) {
      if (var1.getPlayer().getGameMode() != GameMode.CREATIVE) {
         var1.setCancelled(true);
      }
   }

   @EventHandler
   public void onDamage(EntityDamageEvent var1) {
      var1.setCancelled(true);
   }

   @EventHandler
   public void onFood(FoodLevelChangeEvent var1) {
      var1.setCancelled(true);
   }

   @EventHandler
   public void onDrop(PlayerDropItemEvent var1) {
      if (var1.getPlayer().getGameMode() != GameMode.CREATIVE) {
         var1.setCancelled(true);
      }
   }

   @EventHandler
   public void onPickup(EntityPickupItemEvent var1) {
      if (var1.getEntity() instanceof Player && ((Player)var1.getEntity()).getGameMode() != GameMode.CREATIVE) {
         var1.setCancelled(true);
      }
   }

   @EventHandler
   public void onSwapHand(PlayerSwapHandItemsEvent var1) {
      if (var1.getPlayer().getGameMode() != GameMode.CREATIVE) {
         var1.setCancelled(true);
      }
   }

   @EventHandler
   public void onWeather(WeatherChangeEvent var1) {
      if (var1.toWeatherState()) {
         var1.setCancelled(true);
      }
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      String var5 = var2.getName().toLowerCase();
      if (!var5.equals("menu") && !var5.equals("edgemenu")) {
         if (var5.equals("smp")) {
            if (var1 instanceof Player) {
               this.connectToServer((Player)var1, "smp", "EdgeSMP");
            }

            return true;
         } else if (!var5.equals("kitpvp") && !var5.equals("pvp")) {
            if (var5.equals("site") || var5.equals("magaza") || var5.equals("store")) {
               var1.sendMessage("§8§m--------------------------------------------------");
               var1.sendMessage("§6§l          EDGEMC RESMİ WEB SİTESİ");
               var1.sendMessage("§f Web: §e" + CFG("site", "https://ornek.com") + "");
               var1.sendMessage("§f Mağaza: §e" + CFG("site", "https://ornek.com") + "/magaza");
               var1.sendMessage("§8§m--------------------------------------------------");
               return true;
            } else if (var5.equals("lobi")) {
               if (var1 instanceof Player) {
                  ((Player)var1).teleport(this.getSpawnLocation());
               }

               return true;
            } else if (var5.equals("gunluk")) {
               if (var1 instanceof Player) {
                  this.claimDailyReward((Player)var1);
               }

               return true;
            } else if (var5.equals("kozmetik")) {
               if (var1 instanceof Player) {
                  this.openCosmeticsMenu((Player)var1);
               }

               return true;
            } else if (var5.equals("donustur")) {
               if (var1 instanceof Player) {
                  this.openConvertMenu((Player)var1);
               }

               return true;
            } else if (var5.equals("parkur")) {
               if (!(var1 instanceof Player var20)) {
                  var1.sendMessage("Bu komut sadece oyuncular içindir.");
                  return true;
               } else {
                  if (var4.length > 0) {
                     if (var4[0].equalsIgnoreCase("setup") && var20.hasPermission("edgemc.admin")) {
                        var20.performCommand("ajp setup");
                        return true;
                     }

                     if (var4[0].equalsIgnoreCase("top") || var4[0].equalsIgnoreCase("siralama")) {
                        var20.performCommand("ajp top");
                        return true;
                     }

                     if (var4[0].equalsIgnoreCase("stats") || var4[0].equalsIgnoreCase("istatistik")) {
                        var20.performCommand("ajp stats");
                        return true;
                     }

                     if (var4[0].equalsIgnoreCase("leave") || var4[0].equalsIgnoreCase("cik") || var4[0].equalsIgnoreCase("çık")) {
                        var20.performCommand("ajp leave");
                        return true;
                     }
                  }

                  var20.performCommand("ajp start");
                  return true;
               }
            } else if (!var5.equals("sandik") && !var5.equals("sandık")) {
               if (var5.equals("dinar")) {
                  if (var4.length == 0) {
                     if (var1 instanceof Player) {
                        EdgeLobby.PlayerData var19 = this.getData(((Player)var1).getUniqueId());
                        var1.sendMessage("§6§l[EdgeDinar] §fMevcut bakiyeniz: §e" + var19.dinar + " ED \ud83e\ude99");
                        var1.sendMessage("§7Kozmetikler için §e/kozmetik§7, dönüştürmek için §e/donustur §7yazabilirsiniz.");
                     }

                     return true;
                  }

                  if (var4[0].equalsIgnoreCase("ver") && var1.hasPermission("edgemc.admin")) {
                     if (var4.length < 3) {
                        var1.sendMessage("§cKullanım: /dinar ver <oyuncu> <miktar>");
                        return true;
                     }

                     Player var18 = Bukkit.getPlayer(var4[1]);
                     int var24 = Integer.parseInt(var4[2]);
                     if (var18 != null) {
                        EdgeLobby.PlayerData var26 = this.getData(var18.getUniqueId());
                        var26.dinar += var24;
                        this.saveData();
                        var1.sendMessage("§a[EdgeDinar] " + var18.getName() + " kullanıcısına " + var24 + " ED verildi.");
                        var18.sendMessage("§a[EdgeDinar] Hesabınıza §e+" + var24 + " EdgeDinar §aeklendi!");
                     }

                     return true;
                  }
               }

               if (var5.equals("edgelobby") || var5.equals("lobbyadmin")) {
                  if (!var1.hasPermission("edgemc.admin")) {
                     var1.sendMessage("§cBu komutu kullanmak için yetkiniz yok.");
                     return true;
                  }

                  if (var4.length == 0 || var4[0].equalsIgnoreCase("yardim") || var4[0].equalsIgnoreCase("help")) {
                     var1.sendMessage("§8§m--------------------------------------------------");
                     var1.sendMessage("§6§l          EDGEMC LOBİ YÖNETİM PANELİ");
                     var1.sendMessage("§e /edgelobby setspawn §7- Lobi doğma noktasını ayarlar.");
                     var1.sendMessage("§e /edgelobby setparkur baslangic §7- Parkur başlangıç noktasını ayarlar.");
                     var1.sendMessage("§e /edgelobby setparkur bitis §7- Parkur bitiş noktasını ayarlar.");
                     var1.sendMessage("§e /sandik ekle §7- Baktığın bloğu gizli sandık yapar.");
                     var1.sendMessage("§e /sandik sil §7- En yakın gizli sandığı siler.");
                     var1.sendMessage("§e /sandik liste §7- Tüm sandıkları listeler.");
                     var1.sendMessage("§e /dinar ver <oyuncu> <miktar> §7- Dinar verir.");
                     var1.sendMessage("§8§m--------------------------------------------------");
                     return true;
                  }

                  if (var4[0].equalsIgnoreCase("setspawn") && var1 instanceof Player) {
                     this.spawnLocation = ((Player)var1).getLocation().clone();
                     this.saveLocations();
                     var1.sendMessage("§a[EdgeLobby] Lobi doğma noktası (spawn) güncellendi!");
                     return true;
                  }

                  if (var4[0].equalsIgnoreCase("setparkur") && var1 instanceof Player var17) {
                     if (var4.length > 1 && var4[1].equalsIgnoreCase("baslangic")) {
                        this.parkourStart = var17.getLocation().clone();
                        this.saveLocations();
                        var17.sendMessage("§a[EdgeLobby] Parkur başlangıç noktası ayarlandı!");
                        return true;
                     }

                     if (var4.length > 1 && var4[1].equalsIgnoreCase("bitis")) {
                        this.parkourEnd = var17.getLocation().clone();
                        this.saveLocations();
                        var17.sendMessage("§a[EdgeLobby] Parkur bitiş noktası ayarlandı!");
                        return true;
                     }

                     var17.sendMessage("§cKullanım: /edgelobby setparkur <baslangic|bitis>");
                     return true;
                  }
               }

               return false;
            } else if (!var1.hasPermission("edgemc.admin")) {
               var1.sendMessage("§cBu komutu kullanmak için yetkiniz yok.");
               return true;
            } else if (!(var1 instanceof Player var6)) {
               var1.sendMessage("Bu komut sadece oyuncular içindir.");
               return true;
            } else if (var4.length == 0 || var4[0].equalsIgnoreCase("yardim") || var4[0].equalsIgnoreCase("help")) {
               var6.sendMessage("§8§m--------------------------------------------------");
               var6.sendMessage("§6§l      GİZLİ SANDIK YÖNETİM KOMUTLARI");
               var6.sendMessage("§e /sandik ekle §7- Baktığın bloğu veya durduğun yeri gizli sandık yapar.");
               var6.sendMessage("§e /sandik sil §7- En yakınındaki gizli sandığı siler.");
               var6.sendMessage("§e /sandik liste §7- Tüm gizli sandıkları listeler.");
               var6.sendMessage("§e /sandik tp <no> §7- Numarası verilen sandığa ışınlar.");
               var6.sendMessage("§8§m--------------------------------------------------");
               return true;
            } else if (!var4[0].equalsIgnoreCase("ekle") && !var4[0].equalsIgnoreCase("add")) {
               if (!var4[0].equalsIgnoreCase("sil") && !var4[0].equalsIgnoreCase("remove") && !var4[0].equalsIgnoreCase("del")) {
                  if (!var4[0].equalsIgnoreCase("liste") && !var4[0].equalsIgnoreCase("list")) {
                     if (!var4[0].equalsIgnoreCase("tp")) {
                        return true;
                     } else if (var4.length < 2) {
                        var6.sendMessage("§cKullanım: /sandik tp <no>");
                        return true;
                     } else {
                        try {
                           int var23 = Integer.parseInt(var4[1]) - 1;
                           if (var23 >= 0 && var23 < this.secretChests.size()) {
                              var6.teleport(this.secretChests.get(var23).clone().add(0.5, 1.0, 0.5));
                              var6.sendMessage("§a[Sandık] #" + (var23 + 1) + " numaralı sandığa ışınlandınız!");
                           } else {
                              var6.sendMessage("§cGeçersiz sandık numarası! (1 - " + this.secretChests.size() + ")");
                           }
                        } catch (NumberFormatException var16) {
                           var6.sendMessage("§cLütfen geçerli bir sayı girin.");
                        }

                        return true;
                     }
                  } else {
                     var6.sendMessage("§8§m--------------------------------------------------");
                     var6.sendMessage("§6§l      KAYITLI GİZLİ SANDIKLAR (" + this.secretChests.size() + " Adet)");

                     for (int var22 = 0; var22 < this.secretChests.size(); var22++) {
                        Location var25 = this.secretChests.get(var22);
                        double var27 = var25.getWorld().equals(var6.getWorld()) ? var25.distance(var6.getLocation()) : -1.0;
                        String var28 = var27 >= 0.0 ? String.format("§7(%.1fm uzakta)", var27) : "§7(Farklı dünya)";
                        var6.sendMessage(" §e#" + (var22 + 1) + " §f[" + var25.getBlockX() + ", " + var25.getBlockY() + ", " + var25.getBlockZ() + "] " + var28);
                     }

                     var6.sendMessage("§8§m--------------------------------------------------");
                     return true;
                  }
               } else if (this.secretChests.isEmpty()) {
                  var6.sendMessage("§c[Sandık] Kayıtlı hiç sandık yok.");
                  return true;
               } else {
                  Location var21 = var6.getLocation();
                  Location var8 = null;
                  double var9 = Double.MAX_VALUE;
                  int var11 = -1;

                  for (int var12 = 0; var12 < this.secretChests.size(); var12++) {
                     Location var13 = this.secretChests.get(var12);
                     if (var13.getWorld().equals(var21.getWorld())) {
                        double var14 = var13.distance(var21);
                        if (var14 < var9) {
                           var9 = var14;
                           var8 = var13;
                           var11 = var12;
                        }
                     }
                  }

                  if (var8 != null && var9 <= 10.0) {
                     this.secretChests.remove(var11);
                     this.saveLocations();
                     var6.sendMessage("§a[Sandık] En yakındaki gizli sandık (#" + (var11 + 1) + ") başarıyla silindi!");
                     var6.playSound(var6.getLocation(), Sound.BLOCK_ANVIL_BREAK, 1.0F, 1.0F);
                  } else {
                     var6.sendMessage("§c[Sandık] 10 blok yakınınızda kayıtlı sandık bulunamadı.");
                  }

                  return true;
               }
            } else {
               Location var7 = var6.getTargetBlockExact(5) != null ? var6.getTargetBlockExact(5).getLocation() : var6.getLocation().getBlock().getLocation();
               var7.getBlock().setType(Material.CHEST);
               this.secretChests.add(var7);
               this.saveLocations();
               var6.sendMessage(
                  "§a[Sandık] Yeni gizli sandık #"
                     + this.secretChests.size()
                     + " başarıyla eklendi! ("
                     + var7.getBlockX()
                     + ", "
                     + var7.getBlockY()
                     + ", "
                     + var7.getBlockZ()
                     + ")"
               );
               var6.playSound(var6.getLocation(), Sound.BLOCK_CHEST_OPEN, 1.0F, 1.2F);
               var6.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, var7.clone().add(0.5, 1.0, 0.5), 30, 0.3, 0.5, 0.3, 0.1);
               return true;
            }
         } else {
            if (var1 instanceof Player) {
               this.connectToServer((Player)var1, "kitpvp", "EdgePVP");
            }

            return true;
         }
      } else {
         if (var1 instanceof Player) {
            this.openMainMenu((Player)var1);
         }

         return true;
      }
   }

   public static class EdgeLobbyExpansion extends PlaceholderExpansion {
      private final EdgeLobby plugin;

      public EdgeLobbyExpansion(EdgeLobby var1) {
         this.plugin = var1;
      }

      public String getIdentifier() {
         return "edgelobby";
      }

      public String getAuthor() {
         return "OriginEdge";
      }

      public String getVersion() {
         return "5.0.0";
      }

      public boolean persist() {
         return true;
      }

      public boolean canRegister() {
         return true;
      }

      public String onPlaceholderRequest(Player var1, String var2) {
         if (var1 == null) {
            return "";
         } else {
            EdgeLobby.PlayerData var3 = this.plugin.getData(var1.getUniqueId());
            if (var3 == null) {
               return "0";
            } else if (var2.equalsIgnoreCase("dinar")
               || var2.equalsIgnoreCase("edgedinar")
               || var2.equalsIgnoreCase("coins")
               || var2.equalsIgnoreCase("bakiye")) {
               return String.valueOf(var3.dinar);
            } else if (var2.equalsIgnoreCase("dinar_formatted")) {
               return String.format("%,d", var3.dinar);
            } else if (var2.equalsIgnoreCase("streak") || var2.equalsIgnoreCase("daily_streak")) {
               return String.valueOf(var3.dailyStreak);
            } else if (var2.equalsIgnoreCase("pet")) {
               return var3.activePet.equals("NONE") ? "Yok" : var3.activePet;
            } else if (var2.equalsIgnoreCase("wings")) {
               return var3.activeWings.equals("NONE") ? "Yok" : var3.activeWings;
            } else if (var2.equalsIgnoreCase("aura")) {
               return var3.activeAura.equals("NONE") ? "Yok" : var3.activeAura;
            } else if (var2.equalsIgnoreCase("parkour_best")) {
               return var3.parkourBestTimeMs == 0L ? "Yok" : String.format("%.2fs", var3.parkourBestTimeMs / 1000.0);
            } else {
               return null;
            }
         }
      }
   }

   public static class LocationDto {
      public String world = "world";
      public double x;
      public double y;
      public double z;
      public float yaw;
      public float pitch;

      public LocationDto() {
      }

      public LocationDto(Location var1) {
         if (var1 != null) {
            this.world = var1.getWorld() != null ? var1.getWorld().getName() : "world";
            this.x = var1.getX();
            this.y = var1.getY();
            this.z = var1.getZ();
            this.yaw = var1.getYaw();
            this.pitch = var1.getPitch();
         }
      }

      public Location toLocation() {
         World var1 = Bukkit.getWorld(this.world);
         if (var1 == null && !Bukkit.getWorlds().isEmpty()) {
            var1 = (World)Bukkit.getWorlds().get(0);
         }

         return var1 != null ? new Location(var1, this.x, this.y, this.z, this.yaw, this.pitch) : null;
      }
   }

   public static class LocationsConfig {
      public EdgeLobby.LocationDto spawn;
      public EdgeLobby.LocationDto parkourStart;
      public EdgeLobby.LocationDto parkourEnd;
      public List<EdgeLobby.LocationDto> chests = new ArrayList<>();
   }

   public static class PlayerData {
      public String username = "";
      public int dinar = 50;
      public int dailyStreak = 0;
      public String lastDailyClaimDate = "";
      public Set<String> claimedChestsToday = new HashSet<>();
      public String lastChestClaimDate = "";
      public Set<String> unlockedCosmetics = new HashSet<>();
      public String activeWings = "NONE";
      public String activeAura = "NONE";
      public String activePet = "NONE";
      public long parkourBestTimeMs = 0L;
      public int parkourBestScore = 0;
      public long totalLobbyMinutes = 0L;
   }
}
