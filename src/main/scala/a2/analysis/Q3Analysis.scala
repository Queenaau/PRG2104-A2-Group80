package a2.analysis

import a2.model.{AnalysisOutput, CropRecord}
import scala.annotation.unused

/** Q3 Analysis for Group 80 (`P = 20 + 5 * (80 mod 4) = 20%`, `op = <`, `threshold = "mean"`):
  * Per `District`, computes `a1 = mean(Production)` and `a2 = mean(Area)`, takes the top
  * `k = ceil(0.20 * numDistricts)` sorted by `a1` descending (2-dp ties by name ascending),
  * then retains those with `a2 < mean(a2 over ALL districts)`.
  */
object Q3Analysis extends Analysis[AnalysisOutput.Q3TwoConditions]:
  /** Group 80 percentile parameter (`P = 20`). */
  val TopPercent: Double = 20.0

  override val name: String = "Q3 Top 20% Districts by Mean Production Below Mean Area"

  override def run(@unused rows: Seq[CropRecord]): AnalysisOutput.Q3TwoConditions =
    // TODO (Coder): group by district, compute (a1, a2) per district, compute overallMeanA2
    // across ALL distinct districts (not rows), take top k = math.ceil(0.20 * n).toInt via topN,
    // then filter(_.attr2Mean < overallMeanA2) preserving order.
    AnalysisOutput.Q3TwoConditions(Nil)
