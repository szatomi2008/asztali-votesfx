# VotesFX 2.0

JavaFX application that shows voter records in a table, filters them and summarizes the displayed rows.

## Running

```bash
./mvnw javafx:run
./mvnw test
```

## How filtering works

The 120 records are wrapped in a `FilteredList`, and a `SortedList` on top of it feeds the table.
`Apply` builds one predicate (`VoteFilter`) from all filters, combined with AND:

- name: case-insensitive, trimmed, matched against the full name in both orders
- party: `All`, `TISZA`, `FIDESZ` or `Mi Hazánk`
- birthday: optional, inclusive `From` and `To`

A reversed or unreadable date range shows an error and leaves the previous filter in place.
`Reset` restores the default controls and all records.

## How the summary works

`VoteSummary` is calculated from the displayed rows after `Apply` and `Reset`:
row count, count and percentage per party (one decimal), average (rounded), youngest and oldest age
as of today, and the most common town. On a tie the town met first in table order wins.

## Test cases (`VotesTest`)

initial state, name only, party only, one-sided and two-sided date ranges, combined filters,
reversed range, summary values, empty result.
