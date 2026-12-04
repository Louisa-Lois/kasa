# Collections, and why each one

Every collection in Kasa was picked for the question it has to answer most
often. "n" below means the number of cards or decks involved.

| Where | Collection | Why this one |
|---|---|---|
| `DeckLibrary.decks` | `LinkedHashMap<String, Deck>` | Decks are looked up by name constantly. A map finds one in O(1) instead of scanning a list in O(n). The linked version also remembers insertion order, so decks always display in the same order. It costs a little extra memory for the links, which is worth it here. |
| `Deck.cards` | `ArrayList<Card>` | Order matters for display, and the Matching question picks cards by index, which is O(1) in an ArrayList. Cards are added far more often than removed from the middle. |
| `ReviewScheduler.queue` | `PriorityQueue<Card>` (soonest review date, then lowest box) | The question asked most is "which card is due soonest?". `peek()` answers it in O(1), and putting a card back after an answer is O(log n). Re-sorting a list after every answer would be O(n log n). A PriorityQueue does not notice when a card's date changes, so `recordAnswer` removes the card before changing it and adds it back afterwards. |
| `QuizSession.pending` | `ArrayDeque<Question>` | Questions are taken from the front, and a missed question goes back on the end for a second try. ArrayDeque does both in O(1). Taking from the front of an ArrayList is O(n), because every other element shifts. |
| `QuizSession.retries` | identity-based `Set<Question>` | Marks which questions are second tries. Two questions are never "equal" to each other, so the set compares by identity, and checking membership is O(1). |
| `ScoreTracker.missCounts` | `IdentityHashMap<Card, Integer>` | Counts how often each card was missed in O(1). `Card.equals()` compares text, so a normal HashMap would merge two separate cards that read "water / nsuo". An IdentityHashMap compares with `==`, so each card keeps its own count. |
| `ScoreTracker.missedInOrder` | `ArrayList<Card>` | An IdentityHashMap has no order, so this list remembers the order cards were first missed, which keeps the on-screen list stable. |
| `ReviewScheduler.INTERVAL_DAYS` | `int[]` `{1, 2, 4, 8, 16}` | Fixed size and indexed by box number, so a plain array is the simplest and fastest choice. |
| `MatchingQuestion.options`, `Phrase.getTranslationWords()` | `ArrayList<String>` | Short lists that are shuffled or read by position. |

## Considered for later

- **`Deck.getDueCards()`** still scans every card and sorts the due ones, which
  is O(n log n). It could reuse the PriorityQueue approach from
  `ReviewScheduler`. With around 50 cards there is no measurable difference,
  but the queue stays fast as decks grow.
- **An `EnumMap<Language, List<Deck>>`** in `DeckLibrary`, alongside the name
  map. The four languages are fixed, so an EnumMap is backed by a small array
  and needs no hashing at all.
