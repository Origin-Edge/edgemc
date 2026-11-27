package com.edge.rank;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.group.Group;
import net.luckperms.api.model.user.User;
import net.luckperms.api.model.user.UserManager;
import net.luckperms.api.node.Node;
import net.luckperms.api.node.types.InheritanceNode;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;

public class EdgeRank extends JavaPlugin implements CommandExecutor {
    private LuckPerms luckPerms;

    @Override
    public void onEnable() {
        luckPerms = LuckPermsProvider.get();
        getCommand("rank").setExecutor(this);
        getLogger().info("EdgeRank enabled!");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("\u00a7cKullanım: /rank <ver|sil> <oyuncu> <rank>");
            return true;
        }

        String action = args[0].toLowerCase();
        String playerName = args[1];
        String rankName = args[2].toLowerCase();

        Player target = Bukkit.getPlayer(playerName);
        if (target == null) {
            sender.sendMessage("\u00a7c" + playerName + " adlı oyuncu çevrimdışı!");
            return true;
        }

        User user = luckPerms.getUserManager().getUser(target.getUniqueId());
        if (user == null) {
            sender.sendMessage("\u00a7c" + playerName + " kullanıcısı bulunamadı!");
            return true;
        }

        Group group = luckPerms.getGroupManager().getGroup(rankName);
        if (group == null) {
            sender.sendMessage("\u00a7c'" + rankName + "' adlı rank bulunamadı!");
            return true;
        }

        if (action.equals("ver")) {
            // Zaten bu rank'a sahip mi?
            boolean has = user.getNodes().stream().anyMatch(node -> {
                if (node instanceof InheritanceNode) {
                    return ((InheritanceNode) node).getGroupName().equals(rankName);
                }
                return false;
            });
            if (has) {
                sender.sendMessage("\u00a7c" + playerName + " zaten \u00a7e" + getRankPrefix(rankName) + " \u00a7crankına sahip!");
                return true;
            }

            InheritanceNode node = InheritanceNode.builder(group).build();
            user.data().add(node);

            // PRIMARY-GROUP'I DA DEĞİŞTİR
            user.setPrimaryGroup(rankName);

            luckPerms.getUserManager().saveUser(user);

            sender.sendMessage("\u00a7a" + playerName + " \u00a77adlı oyuncuya \u00a7e" + getRankPrefix(rankName) + " \u00a77verildi!");
            target.sendMessage("\u00a7aTebrikler! \u00a7e" + getRankPrefix(rankName) + " \u00a7arankına terfi ettin!");

            // Broadcast
            String senderName = sender instanceof Player ? sender.getName() : "Admin";
            String rankDisplayName = getRankDisplayName(rankName);
            String broadcastMsg = "\u00a76\u2605 \u00a7e" + senderName + " \u00a77adlı oyuncuya \u00a7e" + rankDisplayName + " \u00a77rankını verdi!";
            for (Player p : Bukkit.getOnlinePlayers()) {
                p.sendTitle("\u00a76\u2605 RANK HEDİYESİ \u2605", broadcastMsg, 10, 60, 20);
                p.playSound(p.getLocation(), org.bukkit.Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);
            }
        } else if (action.equals("sil")) {
            boolean hasNone = user.getNodes().stream().noneMatch(node -> {
                if (node instanceof InheritanceNode) {
                    return ((InheritanceNode) node).getGroupName().equals(rankName);
                }
                return false;
            });
            if (hasNone) {
                sender.sendMessage("\u00a7c" + playerName + " zaten \u00a7e" + getRankPrefix(rankName) + " \u00a7crankına sahip değil!");
                return true;
            }

            InheritanceNode node = InheritanceNode.builder(group).build();
            user.data().remove(node);

            // Eğer silinen rank primary-group ise default'a çevir
            if (user.getPrimaryGroup().equals(rankName)) {
                user.setPrimaryGroup("default");
            }

            luckPerms.getUserManager().saveUser(user);
            sender.sendMessage("\u00a7c" + playerName + " \u00a77adlı oyuncunun \u00a7e" + getRankPrefix(rankName) + " \u00a77rankı alındı!");
            target.sendMessage("\u00a7c" + getRankPrefix(rankName) + " \u00a7crankın senden alındı!");
        } else {
            sender.sendMessage("\u00a7cKullanım: /rank <ver|sil> <oyuncu> <rank>");
        }
        return true;
    }

    private String getRankPrefix(String rank) {
        switch (rank) {
            case "vip": return "\u00a76\u00a7l[VIP]";
            case "edgevip": return "\u00a79\u00a7l[EDGE VIP]";
            case "tester": return "\u00a7b\u00a7l[Tester]";
            case "kurucu": return "\u00a74\u00a7l[Kurucu]";
            default: return "[" + rank + "]";
        }
    }

    private String getRankDisplayName(String rank) {
        switch (rank) {
            case "vip": return "VIP";
            case "edgevip": return "EDGE VIP";
            case "tester": return "Tester";
            case "kurucu": return "Kurucu";
            default: return rank;
        }
    }
}
