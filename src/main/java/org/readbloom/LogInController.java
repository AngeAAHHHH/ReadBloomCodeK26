package main.java.org.readbloom;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.io.File;
import java.util.ArrayList;

public class LogInController {

    private static User currentUser;

    // So other controllers can see who is logged in
    public static User getCurrentUser() {
        return currentUser;
    }

    @FXML private ImageView logoImage;
    @FXML private Label MessageLogInLabel;
    @FXML private TextField UsernameLogIn;
    @FXML private PasswordField passwordLogIn;
    @FXML private TextField EmailLogIn;

    @FXML private Label EmailLabel;
    @FXML private Label PasswordLabel;
    @FXML private Button SignInButton;
    @FXML private Button CreateAccountButton;

    // false = default login view (username + password)
    // true  = account creation view (email visible)
    private boolean createMode = false;

    // Styles used when swapping the two buttons
    private static final String PRIMARY_ORANGE_STYLE =
            "-fx-background-color: #FBB02D;";
    private static final String PRIMARY_GREEN_STYLE =
            "-fx-background-color: #FBB02D;";
    private static final String SECONDARY_STYLE =
            "-fx-background-color: transparent;";
    private static final String SECONDARY_TEXT_FILL =
            "#6B7280";

    public void initialize() {

        File file = new File("src/Pictures/logo.png");
        Image image = new Image(file.toURI().toString());
        logoImage.setImage(image);

        // Works even when the FXML is missing the
        // fx:id attributes for these nodes
        resolveMissingNodes();

        // Start in the default login view
        applyLoginView();
    }

    /*
     * Fallback: if the FXML does not declare
     * fx:id="SignInButton" / "EmailLabel" / etc.,
     * find those nodes by their visible text so the
     * login <-> create-account view switching still
     * works.
     */
    private void resolveMissingNodes() {

        if (passwordLogIn == null) {
            return;
        }

        javafx.scene.Parent root =
                passwordLogIn.getParent();

        if (root == null) {
            return;
        }

        for (javafx.scene.Node node :
                root.getChildrenUnmodifiable()) {

            if (node instanceof Button button) {

                if (SignInButton == null
                        && "Sign Up".equals(
                        button.getText())) {
                    SignInButton = button;
                }

                if (CreateAccountButton == null
                        && "Create Account".equals(
                        button.getText())) {
                    CreateAccountButton = button;
                }

            } else if (node instanceof Label label) {

                if (EmailLabel == null
                        && "Email".equals(
                        label.getText())) {
                    EmailLabel = label;
                }

                if (PasswordLabel == null
                        && "Password".equals(
                        label.getText())) {
                    PasswordLabel = label;
                }
            }
        }
    }

    public record User(
            String studentID,
            String password,
            String name,
            String email
    ) {}

    // =========================================================
    // VIEW SWITCHING (login view <-> account creation view)
    // =========================================================

    /*
     * DEFAULT LOGIN VIEW:
     *   - username + password only (email hidden)
     *   - "Sign Up" (orange) on top -> logs the user in
     *   - "Create Account" (transparent, gray) below
     *     -> switches to account creation
     */
    private void applyLoginView() {

        createMode = false;

        // Hide the email field
        if (EmailLabel != null) {
            EmailLabel.setVisible(false);
            EmailLabel.setManaged(false);
        }
        if (EmailLogIn != null) {
            EmailLogIn.setVisible(false);
            EmailLogIn.setManaged(false);
            EmailLogIn.clear();
        }

        // Move password up into the email slot
        if (PasswordLabel != null) {
            PasswordLabel.setLayoutY(167.0);
        }
        if (passwordLogIn != null) {
            passwordLogIn.setLayoutY(196.0);
        }

        // Top button: Sign Up (primary, logs in)
        if (SignInButton != null) {
            SignInButton.setLayoutY(327.0);
            SignInButton.setText("Sign Up");
            SignInButton.setStyle(PRIMARY_ORANGE_STYLE);
            SignInButton.setTextFill(
                    javafx.scene.paint.Color.WHITE
            );
        }

        // Bottom button: Create Account (secondary,
        // transparent background, gray text)
        if (CreateAccountButton != null) {
            CreateAccountButton.setLayoutY(365.0);
            CreateAccountButton.setText("Create Account");
            CreateAccountButton.setStyle(SECONDARY_STYLE);
            CreateAccountButton.setTextFill(
                    javafx.scene.paint.Color.web(
                            SECONDARY_TEXT_FILL
                    )
            );
        }

        if (MessageLogInLabel != null) {
            MessageLogInLabel.setText("");
        }
    }

