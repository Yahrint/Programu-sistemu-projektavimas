package com.example.gametracker.repository;

import com.example.gametracker.model.Game;
import com.example.gametracker.model.GameStatus;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class JsonFileGameRepository implements GameRepository{
    private final Path file;
    private final ObjectMapper mapper = new ObjectMapper();
    private List<GameDto> store = new ArrayList<>();

    public JsonFileGameRepository(String filePath) {
        this.file = Paths.get(filePath);
        load();
    }

    @Override
    public synchronized void save(Game game) {
        store.removeIf(d -> d.id == game.getId() && game.getOwner().equals(d.owner));
        store.add(toDto(game));
        persist();
    }

    @Override
    public synchronized List<Game> findAllByOwner(String owner) {
        List<Game> out = new ArrayList<>();
        for (GameDto d : store) if (owner.equals(d.owner)) out.add(toGame(d));
        return out;
    }

    @Override
    public synchronized Optional<Game> findByIdAndOwner(int id, String owner) {
        for (GameDto d : store) {
            if (d.id == id && owner.equals(d.owner)) return Optional.of(toGame(d));
        }
        return Optional.empty();
    }

    private void load() {
        if(Files.exists(file)) {
            try {
                store = mapper.readValue(file.toFile(),
                        mapper.getTypeFactory().constructCollectionType(List.class, GameDto.class));
            } catch (IOException e) {
                throw new UncheckedIOException("Cannot read " + file, e);
            }
        }
    }

    private void persist() {
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(file.toFile(), store);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot write " + file, e);
        }
    }

    private static GameDto toDto(Game g) {
        GameDto d = new GameDto();
        d.id = g.getId();
        d.owner = g.getOwner();
        d.title = g.getTitle();
        d.genres = String.join(",", g.getGenres());
        d.status = g.getStatus().name();
        d.hours = g.getHoursPlayed();
        d.rating = g.getRating();
        return d;
    }

    private static Game toGame(GameDto d) {
        List<String> genres = (d.genres == null || d.genres.isBlank())
                ? List.of()
                : Arrays.stream(d.genres.split(",")).map(String::trim).collect(Collectors.toList());
        Game g = new Game(d.id, d.title, genres);
        g.setOwner(d.owner);
        g.setStatus(GameStatus.valueOf(d.status));
        g.setHoursPlayed(d.hours);
        g.setRating(d.rating);
        return g;
    }

    public static class GameDto {
        public int id;
        public String owner;
        public String title;
        public String genres;
        public String status;
        public double hours;
        public Integer rating;
    }
}
