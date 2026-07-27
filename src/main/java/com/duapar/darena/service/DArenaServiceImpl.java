package com.duapar.darena.service;

import com.duapar.dapi.service.ArenaService;
import com.duapar.darena.manager.ArenaManager;

import java.util.UUID;

public class DArenaServiceImpl implements ArenaService {

    private final ArenaManager manager;

    public DArenaServiceImpl(ArenaManager manager) {
        this.manager = manager;
    }

    @Override
    public boolean isInArena(UUID playerId) {
        return manager.isInSession(playerId);
    }
}
