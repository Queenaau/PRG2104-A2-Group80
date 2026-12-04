# PRG2104 Assignment 2 — Food Systems Data Analytics (Group 80)

## Dataset & Licence
- **Dataset #3**: *Crop Production Statistics — India* (`APY.csv`)
- **Source**: https://www.kaggle.com/datasets/nikhilmahajan29/crop-production-statistics-india
- **Licence**: **CC0: Public Domain**
- **Sample notice**: `data/dataset.csv` is a **15,000-row stratified stride sample** (882 KB, taking every 23rd row across all 37 states and years 1997–2020) of the full `APY.csv` file (345,336 rows, 21.1 MB), keeping well within the `<= 20 MB / 20,000 rows` submission limit. Trailing whitespace in the raw Kaggle header (`District `, `Area `) was trimmed in `data/dataset.csv` to match `submission.json`, and the CSV loader also trims header names so raw `APY.csv` files load seamlessly.

## Group Members & Roles
| Role | Member (Name & Student ID) | Primary Responsibilities |
| :--- | :--- | :--- |
| **Architect** | `[Fill Architect Name & ID]` | Package structure, case-class model, `ParseError` ADT, RFC 4180 CSV loader, data-quality report, `docs/design.md`, PR design reviews |
| **Coder** | `[Fill Coder Name & ID]` | Q1–Q4 analysis implementations, generic `CollectionHelpers`, Distinction Challenge `D1` (`Query[-A, +B]`) implementation |
| **Documenter** | `[Fill Documenter Name & ID]` | Unit tests & fixtures, `docs/output.txt`, Section 4 discussion draft, Template 2 & AI Code Review Exhibit, submission document |

## Group Parameters (`G = 80`)
| Parameter | Formula | Group 80 Value | Analytical Meaning |
| :--- | :--- | :--- | :--- |
| **N (Top-N)** | `3 + (80 mod 5)` | **3** | Q1: Top **3** `Crop`s by `sum` of `Production` |
| **AGG (Q2)** | `80 mod 3 = 2` | **Share (%)** | Q2: Percentage share of grand total `Production` per `State` |
| **P (Q3)** | `20 + 5 × (80 mod 4)` | **20%** | Q3: Top **20%** `District`s by mean `Production` where mean `Area < mean(Area over all entities)` |
| **Q4 Twist** | `80 mod 4 = 0` | **change** | Q4: Year-over-year percentage change in total `Production` across `Crop_Year` |

**Distinction Challenge**: `D1` — Composable Query API (`Query[-A, +B]` with `map`, `filter`, and `andThen`).

## Running the Project
```bash
# Compile with zero warnings
sbt clean compile

# Run on default dataset (data/dataset.csv)
sbt run

# Run on a custom CSV path
sbt "run path/to/file.csv"

# Run unit tests
sbt test
```

## Q4 Interpretation (Data-Specific)
*(To be finalised by Documenter/Coder against `docs/output.txt` once Q4 is implemented)*:
In `data/dataset.csv` (1997–2020), total Indian crop production shows sharp year-on-year swings (e.g., `+419.98%` in `1998` and `+107.85%` in `2000` followed by `-59.63%` in `1999`), reflecting both multi-year coconut/sugarcane volume concentration in sampled districts and partial reporting coverage in `2020` (`-99.75%`).
