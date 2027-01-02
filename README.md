<p align="center">
  <img src="docs/images/cover.png" alt="Games: a grid of mines, a domino board and a hangman word on a dark ground" width="100%">
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-ffd23f?style=flat-square&labelColor=14181f" alt="Java 21">
  <img src="https://img.shields.io/badge/JavaScript-Vite_·_Vitest-5fd38d?style=flat-square&labelColor=14181f" alt="JavaScript with Vite and Vitest">
  <img src="https://img.shields.io/badge/Coverage-100%25_on_the_web_games-6ea8ff?style=flat-square&labelColor=14181f" alt="100% line coverage on the web games">
  <img src="https://img.shields.io/badge/License-MIT-ff9a3c?style=flat-square&labelColor=14181f" alt="MIT license">
</p>

<p align="center">
  <a href="#index">Index</a> ·
  <a href="#screenshots">Screenshots</a> ·
  <a href="#structure">Structure</a> ·
  <a href="#testing">Testing</a>
</p>

---

A monorepo of small, self-contained games from the [Lantieridev](https://github.com/Lantieridev) portfolio — 5 in Java (terminal, POO-heavy) and 2 in vanilla JS (browser). Each one is independent: its own `pom.xml`/`package.json`, its own test suite, its own README with full rules and architecture notes.

For the flagship, larger project (Human vs. AI, full frontend/backend), see [pokemon-tcg](https://github.com/Lantieridev/pokemon-tcg) — it stays in its own repo.

## Index

| Game | Stack | Tests | Coverage | Run |
|---|---|---|---|---|
| [poker](poker/) | Java 21, terminal | 85 | 46% line / 33% branch | `mvn compile exec:java` |
| [escoba-15](escoba-15/) | Java 21, terminal | 60 | 83% line / 77% branch | `mvn compile exec:java` |
| [battleship](battleship/) | Java 21, terminal | 32 | 38% line / 33% branch | `mvn compile exec:java` |
| [minesweeper](minesweeper/) | Java 21, terminal | — | **100% line / 99% branch** | `mvn compile exec:java` |
| [dominio-elemental](dominio-elemental/) | Java 21, terminal | 78 | 96% line / 87% branch | `mvn compile exec:java` |
| [dominio](dominio/) | JS, Vite, Tailwind, browser | 151 | **100% line / 99% branch** | `npm install && npm run dev` |
| [hangman](hangman/) | JS, Vitest, browser | 35 | **100% line / branch** | `npm install && npm test`, then open `index.html` |

Folder names match the actual game, plainly — no `-pro`/`-premium`/`-engine` marketing suffixes. `dominio` (an 8×8 cyclic-dominance strategy game) and `dominio-elemental` (a 36-card combination game) are unrelated games that happen to share a root name in Spanish — both are named after their real academic assignment titles.

## Screenshots

The two browser games share one look: flat color on a dark ground, a single bright accent, and motion that follows what you do.

**Dominio** — each piece has its own emblem and temperament (Roca beats Bruma, Espina beats Roca, Bruma beats Espina), and the side panels keep the scoring rules and the piece guide in view.

<p align="center">
  <img src="docs/images/dominio-setup.jpg" alt="Dominio start screen: setup card next to the three pieces" width="49%">
  <img src="docs/images/dominio-game.jpg" alt="Dominio match: board with scoring rules and piece guide" width="49%">
</p>

**Hangman** — letter tiles drop in on a hit, the attempts row shakes on a miss.

<p align="center">
  <img src="docs/images/hangman.jpg" alt="Hangman mid-game: tiles, attempts, used letters" width="70%">
</p>

## Structure

```mermaid
flowchart LR
    Root["games/ (monorepo)"]

    subgraph Java["Java 21 games — own pom.xml"]
        Poker[poker]
        Escoba[escoba-15]
        Battleship[battleship]
        Mines[minesweeper]
        Dele[dominio-elemental]
    end

    subgraph JS["JS games — own package.json"]
        Dominio[dominio]
        Hangman[hangman]
    end

    Root --> Java
    Root --> JS

    CI["ci.yml\nJava matrix: mvn verify\nJS matrix: npm run test:coverage"]
    Java --> CI
    JS --> CI
```

Cada juego es independiente — sin dependencias cruzadas entre carpetas, solo comparten el CI root que corre el gate real de cada uno.

## Testing

Every game has its own test suite, its own coverage bar, and a JaCoCo/Vitest gate that fails the build on a regression — run them from inside each subfolder:

```bash
cd <game>
mvn verify              # Java games — tests + coverage gate
npm run test:coverage   # JS games — Vitest + coverage thresholds
```

`poker`, `escoba-15`, and `battleship` have documented, real coverage gaps below the other four (mostly `Scanner`-driven interactive loops and combinatorial logic like poker's hand evaluator) — each gate is set to that honest current floor rather than a number the build can't actually meet, and noted here rather than papered over with fake tests.

CI (`.github/workflows/ci.yml`) runs every game's real gate on every push — a Java game matrix (`mvn verify`) and a JS game matrix (`npm run test:coverage`). CodeQL (`.github/workflows/codeql.yml`) discovers all Java modules dynamically via `pom.xml`, so adding a new Java module only requires adding it to the `ci.yml` matrix.

To enable the versioned pre-commit hook (secret scan + compile/test on staged folders), run once per clone:

```bash
git config core.hooksPath .githooks
```

## History

Each of these started as an individual academic assignment (UTN FRC, Backend/Frontend Programming) and was later cleaned up, bug-fixed, and brought up to a real testing bar for the portfolio. They were consolidated here from separate repos on 2026-07-09 to keep the profile focused — the original repos are archived, not deleted.

---

*Developed by [Martin Lantieri](https://github.com/Lantieridev) - 2026*
