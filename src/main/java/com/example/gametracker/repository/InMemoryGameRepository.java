package com.example.gametracker.repository;

import com.example.gametracker.model.Game;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InMemoryGameRepository implements GameRepository {
    private final List<Game> games = new ArrayList<>();

    @Override
    public void save(Game game) {
        games.removeIf(x -> x.getId() == game.getId() && game.getOwner().equals(x.getOwner()));
        games.add(game);
    }

    @Override
    public List<Game> findAllByOwner(String owner) {
        List<Game> out = new ArrayList<>();
        for (Game x : games) if (owner.equals(x.getOwner())) out.add(x);
        return out;
    }

    @Override
    public Optional<Game> findByIdAndOwner(int id, String owner) {
        for (Game x : games) {
            if (x.getId() == id && owner.equals(x.getOwner())) return Optional.of(x);
        }
        return Optional.empty();
    }
}
