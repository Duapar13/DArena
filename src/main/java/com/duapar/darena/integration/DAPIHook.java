package com.duapar.darena.integration;

import com.duapar.dapi.DAPI;
import com.duapar.dapi.service.ArenaService;
import com.duapar.dapi.service.SelectionService;
import com.duapar.darena.manager.ArenaManager;
import com.duapar.darena.service.DArenaServiceImpl;
import org.bukkit.Location;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.UUID;

/**
 * DArena dépend "en dur" de DAPI (depend: [DAPI]) : c'est la seule façon
 * pour un autre plugin D(nom) de savoir si un joueur combat en arène (ex:
 * DCombat pour ignorer ses kills dans les stats réelles). Aucune isolation
 * NoClassDefFoundError nécessaire (DAPI garanti présent, même raisonnement
 * que DGuard/DBounty). SelectionService (DWorldEdit) reste individuellement
 * optionnel, d'où la vérification de nullité.
 */
public final class DAPIHook {

    private DAPIHook() {
    }

    public static void registerArenaService(JavaPlugin plugin, ArenaManager arenaManager) {
        DAPI.registerPlugin(plugin, "ArenaService");
        DAPI.registerService(ArenaService.class, new DArenaServiceImpl(arenaManager), plugin);
    }

    public static Location getSelectionPos1(UUID playerId) {
        SelectionService service = DAPI.getService(SelectionService.class);
        return service == null ? null : service.getPos1(playerId);
    }

    public static Location getSelectionPos2(UUID playerId) {
        SelectionService service = DAPI.getService(SelectionService.class);
        return service == null ? null : service.getPos2(playerId);
    }
}
