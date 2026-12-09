# ReChor — Swiss public-transport journey planner

[![CI](https://github.com/rublell/ReCHor/actions/workflows/ci.yml/badge.svg)](https://github.com/rublell/ReCHor/actions/workflows/ci.yml)
![Java 21](https://img.shields.io/badge/Java-21-orange)
![JavaFX](https://img.shields.io/badge/UI-JavaFX-blue)

A desktop journey planner for the whole Swiss public-transport network. Instead of a single "fastest" route, ReChor computes every **Pareto-optimal journey** between two stops (later departure, earlier arrival, fewer changes) over a real weekly CFF timetable, and lets you inspect each one.

Team project (2 students) for EPFL's CS-108 *Practice of object-oriented programming*, co-developed with Valentin Walendy.

![ReChor: journeys from EPFL to Gruyères](docs/screenshot.png)

## How it works

- **Routing: profile Connection Scan Algorithm (CSA).** Connections are scanned once, by decreasing departure time. For every trip and every station the router maintains a Pareto front of (departure, arrival, changes) and discards dominated options, so one pass yields the optimal journeys from *every* station to the destination ([`Router`](src/rechor/journey/Router.java), [`ParetoFront`](src/rechor/journey/ParetoFront.java)).
- **Bit-packed criteria.** Each tuple fits in one `long` (12-bit times, 7-bit change count, 32-bit payload) so fronts are plain `long[]` with cheap dominance tests ([`PackedCriteria`](src/rechor/journey/PackedCriteria.java)).
- **Memory-mapped timetable.** About 2.7 million connections per weekday (~270 MB per week) are read straight from binary files through `java.nio` mapped buffers, with a declarative field layout ([`Structure`](src/rechor/timetable/mapped/Structure.java), [`FileTimeTable`](src/rechor/timetable/mapped/FileTimeTable.java)) and a per-day cache ([`CachedTimeTable`](src/rechor/timetable/CachedTimeTable.java)).
- **Journey extraction.** Complete journeys (legs, intermediate stops, walking transfers) are rebuilt from the fronts ([`JourneyExtractor`](src/rechor/journey/JourneyExtractor.java)).
- **Exports.** Any journey can be exported to **iCalendar** (`.ics`) or opened on a map as **GeoJSON**.
- **JavaFX UI.** Stop search with accent- and case-aware autocompletion, journey list, and a detailed view of each leg.

Routing to a destination from every station of the network for one day takes about 2 s on a laptop.

## Run it

Requirements: JDK 21+ and Maven.

```bash
git clone https://github.com/rublell/ReCHor.git
cd ReCHor
./scripts/fetch-timetable.sh   # downloads the timetable for the week of 5 May 2025 (~270 MB)
mvn javafx:run
```

Pick a date between 5 and 11 May 2025 (the week covered by the timetable).

## Tests

```bash
mvn test
```

183 JUnit 5 tests: unit tests for the bit-packing utilities, binary buffers, Pareto fronts, stop search and iCal/GeoJSON export, plus an end-to-end test that routes on the real timetable and checks that every returned journey connects the right stations, that the list is sorted and that no journey dominates another. The end-to-end test is skipped if the timetable has not been downloaded. CI runs the whole suite, timetable included, on every push.

## Project structure

```text
src/rechor/
├── journey/          # Router (CSA), Pareto fronts, journey extraction, iCal/GeoJSON export
├── timetable/        # Timetable interfaces and per-day cache
│   └── mapped/       # Binary, memory-mapped timetable implementation
├── gui/              # JavaFX application (Main, QueryUI, SummaryUI, DetailUI, StopField)
└── *.java            # Bit-packing utilities, iCal builder, stop index, JSON
test/rechor/          # JUnit 5 tests
scripts/              # Timetable download
```

## Data

Timetable data derived from the Swiss open transport data platform ([opentransportdata.swiss](https://opentransportdata.swiss)), published as a [release asset](https://github.com/rublell/ReCHor/releases/tag/timetable-2025-05-05) rather than in the Git history.
