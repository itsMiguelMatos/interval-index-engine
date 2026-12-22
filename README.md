# Interval Index Engine

Find every stored time window that intersects a proposed interval. The same problem appears in maintenance schedules, reservation systems, timelines and one-dimensional collision checks.

## Why sort by start time alone?

A list sorted by start time helps exclude intervals that begin after the query ends. It does not tell us whether older intervals extend into the query. This index adds the maximum endpoint of every subtree to a balanced binary tree.

```text
               [11,15) max=18
                  /       \
       [8,12) max=12     [15,18) max=18

       query [12,15)
       left subtree skipped: maxEnd <= 12
       root overlaps
       right cannot overlap: start >= 15
```

| Rule | Condition |
|:--|:--|
| Valid interval | start < end |
| Intersection | stored.start < query.end AND query.start < stored.end |
| Skip subtree | maxEnd ≤ query.start |

The half-open convention matters: a booking ending at 12 does not conflict with another starting at 12. Endpoints are signed 64-bit integers and may represent any consistent unit chosen by the caller.

## Usage

```java
var index = new IntervalIndex<>(List.of(
    new IntervalIndex.Interval<>(8, 12, "backup"),
    new IntervalIndex.Interval<>(11, 15, "import"),
    new IntervalIndex.Interval<>(15, 18, "export")
));
System.out.println(index.query(12, 15));
```

```text
[Interval[start=11, end=15, value=import]]
```

## Evidence

A seeded test constructed 1,000 random intervals and tested 500 different query windows against a linear scan. It also checked touching endpoints and an empty index. All comparisons passed.

## Costs and boundaries

Construction sorts in O(n log n), then builds a balanced tree in O(n). Query pruning depends on the distribution and may still visit O(n) nodes in the worst case. Results are returned in start-order. This is an immutable index; insertions and removals require rebuilding. It does not interpret time zones or perform concurrent booking transactions.

## Build and test

Requires a JDK 17 or later. There are no external dependencies.

```bash
mkdir -p build
javac --release 17 -d build src/main/java/*.java src/test/java/*.java
java -cp build IntervalIndexTest
```

Run the example with `java -cp build IntervalIndex`.

Tested locally using OpenJDK 21 with Java 17 source/target settings.
