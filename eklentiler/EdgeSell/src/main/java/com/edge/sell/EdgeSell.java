package com.edge.sell;

import org.bukkit.plugin.java.JavaPlugin;

public class EdgeSell extends JavaPlugin {
   private static EdgeSell instance;
   private PriceManager priceManager;

   public void onEnable() {
      instance = this;
      this.saveDefaultConfig();
      this.priceManager = new PriceManager(this);
      this.getCommand("sat").setExecutor(new SellCommand(this));
      this.getLogger().info("EdgeSell aktif! " + this.priceManager.getPriceCount() + " urun fiyat listesi yuklendi.");
   }

   public static EdgeSell getInstance() {
      return instance;
   }

   public PriceManager getPriceManager() {
      return this.priceManager;
   }
}
