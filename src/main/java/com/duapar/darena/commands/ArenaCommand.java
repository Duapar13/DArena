package com.duapar.darena.commands;

import com.duapar.darena.manager.ArenaException;
import com.duapar.darena.manager.ArenaManager;
import com.duapar.darena.model.Arena;
import com.duapar.darena.util.Msg;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class ArenaCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = Arrays.asList(
            "create", "delete", "setkit", "setspawn", "join", "leave", "list", "help");

    private final ArenaManager arenaManager;

    public ArenaCommand(ArenaManager arenaManager) {
        this.arenaManager = arenaManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        try {
            if (args.length == 0) {
                sendHelp(sender);
                return true;
            }
            switch (args[0].toLowerCase(Locale.ROOT)) {
                case "create":
                    handleCreate(sender, args);
                    break;
                case "delete":
                    handleAdmin(sender);
                    if (args.length < 2) {
                        throw new ArenaException("Utilisation: /arena delete <nom>");
                    }
                    arenaManager.delete(args[1]);
                    Msg.success(sender, "Arène '" + args[1] + "' supprimée.");
                    break;
                case "setkit":
                    handleSetKit(sender, args);
                    break;
                case "setspawn":
                    handleSetSpawn(sender, args);
                    break;
                case "join":
                    handleJoin(sender, args);
                    break;
                case "leave":
                    handleLeave(sender);
                    break;
                case "list":
                    handleList(sender);
                    break;
                default:
                    sendHelp(sender);
                    break;
            }
        } catch (ArenaException e) {
            Msg.error(sender, e.getMessage());
        }
        return true;
    }

    private Player requirePlayer(CommandSender sender) {
        if (!(sender instanceof Player)) {
            throw new ArenaException("Seul un joueur peut utiliser cette commande.");
        }
        return (Player) sender;
    }

    private void handleAdmin(CommandSender sender) {
        if (!sender.hasPermission("darena.admin")) {
            throw new ArenaException("Tu n'as pas la permission de gérer les arènes.");
        }
    }

    private void handleCreate(CommandSender sender, String[] args) {
        handleAdmin(sender);
        Player player = requirePlayer(sender);
        if (args.length < 2) {
            throw new ArenaException("Utilisation: /arena create <nom> (avec une sélection DWorldEdit active)");
        }
        Arena arena = arenaManager.create(player, args[1]);
        Msg.success(sender, "Arène '" + arena.getName() + "' créée. Utilise /arena setkit " + arena.getName() + " pour définir le kit.");
    }

    private void handleSetKit(CommandSender sender, String[] args) {
        handleAdmin(sender);
        Player player = requirePlayer(sender);
        if (args.length < 2) {
            throw new ArenaException("Utilisation: /arena setkit <nom>");
        }
        arenaManager.setKit(player, args[1]);
        Msg.success(sender, "Kit de l'arène '" + args[1] + "' défini à partir de ton inventaire actuel.");
    }

    private void handleSetSpawn(CommandSender sender, String[] args) {
        handleAdmin(sender);
        Player player = requirePlayer(sender);
        if (args.length < 2) {
            throw new ArenaException("Utilisation: /arena setspawn <nom>");
        }
        arenaManager.setSpawn(player, args[1]);
        Msg.success(sender, "Point d'apparition de l'arène '" + args[1] + "' défini à ta position.");
    }

    private void handleJoin(CommandSender sender, String[] args) {
        if (!sender.hasPermission("darena.use")) {
            throw new ArenaException("Tu n'as pas la permission de rejoindre une arène.");
        }
        Player player = requirePlayer(sender);
        if (args.length < 2) {
            throw new ArenaException("Utilisation: /arena join <nom>");
        }
        arenaManager.join(player, args[1]);
        Msg.success(player, "Tu as rejoint l'arène '" + args[1] + "' !");
    }

    private void handleLeave(CommandSender sender) {
        Player player = requirePlayer(sender);
        if (!arenaManager.leave(player)) {
            Msg.send(player, "Tu n'es dans aucune arène.");
            return;
        }
        Msg.success(player, "Tu as quitté l'arène.");
    }

    private void handleList(CommandSender sender) {
        List<String> names = arenaManager.listNames();
        if (names.isEmpty()) {
            Msg.send(sender, "Aucune arène créée pour le moment.");
            return;
        }
        Msg.send(sender, "Arènes: " + ChatColor.WHITE + String.join(ChatColor.GRAY + ", " + ChatColor.WHITE, names));
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(ChatColor.DARK_GRAY + "==== " + ChatColor.DARK_AQUA + "DArena" + ChatColor.DARK_GRAY + " ====");
        sender.sendMessage(ChatColor.GOLD + "/arena join <nom>" + ChatColor.GRAY + " - Rejoint une arène.");
        sender.sendMessage(ChatColor.GOLD + "/arena leave" + ChatColor.GRAY + " - Quitte l'arène en cours.");
        sender.sendMessage(ChatColor.GOLD + "/arena list" + ChatColor.GRAY + " - Liste les arènes.");
        sender.sendMessage(ChatColor.GOLD + "/arena create <nom>" + ChatColor.GRAY + " - Crée depuis ta sélection DWorldEdit (admin).");
        sender.sendMessage(ChatColor.GOLD + "/arena setkit <nom>" + ChatColor.GRAY + " - Kit = ton inventaire actuel (admin).");
        sender.sendMessage(ChatColor.GOLD + "/arena setspawn <nom>" + ChatColor.GRAY + " - Point d'apparition = ta position (admin).");
        sender.sendMessage(ChatColor.GOLD + "/arena delete <nom>" + ChatColor.GRAY + " - Supprime une arène (admin).");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            String partial = args[0].toLowerCase(Locale.ROOT);
            return SUBCOMMANDS.stream().filter(s -> s.startsWith(partial)).collect(Collectors.toList());
        }
        if (args.length == 2 && Arrays.asList("delete", "setkit", "setspawn", "join").contains(args[0].toLowerCase(Locale.ROOT))) {
            String partial = args[1].toLowerCase(Locale.ROOT);
            return arenaManager.listNames().stream().filter(s -> s.startsWith(partial)).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }
}
