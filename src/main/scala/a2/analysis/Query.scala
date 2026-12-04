package a2.analysis

/** Distinction Challenge D1: Composable, type-safe query pipeline abstraction.
  *
  * Contravariant in input element type `A` and covariant in output element type `B`,
  * mirroring `Function1[-A, +B]` lifted to immutable collections (`Seq[A] => Seq[B]`).
  *
  *   - `-A` (contravariant): A `Query[AnyRef, B]` can be used wherever a `Query[CropRecord, B]` is expected.
  *   - `+B` (covariant): A `Query[A, RankedMetric]` can be used wherever a `Query[A, Any]` is expected,
  *     and enables `andThen[C](next: Query[B, C]): Query[A, C]` because `B` appears in a
  *     contravariant-of-contravariant (hence covariant) position.
  *
  * @tparam A Input element type consumed by this query (contravariant).
  * @tparam B Output element type produced by this query (covariant).
  */
trait Query[-A, +B]:
  self =>

  /** Evaluates this query on an immutable sequence of inputs.
    *
    * @param input Input records.
    * @return Transformed output sequence.
    */
  def run(input: Seq[A]): Seq[B]

  /** Transforms every output element using `f`.
    *
    * @param f   Pure mapping function.
    * @tparam C New output element type.
    * @return A composed `Query[A, C]`.
    */
  def map[C](f: B => C): Query[A, C] =
    (input: Seq[A]) => self.run(input).map(f)

  /** Retains only output elements satisfying `pred`.
    *
    * @param pred Predicate over output elements.
    * @return A filtered `Query[A, B]`.
    */
  def filter(pred: B => Boolean): Query[A, B] =
    (input: Seq[A]) => self.run(input).filter(pred)

  /** Sequentially composes this query with a downstream query `next`.
    *
    * @param next Downstream query consuming `B` and producing `C`.
    * @tparam C Final output element type.
    * @return A composed `Query[A, C]`.
    */
  def andThen[C](next: Query[B, C]): Query[A, C] =
    (input: Seq[A]) => next.run(self.run(input))

/** Factory combinators for constructing composable `Query` pipelines (to be expanded by Coder for D1). */
object Query:
  /** Identity query returning its input sequence unchanged. */
  def identity[A]: Query[A, A] = (input: Seq[A]) => input

  /** Lifts a pure `Seq[A] => Seq[B]` transformation into a `Query[A, B]`. */
  def fromFn[A, B](fn: Seq[A] => Seq[B]): Query[A, B] = (input: Seq[A]) => fn(input)
