# Game Tracker — Stage 2 prototype

Personal game collection tracker: search via the RAWG API, manage the collection
(status, hours played, rating) and view stats. Console UI.

## Requirements
- JDK 17+ (built and tested on OpenJDK 27)
- No separate Maven install needed — the project uses the Maven wrapper
  (`mvnw.cmd` on Windows, `./mvnw` on Linux/macOS)
- Free RAWG API key from https://rawg.io/apidocs

## Configuration
Put the key in an environment variable (do NOT hardcode it in the code):
- PowerShell: `$env:RAWG_API_KEY = "your_key"`
- cmd: `set RAWG_API_KEY=your_key`
- Linux/macOS: `export RAWG_API_KEY=your_key`

If the key is not set, only the RAWG search (menu 1) reports an error; everything else works.

## Run (one command)
Windows: `mvnw.cmd compile exec:java`
Linux/macOS: `./mvnw compile exec:java`

## Tests
Windows: `mvnw.cmd clean test`
Linux/macOS: `./mvnw clean test`
Expected: `Tests run: 5, Failures: 0, Errors: 0`

## Demo data
Two pre-made clients are seeded at startup:
- alice: The Witcher 3 (id 3328, COMPLETED, 50 h, rating 9), Hades (id 1145360, PLAYING, 10 h)
- bob: Stardew Valley (id 1453900, PLAYING, 20 h, rating 8)

## Demo steps
1. Launch → client 1 (alice) → menu 2 (collection) and 3 (stats).
2. Main scenario: menu 1 → search a game → add hours/rating/status → stats update.
3. Error case: menu 4 → own game id → enter -5 hours → error message.
4. Client isolation: as alice, menu 4 → enter bob's game id 1453900 → "not accessible for client 'alice'".
5. Tests: run the test command above → 5 green.