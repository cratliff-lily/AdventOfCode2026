//! frequency_counter
//!
//! Reads a sequence of integers, counts how many times each one appears, and
//! prints the ten most frequent values along with their counts.
//!
//! Usage:
//!     frequency_counter [FILE]
//!
//! If FILE is given, numbers are read from it. Otherwise they are read from
//! standard input. Numbers may be separated by any mix of whitespace and
//! commas, so "1 2 3", "1,2,3" and one-per-line input all work.
//!
//! Lines beginning with `//!` are "inner doc comments". They document the
//! enclosing item (here, the whole crate) and show up in `cargo doc` output.
//! Plain `//` comments are ordinary comments, just like in C++.

// `use` is roughly like a C++ `using` declaration. It brings names from other
// modules into scope so we do not have to write the full path every time.
// `std` is the Rust standard library, which is always available.
use std::collections::HashMap; // Like std::unordered_map.
use std::env; // Command line arguments and environment variables.
use std::fs; // File system helpers.
use std::io::{self, Read}; // `self` imports the `io` module itself, `Read` is a trait.
use std::process; // For process::exit.

/// How many of the most frequent numbers to report.
///
/// `const` in Rust is a true compile time constant, similar to `constexpr`.
/// The type must always be written explicitly. `usize` is the unsigned,
/// pointer sized integer type, the equivalent of C++ `size_t`.
const TOP_N: usize = 10;

/// Parses every number in `text`.
///
/// `&str` is a borrowed, read only view of UTF-8 text, much like
/// `std::string_view`. The function does not own the string, it only looks
/// at it, and the borrow checker guarantees the string outlives the call.
///
/// The return type `Result<Vec<i64>, String>` is Rust's standard way to report
/// errors without exceptions. A `Result` is an enum (a tagged union) that is
/// either `Ok(value)` on success or `Err(error)` on failure. The caller is
/// forced by the type system to deal with both cases.
fn parse_numbers(text: &str) -> Result<Vec<i64>, String> {
    // This is an iterator chain. Iterators in Rust are lazy, like C++20
    // ranges: no work happens until something consumes them (here, `collect`).
    text
        // Split on any character for which the closure returns true. The
        // `|c| ...` syntax is a closure (a lambda). The type of `c` (`char`)
        // is inferred from context.
        .split(|c: char| c.is_whitespace() || c == ',')
        // Consecutive separators produce empty pieces, so drop them.
        .filter(|token| !token.is_empty())
        // Try to turn each token into an i64. `parse::<i64>()` uses the
        // "turbofish" syntax to pick the target type, similar to an explicit
        // template argument. It returns a Result. `map_err` converts the
        // library error type into a friendlier String message.
        .map(|token| {
            token
                .parse::<i64>()
                .map_err(|e| format!("could not parse '{token}' as an integer: {e}"))
        })
        // `collect` gathers the iterator into a container. A neat trick: an
        // iterator of `Result<T, E>` can be collected into `Result<Vec<T>, E>`.
        // It stops at the first `Err` and returns it, otherwise it returns
        // `Ok` with the full vector. The target type comes from the function's
        // declared return type.
        .collect()
    // Note there is no `return` keyword and no trailing semicolon above. In
    // Rust the final expression of a block is its value, so the result of
    // `collect()` is what the function returns.
}

/// Counts occurrences and returns (number, count) pairs ordered from most to
/// least frequent. Ties are broken by the number itself, smallest first, so
/// the output is deterministic.
///
/// `&[i64]` is a "slice": a borrowed pointer plus length, like
/// `std::span<const int64_t>`. Passing `&Vec<i64>` would also work, but a
/// slice is more general because it accepts arrays and sub-ranges too.
fn rank_by_frequency(numbers: &[i64]) -> Vec<(i64, usize)> {
    // Variables are immutable by default. `mut` opts in to mutation, which is
    // the opposite of C++ where you opt in to `const`.
    let mut counts: HashMap<i64, usize> = HashMap::new();

    // Iterating over `numbers` yields `&i64` references. The pattern `&n`
    // destructures the reference so `n` is a plain i64 copy. That is cheap
    // because i64 implements the `Copy` trait.
    for &n in numbers {
        // The entry API looks up a key once and lets you insert or update in
        // place, similar to `counts[n]++` with std::unordered_map, but
        // explicit about the default value. `or_insert(0)` returns a mutable
        // reference to the stored count, and `*` dereferences it.
        *counts.entry(n).or_insert(0) += 1;
    }

    // `into_iter()` consumes the map, moving its (key, value) pairs out.
    // After this line `counts` can no longer be used. The compiler enforces
    // that, so there is no risk of a use-after-move bug like in C++.
    let mut ranked: Vec<(i64, usize)> = counts.into_iter().collect();

    // Sort with a custom comparator. `sort_by` takes a closure returning an
    // `Ordering` (Less, Equal, Greater) rather than a bool like std::sort.
    //
    // `b.1.cmp(&a.1)` compares counts with the arguments swapped, which gives
    // descending order. `.then_with(...)` is only evaluated when the counts
    // are equal and compares the numbers ascending. `.0` and `.1` access tuple
    // fields, like std::get<0> and std::get<1>.
    //
    // `sort_by` is a stable sort. `sort_unstable_by` also exists and is
    // usually faster, and either is fine here since the key is unique.
    ranked.sort_by(|a, b| b.1.cmp(&a.1).then_with(|| a.0.cmp(&b.0)));

    ranked
}

