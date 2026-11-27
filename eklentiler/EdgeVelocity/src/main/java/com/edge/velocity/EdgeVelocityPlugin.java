package com.edge.velocity;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.player.KickedFromServerEvent;
import com.velocitypowered.api.event.player.ServerPostConnectEvent;
import com.velocitypowered.api.event.player.KickedFromServerEvent.RedirectPlayer;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import net.kyori.adventure.title.Title.Times;
import org.slf4j.Logger;

@Plugin(
   id = "edgevelocity",
   name = "EdgeVelocity",
   version = "1.2.0",
   description = "Origin Edge Velocity Fallback, Dynamic Routing and Reconnection Handler",
   authors = {"Kefy3"}
)
public class EdgeVelocityPlugin {
   private final ProxyServer server;
   private final Logger logger;
   private final Map<UUID, String> serverRedirects = new ConcurrentHashMap<>();

   @Inject
   public EdgeVelocityPlugin(ProxyServer var1, Logger var2) {
      this.server = var1;
      this.logger = var2;
      var2.info("EdgeVelocity Dynamic Fallback Plugin v1.2.0 activated!");
   }

   @Subscribe
   public void onKicked(KickedFromServerEvent var1) {
      if (!var1.kickedDuringServerConnect()) {
         RegisteredServer var2 = var1.getServer();
         String var3 = var2.getServerInfo().getName().toLowerCase();
         Player var4 = var1.getPlayer();
         Optional var5 = this.server.getServer("lobby");
         Optional var6 = this.server.getServer("smp");
         RegisteredServer var7 = null;
         TextComponent var8 = null;
         if (var3.equals("lobby")) {
            if (var6.isPresent()) {
               var7 = (RegisteredServer)var6.get();
               var8 = Component.text("⚡ Lobi sunucusu yeniden başlatılıyor. EdgeSMP sunucusuna aktarıldınız.", TextColor.color(255, 170, 0));
               this.serverRedirects.put(var4.getUniqueId(), "lobby_to_smp");
            }
         } else if (var3.equals("smp")) {
            if (var5.isPresent()) {
               var7 = (RegisteredServer)var5.get();
               var8 = Component.text("⚡ EdgeSMP sunucusu yeniden başlatılıyor. Ana Lobiye aktarıldınız.", TextColor.color(255, 85, 85));
               this.serverRedirects.put(var4.getUniqueId(), "smp_to_lobby");
            }
         } else if (var3.equals("kitpvp") || var3.contains("pvp")) {
            if (var5.isPresent()) {
               var7 = (RegisteredServer)var5.get();
               var8 = Component.text("⚡ EdgePVP sunucusu kapalı. Ana Lobiye aktarıldınız.", TextColor.color(255, 170, 0));
               this.serverRedirects.put(var4.getUniqueId(), "pvp_to_lobby");
            } else if (var6.isPresent()) {
               var7 = (RegisteredServer)var6.get();
               var8 = Component.text("⚡ EdgePVP ve Lobi kapalı. EdgeSMP sunucusuna aktarıldınız.", TextColor.color(255, 85, 85));
               this.serverRedirects.put(var4.getUniqueId(), "pvp_to_smp");
            }
         }

         if (var7 != null && !var7.equals(var2)) {
            this.logger
               .info("Player {} kicked/disconnected from {}, redirecting to {}", new Object[]{var4.getUsername(), var3, var7.getServerInfo().getName()});
            var1.setResult(RedirectPlayer.create(var7, var8));
         }
      }
   }

   @Subscribe
   public void onServerConnected(ServerPostConnectEvent var1) {
      Player var2 = var1.getPlayer();
      String var3 = this.serverRedirects.remove(var2.getUniqueId());
      if (var3 != null) {
         this.server.getScheduler().buildTask(this, () -> {
            if (var2.isActive()) {
               Times var2x = Times.times(Duration.ofMillis(300L), Duration.ofMillis(3500L), Duration.ofMillis(1000L));
               TextComponent var3x;
               TextComponent var4;
               String var5;
               switch (var3) {
                  case "lobby_to_smp":
                     var3x = Component.text("LOBİ YENİDEN BAŞLATILIYOR", TextColor.color(255, 170, 0), new TextDecoration[]{TextDecoration.BOLD});
                     var4 = Component.text("EdgeSMP sunucusuna aktarıldınız.", TextColor.color(85, 255, 85));
                     var5 = "§6§lEDGEMC NETWORK §8» §eLobi sunucusu yeniden başlatılıyor! §aGüvenliğiniz için EdgeSMP sunucusuna aktarıldınız.";
                     break;
                  case "smp_to_lobby":
                     var3x = Component.text("EDGESMP YENİDEN BAŞLATILIYOR", TextColor.color(255, 85, 85), new TextDecoration[]{TextDecoration.BOLD});
                     var4 = Component.text("Ana lobiye aktarıldınız, kısa süre sonra tekrar açılacaktır.", TextColor.color(255, 200, 0));
                     var5 = "§6§lEDGEMC NETWORK §8» §c§lEdgeSMP sunucusu yeniden başlatılıyor! §eGüvenliğiniz için Ana Lobiye aktarıldınız.";
                     break;
                  case "pvp_to_lobby":
                     var3x = Component.text("EDGEPVP KAPALI", TextColor.color(255, 85, 85), new TextDecoration[]{TextDecoration.BOLD});
                     var4 = Component.text("Ana lobiye aktarıldınız.", TextColor.color(255, 200, 0));
                     var5 = "§6§lEDGEMC NETWORK §8» §cPvP sunucusu şu anda kapalıdır! §eAna Lobiye aktarıldınız.";
                     break;
                  case "pvp_to_smp":
                     var3x = Component.text("EDGEPVP VE LOBİ KAPALI", TextColor.color(255, 85, 85), new TextDecoration[]{TextDecoration.BOLD});
                     var4 = Component.text("EdgeSMP sunucusuna aktarıldınız.", TextColor.color(85, 255, 85));
                     var5 = "§6§lEDGEMC NETWORK §8» §cPvP ve Lobi sunucuları kapalı olduğu için §aEdgeSMP sunucusuna aktarıldınız.";
                     break;
                  default:
                     return;
               }

               Title var6 = Title.title(var3x, var4, var2x);
               var2.showTitle(var6);
               var2.sendMessage(Component.text(var5));
            }
         }).delay(600L, TimeUnit.MILLISECONDS).schedule();
      }
   }
}
