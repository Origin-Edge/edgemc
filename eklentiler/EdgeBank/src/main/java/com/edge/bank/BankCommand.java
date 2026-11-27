package com.edge.bank;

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

public class BankCommand implements CommandExecutor {
   private final EdgeBank plugin;

   public BankCommand(EdgeBank var1) {
      this.plugin = var1;
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (!(var1 instanceof Player var5)) {
         return true;
      } else {
         Inventory var6 = Bukkit.createInventory(null, 54, ChatColor.DARK_GREEN + "Banka");
         double var7 = this.plugin.getEconomy().getBalance(var5);
         double var9 = this.plugin.getCredits().getOrDefault(var5.getUniqueId(), 0.0);
         double var11 = this.plugin.getInvestments().getOrDefault(var5.getUniqueId(), 0.0);
         double var13 = this.plugin.getDeposits().getOrDefault(var5.getUniqueId(), 0.0);
         var6.setItem(4, this.createItem(Material.GOLD_INGOT, ChatColor.GREEN + "Bakiye: " + String.format("%.2fTL", var7)));
         var6.setItem(
            13,
            this.createItem(
               Material.CHEST,
               ChatColor.GOLD + "Banka Hesabi",
               ChatColor.GRAY + "Yatirilan: " + String.format("%.2fTL", var13),
               ChatColor.GRAY + "Faiz: %" + String.format("%.0f", this.plugin.getDepositInterest() * 100.0) + "/saat",
               "",
               ChatColor.YELLOW + "/yatir <miktar> | /cek <miktar>"
            )
         );
         var6.setItem(
            11,
            this.createItem(
               Material.PAPER,
               ChatColor.AQUA + "Kredi",
               ChatColor.GRAY + "Mevcut: " + String.format("%.2fTL", var9),
               ChatColor.GRAY + "Faiz: %" + String.format("%.0f", this.plugin.getCreditInterest() * 100.0),
               "",
               ChatColor.YELLOW + "Tikla"
            )
         );
         var6.setItem(
            15,
            this.createItem(
               Material.DIAMOND,
               ChatColor.LIGHT_PURPLE + "Yatirim",
               ChatColor.GRAY + "Mevcut: " + String.format("%.2fTL", var11),
               ChatColor.GRAY + "Getiri: %" + String.format("%.0f", this.plugin.getInvestReturn() * 100.0) + "/saat",
               "",
               ChatColor.YELLOW + "Tikla"
            )
         );
         var6.setItem(
            31,
            this.createItem(
               Material.BOOK,
               ChatColor.WHITE + "Bilgi",
               ChatColor.GRAY + "Depozit: %" + String.format("%.0f", this.plugin.getDepositInterest() * 100.0) + "/saat",
               ChatColor.GRAY + "Kredi: %" + String.format("%.0f", this.plugin.getCreditInterest() * 100.0),
               ChatColor.GRAY + "Yatirim: %" + String.format("%.0f", this.plugin.getInvestReturn() * 100.0) + "/saat"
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
