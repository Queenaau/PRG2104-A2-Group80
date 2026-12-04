package a2.model

/** Algebraic data type representing domain validation errors for a single CSV record. */
sealed trait ParseError:
  /** 1-based index of the non-blank data record after the header. */
  def recordNumber: Int

  /** Machine-readable category key used in data-quality reporting. */
  def category: String

  /** Human-readable description of the failure. */
  def message: String

/** Concrete `ParseError` cases aligned with Section 1.3 data-quality rules. */
object ParseError:
  /** Stable category identifier for wrong column count errors. */
  val CategoryWrongColumnCount: String = "wrong_column_count"

  /** Stable category identifier for missing required field errors. */
  val CategoryMissingField: String = "missing_field"

  /** Stable category identifier for unparseable or non-finite numeric fields. */
  val CategoryBadNumber: String = "bad_number"

  /** Stable category identifier for exact duplicate records. */
  val CategoryDuplicate: String = "duplicate"

  /** Stable category identifier for malformed RFC 4180 quoting. */
  val CategoryMalformedCsv: String = "malformed_csv"

  /** Record has a different number of fields than the CSV header. */
  final case class WrongColumnCount(
      recordNumber: Int,
      expected: Int,
      actual: Int
  ) extends ParseError:
    override val category: String = CategoryWrongColumnCount
    override val message: String  = s"Expected $expected fields but found $actual"

  /** A column required by `submission.json` is empty after trimming. */
  final case class MissingField(
      recordNumber: Int,
      columnName: String
  ) extends ParseError:
    override val category: String = CategoryMissingField
    override val message: String  = s"Missing required value for '$columnName'"

  /** A numeric column failed `toDoubleOption` or produced a non-finite value (`NaN`/`Infinity`). */
  final case class BadNumber(
      recordNumber: Int,
      columnName: String,
      rawValue: String
  ) extends ParseError:
    override val category: String = CategoryBadNumber
    override val message: String  = s"Invalid finite number '$rawValue' in '$columnName'"

  /** Record text matches an earlier accepted record verbatim. */
  final case class DuplicateRecord(
      recordNumber: Int
  ) extends ParseError:
    override val category: String = CategoryDuplicate
    override val message: String  = "Duplicate of an earlier accepted record"

  /** Record violates RFC 4180 quoting rules (e.g., an unclosed quote at end of file). */
  final case class MalformedCsv(
      recordNumber: Int,
      detail: String
  ) extends ParseError:
    override val category: String = CategoryMalformedCsv
    override val message: String  = detail
