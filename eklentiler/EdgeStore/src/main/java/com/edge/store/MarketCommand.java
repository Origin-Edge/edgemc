package com.edge.store;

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

public class MarketCommand implements CommandExecutor {
   private final EdgeStore plugin;

   public MarketCommand(EdgeStore var1) {
      this.plugin = var1;
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (!(var1 instanceof Player var5)) {
         return true;
      } else {
         Inventory var6 = Bukkit.createInventory(null, 54, ChatColor.DARK_GREEN + "\ud83d\uded2 Market");
         var6.setItem(10, this.createItem(Material.DIAMOND_SWORD, ChatColor.RED + "PvP Eşyaları"));
         var6.setItem(11, this.createItem(Material.IRON_PICKAXE, ChatColor.GRAY + "Araç Gereçler"));
         var6.setItem(12, this.createItem(Material.WHEAT, ChatColor.GREEN + "Yiyecekler"));
         var6.setItem(13, this.createItem(Material.TNT, ChatColor.DARK_RED + "Patlayıcılar"));
         var6.setItem(14, this.createItem(Material.ENDER_PEARL, ChatColor.DARK_PURPLE + "Nether/End"));
         var6.setItem(15, this.createItem(Material.BOOK, ChatColor.AQUA + "Kitaplar"));
         var6.setItem(16, this.createItem(Material.RED_BANNER, ChatColor.GOLD + "Dekorasyon"));
         var6.setItem(
            40,
            this.createItem(
               Material.PAPER,
               ChatColor.WHITE + "Nasıl çalışır?",
               ChatColor.GRAY + "Kategoriye tıklayarak ürünleri görüntüle",
               ChatColor.GRAY + "Ürünleri satın al veya sat"
            )
         );
         var6.setItem(49, this.createItem(Material.BARRIER, ChatColor.RED + "Kapat"));
         var5.openInventory(var6);
         return true;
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
}
