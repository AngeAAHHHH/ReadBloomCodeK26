package main.java.org.readbloom;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.control.Label;
import java.io.File;
import java.io.IOException;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

public class LandingPageController {

    @FXML private ImageView WelcomeText;
    @FXML private ImageView LogoImage;
    @FXML private ImageView Blombee;
    @FXML private Label BloomBeeMessage;
    @FXML private Button continueButton;

    public void initialize() {
        File file1 = new File("src/Pictures/logo.png");
        Image image1 = new Image(file1.toURI().toString());
        LogoImage.setImage(image1);

        File file2 = new File("src/Pictures/TextWelcome.png");
        Image image2 = new Image(file2.toURI().toString());
        WelcomeText.setImage(image2);

        File file3 = new File("src/Pictures/BLOOMBEE(YEY).png");
        Image image3 = new Image(file3.toURI().toString());
        Blombee.setImage(image3);
    }

    private int dialogueIndex = 0;

    @FXML
    public void continueButtonOnAction(ActionEvent event) {

//        BloomBeeMessage.setText("I'm BloomBee, your learning companion. I'm excited to join you on your reading adventure.");
        switch (dialogueIndex) {
            case 0:
                BloomBeeMessage.setText("Before we begin, you'll take a short diagnostic test so I can better understand your current reading skills.");
                break;
            case 1:
                BloomBeeMessage.setText("Don't worry! Just do your best and take your time. Every great learner starts somewhere. I believe in you!");
                continueButton.setText("Start");
                break;
            case 2:
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/readbloom/DIAGNOSTIC_Instructions.fxml"));
                try {
                    Parent root = loader.load();
                    Stage stage = (Stage) continueButton.getScene().getWindow();
                    stage.setScene(new Scene(root));
                    stage.show();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                return;
        }
        dialogueIndex++;
    }
    //BloomBeeMessage
}