/// Reads all input either from the file named on the command line or from
/// standard input.
///
/// `io::Result<String>` is shorthand for `Result<String, io::Error>`.
fn read_input() -> io::Result<String> {
    // `env::args()` returns an iterator over the arguments. `nth(1)` skips
    // the program name (argv[0]) and gives back an `Option<String>`.
    // `Option` is the other core enum: `Some(value)` or `None`. It replaces
    // null pointers and sentinel values.
    match env::args().nth(1) {
        // `match` is like a `switch` that must handle every possible case and
        // can pull values out of the enum it is matching on.
        Some(path) => fs::read_to_string(path),
        None => {
            let mut buffer = String::new();
            // `&mut buffer` passes a mutable reference, similar to a non-const
            // C++ reference. The `?` operator means: if this returned an
            // error, return that error from `read_input` right now, otherwise
            // unwrap the Ok value and keep going. It replaces a lot of
            // `if (err) return err;` boilerplate.
            io::stdin().read_to_string(&mut buffer)?;
            Ok(buffer)
        }
    }
}

fn main() {
    // `match` on the Result: take the value on success, or report the error
    // and exit with a nonzero status. `eprintln!` writes to stderr. The `!`
    // marks a macro rather than a function call. Macros are used for
    // formatting because Rust functions cannot take a variable number of
    // arguments. Unlike printf, the format string is checked at compile time.
    // `process::exit` never returns (its type is `!`, "never"), so both arms
    // of the match are considered to produce a String.
    let text = match read_input() {
        Ok(text) => text,
        Err(e) => {
            eprintln!("error: failed to read input: {e}");
            process::exit(1);
        }
    };

    // `&text` lends the String to parse_numbers as a `&str` view. `text` is
    // still owned here and is freed automatically when main ends (RAII).
    let numbers = match parse_numbers(&text) {
        Ok(numbers) => numbers,
        Err(message) => {
            eprintln!("error: {message}");
            process::exit(1);
        }
    };

    if numbers.is_empty() {
        println!("No numbers were provided.");
        return;
    }

    let ranked = rank_by_frequency(&numbers);

    println!(
        "Read {} numbers ({} distinct). Top {} by frequency:",
        numbers.len(),
        ranked.len(),
        TOP_N.min(ranked.len())
    );
    // Format specifiers go inside the braces: `>12` right aligns in a field
    // 12 characters wide, similar to std::setw with std::right.
    println!("{:>4}  {:>12}  {:>8}", "Rank", "Number", "Count");

    // `.iter()` borrows the elements, `.take(TOP_N)` stops after at most ten
    // (it will not run past the end if there are fewer), and `.enumerate()`
    // pairs each item with a zero based index. The pattern `(i, (number,
    // count))` destructures the nested tuple in place.
    for (i, (number, count)) in ranked.iter().take(TOP_N).enumerate() {
        println!("{:>4}  {:>12}  {:>8}", i + 1, number, count);
    }
}

// Unit tests live in the same file inside a module that is only compiled when
// running `cargo test`. `#[cfg(test)]` is an attribute that works much like
// an `#ifdef` guard.
#[cfg(test)]
mod tests {
    // Bring everything from the parent module (this file) into scope.
    use super::*;

    #[test]
    fn parses_mixed_separators() {
        let parsed = parse_numbers("1, 2\n3\t-4,,5").unwrap();
        assert_eq!(parsed, vec![1, 2, 3, -4, 5]);
    }

    #[test]
    fn rejects_bad_tokens() {
        // `is_err()` checks the Result variant without unwrapping it.
        assert!(parse_numbers("1 two 3").is_err());
    }

    #[test]
    fn ranks_by_count_then_value() {
        let ranked = rank_by_frequency(&[5, 3, 5, 3, 9, 5, 1]);
        assert_eq!(ranked, vec![(5, 3), (3, 2), (1, 1), (9, 1)]);
    }
}
