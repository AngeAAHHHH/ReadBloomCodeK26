package main.java.org.readbloom;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import java.io.File;
import java.io.IOException;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import java.util.LinkedList;
import java.util.Queue;

public class DIAGNOSTICInstructionsController {

    @FXML private Label instructions;
    @FXML private Label partText;
    @FXML private Label partNumber;
    @FXML private Button startButton;
    @FXML private CheckBox partOne;
    @FXML private CheckBox partTwo;
    @FXML private CheckBox partThree;
    @FXML private CheckBox partFour;

    public static Queue<String> diagnosticQueue =
            new LinkedList<>();

    private String currentPart;

    static {
        resetDiagnosticQueue();
    }

    @FXML
    public void initialize() {

        currentPart = diagnosticQueue.peek();

        disableCheckboxes();

        updateCheckboxes();

        if (currentPart == null) {
            partNumber.setText("COMPLETE");
            partText.setText("DIAGNOSTIC TEST COMPLETED");
            instructions.setText(
                    "You have completed all parts of the diagnostic test."
            );

            startButton.setDisable(true);
            return;
        }

        switch (currentPart) {

            case "PART I":
                partNumber.setText("PART I");
                partText.setText("VOCABULARY ASSESSMENT");

                instructions.setText(
                        "Read each question carefully.\n\n"
                                + "Choose the meaning or synonym "
                                + "that best matches the word.\n\n"
                                + "Select ONE answer."
                );
                break;

            case "PART II":
                partNumber.setText("PART II");
                partText.setText("SENTENCE COMPREHENSION");

                instructions.setText(
                        "Read each sentence carefully.\n\n"
                                + "Determine its meaning and "
                                + "choose the best answer."
                );
                break;

            case "PART III":
                partNumber.setText("PART III");
                partText.setText(
                        "READING PASSAGE AND COMPREHENSION"
                );

                instructions.setText(
                        "Read the passage carefully.\n\n"
                                + "Answer all questions based "
                                + "on the information provided."
                );
                break;

            case "PART IV":
                partNumber.setText("PART IV");
                partText.setText("READING HABITS SURVEY");

                instructions.setText(
                        "Rate yourself honestly.\n\n"
                                + "1 = Never\n"
                                + "2 = Rarely\n"
                                + "3 = Sometimes\n"
                                + "4 = Often\n"
                                + "5 = Always"
                );
                break;

            default:
                partNumber.setText("ERROR");
                partText.setText("UNKNOWN DIAGNOSTIC PART");

                startButton.setDisable(true);
                break;
        }
    }

    @FXML
    private void continueButtonOnAction(
            ActionEvent event
    ) {

        if (diagnosticQueue.isEmpty()) {
            return;
        }

        diagnosticQueue.poll();

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/org/readbloom/Diagnostic_Tests.fxml"
                    )
            );

            Parent root = loader.load();

            Stage stage =
                    (Stage) startButton
                            .getScene()
                            .getWindow();

            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException exception) {
            exception.printStackTrace();

            startButton.setText(
                    "Unable to open the diagnostic test"
            );
        }
    }

    private void updateCheckboxes() {

        int completedParts =
                4 - diagnosticQueue.size();

        partOne.setSelected(
                completedParts >= 1
        );

        partTwo.setSelected(
                completedParts >= 2
        );

        partThree.setSelected(
                completedParts >= 3
        );

        partFour.setSelected(
                completedParts >= 4
        );
    }

    private void disableCheckboxes() {

        partOne.setDisable(true);
        partTwo.setDisable(true);
        partThree.setDisable(true);
        partFour.setDisable(true);

        partOne.setOpacity(1.0);
        partTwo.setOpacity(1.0);
        partThree.setOpacity(1.0);
        partFour.setOpacity(1.0);
    }

    public static void resetDiagnosticQueue() {

        diagnosticQueue.clear();

        diagnosticQueue.offer("PART I");
        diagnosticQueue.offer("PART II");
        diagnosticQueue.offer("PART III");
        diagnosticQueue.offer("PART IV");
    }
}

