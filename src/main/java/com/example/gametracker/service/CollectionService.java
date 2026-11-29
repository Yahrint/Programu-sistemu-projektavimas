package com.example.gametracker.service;

import com.example.gametracker.model.Game;
import com.example.gametracker.model.GameStatus;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CollectionService {
    private final String clientId;
    private final List<Game> games = new ArrayList<>();

    public CollectionService(String clientId) {
        this.clientId = clientId;
    }

    public String getClientId() {
        return clientId;
    }

    public void addGame(Game game) {
        game.setOwner(clientId);
        games.add(game);
    }

    public List<Game> getGames() {
        return games;
    }

    public Game getGameById(int id) {
        for (Game x : games) {
            if (x.getId() == id) return x;
        }
        throw new IllegalArgumentException(
                "Game " + id + " is not accessible for client '" + clientId + "'" );
    }

    private void requireOwnership(Game game) {
        if(!clientId.equals(game.getOwner())) {
            throw new IllegalArgumentException(
                    "Game '" + game.getTitle() + "' does not belong to client '" + clientId + "'");
        }
    }

    public void setStatus(Game game, GameStatus status) {
        requireOwnership(game);
        if(status == GameStatus.COMPLETED && game.getHoursPlayed() <= 0) {
            throw new IllegalArgumentException("Complete games must have more than 0 hours of gameplay");
        }
        game.setStatus(status);
    }

    public void setHours(Game game, double hours) {
        requireOwnership(game);
        if(hours < 0) {
            throw new IllegalArgumentException("Spent time playing can't be less than 0");
        }
        game.setHoursPlayed(hours);
    }

    public void setRating(Game game, int rating) {
        requireOwnership(game);
        if(rating < 1 || rating > 10) {
            throw new IllegalArgumentException("rating is only a a whole number from 1 to 10");
        }
        game.setRating(rating);
    }

    public double totalHours() {
        double sum = 0;
        for(Game x : games) sum += x.getHoursPlayed();
        return sum;
    }

    public double averageRating() {
        int sum = 0, count = 0;
        for (Game x : games) {
            if(x.getRating() != null) { sum += x.getRating(); count++; }
        }
        return count == 0 ? 0 : (double) sum/count;
    }

    //splits playtime to each genre
    public Map<String, Double> genreDistribution() {
        Map<String, Double> byGenre = new LinkedHashMap<>();
        for (Game x : games) {
            if(x.getGenres().isEmpty()) continue;
            double share = x.getHoursPlayed() / x.getGenres().size();
            for (String genre : x.getGenres()) {
                byGenre.merge(genre, share, Double::sum);
            }
        }
        return byGenre;
    }

    public List<Game> filterByStatus(GameStatus status) {
        List<Game> out = new ArrayList<>();
        for (Game x : games) if (x.getStatus() == status) out.add(x);
        return out;
    }

    public List<Game> sortedByHoursDesc() {
        List<Game> out = new ArrayList<>(games);
        out.sort(Comparator.comparingDouble(Game::getHoursPlayed).reversed());
        return out;
    }
}