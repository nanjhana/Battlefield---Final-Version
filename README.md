# BATTLESHIP: DEEP STRIKE

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/GUI-Java%20Swing-blue)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven&logoColor=white)
![JUnit5](https://img.shields.io/badge/Tests-JUnit%205-25A162?logo=junit5&logoColor=white)
![OOP](https://img.shields.io/badge/Architecture-OOP%20%7C%20MVC%20%7C%20Strategy-00D4FF)

## 1. Project Description

**BATTLESHIP: DEEP STRIKE** is a desktop naval strategy game built entirely in **Java 17** using **Java Swing** for the graphical user interface, **Maven** for dependency and build management, and **JUnit 5** for automated unit testing. A human player deploys a five-vessel fleet on a 10×10 grid and battles an AI opponent supporting three tactical difficulty levels (**Easy**, **Medium**, and **Hard**).

---

## 2. Game Overview

Players command a classic naval fleet across a 10×10 tactical sector grid (`A1`–`J10`). After deploying all five vessels either manually (with horizontal/vertical orientation and real-time placement preview) or randomly, combat proceeds in alternating turns until one fleet is completely destroyed.

---

## 3. Screenshots

> Replace placeholder paths with actual captures from your local Swing session in `docs/screenshots/`.

| Home Screen (Radar Menu) | Ship Placement Screen |
|---|---|
| ![Home Screen](docs/screenshots/home_screen.png) | ![Placement Screen](docs/screenshots/placement_screen.png) |

| Naval Combat Screen | Game Over & Statistics |
|---|---|
| ![Game Screen](docs/screenshots/game_screen.png) | ![Game Over Screen](docs/screenshots/game_over_screen.png) |

---

## 4. Features

- **Four Complete Swing Screens**: Animated sonar Home screen, interactive Ship Placement screen, dual-grid Combat screen, and Game Over telemetry screen.
- **Manual & Automatic Fleet Deployment**: Live green/red cell hover preview, Horizontal/Vertical toggle (plus right-click rotation), click-to-reposition ships, Random Place, and Reset controls.
- **Three AI Difficulty Modes**:
  - **Easy**: Random targeting over remaining open coordinates.
  - **Medium**: Hunt-and-target strategy exploring orthogonal cells after confirmed hits.
  - **Hard**: Dynamic probability density heatmap combined with checkerboard parity and axis-locked pursuit.
- **Strict Validation & Custom Exceptions**: Prevents out-of-bounds placement, overlapping ships, duplicate vessels, and repeated attacks on the same sector.
- **Full Combat Telemetry**: Real-time turn indicator, hit/miss counters, accuracy percentage, remaining ship status badges, and final score calculation.

---

## 5. Technologies Used

- **Language**: Java 17
- **GUI Framework**: Java Swing (`JFrame`, `JPanel`, `CardLayout`, `GridBagLayout`, `Graphics2D`, `javax.swing.Timer`)
- **Core Collections**: `ArrayList`, `EnumMap`, `EnumSet`, `HashSet`, `ArrayDeque`
- **Build & Dependency Management**: Apache Maven
- **Unit Testing**: JUnit 5 (`org.junit.jupiter:junit-jupiter`)

---

## 6. OOPS Concepts Implemented

| Concept | Implementation in Project | Concrete Class Examples |
|---|---|---|
| **Encapsulation** | Private fields with controlled getters/setters and defensive unmodifiable collections protect board and ship integrity. | `Cell` (`state`, `ship`), `Ship` (`hitCoordinates`), `Board` (`grid[][]`, `fleet`) |
| **Inheritance** | Shared player state (`board`, `fleet`, `attackHistory`, `hits`, `misses`) is inherited from a common base class. | `Player` &rarr; `HumanPlayer`, `ComputerPlayer` |
| **Abstraction** | `Player` defines `abstract Coordinate decideAttack(Board opponentBoard)` while hiding attack execution boilerplate in `executeAttack(Player)`. | `Player.java`, `Game.java` |
| **Polymorphism** | `Game` interacts with `Player` references (`humanPlayer`, `computerPlayer`) and calls `executeAttack()` / `decideAttack()`, dispatching dynamically to human or AI behavior. | `HumanPlayer.decideAttack()`, `ComputerPlayer.decideAttack()` |
| **Interfaces** | Strategy contracts decouple AI targeting and fleet placement algorithms from `ComputerPlayer`. | `AttackStrategy`, `ShipPlacementStrategy` |
| **Composition** | Strong ownership hierarchy models real-world domain relationships. | `Game` &rarr; two `Player`s; `Player` &rarr; `Fleet` &amp; `Board`; `Fleet` &rarr; `Ship`s; `Board` &rarr; `Cell[][]` |
| **Exception Handling** | Custom checked exceptions enforce domain invariants cleanly without crashing the GUI. | `InvalidPlacementException`, `AlreadyAttackedException` |
| **Collections** | Efficient Java collections manage ships, hit tracking, and AI queues. | `EnumMap<ShipType, Ship>`, `HashSet<Coordinate>`, `ArrayDeque<Coordinate>`, `ArrayList<Ship>` |

---

## 7. Project Architecture & Folder Structure

Game rules and state live strictly in `model`, `player`, `strategy`, `game`, and `exception`, completely decoupled from Swing components in `ui`.

```text
battleship/
├── pom.xml
├── README.md
├── .gitignore
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/battleship/
    │   │       ├── Main.java
    │   │       ├── exception/
    │   │       │   ├── AlreadyAttackedException.java
    │   │       │   └── InvalidPlacementException.java
    │   │       ├── game/
    │   │       │   ├── Game.java
    │   │       │   ├── GameState.java
    │   │       │   └── GameStatistics.java
    │   │       ├── model/
    │   │       │   ├── AttackOutcome.java
    │   │       │   ├── AttackResult.java
    │   │       │   ├── Board.java
    │   │       │   ├── Cell.java
    │   │       │   ├── CellState.java
    │   │       │   ├── Coordinate.java
    │   │       │   ├── Difficulty.java
    │   │       │   ├── Fleet.java
    │   │       │   ├── Orientation.java
    │   │       │   ├── Ship.java
    │   │       │   └── ShipType.java
    │   │       ├── player/
    │   │       │   ├── ComputerPlayer.java
    │   │       │   ├── HumanPlayer.java
    │   │       │   └── Player.java
    │   │       ├── strategy/
    │   │       │   ├── AttackStrategy.java
    │   │       │   ├── EasyAttackStrategy.java
    │   │       │   ├── HardAttackStrategy.java
    │   │       │   ├── MediumAttackStrategy.java
    │   │       │   ├── RandomShipPlacementStrategy.java
    │   │       │   └── ShipPlacementStrategy.java
    │   │       ├── ui/
    │   │       │   ├── BattleshipFrame.java
    │   │       │   ├── GameOverPanel.java
    │   │       │   ├── GamePanel.java
    │   │       │   ├── GridPanel.java
    │   │       │   ├── HomePanel.java
    │   │       │   ├── NavalButton.java
    │   │       │   ├── NavigableFrame.java
    │   │       │   └── PlacementPanel.java
    │   │       └── util/
    │   │           └── ThemeConstants.java
    │   └── resources/
    │       └── assets/
    │           └── naval_emblem.png
    └── test/
        └── java/
            └── com/battleship/
                ├── BoardTest.java
                ├── GameTest.java
                └── StrategyTest.java
```

---

## 8. Game Rules

1. Each player commands 5 ships on a 10×10 grid:
   - **Carrier** (5 cells)
   - **Battleship** (4 cells)
   - **Cruiser** (3 cells)
   - **Submarine** (3 cells)
   - **Destroyer** (2 cells)
2. Ships must stay fully inside the 10×10 grid and cannot overlap.
3. Players take turns firing at single coordinates; firing twice at the same coordinate is blocked.
4. A ship sinks once all of its occupied coordinates are hit.
5. The first commander to sink all 5 opposing ships wins.

---

## 9. Prerequisites

- **Java Development Kit (JDK)**: 17 or higher (`java -version`)
- **Apache Maven**: 3.8+ (`mvn -version`)
- Desktop display environment (X11/Wayland/macOS/Windows) to render the Swing GUI.

---

## 10. Installation Instructions

```bash
git clone https://github.com/<your-username>/battleship-deep-strike.git
cd battleship-deep-strike
mvn clean compile
```

---

## 11. How to Run the Application Using Maven

```bash
mvn compile exec:java
```

Or build an executable JAR and launch it directly:

```bash
mvn package
java -jar target/battleship-deep-strike-1.0.0.jar
```

---

## 12. How to Run Tests

```bash
mvn test
```

---

## 13. Gameplay Instructions

1. Launch the application and choose **Easy**, **Medium**, or **Hard** AI difficulty on the Home screen.
2. Click **PLAY** to enter the **Fleet Deployment** screen.
3. Select a vessel from the right sidebar, toggle **Horizontal / Vertical** (or right-click the grid), and click a grid cell to place it. Alternatively, click **RANDOM PLACE**.
4. Once all 5 ships are green/placed, click **START BATTLE**.
5. Click sectors on **ENEMY WATERS** (right grid) to fire. Track confirmed hits (red), misses (light blue), and remaining vessels below the grids.
6. Upon victory or defeat, review your final score and statistics on the **Game Over** screen.

---

## 14. Future Enhancements

- Two-player local network multiplayer via Java Sockets (`ServerSocket` / `Socket`).
- Custom sound effects using `javax.sound.sampled`.
- Persistent high-score leaderboard serialized to local storage.
- Salvo mode (one shot per surviving ship).

---

## 15. Contributors

- **Your Name** — Architecture, OOP Domain Model, AI Strategies, Swing UI & JUnit 5 Test Suite
