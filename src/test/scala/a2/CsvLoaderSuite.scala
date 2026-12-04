package a2

import a2.io.{CsvLoader, CsvParser}
import a2.model.{AnalysisOutput, DataQualityReport, LoadError, ParseError}
import a2.report.ReportFormatter
import munit.FunSuite

/** Unit tests for the Architect's RFC 4180 CSV parser, loader, and report formatter. */
// ai-assisted: #3
class CsvLoaderSuite extends FunSuite:

  private val MessyFixturePath: String = "src/test/resources/fixtures/messy_crops.csv"

  test("CsvParser handles quoted commas, doubled quotes, quoted newlines, and blank lines") {
    val csv = Seq(
      "State,District,Crop",
      "",
      "MH,\"Mumbai, Suburban\",\"Rice \"\"Basmati\"\"\"",
      "\"Kerala\nNorth\",Kochi,Coconut",
      "   "
    ).mkString("\n")

    val records = CsvParser.parse(csv)
    // Hand calc: 1 header + 2 data records (2 blank lines skipped) = 3 logical records
    assertEquals(records.size, 3)
    assertEquals(records(1).fields, Right(List("MH", "Mumbai, Suburban", """Rice "Basmati"""")))
    assertEquals(records(2).fields, Right(List("Kerala\nNorth", "Kochi", "Coconut")))
  }

  test("CsvLoader enforces all Section 1.3 data-quality rules on messy_crops.csv") {
    CsvLoader.load(MessyFixturePath) match
      case Left(err) => fail(s"Expected Right(LoadResult) but got $err")
      case Right(loaded) =>
        // Hand calc from messy_crops.csv:
        // 2 blank lines skipped -> 8 records read
        // Accepted: record 1 (Maharashtra/Mumbai, Suburban) + record 2 (Kerala\nNorth/Kochi) = 2
        // Rejected: 1 wrong_column_count + 1 missing_field + 3 bad_number + 1 duplicate = 6
        assertEquals(loaded.report.readCount, 8)
        assertEquals(loaded.report.acceptedCount, 2)
        assertEquals(loaded.report.rejectedCount, 6)
        assertEquals(loaded.report.errorCounts.getOrElse(ParseError.CategoryWrongColumnCount, 0), 1)
        assertEquals(loaded.report.errorCounts.getOrElse(ParseError.CategoryMissingField, 0), 1)
        assertEquals(loaded.report.errorCounts.getOrElse(ParseError.CategoryBadNumber, 0), 3)
        assertEquals(loaded.report.errorCounts.getOrElse(ParseError.CategoryDuplicate, 0), 1)

        // Check parsed values of the 2 accepted records
        assertEquals(loaded.records.head.district, "Mumbai, Suburban")
        assertEquals(loaded.records.head.crop, """Rice "Basmati"""")
        assertEquals(loaded.records(1).cropYield, None)
  }

  test("CsvLoader trims trailing spaces in raw Kaggle headers and rejects Infinity numbers") {
    val csv =
      """State,District ,Crop,Crop_Year,Season,Area ,Production,Yield
        |Goa,North Goa,Rice,2019,Kharif,10.0,Infinity,1.0
        |Goa,North Goa,Rice,2019,Kharif,10.0,25.5,bad_yield_ignored""".stripMargin

    CsvLoader.loadFromContent("inline.csv", csv) match
      case Left(err) => fail(s"Expected Right(LoadResult) but got $err")
      case Right(loaded) =>
        // Hand calc: 2 rows read; row 1 rejected (Infinity in Production), row 2 accepted (Yield ignored)
        assertEquals(loaded.report.readCount, 2)
        assertEquals(loaded.report.acceptedCount, 1)
        assertEquals(loaded.report.rejectedCount, 1)
        assertEquals(loaded.report.errorCounts.getOrElse(ParseError.CategoryBadNumber, 0), 1)
        assertEquals(loaded.records.head.production, 25.5)
        assertEquals(loaded.records.head.cropYield, None)
  }

  test("CsvLoader returns Left(LoadError) for missing file or missing header columns") {
    val missingFile = CsvLoader.load("does/not/exist.csv")
    assert(missingFile.isLeft)

    val badHeader = CsvLoader.loadFromContent("bad.csv", "State,Crop\nMH,Rice\n")
    assertEquals(
      badHeader,
      Left(LoadError.MissingColumnsError("bad.csv", Seq("District", "Crop_Year", "Area", "Production")))
    )
  }

  test("ReportFormatter renders exact five-section headers and 2-dp Locale.ROOT numbers") {
    val dq = DataQualityReport(
      readCount = 8,
      acceptedCount = 2,
      rejectedCount = 6,
      errorCounts = Map(ParseError.CategoryBadNumber -> 3, ParseError.CategoryDuplicate -> 1)
    )
    val outputs = Seq(
      AnalysisOutput.Q1TopN(Nil),
      AnalysisOutput.Q2GroupShare(Nil),
      AnalysisOutput.Q3TwoConditions(Nil),
      AnalysisOutput.Q4PeriodChanges(Nil)
    )
    val rendered = ReportFormatter.formatFullReport(dq, outputs)
    // Hand calc: 4 core DQ lines + 2 non-zero error lines + 4 analysis header lines = 10 lines
    val expected =
      """== DATA QUALITY ==
        |read|8
        |accepted|2
        |rejected|6
        |bad_number|3
        |duplicate|1
        |== Q1 ==
        |== Q2 ==
        |== Q3 ==
        |== Q4 ==""".stripMargin
    assertEquals(rendered, expected)
  }

  test("CsvLoader rejects unclosed quotes as malformed_csv and does not mark repeated invalid rows as duplicates") {
    val csv =
      """State,District,Crop,Crop_Year,Season,Area,Production,Yield
        |Goa,North Goa,Rice,2019,Kharif,bad_area,10.0,1.0
        |Goa,North Goa,Rice,2019,Kharif,bad_area,10.0,1.0
        |Goa,"South Goa,Rice,2019,Kharif,10.0,20.0,2.0""".stripMargin

    CsvLoader.loadFromContent("malformed.csv", csv) match
      case Left(err) => fail(s"Expected Right(LoadResult) but got $err")
      case Right(loaded) =>
        // Hand calc: 3 records read; 0 accepted; 2 bad_number (NOT duplicate) + 1 malformed_csv = 3 rejected
        assertEquals(loaded.report.readCount, 3)
        assertEquals(loaded.report.acceptedCount, 0)
        assertEquals(loaded.report.rejectedCount, 3)
        assertEquals(loaded.report.errorCounts.getOrElse(ParseError.CategoryBadNumber, 0), 2)
        assertEquals(loaded.report.errorCounts.getOrElse(ParseError.CategoryDuplicate, 0), 0)
        assertEquals(loaded.report.errorCounts.getOrElse(ParseError.CategoryMalformedCsv, 0), 1)
  }

  test("CsvLoader preserves raw line endings inside quotes so distinct records are not treated as duplicates") {
    val csv =
      "State,District,Crop,Crop_Year,Season,Area,Production,Yield\r\n" +
        "\"Kerala\r\nNorth\",Kochi,Coconut,2016,Whole Year,50.0,1200.0,\r\n" +
        "\"Kerala\nNorth\",Kochi,Coconut,2016,Whole Year,50.0,1200.0,\r\n" +
        "\"Kerala\nNorth\",Kochi,Coconut,2016,Whole Year,50.0,1200.0,\r\n"

    CsvLoader.loadFromContent("line_endings.csv", csv) match
      case Left(err) => fail(s"Expected Right(LoadResult) but got $err")
      case Right(loaded) =>
        // Hand calc: 3 records read; record 1 (\r\n in quote) != record 2 (\n in quote) -> both accepted;
        // record 3 is verbatim identical to record 2 -> rejected as 1 duplicate.
        assertEquals(loaded.report.readCount, 3)
        assertEquals(loaded.report.acceptedCount, 2)
        assertEquals(loaded.report.rejectedCount, 1)
        assertEquals(loaded.report.errorCounts.getOrElse(ParseError.CategoryDuplicate, 0), 1)
  }

  test("ReportFormatter.formatDecimal normalizes negative zero to 0.00") {
    // Hand calc: -0.0 must print as "0.00" rather than "-0.00"
    assertEquals(ReportFormatter.formatDecimal(-0.0), "0.00")
    assertEquals(ReportFormatter.formatDecimal(12.345), "12.35")
  }
