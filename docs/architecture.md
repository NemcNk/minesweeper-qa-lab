# Architecture

Diagrams are written in [Mermaid](https://mermaid.js.org/), so GitHub renders
them directly from this file. Edit the code blocks, not images.

The document goes from the outside in. Each diagram answers one question:

| Diagram                                                         | Question it answers                                              |
|-----------------------------------------------------------------|------------------------------------------------------------------|
| [Modules and subordination](#modules-and-subordination)         | Who owns what in the repository, and who depends on whom?        |
| [Quality pipeline](#quality-pipeline)                           | How code turns into reports, badges and an application artifact? |
| [Package dependencies](#package-dependencies)                   | How is the application split into layers?                        |
| [Runtime ownership and control](#runtime-ownership-and-control) | Who creates and calls whom while the game runs?                  |

## Modules and subordination

Nesting means "belongs to". A solid arrow means "controls / inherits / produces".
A dotted arrow means "only reads files of", with no code dependency.

```mermaid
flowchart TB
    CI["<b>GitHub Actions</b><br/>ci-quality-checks<br/><i>orchestrates every check</i>"]

    PARENT["<b>Parent POM</b><br/>versions · plugin management<br/>shared config/ (Checkstyle, SpotBugs)<br/><i>sets the rules for all modules</i>"]

    subgraph MODULES["Maven modules (independent of each other)"]
        direction LR
        APPM["<b>minesweeper-app</b><br/>Product<br/>game, UI, all product tests<br/>JaCoCo · PIT"]
        QT["<b>quality-tools</b><br/>Infrastructure<br/>package ci: badge generators<br/>and their tests"]
        QT -.->|"reads JaCoCo and PIT report files"| APPM
    end

    JAR(["Application artifact<br/>contains no ci classes"])

    subgraph OUT["Published results"]
        direction LR
        BADGES["branch <b>badges</b><br/>13 SVG badges"]
        ALLURE["branch <b>gh-pages</b><br/>Allure report"]
    end

    CI -->|"runs build, tests, PIT,<br/>static analysis, smoke"| MODULES
    PARENT -->|"inherited by"| MODULES
    APPM -->|produces| JAR
    QT -->|generates| BADGES
    CI -->|publishes| OUT

    classDef product fill:#e8f5e9,stroke:#388e3c,color:#1b5e20
    classDef infra fill:#fff8e1,stroke:#f9a825,color:#6d4c00
    classDef ci fill:#e3f2fd,stroke:#1976d2,color:#0d47a1
    classDef root fill:#f3e5f5,stroke:#8e24aa,color:#4a148c
    classDef out fill:#eeeeee,stroke:#9e9e9e,color:#424242
    class APPM product
    class QT infra
    class CI ci
    class PARENT root
    class BADGES,ALLURE,JAR out
```

| Module            | Responsibility                                   | Depends on                                                                | Shipped  |
|-------------------|--------------------------------------------------|---------------------------------------------------------------------------|----------|
| Parent POM        | Versions, plugin configuration, shared `config/` | none                                                                      | no       |
| `minesweeper-app` | The game and its tests                           | JavaFX, Jackson (runtime); JUnit, AssertJ, Mockito, jqwik, TestFX (tests) | yes      |
| `quality-tools`   | Badge generators and their tests                 | test libraries only; reads app reports as files                           | no       |

The application never depends on `quality-tools`, and `quality-tools` has no
code dependency on the application. Either module can be built and tested alone.

## Quality pipeline

Arrows show the order of stages. A stage runs only if the stage before it passed;
publishing runs only on `main`.

```mermaid
flowchart LR
    subgraph T["1. Build, test (job test)"]
        direction TB
        VER["mvn verify<br/>both modules"]
        ART["Application artifact check<br/>no ci/ classes"]
        JAC["JaCoCo report<br/>minesweeper-app"]
        JB["JaCoCo badges<br/>7 SVG"]
        AL["Allure report"]
        VER --> ART --> JAC --> JB
        VER --> AL
    end

    subgraph M["2. Mutation (job mutation)"]
        direction TB
        PIT["PIT<br/>minesweeper-app, profile mutation"]
        PB["PIT badges<br/>6 SVG"]
        PIT --> PB
    end

    SA["3. Static analysis<br/>Checkstyle · SpotBugs · PMD<br/>all modules"]
    SM["4. Smoke tests<br/>minesweeper-app"]
    E2E["5. E2E tests<br/>minesweeper-app"]

    subgraph P["6. Publishing (main only)"]
        direction TB
        PBR["badges branch"]
        PAL["gh-pages: Allure"]
    end

    T --> M --> SA --> SM --> E2E --> P

    classDef stage fill:#e3f2fd,stroke:#1976d2,color:#0d47a1
    classDef gate fill:#e8f5e9,stroke:#388e3c,color:#1b5e20
    class VER,JAC,JB,AL,PIT,PB stage
    class ART,SA,SM gate
```

## Package dependencies

An arrow means "depends on". There are no cycles, and `core` has no
dependency on JavaFX, so the game rules can be tested without a UI.

```mermaid
flowchart TB
    APP["<b>app</b><br/>Main"]
    UI["<b>ui</b> (JavaFX)<br/>MinesweeperApp · MinesweeperController<br/>MainMenuView · GameScreen · StatisticsView<br/>BoardView · CellView · GameTopPanel<br/>CountdownTimer · Pause/ResultOverlay"]
    LOG["<b>logging</b><br/>GameEventLogger"]
    STATS["<b>stats</b><br/>StatsRepository<br/>InMemory… · Json…<br/>DifficultyStats"]
    CORE["<b>core</b> (game rules, no UI)<br/>Game · BoardReader · GameEventListener<br/>BoardState · BombMap · BoardGeometry<br/>Matrix · BombPlacement"]
    MODEL["<b>model</b> (data)<br/>Coord · CellContent · CellState · CellSnapshot<br/>GameConfig · GameState · Difficulty"]
    JACKSON(["Jackson (JSON)"])

    APP --> UI
    UI --> CORE
    UI --> STATS
    UI --> LOG
    UI --> MODEL
    LOG -->|"GameEventListener"| CORE
    CORE --> MODEL
    STATS --> MODEL
    STATS --> JACKSON

    classDef app fill:#e8eaf6,stroke:#3f51b5,color:#1a237e
    classDef ui fill:#e3f2fd,stroke:#1976d2,color:#0d47a1
    classDef core fill:#e8f5e9,stroke:#388e3c,color:#1b5e20
    classDef side fill:#fff8e1,stroke:#f9a825,color:#6d4c00
    classDef model fill:#f3e5f5,stroke:#8e24aa,color:#4a148c
    classDef ext fill:#eeeeee,stroke:#9e9e9e,color:#424242
    class APP app
    class UI ui
    class CORE core
    class LOG,STATS side
    class MODEL model
    class JACKSON ext
```

## Runtime ownership and control

Solid arrows mean "creates / owns / calls". Dotted arrows mean "reads data
or receives events through an interface".

```mermaid
flowchart TB
    MAIN["app.Main"] -->|launches| APP["MinesweeperApp"]
    APP -->|creates| REPO[("JsonStatsRepository<br/>~/.minesweeper-qa-lab/statistics.json")]
    APP -->|creates| CTRL["MinesweeperController<br/><i>switches screens</i>"]

    CTRL -->|shows| MENU["MainMenuView<br/><i>difficulty selection</i>"]
    CTRL -->|shows| GS["GameScreen<br/><i>runs one game</i>"]
    CTRL -->|shows| STV["StatisticsView"]

    GS -->|creates| GAME["core.Game<br/><i>rules and state</i>"]
    GS -->|owns| BV["BoardView<br/>(cells)"]
    GS -->|owns| TOP["GameTopPanel<br/>(mines, time, face)"]
    GS -->|owns| TMR["CountdownTimer<br/>+ FxTicker"]
    GS -->|owns| OVL["PauseOverlay<br/>ResultOverlay"]

    GAME -->|owns| INNER["BombMap · BoardState<br/>BoardGeometry · Matrix"]
    GAME -.->|"events (GameEventListener)"| LOGGER["GameEventLogger<br/>System.Logger"]
    BV -.->|"reads (BoardReader)"| GAME
    GS -->|"records result<br/>(win / loss)"| REPO
    STV -.->|reads| REPO

    classDef ui fill:#e3f2fd,stroke:#1976d2,color:#0d47a1
    classDef core fill:#e8f5e9,stroke:#388e3c,color:#1b5e20
    classDef side fill:#fff8e1,stroke:#f9a825,color:#6d4c00
    classDef app fill:#e8eaf6,stroke:#3f51b5,color:#1a237e
    class MAIN,APP app
    class CTRL,MENU,GS,STV,BV,TOP,TMR,OVL ui
    class GAME,INNER core
    class REPO,LOGGER side
```

## Test seams

| Seam                      | Purpose                                |
|---------------------------|----------------------------------------|
| `BombPlacement`           | Fixed bomb layouts in tests            |
| `BoardReader`             | Read-only board view for the UI        |
| `Ticker` / `ManualTicker` | Deterministic timer tests              |
| `StatsRepository`         | In-memory or JSON statistics storage   |
| `GameEventListener`       | Observing game events (logging, tests) |
