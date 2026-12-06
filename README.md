# PROG2004 Assessment 2 — Theme Park Attraction & Visitor System

A Java backbone for a theme park attraction and visitor management system.
There is no UI or menu: `AssignmentTwo.main` builds objects and exercises their
behaviour in a short scripted simulation, printing clear messages to the console.

## How to run

```bash
mkdir -p out
javac -d out src/*.java
java -cp out AssignmentTwo
```

Or run the helper script:

```bash
./run.sh
```

## Source files

| File | Responsibility |
|---|---|
| `AssignmentTwo` | Main class; scripted demonstration split into eight parts |
| `Staff` | Park staff member: ID, name, age, role; carries out inspections |
| `Visitor` | Visitor: ID, name, age, ticket type; `Comparable` by age; equality by ID |
| `Inspectable` | Contract for anything staff can inspect (ride, toilet, ...) |
| `Attraction` | Abstract shared backbone: waiting line, history, operator, cycles |
| `Ride` | Ride: does not run to an empty queue; inspectable |
| `Show` | Show: performs to an empty house; not inspectable |
| `Toilet` | Non-attraction facility that implements `Inspectable` |
| `ParkManager` | Holds attractions in a HashMap; reports seats and distinct visitors |
| `ParkBackup` | Comma-separated text file backup and restore, with error handling |
| `ConcurrentParkRunner` | Thread-pool concurrent run; atomic park-wide total |

## Eight parts demonstrated in main

1. **People modelling** — Staff and Visitor objects, details printed, visitors sorted by age.
2. **Attraction family** — Ride, Show, Toilet; operator assigned/removed; inspection closes and reopens.
3. **Waiting line** — FIFO queue: join, serve next, display the line.
4. **Visit history** — record, check contains, count; order by age and by name then age.
5. **Operating an attraction** — cycles take a batch into history; ride refuses with no operator / empty queue / closed; show runs to an empty house.
6. **Managing the park** — lookup by ID via HashMap; seats per attraction; distinct visitors via HashSet.
7. **Backup and restore** — save to text file, restore into a fresh park; missing/corrupted files handled gracefully.
8. **Concurrency** — attractions run concurrently on a thread pool; wait for all to finish; atomic total.

## Collections and why they fit

- **`LinkedList` as `Queue`** — waiting line: FIFO, no fixed cap.
- **`ArrayList`** — history: grows as served, repeats allowed.
- **`HashMap`** — attraction ID → attraction, single-step lookup.
- **`HashSet`** — distinct visitors across the day, duplicates removed.
- **`Comparator`** — history ordered by name then age, independent of the age natural ordering.

## Four OOP pillars

- **Encapsulation** — fields are private and validated in constructors; accessed through getters.
- **Inheritance** — `Ride` and `Show` extend the abstract `Attraction` and reuse its shared state.
- **Polymorphism** — attractions held as the parent type; each supplies its own cycle rule and action.
- **Abstraction** — `Attraction` is abstract with shared machinery; `Inspectable` is a reusable contract for unrelated types.
