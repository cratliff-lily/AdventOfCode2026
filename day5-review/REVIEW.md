# Day 5 (Rhythmic Factory): Two Versions for Review

Both versions solve Part One the same way: start with the screen at 0, press every
button on every value three times over, collect every distinct value, and add them up.
They differ only in how the code is written.

| | Version A | Version B |
|---|---|---|
| File | `version-a/com/aoc/SolverDay5.java` | `version-b/com/aoc/SolverDay5.java` |
| Style | Compact, general design | Written to match the existing Day 1 and Day 2 code |
| Classes | One class | One class |
| Reading the buttons | Regular expression (`Pattern`, `Matcher`) | `indexOf('[')` and `indexOf(']')` in a plain loop |
| Button behavior | Each label is turned into a lambda once, when the input is read | A private `press(label, value)` method with one `if` block per button type |
| Main loop | Expands only values that are new this round (a "frontier") | Presses every button on every value from the previous round |
| Number type | `BigInteger` | `BigInteger`, with a comment explaining why |
| Lines of code | 117 | 135 |

## Version A

- Each button is parsed once. The main loop calls `button.apply(value)` and never looks
  at the label again.
- `reached.add(result)` both stores a value and reports whether it was new. Only new
  values go into the next round, so no value is expanded twice.
- Uses lambdas, `UnaryOperator`, `Set.of`, a regular expression and a `? :` expression.

## Version B

- Everything is in plain `if` blocks and nested `for` loops, the same shape as
  `SolverDay2.totalDistance`.
- `readButtons` finds each `[` and its matching `]` by hand, so there is no regular
  expression to read.
- The main loop keeps two sets: `allValues` (everything seen) and `currentValues` (what
  the previous round produced). It does not skip values seen in earlier rounds. With only
  three presses this repeats a small amount of work, which keeps the loop easy to follow.
- `press` checks the label each time a button is pressed. This is slightly slower than
  Version A but not noticeably so with three presses.

## Why both use BigInteger

Three appends or multiplications can produce numbers larger than a `long` can hold. A
`long` wraps around silently, so the answer would be wrong with no error. `BigInteger`
has no size limit and converts easily to and from text, which four of the six buttons
need.

## Test results

| Test | Version A | Version B | Expected |
|---|---|---|---|
| Example buttons on one line | 4268 | 4268 | 4268 |
| Example buttons one per line | 4268 | 4268 | 4268 |
| 3,000 random button sets compared with each other | same | same | |

The reachable values for the example are the same 22 numbers the puzzle lists.

## Open questions for the puzzle input

- A `[/0]` button would throw `ArithmeticException` in both versions.
- A replacement button with an empty `B` (for example `[1->]`) would fail if it left no
  digits. Neither case appears in the example.

## Using either version

```java
String input = Files.readString(Path.of(args[0]));
BigInteger answer = new SolverDay5().sumReachable(input);
System.out.println("Sum of reachable values: " + answer);
```
