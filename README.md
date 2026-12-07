# PROG2004 Assessment 2 - Theme Park

Student: 25258541
Unit: PROG2004 Object Oriented Programming, Assessment 2 (Modules 3-6)
Project name: `A2-25258541`

## What this is

A Java model of a theme park, as the brief describes: staff inspect and operate
rides and shows, visitors wait in a line, an attraction serves a cycle of
visitors and records them in its history, the park finds attractions by
identifier, the whole park can be saved to a text file and read back, and
several attractions can run cycles at the same time and still add to one honest
park total.

There is no graphical interface and no database, as the brief requires. The
program creates objects and exercises their behaviour in
`AssignmentTwo.main`, which is split into eight commented sections, one for each
part of the brief, and prints a scripted demonstration to the console.

## How to compile and run

Requires a JDK (developed and tested with JDK 21).

```
javac -d bin src/*.java
java -cp bin AssignmentTwo
```

On Windows the same two commands are

```
javac -d bin src\*.java
java -cp bin AssignmentTwo
```

or just double-click `run-A2.bat`, which compiles and then runs the program.
`console-output.txt` is the complete output of one run and is kept in the
repository as evidence of the demonstration. Running the program also writes
`park-backup.txt` (the successful backup) and `park-backup-damaged.txt` (the
deliberately broken file), so those two files are evidence too.

### Running it in Visual Studio Code

1. Open the `A2-25258541` folder itself in VS Code (File > Open Folder), not a
   parent folder.
2. Install the "Extension Pack for Java" (Microsoft).
3. Open `src/AssignmentTwo.java` and press `F5`. The included
   `.vscode/launch.json` starts `AssignmentTwo` with the working folder set to
   the project root, so the two text files are written inside the project.

## Project layout

```
A2-25258541/
  src/                    all source files (default package, no package declaration)
    AssignmentTwo.java    the demonstration program (main), eight commented sections
    Person.java           abstract: numeric ID, name, age, all validated and final
    Staff.java            a person with a role, who can inspect anything Inspectable
    Visitor.java          a person with a ticket and a height, ordered by age
    VisitorNameComparator.java  a second order: by name, then height
    Inspectable.java      the interface a ride and a toilet both honour
    Attraction.java       abstract: line, history, operator, cycles, runCycle template
    Ride.java             an attraction that must be open and has someone waiting
    Show.java             an attraction that also runs to an empty house
    Toilet.java           a facility with no common ancestor, only Inspectable
    Park.java             Map of attractions by ID, Set of distinct visitors
    ParkStorage.java      save and load the park as comma separated text
    VisitorTally.java     the park total, updated by several threads
    AttractionLoop.java   Runnable: runs the cycles of one attraction
  docs/design-notes-zh.md   the Chinese design notes (why the code is written this way)
  docs/design-notes-zh.docx the same notes as a Word document
  README.md               this file
  run-A2.bat              compile and run
  console-output.txt      the output of one run
  park-backup.txt         written by part 7 of the demonstration
  park-backup-damaged.txt written by part 7 of the demonstration
  .gitignore              repository only
```

The zip is `A2-25258541.zip`: one top-level folder holding `src/` (fourteen
`.java` files), this `README.md`, `docs/design-notes-zh.md`,
`docs/design-notes-zh.docx` and `run-A2.bat`.

## Design and the reasoning behind it

**People (Part 1).** `Person` is abstract because the park never holds a generic
person: it holds staff and visitors, and both share the identifier, the name and
the age, so those three fields, their validation and the shared part of
`toString()` are written once. Every field is `private final`, so a person
cannot be changed after creation and no setter can ever put an object into an
invalid state; the constructor throws `IllegalArgumentException` for an
identifier that is not numbers only, a blank name, an age outside 0-130, or a
name containing a comma (the backup file is comma separated, so a comma in a
name would break it - refusing it at the door keeps saving and loading
symmetrical). A name with a comma is rejected rather than silently rewritten,
because quietly changing the data is worse than refusing it.

`Staff` adds a role, and `performInspection` takes an `Inspectable` rather than a
`Ride`, which is the whole point of part 2. `Visitor` adds a ticket and a height
and implements `Comparable<Visitor>`, ordered by age and then by identifier so
the order is total and stable. Two visitors are the same person when their
identifiers match: `equals`/`hashCode` are by ID, which is what lets
`historyContains` recognise a different object for the same visitor and what
lets the park count a visitor once in a `HashSet`.

**Attractions (Part 2).** `Attraction` is the abstract base class: it owns the
identifier, the name, the seats per cycle, the waiting line, the history, the
operator and the cycle counter, and it declares two things it cannot know:
`getKind()` and `isReadyToRun()`. It is abstract because a "generic attraction"
does not exist and a ride and a show answer "may I run now?" differently.

`Ride` extends it and implements `Inspectable`: a ride must be closed while it is
inspected and record the outcome. `Show` extends it but does not implement
`Inspectable`, because a performance has nothing to inspect - that difference is
deliberate, not an omission. `Toilet` shares no ancestor with either; it is a
facility, so it only implements `Inspectable`. That is what the interface is
for: `Staff.performInspection(Inspectable, String)` closes the target, records
the outcome and reopens it, and the same call works for a roller coaster and a
toilet block. In `AssignmentTwo` an array of `Inspectable` is walked with one
loop, which is polymorphism through an interface with no common superclass
involved.

**The waiting line (Part 3).** The line is a `Queue<Visitor>` held in a
`LinkedList`, used only through the `Queue` interface: `add` puts a visitor at
the back, `poll` takes the one at the front, and the line has no maximum size.
`displayLine` walks the queue in line order. A `LinkedList` is the right choice
because a queue only ever touches both ends, and it needs no cap.

