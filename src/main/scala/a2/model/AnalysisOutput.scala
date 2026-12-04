package a2.model

/** One ranked row produced by Q1 Top-N analysis.
  *
  * @param rank  1-based rank position.
  * @param name  Entity name (e.g., crop name).
  * @param value Aggregated metric value.
  */
final case class RankedMetric(rank: Int, name: String, value: Double)

/** One group aggregate entry produced by Q2 analysis.
  *
  * @param group Key name (e.g., state name).
  * @param value Computed aggregate (percentage share for Group 80).
  */
final case class GroupShare(group: String, value: Double)

/** One filtered two-attribute entity entry produced by Q3 analysis.
  *
  * @param name      Entity name (e.g., district name).
  * @param attr1Mean Mean of the first attribute (`Production`).
  * @param attr2Mean Mean of the second attribute (`Area`).
  */
final case class TwoAttrEntity(name: String, attr1Mean: Double, attr2Mean: Double)

/** One period-over-period change entry produced by Q4 (`change`) analysis.
  *
  * @param period        Period label (e.g., `Crop_Year`).
  * @param changePercent Percentage change from the prior period, or `None` if prior sum was zero.
  */
final case class PeriodChange(period: String, changePercent: Option[Double])

/** Sealed ADT representing structured outputs returned by `Analysis` implementations.
  *
  * Keeping structured values in `a2.model` ensures `a2.analysis` remains independent
  * of `a2.report` formatting logic.
  */
sealed trait AnalysisOutput:
  /** Exact section header printed by the report formatter (e.g., `"== Q1 =="`). */
  def sectionHeader: String

/** Concrete `AnalysisOutput` variants for Q1–Q4 and future custom extensions. */
object AnalysisOutput:
  /** Output for Q1 Top-N ranking. */
  final case class Q1TopN(entries: Seq[RankedMetric]) extends AnalysisOutput:
    override val sectionHeader: String = "== Q1 =="

  /** Output for Q2 group aggregate. */
  final case class Q2GroupShare(entries: Seq[GroupShare]) extends AnalysisOutput:
    override val sectionHeader: String = "== Q2 =="

  /** Output for Q3 two-condition percentile filter. */
  final case class Q3TwoConditions(entries: Seq[TwoAttrEntity]) extends AnalysisOutput:
    override val sectionHeader: String = "== Q3 =="

  /** Output for Q4 period-over-period change. */
  final case class Q4PeriodChanges(entries: Seq[PeriodChange]) extends AnalysisOutput:
    override val sectionHeader: String = "== Q4 =="

  /** Generic tabular output allowing a 5th analysis to be added without changing `ReportFormatter`. */
  // ai-assisted: #1
  final case class CustomTabular(sectionHeader: String, rows: Seq[Seq[String]]) extends AnalysisOutput
