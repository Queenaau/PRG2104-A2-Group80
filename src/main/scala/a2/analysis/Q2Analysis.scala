package a2.analysis

import a2.model.{AnalysisOutput, CropRecord}
import scala.annotation.unused

/** Q2 Analysis for Group 80 (`80 mod 3 = 2` -> percentage share of grand total):
  * Groups accepted rows by `State`, computes `stateSum / grandTotal * 100.0`,
  * and sorts by `State` key ascending.
  */
object Q2Analysis extends Analysis[AnalysisOutput.Q2GroupShare]:
  override val name: String = "Q2 Production Share (%) by State"

  override def run(@unused rows: Seq[CropRecord]): AnalysisOutput.Q2GroupShare =
    // TODO (Coder): sum production by state via CollectionHelpers.groupSumBy,
    // compute percentage share of grandTotal (handle grandTotal == 0.0 safely), sort by state ascending.
    AnalysisOutput.Q2GroupShare(Nil)
