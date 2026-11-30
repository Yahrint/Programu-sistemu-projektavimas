package com.example.gametracker;

import com.example.gametracker.model.Game;
import com.example.gametracker.model.GameStatus;
import com.example.gametracker.service.CollectionService;
import com.example.gametracker.repository.InMemoryGameRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CollectionServiceTest {
    @Test
    void normalCase_addsGameAndRecalculatesStats() {
        CollectionService service = new CollectionService("test", new InMemoryGameRepository());
        Game old = new Game(1, "Old Game", List.of("RPG"));
        service.addGame(old);
        service.setHours(old, 10);

        Game witcher = new Game(2, "Witcher 3", List.of("RPG", "Open World"));
        service.addGame(witcher);
        service.setHours(witcher, 50);
        service.setRating(witcher, 9);
        service.setStatus(witcher, GameStatus.COMPLETED);

        assertEquals(60, service.totalHours());
        assertEquals(9, service.averageRating());
        assertEquals(35, service.genreDistribution().get("RPG"));
        assertEquals("test", witcher.getOwner());
    }

    @Test
    void edgeCase_completedWithZeroHoursRejected_andUnratedExcludedFromAverage() {
        CollectionService service = new CollectionService("test", new InMemoryGameRepository());
        Game x = new Game(1, "Some Game", List.of("Shooter"));
        service.addGame(x);

        assertThrows(IllegalArgumentException.class, () -> service.setStatus(x, GameStatus.COMPLETED));
        assertEquals(GameStatus.NOT_STARTED, x.getStatus());
        assertEquals(0, service.averageRating());
    }

    @Test
    void errorCase_negativeHoursRejected() {
        CollectionService service = new CollectionService("test", new InMemoryGameRepository());
        Game x = new Game(1, "Some Game", List.of("Shooter"));
        service.addGame(x);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.setHours(x, -5));
        assertEquals("Spent time playing can't be less than 0", ex.getMessage());
        assertEquals(0, service.totalHours());
    }

    @Test
    void ratingOutsideOneToTenRejected() {
        CollectionService service = new CollectionService("test", new InMemoryGameRepository());
        Game x = new Game(1, "Some Game", List.of("Shooter"));
        service.addGame(x);
        assertThrows(IllegalArgumentException.class, () -> service.setRating(x, 11));
        assertThrows(IllegalArgumentException.class, () -> service.setRating(x, 0));
    }

    @Test
    void isolationTest_clientCannotReadOrModifyAnotherClientsGame() {
        CollectionService alice = new CollectionService("alice", new InMemoryGameRepository());
        CollectionService bob = new CollectionService("bob", new InMemoryGameRepository());

        Game bobsGame = new Game(1453900, "Stardew Valley", List.of("Simulation"));
        bob.addGame(bobsGame);

        assertEquals("bob", bobsGame.getOwner()); // data has a clear owner
        assertTrue(alice.getGames().isEmpty()); // alice cannot list bobs games
        assertThrows(IllegalArgumentException.class, () -> alice.getGameById(1453900)); // read refused
        assertThrows(IllegalArgumentException.class, () -> alice.setHours(bobsGame, 5)); //modify refused
        assertThrows(IllegalArgumentException.class, () -> alice.setStatus(bobsGame, GameStatus.COMPLETED));
        assertThrows(IllegalArgumentException.class, () -> alice.setRating(bobsGame, 10));

        //bobs data is untouched
        assertEquals(0, bobsGame.getHoursPlayed());
        assertEquals(GameStatus.NOT_STARTED, bobsGame.getStatus());
        assertNull(bobsGame.getRating());
    }
}