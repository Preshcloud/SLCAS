# Smart Library Circulation & Automation System (SLCAS)

COS 202 lab project - a Java Swing desktop application for managing a
university library's catalogue, borrowing/return workflow, and admin
reporting.

## Requirements

- JDK 17 or later (built and tested against OpenJDK 21)
- No external libraries or build tool required - it compiles with plain `javac`.

## Project layout

```
src/com/miva/slcas/
  App.java                 entry point
  model/                   LibraryItem hierarchy, UserAccount, LibraryDatabase
  controller/               LibraryManager, BorrowController, SearchEngine, SortEngine
  gui/                      MainWindow and the four tab panels
  utils/                    IDGenerator, FileHandler, JsonUtil, MostFrequentCache
data/                       items.json / users.json are written here at runtime
diagram/                    UML class diagram (source + rendered image)
report/                     project report (Word document)
screenshots/                GUI screenshots
```

## Build

```
javac -d out $(find src -name "*.java")
```

## Run

```
java -cp out com.miva.slcas.App
```

The first run seeds a small demo catalogue (a few books, magazines, and
journals, plus three demo users) since no `data/items.json` exists yet.
After that, the app loads and saves to `data/items.json` and
`data/users.json` automatically (File > Save Data, or on exit).

