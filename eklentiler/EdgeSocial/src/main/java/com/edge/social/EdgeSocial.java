package com.edge.social;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

public class EdgeSocial extends JavaPlugin implements Listener {
   private static final String TPA = "tpa";
   private static final String DUEL = "duel";
   private static final String FRIEND = "friend";

   public void onEnable() {
      this.getConfig().options().copyDefaults(true);
      this.saveConfig();
      this.getServer().getPluginManager().registerEvents(this, this);
      this.getLogger().info("EdgeSocial v1.0 enabled. /settings + /arkadas + komut engeli aktif.");
   }

   static String color(String var0) {
      return ChatColor.translateAlternateColorCodes('&', var0);
   }

   private boolean getBool(Player var1, String var2) {
      return this.getConfig().getBoolean("players." + var1.getUniqueId() + "." + var2, true);
   }

   private void setBool(Player var1, String var2, boolean var3) {
      this.getConfig().set("players." + var1.getUniqueId() + "." + var2, var3);
      this.saveConfig();
   }

   private String getColor(Player var1) {
      return this.getConfig().getString("players." + var1.getUniqueId() + ".color", "&f");
   }

   private void setColor(Player var1, String var2) {
      this.getConfig().set("players." + var1.getUniqueId() + ".color", var2);
      this.saveConfig();
   }

   public static boolean allowDuel(UUID var0) {
      EdgeSocial var1 = (EdgeSocial)getPlugin(EdgeSocial.class);
      Player var2 = Bukkit.getPlayer(var0);
      return var2 == null ? true : var1.getBool(var2, "duel");
   }

   public static boolean allowFriend(UUID var0) {
      EdgeSocial var1 = (EdgeSocial)getPlugin(EdgeSocial.class);
      Player var2 = Bukkit.getPlayer(var0);
      return var2 == null ? true : var1.getBool(var2, "friend");
   }

   void openSettings(Player var1) {
      Inventory var2 = Bukkit.createInventory(null, 27, color("&8Ayarlar"));
      var2.setItem(0, this.toggleItem(var1, "tpa", Material.ENDER_PEARL, "&bTPA Istekleri", "Kisi sana /tpa atabilir"));
      var2.setItem(1, this.toggleItem(var1, "duel", Material.DIAMOND_SWORD, "&cDuelo Istekleri", "Kisi sana /pvp davet atabilir"));
      var2.setItem(2, this.toggleItem(var1, "friend", Material.NAME_TAG, "&aArkadaslik Istekleri", "Kisi sana arkadaslik istegi atabilir"));
      String var3 = this.getColor(var1);
      var2.setItem(11, this.colorItem(Material.WHITE_WOOL, "&fBeyaz Chat", var3));
      var2.setItem(12, this.colorItem(Material.YELLOW_WOOL, "&eSari Chat", var3));
      var2.setItem(13, this.colorItem(Material.LIME_WOOL, "&aLime Chat", var3));
      var2.setItem(14, this.colorItem(Material.LIGHT_BLUE_WOOL, "&bAcik Mavi Chat", var3));
      var2.setItem(15, this.colorItem(Material.MAGENTA_WOOL, "&dAcik Mor Chat", var3));
      var2.setItem(16, this.colorItem(Material.RED_WOOL, "&cKirmizi Chat", var3));
      var2.setItem(22, this.item(Material.BARRIER, "&cKapat", null));
      var1.openInventory(var2);
   }

   private ItemStack toggleItem(Player var1, String var2, Material var3, String var4, String var5) {
      boolean var6 = this.getBool(var1, var2);
      Material var7 = var6 ? Material.LIME_DYE : Material.GRAY_DYE;
      ArrayList var8 = new ArrayList();
      var8.add(color("&7" + var5));
      var8.add(color(var6 ? "&aDurum: &aACIK" : "&cDurum: &cKAPALI"));
      var8.add(color("&eTikla: degistir"));
      return this.item(var7, var4, var8);
   }

   private ItemStack colorItem(Material var1, String var2, String var3) {
      ArrayList var4 = new ArrayList();
      String var5 = this.colorNameToCode(var2);
      var4.add(color("&7Chat mesaj rengi"));
      if (var5.equals(var3)) {
         var4.add(color("&aSU AN SECILI"));
      } else {
         var4.add(color("&eTikla: sec"));
      }

      return this.item(var1, var2, var4);
   }

