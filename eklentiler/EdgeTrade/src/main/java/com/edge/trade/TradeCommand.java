package com.edge.trade;

import java.util.Arrays;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class TradeCommand implements CommandExecutor {
   private final EdgeTrade plugin;

   public TradeCommand(EdgeTrade var1) {
      this.plugin = var1;
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (!(var1 instanceof Player var5)) {
         return true;
      } else if (var4.length < 1) {
         var5.sendMessage(ChatColor.RED + "Kullanım: /takas <oyuncu>");
         return true;
      } else {
         Player var6 = Bukkit.getPlayer(var4[0]);
         if (var6 == null || !var6.isOnline()) {
            var5.sendMessage(ChatColor.RED + "Oyuncu bulunamadı!");
            return true;
         } else if (var6.equals(var5)) {
            var5.sendMessage(ChatColor.RED + "Kendinle takas yapamazsın!");
            return true;
         } else {
            this.plugin.createSession(var5, var6);
            Inventory var7 = Bukkit.createInventory(null, 54, ChatColor.GOLD + "Takas - " + var5.getName());
            Inventory var8 = Bukkit.createInventory(null, 54, ChatColor.GOLD + "Takas - " + var6.getName());
            ItemStack var9 = new ItemStack(Material.LIME_WOOL);
            ItemMeta var10 = var9.getItemMeta();
            var10.setDisplayName(ChatColor.YELLOW + "Onayla");
            var9.setItemMeta(var10);
            ItemStack var11 = new ItemStack(Material.RED_WOOL);
            ItemMeta var12 = var11.getItemMeta();
            var12.setDisplayName(ChatColor.RED + "İptal");
            var11.setItemMeta(var12);
            ItemStack var13 = new ItemStack(Material.PAPER);
            ItemMeta var14 = var13.getItemMeta();
            var14.setDisplayName(ChatColor.AQUA + var6.getName());
            var14.setLore(Arrays.asList(ChatColor.GRAY + "Eşyalarını yerleştir"));
            var13.setItemMeta(var14);
            var7.setItem(4, var13);
            var7.setItem(49, var9);
            var7.setItem(50, var11);
            ItemStack var15 = new ItemStack(Material.PAPER);
            ItemMeta var16 = var15.getItemMeta();
            var16.setDisplayName(ChatColor.AQUA + var5.getName());
            var16.setLore(Arrays.asList(ChatColor.GRAY + "Eşyalarını yerleştir"));
            var15.setItemMeta(var16);
            var8.setItem(4, var15);
            var8.setItem(49, var9);
            var8.setItem(50, var11);
            var5.openInventory(var7);
            var6.openInventory(var8);
            return true;
         }
      }
   }
}
