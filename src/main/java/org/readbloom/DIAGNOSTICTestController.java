package main.java.org.readbloom;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;

public class DIAGNOSTICTestController {

    @FXML private Button optBtn1;
    @FXML private Button optBtn2;
    @FXML private Button optBtn3;
    @FXML private Button optBtn4;
    @FXML private Button optBtn5;
    @FXML private Button NextButton;
    @FXML private Label timerLabel;
    @FXML private Label lessonIndicatorLabel;
    @FXML private Label mainPromptLabel;
    @FXML private Label passageLabel;
    @FXML private VBox startScreenPane;
    @FXML private ProgressBar ProgressBar;


    private Queue<DiagnosticQuestion> diagnosticQueue;
    private DiagnosticQuestion currentQuestion;
    private int selectedAnswer = -1;
    private int currentItem = 0;
    private int totalItemsForCurrentPart = 0;
    private static int currentPart = 1;
    private static ArrayList<Integer> userAnswers = new ArrayList<>();

    private static int vocabularyScore = 0;
    private static int sentenceScore = 0;
    private static int readingScore = 0;

    // 30-second timer for each item
    private Timeline timer;
    private int secondsRemaining = 30;
    private static final int SECONDS_PER_ITEM = 30;


    @FXML
    public void initialize() {
        diagnosticQueue = new LinkedList<>();
        passageLabel.setVisible(false);
        passageLabel.setManaged(false);
        optBtn5.setVisible(false);
        optBtn5.setManaged(false);
        diagnosticQueue = new LinkedList<>();
        defaultButtonStyle = optBtn1.getStyle();

        loadCurrentPart();
        loadQuestion();
    }

    public static class DiagnosticQuestion {
        private final String part;
        private final String passage;
        private final String question;
        private final String[] choices;
        private final int answerKey;

        public DiagnosticQuestion(
                String part,
                String passage,
                String question,
                String[] choices,
                int answerKey) {
            this.part = part;
            this.passage = passage;
            this.question = question;
            this.choices = choices;
            this.answerKey = answerKey;
        }
        public String getPart() {
            return part;
        }
        public String getPassage() {
            return passage;
        }
        public String getQuestion() {
            return question;
        }
        public String[] getChoices() {
            return choices;
        }
        public int getAnswerKey() {
            return answerKey;
        }
    }

    private void loadCurrentPart() {
        switch(currentPart) {
            case 1:
                loadPartOne();
                totalItemsForCurrentPart = 10;
                break;
            case 2:
                loadPartTwo();
                totalItemsForCurrentPart = 5;
                break;
            case 3:
                loadPartThree();
                totalItemsForCurrentPart = 10;
                break;
            case 4:
                loadPartFour();
                totalItemsForCurrentPart = 5;
                break;
        }
    }

    private void loadPartOne() {
        diagnosticQueue.clear();
        /**1**/diagnosticQueue.add(new DiagnosticQuestion("PART I", "", "What does the word 'enormous' mean?", new String[]{"tiny", "very large", "fast", "old"}, 1));
        /**2**/diagnosticQueue.add(new DiagnosticQuestion("PART I", "", "What does the word 'ancient' mean?", new String[]{"modern", "old", "bright", "clean"}, 1));
        /**3**/diagnosticQueue.add(new DiagnosticQuestion("PART I", "", "Choose the synonym of 'happy'.", new String[]{"angry", "joyful", "tired", "afraid"}, 1));
        /**4**/diagnosticQueue.add(new DiagnosticQuestion("PART I", "", "Choose the synonym of 'brave'.", new String[]{"courageous", "weak", "sad", "lazy"}, 0));
        /**5**/diagnosticQueue.add(new DiagnosticQuestion("PART I", "", "What does the word 'discover' mean?", new String[]{"lose", "hide", "find", "forget"}, 2));
        /**6**/diagnosticQueue.add(new DiagnosticQuestion("PART I", "", "Choose the antonym of 'easy'.", new String[]{"simple", "difficult", "helpful", "fun"}, 1));
        /**7**/diagnosticQueue.add(new DiagnosticQuestion("PART I", "", "What does the word 'fragile' mean?", new String[]{"strong", "breakable", "heavy", "large"}, 1));
        /**8**/diagnosticQueue.add(new DiagnosticQuestion("PART I", "", "Choose the synonym of 'intelligent'.", new String[]{"smart", "noisy", "quiet", "weak"}, 0));
        /**9**/diagnosticQueue.add(new DiagnosticQuestion("PART I", "", "What does 'generous' mean?", new String[]{"willing to share", "selfish", "angry", "careless"}, 0));
        /**10**/diagnosticQueue.add(new DiagnosticQuestion("PART I", "", "Choose the closest meaning of 'rapid'.", new String[]{"slow", "quick", "weak", "calm"}, 1));}