**The history (Part 4).** The history is a `List<Visitor>` held in an
`ArrayList`, in the order the seats were served. The same visitor may appear
more than once on purpose: the list records seats, not people, so a visitor who
rides twice has two entries. `historyContains` uses `List.contains`, which uses
`Visitor.equals`, so a fresh object for the same person is found. Two orders are
offered over the same data: `displayHistoryByAge` sorts a copy with
`Visitor.compareTo`, and `displayHistoryByName` sorts a copy with
`VisitorNameComparator` (name ignoring case, then height, then identifier).
Sorting a copy means neither order disturbs the recorded order or the other
order.

**Running a cycle (Part 5).** `Attraction.runCycle()` is `final` and is the
template: check that an operator is assigned, ask the subclass `isReadyToRun()`,
take `Math.min(seatsPerCycle, waitingLine.size())` visitors from the front,
record them, count the cycle, and add them to the shared tally when one is
shared. `Ride.isReadyToRun()` refuses when the ride is closed and when nobody is
waiting, and it prints why, so a refused cycle is never silent.
`Show.isReadyToRun()` always says yes: a performance with an empty house is
still a cycle, which is exactly what the brief asks for. The rule is the only
thing that differs between the two subclasses, and because `runCycle` is final
no subclass can forget the operator check or the history.

**The park (Part 6).** The attractions are a `Map<String, Attraction>` - a
`LinkedHashMap`, which is a `HashMap` that also keeps insertion order - so
finding an attraction is one hash lookup instead of a walk, and the same ID
cannot be registered twice. `reportSeats` prints the seats per cycle of every
attraction. `getDistinctVisitors` collects every history into a
`HashSet<Visitor>`: a visitor who rode three attractions is one element,
because equality is by identifier, and `getDistinctVisitorCount` returns its
size.

**Backup and restore (Part 7).** `ParkStorage` writes plain text, one record per
line, comma separated, each line starting with its type (`PARK`, `ATTRACTION`,
`CLOSED`, `OPERATOR`, `LINE`, `HISTORY`). One record per line keeps the file
readable and means a single damaged line loses only that line. Both directions
use try with resources, so the file is closed even after an exception. Saving
reports success or the reason it failed. Loading never throws out of the class:
a missing file is reported and an empty park is returned; a line with too few
fields, a field that is not a number, an unknown record type or a record for an
attraction that has not been read yet is reported with its line number and
skipped, and the rest of the park is still restored. Restoring creates `Ride`
and `Show` objects with their seats, cycles, operator, waiting line, history,
performers, and even keeps a ride that was closed when the backup was taken
closed, so the restored state is not quietly different from the saved one.

**Concurrency (Part 8).** `AttractionLoop` implements `Runnable` and runs a
number of cycles on one attraction, with a short `Thread.sleep` between cycles
so the thread pool actually switches between the tasks and the interleaving is
visible. `AssignmentTwo` submits three tasks to
`Executors.newFixedThreadPool(2)`, calls `shutdown()`, waits with
`awaitTermination`, and then checks its work: the seats counted from the three
attractions must equal the total that came out of the shared `VisitorTally`. The
tally updates with `synchronized` methods, so the read-modify-write of the
counter cannot be lost when two threads add at the same time. An interrupted
task sets the interrupt flag again and stops politely instead of swallowing the
exception.

## Staying inside the material taught in Modules 3-6

The brief allows only what the unit has taught. The code uses inheritance,
abstract classes, interfaces, polymorphism, `Queue`/`LinkedList`, `List`/
`ArrayList`, `Map`/`LinkedHashMap`, `Set`/`HashSet`, `Comparable`, `Comparator`,
`Collections.sort`, `try`/`catch`/`finally` with try with resources,
`FileReader`/`FileWriter`/`BufferedReader`/`PrintWriter`, `Thread`/`Runnable`,
`Thread.sleep`, `ExecutorService`, `Executors` and `synchronized`.

Four things were deliberately not used, because a later module teaches them or
because the unit never showed them: packages (every file stays in the default
package, as in the unit's examples), `Stream`/lambda expressions, `record`
classes, and any database or JSON library. `String.split` and
`Integer.parseInt` are used, as taught with exception handling, and every
external dependency is the Java standard library.

## Mapping to the eight parts

| Part | Requirement | Where |
| --- | --- | --- |
| 1 | People, staff, visitors, ordering, immutability | `Person.java`, `Staff.java`, `Visitor.java`, `AssignmentTwo.demoPeople` |
| 2 | Attraction hierarchy, interface, inspection | `Attraction.java`, `Ride.java`, `Show.java`, `Toilet.java`, `Inspectable.java`, `AssignmentTwo.demoAttractions` |
| 3 | Waiting line, first in first out | `Attraction` (the `Queue`), `AssignmentTwo.demoWaitingLine` |
| 4 | History, two orders | `Attraction` (the `List`), `VisitorNameComparator.java`, `AssignmentTwo.demoHistory` |
| 5 | One cycle, seats per cycle, cycles run | `Attraction.runCycle`, `Ride.isReadyToRun`, `Show.isReadyToRun`, `AssignmentTwo.demoOperating` |
| 6 | Park by ID, seats, distinct visitors | `Park.java`, `AssignmentTwo.demoParkLookup` |
| 7 | Backup and restore, error handling | `ParkStorage.java`, `AssignmentTwo.demoBackup` |
| 8 | Several attractions at once, shared total | `AttractionLoop.java`, `VisitorTally.java`, `AssignmentTwo.demoConcurrency` |

