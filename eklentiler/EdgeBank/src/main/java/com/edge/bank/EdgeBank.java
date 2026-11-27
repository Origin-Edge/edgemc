package com.edge.bank;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public class EdgeBank extends JavaPlugin implements Listener {
   private Economy economy;
   private final Map<UUID, Double> credits = new ConcurrentHashMap<>();
   private final Map<UUID, Double> investments = new ConcurrentHashMap<>();
   private final Map<UUID, Double> deposits = new ConcurrentHashMap<>();
   private File dataFile;
   private FileConfiguration dataConfig;
   private double CREDIT_INTEREST = 0.05;
   private double INVEST_RETURN = 0.02;
   private double DEPOSIT_INTEREST = 0.01;

   public void onEnable() {
      if (!this.setupEconomy()) {
         this.getLogger().severe("Vault bulunamadi!");
         this.getServer().getPluginManager().disablePlugin(this);
      } else {
         this.saveDefaultConfig();
         this.loadConfigRates();
         this.loadData();
         this.getServer().getPluginManager().registerEvents(this, this);
         this.getCommand("banka").setExecutor(new BankCommand(this));
         this.getCommand("yatir").setExecutor(new DepositCommand(this));
         this.getCommand("cek").setExecutor(new WithdrawCommand(this));
         this.getCommand("kredi").setExecutor(new CreditCommand(this));
         this.getCommand("yatirim").setExecutor(new InvestmentCommand(this));
         this.getServer().getScheduler().runTaskTimer(this, this::calculateAllInterest, 72000L, 72000L);
         this.getServer().getScheduler().runTaskTimer(this, this::saveData, 6000L, 6000L);
         this.getLogger().info("EdgeBank aktif! Depozit faizi: %" + this.DEPOSIT_INTEREST * 100.0 + "/saat");
      }
   }

   public void onDisable() {
      this.saveData();
   }

   private void loadConfigRates() {
      FileConfiguration var1 = this.getConfig();
      this.DEPOSIT_INTEREST = var1.getDouble("interest.deposit", 0.01);
      this.CREDIT_INTEREST = var1.getDouble("interest.credit", 0.05);
      this.INVEST_RETURN = var1.getDouble("interest.invest", 0.02);
   }

   private void calculateAllInterest() {
      for (Entry var2 : this.deposits.entrySet()) {
         double var3 = (Double) ((java.util.Map.Entry) var2).getValue();
         if (!(var3 <= 0.0)) {
            double var5 = var3 * this.DEPOSIT_INTEREST;
            var2.setValue(var3 + var5);
            Player var7 = this.getServer().getPlayer((UUID)var2.getKey());
            if (var7 != null) {
               this.economy.depositPlayer(var7, var5);
               var7.sendMessage(
                  ChatColor.GOLD + "[Banka] " + ChatColor.GREEN + String.format("Yatirimindan %.2fTL faiz kazandin! (Toplam: %.2fTL)", var5, var3 + var5)
               );
            }
         }
      }

      for (Entry var10 : this.credits.entrySet()) {
         if ((Double) ((java.util.Map.Entry) var10).getValue() > 0.0) {
            var10.setValue((Double) ((java.util.Map.Entry) var10).getValue() * (1.0 + this.CREDIT_INTEREST));
         }
      }

      for (Entry var11 : this.investments.entrySet()) {
         if ((Double) ((java.util.Map.Entry) var11).getValue() > 0.0) {
            double var12 = (Double) ((java.util.Map.Entry) var11).getValue() * this.INVEST_RETURN;
            Player var13 = this.getServer().getPlayer((UUID)var11.getKey());
            if (var13 != null) {
               this.economy.depositPlayer(var13, var12);
               var13.sendMessage(ChatColor.GOLD + "[Banka] " + ChatColor.GREEN + String.format("Yatirimindan %.2fTL getiri!", var12));
            }
         }
      }

      this.getLogger().info("Faiz hesaplama: " + this.deposits.size() + " oyuncu, " + this.credits.size() + " kredi, " + this.investments.size() + " yatirim");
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

   private void loadData() {
      if (!this.getDataFolder().exists()) {
         this.getDataFolder().mkdirs();
      }

      this.dataFile = new File(this.getDataFolder(), "bankdata.yml");
      if (!this.dataFile.exists()) {
         try {
            this.dataFile.createNewFile();
         } catch (IOException var7) {
         }
      }

      this.dataConfig = YamlConfiguration.loadConfiguration(this.dataFile);
      if (this.dataConfig.contains("deposits")) {
         for (String var2 : this.dataConfig.getConfigurationSection("deposits").getKeys(false)) {
            try {
               this.deposits.put(UUID.fromString(var2), this.dataConfig.getDouble("deposits." + var2));
            } catch (Exception var6) {
            }
         }
      }

      if (this.dataConfig.contains("credits")) {
         for (String var10 : this.dataConfig.getConfigurationSection("credits").getKeys(false)) {
            try {
               this.credits.put(UUID.fromString(var10), this.dataConfig.getDouble("credits." + var10));
            } catch (Exception var5) {
            }
         }
      }

      if (this.dataConfig.contains("investments")) {
         for (String var11 : this.dataConfig.getConfigurationSection("investments").getKeys(false)) {
            try {
               this.investments.put(UUID.fromString(var11), this.dataConfig.getDouble("investments." + var11));
            } catch (Exception var4) {
            }
         }
      }

      this.getLogger().info(this.deposits.size() + " depozit, " + this.credits.size() + " kredi, " + this.investments.size() + " yatirim yuklendi.");
   }

   public void saveData() {
      this.dataConfig = new YamlConfiguration();

      for (Entry var2 : this.deposits.entrySet()) {
         if ((Double) ((java.util.Map.Entry) var2).getValue() > 0.0) {
            this.dataConfig.set("deposits." + var2.getKey(), var2.getValue());
         }
      }

      for (Entry var6 : this.credits.entrySet()) {
         if ((Double) ((java.util.Map.Entry) var6).getValue() > 0.0) {
            this.dataConfig.set("credits." + var6.getKey(), var6.getValue());
         }
      }

      for (Entry var7 : this.investments.entrySet()) {
         if ((Double) ((java.util.Map.Entry) var7).getValue() > 0.0) {
            this.dataConfig.set("investments." + var7.getKey(), var7.getValue());
         }
      }

      try {
         this.dataConfig.save(this.dataFile);
      } catch (IOException var3) {
         this.getLogger().severe("bankdata.yml kaydedilemedi!");
      }
   }

   public Economy getEconomy() {
      return this.economy;
   }

   public Map<UUID, Double> getCredits() {
      return this.credits;
   }

   public Map<UUID, Double> getInvestments() {
      return this.investments;
   }

   public Map<UUID, Double> getDeposits() {
      return this.deposits;
   }

   public double getDepositInterest() {
      return this.DEPOSIT_INTEREST;
   }

   public double getCreditInterest() {
      return this.CREDIT_INTEREST;
   }

   public double getInvestReturn() {
      return this.INVEST_RETURN;
   }

   @EventHandler
   public void onInventoryClick(InventoryClickEvent var1) {
      if (var1.getWhoClicked() instanceof Player) {
         Player var2 = (Player)var1.getWhoClicked();
         String var3 = var1.getView().getTitle();
         if (var3.contains("Banka")) {
            var1.setCancelled(true);
            if (var1.getRawSlot() >= 0 && var1.getRawSlot() < var1.getInventory().getSize()) {
               switch (var1.getRawSlot()) {
                  case 11:
                     double var4 = this.credits.getOrDefault(var2.getUniqueId(), 0.0);
                     if (var4 > 0.0) {
                        var2.sendMessage(ChatColor.RED + "Zaten aktif kredin var: " + String.format("%.2fTL", var4));
                     } else {
                        double var10 = this.economy.getBalance(var2) * 2.0;
                        if (var10 < 100.0) {
                           var2.sendMessage(ChatColor.RED + "Kredi icin bakiyen cok dusuk!");
                        } else {
                           this.credits.put(var2.getUniqueId(), var10);
                           this.economy.depositPlayer(var2, var10);
                           var2.sendMessage(ChatColor.GREEN + String.format("%.2fTL kredi aldin! (Faiz: %%%.0f)", var10, this.CREDIT_INTEREST * 100.0));
                        }
                     }

                     var2.closeInventory();
                     break;
                  case 15:
                     double var6 = this.economy.getBalance(var2);
                     if (var6 < 500.0) {
                        var2.sendMessage(ChatColor.RED + "Yatirim icin minimum 500TL gerekli!");
                     } else {
                        double var8 = var6 * 0.5;
                        this.economy.withdrawPlayer(var2, var8);
                        this.investments.merge(var2.getUniqueId(), var8, Double::sum);
                        var2.sendMessage(ChatColor.GREEN + String.format("%.2fTL yatirim yaptin! (Gunluk: %%%.0f)", var8, this.INVEST_RETURN * 100.0));
                     }

                     var2.closeInventory();
                     break;
                  case 28:
                     var2.closeInventory();
                     var2.performCommand("yatir 1000");
                     break;
                  case 34:
                     var2.closeInventory();
                     var2.performCommand("cek 1000");
                     break;
                  case 49:
                     var2.closeInventory();
               }
            }
         }
      }
   }
}
