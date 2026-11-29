package com.example.gametracker.model;

import java.util.List;

public class Game {
    private final int id;
    private final String title;
    private final List<String> genres;
    private String owner;
    private GameStatus status;
    private double hoursPlayed;
    private Integer rating;

    public Game(int id, String title, List<String> genres) {
        this.id = id;
        this.title = title;
        this.genres = genres;
        this.status = GameStatus.NOT_STARTED;
        this.hoursPlayed = 0;
        this.rating = null;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public List<String> getGenres() { return genres; }
    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }
    public GameStatus getStatus() { return status; }
    public void setStatus (GameStatus status) { this.status = status; }
    public double getHoursPlayed() { return hoursPlayed; }
    public void setHoursPlayed(double hoursPlayed) { this.hoursPlayed = hoursPlayed; }
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    @Override
    public String toString() {
        return id + ". " + title + " [" + status + ", " + hoursPlayed + " h"
                + (rating != null ? ", rating " + rating : "") + "]";
    }
}