    private void loadPartTwo() {
        diagnosticQueue.clear();
        /***11***/ diagnosticQueue.add(new DiagnosticQuestion("PART II", "Maria was so hungry she could eat a horse.", "What does the sentence mean?", new String[]{"Maria wants to eat a horse.", "Maria is extremely hungry.", "Maria owns a horse.", "Maria likes animals."}, 1));
        /***12***/ diagnosticQueue.add(new DiagnosticQuestion("PART II", "The classroom was a zoo during recess.", "What does the sentence mean?", new String[]{"Animals entered the room.", "The classroom was noisy and chaotic.", "Students visited a zoo.", "There were cages inside."}, 1));
        /***13***/ diagnosticQueue.add(new DiagnosticQuestion("PART II", "The test was a piece of cake.", "What does the sentence mean?", new String[]{"The test involved cake.", "The test was easy.", "The test was difficult.", "The test was about baking."}, 1));
        /***14***/ diagnosticQueue.add(new DiagnosticQuestion("PART II", "John's backpack was full of books.", "What can be concluded?", new String[]{"John likes carrying empty bags.", "John may have many subjects.", "John hates books.", "John forgot his books."}, 1));
        /***15***/ diagnosticQueue.add(new DiagnosticQuestion("PART II", "The sun disappeared behind dark clouds.", "What will most likely happen?", new String[]{"It may rain.", "It will snow.", "It becomes summer.", "Nothing changes."}, 0));
    }

    private void loadPartThree() {
        diagnosticQueue.clear();
        String benPassage =
                "Ben walks to school every day. One morning, "
                        + "he noticed dark clouds in the sky. "
                        + "Before leaving, he packed an umbrella "
                        + "in his bag. At noon, heavy rain began "
                        + "to fall. While many students got wet, "
                        + "Ben stayed dry because he had prepared "
                        + "for the weather.";

        String readingPassage =
                "Reading regularly helps students improve "
                        + "vocabulary and comprehension. People "
                        + "who read often encounter new words and "
                        + "ideas. As a result, they become better "
                        + "at understanding information and "
                        + "expressing their thoughts.";

        // QUESTIONS 16-25
        /***16***/ diagnosticQueue.add(new DiagnosticQuestion("PART III", benPassage, "What is the main idea?", new String[]{"Ben likes school.", "Ben prepared for rainy weather.", "Ben walks slowly.", "Rain is dangerous."}, 1));
        /***17***/ diagnosticQueue.add(new DiagnosticQuestion("PART III", benPassage, "Why did Ben bring an umbrella?", new String[]{"He saw dark clouds.", "He wanted shade.", "He forgot his raincoat.", "His friend told him to."}, 0));
        /***18***/ diagnosticQueue.add(new DiagnosticQuestion("PART III", benPassage, "What happened at noon?", new String[]{"The sun appeared.", "It rained heavily.", "Ben went home.", "School ended."}, 1));
        /***19***/ diagnosticQueue.add(new DiagnosticQuestion("PART III", benPassage, "Why did Ben stay dry?", new String[]{"He ran home.", "He borrowed an umbrella.", "He was prepared.", "He stayed indoors."}, 2));
        /***20***/ diagnosticQueue.add(new DiagnosticQuestion("PART III", benPassage, "What can be inferred?", new String[]{"Ben plans ahead.", "Ben dislikes weather.", "Ben never walks.", "Ben forgot his umbrella."}, 0));
        /***21***/ diagnosticQueue.add(new DiagnosticQuestion("PART III", readingPassage, "What is the passage mainly about?", new String[]{"Sports", "Reading benefits", "Technology", "Travel"}, 1));
        /***22***/ diagnosticQueue.add(new DiagnosticQuestion("PART III", readingPassage, "Reading helps improve:", new String[]{"Vocabulary and comprehension", "Height and weight", "Drawing skills only", "Athletic ability"}, 0));
        /***23***/ diagnosticQueue.add(new DiagnosticQuestion("PART III", readingPassage, "According to the passage, readers encounter:", new String[]{"New words and ideas", "Fewer books", "Less information", "More confusion"}, 0));
        /***24***/ diagnosticQueue.add(new DiagnosticQuestion("PART III", readingPassage, "What is the author's purpose?", new String[]{"To entertain", "To inform", "To advertise", "To persuade readers to stop reading"}, 1));
        /***25***/ diagnosticQueue.add(new DiagnosticQuestion("PART III", readingPassage, "What can be inferred?", new String[]{"Reading supports learning.", "Reading is useless.", "Reading decreases vocabulary.", "Reading wastes time."}, 0));
    }

