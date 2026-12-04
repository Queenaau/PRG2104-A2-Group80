# Design Document — PRG2104 Assignment 2 (Group 80)

Date: 2026-12-04

## 1. Domain, Group Parameters & Distinction Challenge
- **Dataset**: Dataset #3 — *Crop Production Statistics — India* (`data/dataset.csv`, 15,000-row sample of `APY.csv`).
- **Group Number**: `G = 80`
  - **Q1 Top-N (`N`)**: `3 + (80 mod 5) = 3` (Top 3 `Crop` by `sum` of `Production`)
  - **Q2 Aggregate (`AGG`)**: `80 mod 3 = 2` -> percentage share of the grand total (`State` by `Production`)
  - **Q3 Percentile (`P`)**: `20 + 5 * (80 mod 4) = 20` -> top 20% `District` by mean `Production`, filtered where mean `Area < mean(Area over all entities)`
  - **Q4 Twist**: `80 mod 4 = 0` -> `change` (`Crop_Year`-over-`Crop_Year` percentage change in total `Production`)
- **Distinction Challenge**: **D1 — Composable Query API** (`Query[-A, +B]` with `map`, `filter`, and `andThen`).

## 2. Layered Package Architecture (One-Way Dependencies)
```
a2.Main (wiring only — zero domain/formatting logic)
  ├──> a2.io       (CsvParser, CsvLoader, SubmissionSchema) ──> a2.model
  ├──> a2.analysis (Analysis[+R], Query[-A, +B], CollectionHelpers, Q1..Q4) ──> a2.model
  └──> a2.report   (ReportFormatter) ──> a2.model
```
- `a2.model`: Pure immutable data models (`CropRecord`, `DataQualityReport`, `AnalysisOutput` ADT) and `ParseError` / `LoadError` ADTs. Imports no other `a2.*` package.
- `a2.io`: RFC 4180 CSV character-level parser (handles quoted commas, doubled quotes `""`, quoted newlines, blank-line skipping), `scala.util.Using(Source.fromFile(...))` resource safety, and `Either`-based validation returning `(Seq[CropRecord], DataQualityReport)`. Imports only `a2.model`.
- `a2.analysis`: Defines covariant `trait Analysis[+R]` (`name: String`, `run(rows: Seq[CropRecord]): R`), parametric `CollectionHelpers` (shared across multiple analyses), `Query[-A, +B]` for D1, and Q1–Q4 implementations. Imports **only** `a2.model` (never `a2.io` or `a2.report`).
- `a2.report`: Exhaustively matches `AnalysisOutput` and `DataQualityReport` to render the five fixed stdout sections (`== DATA QUALITY ==`, `== Q1 ==`, `== Q2 ==`, `== Q3 ==`, `== Q4 ==`) with `Locale.ROOT` 2-dp formatting. Imports only `a2.model`.

## 3. Core Traits & Error ADT
- **`ParseError` (sealed trait in `a2.model`)**:
  - `WrongColumnCount(recordNumber, expected, actual)`
  - `MissingField(recordNumber, columnName)`
  - `BadNumber(recordNumber, columnName, rawValue)`
  - `DuplicateRecord(recordNumber)`
  - `MalformedCsv(recordNumber, detail)`
- **Subtype Polymorphism (`Analysis[+R]`)**:
  All Q1–Q4 classes extend `Analysis[AnalysisOutput]` (via covariance `+R`), allowing `Main` to store them in one `List[Analysis[AnalysisOutput]]` and execute them uniformly. Adding a fifth analysis requires one new class in `a2.analysis` and one entry in `Main`'s list.
- **D1 Contravariant/Covariant Query (`Query[-A, +B]`)**:
  Contravariant in input `A` (a query accepting a supertype can process a subtype), covariant in output `B` (a query producing a subtype satisfies a caller expecting a supertype), mirroring `Function1[-A, +B]`.
