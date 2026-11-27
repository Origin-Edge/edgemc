package com.edge.heads;

import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.java.JavaPlugin;

public class EdgeHeads extends JavaPlugin implements Listener {
   private double chance = 0.1;

   public void onEnable() {
      this.saveDefaultConfig();
      this.chance = this.getConfig().getDouble("chance", 0.1);
      this.getServer().getPluginManager().registerEvents(this, this);
      this.getLogger().info("EdgeHeads v1.0 enabled. Kafa dusme sansi: %" + (int)Math.round(this.chance * 100.0));
   }

   @EventHandler
   public void onDeath(PlayerDeathEvent var1) {
      if (ThreadLocalRandom.current().nextDouble() < this.chance) {
         ItemStack var2 = new ItemStack(Material.PLAYER_HEAD);
         if (var2.getItemMeta() instanceof SkullMeta var4) {
            var4.setPlayerProfile(var1.getEntity().getPlayerProfile());
            var2.setItemMeta(var4);
         }

         var1.getDrops().add(var2);
      }
   }
}
