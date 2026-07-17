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

## Notes on design decisions

- **No external JSON library.** This environment has no access to a Maven
  repository, so persistence is built on a small hand-rolled JSON
  reader/writer (`utils/JsonUtil.java`) rather than vendoring a jar that
  couldn't be fetched. It only needs to round-trip the plain structures
  this project builds - it isn't a general-purpose library.
- **Demo/screenshot driver.** `tools/com/miva/slcas/tools/ScreenshotDriver.java`
  is a build-time helper used only to capture the screenshots in this
  submission by driving the real GUI with `java.awt.Robot`. It is not part
  of the application itself and doesn't need to be graded - it's included
  for transparency about how the screenshots were produced.
