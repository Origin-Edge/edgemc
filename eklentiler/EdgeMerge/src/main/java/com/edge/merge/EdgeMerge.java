package com.edge.merge;

import com.dgspawners.DGspawners;
import com.dgspawners.managers.SpawnerManager;
import com.dgspawners.models.SpawnerData;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public class EdgeMerge extends JavaPlugin implements Listener {
   private static EdgeMerge instance;
   private DGspawners dgp;

   public void onEnable() {
      instance = this;
      this.dgp = (DGspawners)this.getServer().getPluginManager().getPlugin("DGspawners");
      if (this.dgp == null) {
         this.getLogger().severe("DGspawners bulunamadi, plugin kapatiliyor.");
         this.getServer().getPluginManager().disablePlugin(this);
      } else {
         PlayerInteractEvent.getHandlerList().unregister(this.dgp.getSpawnerListener());
         this.getServer().getPluginManager().registerEvents(this, this);
         this.getLogger().info("EdgeMerge v2.0 enabled. Shift+sag tik ile spawner merge aktif.");
      }
   }

   @EventHandler
   public void onInteract(PlayerInteractEvent var1) {
      if (var1.getAction() == Action.RIGHT_CLICK_BLOCK) {
         Block var2 = var1.getClickedBlock();
         if (var2 != null && var2.getType() == Material.SPAWNER) {
            Player var3 = var1.getPlayer();
            SpawnerManager var4 = this.dgp.getSpawnerManager();
            if (var4.isCustomSpawner(var2.getLocation())) {
               var1.setCancelled(true);
               SpawnerData var5 = var4.getSpawner(var2.getLocation());
               if (var5 != null) {
                  ItemStack var6 = var3.getInventory().getItemInMainHand();
                  boolean var7 = var6 != null && var6.getType() == Material.SPAWNER && this.readMobType(var6) != null;
                  if (var3.isSneaking() && var7) {
                     this.doMerge(var3, var5, var6);
                  } else {
                     this.openDgspawnerGUI(var3, var5);
                  }
               }
            }
         }
      }
   }

   private void doMerge(Player var1, SpawnerData var2, ItemStack var3) {
      EntityType var4 = var2.getEntityType();
      EntityType var5 = this.readMobType(var3);
      if (var4 == null || var5 == null) {
         var1.sendMessage(this.color("&cSpawner turu okunamadi."));
      } else if (var4 != var5) {
         var1.sendMessage(this.color("&cFarkli tur: blok &f" + this.cap(var4.name()) + "&c, el &f" + this.cap(var5.name())));
      } else {
         int var6 = var3.getAmount();
         int var7 = var2.getStackSize();
         var2.setStackSize(var7 + var6);
         int var8 = this.dgp.getConfig().getInt("settings.max-level", 10);
         int var9 = this.dgp.getConfig().getInt("settings.max-speed-level", 5);
         int var10 = this.dgp.getConfig().getInt("upgrades.storage.max-level", 10);
         int var11 = Math.min(var2.getMobCountLevel() + var6, var8);
         int var12 = Math.min(var2.getSpawnSpeedLevel() + var6, var9);
         int var13 = Math.min(var2.getStorageLevel() + var6, var10);
         var2.setMobCountLevel(var11);
         var2.setSpawnSpeedLevel(var12);
         var2.setStorageLevel(var13);
         this.dgp.getSpawnerManager().saveData();

         try {
            this.dgp.getHologramManager().update(var2);
         } catch (Exception var15) {
         }

         var1.getInventory().setItemInMainHand(null);
         var1.sendMessage(
            this.color(
               "&a&lMerge basarili! &7Stack: &f"
                  + var7
                  + " &8-> &a"
                  + (var7 + var6)
                  + " &7| Mob: &f"
                  + var11
                  + "&7/&f"
                  + var8
                  + " &7| Hiz: &f"
                  + var12
                  + "&7/&f"
                  + var9
                  + " &7| Depo: &f"
                  + var13
                  + "&7/&f"
                  + var10
            )
         );
      }
   }

   private void openDgspawnerGUI(Player var1, SpawnerData var2) {
      if (!var1.hasPermission("dgspawners.upgrade")) {
         var1.sendMessage(this.dgp.getMessages().msg("no-permission", new String[0]));
      } else if (!var2.isTrusted(var1.getUniqueId()) && !var1.hasPermission("dgspawners.admin")) {
         var1.sendMessage(this.dgp.getMessages().msg("not-trusted", new String[0]));
      } else {
         if (var2.isEmpty()) {
            this.dgp.getConvertGUI().open(var1, var2);
         } else {
            this.dgp.getUpgradeGUI().open(var1, var2);
         }
      }
   }

   private EntityType readMobType(ItemStack var1) {
      if (var1 != null && var1.hasItemMeta()) {
         ItemMeta var2 = var1.getItemMeta();
         if (var2 == null) {
            return null;
         } else {
            try {
               PersistentDataContainer var3 = var2.getPersistentDataContainer();
               NamespacedKey var4 = this.dgp.getSpawnerListener().getTypeKey();
               if (var3.has(var4, PersistentDataType.STRING)) {
                  String var5 = (String)var3.get(var4, PersistentDataType.STRING);

                  try {
                     return EntityType.valueOf(var5);
                  } catch (Exception var7) {
                     return null;
                  }
               }
            } catch (Exception var8) {
            }

            return var2 instanceof BlockStateMeta var9 && var9.getBlockState() instanceof CreatureSpawner
               ? ((CreatureSpawner)var9.getBlockState()).getSpawnedType()
               : null;
         }
      } else {
         return null;
      }
   }

   private String cap(String var1) {
      return var1 != null && !var1.isEmpty() ? var1.substring(0, 1).toUpperCase() + var1.substring(1).toLowerCase() : var1;
   }

   private String color(String var1) {
      return ChatColor.translateAlternateColorCodes('&', var1);
   }
}
