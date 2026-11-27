package com.edge.sell;

import java.util.HashMap;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;

public class PriceManager {
   private final Map<Material, Double> prices = new HashMap<>();
   private final double defaultPrice;

   public PriceManager(EdgeSell var1) {
      FileConfiguration var2 = var1.getConfig();
      this.defaultPrice = var2.getDouble("default-price", 1.0);
      if (var2.isConfigurationSection("prices")) {
         for (String var4 : var2.getConfigurationSection("prices").getKeys(false)) {
            try {
               Material var5 = Material.valueOf(var4.toUpperCase());
               double var6 = var2.getDouble("prices." + var4);
               this.prices.put(var5, var6);
            } catch (IllegalArgumentException var8) {
               var1.getLogger().warning("Gecersiz material: " + var4);
            }
         }
      }
   }

   public double getPrice(Material var1) {
      return this.prices.getOrDefault(var1, this.defaultPrice);
   }

   public int getPriceCount() {
      return this.prices.size();
   }
}
