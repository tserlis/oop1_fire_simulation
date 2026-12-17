# Fire Spread Simulation

A Java command-line application that simulates a wildfire spreading across a grid of terrain. The user sets the grid size, the weather and the terrain mix, chooses where fires start, and watches the fire spread in 10-minute ticks. Each terrain type burns differently, and the weather (temperature, humidity, rainfall, wind speed and wind direction) changes how likely the fire is to spread.

Project for Object Oriented Programming 1 (MSc, TUS).
Author: Thomas Sean Erlis 

## Requirements

- **JDK 27.** The project uses a Java 27 preview feature: primitive type patterns in `switch` (JEP 532), in `Weather.getWindLabel()`.
- **Preview features must be enabled**, both when compiling and when running (`--enable-preview`).

## Running the application

### In IntelliJ IDEA

1. Open the `fire_simulation` folder as a project.
2. Go to **File → Project Structure → Project** and set:
   - **SDK:** JDK 27
   - **Language level:** 27 (Preview)
3. Run `ie.tus.firesim.simulation.Simulation`.

IntelliJ adds `--enable-preview` automatically once the language level is set to Preview.

### From the command line

From the `fire_simulation` folder:

```
javac --release 27 --enable-preview -d out src/ie/tus/firesim/simulation/*.java src/ie/tus/firesim/simulation/terrain/*.java
java --enable-preview -cp out ie.tus.firesim.simulation.Simulation
```

## Using the application

All input is typed into the terminal. Invalid input is rejected with a message and asked for again.

| Prompt | Input | Default (blank) |
|---|---|---|
| Grid size | A whole number greater than 0 (the grid is square) | 10 |
| Temperature | Degrees Celsius | 20 |
| Humidity | Percentage, 0–100 | 80 |
| Wind speed | km/h, 0 or more | 25 |
| Wind direction | The direction the wind is blowing **towards**: N, NE, E, SE, S, SW, W, NW | none |
| Rainfall | mm, 0 or more | 10 |
| Terrain types | Letter codes separated by spaces, e.g. `F F G U W`. Repeat a code to make that terrain more common. At least one flammable type is required. | none |
| Ignition point | Row and column separated by a space, e.g. `3 4`. Must be on the grid and on a flammable cell. | none |
| Add another point? | `Y` or `N` | none |

Terrain codes: `F` Forest, `G` Grassland, `U` Urban, `W` Water.

While the simulation is running:

- **Enter** advances one tick (10 minutes of simulated time)
- **a** starts auto-play (one tick every 1.5 seconds)
- **q** quits early

A summary is shown at the end: how long the fire burned, how many cells burned up, and how many stayed safe.

### Map legend

| Symbol | Meaning |
|---|---|
| `T` | Forest |
| `,` | Grassland |
| `#` | Urban |
| `~` | Water |
| `.` | Ash |
| `*` | Burning |

## Project structure

```
src/ie/tus/firesim/simulation/
├── Simulation.java            Main class: user input and the main loop
├── Grid.java                  The map (2D array of Cells) and fire spread logic
├── Cell.java                  One grid square: its terrain and fire state
├── Weather.java               Immutable weather conditions
├── WindDir.java               Wind direction enum
├── TerrainTypes.java          Maps user codes to terrain types
├── GridPosition.java          Record holding a row and column
├── InvalidIgnitionPoint.java  Custom checked exception
└── terrain/
    ├── Terrain.java           Sealed abstract base class
    ├── Flammable.java         Sealed interface for terrain that can burn
    ├── Forest.java, Grassland.java, Urban.java   (flammable)
    └── Water.java, Ash.java                      (non-flammable)
```

## Code labels

Each user story and each feature from the brief is labelled in the code with a comment in this form:

```
// [F4][T8] Basic: exceptions (checked) - detail
```

`F1`–`F8` are the functional user stories and `T1`–`T10` the technical user stories, as listed in the report. Search the project for an ID (for example `[T10]`) to find where that story is implemented.