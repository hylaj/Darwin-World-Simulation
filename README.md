# Darwin World – Evolution Simulator

This project was created for the **Object-Oriented Programming** course, completed in pairs (pair programming). The assignment specification can be found [here](https://github.com/Soamid/obiektowe-lab/tree/master/proj).

Darwin World is a Java-based evolutionary ecosystem simulation where you don't play the game - you watch life evolve.

The simulation takes place on a globe-like map consisting of vast steppes and a nutrient-rich jungle. Animals roam this world, consuming grass to gain energy. Because every action costs energy, an animal will starve to death if it fails to find enough food. Animals that consume enough energy can reproduce, passing on a mix of their behavioral genes to their offspring, complete with random mutations. Over time, you can observe the population adapting its movement patterns to survive in its environment.

**Special Feature: The FOMO Variant**

This project implements a unique FOMO (Fear Of Missing Out) behavioral variant. If an animal detects a large cluster of other animals nearby, it will abandon its normal survival strategy. Ignoring food and reproduction, it will desperately rush into the center of the crowd. This herd mentality often leads to tragic mass starvation events in tightly packed groups, even when there is plenty of food growing nearby.

https://github.com/user-attachments/assets/0d02c6b4-4458-4b86-9831-3d19ced8b840


## Tech Stack

- **Java 25** (managed via the Gradle toolchain)
- **JavaFX 21** — GUI, including `javafx.controls`, `javafx.fxml`, `javafx.graphics`, `javafx.media`, `javafx.swing`, `javafx.web`
- **FXML** — view layout (`simulation.fxml`, `menu.fxml`)
- **Gradle** (with wrapper) — build tool
- **JUnit 5** — unit testing

## Features

The application allows you to:
- **Configure the simulation** — set map dimensions, starting energy, movement costs, reproduction rules, and more.
- **Visualize the ecosystem** — real-time animation of animal movement and grass growth (JavaFX).
- **View live statistics** — track the number of animals, average energy, lifespan, and dominant genotypes.
- **Export data** — automatically save statistics to CSV files.
- **Choose simulation variants** — supports different simulation variants (e.g. standard, FOMO).
- **Save/load configuration** — save setting presets to files and load them again later.

## Architecture and Design Patterns

Below is a list of the design patterns used in the project and where they are applied.

### 1. Strategy
Used to allow algorithms to be swapped easily without modifying the domain classes.
- **Animal movement:** `IMoveStrategy` interface.
  - `BasicMoveStrategy` – standard gene-based movement.
  - `FomoMoveStrategy` – movement towards the crowd (FOMO variant).
  - *Where:* the `Animal` class holds an `IMoveStrategy` field.
- **Grass growth:** `IGrassGrowthStrategy` interface.
  - `JungleGrassStrategy` – favors growth near the equator (jungle).
  - *Where:* the `DarwinMap` class delegates grass growth to the strategy.
- **Mutations:** `IMutationStrategy` interface.
  - `RandomMutationStrategy` – random gene changes during reproduction.
  - *Where:* the `Genotype` class uses the strategy when creating a new genotype.
- **Map topology:** `IMapTopology` interface.
  - `GlobeTopology` – implements the map as a "globe" (wraps left/right edges).
  - *Where:* the `DarwinMap` class uses the topology to validate movement.

### 2. Decorator
Used to dynamically add new behavior to an existing object without changing its structure.
- **FOMO variant:** the `FomoMoveStrategy` class is a decorator. It "wraps" another movement strategy (e.g. `BasicMoveStrategy`). If the FOMO condition is met, it takes over control; otherwise it delegates movement to the wrapped strategy.
- *Where:* `FomoMoveStrategy.java` (field `private final IMoveStrategy wrappedStrategy`).

### 3. Observer
Used to decouple the simulation logic from the presentation and data-export layers. The simulation engine doesn't know who is "watching" it.
- **Updating the view and statistics:** `IMapObserver` interface.
  - `SimulationPresenter` – refreshes the map and charts in the GUI.
  - `CsvStatisticsWriter` – writes statistics to a CSV file.
- *Where:* the `DarwinMap` class holds a list of observers and notifies them via the `mapChanged()` method.

### 4. Builder
Used to construct a complex configuration object that has many parameters and requires consistency validation.
- **Configuration:** the `SimulationConfig.Builder` class. It allows for readable configuration creation (e.g. `.width(100).height(100)...`) and validates correctness (e.g. that the reproduction cost isn't higher than the starting energy).
- *Where:* the `SimulationConfig` class (static method `builder()`).

### 5. Data Transfer Object (DTO) / Record
Java records are used to store immutable data.
- **Data:** `Grass` (grass position), `SimulationConfig` (parameters).
- *Purpose:* improves readability and guarantees data immutability.

### 6. Model-View-Presenter (MVP)
The application is split into layers:
- **Model:** business logic (`darwin.model`, `darwin.world` — e.g. `Animal`, `DarwinMap`, `SimulationEngine`).
- **View:** FXML files (`simulation.fxml`, `menu.fxml`) defining the UI layout.
- **Presenter:** JavaFX controllers (`SimulationPresenter`, `StartMenuPresenter`) connecting the model with the view.

## Unit Tests

* **Genetics and reproduction (`AnimalTest`, `GenotypeTest`):**
  - Verify that genes are inherited proportionally to the parents' energy.
  - Check that the genotype is split correctly (stronger/weaker side).
  - Verify the life cycle and energy balance.

* **Conflict resolution (`ConflictResolverTest`):**
  - Ensure that in a fight over resources, the winning animal is determined by the hierarchy: **Energy > Age > Number of children > Random**.

* **Map topology (`GlobeTopologyTest`):**
  - Test the logical "wrapping" of the map at the left and right edges (X axis).
  - Verify that movement is blocked at the poles (Y axis).

* **Geometry and vectors (`Vector2dTest`, `MapDirectionTest`):**
  - Correctness of 2D vector operations (addition, `precedes` relation, conversion to unit vectors).
  - Test direction rotation and its inversion.

* **Ecosystem and statistics (`JungleGrassStrategyTest`, `MapStatisticsCalculatorTest`):**
  - Statistical verification of the Pareto principle (whether ~80% of grass actually grows in the jungle).
  - Correctness of average value calculations (energy, lifespan) for the population.

* **Configuration validation (`SimulationConfigTest`):**
  - Check that the `Builder` correctly rejects invalid data (e.g. negative dimensions, reproduction cost higher than starting energy).

## How to Run

**Requirements:** Java 17+ and Gradle (the project also includes the Gradle wrapper, so a local Gradle installation isn't required).

1. Clone the repository:
   ```bash
   git clone https://github.com/hylaj/Darwin-World-Simulation.git
   cd Darwin-World-Simulation/app
   ```
2. Run the application using the Gradle wrapper:
   ```bash
   ./gradlew run
   ```
   *(on Windows, use `gradlew.bat run`)*

   Alternatively, open the project in your IDE and run the `darwin.Main` class directly.

3. To run the unit tests:
   ```bash
   ./gradlew test
   ```


   ## Authors
   Jolanta Hyla,
   Gabriela Orłowska
