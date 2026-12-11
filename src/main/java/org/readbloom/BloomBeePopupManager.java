package main.java.org.readbloom;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

import javafx.scene.layout.Region;

import java.io.File;
/**
 * Builds and shows the BloomBee popup window
 * (transparent overlay + green card, matching the
 * "New Recommendation" mockup) for the five scenarios:
 *
 *   NEW_RECOMMENDATION - personalized module advice
 *   WEAK_MODULE        - weak module detected
 *   POST_TEST_READY    - tier post-test unlocked
 *   POST_TEST_FAILED   - remediation after a failed gate
 *   BADGE_UPGRADE      - new badge / tier unlocked
 *
 * Works from anywhere (static), needs no FXML screen,
 * and never stacks more than one popup at a time.
 */
public final class BloomBeePopupManager {

    @FXML private ImageView beeImage;

    @FXML
    public void initialize(){
        setImageSafely(beeImage, "src/Pictures/Post-Test Failed-Test Failed.png");
    }

    private void setImageSafely(ImageView imageView, String imagePath) {

        if (imageView == null) {
            System.out.println("ImageView not found in the current FXML: " + imagePath);
            return;
        }

        File imageFile = new File(imagePath);
        if (!imageFile.exists()) {
            System.out.println("Image file not found: " + imageFile.getAbsolutePath());
            return;
        }

        Image image = new Image(imageFile.toURI().toString());

        imageView.setImage(image);
    }

    public enum BloomBeeType {
        NEW_RECOMMENDATION,
        WEAK_MODULE,
        POST_TEST_READY,
        POST_TEST_FAILED,
        BADGE_UPGRADE
    }

    // The popup currently on screen (if any)
    private static Stage currentPopup;

    // type|message of the last popup shown this session,
    // so the same situation is not announced twice in a
    // row (e.g. post-test ready on the results screen
    // and again on the dashboard).
    private static String lastShownKey = "";

    private BloomBeePopupManager() {
        // static utility - no instances
    }

    /**
     * Shows the popup for a scenario with a custom
     * message. Any previous popup is closed first.
     */
    public static void showPopup(
            BloomBeeType type,
            String message) {

        if (type == null
                || message == null
                || message.isBlank()) {
            return;
        }

        // One popup at a time, no instant duplicates
        String key = type.name() + "|" + message;

        if (key.equals(lastShownKey)) {
            return;
        }

        if (currentPopup != null
                && currentPopup.isShowing()) {
            currentPopup.close();
        }

        lastShownKey = key;
        currentPopup = buildPopup(type, message);
        currentPopup.show();
    }

    /**
     * Header pill text shown at the top of the card.
     */
    private static String titleFor(BloomBeeType type) {
        return switch (type) {
            case NEW_RECOMMENDATION -> "New Recommendation";
            case WEAK_MODULE -> "Weak Module Detected";
            case POST_TEST_READY -> "Tier Post-Test Ready";
            case POST_TEST_FAILED -> "Post-Test Failed";
            case BADGE_UPGRADE -> "Badge Upgrade";
        };
    }

    /**
     * Per-scenario BloomBee artwork, with fallbacks to
     * the generic BloomBee pictures used elsewhere in
     * the app. Returns null when no image file exists
     * (the card then simply omits the picture).
     */
    private static String findBeeImage(
            BloomBeeType type) {

        String[] candidates = switch (type) {

            case NEW_RECOMMENDATION -> new String[]{
                    "src/Pictures/New Recommendation.png"
            };

            case WEAK_MODULE -> new String[]{
                    "src/Pictures/Weak Module Detected.png"
            };

            case POST_TEST_READY -> new String[]{
                    "src/Pictures/Tier Post-Test Ready.png"
            };

            case POST_TEST_FAILED -> new String[]{
                    "src/Pictures/Post-Test Failed-Test Failed.png"
            };

            case BADGE_UPGRADE -> new String[]{
                    "src/Pictures/Badge Upgrade.png"
            };
        };

        for (String path : candidates) {
            System.out.println("Checking: " + path);
            System.out.println("Exists: " + new File(path).exists());
            if (new File(path).exists()) {
                return path;
            }
        }

        return null;
    }

