package a2.io

import scala.annotation.tailrec

/** Represents one raw logical CSV record extracted by the RFC 4180 parser.
  *
  * @param rawText Verbatim raw record text (without trailing record terminator), used for duplicate detection.
  * @param fields  Parsed field values or an error message if quoting is malformed.
  */
final case class RawRecord(
    rawText: String,
    fields: Either[String, List[String]]
)

/** Pure, immutable RFC 4180 CSV parser supporting quoted commas, doubled quotes (`""`),
  * embedded newlines inside quotes, and blank-line skipping.
  */
// ai-assisted: #2
object CsvParser:

  /** Parses raw CSV text into a sequence of logical records, skipping blank lines outside quotes.
    *
    * @param content Full CSV file text.
    * @return Ordered sequence of parsed raw records (header is first element if non-empty).
    */
  def parse(content: String): Seq[RawRecord] =
    val text =
      if content.startsWith("\uFEFF") then content.drop(1) else content

    @tailrec
    def loop(
        idx: Int,
        recordStart: Int,
        inQuotes: Boolean,
        atFieldStart: Boolean,
        fieldHadQuotes: Boolean,
        fieldCharsRev: List[Char],
        fieldsRev: List[String],
        accRev: List[RawRecord]
    ): List[RawRecord] =
      if idx >= text.length then
        if inQuotes then
          val raw = text.substring(recordStart, text.length)
          (RawRecord(raw, Left("Unclosed quoted field at end of file")) :: accRev).reverse
        else
          val isBlank = fieldsRev.isEmpty && !fieldHadQuotes && fieldCharsRev.forall(_.isWhitespace)
          if isBlank then accRev.reverse
          else
            val raw    = text.substring(recordStart, text.length)
            val fields = (fieldCharsRev.reverse.mkString :: fieldsRev).reverse
            (RawRecord(raw, Right(fields)) :: accRev).reverse
      else
        val c = text.charAt(idx)
        if inQuotes then
          if c == '"' then
            if idx + 1 < text.length && text.charAt(idx + 1) == '"' then
              loop(
                idx + 2,
                recordStart,
                inQuotes = true,
                atFieldStart = false,
                fieldHadQuotes = true,
                '"' :: fieldCharsRev,
                fieldsRev,
                accRev
              )
            else
              loop(
                idx + 1,
                recordStart,
                inQuotes = false,
                atFieldStart = false,
                fieldHadQuotes = true,
                fieldCharsRev,
                fieldsRev,
                accRev
              )
          else
            loop(
              idx + 1,
              recordStart,
              inQuotes = true,
              atFieldStart = false,
              fieldHadQuotes = true,
              c :: fieldCharsRev,
              fieldsRev,
              accRev
            )
        else if c == '"' && atFieldStart then
          loop(
            idx + 1,
            recordStart,
            inQuotes = true,
            atFieldStart = false,
            fieldHadQuotes = true,
            fieldCharsRev,
            fieldsRev,
            accRev
          )
        else if c == ',' then
          val field = fieldCharsRev.reverse.mkString
          loop(
            idx + 1,
            recordStart,
            inQuotes = false,
            atFieldStart = true,
            fieldHadQuotes = false,
            Nil,
            field :: fieldsRev,
            accRev
          )
        else if c == '\r' || c == '\n' then
          val nextIdx =
            if c == '\r' && idx + 1 < text.length && text.charAt(idx + 1) == '\n' then idx + 2
            else idx + 1
          val isBlank = fieldsRev.isEmpty && !fieldHadQuotes && fieldCharsRev.forall(_.isWhitespace)
          if isBlank then
            loop(
              nextIdx,
              nextIdx,
              inQuotes = false,
              atFieldStart = true,
              fieldHadQuotes = false,
              Nil,
              Nil,
              accRev
            )
          else
            val raw    = text.substring(recordStart, idx)
            val fields = (fieldCharsRev.reverse.mkString :: fieldsRev).reverse
            loop(
              nextIdx,
              nextIdx,
              inQuotes = false,
              atFieldStart = true,
              fieldHadQuotes = false,
              Nil,
              Nil,
              RawRecord(raw, Right(fields)) :: accRev
            )
        else
          loop(
            idx + 1,
            recordStart,
            inQuotes = false,
            atFieldStart = false,
            fieldHadQuotes,
            c :: fieldCharsRev,
            fieldsRev,
            accRev
          )

    loop(
      idx = 0,
      recordStart = 0,
      inQuotes = false,
      atFieldStart = true,
      fieldHadQuotes = false,
      fieldCharsRev = Nil,
      fieldsRev = Nil,
      accRev = Nil
    )
