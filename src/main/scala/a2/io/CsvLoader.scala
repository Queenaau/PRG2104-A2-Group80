package a2.io

import a2.model.{CropRecord, DataQualityReport, LoadError, LoadResult, ParseError}
import scala.io.Source
import scala.util.Using

/** Loads and validates Dataset #3 CSV files into immutable `CropRecord`s and a `DataQualityReport`.
  *
  * Enforces all Section 1.3 rules: RFC 4180 parsing, blank-line skipping, wrong column count,
  * missing required fields from `submission.json`, finite numeric validation, and duplicate
  * detection against previously accepted records.
  */
object CsvLoader:

  private final case class Accumulator(
      acceptedRev: List[CropRecord],
      seenAcceptedRaw: Set[String],
      errorCounts: Map[String, Int],
      rejectedCount: Int
  )

  /** Loads a CSV file from `path` using `scala.util.Using` and returns `Either[LoadError, LoadResult]`.
    *
    * @param path Filesystem path to the CSV file.
    * @return `Right(LoadResult)` on readable CSV with valid header, or `Left(LoadError)` on I/O or header errors.
    */
  def load(path: String): Either[LoadError, LoadResult] =
    val readAttempt = Using(Source.fromFile(path, "UTF-8"))(_.mkString).toEither.left.map { ex =>
      val detail = Option(ex.getMessage).getOrElse(ex.getClass.getSimpleName)
      LoadError.FileReadError(path, detail)
    }
    readAttempt.flatMap(content => loadFromContent(path, content))

  /** Parses and validates in-memory CSV `content`, useful both for `load` and unit testing.
    *
    * @param sourceLabel Descriptive path or label used in error messages.
    * @param content     Raw CSV text.
    * @return `Right(LoadResult)` or `Left(LoadError)` if header is missing or incomplete.
    */
  def loadFromContent(sourceLabel: String, content: String): Either[LoadError, LoadResult] =
    val rawRecords = CsvParser.parse(content)
    rawRecords.headOption match
      case None =>
        Left(LoadError.EmptyFileError(sourceLabel))
      case Some(headerRecord) =>
        headerRecord.fields match
          case Left(err) =>
            Left(LoadError.FileReadError(sourceLabel, s"Malformed header row: $err"))
          case Right(rawHeaders) =>
            val headers  = rawHeaders.map(_.trim)
            val colIndex = headers.zipWithIndex.toMap
            val missing  = CropRecord.RequiredColumns.filterNot(colIndex.contains)
            if missing.nonEmpty then
              Left(LoadError.MissingColumnsError(sourceLabel, missing))
            else
              val dataRecords = rawRecords.drop(1)
              val initial     = Accumulator(Nil, Set.empty, Map.empty, 0)
              val finalAcc = dataRecords.zipWithIndex.foldLeft(initial) { case (acc, (rawRec, idx)) =>
                val recNum = idx + 1
                validateRecord(rawRec, recNum, headers.length, colIndex, acc.seenAcceptedRaw) match
                  case Right(record) =>
                    acc.copy(
                      acceptedRev = record :: acc.acceptedRev,
                      seenAcceptedRaw = acc.seenAcceptedRaw + rawRec.rawText
                    )
                  case Left(err) =>
                    val updatedErrors =
                      acc.errorCounts.updatedWith(err.category)(prev => Some(prev.getOrElse(0) + 1))
                    acc.copy(
                      errorCounts = updatedErrors,
                      rejectedCount = acc.rejectedCount + 1
                    )
              }
              val accepted = finalAcc.acceptedRev.reverse
              val report = DataQualityReport(
                readCount = dataRecords.size,
                acceptedCount = accepted.size,
                rejectedCount = finalAcc.rejectedCount,
                errorCounts = finalAcc.errorCounts
              )
              Right(LoadResult(accepted, report))

  /** Validates one raw record against column count, required fields, finite numbers, and duplicates.
    *
    * @param rawRec          Raw parsed CSV record.
    * @param recNum          1-based data record number after the header.
    * @param expectedCols    Number of columns declared in the header.
    * @param colIndex        Mapping from trimmed column name to 0-based index.
    * @param seenAcceptedRaw Set of raw record texts already accepted.
    * @return `Right(CropRecord)` if valid, or `Left(ParseError)` describing the first detected violation.
    */
  def validateRecord(
      rawRec: RawRecord,
      recNum: Int,
      expectedCols: Int,
      colIndex: Map[String, Int],
      seenAcceptedRaw: Set[String]
  ): Either[ParseError, CropRecord] =
    rawRec.fields match
      case Left(detail) =>
        Left(ParseError.MalformedCsv(recNum, detail))
      case Right(fields) if fields.length != expectedCols =>
        Left(ParseError.WrongColumnCount(recNum, expectedCols, fields.length))
      case Right(fields) =>
        val missingOpt = CropRecord.RequiredColumns.find { col =>
          colIndex.get(col).forall(i => fields(i).trim.isEmpty)
        }
        missingOpt match
          case Some(missingCol) =>
            Left(ParseError.MissingField(recNum, missingCol))
          case None =>
            for
              area       <- parseFiniteDouble(fields(colIndex(CropRecord.ColArea)), recNum, CropRecord.ColArea)
              production <- parseFiniteDouble(fields(colIndex(CropRecord.ColProduction)), recNum, CropRecord.ColProduction)
              record <-
                if seenAcceptedRaw.contains(rawRec.rawText) then
                  Left(ParseError.DuplicateRecord(recNum))
                else
                  val seasonOpt = colIndex.get(CropRecord.ColSeason).map(i => fields(i).trim).getOrElse("")
                  val yieldOpt = colIndex
                    .get(CropRecord.ColYield)
                    .flatMap(i => fields(i).trim.toDoubleOption.filter(java.lang.Double.isFinite))
                  Right(
                    CropRecord(
                      state = fields(colIndex(CropRecord.ColState)).trim,
                      district = fields(colIndex(CropRecord.ColDistrict)).trim,
                      crop = fields(colIndex(CropRecord.ColCrop)).trim,
                      cropYear = fields(colIndex(CropRecord.ColCropYear)).trim,
                      season = seasonOpt,
                      area = area,
                      production = production,
                      cropYield = yieldOpt
                    )
                  )
            yield record

  private def parseFiniteDouble(
      raw: String,
      recNum: Int,
      columnName: String
  ): Either[ParseError, Double] =
    val trimmed = raw.trim
    trimmed.toDoubleOption
      .filter(java.lang.Double.isFinite)
      .toRight(ParseError.BadNumber(recNum, columnName, trimmed))
