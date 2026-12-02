// day1.cpp
//
// A single-file C++20 translation of aoc-d1 (Main.java and Solver.java).
//
// Build:  g++ -std=c++20 -O2 -Wall -Wextra -o day1 day1.cpp
// Run:    ./day1 "inventory - d1p1.txt"

#include <algorithm>     // std::partial_sort, std::min
#include <charconv>      // std::from_chars, the strict equivalent of Long.parseLong
#include <cstdint>       // std::int64_t, std::uint64_t
#include <cstdlib>       // EXIT_FAILURE
#include <filesystem>    // std::filesystem::exists, like Files.exists
#include <fstream>       // std::ifstream, like Files.newBufferedReader
#include <iostream>
#include <string>
#include <string_view>
#include <unordered_map> // like HashMap
#include <utility>       // std::pair, the C++ stand-in for Map.Entry
#include <vector>

namespace day1 {  // plays the role of the Java package com.aoc.day1

// Java's Map<Long, Integer>. Java's long is always 64 bits, so int64_t is
// used rather than plain `long`, which is only 32 bits on Windows.
using Counts = std::unordered_map<std::int64_t, int>;
using Entry  = std::pair<std::int64_t, int>;  // first = key, second = count

// Java's String.trim(): removes every character <= ' ' from both ends.
std::string_view trim(std::string_view s)
{
    while (!s.empty() && static_cast<unsigned char>(s.front()) <= ' ') s.remove_prefix(1);
    while (!s.empty() && static_cast<unsigned char>(s.back())  <= ' ') s.remove_suffix(1);
    return s;
}

// Java's Long.parseLong(item), returning false where Java would throw
// NumberFormatException. The whole string must be consumed, so "12abc" fails,
// and an out of range value fails too. std::from_chars does not accept a
// leading '+', but parseLong does, so that case is handled by hand.
bool parseLong(std::string_view text, std::int64_t& out)
{
    if (text.size() > 1 && text.front() == '+' && text[1] != '-' && text[1] != '+')
        text.remove_prefix(1);
    const char* first = text.data();
    const char* last  = first + text.size();
    auto [ptr, ec] = std::from_chars(first, last, out);
    return ec == std::errc{} && ptr == last && first != last;
}

// Java's List.toString() on Map.Entry objects: "[667=5, 135=4]".
std::string toString(const std::vector<Entry>& entries)
{
    std::string s = "[";
    for (std::size_t i = 0; i < entries.size(); ++i) {
        if (i > 0) s += ", ";
        s += std::to_string(entries[i].first) + "=" + std::to_string(entries[i].second);
    }
    return s + "]";
}

class Solver
{
public:
    // Reads the input line by line and tallies how often each number appears.
    // The stream is passed by reference, like the Java BufferedReader. There
    // is no `throws IOException`: read failures simply end the loop.
    void solve(std::istream& reader, Counts& counts) const
    {
        std::string line;
        int lineNumber = 0;
        while (std::getline(reader, line)) {  // readLine() != null
            ++lineNumber;
            std::string_view item = trim(line);
            if (item.empty()) {
                continue;  // skip blank lines
            }
            std::int64_t number;
            if (parseLong(item, number)) {
                // counts.merge(number, 1, Integer::sum). operator[] inserts a
                // zero if the key is missing, so ++ does the whole job.
                ++counts[number];
            } else {
                // Report the bad line and keep reading.
                std::cerr << "Skipping line " << lineNumber << ": '" << item << "'\n";
            }
        }
    }

    // Highest count first, ties broken by the smaller key.
    std::int64_t computeMostCommonValue(const Counts& counts, int keyCount) const
    {
        std::vector<Entry> top = sortedPrefix(counts, keyCount,
            [](const Entry& a, const Entry& b) {
                if (a.second != b.second) return a.second > b.second;  // .reversed()
                return a.first < b.first;                              // .thenComparing(key)
            });
        std::cout << "Most Common Key Map: " << toString(top) << '\n';
        return productOfKeys(top);
    }

    // Lowest count first, ties broken by the smaller key.
    std::int64_t computeLeastCommonValue(const Counts& counts, int keyCount) const
    {
        std::vector<Entry> bottom = sortedPrefix(counts, keyCount,
            [](const Entry& a, const Entry& b) {
                if (a.second != b.second) return a.second < b.second;
                return a.first < b.first;
            });
        std::cout << "Least Common Key Map: " << toString(bottom) << '\n';
        return productOfKeys(bottom);
    }

private:
    // The stream pipeline entrySet().stream().sorted(cmp).limit(n).toList().
    // std::partial_sort orders only the first n elements, which is less work
    // than sorting everything. Because the comparator never treats two
    // different entries as equal, the result is the same as a full sort.
    // `template <typename Compare>` lets each caller pass its own lambda
    // without the cost of std::function, much like a Java Comparator.
    template <typename Compare>
    static std::vector<Entry> sortedPrefix(const Counts& counts, int keyCount, Compare cmp)
    {
        std::vector<Entry> entries(counts.begin(), counts.end());  // copies, not views
        std::size_t n = std::min(entries.size(), static_cast<std::size_t>(std::max(keyCount, 0)));
        std::partial_sort(entries.begin(), entries.begin() + n, entries.end(), cmp);
        entries.resize(n);  // .limit(keyCount)
        return entries;
    }

    // .mapToLong(Map.Entry::getKey).reduce(1L, (a, b) -> a * b)
    // Note: like the Java code, this multiplies the inventory numbers (keys),
    // not the counts.
    // Java long multiplication wraps on overflow. In C++, signed overflow is
    // undefined behavior, so the multiply is done in unsigned arithmetic,
    // which is defined to wrap, then converted back. The result matches Java.
    static std::int64_t productOfKeys(const std::vector<Entry>& entries)
    {
        std::uint64_t product = 1;
        for (const auto& [key, count] : entries) {  // structured binding
            product *= static_cast<std::uint64_t>(key);
        }
        return static_cast<std::int64_t>(product);
    }
};

}  // namespace day1

int main(int argc, char* argv[])
{
    if (argc != 2) {  // argv[0] is the program name, so one argument means argc == 2
        std::cerr << "Usage: day1 <input-file>\n";
        return EXIT_FAILURE;
    }

    std::filesystem::path inputPath = argv[1];
    if (!std::filesystem::exists(inputPath)) {
        std::cerr << "File not found: " << inputPath.string() << '\n';
        return EXIT_FAILURE;
    }

    // The ifstream closes itself when it goes out of scope (RAII), which is
    // what try-with-resources does in Java.
    std::ifstream reader(inputPath);
    if (!reader) {
        std::cerr << "Failed to read file: " << inputPath.string() << '\n';
        return EXIT_FAILURE;
    }

    day1::Counts counts;
    day1::Solver solver;  // a stack object; no `new` needed
    solver.solve(reader, counts);
    std::int64_t mostCommonKeyValue  = solver.computeMostCommonValue(counts, 3);
    std::int64_t leastCommonKeyValue = solver.computeLeastCommonValue(counts, 3);

    std::cout << "Unique numbers: " << counts.size() << '\n';
    std::cout << "Most common keys product: " << mostCommonKeyValue << '\n';
    std::cout << "Least common keys product: " << leastCommonKeyValue << '\n';
    return 0;
}
