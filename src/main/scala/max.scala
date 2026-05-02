

/**
 * @author peine
 */
object max {
 
  type IntFun = Int => Int  // for readability

  // YOUR CODE FOR MAX HERE

  val max = (f: IntFun, g: IntFun) => (x: Int) => if (f(x) < g(x)) g(x) else f(x)

  val max_ = (f: IntFun, g: IntFun) => (x: Int) => {
    val fx = f(x)
    val gx = g(x)
    if (fx < gx) gx else fx
  }
  val compose: (IntFun, IntFun) => IntFun = (f, g) => { x => f(g(x)) }
  val compose_ = (f: IntFun, g: IntFun) => (x: Int) => f(g(x))
  def chain (num: Int, f: IntFun)(x: Int): Int = {
    if (num == 0) x else f(chain(num - 1, f)(x))
  }
  // Exercise: can chain and compose be implemented in terms of each other?
  //
  // Direction 1 — compose using chain:
  //   compose(f, g)(x) = f(g(x)), but chain(n, f) always repeats the SAME function.
  //   So compose(f, g) with two *different* f and g cannot be expressed as a single chain call.
  //   This direction does not work in general.
  //
  // Direction 2 — chain using compose:
  //   chain(n, f)(x) = f(f(...f(x)...)) n times.
  //   Recursive case: f applied to chain(n-1, f)(x) = compose(f, chain(n-1, f))(x).
  //   So each recursive step is exactly one compose call. This direction works.
  def chainWithCompose(num: Int, f: IntFun)(x: Int): Int = {
    if (num == 0) x else compose(f, chainWithCompose(num - 1, f))(x)
  }

  // Impure function: reads and writes external mutable state.
  // Returns a different value on each call depending on when it is called.
  var counter = 0
  def increment(): Int = { counter += 1; counter }

  // Order-dependent expression using a single impure function:
  //   increment() - increment()
  //
  // Substitution left-first:  1 - 2 = -1
  // Substitution right-first: 2 - 1 =  1
  //
  // Same expression, different results — the substitution model breaks down
  // because the result depends on *when* each call is evaluated, not just on inputs.

  // ─── TAIL RECURSION ────────────────────────────────────────────────────────
  //
  // WHAT IS IT?
  //   A function is tail recursive when the recursive call is the very last
  //   operation — there is nothing left to compute after it returns.
  //   Note: tail recursion is a special case of the more general concept of
  //   "tail calls" (any call in tail position), but here we focus specifically
  //   on recursive tail calls.
  //
  // WHEN IS IT APPLICABLE?
  //   Whenever a recursive function only needs its own return value to produce
  //   the final result — no pending operations after the recursive call.
  //   Usually achieved by introducing an accumulator parameter that carries
  //   the running result forward instead of leaving work for the way back up.
  //
  // HOW IS IT IMPLEMENTED — SOURCE CODE TRANSFORMATION:
  //
  //   Standard recursion (NOT tail recursive):
  //     After sum(x-1) returns, we still need to add x — pending work on stack.
  //     Stack grows with depth. For large x this causes StackOverflowError.
  //
  //     def sum(x: Int): Int =
  //       if (x == 0) 0 else x + sum(x - 1)
  //
  //     Trace of sum(3):
  //       sum(3) = 3 + sum(2)
  //              = 3 + (2 + sum(1))
  //              = 3 + (2 + (1 + sum(0)))   <- 3 frames alive at once
  //              = 3 + (2 + (1 + 0))        <- unwind starts here
  //              = 6
  //
  //   Tail recursive version:
  //     The addition is done BEFORE the call, baked into acc.
  //     Nothing left to do after the call — frame can be thrown away immediately.
  //
  //     def sumTail(x: Int, acc: Int): Int =
  //       if (x == 0) acc else sumTail(x - 1, x + acc)
  //
  //     Trace of sumTail(3, 0):
  //       sumTail(3, 0) = sumTail(2, 3)    <- frame 1 discarded
  //                     = sumTail(1, 5)    <- frame 2 discarded
  //                     = sumTail(0, 6)    <- frame 3 discarded
  //                     = 6               <- no unwinding needed
  //
  // COMPARISON TO ITERATIVE LOOP:
  //   Runtime:  identical — same number of steps.
  //   Memory:   identical — compiler replaces each tail call with a jump back
  //             to the top of the function, reusing the same stack frame.
  //             This optimization is called Tail Call Optimization (TCO).
  //   The while loop and sumTail are structurally the same:
  //     x   <-> first   (counts down)
  //     acc <-> second  (accumulates the total)
  //
  // ADVANTAGE OVER STANDARD RECURSION:
  //   Standard recursion uses O(n) stack memory — one frame per call level.
  //   Tail recursion uses O(1) stack memory — only one frame ever exists.
  //   This means tail recursion can handle arbitrarily deep calls without
  //   blowing the stack, just like a loop.
  //
  // SCALA LANGUAGE SUPPORT:
  //   Scala guarantees TCO for directly tail recursive functions (a function
  //   calling itself in tail position). The @tailrec annotation lets you ask
  //   the compiler to verify this — it gives a compile-time error if the
  //   function is NOT actually tail recursive, catching mistakes early.
  //
  //   import scala.annotation.tailrec
  //   @tailrec
  //   def sumTail(x: Int, acc: Int): Int =
  //     if (x == 0) acc else sumTail(x - 1, x + acc)
  // ───────────────────────────────────────────────────────────────────────────