    private void loadPartFour() {
        diagnosticQueue.clear();
        // QUESTIONS 26-30
        /***26***/ diagnosticQueue.add(new DiagnosticQuestion("PART IV", "", "I reread when I do not understand.", new String[]{"Never", "Rarely", "Sometimes", "Often", "Always"}, -1));
        /***27***/ diagnosticQueue.add(new DiagnosticQuestion("PART IV", "", "I look for clues to understand unfamiliar words.", new String[]{"Never", "Rarely", "Sometimes", "Often", "Always"}, -1));
        /***28***/ diagnosticQueue.add(new DiagnosticQuestion("PART IV", "", "I ask questions while reading.", new String[]{"Never", "Rarely", "Sometimes", "Often", "Always"}, -1));
        /***29***/ diagnosticQueue.add(new DiagnosticQuestion("PART IV", "", "I summarize what I read.", new String[]{"Never", "Rarely", "Sometimes", "Often", "Always"}, -1));
        /***30***/ diagnosticQueue.add(new DiagnosticQuestion("PART IV", "", "I enjoy reading stories and articles.", new String[]{"Never", "Rarely", "Sometimes", "Often", "Always"}, -1));
    }

    private void loadQuestion() {
        resetButtonColors();

        if(diagnosticQueue.isEmpty()) {
            finishCurrentPart();
            return;
        }

        currentQuestion = diagnosticQueue.poll();
        currentItem++;
        lessonIndicatorLabel.setText("Part " + currentPart + " of 4 (Item " + currentItem + "/" + totalItemsForCurrentPart + ")"
        );
        if (currentQuestion.getPart().equals("PART II")) {
            passageLabel.setVisible(true);
            passageLabel.setManaged(true);
            passageLabel.setText(currentQuestion.getPassage());
            // Short sentence only
            passageLabel.setPrefHeight(50);
            passageLabel.setMinHeight(50);
            passageLabel.setMaxHeight(50);
            mainPromptLabel.setPrefHeight(50);
            mainPromptLabel.setMinHeight(50);
            mainPromptLabel.setMaxHeight(50);
        }
        else if (currentQuestion.getPart().equals("PART III")) {
            passageLabel.setVisible(true);
            passageLabel.setManaged(true);
            passageLabel.setText(currentQuestion.getPassage());
            // Long reading passage
            mainPromptLabel.setPrefHeight(60);
            mainPromptLabel.setMinHeight(60);
            mainPromptLabel.setMaxHeight(60);
        }
        else {
            passageLabel.setVisible(false);
            passageLabel.setManaged(false);
            passageLabel.setText("");

        }

        mainPromptLabel.setText(currentQuestion.getQuestion());
        String[] choices = currentQuestion.getChoices();

        optBtn1.setText(choices[0]);
        optBtn2.setText(choices[1]);
        optBtn3.setText(choices[2]);
        optBtn4.setText(choices[3]);

        if(currentQuestion.getPart().equals("PART IV")) {
            optBtn5.setVisible(true);
            optBtn5.setManaged(true);
            optBtn5.setText(choices[4]);
        } else {
            optBtn5.setVisible(false);
            optBtn5.setManaged(false);
        }
        ProgressBar.setProgress((double) currentItem / totalItemsForCurrentPart
        );

        // Start the 30-second timer for this item
        startTaskTimer();
    }

    private void resetButtonColors() {
        optBtn1.setStyle(defaultButtonStyle);
        optBtn2.setStyle(defaultButtonStyle);
        optBtn3.setStyle(defaultButtonStyle);
        optBtn4.setStyle(defaultButtonStyle);
        optBtn5.setStyle(defaultButtonStyle);
    }

    private String defaultButtonStyle;

    @FXML private void optBtn1Clicked() {
        selectedAnswer = 0;
        resetButtonColors();
        optBtn1.setStyle(defaultButtonStyle + "-fx-background-color: #7CB518;");}
    @FXML private void optBtn2Clicked() {
        selectedAnswer = 1;
        resetButtonColors();
        optBtn2.setStyle(defaultButtonStyle + "-fx-background-color: #7CB518;");}
    @FXML private void optBtn3Clicked() {
        selectedAnswer = 2;
        resetButtonColors();
        optBtn3.setStyle(defaultButtonStyle + "-fx-background-color: #7CB518;");}
    @FXML private void optBtn4Clicked() {
        selectedAnswer = 3;
        resetButtonColors();
        optBtn4.setStyle(defaultButtonStyle + "-fx-background-color: #7CB518;");}
    @FXML private void optBtn5Clicked() {
        selectedAnswer = 4;
        resetButtonColors();
        optBtn5.setStyle(defaultButtonStyle + "-fx-background-color: #7CB518;");}

