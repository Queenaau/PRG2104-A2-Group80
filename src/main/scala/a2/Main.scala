package a2

import a2.analysis.{Analysis, Q1Analysis, Q2Analysis, Q3Analysis, Q4Analysis}
import a2.io.CsvLoader
import a2.model.AnalysisOutput
import a2.report.ReportFormatter

/** Application entry point: wires `io`, `analysis`, and `report` layers with zero domain logic. */
object Main:

  /** Default CSV path used when no CLI argument is supplied. */
  val DefaultCsvPath: String = "data/dataset.csv"

  /** Runs the analytics pipeline on `args(0)` or `data/dataset.csv`.
    *
    * Prints only the five required report sections to stdout; writes load errors to stderr.
    *
    * @param args Optional command-line arguments (`args(0)` = CSV path).
    */
  def main(args: Array[String]): Unit =
    val csvPath = args.headOption.getOrElse(DefaultCsvPath)
    val analyses: List[Analysis[AnalysisOutput]] = List(
      Q1Analysis,
      Q2Analysis,
      Q3Analysis,
      Q4Analysis
    )

    CsvLoader.load(csvPath) match
      case Left(loadError) =>
        System.err.println(loadError.message)
        sys.exit(1)
      case Right(loadResult) =>
        val outputs = analyses.map(_.run(loadResult.records))
        println(ReportFormatter.formatFullReport(loadResult.report, outputs))
