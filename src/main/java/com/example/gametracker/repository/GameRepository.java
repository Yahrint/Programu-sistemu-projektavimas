package com.example.gametracker.repository;

import com.example.gametracker.model.Game;
import java.util.List;
import java.util.Optional;

public interface GameRepository {
    void save(Game game);
    List<Game> findAllByOwner(String owner);
    Optional<Game> findByIdAndOwner(int id, String owner);
}
