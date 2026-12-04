package a2.report

import a2.model.{AnalysisOutput, DataQualityReport, ParseError}
import java.util.Locale

/** Formats data-quality metrics and polymorphic `AnalysisOutput` values into
  * the exact five-section stdout layout required by the automated grader.
  */
object ReportFormatter:

  /** Fixed header for the data-quality report section. */
  val DataQualityHeader: String = "== DATA QUALITY =="

  /** Deterministic display order for per-category rejection counts. */
  private val ErrorCategoryOrder: Seq[String] = Seq(
    ParseError.CategoryWrongColumnCount,
    ParseError.CategoryMissingField,
    ParseError.CategoryBadNumber,
    ParseError.CategoryDuplicate,
    ParseError.CategoryMalformedCsv
  )

  /** Formats a numeric value to 2 decimal places using `Locale.ROOT` (dot decimal separator).
    *
    * @param value Number to format.
    * @return Formatted string with exactly 2 decimal digits.
    */
  def formatDecimal(value: Double): String =
    val normalized = if value == 0.0 then 0.0 else value
    String.format(Locale.ROOT, "%.2f", java.lang.Double.valueOf(normalized))

  /** Renders the `== DATA QUALITY ==` section starting with `read`, `accepted`, and `rejected`.
    *
    * @param report Data-quality statistics from `CsvLoader`.
    * @return Formatted section lines joined by newlines.
    */
  def formatDataQuality(report: DataQualityReport): String =
    val coreLines = Seq(
      DataQualityHeader,
      s"read|${report.readCount}",
      s"accepted|${report.acceptedCount}",
      s"rejected|${report.rejectedCount}"
    )
    val categoryLines = ErrorCategoryOrder.flatMap { cat =>
      report.errorCounts.get(cat).filter(_ > 0).map(count => s"$cat|$count")
    }
    (coreLines ++ categoryLines).mkString("\n")

  /** Renders a single `AnalysisOutput` section using exhaustive ADT pattern matching.
    *
    * @param output Structured result produced by an `Analysis` implementation.
    * @return Formatted section starting with its `== Qn ==` header.
    */
  def formatAnalysis(output: AnalysisOutput): String =
    val bodyLines: Seq[String] = output match
      case AnalysisOutput.Q1TopN(entries) =>
        entries.map(e => s"${e.rank}|${e.name}|${formatDecimal(e.value)}")
      case AnalysisOutput.Q2GroupShare(entries) =>
        entries.map(e => s"${e.group}|${formatDecimal(e.value)}")
      case AnalysisOutput.Q3TwoConditions(entries) =>
        entries.map(e => s"${e.name}|${formatDecimal(e.attr1Mean)}|${formatDecimal(e.attr2Mean)}")
      case AnalysisOutput.Q4PeriodChanges(entries) =>
        entries.map { e =>
          val formattedChange = e.changePercent.map(formatDecimal).getOrElse("n/a")
          s"${e.period}|$formattedChange"
        }
      case AnalysisOutput.CustomTabular(_, rows) =>
        rows.map(_.mkString("|"))

    (output.sectionHeader +: bodyLines).mkString("\n")

  /** Renders the complete stdout report combining data quality and all analysis sections in order.
    *
    * @param quality Data-quality report.
    * @param outputs Ordered outputs from polymorphic analysis execution.
    * @return Complete stdout text ready for printing.
    */
  def formatFullReport(quality: DataQualityReport, outputs: Seq[AnalysisOutput]): String =
    val sections = formatDataQuality(quality) +: outputs.map(formatAnalysis)
    sections.mkString("\n")
