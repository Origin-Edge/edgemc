package xyz.edgemc.bridge;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class EdgeNetworkBridge extends JavaPlugin implements CommandExecutor, Listener {
   private Location smpSpawnLoc;

   public void onEnable() {
      this.getServer().getMessenger().registerOutgoingPluginChannel(this, "BungeeCord");
      if (this.getCommand("lobi") != null) {
         this.getCommand("lobi").setExecutor(this);
      }

      if (this.getCommand("lobby") != null) {
         this.getCommand("lobby").setExecutor(this);
      }

      if (this.getCommand("hub") != null) {
         this.getCommand("hub").setExecutor(this);
      }

      if (this.getCommand("kitpvp") != null) {
         this.getCommand("kitpvp").setExecutor(this);
      }

      if (this.getCommand("smp") != null) {
         this.getCommand("smp").setExecutor(this);
      }

      if (this.getCommand("spawn") != null) {
         this.getCommand("spawn").setExecutor(this);
      }

      if (this.getCommand("smplobi") != null) {
         this.getCommand("smplobi").setExecutor(this);
      }

      this.getServer().getPluginManager().registerEvents(this, this);
      this.loadSpawnLocation();
      this.getLogger().info("EdgeNetworkBridge v1.2.0 enabled successfully with /spawn and /lobi support!");
   }

   public void onDisable() {
      this.getLogger().info("EdgeNetworkBridge disabled.");
   }

   public void loadSpawnLocation() {
      World var1 = Bukkit.getWorld("lobby");
      if (var1 == null) {
         var1 = Bukkit.getWorld("world");
      }

      if (var1 != null) {
         this.smpSpawnLoc = new Location(var1, 621.5, 107.0, 850.5, 0.0F, 0.0F);
      }
   }

   public Location getSmpSpawn() {
      if (this.smpSpawnLoc == null || this.smpSpawnLoc.getWorld() == null) {
         this.loadSpawnLocation();
      }

      if (this.smpSpawnLoc != null && this.smpSpawnLoc.getWorld() != null) {
         return this.smpSpawnLoc;
      } else {
         World var1 = Bukkit.getWorlds().isEmpty() ? null : (World)Bukkit.getWorlds().get(0);
         return var1 != null ? var1.getSpawnLocation() : null;
      }
   }

   public void sendToServer(Player var1, String var2, String var3) {
      var1.sendMessage("§6§lEDGEMC NETWORK §8» §a" + var3 + " sunucusuna aktarılıyorsunuz...");
      var1.sendTitle("§a§lBAĞLANILIYOR...", "§e" + var3 + " Sunucusuna Geçiliyor", 10, 30, 10);
      var1.playSound(var1.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0F, 1.2F);

      try {
         ByteArrayOutputStream var4 = new ByteArrayOutputStream();
         DataOutputStream var5 = new DataOutputStream(var4);
         var5.writeUTF("Connect");
         var5.writeUTF(var2);
         var1.sendPluginMessage(this, "BungeeCord", var4.toByteArray());
      } catch (Exception var6) {
         var1.performCommand("server " + var2);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onPlayerRespawn(PlayerRespawnEvent var1) {
      if (!var1.isBedSpawn() && !var1.isAnchorSpawn()) {
         Location var2 = this.getSmpSpawn();
         if (var2 != null) {
            var1.setRespawnLocation(var2);
         }
      }
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (var1 instanceof Player var8) {
         String var9 = var2.getName().toLowerCase();
         if (var9.equals("lobi") || var9.equals("lobby") || var9.equals("hub")) {
            this.sendToServer(var8, "lobby", "Ana Lobi");
            return true;
         } else if (var9.equals("kitpvp")) {
            var8.sendMessage("§6§lEDGEMC NETWORK §8» §cKitPvP sunucusu çok yakında hizmete girecektir!");
            var8.playSound(var8.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
            return true;
         } else if (var9.equals("smp")) {
            var8.sendMessage("§6§lEDGEMC NETWORK §8» §aZaten Survival SMP sunucusundasınız! SMP başlangıç noktasına gitmek için: §e§l/spawn");
            return true;
         } else if (!var9.equals("spawn") && !var9.equals("smplobi")) {
            return false;
         } else {
            Location var7 = this.getSmpSpawn();
            if (var7 != null) {
               var8.teleport(var7);
               var8.sendMessage("§6§lEDGEMC NETWORK §8» §eSMP Lobi / Spawn alanına başarıyla ışınlandınız!");
               var8.sendTitle("§e§lSMP SPAWN", "§7Başlangıç alanındasınız", 10, 25, 10);
               var8.playSound(var8.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0F, 1.0F);
            } else {
               var8.sendMessage("§cSpawn noktası bulunamadı!");
            }

            return true;
         }
      } else if (var4.length > 0 && (var2.getName().equalsIgnoreCase("spawn") || var2.getName().equalsIgnoreCase("smplobi"))) {
         Player var5 = Bukkit.getPlayer(var4[0]);
         if (var5 != null) {
            Location var6 = this.getSmpSpawn();
            if (var6 != null) {
               var5.teleport(var6);
               var5.sendMessage("§6§lEDGEMC NETWORK §8» §eSMP Spawn/Lobi alanına ışınlandınız!");
               var1.sendMessage("§a" + var5.getName() + " SMP spawn alanına ışınlandı.");
            }
         }

         return true;
      } else {
         var1.sendMessage("Bu komut yalnızca oyuncular içindir.");
         return true;
      }
   }
}
