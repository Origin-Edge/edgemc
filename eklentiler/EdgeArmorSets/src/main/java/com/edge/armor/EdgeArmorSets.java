package com.edge.armor;

import com.destroystokyo.paper.event.player.PlayerArmorChangeEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.ShulkerBox;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class EdgeArmorSets extends JavaPlugin implements Listener {
   private NamespacedKey setKey;
   public static final String SET_DESERT = "desert";
   public static final String SET_ABYSSAL = "abyssal";
   public static final String SET_VOID = "void";
   public static final String SET_MINER = "miner";
   private final Map<UUID, Long> slowFallingCooldown = new HashMap<>();

   public void onEnable() {
      this.setKey = new NamespacedKey(this, "armor_set");
      this.getServer().getPluginManager().registerEvents(this, this);
      this.getCommand("zirhver").setExecutor(new GiveCommand(this));
      this.startBonusTask();
      this.getLogger().info("EdgeArmorSets v1.0 enabled.");
   }

   public NamespacedKey getSetKey() {
      return this.setKey;
   }

   public ItemStack createShulker(String var1) {
      Material var2 = switch (var1) {
         case "desert" -> Material.ORANGE_SHULKER_BOX;
         case "abyssal" -> Material.LIGHT_BLUE_SHULKER_BOX;
         case "void" -> Material.PURPLE_SHULKER_BOX;
         case "miner" -> Material.GRAY_SHULKER_BOX;
         default -> Material.SHULKER_BOX;
      };
      ItemStack var3 = new ItemStack(var2);
      ItemMeta var9 = var3.getItemMeta();
      var9.setDisplayName(this.getShulkerName(var1));
      ArrayList var5 = new ArrayList();
      var5.add("§7Seti açarak zırhı alabilirsin.");
      var5.add("");
      Collections.addAll(var5, this.getSetLore(var1));
      var9.setLore(var5);
      var9.getPersistentDataContainer().set(this.setKey, PersistentDataType.STRING, var1);
      var3.setItemMeta(var9);
      if (var3.getItemMeta() instanceof BlockStateMeta var6 && var6.getBlockState() instanceof ShulkerBox var10) {
         ItemStack[] var11 = this.getArmorPieces(var1);
         var10.getInventory().setItem(0, var11[0]);
         var10.getInventory().setItem(1, var11[1]);
         var10.getInventory().setItem(2, var11[2]);
         var10.getInventory().setItem(3, var11[3]);
         var6.setBlockState(var10);
         var3.setItemMeta(var6);
      }

      return var3;
   }

   public String getShulkerName(String var1) {
      return switch (var1) {
         case "desert" -> "§6§lÇöl Muhafızı Seti";
         case "abyssal" -> "§b§lDerinlik Korkusu Seti";
         case "void" -> "§5§lBoşluk Gezgini Seti";
         case "miner" -> "§8§lMadenci Efendisi Seti";
         default -> "§fZırh Seti";
      };
   }

   private String[] getSetLore(String var1) {
      return switch (var1) {
         case "desert" -> new String[]{
            "§eSet Bonusları:", "§7• Yürüyüş hızı +%%5", "§7• Kumda SPEED:1", "§7• FIRE_PROTECTION:3", "§7• Yakın dövüşte %10 BLINDNESS"
         };
         case "abyssal" -> new String[]{
            "§eSet Bonusları:", "§7• Su altında WATER_BREATHING", "§7• Su altında NIGHT_VISION", "§7• DEPTH_STRIDER:3", "§7• Karada hız -%%5"
         };
         case "void" -> new String[]{"§eSet Bonusları:", "§7• FEATHER_FALLING:4", "§7• Ender Pearl hasarsız", "§7• Shift ile SLOW_FALLING (30sn cd)"};
         case "miner" -> new String[]{
            "§eSet Bonusları:", "§7• Y<0 otomatik NIGHT_VISION", "§7• Lava girince FIRE_RESISTANCE:5s", "§7• Cevher kırmada %5 Haste I"
         };
         default -> new String[]{"§7Bir zırh seti."};
      };
   }

   public ItemStack[] getArmorPieces(String var1) {
      return switch (var1) {
         case "desert" -> this.createDesertSet();
         case "abyssal" -> this.createAbyssalSet();
         case "void" -> this.createVoidSet();
         case "miner" -> this.createMinerSet();
         default -> new ItemStack[4];
      };
   }

   private ItemStack[] createDesertSet() {
      ItemStack var1 = new ItemStack(Material.LEATHER_HELMET);
      this.addPieceMeta(var1, "§6§lÇöl Sarığı", "desert", "§7Hafif zırh, +%%5 yürüyüş hızı", "§eKumda SPEED:1 efekti");
      var1.addUnsafeEnchantment(Enchantment.FIRE_PROTECTION, 3);
      var1.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
      var1.addUnsafeEnchantment(Enchantment.MENDING, 1);
      var1.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
      ItemStack var2 = new ItemStack(Material.LEATHER_CHESTPLATE);
      this.addPieceMeta(var2, "§6§lMuhafız Göğüslüğü", "desert", "§7Hafif zırh, ateşe karşı korumalı", "§eFIRE_PROTECTION:3 dahil");
      var2.addUnsafeEnchantment(Enchantment.FIRE_PROTECTION, 3);
      var2.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
      var2.addUnsafeEnchantment(Enchantment.MENDING, 1);
      var2.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
      ItemStack var3 = new ItemStack(Material.LEATHER_LEGGINGS);
      this.addPieceMeta(var3, "§6§lKum Pantolonu", "desert", "§7Hafif zırh, çölde hızlı hareket", "§eKumda SPEED:1 efekti");
      var3.addUnsafeEnchantment(Enchantment.FIRE_PROTECTION, 3);
      var3.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
      var3.addUnsafeEnchantment(Enchantment.MENDING, 1);
      var3.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
      ItemStack var4 = new ItemStack(Material.LEATHER_BOOTS);
      this.addPieceMeta(var4, "§6§lÇöl Çizmeleri", "desert", "§7Hafif zırh, kumda hız", "§eSet Bonusu: %10 BLINDNESS");
      var4.addUnsafeEnchantment(Enchantment.FIRE_PROTECTION, 3);
      var4.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
      var4.addUnsafeEnchantment(Enchantment.FEATHER_FALLING, 2);
      var4.addUnsafeEnchantment(Enchantment.MENDING, 1);
      var4.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
      return new ItemStack[]{var1, var2, var3, var4};
   }

   private ItemStack[] createAbyssalSet() {
      ItemStack var1 = new ItemStack(Material.LEATHER_HELMET);
      this.setLeatherColor(var1, 2003199);
      this.addPieceMeta(var1, "§b§lPrizmarin Kask", "abyssal", "§7Su altında su solunumu + gece görüşü", "§eWATER_BREATHING + NIGHT_VISION");
      var1.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
      var1.addUnsafeEnchantment(Enchantment.AQUA_AFFINITY, 1);
      var1.addUnsafeEnchantment(Enchantment.MENDING, 1);
      var1.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
      ItemStack var2 = new ItemStack(Material.LEATHER_CHESTPLATE);
      this.setLeatherColor(var2, 2003199);
      this.addPieceMeta(var2, "§b§lOkyanus Yeleği", "abyssal", "§7Ağır su altı zırhı, basınca dayanıklı", "§eHasar -%%20 su altında");
      var2.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
      var2.addUnsafeEnchantment(Enchantment.PROTECTION, 3);
      var2.addUnsafeEnchantment(Enchantment.MENDING, 1);
      var2.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
      ItemStack var3 = new ItemStack(Material.LEATHER_LEGGINGS);
      this.setLeatherColor(var3, 2003199);
      this.addPieceMeta(var3, "§b§lDerinlik Dizliği", "abyssal", "§7Ağır su altı zırhı", "§eKarada hız -%%5");
      var3.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
      var3.addUnsafeEnchantment(Enchantment.PROTECTION, 3);
      var3.addUnsafeEnchantment(Enchantment.MENDING, 1);
      var3.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
      ItemStack var4 = new ItemStack(Material.LEATHER_BOOTS);
      this.setLeatherColor(var4, 2003199);
      this.addPieceMeta(var4, "§b§lSolungaç Çizmeleri", "abyssal", "§7DEPTH_STRIDER:3 dahil", "§eSu altında hız limiti yok");
      var4.addUnsafeEnchantment(Enchantment.DEPTH_STRIDER, 3);
      var4.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
      var4.addUnsafeEnchantment(Enchantment.FEATHER_FALLING, 3);
      var4.addUnsafeEnchantment(Enchantment.MENDING, 1);
      var4.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
      return new ItemStack[]{var1, var2, var3, var4};
   }

   private ItemStack[] createVoidSet() {
      ItemStack var1 = new ItemStack(Material.LEATHER_HELMET);
      this.setLeatherColor(var1, 8388736);
      this.addPieceMeta(var1, "§5§lBoşluk Miğferi", "void", "§7Obsidyen plaka, End taşı detayları", "§eSet bonusu aktif");
      var1.addUnsafeEnchantment(Enchantment.UNBREAKING, 4);
      var1.addUnsafeEnchantment(Enchantment.PROTECTION, 3);
      var1.addUnsafeEnchantment(Enchantment.MENDING, 1);
      var1.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
      ItemStack var2 = new ItemStack(Material.LEATHER_CHESTPLATE);
      this.setLeatherColor(var2, 8388736);
      this.addPieceMeta(var2, "§5§lGezgin Zırhı", "void", "§7Obsidyen plaka zırh", "§eSet bonusu: Shift ile yavaş düşüş");
      var2.addUnsafeEnchantment(Enchantment.UNBREAKING, 4);
      var2.addUnsafeEnchantment(Enchantment.PROTECTION, 4);
      var2.addUnsafeEnchantment(Enchantment.MENDING, 1);
      var2.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
      ItemStack var3 = new ItemStack(Material.LEATHER_LEGGINGS);
      this.setLeatherColor(var3, 8388736);
      this.addPieceMeta(var3, "§5§lEnd Pantolonu", "void", "§7End taşı detaylı pantolon", "§eYüksek dayanıklılık");
      var3.addUnsafeEnchantment(Enchantment.UNBREAKING, 4);
      var3.addUnsafeEnchantment(Enchantment.PROTECTION, 3);
      var3.addUnsafeEnchantment(Enchantment.MENDING, 1);
      var3.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
      ItemStack var4 = new ItemStack(Material.LEATHER_BOOTS);
      this.setLeatherColor(var4, 8388736);
      this.addPieceMeta(var4, "§5§lIşınlanma Çizmeleri", "void", "§7FEATHER_FALLING:4 dahil", "§eEnder Pearl hasarsız");
      var4.addUnsafeEnchantment(Enchantment.FEATHER_FALLING, 4);
      var4.addUnsafeEnchantment(Enchantment.UNBREAKING, 4);
      var4.addUnsafeEnchantment(Enchantment.MENDING, 1);
      var4.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
      return new ItemStack[]{var1, var2, var3, var4};
   }

   private ItemStack[] createMinerSet() {
      ItemStack var1 = new ItemStack(Material.LEATHER_HELMET);
      this.setLeatherColor(var1, 5592405);
      this.addPieceMeta(var1, "§8§lMadenci Baret", "miner", "§7Y<0 otomatik gece görüşü", "§eNIGHT_VISION (derinliklerde)");
      var1.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
      var1.addUnsafeEnchantment(Enchantment.PROTECTION, 2);
      var1.addUnsafeEnchantment(Enchantment.MENDING, 1);
      var1.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
      ItemStack var2 = new ItemStack(Material.LEATHER_CHESTPLATE);
      this.setLeatherColor(var2, 5592405);
      this.addPieceMeta(var2, "§8§lNetherite Zırh", "miner", "§7Madenci endüstriyel zırh", "§eLava koruması: 5s FIRE_RESISTANCE");
      var2.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
      var2.addUnsafeEnchantment(Enchantment.PROTECTION, 3);
      var2.addUnsafeEnchantment(Enchantment.MENDING, 1);
      var2.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
      ItemStack var3 = new ItemStack(Material.LEATHER_LEGGINGS);
      this.setLeatherColor(var3, 5592405);
      this.addPieceMeta(var3, "§8§lKazıcı Dizlik", "miner", "§7Madencilik için dayanıklı dizlik", "§eCevher kırma bonusu");
      var3.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
      var3.addUnsafeEnchantment(Enchantment.PROTECTION, 2);
      var3.addUnsafeEnchantment(Enchantment.MENDING, 1);
      var3.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
      ItemStack var4 = new ItemStack(Material.LEATHER_BOOTS);
      this.setLeatherColor(var4, 5592405);
      this.addPieceMeta(var4, "§8§lLav Dayanıklı Çizmeler", "miner", "§7Lav ve ateş dayanımı", "§eLava girince 5s FIRE_RESISTANCE");
      var4.addUnsafeEnchantment(Enchantment.FIRE_PROTECTION, 4);
      var4.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
      var4.addUnsafeEnchantment(Enchantment.FEATHER_FALLING, 3);
      var4.addUnsafeEnchantment(Enchantment.MENDING, 1);
      var4.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
      return new ItemStack[]{var1, var2, var3, var4};
   }

   private void addPieceMeta(ItemStack var1, String var2, String var3, String... var4) {
      ItemMeta var5 = var1.getItemMeta();
      var5.setDisplayName(var2);
      ArrayList var6 = new ArrayList();

      for (String var10 : var4) {
         var6.add(var10);
      }

      var6.add("");
      var6.add("§8Set: " + this.getShulkerName(var3));
      var5.setLore(var6);
      var5.getPersistentDataContainer().set(this.setKey, PersistentDataType.STRING, var3);
      var1.setItemMeta(var5);
   }

   private void setLeatherColor(ItemStack var1, int var2) {
      if (var1.getItemMeta() instanceof LeatherArmorMeta var3) {
         var3.setColor(Color.fromRGB(var2));
         var1.setItemMeta(var3);
      }
   }

   public String getSetType(ItemStack var1) {
      if (var1 != null && var1.getType() != Material.AIR) {
         ItemMeta var2 = var1.getItemMeta();
         return var2 == null ? null : (String)var2.getPersistentDataContainer().get(this.setKey, PersistentDataType.STRING);
      } else {
         return null;
      }
   }

   public boolean isFullSet(Player var1, String var2) {
      for (ItemStack var6 : var1.getInventory().getArmorContents()) {
         if (!var2.equals(this.getSetType(var6))) {
            return false;
         }
      }

      return true;
   }

   public String getWearingSet(Player var1) {
      for (ItemStack var5 : var1.getInventory().getArmorContents()) {
         String var6 = this.getSetType(var5);
         if (var6 != null && this.isFullSet(var1, var6)) {
            return var6;
         }
      }

      return null;
   }

   @EventHandler
   public void onArmorChange(PlayerArmorChangeEvent var1) {
      Player var2 = var1.getPlayer();
      Bukkit.getScheduler().runTaskLater(this, () -> {
         String var2x = this.getWearingSet(var2);
         if (var2x != null) {
            this.applySetEffects(var2, var2x);
         }
      }, 5L);
   }

   @EventHandler
   public void onJoin(PlayerJoinEvent var1) {
      Bukkit.getScheduler().runTaskLater(this, () -> {
         Player var2 = var1.getPlayer();
         String var3 = this.getWearingSet(var2);
         if (var3 != null) {
            this.applySetEffects(var2, var3);
         }
      }, 20L);
   }

   private void applySetEffects(Player var1, String var2) {
      switch (var2) {
         case "desert":
            var1.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 0, false, false));
            break;
         case "abyssal":
            var1.addPotionEffect(new PotionEffect(PotionEffectType.WATER_BREATHING, Integer.MAX_VALUE, 0, false, false));
            var1.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, Integer.MAX_VALUE, 0, false, false));
      }
   }

   private void startBonusTask() {
      Bukkit.getScheduler().runTaskTimer(this, () -> {
         for (Player var2 : Bukkit.getOnlinePlayers()) {
            String var3 = this.getWearingSet(var2);
            if (var3 != null) {
               switch (var3) {
                  case "abyssal":
                     if (!var2.isInWater()) {
                        var2.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 40, 0, false, false));
                     } else {
                        var2.removePotionEffect(PotionEffectType.SLOWNESS);
                     }
                     break;
                  case "miner":
                     if (var2.getLocation().getBlockY() < 0 && !var2.hasPotionEffect(PotionEffectType.NIGHT_VISION)) {
                        var2.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 400, 0, false, false));
                     }
                     break;
                  case "desert":
                     Material var6 = var2.getLocation().subtract(0.0, 1.0, 0.0).getBlock().getType();
                     if ((var6 == Material.SAND || var6 == Material.RED_SAND) && !var2.hasPotionEffect(PotionEffectType.SPEED)) {
                        var2.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 0, false, false));
                     }
               }
            }
         }
      }, 0L, 20L);
   }

   @EventHandler
   public void onDamage(EntityDamageEvent var1) {
      if (var1.getEntity() instanceof Player var2) {
         if (var1.getCause() == DamageCause.LAVA || var1.getCause() == DamageCause.FIRE) {
            String var4 = this.getWearingSet(var2);
            if ("miner".equals(var4)) {
               var1.setCancelled(true);
               var2.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 100, 0, false, false));
            }
         }
      }
   }

   @EventHandler
   public void onEntityDamage(EntityDamageByEntityEvent var1) {
      if (!(var1.getDamager() instanceof Player var2)) {
         ;
      }
   }

   @EventHandler
   public void onPlayerInteract(PlayerInteractEvent var1) {
      if (var1.getAction() == Action.RIGHT_CLICK_AIR || var1.getAction() == Action.RIGHT_CLICK_BLOCK) {
         Player var2 = var1.getPlayer();
         ItemStack var3 = var2.getInventory().getItemInMainHand();
         if (var3.getType() == Material.ENDER_PEARL) {
            String var4 = this.getWearingSet(var2);
            if ("void".equals(var4)) {
            }
         }
      }
   }

   @EventHandler
   public void onSneak(PlayerToggleSneakEvent var1) {
      Player var2 = var1.getPlayer();
      if (var1.isSneaking()) {
         String var3 = this.getWearingSet(var2);
         if ("void".equals(var3)) {
            if (var2.getLocation().getBlockY() > var2.getWorld().getHighestBlockYAt(var2.getLocation())) {
               long var4 = System.currentTimeMillis();
               Long var6 = this.slowFallingCooldown.get(var2.getUniqueId());
               if (var6 == null || var4 - var6 > 30000L) {
                  var2.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 80, 0, false, false));
                  var2.sendMessage("§5§lBoşluk Seti §7» Yavaş düşüş tetiklendi! (30s bekleme)");
                  this.slowFallingCooldown.put(var2.getUniqueId(), var4);
               }
            }
         }
      }
   }

   @EventHandler
   public void onBreak(BlockBreakEvent var1) {
      Player var2 = var1.getPlayer();
      String var3 = this.getWearingSet(var2);
      if ("miner".equals(var3)) {
         Material var4 = var1.getBlock().getType();
         boolean var5 = var4.name().contains("_ORE") || var4 == Material.ANCIENT_DEBRIS;
         if (var5 && new Random().nextInt(100) < 5) {
            var2.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 160, 0, false, false));
            var2.sendMessage("§8§lMadenci Seti §7» Maden Aşkı! Haste I (8s)");
         }
      }
   }

   @EventHandler
   public void onInventoryClick(InventoryClickEvent var1) {
      if (var1.getWhoClicked() instanceof Player var2) {
         Bukkit.getScheduler()
            .runTaskLater(
               this,
               () -> {
                  for (int var2x = 0; var2x < var2.getInventory().getSize(); var2x++) {
                     ItemStack var3 = var2.getInventory().getItem(var2x);
                     if (var3 != null
                        && (
                           var3.getType() == Material.ORANGE_SHULKER_BOX
                              || var3.getType() == Material.LIGHT_BLUE_SHULKER_BOX
                              || var3.getType() == Material.PURPLE_SHULKER_BOX
                              || var3.getType() == Material.GRAY_SHULKER_BOX
                        )) {
                        ItemMeta var4 = var3.getItemMeta();
                        if (var4 != null && var4.hasDisplayName()) {
                           String var5 = var4.getDisplayName();
                           String var6 = null;
                           if (var5.contains("Çöl Muhafızı")) {
                              var6 = "desert";
                           } else if (var5.contains("Derinlik Korkusu")) {
                              var6 = "abyssal";
                           } else if (var5.contains("Boşluk Gezgini")) {
                              var6 = "void";
                           } else if (var5.contains("Madenci Efendisi")) {
                              var6 = "miner";
                           }

                           if (var6 != null && !var4.getPersistentDataContainer().has(this.setKey, PersistentDataType.STRING)) {
                              var4.getPersistentDataContainer().set(this.setKey, PersistentDataType.STRING, var6);
                              var3.setItemMeta(var4);
                              if (var3.getItemMeta() instanceof BlockStateMeta var7 && var7.getBlockState() instanceof ShulkerBox var10) {
                                 ItemStack[] var11 = this.getArmorPieces(var6);
                                 var10.getInventory().setItem(0, var11[0]);
                                 var10.getInventory().setItem(1, var11[1]);
                                 var10.getInventory().setItem(2, var11[2]);
                                 var10.getInventory().setItem(3, var11[3]);
                                 var7.setBlockState(var10);
                                 var3.setItemMeta(var7);
                              }

                              var2.sendMessage("§a" + this.getShulkerName(var6) + " §7seti kutuya dolduruldu!");
                           }
                        }
                     }
                  }
               },
               3L
            );
      }
   }

   @EventHandler
   public void onEntityDamageByEntity(EntityDamageByEntityEvent var1) {
      if (var1.getDamager() instanceof Player var2) {
         String var6 = this.getWearingSet(var2);
         if ("desert".equals(var6)) {
            if (var1.getEntity() instanceof Player var4 && new Random().nextInt(100) < 10) {
               var4.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 60, 0, false, false));
               var4.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 60, 0, false, false));
               var2.sendMessage("§6§lÇöl Seti §7» Kör eden kum!");
            }
         }
      }
   }
}