   private String colorNameToCode(String var1) {
      if (var1.contains("Beyaz")) {
         return "&f";
      } else if (var1.contains("Sari")) {
         return "&e";
      } else if (var1.contains("Lime")) {
         return "&a";
      } else if (var1.contains("Mavi")) {
         return "&b";
      } else if (var1.contains("Mor")) {
         return "&d";
      } else {
         return var1.contains("Kirmizi") ? "&c" : "&f";
      }
   }

   private ItemStack item(Material var1, String var2, List<String> var3) {
      ItemStack var4 = new ItemStack(var1);
      ItemMeta var5 = var4.getItemMeta();
      var5.setDisplayName(color(var2));
      if (var3 != null) {
         ArrayList var6 = new ArrayList();

         for (String var8 : var3) {
            var6.add(color(var8));
         }

         var5.setLore(var6);
      }

      var4.setItemMeta(var5);
      return var4;
   }

   @EventHandler
   public void onSettingsClick(InventoryClickEvent var1) {
      if (var1.getWhoClicked() instanceof Player) {
         Player var2 = (Player)var1.getWhoClicked();
         if (var1.getView().getTitle().equals(color("&8Ayarlar"))) {
            var1.setCancelled(true);
            ItemStack var3 = var1.getCurrentItem();
            if (var3 == null || !var3.hasItemMeta() || !var3.getItemMeta().hasDisplayName()) {
               return;
            }

            String var4 = ChatColor.stripColor(var3.getItemMeta().getDisplayName());
            if (var4.startsWith("TPA")) {
               this.setBool(var2, "tpa", !this.getBool(var2, "tpa"));
               this.openSettings(var2);
            } else if (var4.startsWith("Duelo")) {
               this.setBool(var2, "duel", !this.getBool(var2, "duel"));
               this.openSettings(var2);
            } else if (var4.startsWith("Arkadaslik")) {
               this.setBool(var2, "friend", !this.getBool(var2, "friend"));
               this.openSettings(var2);
            } else if (var4.contains("Beyaz")
               || var4.contains("Sari")
               || var4.contains("Lime")
               || var4.contains("Mavi")
               || var4.contains("Mor")
               || var4.contains("Kirmizi")) {
               this.setColor(var2, this.colorNameToCode(var4));
               this.openSettings(var2);
            } else if (var4.equals("Kapat")) {
               var2.closeInventory();
            }
         }
      }
   }

   private String rankColor(Player var1) {
      String var2 = this.primaryGroup(var1);
      String var3 = var2 == null ? "" : var2.toLowerCase();
      switch (var3) {
         case "kurucu":
            return ChatColor.RED.toString();
         case "tester":
            return ChatColor.YELLOW.toString();
         case "vip":
            return ChatColor.GOLD.toString();
         case "default":
         default:
            return ChatColor.GRAY.toString();
      }
   }

   private String primaryGroup(Player var1) {
      try {
         LuckPerms var2 = LuckPermsProvider.get();
         User var3 = var2.getUserManager().getUser(var1.getUniqueId());
         if (var3 == null) {
            return null;
         } else {
            String var4 = var3.getPrimaryGroup();
            return var4 != null && !var4.isEmpty() ? var4 : "default";
         }
      } catch (Throwable var5) {
         return null;
      }
   }

