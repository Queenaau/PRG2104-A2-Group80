package a2.model

/** Summary counts produced during CSV loading and validation.
  *
  * Satisfies the invariant `readCount == acceptedCount + rejectedCount`.
  *
  * @param readCount     Total non-blank data records examined after the header.
  * @param acceptedCount Total valid records converted to `CropRecord`.
  * @param rejectedCount Total records rejected with a `ParseError`.
  * @param errorCounts   Breakdown of rejections keyed by `ParseError.category`.
  */
final case class DataQualityReport(
    readCount: Int,
    acceptedCount: Int,
    rejectedCount: Int,
    errorCounts: Map[String, Int]
)

/** Combined output of loading a CSV dataset: accepted records plus data-quality metrics.
  *
  * @param records Validated domain records in file order.
  * @param report  Data-quality statistics for the loaded file.
  */
final case class LoadResult(
    records: Seq[CropRecord],
    report: DataQualityReport
)