    /*
     * ACCOUNT CREATION VIEW:
     *   - email label + field appear
     *   - buttons swap: "Create Account" on top as the
     *     primary submit action, "Sign Up" (transparent,
     *     gray) below returns to the login view
     */
    private void applyCreateAccountView() {

        createMode = true;

        // Show the email field in the middle slot
        if (EmailLabel != null) {
            EmailLabel.setVisible(true);
            EmailLabel.setManaged(true);
        }
        if (EmailLogIn != null) {
            EmailLogIn.setVisible(true);
            EmailLogIn.setManaged(true);
        }

        // Move password back down below the email
        if (PasswordLabel != null) {
            PasswordLabel.setLayoutY(240.0);
        }
        if (passwordLogIn != null) {
            passwordLogIn.setLayoutY(272.0);
        }

        // Top button: Create Account (primary submit)
        if (CreateAccountButton != null) {
            CreateAccountButton.setLayoutY(327.0);
            CreateAccountButton.setText("Create Account");
            CreateAccountButton.setStyle(PRIMARY_GREEN_STYLE);
            CreateAccountButton.setTextFill(
                    javafx.scene.paint.Color.WHITE
            );
        }

        // Bottom button: Sign Up -> returns to login
        if (SignInButton != null) {
            SignInButton.setLayoutY(365.0);
            SignInButton.setText("Sign Up");
            SignInButton.setStyle(SECONDARY_STYLE);
            SignInButton.setTextFill(
                    javafx.scene.paint.Color.web(
                            SECONDARY_TEXT_FILL
                    )
            );
        }

        if (MessageLogInLabel != null) {
            MessageLogInLabel.setText("");
        }
    }

    // =========================================================
    // TOP BUTTON ("Sign Up")
    // =========================================================

    public void loginButtonOnAction(javafx.event.ActionEvent actionEvent) {

        // In account creation mode this button simply
        // returns to the default login view.
        if (createMode) {
            applyLoginView();
            return;
        }

        String username = UsernameLogIn.getText().trim();
        String password = passwordLogIn.getText();

        if (username.isBlank() || password.isBlank()) {

            MessageLogInLabel.setText("Please fill in all fields.");
            return;
        }

        // -----------------------------------------------------
        // Verify username + password against the account
        // record stored in the JSON file. The email field is
        // not part of the login view, so it is only checked
        // when applicable (account creation).
        // -----------------------------------------------------
        ArrayList<Account> accounts =
                AccountManager.loadAccounts();

        Account verifiedAccount = null;

        for (Account account : accounts) {

            boolean matchesUsername =
                    account.getUsername()
                            .equalsIgnoreCase(username);

            boolean matchesPassword =
                    account.getPassword()
                            .equals(password);

            if (matchesUsername && matchesPassword) {
                verifiedAccount = account;
                break;
            }
        }

        // Wrong username, wrong password, or no such
        // account -> block dashboard navigation.
        boolean usernameExists = false;
        boolean passwordCorrect = false;

        for (Account account : accounts) {
            if(account.getUsername().equalsIgnoreCase(username)) {
                usernameExists = true;
                if(account.getPassword().equals(password)) {
                    passwordCorrect = true;
                    verifiedAccount = account;
                    break;
                }
            }
        }

        if(!usernameExists) {
            MessageLogInLabel.setText("User does not exist.");
            return;
        }

        if(!passwordCorrect) {
            MessageLogInLabel.setText("Incorrect password.");
            return;
        }

        // Credentials verified -> continue
        currentUser = new User(
                verifiedAccount.getStudentID(),
                verifiedAccount.getPassword(),
                verifiedAccount.getUsername(),
                verifiedAccount.getEmail()
        );

        DashBoardController.storeUserInformation(
                currentUser.name(),
                currentUser.email(),
                currentUser.studentID()
        );

        // Check if this account has already gone through
        // a diagnostic test (badges are only saved after
        // the test, so a brand-new account has none).
        boolean hasDiagnosticData =
                verifiedAccount.getBadges() != null
                        && !verifiedAccount.getBadges().isEmpty();

        // No diagnostic data yet (e.g. just created account)
        // -> LandingPage.fxml to take the diagnostic test first.
        // Already has diagnostic data -> MainDashBoard.fxml
        String targetFXML = hasDiagnosticData
                ? "/org/readbloom/MainDashBoard.fxml"
                : "/org/readbloom/LandingPage.fxml";

        try {

            FXMLLoader loader =
                    new FXMLLoader(
                            getClass().getResource(
                                    targetFXML
                            )
                    );

            Parent root = loader.load();

            Stage stage =
                    (Stage) ((Node) actionEvent.getSource())
                            .getScene().getWindow();

            Scene scene = new Scene(root);

            stage.setScene(scene);
            stage.show();

        } catch (Exception e) {

            e.printStackTrace();
            MessageLogInLabel.setText(
                    "Unable to open the next page."
            );
        }
    }