    /**
     * Builds the popup window:
     *   - full-screen transparent stage with a dimmed
     *     background (rgba(0,0,0,0.35))
     *   - centered green rounded card (#6B8E23)
     *   - white title pill with orange text
     *   - "BloomBee:" header + wrapped message
     *   - BloomBee artwork + yellow EXIT button
     */
    private static Stage buildPopup(
            BloomBeeType type,
            String message) {

        Stage popupStage = new Stage();
        popupStage.initStyle(StageStyle.TRANSPARENT);

        // Keep the popup on top of the window it
        // was triggered from
        for (Window window : Window.getWindows()) {
            if (window.isFocused()
                    && window instanceof Stage owner) {
                popupStage.initOwner(owner);
                break;
            }
        }

        // Dimmed full-screen backdrop
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: transparent;");

        // Green rounded card
        // Green rounded card
        VBox card = new VBox(14);

        card.setPrefSize(320, Region.USE_COMPUTED_SIZE);
        card.setMaxSize(320, Region.USE_PREF_SIZE);
        card.setMinSize(320, Region.USE_PREF_SIZE);

        card.setAlignment(Pos.CENTER);

        card.setStyle(
                "-fx-background-color: #6B8E23;"
                        + "-fx-background-radius: 25;"
                        + "-fx-padding: 22;"
        );


        // White title pill, orange bold text
        Label titleLabel = new Label(titleFor(type));
        titleLabel.setWrapText(true);
        titleLabel.setTextAlignment(TextAlignment.CENTER);
        titleLabel.setStyle(
                "-fx-background-color: white;"
                        + "-fx-background-radius: 12;"
                        + "-fx-text-fill: #FF6600;"
                        + "-fx-font-size: 16;"
                        + "-fx-font-weight: bold;"
                        + "-fx-padding: 8 16 8 16;"
        );

        // The scenario message
        Label messageLabel = new Label(message);
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(270);
        messageLabel.setTextAlignment(TextAlignment.CENTER);
        messageLabel.setStyle(
                "-fx-text-fill: white;"
                        + "-fx-font-size: 13;"
                        + "-fx-font-weight: bold;"
        );

        VBox content = new VBox(10,
                titleLabel, messageLabel);
        content.setAlignment(Pos.CENTER);

        card.getChildren().add(content);

        // BloomBee artwork (optional)
        String imagePath = findBeeImage(type);

        if (imagePath != null) {
            try {
                ImageView beeImage = new ImageView(
                        new Image(
                                new File(imagePath)
                                        .toURI()
                                        .toString()
                        )
                );
                beeImage.setFitWidth(140);
                beeImage.setFitHeight(140);
                beeImage.setPreserveRatio(true);
                card.getChildren().add(beeImage);
            } catch (Exception ignored) {
                // Broken image path - show without art
            }
        }

        // EXIT button
        Button exitButton = new Button("EXIT");
        exitButton.setPrefWidth(120);
        exitButton.setStyle(
                "-fx-background-color: #F3DE2C;"
                        + "-fx-text-fill: white;"
                        + "-fx-font-size: 13;"
                        + "-fx-font-weight: bold;"
                        + "-fx-background-radius: 10;"
                        + "-fx-cursor: hand;"
        );
        exitButton.setOnAction(e -> popupStage.close());
        card.getChildren().add(exitButton);

        root.getChildren().add(card);

        // Full-screen transparent scene, card centered
        Scene scene = new Scene(root);
        popupStage.sizeToScene();

        scene.setFill(Color.TRANSPARENT);

        popupStage.setScene(scene);
        popupStage.centerOnScreen();
        popupStage.setResizable(false);

        return popupStage;
    }
}
