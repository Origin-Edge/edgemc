package com.edge.build;

import org.bukkit.plugin.java.JavaPlugin;

public class EdgeBuild extends JavaPlugin {
   private static EdgeBuild instance;
   private BlockTracker tracker;

   public void onEnable() {
      instance = this;
      if (!this.getDataFolder().exists()) {
         this.getDataFolder().mkdirs();
      }

      this.tracker = new BlockTracker(this);
      this.getServer().getPluginManager().registerEvents(this.tracker, this);
      this.getLogger().info("EdgeBuild aktif! Spawner koruma.");
   }

   public void onDisable() {
      if (this.tracker != null) {
         this.tracker.onDisable();
      }
   }

   public static EdgeBuild getInstance() {
      return instance;
   }

   public BlockTracker getTracker() {
      return this.tracker;
   }
}
