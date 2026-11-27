package com.edge.rank;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.group.Group;
import net.luckperms.api.model.user.User;
import net.luckperms.api.node.types.InheritanceNode;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class EdgeRank extends JavaPlugin implements CommandExecutor {
   private LuckPerms luckPerms;

   public void onEnable() {
      this.luckPerms = LuckPermsProvider.get();
      this.getCommand("rank").setExecutor(this);
      this.getLogger().info("EdgeRank enabled!");
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (var4.length < 3) {
         var1.sendMessage("§cKullanım: /rank <ver|sil> <oyuncu> <rank>");
         return true;
      } else {
         String var5 = var4[0].toLowerCase();
         String var6 = var4[1];
         String var7 = var4[2].toLowerCase();
         Player var8 = Bukkit.getPlayer(var6);
         if (var8 == null) {
            var1.sendMessage("§c" + var6 + " adlı oyuncu çevrimdışı!");
            return true;
         } else {
            User var9 = this.luckPerms.getUserManager().getUser(var8.getUniqueId());
            if (var9 == null) {
               var1.sendMessage("§c" + var6 + " kullanıcısı bulunamadı!");
               return true;
            } else {
               Group var10 = this.luckPerms.getGroupManager().getGroup(var7);
               if (var10 == null) {
                  var1.sendMessage("§c'" + var7 + "' adlı rank bulunamadı!");
                  return true;
               } else {
                  if (var5.equals("ver")) {
                     boolean var11 = var9.getNodes()
                        .stream()
                        .anyMatch(var1x -> var1x instanceof InheritanceNode ? ((InheritanceNode)var1x).getGroupName().equals(var7) : false);
                     if (var11) {
                        var1.sendMessage("§c" + var6 + " zaten §e" + this.getRankPrefix(var7) + " §crankına sahip!");
                        return true;
                     }

                     InheritanceNode var12 = (InheritanceNode)InheritanceNode.builder(var10).build();
                     var9.data().add(var12);
                     var9.setPrimaryGroup(var7);
                     this.luckPerms.getUserManager().saveUser(var9);
                     var1.sendMessage("§a" + var6 + " §7adlı oyuncuya §e" + this.getRankPrefix(var7) + " §7verildi!");
                     var8.sendMessage("§aTebrikler! §e" + this.getRankPrefix(var7) + " §arankına terfi ettin!");
                     String var13 = var1 instanceof Player ? var1.getName() : "Admin";
                     String var14 = this.getRankDisplayName(var7);
                     String var15 = "§6★ §e" + var13 + " §7adlı oyuncuya §e" + var14 + " §7rankını verdi!";

                     for (Player var17 : Bukkit.getOnlinePlayers()) {
                        var17.sendTitle("§6★ RANK HEDİYESİ ★", var15, 10, 60, 20);
                        var17.playSound(var17.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.0F);
                     }
                  } else if (var5.equals("sil")) {
                     boolean var18 = var9.getNodes()
                        .stream()
                        .noneMatch(var1x -> var1x instanceof InheritanceNode ? ((InheritanceNode)var1x).getGroupName().equals(var7) : false);
                     if (var18) {
                        var1.sendMessage("§c" + var6 + " zaten §e" + this.getRankPrefix(var7) + " §crankına sahip değil!");
                        return true;
                     }

                     InheritanceNode var19 = (InheritanceNode)InheritanceNode.builder(var10).build();
                     var9.data().remove(var19);
                     if (var9.getPrimaryGroup().equals(var7)) {
                        var9.setPrimaryGroup("default");
                     }

                     this.luckPerms.getUserManager().saveUser(var9);
                     var1.sendMessage("§c" + var6 + " §7adlı oyuncunun §e" + this.getRankPrefix(var7) + " §7rankı alındı!");
                     var8.sendMessage("§c" + this.getRankPrefix(var7) + " §crankın senden alındı!");
                  } else {
                     var1.sendMessage("§cKullanım: /rank <ver|sil> <oyuncu> <rank>");
                  }

                  return true;
               }
            }
         }
      }
   }

   private String getRankPrefix(String var1) {
      switch (var1) {
         case "vip":
            return "§6§l[VIP]";
         case "edgevip":
            return "§9§l[EDGE VIP]";
         case "tester":
            return "§b§l[Tester]";
         case "kurucu":
            return "§4§l[Kurucu]";
         default:
            return "[" + var1 + "]";
      }
   }

   private String getRankDisplayName(String var1) {
      switch (var1) {
         case "vip":
            return "VIP";
         case "edgevip":
            return "EDGE VIP";
         case "tester":
            return "Tester";
         case "kurucu":
            return "Kurucu";
         default:
            return var1;
      }
   }
}