    // =========================================================
    // BOTTOM BUTTON ("Create Account")
    // =========================================================

    public void createAccountButtonOnAction(javafx.event.ActionEvent actionEvent) {

        // In the default login view this button only
        // switches to the account creation view.
        if (!createMode) {
            applyCreateAccountView();
            return;
        }

        String username = UsernameLogIn.getText().trim();
        String email = EmailLogIn.getText().trim();
        String password = passwordLogIn.getText();

        if (username.isBlank() || email.isBlank() || password.isBlank()) {

            MessageLogInLabel.setText("Please fill in all fields.");
            return;
        }

        if (!email.contains("@") || !email.contains(".com")) {

            MessageLogInLabel.setText("Please enter a valid email address.");
            return;
        }

        // Load the accounts saved in the account JSON file
        ArrayList<Account> accounts =
                AccountManager.loadAccounts();

        // Uniqueness: reject duplicate username
        for (Account account : accounts) {

            if (account.getUsername()
                    .equalsIgnoreCase(username)) {

                MessageLogInLabel.setText(
                        "Username already exists."
                );
                return;
            }
        }

        // Uniqueness: reject duplicate email
        for (Account account : accounts) {

            if (account.getEmail()
                    .equalsIgnoreCase(email)) {

                MessageLogInLabel.setText(
                        "Email already exists."
                );
                return;
            }
        }

        // Create the new account and store it in the JSON file
        String studentID = generateStudentID();

        Account newAccount =
                new Account(
                        studentID,
                        username,
                        email,
                        password
                );

        accounts.add(newAccount);

        AccountManager.saveAccounts(accounts);

        MessageLogInLabel.setText(
                "Account created! Click Sign Up to log in."
        );

        // The gray "Sign Up" button below returns the
        // user to the default login view.
    }

    private static String generateStudentID() {

        /*
         * Find the highest ID already saved in the JSON file
         * so IDs stay unique even after the app is closed
         * and reopened (nextStudentNumber resets to 1 on
         * every launch, which caused duplicate RB-0001 IDs
         * and made diagnostic results save to the WRONG
         * account).
         */
        ArrayList<Account> accounts =
                AccountManager.loadAccounts();

        int maxNumber = 0;

        for (Account account : accounts) {

            try {
                String savedID = account.getStudentID();
                int number = Integer.parseInt(
                        savedID.substring(
                                savedID.indexOf('-') + 1
                        )
                );

                if (number > maxNumber) {
                    maxNumber = number;
                }

            } catch (Exception ignored) {
                // Skip any malformed saved ID
            }
        }

        return String.format("RB-%04d", maxNumber + 1);
    }
}
