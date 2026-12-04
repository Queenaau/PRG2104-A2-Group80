package a2.analysis

import a2.model.{AnalysisOutput, CropRecord}
import scala.annotation.unused

/** Q4 Analysis for Group 80 (`80 mod 4 = 0` -> `change`):
  * Sums `Production` per `Crop_Year` (periods sorted as text ascending), and for every
  * period after the first computes `(this - previous) / previous * 100.0` (`None` if `previous == 0.0`).
  */
object Q4Analysis extends Analysis[AnalysisOutput.Q4PeriodChanges]:
  override val name: String = "Q4 Period-over-Period Production Change (%)"

  override def run(@unused rows: Seq[CropRecord]): AnalysisOutput.Q4PeriodChanges =
    // TODO (Coder): sum production by cropYear via CollectionHelpers.groupSumBy,
    // sort periods as text ascending, compute sliding pairs with zip(tail).
    AnalysisOutput.Q4PeriodChanges(Nil)
