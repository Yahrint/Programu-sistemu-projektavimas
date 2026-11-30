# Game Tracker — Stage 2 prototype

Personal game collection tracker: search via the RAWG API, manage the collection
(status, hours played, rating) and view stats. Console UI.

## Requirements
- JDK 17+ (built and tested on OpenJDK 27). Point `JAVA_HOME` at it, e.g.
    `setx JAVA_HOME "C:\Users\<you>\.jdks\openjdk-27"` (or add its `bin` folder to PATH)
- No separate Maven install needed — the project uses the Maven wrapper
  (`mvnw.cmd` on Windows, `./mvnw` on Linux/macOS)
- Free RAWG API key from https://rawg.io/apidocs

## Configuration
Put the key in an environment variable (do NOT hardcode it in the code):
- PowerShell: `$env:RAWG_API_KEY = "your_key"`
- cmd: `set RAWG_API_KEY=your_key`
- Linux/macOS: `export RAWG_API_KEY=your_key`

If the key is not set, only the RAWG search (menu 1) reports an error; everything else works.

## Storage
Data is persisted to a JSON file `games.json` in the project root — it is created
automatically on the first run (delete it to reset the demo data). Change the
location with the `GAMES_FILE` env var, e.g. `set GAMES_FILE=C:\data\mygames.json`.
Storage sits behind the `GameRepository` interface (`JsonFileGameRepository` for the
app, `InMemoryGameRepository` for tests); PostgreSQL is planned for Stage 3.

## Run (one command)
Windows: `mvnw.cmd compile exec:java`
Linux/macOS: `./mvnw compile exec:java`

## Tests
Windows: `mvnw.cmd clean test`
Linux/macOS: `./mvnw clean test`
Expected: `Tests run: 5, Failures: 0, Errors: 0`

## Demo data
Three pre-made clients are seeded on first run (picker: 1 = User, 2 = alice, 3 = bob):
- User: empty collection
- alice: The Witcher 3 (id 3328, COMPLETED, 50 h, rating 9), Hades (id 1145360, PLAYING, 10 h)
- bob: Stardew Valley (id 1453900, PLAYING, 20 h, rating 8)

## Demo steps
1. Launch → client 2 (alice) → menu 2 (collection) and 3 (stats).
2. Main scenario: menu 1 → search a game → add hours/rating/status → stats update.
3. Error case: menu 4 → own game id → enter -5 hours → error message.
4. Client isolation: as alice, menu 4 → enter bob's game id 1453900 → "not accessible for client 'alice'".
5. Tests: run the test command above → 5 green.


## Project structure
- `model` — Game, GameStatus (data)
- `service` — CollectionService: business rules, validation, stats, client isolation
- `repository` — GameRepository interface + JSON / in-memory implementations (storage layer)
- `api` — RawgClient (external RAWG API)
- `Main` — console UI only, no business logic