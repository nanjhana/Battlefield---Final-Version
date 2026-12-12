# BATTLESHIP: DEEP STRIKE
**Java 17 • Swing • Java Sockets • Maven • JUnit 5 • OOP**

---

## 1. Project Description
**BATTLESHIP: DEEP STRIKE** is a desktop naval strategy game built entirely in **Java 17** using **Java Swing** for the graphical user interface, **Java Sockets** (`ServerSocket` / `Socket`) for 2-player LAN/IP multiplayer, **Maven** for dependency and build management, and **JUnit 5** for automated unit testing. Players deploy a five-vessel fleet on a 10×10 grid and battle either a solo tactical opponent across three difficulty tiers (Easy, Medium, and Hard) or another player over a local network.

---

## 2. Game Overview
Commanders deploy a classic five-ship naval fleet across a 10×10 tactical sector grid (`A1`–`J10`). After positioning all five vessels either manually (with horizontal/vertical orientation, right-click rotation, and real-time placement preview) or automatically, combat proceeds in alternating turns—against the solo tactical engine or synchronously across two networked machines—until one fleet is completely destroyed.

---

## 3. Screenshots
*(Place actual captures from your local Swing session in `docs/screenshots/`.)*

| Home Screen (Radar Menu) | Ship Placement Screen |
| :---: | :---: |
| ![Home Screen](docs/screenshots/home.png) | ![Placement Screen](docs/screenshots/placement.png) |

| Naval Combat Screen | Game Over & Statistics |
| :---: | :---: |
| ![Game Screen](docs/screenshots/game.png) | ![Game Over Screen](docs/screenshots/gameover.png) |

---

## 4. Features
- **Four Complete Swing Screens:** Animated sonar Home screen with Solo and Host/Join Online controls, interactive Ship Placement screen, dual-grid Combat screen, and Game Over telemetry screen.
- **2-Player Network Multiplayer (Java Sockets):**
  - Host a match on **Port 5050** or join via Host IP address over LAN/Wi-Fi.
  - Synchronized fleet-readiness handshake (`FLEET_READY`), turn-locked firing (`FIRE` $\rightarrow$ `ATTACK_RESULT`), disconnect handling, and local fog-of-war shadow boards.
- **Manual & Automatic Fleet Deployment:** Live green/red cell hover preview, Horizontal/Vertical toggle (plus right-click rotation), click-to-reposition ships, Random Place, and Reset controls.
- **Three Solo Tactical Difficulty Modes:**
  - **Easy:** Random targeting over remaining open coordinates.
  - **Medium:** Hunt-and-target strategy exploring orthogonal cells after confirmed hits.
  - **Hard:** Dynamic probability density heatmap combined with checkerboard parity and axis-locked pursuit.
- **Strict Validation & Custom Exceptions:** Prevents out-of-bounds placement, overlapping ships, duplicate vessels, and repeated attacks on the same sector.
- **Full Combat Telemetry:** Real-time turn indicator, hit/miss counters, accuracy percentage, remaining ship status badges, and final score calculation.
- **Standalone Windows Executable:** Bundled into a self-contained `.exe` application image using JDK 17 `jpackage`.

---

## 5. Technologies Used
- **Language:** Java 17
- **GUI Framework:** Java Swing (`JFrame`, `JPanel`, `CardLayout`, `GridBagLayout`, `Graphics2D`, `javax.swing.Timer`)
- **Networking:** Java Sockets (`ServerSocket`, `Socket`, `ObjectInputStream`, `ObjectOutputStream`, `Serializable`)
- **Core Collections:** `ArrayList`, `EnumMap`, `EnumSet`, `HashSet`, `ArrayDeque`
- **Build & Packaging:** Apache Maven, JDK 17 `jpackage`
- **Unit Testing:** JUnit 5 (`org.junit.jupiter:junit-jupiter`)

---

## 6. OOPS Concepts Implemented

| Concept | Implementation in Project | Concrete Class Examples |
| :--- | :--- | :--- |
| **Encapsulation** | Private fields with controlled getters/setters and defensive unmodifiable collections protect board and ship integrity. | `Cell` (`state`, `ship`), `Ship` (`hitCoordinates`), `Board` (`grid[][]`, `fleet`) |
| **Inheritance** | Shared player state (`board`, `fleet`, `attackHistory`, `hits`, `misses`) is inherited from a common base class. | `Player` $\rightarrow$ `HumanPlayer`, `ComputerPlayer`, `NetworkPlayer` |
| **Abstraction** | `Player` defines abstract `Coordinate decideAttack(Board opponentBoard)` while hiding attack execution boilerplate in `executeAttack(Player)`. | `Player.java`, `Game.java` |
| **Polymorphism** | `Game` interacts with `Player` references (`humanPlayer`, `computerPlayer`) and dispatches dynamically to human, solo engine, or remote network behavior. | `HumanPlayer.decideAttack()`, `ComputerPlayer.decideAttack()`, `NetworkPlayer.decideAttack()` |
| **Interfaces & DTOs** | Strategy contracts decouple targeting and placement algorithms; `Serializable` DTOs standardize socket messages. | `AttackStrategy`, `ShipPlacementStrategy`, `NetworkMessage` |
| **Composition** | Strong ownership hierarchy models real-world domain relationships. | `Game` $\rightarrow$ two `Players`; `Player` $\rightarrow$ `Fleet` & `Board`; `Fleet` $\rightarrow$ `Ships`; `Board` $\rightarrow$ `Cell[][]` |
| **Exception Handling** | Custom checked exceptions enforce domain invariants cleanly without crashing the GUI. | `InvalidPlacementException`, `AlreadyAttackedException` |
| **Collections** | Efficient Java collections manage ships, hit tracking, and targeting queues. | `EnumMap<ShipType, Ship>`, `HashSet<Coordinate>`, `ArrayDeque<Coordinate>`, `ArrayList<Ship>` |

