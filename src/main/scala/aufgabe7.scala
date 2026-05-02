

/**
 * @author peine
 */
object aufgabe7 {

  type IntFun = Int => Int  // for readability

  /*
   * 7.1 Do pure functions really exist?
   *
   * Purity only concerns the observable state of the program. Hardware-level effects like cache
   * behavior or register allocation are irrelevant — they don't affect the return value. The same
   * applies to normal GC activity. The only genuine edge case is OutOfMemoryError, which can break
   * purity — not because of hardware, but because it depends on the mutable global heap state,
   * meaning the same function with the same inputs might return a value sometimes and throw an
   * exception other times.
   */

  /*
   * 7.2 Is return referentially transparent?
   *
   * return is NOT referentially transparent. It has a non-local control flow side effect —
   * it immediately terminates the enclosing method. Replacing return 100 with val e = return 100
   * does not bind a value; it exits the method on the spot. As a result, atMost100Replace always
   * returns 100 regardless of n, which is different observable behavior from the original.
   * Substitution fails, so referential transparency is violated.
   */

  /*
   * --- Conceptual Notes: Mutability, Purity, and Referential Transparency ---
   *
   * MUTABILITY / IMMUTABILITY
   *   A mutable object can be modified after it is created (e.g. ArrayBuffer).
   *   An immutable object cannot be changed once initialized (e.g. String, Int, List).
   *
   * PURE FUNCTIONS
   *   A function is pure if:
   *     1. It always returns the same result for the same input (deterministic).
   *     2. It has no side effects — it does not modify anything outside its own scope
   *        (no external variables, no I/O, no mutations of objects passed in).
   *   Note: operating on immutable objects alone does not guarantee purity —
   *   a function could still read from a database or print to console.
   *   Purity requires both: immutable data AND no external effects.
   *
   * REFERENTIAL TRANSPARENCY (RT)
   *   RT is a property of *expressions*, not functions.
   *   An expression is referentially transparent if it can be replaced by its value
   *   anywhere in the program without changing observable behavior.
   *   Example:
   *     val e = 2 + 3   // e = 5, and every occurrence of (2 + 3) can be replaced by 5
   *     val e = Math.abs(-5)  // always 5 — referentially transparent
   *   Counter-example:
   *     var counter = 0
   *     def inc(): Int = { counter += 1; counter }
   *     // inc() returns 1 first call, 2 second call — cannot be replaced by a single value
   *
   * RELATIONSHIPS BETWEEN THE THREE CONCEPTS
   *   - If a function is pure → calling it with the same arguments is a referentially
   *     transparent expression (you can substitute the call with its result safely).
   *   - If an object is immutable → its state cannot be the source of impurity,
   *     but the function using it can still be impure due to external effects.
   *   - Immutability + no external effects → pure function → referentially transparent expression.
   *   - Impure function (side effects or non-determinism) → breaks referential transparency.
   */

  /*
   * 7.3 Definition of (im)mutability of objects
   *
   * A purely syntactic definition (e.g. "no var attributes") is not sufficient:
   *   - BufferProxy has only val attributes but is mutable because buf is an ArrayBuffer —
   *     put() modifies it, so invoking put changes the result of future length calls.
   *   - A stricter syntactic definition ("no var attributes AND no attributes of a mutable type")
   *     is still too strict: TabledFunction fails it (it has a mutable WeakHashMap internally),
   *     yet invokeFor always returns the same result for the same input from the caller's
   *     perspective. The mutation is an internal implementation detail that never leaks out.
   *
   * This shows that no purely syntactic definition works — a compiler cannot check immutability
   * mechanically. The definition must depend on semantics.
   *
   * Practically useful definition:
   *   A class is immutable if all its public methods are referentially transparent when invoked
   *   on an instance — meaning calling the same method with the same arguments always produces
   *   the same result, with no observable change to the object's state from the caller's
   *   perspective. Internal mutations (like memoization caches) do not violate immutability
   *   as long as they are not observable from outside the class.
   */

  def atMost100(n: Int): Int = {
    if (n < 100) n else {
      return 100
    }
  }

  def atMost100Replace(n: Int): Int = {
    val e = return 100
    if (n < 100) n else {
      e
    }
  }
  def main(args: Array[String]): Unit = {

    println("Exercise 7 ")
    println("atMost100Replace: ", atMost100Replace(2))
  }
}