    @FXML private void nextQuestion() {
        if (selectedAnswer == -1) {
            System.out.println("Please select an answer.");
            return;
        }
        stopTaskTimer();
        NextButton.setText("Next");
        userAnswers.add(selectedAnswer);
        checkAnswer();
        selectedAnswer = -1;
        loadQuestion();
    }

    private void checkAnswer() {
        if(currentQuestion.getAnswerKey() == -1) {
            return;
        }
        if(selectedAnswer ==
                currentQuestion.getAnswerKey()) {
            switch(currentPart) {
                case 1:
                    vocabularyScore++;
                    break;
                case 2:
                    sentenceScore++;
                    break;
                case 3:
                    readingScore++;
                    break;
            }
        }
    }

    private void finishCurrentPart() {
        stopTaskTimer();
        if (currentPart >= 4) {
            finishDiagnostic();
            return;
        }
        currentPart++;
        try {Parent root = FXMLLoader.load(getClass().getResource("/org/readbloom/DIAGNOSTIC_Instructions.fxml"));
            Stage stage = (Stage) NextButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException exception) {exception.printStackTrace();
            NextButton.setText("Unable to open the next part");
        }
    }

    private void finishDiagnostic() {
        stopTaskTimer();
        int totalScore = vocabularyScore + sentenceScore + readingScore;
        System.out.println("Vocabulary Score: " + vocabularyScore);
        System.out.println("Sentence Score: " + sentenceScore);
        System.out.println("Reading Score: " + readingScore);
        System.out.println("Total Score: " + totalScore);
        System.out.println("User Answers: " + userAnswers);

        // ---- Save diagnostic results + badges to the JSON file ----
        // Percentage based on the 25 scorable items
        // (Part I: 10 + Part II: 5 + Part III: 10)
        int percentage = (int) Math.round(
                totalScore * 100.0 / 25.0
        );

        determineBadge(percentage);

        ArrayList<String> earnedBadges = new ArrayList<>();
        earnedBadges.add(earnedBadge);

        System.out.println("Percentage: " + percentage + "%");
        System.out.println("Badge Earned: " + earnedBadge);

        LogInController.User user =
                LogInController.getCurrentUser();

        if (user != null) {

            boolean saved =
                    AccountManager.saveDiagnosticResult(
                            user.studentID(),
                            user.name(),
                            vocabularyScore,
                            sentenceScore,
                            readingScore,
                            earnedBadges,
                            badgeImagePath
                    );

            if (saved) {
                System.out.println(
                        "Diagnostic result and badges saved for "
                                + user.name()
                );
            } else {
                System.out.println(
                        "Account not found in the JSON file."
                );
            }
        } else {
            System.out.println(
                    "No logged-in user found. Result not saved."
            );
        }
        // -------------------------------------------------------------

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/readbloom/Results.fxml")
            );
            Parent root = loader.load();
            ResultsController resultsController = loader.getController();
            resultsController.displayResults(
                    vocabularyScore,
                    sentenceScore,
                    readingScore,
                    totalScore
            );
            Stage stage = (Stage) NextButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException exception) {
            exception.printStackTrace();
            NextButton.setText("Unable to open results");
        }
    }

    /**
     * Starts a fresh 30-second countdown
     * for the current item.
     */
    private void startTaskTimer() {
        secondsRemaining = SECONDS_PER_ITEM;

        if (timer != null) {
            timer.stop();
        }

        timerLabel.setText("Time: " + secondsRemaining + "s");

        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            secondsRemaining--;
            timerLabel.setText("Time: " + secondsRemaining + "s");

            if (secondsRemaining <= 0) {
                // Time is up -> stop and go to the next item
                timer.stop();
                System.out.println("Time's up! Moving to the next item.");
                userAnswers.add(-1);   // -1 = unanswered
                selectedAnswer = -1;
                loadQuestion();
            }
        }));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
    }

    /** Stops the countdown (called on Next / part change / finish). */
    private void stopTaskTimer() {
        if (timer != null) {
            timer.stop();
        }
    }

    // Badge determined from the diagnostic percentage
    private String earnedBadge = "";
    private String badgeImagePath = "";

    private void determineBadge(int percentage) {

        if (percentage < 50) {
            earnedBadge = "Seedling Badge";
            badgeImagePath = "src/Pictures/Seedling.png";
        } else if (percentage < 70) {
            earnedBadge = "Sprout Badge";
            badgeImagePath = "src/Pictures/Sprout.png";
        } else if (percentage < 90) {
            earnedBadge = "Blooming Reader Badge";
            badgeImagePath = "src/Pictures/BloomingReader.png";
        } else {
            earnedBadge = "Read Bloom Master Badge";
            badgeImagePath = "src/Pictures/Master.png";
        }
    }
}
