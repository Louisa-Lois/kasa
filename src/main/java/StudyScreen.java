import java.util.ArrayList;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Study screen: pick a deck, see one card at a time, flip it, then say whether
 * you knew it.
 *
 * Spaced repetition is NOT done here. When the learner says "I knew it" or
 * "I missed it", this screen hands the card to ReviewScheduler.recordAnswer(),
 * which owns the five-box Leitner rules (Louisa-Lois's class). That keeps the
 * rules in ONE place.
 *
 * Like every screen, it implements Screen and gives the window a view in getView().
 * The cards are the same objects the DeckLibrary holds, so the new box and review
 * date are saved when the window closes (FlashcardApp saves through FileManager).
 */
public class StudyScreen implements Screen {

    private final DeckLibrary library;
    private final ReviewScheduler scheduler = new ReviewScheduler();

    // The chosen deck, its cards for this session, and where we are in them
    private Deck currentDeck;
    private List<Card> cards = new ArrayList<>();
    private int position = 0;
    private int knownCount = 0;

    // Parts of the screen that change while studying
    private Label progressLabel;
    private Label frontLabel;
    private Label backLabel;
    private Label feedbackLabel;
    private CheckBox allCardsBox;
    private Button flipButton;
    private Button knewButton;
    private Button missedButton;
    private Button nextButton;

    public StudyScreen(DeckLibrary library) {
        if (library == null) {
            throw new IllegalArgumentException("The Study screen needs a deck library.");
        }
        this.library = library;
    }

    @Override
    public Parent getView() {
        currentDeck = null;
        cards = new ArrayList<>();
        position = 0;
        knownCount = 0;

        Label title = new Label("Study");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        ComboBox<Deck> picker = new ComboBox<>(
                FXCollections.observableArrayList(library.getAllDecks()));
        picker.setPromptText("Choose a deck");
        picker.setPrefWidth(320);
        picker.setOnAction(event -> startDeck(picker.getValue()));

        allCardsBox = new CheckBox("Review all cards (ignore the schedule)");
        allCardsBox.setOnAction(event -> startDeck(picker.getValue()));

        progressLabel = new Label("");
        progressLabel.setStyle("-fx-text-fill: #777777; -fx-font-size: 13px;");

        frontLabel = new Label("Choose a deck to start");
        frontLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: bold;");
        frontLabel.setWrapText(true);

        backLabel = new Label("");
        backLabel.setStyle("-fx-font-size: 26px; -fx-text-fill: #8C2B3A;");
        backLabel.setWrapText(true);

        feedbackLabel = new Label("");
        feedbackLabel.setStyle("-fx-text-fill: #555555; -fx-font-size: 14px;");

        flipButton = new Button("Show answer");
        flipButton.setOnAction(event -> flip());

        knewButton = new Button("I knew it");
        knewButton.setOnAction(event -> record(true));

        missedButton = new Button("I missed it");
        missedButton.setOnAction(event -> record(false));

        nextButton = new Button("Next card");
        nextButton.setOnAction(event -> next());

        setAllButtonsDisabled();

        HBox buttons = new HBox(12, flipButton, knewButton, missedButton, nextButton);
        buttons.setAlignment(Pos.CENTER);

        VBox layout = new VBox(16, title, picker, allCardsBox, progressLabel,
                frontLabel, backLabel, buttons, feedbackLabel);
        layout.setAlignment(Pos.TOP_CENTER);
        layout.setPadding(new Insets(30));
        return layout;
    }

    /**
     * Called when a deck is picked, or the checkbox changes.
     * By default only the cards that are DUE today are studied (that is the point
     * of spaced repetition). The checkbox lets the learner study every card.
     */
    private void startDeck(Deck deck) {
        if (deck == null) {
            return;
        }
        currentDeck = deck;
        if (allCardsBox.isSelected()) {
            cards = deck.getShuffledCards();
        } else {
            cards = deck.getDueCards();
        }
        position = 0;
        knownCount = 0;
        showCurrentCard();
    }

    /** Shows the front of the card at the current position (or an end message). */
    private void showCurrentCard() {
        backLabel.setText("");
        feedbackLabel.setText("");
        setAllButtonsDisabled();

        if (cards.isEmpty()) {
            progressLabel.setText("");
            if (currentDeck.isEmpty()) {
                frontLabel.setText("This deck has no cards yet.");
            } else {
                frontLabel.setText("Nothing is due today in this deck.");
                feedbackLabel.setText("Tick \"Review all cards\" to study anyway.");
            }
            return;
        }
        if (position >= cards.size()) {
            progressLabel.setText("");
            frontLabel.setText("Finished! You knew " + knownCount + " of " + cards.size() + " cards.");
            return;
        }

        Card card = cards.get(position);
        progressLabel.setText("Card " + (position + 1) + " of " + cards.size());
        frontLabel.setText(card.getEnglish());
        flipButton.setDisable(false);
    }

    /** Shows the answer side of the current card and lets the learner say how it went. */
    private void flip() {
        Card card = cards.get(position);
        backLabel.setText(card.getTranslation());
        flipButton.setDisable(true);
        knewButton.setDisable(false);
        missedButton.setDisable(false);
    }

    /** Hands the answer to ReviewScheduler, which moves the card between boxes. */
    private void record(boolean correct) {
        Card card = cards.get(position);
        int newBox = scheduler.recordAnswer(card, correct);
        int days = scheduler.getIntervalDays(newBox);

        if (correct) {
            knownCount++;
        }
        feedbackLabel.setText((correct ? "Good! " : "No problem. ")
                + "This card is now in box " + newBox
                + " and comes back in " + days + (days == 1 ? " day." : " days."));

        knewButton.setDisable(true);
        missedButton.setDisable(true);
        nextButton.setDisable(false);
    }

    /** Moves to the next card. */
    private void next() {
        position++;
        showCurrentCard();
    }

    private void setAllButtonsDisabled() {
        flipButton.setDisable(true);
        knewButton.setDisable(true);
        missedButton.setDisable(true);
        nextButton.setDisable(true);
    }
}
