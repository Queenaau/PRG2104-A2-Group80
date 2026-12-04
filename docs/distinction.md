# Distinction Challenge D1 — Composable `Query[-A, +B]` API

We implemented a composable query abstraction `trait Query[-A, +B]` in `src/main/scala/a2/analysis/Query.scala` with `run(input: Seq[A]): Seq[B]`, `map`, `filter`, and `andThen`, and re-expressed Q1–Q3 as pipelines of reusable query stages.

Each variance annotation enforces sound substitutability:
1. **Contravariant input (`-A`)**: A `Query[CropRecord, B]` can be supplied wherever a `Query[SubCropRecord, B]` is required, or more generally a `Query[Any, B]` can replace a `Query[CropRecord, B]`. Without `-A`, `val q: Query[CropRecord, Double] = (anyQuery: Query[AnyRef, Double])` fails to compile due to invariance.
2. **Covariant output (`+B`)**: A `Query[CropRecord, AnalysisOutput.Q1TopN]` satisfies `Query[CropRecord, AnalysisOutput]` so heterogeneous queries share one typed collection and compose via `andThen[C](next: Query[B, C])`. Without `+B`, widening `Query[CropRecord, Q1TopN]` to `Query[CropRecord, AnalysisOutput]` fails compilation.

**Trade-off**: Lifting `Query` to `Seq[A] => Seq[B]` supports aggregations like grouping and sorting (`Q1–Q3`), unlike single-element `A => B` transducers, at the cost of materialising intermediate `Seq` collections at each `andThen` stage rather than fusing lazily in one pass.

**Run command**: `sbt "runMain a2.analysis.D1QueryRunner"` *(Coder to add `D1QueryRunner` or verify command)*.
