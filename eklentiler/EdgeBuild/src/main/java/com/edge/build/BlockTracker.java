package com.edge.build;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.world.WorldSaveEvent;

public class BlockTracker implements Listener {
   private final EdgeBuild plugin;
   private final Map<Location, UUID> placedSpawners = new ConcurrentHashMap<>();
   private File dataFile;
   private FileConfiguration dataConfig;

   public BlockTracker(EdgeBuild var1) {
      this.plugin = var1;
      this.dataFile = new File(var1.getDataFolder(), "spawners.yml");
      this.loadData();
   }

   @EventHandler
   public void onBlockPlace(BlockPlaceEvent var1) {
      Player var2 = var1.getPlayer();
      Block var3 = var1.getBlock();
      if (var3.getType() == Material.SPAWNER) {
         this.placedSpawners.put(var3.getLocation(), var2.getUniqueId());
      }
   }

   @EventHandler
   public void onBlockBreak(BlockBreakEvent var1) {
      Player var2 = var1.getPlayer();
      Block var3 = var1.getBlock();
      Location var4 = var3.getLocation();
      if (var3.getType() == Material.SPAWNER) {
         if (var2.getGameMode() == GameMode.CREATIVE) {
            this.placedSpawners.remove(var4);
         } else {
            UUID var5 = this.placedSpawners.get(var4);
            if (var5 == null) {
               if (var2.isOp() || var2.hasPermission("edgebuild.admin")) {
                  ;
               }
            } else if (var5.equals(var2.getUniqueId())) {
               this.placedSpawners.remove(var4);
            } else if (!var2.isOp() && !var2.hasPermission("edgebuild.admin")) {
               var1.setCancelled(true);
               Player var6 = this.plugin.getServer().getPlayer(var5);
               String var7 = var6 != null ? var6.getName() : "Bilinmeyen";
               var2.sendMessage(ChatColor.RED + "Bu spawner'i " + var7 + " koydu! Sadece o kirebilir.");
            } else {
               this.placedSpawners.remove(var4);
            }
         }
      }
   }

   @EventHandler
   public void onWorldSave(WorldSaveEvent var1) {
      if (var1.getWorld().getName().equals("world")) {
         this.saveData();
      }
   }

   private void loadData() {
      if (!this.plugin.getDataFolder().exists()) {
         this.plugin.getDataFolder().mkdirs();
      }

      if (!this.dataFile.exists()) {
         try {
            this.dataFile.createNewFile();
         } catch (IOException var10) {
            this.plugin.getLogger().severe("spawners.yml olusturulamadi!");
         }
      }

      this.dataConfig = YamlConfiguration.loadConfiguration(this.dataFile);
      if (this.dataConfig.contains("spawners")) {
         for (String var2 : this.dataConfig.getConfigurationSection("spawners").getKeys(false)) {
            try {
               String var3 = this.dataConfig.getString("spawners." + var2);
               if (var3 != null) {
                  String[] var4 = var2.split(":");
                  if (var4.length == 4) {
                     World var5 = this.plugin.getServer().getWorld(var4[0]);
                     if (var5 != null) {
                        int var6 = Integer.parseInt(var4[1]);
                        int var7 = Integer.parseInt(var4[2]);
                        int var8 = Integer.parseInt(var4[3]);
                        this.placedSpawners.put(new Location(var5, var6, var7, var8), UUID.fromString(var3));
                     }
                  }
               }
            } catch (Exception var9) {
            }
         }
      }

      this.plugin.getLogger().info(this.placedSpawners.size() + " spawner yuklendi.");
   }

   public void saveData() {
      this.dataConfig = new YamlConfiguration();

      for (Entry var2 : this.placedSpawners.entrySet()) {
         Location var3 = (Location)var2.getKey();
         String var4 = var3.getWorld().getName() + ":" + var3.getBlockX() + ":" + var3.getBlockY() + ":" + var3.getBlockZ();
         this.dataConfig.set("spawners." + var4, ((UUID)var2.getValue()).toString());
      }

      try {
         this.dataConfig.save(this.dataFile);
      } catch (IOException var5) {
         this.plugin.getLogger().severe("spawners.yml kaydedilemedi!");
      }
   }

   public void onDisable() {
      this.saveData();
   }

   public Map<Location, UUID> getPlacedSpawners() {
      return this.placedSpawners;
   }
}
