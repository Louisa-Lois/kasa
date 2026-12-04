# Kasa

A desktop flashcard trainer for Twi, Ewe, Ga and Swahili, built for CS 213
Object-Oriented Programming at Ashesi University by Group B12.

Kasa helps students at Ashesi University learn everyday words and phrases in
each other's languages, so Ghanaian and international students can meet each
other halfway.

## Team

| Member | Part they own |
|---|---|
| Josephine Yeboah-Kodie | Cards and decks |
| Emmanuel Tayviah | Question types |
| Louisa-Lois Adjoka | Quiz, scoring and spaced repetition |
| Gerald Boateng Boaitey | Saving, loading and the main window |

## Running it

Requires **JDK 21** or later and **Maven** (IntelliJ IDEA has Maven built in).
JavaFX 21 and JUnit 5 are downloaded automatically by Maven from `pom.xml`.

### From the command line

```
mvn javafx:run     # start the app (main class: Launcher)
mvn test           # run the JUnit tests in src/test/java
```

### From IntelliJ IDEA

1. File > Open, choose `pom.xml`, and open it as a project.
2. Wait for Maven to finish downloading dependencies.
3. Run `Launcher` (in `src/main/java`) to start the app.
4. Right-click `src/test/java` > Run 'All Tests' for the JUnit tests.

### The other test programs

Some classes are tested by plain programs with a `main` method that print
PASS or FAIL for each check. Run each one like any Java class (right-click >
Run in IntelliJ):

| Test program | What it checks |
|---|---|
| `CardsAndDecksDemo` | Cards, decks, answer matching, save and load |
| `FileManagerTest` | Loading and saving through the file manager |
| `QuizSessionTest` | Building questions, grading, second tries |
| `ReviewSchedulerTest` | Leitner boxes, intervals, the review queue |
| `ScoreTrackerTest` | Score, accuracy, streaks, missed cards |
| `QuizScreenTest`, `ProgressScreenTest`, `SettingsScreenTest` | Screen logic |

### Sample data

On first run, if there is no `decks.txt` in the working folder, the app loads
its built-in sample decks (Twi, Ewe, Ga and Swahili, 46 cards). A saved copy
is in `sample_data/decks.txt`; copy it into the project folder as `decks.txt`
to start from it. The file is plain UTF-8 text, one line per deck or card,
with fields separated by `|`.

Everything must be UTF-8, or ɛ, ɔ, ŋ, ƒ and ɖ corrupt. Set your editor to
UTF-8 as well. If the Windows console prints `?` instead of ɛ, that is the
console font rather than the data.

## UML

The final class diagram is in `UML/Kasa_ClassDiagram.png`, with an editable
copy in `UML/Kasa_ClassDiagram.drawio` (open it at app.diagrams.net).

## Branches

`main` always compiles. Everything else is a short branch named
`<name>/<what-it-does>`, merged through a reviewed pull request.
