package com.edge.trade;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public class EdgeTrade extends JavaPlugin implements Listener {
   private Economy economy;
   private final Map<UUID, EdgeTrade.TradeSession> sessions = new HashMap<>();

   public void onEnable() {
      if (!this.setupEconomy()) {
         this.getLogger().severe("Vault bulunamadi!");
         this.getServer().getPluginManager().disablePlugin(this);
      } else {
         this.getServer().getPluginManager().registerEvents(this, this);
         this.getCommand("takas").setExecutor(new TradeCommand(this));
         this.getCommand("takasonayla").setExecutor(new TradeAcceptCommand(this));
         this.getCommand("takasiptal").setExecutor(new TradeCancelCommand(this));
         this.getLogger().info("EdgeTrade aktif!");
      }
   }

   private boolean setupEconomy() {
      RegisteredServiceProvider var1 = this.getServer().getServicesManager().getRegistration(Economy.class);
      if (var1 == null) {
         return false;
      } else {
         this.economy = (Economy)var1.getProvider();
         return this.economy != null;
      }
   }

   public Economy getEconomy() {
      return this.economy;
   }

   public Map<UUID, EdgeTrade.TradeSession> getSessions() {
      return this.sessions;
   }

   public void createSession(Player var1, Player var2) {
      UUID var3 = UUID.randomUUID();
      EdgeTrade.TradeSession var4 = new EdgeTrade.TradeSession(var1, var2);
      this.sessions.put(var1.getUniqueId(), var4);
      this.sessions.put(var2.getUniqueId(), var4);
      var1.sendMessage(ChatColor.GREEN + "Takas isteği gönderildi: " + var2.getName());
      var2.sendMessage(ChatColor.YELLOW + var1.getName() + " sana takas isteği gönderdi! /takasonayla");
   }

   @EventHandler
   public void onInventoryClick(InventoryClickEvent var1) {
      if (var1.getWhoClicked() instanceof Player) {
         Player var2 = (Player)var1.getWhoClicked();
         String var3 = var1.getView().getTitle();
         if (var3.contains("Takas")) {
            EdgeTrade.TradeSession var4 = this.sessions.get(var2.getUniqueId());
            if (var4 != null) {
               var1.setCancelled(true);
               if (var1.getRawSlot() >= 0 && var1.getRawSlot() < var1.getInventory().getSize()) {
                  if (var1.getRawSlot() == 49) {
                     var4.toggleConfirm(var2);
                     this.updateGui(var4);
                  } else if (var1.getRawSlot() == 50) {
                     this.cancelSession(var4);
                  }
               }
            }
         }
      }
   }

   public void cancelSession(EdgeTrade.TradeSession var1) {
      Player var2 = var1.sender;
      Player var3 = var1.receiver;
      this.sessions.remove(var2.getUniqueId());
      this.sessions.remove(var3.getUniqueId());
      var2.closeInventory();
      var3.closeInventory();
      var2.sendMessage(ChatColor.RED + "Takas iptal edildi.");
      var3.sendMessage(ChatColor.RED + "Takas iptal edildi.");
   }

   public void completeTrade(EdgeTrade.TradeSession var1) {
      Player var2 = var1.sender;
      Player var3 = var1.receiver;
      if (var1.confirmed1 && var1.confirmed2) {
         ItemStack[] var4 = var1.p1Items;
         ItemStack[] var5 = var1.p2Items;

         for (ItemStack var9 : var4) {
            if (var9 != null && var9.getType() != Material.AIR) {
               var3.getInventory().addItem(new ItemStack[]{var9.clone()});
            }
         }

         for (ItemStack var13 : var5) {
            if (var13 != null && var13.getType() != Material.AIR) {
               var2.getInventory().addItem(new ItemStack[]{var13.clone()});
            }
         }

         if (var1.money1 > 0.0) {
            if (this.economy.getBalance(var2) < var1.money1) {
               var2.sendMessage(ChatColor.RED + "Yeterli bakiyen yok!");
               this.cancelSession(var1);
               return;
            }

            this.economy.withdrawPlayer(var2, var1.money1);
            this.economy.depositPlayer(var3, var1.money1);
         }

         if (var1.money2 > 0.0) {
            if (this.economy.getBalance(var3) < var1.money2) {
               var3.sendMessage(ChatColor.RED + "Yeterli bakiyen yok!");
               this.cancelSession(var1);
               return;
            }

            this.economy.withdrawPlayer(var3, var1.money2);
            this.economy.depositPlayer(var2, var1.money2);
         }

         this.sessions.remove(var2.getUniqueId());
         this.sessions.remove(var3.getUniqueId());
         var2.closeInventory();
         var3.closeInventory();
         var2.sendMessage(ChatColor.GREEN + "Takas başarıyla tamamlandı!");
         var3.sendMessage(ChatColor.GREEN + "Takas başarıyla tamamlandı!");
      }
   }

   public void updateGui(EdgeTrade.TradeSession var1) {
      Player var2 = var1.sender;
      Player var3 = var1.receiver;
      Inventory var4 = var2.getOpenInventory().getTopInventory();
      Inventory var5 = var3.getOpenInventory().getTopInventory();
      if (var4 != null && var5 != null) {
         ItemStack var6 = this.createItem(Material.LIME_WOOL, var1.confirmed1 ? ChatColor.GREEN + "✓ Onaylandı" : ChatColor.YELLOW + "Onayla");
         ItemStack var7 = this.createItem(Material.LIME_WOOL, var1.confirmed2 ? ChatColor.GREEN + "✓ Onaylandı" : ChatColor.YELLOW + "Onayla");
         ItemStack var8 = this.createItem(Material.RED_WOOL, ChatColor.RED + "İptal");
         var4.setItem(49, var6);
         var4.setItem(50, var8);
         var5.setItem(49, var7);
         var5.setItem(50, var8);
         ItemStack var9 = this.createItem(
            Material.PAPER,
            ChatColor.AQUA + var2.getName(),
            ChatColor.GRAY + "Bakiye: " + ChatColor.GREEN + String.format("%.2f₺", this.economy.getBalance(var2))
         );
         ItemStack var10 = this.createItem(
            Material.PAPER,
            ChatColor.AQUA + var3.getName(),
            ChatColor.GRAY + "Bakiye: " + ChatColor.GREEN + String.format("%.2f₺", this.economy.getBalance(var3))
         );
         var4.setItem(4, var10);
         var5.setItem(4, var9);
         var2.updateInventory();
         var3.updateInventory();
         if (var1.confirmed1 && var1.confirmed2) {
            this.completeTrade(var1);
         }
      }
   }

   private ItemStack createItem(Material var1, String var2, String... var3) {
      ItemStack var4 = new ItemStack(var1);
      ItemMeta var5 = var4.getItemMeta();
      var5.setDisplayName(var2);
      if (var3.length > 0) {
         var5.setLore(Arrays.asList(var3));
      }

      var4.setItemMeta(var5);
      return var4;
   }

   public static class TradeSession {
      Player sender;
      Player receiver;
      ItemStack[] p1Items = new ItemStack[27];
      ItemStack[] p2Items = new ItemStack[27];
      double money1 = 0.0;
      double money2 = 0.0;
      boolean confirmed1 = false;
      boolean confirmed2 = false;

      TradeSession(Player var1, Player var2) {
         this.sender = var1;
         this.receiver = var2;
      }

      void toggleConfirm(Player var1) {
         if (var1.equals(this.sender)) {
            this.confirmed1 = !this.confirmed1;
         } else {
            this.confirmed2 = !this.confirmed2;
         }
      }
   }
}
