# ReChor — Swiss Public Transport Route Planner

A desktop journey planner for the Swiss public transport network. Instead of returning a single "fastest" route, ReChor computes the full set of **Pareto-optimal journeys** between two stops — trading off arrival time against number of transfers — and lets you compare and inspect them in a JavaFX interface.

## Highlights

- **Multi-criteria routing** — a profile-based Connection Scan Algorithm (CSA) builds, for every stop, a Pareto front of (departure time, arrival time, transfers) and discards dominated journeys.
- **Compact, memory-efficient timetable** — connections, trips, routes and stations are read from binary files through memory-mapped buffers, with criteria bit-packed into 64-bit integers (`PackedCriteria`, `PackedRange`, `Bits32_24_8`) and a caching layer (`CachedTimeTable`).
- **Journey extraction** — rebuilds complete journeys (legs, intermediate stops, walking transfers) from the Pareto fronts.
- **Exports** — any journey can be exported to **iCalendar** (`.ics`) or **GeoJSON** for map display.
- **JavaFX GUI** — stop search with autocompletion, journey list, and a detailed view of each leg (times, platforms, vehicles).
- **Unit tests** with JUnit 5 for the data structures, timetable buffers, iCal/GeoJSON converters and the router.

## Tech stack

Java 17+ · JavaFX · JUnit 5 · memory-mapped I/O (`java.nio`)

## Project structure

```text
src/rechor/
├── journey/           # Router (CSA), Pareto fronts, journey extraction, iCal/GeoJSON export
├── timetable/         # Timetable interfaces + caching layer
│   └── mapped/        # Binary, memory-mapped timetable implementation
├── gui/               # JavaFX application (Main, QueryUI, SummaryUI, DetailUI, StopField)
└── *.java             # Bit-packing utilities, iCal builder, stop index, preconditions
test/rechor/           # JUnit 5 tests
timetables/            # Weekly timetable snapshots (binary format)
```

## How to run

Requirements: JDK 17+ and JavaFX.

```bash
git clone https://github.com/rublell/ReCHor.git
cd ReCHor
```

Open the project in IntelliJ IDEA (add JavaFX as a library), then run `rechor.gui.Main`. The application loads the timetable from `timetables/timetable-05-05`.

## Credits

Co-developed with Valentin Walendy. Timetable data derived from Swiss open transport data.
