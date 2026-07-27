package com.duapar.darena.storage;

import com.duapar.darena.model.Arena;

import java.util.List;

public interface ArenaStorage {

    void init() throws Exception;

    List<Arena> loadAll() throws Exception;

    void save(Arena arena);

    void delete(String name);

    void close();
}
