package main.java.org.readbloom;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import javafx.scene.control.Label;

import java.io.File;
import java.util.Objects;
import javafx.stage.Stage;
import java.io.IOException;


public class ResultsController {

    @FXML ImageView BadgeImage;
    @FXML Label BloomBeeMessage;
    @FXML Label PartOneScore;
    @FXML Label PartTwoScore;
    @FXML Label PartThreeScore;
    @FXML Label PartFourScore;
    @FXML ProgressIndicator GenAv;
    @FXML private Button ContinueButton;
    @FXML private ImageView Blombee;


    private String earnedBadge;
    private String badgeImagePath;

    /*
     * false = the user is currently viewing the scores.
     * true  = the user is currently viewing the badge
     *         and the congratulations message.
     */
    private boolean badgeIsDisplayed = false;

    /*
     * false = the congratulations message is shown.
     * true  = the badge level explanation is shown.
     */
    private boolean levelMessageShown = false;

    @FXML
    public void initialize() {

        File file3 = new File("src/Pictures/BLOOMBEE(envelope).png");
        Image image3 = new Image(file3.toURI().toString());
        Blombee.setImage(image3);

        // Badge and BloomBee message are hidden at first.
        BadgeImage.setVisible(false);
        BadgeImage.setManaged(false);

//        BloomBeeMessage.setVisible(true);
//        BloomBeeMessage.setManaged(true);

        // Score information is visible at first.
        setScoresVisible(true);

        ContinueButton.setText("Continue");
    }

    public void displayResults(
            int vocabularyScore,
            int sentenceScore,
            int readingScore,
            int totalScore
    ) {

        // Parts I, II, and III contain 25 graded questions.
        int totalGradedItems = 25;
        double generalAverage = (double) totalScore / totalGradedItems;
        int percentage = (int) Math.round(generalAverage * 100);

        // DISPLAY EACH PART'S SCORE
        PartOneScore.setText("PART I: " + vocabularyScore + " / 10");
        PartTwoScore.setText("PART II: " + sentenceScore + " / 5");
        PartThreeScore.setText("PART III: " + readingScore + " / 10");

        /*
         * Part IV is a reading-habits questionnaire.
         * There is no correct or incorrect score for Part IV
         * in your current diagnostic controller.
         */
        PartFourScore.setText("PART IV: DONE");

        // DISPLAY THE GENERAL AVERAGE
        GenAv.setProgress(generalAverage);

        // Progress circle color
        GenAv.setStyle("-fx-progress-color: #FF681E;");

        // Determine the user's level and badge.
        determineBadge(percentage);

        DashBoardController.storeDiagnosticResult(
                vocabularyScore,
                sentenceScore,
                readingScore,
                totalScore,
                earnedBadge);
    }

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

    @FXML
    private void continueButtonClicked() {
        /*
         * FIRST CLICK:
         * Hide the scores and show the badge with the
         * congratulations message. Button stays
         * "Continue".
         */
        if (!badgeIsDisplayed) {
            showBadgeResult();
            badgeIsDisplayed = true;
            return;
        }

        /*
         * SECOND CLICK:
         * Show BloomBee's badge level explanation.
         * Button becomes "Go to Dashboard".
         */
        if (!levelMessageShown) {
            showBadgeLevelMessage();
            levelMessageShown = true;
            return;
        }

        /*
         * THIRD CLICK:
         * Open the main dashboard.
         */
        openMainDashboard();
    }

    private void showBadgeResult() {

        loadBadgeImage();
        // Show the earned badge.
        BadgeImage.setManaged(true);
        BadgeImage.setVisible(true);

        // Show BloomBee's congratulations message.
        BloomBeeMessage.setManaged(true);
        BloomBeeMessage.setVisible(true);
        BloomBeeMessage.setText("Congratulations on earning the " + earnedBadge + "! This is the beginning of an exciting " + "reading journey with me, BloomBee! Hehehe!"
        );

        // Button stays "Continue" so the user can read
        // the message before the badge level appears.
        ContinueButton.setText("Continue");
    }

    /*
     * SECOND MESSAGE: BloomBee explains what kind of
     * badge level the user reached. Only after this
     * message does the button become "Go to Dashboard".
     */
    private void showBadgeLevelMessage() {

        BloomBeeMessage.setManaged(true);
        BloomBeeMessage.setVisible(true);
        BloomBeeMessage.setText(getBadgeLevelMessage());

        ContinueButton.setText("Go to Dashboard");
    }

    /*
     * Badge System for Read Bloom
     *   Seedling Reader  -> Beginner
     *   Growing Reader   -> Developing
     *   Blooming Reader  -> Intermediate
     *   Master Reader    -> Advanced
     */
    private String getBadgeLevelMessage() {

        String badge =
                earnedBadge == null
                        ? ""
                        : earnedBadge.toLowerCase();

        String badgeLevel;

        if (badge.contains("master")) {
            badgeLevel = "Advanced";
        } else if (badge.contains("blooming")) {
            badgeLevel = "Intermediate";
        } else if (badge.contains("sprout")) {
            badgeLevel = "Developing";
        } else {
            badgeLevel = "Beginner";
        }

        return switch (badgeLevel) {
            case "Beginner" ->
                    "Beginner Reader: every great reader "
                            + "starts as a tiny seed - keep "
                            + "reading and watch yourself "
                            + "grow!";
            case "Developing" ->
                    "Developing Reader: you are "
                            + "sprouting into a stronger "
                            + "reader with every story - "
                            + "keep it up!";
            case "Intermediate" ->
                    "Intermediate Reader: your skills "
                            + "are in full bloom - nurture "
                            + "your love for reading and "
                            + "keep soaring!";
            case "Advanced" ->
                    "Advanced Reader: you have "
                            + "mastered the bloom! Your "
                            + "reading shines bright and "
                            + "BloomBee is proud of you!";
            default ->
                    "Keep reading and keep blooming!";
        };
    }

    private void setScoresVisible(boolean visible) {

        PartOneScore.setVisible(visible);
        PartOneScore.setManaged(visible);

        PartTwoScore.setVisible(visible);
        PartTwoScore.setManaged(visible);

        PartThreeScore.setVisible(visible);
        PartThreeScore.setManaged(visible);

        PartFourScore.setVisible(visible);
        PartFourScore.setManaged(visible);

        GenAv.setVisible(visible);
        GenAv.setManaged(visible);
    }

    private void loadBadgeImage() {
        try {File badgeFile = new File(badgeImagePath);
            if (!badgeFile.exists()) {System.err.println("Badge image does not exist: " + badgeFile.getAbsolutePath());
                BloomBeeMessage.setText("Badge image could not be loaded.");
                return;
            }
            Image badgeImage = new Image(badgeFile.toURI().toString());
            BadgeImage.setImage(badgeImage);
            BadgeImage.setVisible(true);
            BadgeImage.setManaged(true);

        } catch (Exception exception) {exception.printStackTrace();
            System.err.println("Unable to load badge image: " + badgeImagePath);
        }
    }

    private void openMainDashboard() {

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/readbloom/MainDashboard.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ContinueButton
                    .getScene()
                    .getWindow();
            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception exception) {
            exception.printStackTrace();
            BloomBeeMessage.setVisible(true);
            BloomBeeMessage.setManaged(true);
            BloomBeeMessage.setText("Unable to open the main dashboard."
            );
        }
    }
}
