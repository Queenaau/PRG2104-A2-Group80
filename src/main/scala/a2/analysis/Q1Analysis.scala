package a2.analysis

import a2.model.{AnalysisOutput, CropRecord}
import scala.annotation.unused

/** Q1 Analysis for Group 80 (`N = 3 + (80 mod 5) = 3`):
  * Top 3 `Crop`s ranked by sum of `Production` descending.
  *
  * Ties at 2 decimal places must be broken by `Crop` name ascending.
  */
object Q1Analysis extends Analysis[AnalysisOutput.Q1TopN]:
  /** Group 80 Top-N parameter (`N = 3`). */
  val TopN: Int = 3

  override val name: String = "Q1 Top-3 Crops by Total Production"

  override def run(@unused rows: Seq[CropRecord]): AnalysisOutput.Q1TopN =
    // TODO (Coder): group by crop, sum production via CollectionHelpers.groupSumBy,
    // sort by (-round2Dp(value), cropName), take TopN = 3, assign 1-based ranks.
    AnalysisOutput.Q1TopN(Nil)
