object Main {

  // Impure function: result depends on external mutable state, not just its arguments.
  // Calling increment() twice gives different values each time.
  var counter = 0
  def increment(): Int = {
    counter += 1
    counter
  }

  // Order-dependent expression using a single impure function:
  //   increment() - increment()
  //
  // Substitution left-first:  1 - 2 = -1
  // Substitution right-first: 2 - 1 =  1
  //
  // Same expression, different results — the substitution model breaks down
  // because the function's result depends on *when* it is called, not just its inputs.
  // One impure function is enough to demonstrate this.



  def main(args: Array[String]): Unit = {
    counter = 0
    val leftFirst = { val l = increment(); val r = increment(); l - r }
    counter = 0
    val rightFirst = { val r = increment(); val l = increment(); l - r }

    println("Left-first:  " + leftFirst)   // -1
    println("Right-first: " + rightFirst)  //  1
  }
}