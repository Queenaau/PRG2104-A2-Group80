package a2.analysis

/** Shared parametric collection helpers reused across Q1–Q4 analyses (Section 2 QD2).
  *
  * Architect-defined API contracts; Coder provides full idiomatic implementations
  * using `groupMapReduce`, `foldLeft`, `sortBy`, etc.
  */
object CollectionHelpers:

  /** Rounds a `Double` to 2 decimal places for tie comparison as specified in Section 1.4.
    *
    * @param value Numeric value to round.
    * @return Value rounded to nearest 0.01 (`BigDecimal` or `math.round(value * 100.0) / 100.0`).
    */
  def round2Dp(value: Double): Double =
    math.round(value * 100.0) / 100.0

  /** Selects the top `n` elements ordered by descending key `K` (or custom `Ordering[A]`).
    *
    * @param xs  Input sequence.
    * @param n   Maximum number of elements to return.
    * @param key Key extraction function.
    * @tparam A Element type.
    * @tparam K Sort key type with implicit `Ordering`.
    * @return Top `n` elements according to `Ordering[K]`.
    */
  def topN[A, K: Ordering](xs: Seq[A], n: Int)(key: A => K): Seq[A] =
    xs.sortBy(key)(using Ordering[K].reverse).take(n)

  /** Computes the arithmetic mean of values extracted from `xs`, returning `None` if empty.
    *
    * @param xs Input sequence.
    * @param f  Numeric extractor.
    * @tparam A Element type.
    * @return `Some(mean)` when `xs` is non-empty, otherwise `None`.
    */
  def meanBy[A](xs: Seq[A])(f: A => Double): Option[Double] =
    if xs.isEmpty then None
    else Some(xs.map(f).sum / xs.size)

  /** Groups elements by `key` and sums extracted numeric values in a single pass.
    *
    * @param xs    Input sequence.
    * @param key   Grouping key function.
    * @param value Numeric value extractor.
    * @tparam A Element type.
    * @tparam K Grouping key type.
    * @return Map from group key `K` to summed `Double` total.
    */
  def groupSumBy[A, K](xs: Seq[A])(key: A => K)(value: A => Double): Map[K, Double] =
    xs.groupMapReduce(key)(value)(_ + _)
