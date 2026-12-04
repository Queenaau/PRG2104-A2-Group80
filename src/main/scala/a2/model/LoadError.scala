package a2.model

/** Algebraic data type representing file-level failures before record parsing can proceed. */
sealed trait LoadError:
  /** Human-readable error message suitable for standard error output. */
  def message: String

/** Concrete file-level loading errors. */
object LoadError:
  /** Underlying I/O error while opening or reading the CSV file. */
  final case class FileReadError(path: String, detail: String) extends LoadError:
    override val message: String = s"Unable to read CSV file '$path': $detail"

  /** CSV file contains no header line (empty or whitespace-only). */
  final case class EmptyFileError(path: String) extends LoadError:
    override val message: String = s"CSV file '$path' contains no header row"

  /** CSV header is missing one or more required columns declared in `submission.json`. */
  final case class MissingColumnsError(path: String, missing: Seq[String]) extends LoadError:
    override val message: String =
      s"CSV header in '$path' is missing required columns: ${missing.mkString(", ")}"
