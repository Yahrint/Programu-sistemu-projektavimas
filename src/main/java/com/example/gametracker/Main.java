package com.example.gametracker;

import com.example.gametracker.api.RawgClient;
import com.example.gametracker.model.Game;
import com.example.gametracker.model.GameStatus;
import com.example.gametracker.repository.GameRepository;
import com.example.gametracker.repository.JsonFileGameRepository;
import com.example.gametracker.service.CollectionService;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {

    private static final Map<String, CollectionService> CLIENTS = new LinkedHashMap<>();

    public static void main(String[] args) throws Exception {
        GameRepository repo = new JsonFileGameRepository(
                System.getenv().getOrDefault("GAMES_FILE", "games.json"));
        seedDemoData(repo);

        Scanner scanner = new Scanner(System.in);
        RawgClient rawg = new RawgClient();

        System.out.println("\n=== GAME TRACKER ===");
        System.out.println("Choose client:");
        List<String> ids = new ArrayList<>(CLIENTS.keySet());
        for (int i = 0; i < ids.size(); i++) {
            System.out.println((i + 1) + ". " + ids.get(i));
        }
        System.out.print("> ");
        CollectionService collection = CLIENTS.get(ids.get(Integer.parseInt(scanner.nextLine().trim()) - 1));
        System.out.println("Logged in as: " + collection.getClientId());

        while (true) {
            System.out.println("\n=== GAME TRACKER (" + collection.getClientId() + ") ===");
            System.out.println("1. Search game  2. My collection  3. Stats  4. Edit game by id  5. Quit");
            System.out.print("> ");
            String choice = scanner.nextLine().trim();

            try {
                if (choice.equals("1")) {
                    System.out.print("Game name: ");
                    List<Game> found = rawg.search(scanner.nextLine().trim());
                    for (int i = 0; i < found.size(); i++) {
                        System.out.println((i + 1) + ". " + found.get(i).getTitle() + " " + found.get(i).getGenres());
                    }
                    System.out.print("Pick a number to add (0 to go back): ");
                    int pick = Integer.parseInt(scanner.nextLine().trim());
                    if (pick > 0 && pick <= found.size()) {
                        Game x = found.get(pick - 1);
                        collection.addGame(x);
                        System.out.print("Hours played: ");
                        collection.setHours(x, Double.parseDouble(scanner.nextLine().trim()));
                        System.out.print("Rating 1 to 10 (0 = skip): ");
                        int r = Integer.parseInt(scanner.nextLine().trim());
                        if (r > 0) collection.setRating(x, r);
                        System.out.print("Status (NOT_STARTED/PLAYING/COMPLETED/DROPPED): ");
                        collection.setStatus(x, GameStatus.valueOf(scanner.nextLine().trim().toUpperCase()));
                        System.out.println("Added: " + x);
                    }
                } else if (choice.equals("2")) {
                    if (collection.getGames().isEmpty()) {
                        System.out.println("(empty - search and add a game first)");
                    }
                    for (Game x : collection.getGames()) System.out.println("- " + x);
                } else if (choice.equals("3")) {
                    System.out.println("Games: " + collection.getGames().size());
                    System.out.println("Total hours: " + collection.totalHours());
                    System.out.println("Average rating: " + collection.averageRating());
                    System.out.println("Genres (By hours spent): ");
                    for (Map.Entry<String, Double> e : collection.genreDistribution().entrySet()) {
                        System.out.println("  " + e.getKey() + ": " + e.getValue() + " h");
                    }
                } else if (choice.equals("4")) {
                    System.out.print("Game id: ");
                    int id = Integer.parseInt(scanner.nextLine().trim());
                    Game x = collection.getGameById(id);
                    System.out.println("Found: " + x);
                    System.out.print("New hours played: ");
                    collection.setHours(x, Double.parseDouble(scanner.nextLine().trim()));
                    System.out.println("Updated: " + x);
                } else if (choice.equals("5")) {
                    break;
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println("Bye Bye");
    }

    private static void seedDemoData(GameRepository repo) {
        CollectionService user = new CollectionService("User", repo);
        CollectionService alice = new CollectionService("alice", repo);
        CollectionService bob = new CollectionService("bob", repo);

        CLIENTS.put("User", user);
        CLIENTS.put("alice", alice);
        CLIENTS.put("bob", bob);

        if (!alice.getGames().isEmpty()) return;

        Game witcher = new Game(3328, "The Witcher 3: Wild Hunt", List.of("Action", "RPG"));
        alice.addGame(witcher);
        alice.setHours(witcher, 50);
        alice.setRating(witcher, 9);
        alice.setStatus(witcher, GameStatus.COMPLETED);
        Game hades = new Game(1145360, "Hades", List.of("Indie", "Adventure", "Action", "RPG"));
        alice.addGame(hades);
        alice.setHours(hades, 10);
        alice.setStatus(hades, GameStatus.PLAYING);
        Game stardew = new Game(1453900, "Stardew Valley", List.of("Indie", "RPG", "Simulation"));
        bob.addGame(stardew);
        bob.setHours(stardew, 20);
        bob.setRating(stardew, 8);
        bob.setStatus(stardew, GameStatus.PLAYING);
    }
}