---

## 7. Project Architecture & Folder Structure
Game rules, networking, and state live strictly in `model`, `player`, `strategy`, `network`, `game`, and `exception`, decoupled from Swing components in `ui`.

```text
BATTLESHIP-DEEP-STRIKE/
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
    │   │       ├── network/
    │   │       │   ├── NetworkManager.java
    │   │       │   └── NetworkMessage.java
    │   │       ├── player/
    │   │       │   ├── ComputerPlayer.java
    │   │       │   ├── HumanPlayer.java
    │   │       │   ├── NetworkPlayer.java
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

* Each commander deploys **5 ships** on a **10×10 grid**:
* **Carrier** (5 cells)
* **Battleship** (4 cells)
* **Cruiser** (3 cells)
* **Submarine** (3 cells)
* **Destroyer** (2 cells)


* Ships must stay fully inside the 10×10 grid and cannot overlap.
* Players take turns firing at single coordinates; firing twice at the same coordinate is blocked.
* A ship sinks once all of its occupied coordinates are hit.
* The first commander to sink all 5 opposing ships wins.

---

## 9. Prerequisites

* **Java Development Kit (JDK):** 17 or higher (`java -version`)
* **Apache Maven:** 3.8+ (`mvn -version`)
* **Desktop Display Environment:** Windows / macOS / Linux (X11/Wayland) to render the Swing GUI.
* *(For Online Multiplayer)* Both machines connected to the same local network/hotspot with TCP **Port 5050** allowed through the firewall.

---

## 10. Installation Instructions

```bash
git clone [https://github.com/nanjhana/Battlefield---Final-Version.git](https://github.com/nanjhana/Battlefield---Final-Version.git)
cd Battlefield---Final-Version
mvn clean compile

```

---

## 11. How to Run the Application

### Using Maven

```bash
mvn clean compile exec:java

```

### Using Executable JAR

```bash
mvn clean package
java -jar target/battleship-deep-strike-1.0.0.jar

```

### Packaging as a Standalone Windows `.exe` (`jpackage`)

```powershell
mvn clean package
jpackage --type app-image --name "Battleship Deep Strike" --input target --main-jar battleship-deep-strike-1.0.0.jar --main-class com.battleship.Main --dest dist

```

Launch `dist\Battleship Deep Strike\Battleship Deep Strike.exe` directly without needing an IDE or Maven.

---

## 12. How to Run Tests

```bash
mvn test

```

---

## 13. Gameplay Instructions

### Solo Mode

1. Launch the application and choose **Easy**, **Medium**, or **Hard** difficulty on the Home screen.
2. Click **PLAY** to enter the Fleet Deployment screen.
3. Select a vessel from the right sidebar, toggle **Horizontal / Vertical** (or right-click the grid), and click a grid cell to place it—or click **RANDOM PLACE**.
4. Once all 5 ships are placed, click **START BATTLE**.
5. Click sectors on **ENEMY WATERS** (right grid) to fire. Track confirmed hits (red), misses (light blue), and remaining vessels below the grids.
6. Upon victory or defeat, review your final score and statistics on the Game Over screen.

### 2-Player Online Mode (LAN / IP)

1. **Player 1 (Host):** Click **HOST ONLINE** on the Home screen and share the displayed local IP address (Port `5050`).
2. **Player 2 (Guest):** Click **JOIN ONLINE**, enter the Host's IP address, and connect.
3. Both players deploy their 5 ships on the **Fleet Deployment** screen and click **START BATTLE**.
4. Once both fleets are locked in, the battle begins automatically (Host fires first) and alternates turns until one fleet is sunk.

---

## 14. Future Enhancements

* Custom naval sound effects using `javax.sound.sampled`.
* Persistent high-score leaderboard serialized to local storage.
* Salvo mode (one shot per surviving ship).
* In-game tactical chat over the existing socket connection.

---

## 15. Contributors

* **Angel Kumawat** — Core Domain Model (`model`), Board Mechanics & Fog-of-War Validation
* **Archita HS** — Game Engine (`game`), Player Polymorphism (`player`), Targeting Strategies (`strategy`) & Custom Exceptions
* **Anjhana N** — Java Sockets Networking (`network`), Asynchronous Threading & Turn Synchronization
* **Anusha Hiremath** — Swing UI (`ui`), Custom `Graphics2D` Rendering, JUnit 5 Tests & Windows `.exe` Packaging