  def sum(x: Int): Int =
    if (x == 0) 0 else x + sum(x - 1)

  import scala.annotation.tailrec
  @tailrec
  def sumTail(x: Int, acc: Int): Int =
    if (x == 0) acc else sumTail(x - 1, x + acc)

  // The while loop below is structurally identical to sumTail:
  //   first  <-> x    (counts down)
  //   second <-> acc  (accumulates the total)
  // This shows why tail recursion compiles to a loop: same memory, same performance.

  // ─── FUNCTIONAL API DESIGN (Exercise 6.5) ──────────────────────────────────
  //
  // The Java Spring JdbcTemplate API uses three separate interfaces to retrieve
  // one object from a database:
  //
  //   JdbcTemplate         — has query(PreparedStatementCreator, RowMapper): List
  //   PreparedStatementCreator — has createPreparedStatement(Connection): PreparedStatement
  //   RowMapper            — has mapRow(ResultSet, Int): Object
  //
  // Each Java interface has exactly ONE method — meaning each is just a function
  // in disguise. In Java you need a full interface definition to express
  // "a thing that takes X and returns Y". In Scala, that is simply written as X => Y.
  //
  // Scala equivalent — one function signature replaces three Java interfaces:
  //
  //   def query(psc: Connection => PreparedStatement,
  //             rowMapper: (ResultSet, Int) => AnyRef): List[AnyRef]
  //
  // Even better: use a type parameter T instead of AnyRef so the caller decides
  // what type is returned, rather than having to cast from AnyRef at the call site:
  //
  //   def query[T](psc: Connection => PreparedStatement,
  //                rowMapper: (ResultSet, Int) => T): List[T]
  //
  // Note: this could have been done in Java too with generics (introduced in Java 5),
  // but the original Spring API predates that. The key Scala simplification is that
  // single-method interfaces collapse to plain function types — no extra types needed.
  //
  // WHY DOES JAVA NEED THE INTERFACES AT ALL?
  //   You might think: why not just put everything in one JdbcTemplate class with
  //   the SQL and mapping logic built in? Because the framework doesn't know your
  //   SQL or your objects — every caller has different logic:
  //
  //     template.query(
  //       con -> con.prepareStatement("SELECT * FROM users WHERE id = ?"),
  //       (rs, rowNum) -> new User(rs.getString("name"))
  //     );
  //
  //   The interfaces exist so callers can pass in THEIR OWN logic. This is not
  //   a bad design — it is a Java limitation. In Java, the only way to pass
  //   custom behaviour as an argument is to wrap it in an interface. You cannot
  //   pass a function directly.
  //
  //   In Scala you can pass functions directly, so the wrapper interfaces become
  //   unnecessary. The Java interfaces are not solving a design problem — they are
  //   working around a language limitation that Scala does not have.
  // ───────────────────────────────────────────────────────────────────────────

  def main(args: Array[String]): Unit = {
    val tripler = (x: Int) => 3 * x
    val square = (x: Int) => x * x

    val maxTriplerSquare = max(tripler, square)
    for (i <- -5 to 5)
      println(maxTriplerSquare(i))
    println("_______________________________________")
    println("chain(3, tripler)(2): " + chain(3, tripler)(2))
    println("_______________________________________")
    println("compose(x => 2*x, x => x+1)(5): ", compose(x => 2*x, x => x+1)(5))
    println("_______________________________________")
    counter = 0
    val leftFirst = { val l = increment(); val r = increment(); l - r }
    counter = 0
    val rightFirst = { val r = increment(); val l = increment(); l - r }
    println("Left-first:  " + leftFirst)   // -1
    println("Right-first: " + rightFirst)  //  1
    println("_______________________________________")
    println("sum(3) should be 6: " + sum(3))
    println("sumTail(3, 0) should be 6: " + sumTail(3, 0))
    println("_______________________________________")
    var first = 3
    var second = 0
    while (first > 0) {
      second = first + second
      first = first - 1
    }
    println("while loop sum of 3 should be 6: " + second)
  }
}