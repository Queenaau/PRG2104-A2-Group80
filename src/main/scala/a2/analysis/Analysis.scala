package a2.analysis

import a2.model.CropRecord

/** Polymorphic interface for all analytical questions (Q1–Q4 and future extensions).
  *
  * Covariant in output type `R` so heterogeneous analysis implementations (e.g.,
  * `Analysis[AnalysisOutput.Q1TopN]`, `Analysis[AnalysisOutput.Q2GroupShare]`) can be
  * stored in a single `Seq[Analysis[AnalysisOutput]]` and executed uniformly in `Main`.
  *
  * @tparam R Structured result type produced by this analysis.
  */
trait Analysis[+R]:
  /** Human-readable identifier for this analysis. */
  def name: String

  /** Executes the analysis over validated, accepted `CropRecord` rows.
    *
    * @param rows Accepted records in load order.
    * @return Structured result of type `R`.
    */
  def run(rows: Seq[CropRecord]): R
