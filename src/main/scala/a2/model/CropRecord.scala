package a2.model

/** Represents one validated agricultural crop production record from Dataset #3 (`APY.csv`).
  *
  * @param state      State or union territory name (required, non-empty).
  * @param district   District name (required, non-empty).
  * @param crop       Crop name (required, non-empty).
  * @param cropYear   Harvest year stored as text for lexical period sorting in Q4.
  * @param season     Cropping season metadata (trimmed; optional for `submission.json`).
  * @param area       Cultivated area in hectares (finite `Double`).
  * @param production Harvested production quantity (finite `Double`).
  * @param cropYield  Optional reported yield (`Yield` is not named in `submission.json`).
  */
final case class CropRecord(
    state: String,
    district: String,
    crop: String,
    cropYear: String,
    season: String,
    area: Double,
    production: Double,
    cropYield: Option[Double]
)

/** Canonical CSV header constants and defaults for Dataset #3. */
object CropRecord:
  /** Column name for state. */
  val ColState: String = "State"

  /** Column name for district. */
  val ColDistrict: String = "District"

  /** Column name for crop. */
  val ColCrop: String = "Crop"

  /** Column name for crop year (period). */
  val ColCropYear: String = "Crop_Year"

  /** Column name for season. */
  val ColSeason: String = "Season"

  /** Column name for cultivated area. */
  val ColArea: String = "Area"

  /** Column name for production. */
  val ColProduction: String = "Production"

  /** Column name for optional yield metadata. */
  val ColYield: String = "Yield"

  /** Columns named in `submission.json` that must be non-empty after trimming. */
  val RequiredColumns: Seq[String] = Seq(
    ColState,
    ColDistrict,
    ColCrop,
    ColCropYear,
    ColArea,
    ColProduction
  )

  /** Numeric columns named in `submission.json` that must parse as finite `Double`s. */
  val NumericColumns: Seq[String] = Seq(ColProduction, ColArea)