   @EventHandler(
      priority = EventPriority.LOWEST
   )
   public void onChat(AsyncPlayerChatEvent var1) {
      Player var2 = var1.getPlayer();
      var1.setMessage(this.rankColor(var2) + var1.getMessage());
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onCommand(PlayerCommandPreprocessEvent var1) {
      Player var2 = var1.getPlayer();
      String var3 = var1.getMessage().substring(1).trim().toLowerCase();
      String var4 = var3.split(" ")[0];
      if ((var4.equals("pl") || var4.equals("plugins") || var4.equals("bukkit:pl") || var4.equals("bukkit:plugins"))
         && !var2.hasPermission("edge.social.seeplugins")
         && !var2.isOp()) {
         var1.setCancelled(true);
         var2.sendMessage(color("&cBu komutu kullanma yetkin yok!"));
      } else {
         if (var4.equals("tpa")) {
            String[] var5 = var3.split(" ");
            if (var5.length >= 2) {
               Player var6 = Bukkit.getPlayerExact(var5[1]);
               if (var6 != null && !this.getBool(var6, "tpa") && !var2.hasPermission("edge.social.bypass")) {
                  var1.setCancelled(true);
                  var2.sendMessage(color("&cBu oyuncu TPA isteklerini kapatmis."));
               }
            }
         }
      }
   }

   private List<String> friends(Player var1) {
      return this.getConfig().getStringList("friends." + var1.getUniqueId());
   }

   private List<String> requests(Player var1) {
      return this.getConfig().getStringList("requests." + var1.getUniqueId());
   }

   private void saveFriends(Player var1, List<String> var2) {
      this.getConfig().set("friends." + var1.getUniqueId(), var2);
      this.saveConfig();
   }

   private void saveRequests(Player var1, List<String> var2) {
      this.getConfig().set("requests." + var1.getUniqueId(), var2);
      this.saveConfig();
   }

   private UUID parseUuid(String var1) {
      Player var2 = Bukkit.getPlayerExact(var1);
      if (var2 != null) {
         return var2.getUniqueId();
      } else {
         try {
            return UUID.fromString(var1);
         } catch (IllegalArgumentException var4) {
            return null;
         }
      }
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (!(var1 instanceof Player var5)) {
         var1.sendMessage("Sadece oyuncular kullanabilir.");
         return true;
      } else if (var2.getName().equalsIgnoreCase("settings")) {
         this.openSettings(var5);
         return true;
      } else {
         return !var2.getName().equalsIgnoreCase("arkadas") && !var2.getName().equalsIgnoreCase("friend") ? false : this.handleFriend(var5, var4);
      }
   }

   private boolean handleFriend(Player var1, String[] var2) {
      if (var2.length == 0) {
         var1.sendMessage(color("&a/arkadas ekle <oyuncu>&7 - istek gonder"));
         var1.sendMessage(color("&a/arkadas kabul <oyuncu>&7 - istegi kabul et"));
         var1.sendMessage(color("&a/arkadas red <oyuncu>&7 - istegi reddet"));
         var1.sendMessage(color("&a/arkadas sil <oyuncu>&7 - arkadasini sil"));
         var1.sendMessage(color("&a/arkadas list&7 - arkadaslarini listele"));
         return true;
      } else {
         String var3 = var2[0].toLowerCase();
         switch (var3) {
            case "ekle":
            case "add":
               if (var2.length < 2) {
                  var1.sendMessage(color("&cKullanım: /arkadas ekle <oyuncu>"));
                  return true;
               } else {
                  Player var15 = Bukkit.getPlayerExact(var2[1]);
                  if (var15 == null) {
                     var1.sendMessage(color("&cOyuncu bulunamadi."));
                     return true;
                  } else if (var15.equals(var1)) {
                     var1.sendMessage(color("&cKendine arkadaslik istegi gonderemezsin."));
                     return true;
                  } else if (this.friends(var1).contains(var15.getUniqueId().toString())) {
                     var1.sendMessage(color("&cBu oyuncu zaten arkadasin."));
                     return true;
                  } else if (!allowFriend(var15.getUniqueId())) {
                     var1.sendMessage(color("&cBu oyuncu arkadaslik isteklerini kapatmis."));
                     return true;
                  } else {
                     var var19 = this.requests(var15);
                     if (var19.contains(var1.getUniqueId().toString())) {
                        var1.sendMessage(color("&cZaten istek gonderildi."));
                        return true;
                     }

                     var19.add(var1.getUniqueId().toString());
                     this.saveRequests(var15, var19);
                     var1.sendMessage(color("&aArkadaslik istegi gonderildi: &e" + var15.getName()));
                     var15.sendMessage(color("&e" + var1.getName() + " &asana arkadaslik istegi gonderdi!"));
                     var15.sendMessage(color("&aKabul etmek icin: &e/arkadas kabul " + var1.getName()));
                     return true;
                  }
               }
            case "kabul":
            case "accept":
               if (var2.length < 2) {
                  var1.sendMessage(color("&cKullanım: /arkadas kabul <oyuncu>"));
                  return true;
               } else {
                  Player var14 = Bukkit.getPlayerExact(var2[1]);
                  UUID var18 = var14 != null ? var14.getUniqueId() : this.parseUuid(var2[1]);
                  if (var18 == null) {
                     var1.sendMessage(color("&cOyuncu bulunamadi."));
                     return true;
                  } else {
                     var var22 = this.requests(var1);
                     if (!var22.contains(var18.toString())) {
                        var1.sendMessage(color("&cBoyle bir istek yok."));
                        return true;
                     }

                     var22.remove(var18.toString());
                     this.saveRequests(var1, var22);
                     var var24 = this.friends(var1);
                     var var25 = this.friends(var14);
                     var24.add(var18.toString());
                     var25.add(var1.getUniqueId().toString());
                     this.saveFriends(var1, var24);
                     this.saveFriends(var14, var25);
                     String var10 = var14 != null ? var14.getName() : var2[1];
                     var1.sendMessage(color("&a" + var10 + " artik arkadasin!"));
                     if (var14 != null) {
                        var14.sendMessage(color("&e" + var1.getName() + " &aarkadaslik istegini kabul etti!"));
                     }

                     return true;
                  }
               }
            case "red":
            case "deny":
               if (var2.length < 2) {
                  var1.sendMessage(color("&cKullanım: /arkadas red <oyuncu>"));
                  return true;
               } else {
                  Player var13 = Bukkit.getPlayerExact(var2[1]);
                  UUID var17 = var13 != null ? var13.getUniqueId() : this.parseUuid(var2[1]);
                  if (var17 == null) {
                     var1.sendMessage(color("&cOyuncu bulunamadi."));
                     return true;
                  }

                  var var21 = this.requests(var1);
                  if (var21.contains(var17.toString())) {
                     var21.remove(var17.toString());
                     this.saveRequests(var1, var21);
                     var1.sendMessage(color("&cIstek reddedildi."));
                  } else {
                     var1.sendMessage(color("&cBoyle bir istek yok."));
                  }

                  return true;
               }
            case "sil":
            case "remove":
               if (var2.length < 2) {
                  var1.sendMessage(color("&cKullanım: /arkadas sil <oyuncu>"));
                  return true;
               } else {
                  Player var12 = Bukkit.getPlayerExact(var2[1]);
                  UUID var16 = var12 != null ? var12.getUniqueId() : this.parseUuid(var2[1]);
                  if (var16 == null) {
                     var1.sendMessage(color("&cOyuncu bulunamadi."));
                     return true;
                  } else {
                     var var20 = this.friends(var1);
                     if (!var20.contains(var16.toString())) {
                        var1.sendMessage(color("&cBu oyuncu arkadasin degil."));
                        return true;
                     }

                     var20.remove(var16.toString());
                     this.saveFriends(var1, var20);
                     var var23 = this.friends(var12);
                     var23.remove(var1.getUniqueId().toString());
                     this.saveFriends(var12, var23);
                     var1.sendMessage(color("&cArkadas silindi."));
                     return true;
                  }
               }
            case "list":
               var var5 = this.friends(var1);
               if (var5.isEmpty()) {
                  var1.sendMessage(color("&cArkadas listesi bos."));
                  return true;
               }

               var1.sendMessage(color("&6&lArkadaslarin:"));
               int var6 = 0;

               for (String var8 : (Iterable<String>) (Iterable<?>) (var5)) {
                  try {
                     Player var9 = Bukkit.getPlayer(UUID.fromString(var8));
                     if (var9 != null) {
                        var1.sendMessage(color("&a- " + var9.getName() + " &7(Cevrimici)"));
                        var6++;
                     } else {
                        var1.sendMessage(color("&7- " + Bukkit.getOfflinePlayer(UUID.fromString(var8)).getName()));
                     }
                  } catch (IllegalArgumentException var11) {
                  }
               }

               var1.sendMessage(color("&7Cevrimici: &a" + var6 + "&7/" + var5.size()));
               return true;
            default:
               var1.sendMessage(color("&cBilinmeyen alt komut. /arkadas yazarak yardim al."));
               return true;
         }
      }
   }
}
