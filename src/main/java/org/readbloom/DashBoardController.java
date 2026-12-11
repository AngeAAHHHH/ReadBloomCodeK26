package main.java.org.readbloom;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
import javafx.stage.StageStyle;
import javafx.scene.layout.StackPane;


public class DashBoardController {
    @FXML private Label Current_Badge;
    @FXML private Label CurrentModulesAssessmentResult;
    @FXML private Label UserName;
    @FXML private Label UserID;
    @FXML private Label DiagnosticResult;
    @FXML private Label UserEmail;

    @FXML private Button MainDashboard;
    @FXML private Button ContinueCurrentMod;
    @FXML private Button User;
    @FXML private Button Modules;

    @FXML private ImageView UserBadge;
    @FXML private ImageView BloomBee1;
    @FXML private ImageView BloomBee2;
    @FXML private ImageView BloomBee3;
    @FXML private ImageView CurrentMod;
    @FXML private ImageView Mod1;
    @FXML private ImageView Mod2;
    @FXML private ImageView Mod3;
    @FXML private ImageView Mod4;
    @FXML private ImageView Mod5;
    @FXML private ImageView Mod6;
    @FXML private ImageView Mod7;
    @FXML private ImageView Mod8;
    @FXML private ImageView Mod9;
    @FXML private ImageView Mod10;
    @FXML private ImageView Mod11;
    @FXML private ImageView Mod12;
    @FXML private ImageView Mod13;
    @FXML private ImageView Mod14;
    @FXML private ImageView Mod15;
    @FXML private ImageView Mod16;
    @FXML private ImageView UserProfile;
    @FXML private ImageView Background;
    @FXML private ImageView BloomBeePopUp;
    @FXML private Label BloomBeeMessage;

    @FXML private ProgressBar ModuleProgress;
    @FXML private LineChart<String, Number> WeeklyProgress;

    @FXML private VBox AssessmentHistoryBox;

    @FXML private ScrollPane AssessmentScrollPane;

    private static final String MAIN_DASHBOARD_FXML = "/org/readbloom/MainDashboard.fxml";
    private static final String MODULES_DASHBOARD_FXML = "/org/readbloom/ModulesDashBoard.fxml";
    private static final String USER_DASHBOARD_FXML = "/org/readbloom/UserDashBoard.fxml";
    private static final String READ_BLOOM_VIEW_FXML = "/org/readbloom/ReadBloomView.fxml";

    // =========================================================
    // IMAGE PATHS
    // =========================================================

    private static final String SEEDLING_BADGE_IMAGE = "/Pictures/Seedling.png";
    private static final String SPROUT_BADGE_IMAGE = "/Pictures/Sprout.png";
    private static final String BLOOMING_READER_BADGE_IMAGE = "/Pictures/BloomingReader.png";
    private static final String MASTER_BADGE_IMAGE = "/Pictures/Master.png";
    private static final String BLOOMBEE_IMAGE = "/Pictures/BLOOMBEE(LETTER).png";
    private static final String DEFAULT_PROFILE_IMAGE = "/Pictures/Seedling.png";

    // =========================================================
    // SHARED USER INFORMATION
    // =========================================================

    /*
     * These static fields preserve information while the
     * application changes from one dashboard FXML to another.
     */
    private static String storedUserName = "ReadBloom User";
    private static String storedUserEmail = "No email available";
    private static String storedStudentID = "No student ID";

    // =========================================================
    // SHARED DIAGNOSTIC INFORMATION
    // =========================================================

    private static int diagnosticVocabularyScore = 0;
    private static int diagnosticSentenceScore = 0;
    private static int diagnosticReadingScore = 0;
    private static int diagnosticTotalScore = 0;
    private static int diagnosticPercentage = 0;

    private static String currentBadgeName = "Seedling Badge";
    private static String currentBadgeImagePath =
            SEEDLING_BADGE_IMAGE;

    // =========================================================
    // MODULE PROGRESS
    // =========================================================

    private static final int TOTAL_MODULES = 16;
    private static final int MODULES_PER_BADGE = 4;

    /*
     * This is the next module that the learner must complete.
     */
    private static int currentModuleNumber = 1;

    /*
     * The highest fully completed module.
     */
    private static int highestCompletedModule = 0;

    /*
     * A linked queue is used for module order.
     */
    private static final Queue<Integer> MODULE_QUEUE = new LinkedList<>();

    // =========================================================
    // ASSESSMENT RESULT STACK
    // =========================================================

    /*
     * ArrayDeque is used as a stack.
     * New results are pushed to the top.
     */
    private static final Deque<AssessmentRecord> ASSESSMENT_STACK = new ArrayDeque<>();

    // =========================================================
    // WEEKLY SCREEN-TIME DOUBLY LINKED LIST
    // =========================================================

    private static final WeeklyTimeDoublyLinkedList WEEKLY_SCREEN_TIME = new WeeklyTimeDoublyLinkedList();
    private Timeline screenTimeTimer;
    private static boolean weeklyListInitialized = false;
    private static boolean diagnosticResultStored = false;

    // =========================================================
    // GATED TIER PROGRESSION (80% post-test threshold)
    // =========================================================

    /*
     * Tier 1: Seedling Badge         -> modules 1-4
     * Tier 2: Sprout Badge           -> modules 5-8
     * Tier 3: Blooming Reader Badge  -> modules 9-12
     * Tier 4: Read Bloom Master Badge-> modules 13-16
     *
     * A tier only advances when its four modules are
     * completed AND the tier post-test is passed with
     * >= 80%.
     */
    public static final String MODULE_MODE = "MODULE";
    public static final String TIER_POST_TEST_MODE =
            "TIER_POST_TEST";

    // Mode flag read by ReadBloomController: either a
    // regular module or the current tier's post-test.
    public static String assessmentMode = MODULE_MODE;

    // The tier (1..4) whose post-test is being taken.
    public static int targetTier = 0;

    // The tier the student is currently working in.
    private static int currentTier = 1;

    // True only after the current tier's post-test
    // was passed with >= 80%.
    private static boolean currentTierPostTestPassed =
            false;

    // 0 = no post-test pending, otherwise the tier whose
    // four modules are done and whose post-test gate is
    // armed (ContinueCurrentMod -> "Take Tier Post-Test").
    private static int pendingTierPostTest = 0;

    // Modules of the current tier flagged for remediation
    // after a failed post-test.
    private static final ArrayList<Integer> weakModulesToReview =
            new ArrayList<>();

    // module number -> percentage earned (used for the
    // 80% gate and weak-module identification)
    private static final Map<Integer, Integer> MODULE_SCORES =
            new HashMap<>();

    // =========================================================
    // PERSONALIZED RECOMMENDATION ENGINE
    // (difficulty-aware, rule-based)
    // =========================================================

    /*
     * The three reading skill areas the learner is
     * measured on (diagnostic sub-scores + module work).
     */
    public enum SkillFocus {
        VOCABULARY, SENTENCE, READING
    }


    /*
     * Skill focus of each module 1..16 (deterministic).
     *   Tier 1 (1-4)   Seedling        : Vocabulary, Sentence, Reading, Vocabulary
     *   Tier 2 (5-8)   Sprout          : Vocabulary, Sentence, Reading, Sentence
     *   Tier 3 (9-12)  Blooming Reader : Sentence, Reading, Vocabulary, Reading
     *   Tier 4 (13-16) Read Bloom Master: Reading, Vocabulary, Sentence, Reading
     */
    private static final SkillFocus[] MODULE_SKILL_FOCUS = {
            // Tier 1 - Seedling (modules 1-4)
            SkillFocus.VOCABULARY,
            SkillFocus.SENTENCE,
            SkillFocus.READING,
            SkillFocus.VOCABULARY,
            // Tier 2 - Sprout (modules 5-8)
            SkillFocus.VOCABULARY,
            SkillFocus.SENTENCE,
            SkillFocus.READING,
            SkillFocus.SENTENCE,
            // Tier 3 - Blooming Reader (modules 9-12)
            SkillFocus.SENTENCE,
            SkillFocus.READING,
            SkillFocus.VOCABULARY,
            SkillFocus.READING,
            // Tier 4 - Read Bloom Master (modules 13-16)
            SkillFocus.READING,
            SkillFocus.VOCABULARY,
            SkillFocus.SENTENCE,
            SkillFocus.READING
    };

    // =========================================================
    // ASSESSMENT RECORD
    // =========================================================

    private record AssessmentRecord(
            String assessmentName,
            int score,
            int totalItems,
            int percentage
    ) {
        @Override
        public String toString() {
            return assessmentName + " - " + score + "/" + totalItems + " - " + percentage + "%";
        }
    }

    // =========================================================
    // INITIALIZE
    // =========================================================

    /*
     * Formats a module list for BloomBee messages:
     *   [6]        -> "Module 6"
     *   [6, 7]     -> "Modules 6 and 7"
     *   [6, 7, 8]  -> "Modules 6, 7 and 8"
     */
    private static String formatModuleList(
            List<Integer> modules) {

        if (modules == null || modules.isEmpty()) {
            return "your weak modules";
        }

        if (modules.size() == 1) {
            return "Module " + modules.get(0);
        }

        StringBuilder text =
                new StringBuilder("Modules ");

        for (int index = 0;
             index < modules.size();
             index++) {

            if (index > 0) {
                text.append(index == modules.size() - 1
                        ? " and "
                        : ", ");
            }

            text.append(modules.get(index));
        }

        return text.toString();
    }

    /*
     * Dashboard popup decision (one popup per visit,
     * priority order) with ACCURATE module information:
     *
     *   1. Weak Module Detected  - remediation pending
     *   2. Tier Post-Test Ready  - gate armed
     *   3. New Recommendation    - personalized module
     *
     * (Post-Test Failed and Badge Upgrade popups fire
     * from evaluateTierPostTest on the results screen.)
     */
    private void showDashboardBloomBeePopup() {

        // ---- Scenario: Weak Module Detected ----
        if (isWeakModuleReviewPending()) {

            boolean single =
                    weakModulesToReview.size() == 1;

            BloomBeePopupManager.showPopup(
                    BloomBeePopupManager.BloomBeeType.WEAK_MODULE,
                    "I noticed "
                            + formatModuleList(
                            weakModulesToReview)
                            + (single
                            ? " needs more practice."
                            : " need more practice.")
                            + "\n\nLet's review "
                            + (single ? "it" : "them")
                            + " before moving forward."
            );
            return;
        }

        // ---- Scenario: Tier Post-Test Ready ----
        if (isTierPostTestReady()) {

            BloomBeePopupManager.showPopup(
                    BloomBeePopupManager.BloomBeeType.POST_TEST_READY,
                    "Amazing!\n\nYou've finished all modules "
                            + "in this tier.\n\nYou're ready "
                            + "for the Tier Post-Test."
            );
            return;
        }

        // ---- Scenario: New Recommendation ----
        Integer recommended = MODULE_QUEUE.peek();

        if (recommended == null) {
            return;
        }

        SkillFocus focus =
                getSkillFocus(recommended);

        Integer recorded =
                MODULE_SCORES.get(recommended);

        String message;

        if (recorded != null && recorded < 80) {

            // Retry recommendation: names the module,
            // its recorded score and the skill it builds
            message = "Based on your progress, I recommend "
                    + "Module " + recommended
                    + " first because you scored "
                    + recorded + "% there - let's "
                    + "strengthen your " + focus
                    + " skills before moving on.";

        } else if (focus == getWeakestSkillFocus()) {

            // Weakest-skill recommendation (spec example)
            message = "Great job!\n\nBased on your "
                    + "progress, I recommend Module "
                    + recommended
                    + " because it will strengthen your "
                    + focus + " skills.";

        } else {

            // Difficulty-fit recommendation
            message = "Based on your progress, I "
                    + "recommend Module " + recommended
                    + " because it's the right next "
                    + "challenge for your " + focus
                    + " skills.";
        }

        BloomBeePopupManager.showPopup(
                BloomBeePopupManager.BloomBeeType.NEW_RECOMMENDATION,
                message
        );
    }


    @FXML
    public void initialize() {
        initializeWeeklyScreenTime();
        rebuildModuleQueue();
        displayUserInformation();
        displayCurrentBadge();
        displayCurrentModule();
        updateModuleProgressBar();
        configureWeeklyProgressChart();
        configureModuleImages();
        displayAssessmentHistory();

        /*
         * Personalization summary: overwrite the existing
         * CurrentModulesAssessmentResult label (layout
         * untouched) with the recommendation reason from
         * the difficulty-aware engine.
         */
        displayRecommendationSummary();

        loadBloomBeeImages();
        startScreenTimeTracking();
        configureNavigationButtons();

        if (UserBadge != null) {
            UserBadge.setImage(loadImage(currentBadgeImagePath));
        }
        if (ModuleProgress != null) {
            ModuleProgress.setProgress((double) highestCompletedModule / 16);
        }

        setImageSafely(BloomBee1, "src/Pictures/BLOOMBEE(envelope).png");
        setImageSafely(BloomBee2, "src/Pictures/BLOOMBEE(envelope).png");
        setImageSafely(BloomBee3, "src/Pictures/BLOOMBEE(envelope).png");

        setImageSafely(Background, "src/Pictures/MainDashBoardBg.jpg");
        setImageSafely(Mod1, "src/Pictures/Mod1.png");
        setImageSafely(Mod2, "src/Pictures/Mod2.png");
        setImageSafely(Mod3, "src/Pictures/Mod3.png");
        setImageSafely(Mod4, "src/Pictures/Mod4.png");
        setImageSafely(Mod5, "src/Pictures/Mod5.png");
        setImageSafely(Mod6, "src/Pictures/Mod6.png");
        setImageSafely(Mod7, "src/Pictures/Mod7.png");
        setImageSafely(Mod8, "src/Pictures/Mod8.png");
        setImageSafely(Mod9, "src/Pictures/Mod9.png");
        setImageSafely(Mod10, "src/Pictures/Mod10.png");
        setImageSafely(Mod11, "src/Pictures/Mod11.png");
        setImageSafely(Mod12, "src/Pictures/Mod12.png");
        setImageSafely(Mod13, "src/Pictures/Mod13.png");
        setImageSafely(Mod14, "src/Pictures/Mod14.png");
        setImageSafely(Mod15, "src/Pictures/Mod15.png");
        setImageSafely(Mod16, "src/Pictures/Mod16.png");

        if (ModuleProgress != null) {
            updateModuleProgressBar();
        }

        if (WeeklyProgress != null) {
            configureWeeklyProgressChart();
        }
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

    // =========================================================
    // PUBLIC METHOD FOR LOGIN CONTROLLER
    // =========================================================

    /*
     * Call this method after creating the user record inside
     * LogInController.
     */
    public static void storeUserInformation(
            String userName,
            String email,
            String studentID
    ) {
        if (userName != null && !userName.isBlank()) {
            storedUserName = userName;}
        if (email != null && !email.isBlank()) {
            storedUserEmail = email;}
        if (studentID != null && !studentID.isBlank()) {
            storedStudentID = studentID;

            /*
             * Reload this account's full progress from the
             * JSON file: diagnostic result, badge, module
             * scores, lesson scores, current module,
             * assigned-module progress, and weekly minutes
             * — so everything is still there after the
             * application is closed and reopened.
             */
            loadUserProgressFromJSON(
                    studentID,
                    userName
            );
        }
    }

    // =========================================================
    // LOAD USER PROGRESS FROM THE JSON FILE
    // =========================================================

    /*
     * Called on every login. Resets the in-memory
     * assessment state, then repopulates it from the
     * account saved in data/accounts.json:
     *   - diagnostic result + badge
     *   - module scores, lesson scores (assessment history)
     *   - current module + highest completed module
     *   - assigned-module progress (Seedling, Sprout, ...)
     *   - minutes of the week
     */
    private static void loadUserProgressFromJSON(
            String studentID,
            String userName
    ) {

        // Reset this session's in-memory state so data
        // from another account never leaks in.
        ASSESSMENT_STACK.clear();
        diagnosticResultStored = false;
        diagnosticVocabularyScore = 0;
        diagnosticSentenceScore = 0;
        diagnosticReadingScore = 0;
        diagnosticTotalScore = 0;
        diagnosticPercentage = 0;
        currentBadgeName = "Seedling Badge";
        currentBadgeImagePath = SEEDLING_BADGE_IMAGE;
        currentModuleNumber = 1;
        highestCompletedModule = 0;

        // Reset the gated tier progression state
        MODULE_SCORES.clear();
        weakModulesToReview.clear();
        pendingTierPostTest = 0;
        currentTierPostTestPassed = false;
        currentTier = 1;

        WEEKLY_SCREEN_TIME.clear();
        weeklyListInitialized = false;

        Account account = AccountManager.findAccount(studentID, userName);

        if (account == null) {
            rebuildModuleQueue();
            return;
        }

        // -----------------------------------------------------
        // 1. ASSESSMENT HISTORY (diagnostic + module + lesson)
        // -----------------------------------------------------

        ArrayList<Account.AssessmentEntry> history =
                (ArrayList<Account.AssessmentEntry>) account.getAssessmentHistory();

        // Push oldest first so the stack still lists the
        // newest result on top (same as during the session).
        for (int index = history.size() - 1;
             index >= 0;
             index--) {

            Account.AssessmentEntry entry =
                    history.get(index);

            ASSESSMENT_STACK.push(
                    new AssessmentRecord(
                            entry.getName(),
                            entry.getScore(),
                            entry.getTotalItems(),
                            entry.getPercentage()
                    )
            );

            /*
             * Rebuild MODULE_SCORES from saved module
             * records ("Module 3" but not
             * "Module 3 - Lesson 2" or post-tests) so
             * the tier gate survives an app restart.
             */
            String entryName = entry.getName();

            if (entryName != null
                    && entryName.startsWith("Module ")
                    && !entryName.contains("Lesson")
                    && !entryName.contains("Post-Test")) {

                try {
                    int moduleNumber = Integer.parseInt(
                            entryName
                                    .substring(7)
                                    .trim()
                    );

                    MODULE_SCORES.put(
                            moduleNumber,
                            entry.getPercentage()
                    );

                } catch (Exception ignored) {
                    // Skip malformed record names
                }
            }
        }

        // -----------------------------------------------------
        // 2. DIAGNOSTIC RESULT + BADGE
        // -----------------------------------------------------

        boolean hasDiagnosticRecord = false;

        for (AssessmentRecord record : ASSESSMENT_STACK) {
            if (record.assessmentName().equalsIgnoreCase(
                    "Diagnostic Test")) {
                hasDiagnosticRecord = true;
                break;
            }
        }

        if (account.getBadges() != null
                && !account.getBadges().isEmpty()) {

            diagnosticVocabularyScore = account.getVocabularyScore();
            diagnosticSentenceScore = account.getSentenceScore();
            diagnosticReadingScore = account.getReadingScore();
            diagnosticTotalScore = account.getTotalScore();
            diagnosticPercentage = (int) Math.round(((double) diagnosticTotalScore / 25.0) * 100.0);

            setBadgeInformation(account.getBadges().get(0));

            // Older accounts may not have the history
            // saved yet -> rebuild the diagnostic record.
            if (!hasDiagnosticRecord) {
                ASSESSMENT_STACK.addLast(
                        new AssessmentRecord("Diagnostic Test", diagnosticTotalScore, 25, diagnosticPercentage)
                );
                hasDiagnosticRecord = true;
            }
        }

        diagnosticResultStored = hasDiagnosticRecord;

        // -----------------------------------------------------
        // 3. MODULE PROGRESS + CURRENT MODULE
        //    + ASSIGNED-MODULE PROGRESS
        // -----------------------------------------------------

        int savedHighest = account.getHighestCompletedModule();
        int savedCurrent = account.getCurrentModule();

        if (savedHighest > 0) {
            highestCompletedModule = savedHighest;
            if (savedCurrent > 0) {
                currentModuleNumber = savedCurrent;
            } else {
                currentModuleNumber =
                        Math.min(
                                TOTAL_MODULES,
                                savedHighest + 1
                        );
            }

            /*
             * Badges are NOT upgraded from module counts.
             * They only advance through
             * evaluateTierPostTest(...) with >= 80%.
             */

        } else if (!account.getBadges().isEmpty()) {

            /*
             * Same placement rules as
             * storeDiagnosticResult:
             * Seedling -> Module 1, Sprout -> Module 5,
             * Blooming -> Module 9, Master -> Module 13
             */
            currentModuleNumber = getStartingModuleForBadge(currentBadgeName);

            highestCompletedModule = Math.max(0, currentModuleNumber - 1);
        }

        // -----------------------------------------------------
        // 4. MINUTES OF THE WEEK
        // -----------------------------------------------------

        ArrayList<Double> savedMinutes =
                new ArrayList<>(
                        account.getWeeklyMinutes()
                );

        if (savedMinutes.size() >= 7) {

            DayOfWeek[] weekOrder = {
                    DayOfWeek.MONDAY,
                    DayOfWeek.TUESDAY,
                    DayOfWeek.WEDNESDAY,
                    DayOfWeek.THURSDAY,
                    DayOfWeek.FRIDAY,
                    DayOfWeek.SATURDAY,
                    DayOfWeek.SUNDAY
            };

            for (int dayIndex = 0;
                 dayIndex < weekOrder.length;
                 dayIndex++) {

                WEEKLY_SCREEN_TIME.addDay(
                        weekOrder[dayIndex],
                        savedMinutes.get(dayIndex)
                );
            }

            weeklyListInitialized = true;

        } else {

            // No saved minutes yet -> start the week
            // empty so later saves always carry all
            // seven days
            DayOfWeek[] weekOrder = {
                    DayOfWeek.MONDAY,
                    DayOfWeek.TUESDAY,
                    DayOfWeek.WEDNESDAY,
                    DayOfWeek.THURSDAY,
                    DayOfWeek.FRIDAY,
                    DayOfWeek.SATURDAY,
                    DayOfWeek.SUNDAY
            };

            for (DayOfWeek day : weekOrder) {
                WEEKLY_SCREEN_TIME.addDay(day, 0.0);
            }

            weeklyListInitialized = true;
        }

        /*
         * Derive the gated progression state from the
         * restored badge and module scores:
         *   - currentTier comes from the badge
         *   - the post-test gate arms automatically when
         *     all four modules of that tier are done
         */
        currentTier = Math.max(1, account.getCurrentTier());
        pendingTierPostTest = account.getPendingTierPostTest();
        currentTierPostTestPassed = account.isCurrentTierPostTestPassed();

        if (currentTier == 0) {
            currentTier =
                    getTierForBadgeName(
                            currentBadgeName
                    );
        }

        int gateTierStart =
                getTierStartModule(currentTier);

        int gateTierEnd =
                getTierEndModule(currentTier);

        /*
         * Restore the weak-module review list saved from
         * a failed post-test, so the "Review Module X"
         * remediation loop continues after the app is
         * closed and reopened. Only modules inside the
         * active tier are accepted.
         */
        weakModulesToReview.clear();

        if (pendingTierPostTest != 0) {

            for (Integer weakModule :
                    account.getWeakModules()) {

                if (weakModule != null
                        && weakModule >= gateTierStart
                        && weakModule <= gateTierEnd) {

                    weakModulesToReview.add(weakModule);
                }
            }
        }

        System.out.println("Current Tier = " + currentTier);
        System.out.println("Pending Tier Post Test = " + pendingTierPostTest);
        System.out.println("Current Tier Post Test Passed = " + currentTierPostTestPassed);
        System.out.println("Completed Modules = " + MODULE_SCORES.keySet());

        rebuildModuleQueue();

        System.out.println("Recommended Module = " + MODULE_QUEUE.peek());
        System.out.println("Full Queue = " + MODULE_QUEUE);
    }

    // =========================================================
    // PUBLIC METHOD FOR RESULTS CONTROLLER
    // =========================================================

    /*
     * Call this from ResultsController after calculating the
     * diagnostic result.
     */
    public static void storeDiagnosticResult(
            int vocabularyScore,
            int sentenceScore,
            int readingScore,
            int totalScore,
            String badgeName
    ) {
        diagnosticVocabularyScore = vocabularyScore;
        diagnosticSentenceScore = sentenceScore;
        diagnosticReadingScore = readingScore;
        diagnosticTotalScore = totalScore;

        diagnosticPercentage = (int) Math.round(
                ((double) totalScore / 25.0) * 100.0
        );

        setBadgeInformation(badgeName);

        /*
         * The diagnostic badge decides the starting tier
         * (Seedling -> tier 1, Sprout -> tier 2, ...).
         * No tier is "passed" yet: the post-test gates
         * open as the student completes each tier.
         */
        currentTier = getTierForBadgeName(currentBadgeName);
        currentTierPostTestPassed = false;
        pendingTierPostTest = 0;
        weakModulesToReview.clear();

        /*
         * The diagnostic badge determines the first module that
         * the learner can take.
         *
         * Seedling Badge         -> Module 1
         * Sprout Badge           -> Module 5
         * Blooming Reader Badge  -> Module 9
         * Read Bloom Master      -> Module 13
         */
        currentModuleNumber = getStartingModuleForBadge(currentBadgeName);

        /*
         * All modules below the badge's first module are considered
         * already accessible because the diagnostic result placed
         * the learner at a higher level.
         */
        highestCompletedModule = Math.max(0, currentModuleNumber - 1);

        // Replace any previous diagnostic record so a
        // retake updates the assessment result instead
        // of duplicating it.
        ASSESSMENT_STACK.removeIf(
                record -> record.assessmentName()
                        .equalsIgnoreCase(
                                "Diagnostic Test"
                        )
        );

        ASSESSMENT_STACK.push(
                new AssessmentRecord(
                        "Diagnostic Test",
                        totalScore,
                        25,
                        diagnosticPercentage
                )
        );
        diagnosticResultStored = true;

        /*
         * REFRESH: the new diagnostic sub-scores
         * change VOCABULARY/SENTENCE/READING mastery,
         * so the difficulty analysis is recomputed and
         * MODULE_QUEUE is rebuilt in personalized
         * order. ASSESSMENT_STACK and WEEKLY_SCREEN_TIME
         * are untouched.
         */
        rebuildModuleQueue();

        // Persist diagnostic result + progress into
        // the JSON file
        saveUserProgressToJSON();
    }

    // =========================================================
    // PUBLIC METHOD FOR MODULE CONTROLLER
    // =========================================================

    /*
     * Call this method from ReadBloomController when the learner
     * finishes the complete current module assessment.
     */
    public static void completeCurrentModule(
            int moduleNumber,
            int score,
            int totalItems
    ) {
        int safeTotal = Math.max(1, totalItems);
        int percentage = (int) Math.round(
                ((double) score / safeTotal) * 100.0);

        ASSESSMENT_STACK.push(new AssessmentRecord(
                "Module " + moduleNumber,
                score,
                totalItems,
                percentage)
        );

        // Remember this module's percentage so the tier
        // gate can check it and flag weak modules.
        MODULE_SCORES.put(moduleNumber, percentage);

        // A retaken module no longer needs remediation.
        weakModulesToReview.remove(
                Integer.valueOf(moduleNumber)
        );

        highestCompletedModule = Math.max(
                highestCompletedModule,
                moduleNumber
        );

        int tier = getTierOfModule(moduleNumber);
        int tierStart = getTierStartModule(tier);
        int tierEnd = getTierEndModule(tier);

        if (tier == currentTier) {

            if (areAllModulesInTierCompleted(
                    tierStart, tierEnd)) {

                /*
                 * All four modules of the current tier are
                 * finished -> DO NOT jump to the next tier.
                 * Arm the post-test gate instead; the next
                 * tier unlocks only after >= 80% on the
                 * tier post-test.
                 */
                pendingTierPostTest = tier;
                currentTierPostTestPassed = false;
                currentModuleNumber = moduleNumber;

                BloomBeePopupManager.showPopup(
                        BloomBeePopupManager.BloomBeeType.POST_TEST_READY,
                        "Amazing!\n\nYou've finished all modules in this tier.\n\nYou're ready for the Tier Post-Test."
                );

            } else {

                // Move to the first still-incomplete
                // module of this tier.
                currentModuleNumber = tierStart;

                for (int module = tierStart;
                     module <= tierEnd;
                     module++) {

                    if (!MODULE_SCORES
                            .containsKey(module)) {
                        currentModuleNumber = module;
                        break;
                    }
                }
            }
        }

        /*
         * NOTE: badges are intentionally NOT upgraded here.
         * Badge/tier advancement happens only inside
         * evaluateTierPostTest(...) with >= 80%.
         */

        /*
         * REFRESH: the new module percentage feeds
         * MODULE_SCORES, so the difficulty analysis and
         * the personalized MODULE_QUEUE order are
         * recomputed (retry rule now sees this module).
         * ASSESSMENT_STACK and WEEKLY_SCREEN_TIME are
         * untouched.
         */
        rebuildModuleQueue();

        // Persist module score + current module +
        // assigned progress into the JSON file
        saveUserProgressToJSON();
    }

    // =========================================================
    // TIER HELPERS
    // =========================================================

    private static int getTierStartModule(int tier) {
        return (tier - 1) * MODULES_PER_BADGE + 1;
    }

    private static int getTierEndModule(int tier) {
        return getTierStartModule(tier)
                + MODULES_PER_BADGE - 1;
    }

    private static int getTierOfModule(int moduleNumber) {
        return ((moduleNumber - 1) / MODULES_PER_BADGE) + 1;
    }

    private static String getBadgeNameForTier(int tier) {
        return switch (tier) {
            case 2 -> "Sprout Badge";
            case 3 -> "Blooming Reader Badge";
            case 4 -> "Read Bloom Master Badge";
            default -> "Seedling Badge";
        };
    }

    private static int getTierForBadgeName(
            String badgeName) {

        if (badgeName == null) {
            return 1;
        }

        String normalized = badgeName.toLowerCase();

        if (normalized.contains("master")) {
            return 4;
        }
        if (normalized.contains("blooming")) {
            return 3;
        }
        if (normalized.contains("sprout")) {
            return 2;
        }
        return 1;
    }

    /*
     * True when every module of the tier range has a
     * recorded score in MODULE_SCORES.
     */
    public static boolean areAllModulesInTierCompleted(
            int tierStartModule,
            int tierEndModule
    ) {
        for (int moduleNumber = tierStartModule;
             moduleNumber <= tierEndModule;
             moduleNumber++) {

            if (!MODULE_SCORES
                    .containsKey(moduleNumber)) {
                return false;
            }
        }
        return true;
    }

    // =========================================================
    // DIFFICULTY ANALYSIS
    // =========================================================

    private static double clamp01(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }

    /*
     * Skill focus of a module (1..16) from the fixed map.
     */
    private static SkillFocus getSkillFocus(
            int moduleNumber) {

        if (moduleNumber < 1
                || moduleNumber > TOTAL_MODULES) {
            return SkillFocus.VOCABULARY;
        }

        return MODULE_SKILL_FOCUS[moduleNumber - 1];
    }

    /*
     * Module difficulty rating on a 0.0 - 1.0 scale.
     *
     * Foundational in tier 1 (0.00-0.15) and increasingly
     * advanced through tiers 2-4 (up to ~0.90), with the
     * 3rd/4th module of each tier slightly harder than
     * the 1st/2nd so difficulty scales both across and
     * inside every tier.
     */
    private static double getModuleDifficulty(
            int moduleNumber) {

        int tier = getTierOfModule(moduleNumber);
        int index =
                (moduleNumber - 1) % MODULES_PER_BADGE;

        double tierBase = (tier - 1) * 0.25;
        double withinTierStep =
                (index >= 2 ? 0.10 : 0.0)
                        + (index % 2) * 0.05;

        return clamp01(tierBase + withinTierStep);
    }

    /*
     * Mastery ratio (0.0 - 1.0) for a skill area.
     *
     * Combines:
     *   1. the diagnostic sub-score ratio
     *      (Vocabulary /10, Sentence /5, Reading /10)
     *   2. the average percentage of completed modules
     *      whose skill focus matches (MODULE_SCORES,
     *      which mirrors ASSESSMENT_STACK module records)
     *
     * The diagnostic anchors the baseline (50%) and the
     * module performance adjusts it (50%). With no module
     * scores yet, the diagnostic ratio is used alone.
     */
    private static double getSkillMastery(
            SkillFocus focus) {

        double diagnosticRatio = switch (focus) {
            case VOCABULARY ->
                    clamp01(diagnosticVocabularyScore / 10.0);
            case SENTENCE ->
                    clamp01(diagnosticSentenceScore / 5.0);
            case READING ->
                    clamp01(diagnosticReadingScore / 10.0);
        };

        double moduleTotal = 0.0;
        int moduleCount = 0;

        for (Map.Entry<Integer, Integer> entry :
                MODULE_SCORES.entrySet()) {

            if (getSkillFocus(entry.getKey()) == focus) {
                moduleTotal +=
                        clamp01(entry.getValue() / 100.0);
                moduleCount++;
            }
        }

        if (moduleCount == 0) {
            return diagnosticRatio;
        }

        double moduleRatio = moduleTotal / moduleCount;

        return clamp01(
                0.5 * diagnosticRatio + 0.5 * moduleRatio
        );
    }

    /*
     * The learner's lowest mastery area (ties resolve to
     * VOCABULARY, then SENTENCE, for determinism).
     */
    private static SkillFocus getWeakestSkillFocus() {

        SkillFocus weakest = SkillFocus.VOCABULARY;
        double weakestValue =
                getSkillMastery(SkillFocus.VOCABULARY);

        double sentenceValue =
                getSkillMastery(SkillFocus.SENTENCE);
        if (sentenceValue < weakestValue) {
            weakest = SkillFocus.SENTENCE;
            weakestValue = sentenceValue;
        }

        double readingValue =
                getSkillMastery(SkillFocus.READING);
        if (readingValue < weakestValue) {
            weakest = SkillFocus.READING;
        }

        return weakest;
    }

    /*
     * The learner's overall current reading level
     * (average mastery), used for the difficulty gap.
     */
    private static double getLearnerLevel() {
        return (getSkillMastery(SkillFocus.VOCABULARY)
                + getSkillMastery(SkillFocus.SENTENCE)
                + getSkillMastery(SkillFocus.READING)) / 3.0;
    }

    // =========================================================
    // RECOMMENDATION RULES & PERSONALIZED RANKING
    // =========================================================

    /*
     * One ranked candidate module for the PriorityQueue.
     * Lower priority value = recommended earlier.
     */
    private record RankedModule(
            int moduleNumber,
            SkillFocus focus,
            double priority
    ) {}

    /*
     * Builds the personalized recommendation order for the
     * learner's ACTIVE tier using a PriorityQueue (min-heap
     * by priority, module number as the tie-breaker).
     *
     * Deterministic rules:
     *
     * RULE 1 - Performance / Retry:
     *   A completed module scored below mastery is boosted
     *   to the very front for re-attempt: <70% -> -200,
     *   <80% -> -150. Modules at >=80% are finished and
     *   are not candidates.
     *
     * RULE 2 - Weakest-Skill Priority:
     *   Uncompleted modules whose skill focus matches the
     *   learner's lowest mastery score get -100.
     *
     * RULE 3 - Difficulty-Fit:
     *   |module difficulty - learner level| * 30 (closer
     *   fit = smaller value = earlier), plus +50 when the
     *   module sits more than 0.30 above the learner's
     *   level so oversized upward difficulty jumps are
     *   avoided while still preferring a small challenge.
     *
     * Candidates never leave the active tier, so nothing
     * crosses a post-test gate.
     */
    private static List<Integer> recommendModules() {

        SkillFocus weakest = getWeakestSkillFocus();
        double learnerLevel = getLearnerLevel();

        int tierStart = getTierStartModule(currentTier);
        int tierEnd = getTierEndModule(currentTier);

        PriorityQueue<RankedModule> heap =
                new PriorityQueue<>(
                        Comparator
                                .comparingDouble(
                                        RankedModule::priority
                                )
                                .thenComparingInt(
                                        RankedModule::moduleNumber
                                )
                );

        for (int moduleNumber = tierStart;
             moduleNumber <= tierEnd;
             moduleNumber++) {

            Integer recorded = MODULE_SCORES.get(moduleNumber);
            boolean uncompleted = recorded == null;
            boolean needsRetry = weakModulesToReview.contains(moduleNumber);

            // Only uncompleted or below-mastery modules
            // of the ACTIVE tier are candidates.
            if (!uncompleted && !needsRetry) {
                continue;
            }

            SkillFocus focus =
                    getSkillFocus(moduleNumber);

            double priority = 0.0;

            // ---- RULE 1: Performance / Retry ----
            if (needsRetry) {
                priority += (recorded < 70)
                        ? -200.0
                        : -150.0;
            }

            // ---- RULE 2: Weakest-Skill Priority ----
            if (focus == weakest) {
                priority -= 100.0;
            }

            // ---- RULE 3: Difficulty-Fit ----
            double moduleDifficulty =
                    getModuleDifficulty(moduleNumber);

            double gap =
                    moduleDifficulty - learnerLevel;

            priority += Math.abs(gap) * 30.0;

            if (gap > 0.30) {
                // Too far above the learner's level:
                // penalize the big upward jump.
                priority += 50.0;
            }

            heap.offer(new RankedModule(
                    moduleNumber, focus, priority
            ));
        }

        // Drain the min-heap: best priority first.
        List<Integer> recommended = new ArrayList<>();

        while (!heap.isEmpty()) {
            recommended.add(
                    heap.poll().moduleNumber()
            );
        }

        return recommended;
    }

    /*
     * Short personalization summary shown on the existing
     * CurrentModulesAssessmentResult label (no FXML
     * changes): recommended module, its skill focus and
     * the reason it was chosen.
     */
    private static String buildRecommendationSummary() {

        if (isTierPostTestReady()) {
            return "All tier modules done - take the "
                    + "Tier Post-Test!";
        }

        if (isWeakModuleReviewPending()) {
            return "Review Module "
                    + weakModulesToReview.get(0)
                    + " first (weak module flagged by "
                    + "the post-test).";
        }

        Integer recommended = MODULE_QUEUE.peek();

        if (recommended == null) {
            return "Complete the diagnostic test to "
                    + "get recommendations.";
        }

        int moduleNumber = recommended;
        SkillFocus focus = getSkillFocus(moduleNumber);
        Integer recorded =
                MODULE_SCORES.get(moduleNumber);

        int masteryPercent = (int) Math.round(
                getSkillMastery(focus) * 100.0
        );

        String reason;

        if (recorded != null && recorded < 80) {
            // Rule 1: retry
            reason = "retry - scored only " + recorded
                    + "%";
        } else if (focus == getWeakestSkillFocus()) {
            // Rule 2: weakest skill
            reason = "your weakest skill ("
                    + masteryPercent + "% mastery)";
        } else {
            // Rule 3: difficulty fit
            reason = "best difficulty fit ("
                    + masteryPercent + "% mastery)";
        }

        return "Recommended: Module " + moduleNumber
                + " - " + focus + " - " + reason + ".";
    }

    /*
     * Writes the personalization summary onto the
     * existing CurrentModulesAssessmentResult label -
     * no FXML or layout changes required.
     */
    private void displayRecommendationSummary() {

        if (CurrentModulesAssessmentResult == null) {
            return;
        }

        CurrentModulesAssessmentResult.setText(
                buildRecommendationSummary()
        );

        // Show the right BloomBee popup for the current
        // situation (weak module / post-test / new
        // recommendation) with accurate module details.
        showDashboardBloomBeePopup();
    }

    // =========================================================
    // TIER POST-TEST GATE (>= 80% to advance)
    // =========================================================

    /*
     * True when the current tier's four modules are done
     * and the post-test is the only thing left.
     */
    private static boolean isTierPostTestReady() {
        return pendingTierPostTest == currentTier
                && !currentTierPostTestPassed
                && weakModulesToReview.isEmpty();
    }

    /*
     * True while weak modules must be reviewed before
     * the post-test can be retaken.
     */
    private static boolean isWeakModuleReviewPending() {
        return pendingTierPostTest == currentTier
                && !weakModulesToReview.isEmpty();
    }

    /*
     * Called by ReadBloomController after the tier
     * post-test finishes.
     *
     * >= 80% : pass -> badge + tier advance, next tier's
     *          first module (5, 9 or 13) unlocks.
     * <  80% : fail  -> no unlock; weak modules of the
     *          current tier are queued for review and the
     *          post-test stays available to retake.
     */
    public static void evaluateTierPostTest(
            int tier,
            int score,
            int totalItems
    ) {
        int safeTotal = Math.max(1, totalItems);
        int percentage = (int) Math.round(
                ((double) score / safeTotal) * 100.0);

        String recordName =
                "Tier " + tier + " Post-Test";

        // Replace a previous attempt of the same
        // post-test instead of duplicating it.
        ASSESSMENT_STACK.removeIf(
                record -> record.assessmentName()
                        .equalsIgnoreCase(recordName)
        );

        ASSESSMENT_STACK.push(new AssessmentRecord(
                recordName,
                score,
                safeTotal,
                percentage)
        );

        if (percentage >= 80) {

            // ----- PASS: unlock the next tier -----
            currentTierPostTestPassed = true;
            pendingTierPostTest = 0;
            weakModulesToReview.clear();

            if (tier < 4) {

                // Seedling -> Sprout -> Blooming Reader
                // -> Read Bloom Master
                currentTier = tier + 1;
                setBadgeInformation(getBadgeNameForTier(currentTier));

                ArrayList<String> updatedBadges = new ArrayList<>();
                updatedBadges.add(currentBadgeName);
                AccountManager.saveDiagnosticResult(
                        storedStudentID,
                        storedUserName,
                        diagnosticVocabularyScore,
                        diagnosticSentenceScore,
                        diagnosticReadingScore,
                        updatedBadges,
                        currentBadgeImagePath
                );

                // Unlock the first module of the next
                // tier (5, 9 or 13) and rebuild the
                // queue from there.
                currentModuleNumber =
                        getTierStartModule(currentTier);

                // ----- Badge Upgrade popup -----
                BloomBeePopupManager.showPopup(
                        BloomBeePopupManager.BloomBeeType.BADGE_UPGRADE,
                        "Congratulations!\n\nYou've unlocked the "
                                + getBadgeNameForTier(currentTier)
                                + " and a new set of learning modules!"
                );

            } else {

                // Final Mastery Post-Test passed:
                // stay on tier 4 with the Master badge.
                currentTier = 4;
                setBadgeInformation(
                        getBadgeNameForTier(4)
                );
                currentModuleNumber = TOTAL_MODULES;

                // ----- Final Mastery popup -----
                BloomBeePopupManager.showPopup(
                        BloomBeePopupManager.BloomBeeType.BADGE_UPGRADE,
                        "Congratulations!\n\nYou've passed the "
                                + "Final Mastery Post-Test and "
                                + "mastered every module - "
                                + "you're a Read Bloom Master!"
                );
            }

        } else {

            // ----- FAIL: remediation loop -----
            currentTierPostTestPassed = false;
            pendingTierPostTest = tier;

            weakModulesToReview.clear();

            int tierStart = getTierStartModule(tier);
            int tierEnd = getTierEndModule(tier);

            // Weak modules = current-tier modules below
            // 80%...
            for (int module = tierStart;
                 module <= tierEnd;
                 module++) {

                Integer modulePercentage =
                        MODULE_SCORES.get(module);

                if (modulePercentage != null
                        && modulePercentage < 80) {
                    weakModulesToReview.add(module);
                }
            }

            // ...or, if every module scored >= 80, the
            // lowest-scoring module(s) of the tier.
            if (weakModulesToReview.isEmpty()) {

                int lowest = Integer.MAX_VALUE;

                for (int module = tierStart;
                     module <= tierEnd;
                     module++) {

                    Integer modulePercentage =
                            MODULE_SCORES.get(module);

                    if (modulePercentage != null
                            && modulePercentage < lowest) {
                        lowest = modulePercentage;
                    }
                }

                if (lowest != Integer.MAX_VALUE) {
                    for (int module = tierStart;
                         module <= tierEnd;
                         module++) {

                        Integer modulePercentage =
                                MODULE_SCORES.get(module);

                        if (modulePercentage != null
                                && modulePercentage
                                == lowest) {
                            weakModulesToReview.add(
                                    module
                            );
                        }
                    }
                }
            }

            // The student reviews the weak modules first;
            // the post-test becomes available again once
            // the review is done.
            if (!weakModulesToReview.isEmpty()) {
                currentModuleNumber =
                        weakModulesToReview.get(0);
            }

            /*
             * Post-Test Failed popup - the weak modules
             * are known by now, so the message names the
             * exact modules the student will retake.
             */
            BloomBeePopupManager.showPopup(
                    BloomBeePopupManager.BloomBeeType.POST_TEST_FAILED,
                    "Don't worry!\n\nLet's revisit "
                            + formatModuleList(
                            weakModulesToReview)
                            + " to strengthen your skills "
                            + "before trying again."
            );
        }

        // Rebuild the queue (weak modules first when
        // remediating, next tier when passing).
        rebuildModuleQueue();

        System.out.println("=== AFTER POST TEST ===");
        System.out.println("currentTier = " + currentTier);
        System.out.println("pendingTierPostTest = "
                + pendingTierPostTest);
        System.out.println("currentTierPostTestPassed = "
                + currentTierPostTestPassed);

        // Persist tier state, scores and the new
        // assessment record into the JSON file.
        saveUserProgressToJSON();
    }

    // =========================================================
    // PUBLIC METHOD FOR LESSON RESULTS
    // =========================================================

    /*
     * Call this from ReadBloomController each time a
     * lesson is finished so the lesson score appears in
     * the assessment result and is saved in the JSON.
     */
    public static void storeLessonResult(
            int moduleNumber,
            int lessonNumber,
            int score,
            int totalItems
    ) {
        int safeTotal = Math.max(1, totalItems);
        int percentage = (int) Math.round(
                ((double) score / safeTotal) * 100.0);

        ASSESSMENT_STACK.push(new AssessmentRecord(
                "Module " + moduleNumber
                        + " - Lesson " + lessonNumber,
                score,
                totalItems,
                percentage)
        );

        // Persist lesson score into the JSON file
        saveUserProgressToJSON();
    }

    // =========================================================
    // SAVE ALL PROGRESS TO THE JSON FILE
    // =========================================================

    /*
     * Writes the current module, highest completed
     * module, assigned-module progress, assessment
     * history (diagnostic + module + lesson scores),
     * and weekly minutes to data/accounts.json for the
     * logged-in user.
     */
    private static void saveUserProgressToJSON() {

        if (storedStudentID == null
                || storedStudentID.isBlank()
                || storedStudentID
                .equals("No student ID")) {
            return;
        }

        ArrayList<Account.AssessmentEntry> history =
                new ArrayList<>();

        for (AssessmentRecord record : ASSESSMENT_STACK) {

            history.add(
                    new Account.AssessmentEntry(
                            record.assessmentName(),
                            record.score(),
                            record.totalItems(),
                            record.percentage()
                    )
            );
        }

        System.out.println("=== SAVING ===");
        System.out.println("currentTier = " + currentTier);
        System.out.println("pendingTierPostTest = " + pendingTierPostTest);
        System.out.println("currentTierPostTestPassed = " + currentTierPostTestPassed);
        System.out.println("Badge = " + currentBadgeName);

        AccountManager.saveUserProgress(
                storedStudentID,
                storedUserName,
                currentModuleNumber,
                highestCompletedModule,
                computeAssignedModuleProgress(),
                history,
                WEEKLY_SCREEN_TIME.getMinutesForward(),
                new ArrayList<>(weakModulesToReview),
                currentTier,
                pendingTierPostTest,
                currentTierPostTestPassed
        );
    }

    // =========================================================
    // GO BACK TO DASHBOARD AFTER MODULE ASSESSMENT
    // =========================================================

    /*
     * This method can be called by ReadBloomController after the
     * module assessment is complete.
     */
    public static void returnToMainDashboard(Node sourceNode) {
        try {Parent root = FXMLLoader.load(DashBoardController.class.getResource(MAIN_DASHBOARD_FXML));
            Stage stage = (Stage) sourceNode
                    .getScene()
                    .getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }

    // =========================================================
    // USER INFORMATION
    // =========================================================

    private void displayUserInformation() {
        if (UserName != null) {
            UserName.setText(storedUserName);
        }
        if (UserEmail != null) {
            UserEmail.setText(storedUserEmail);
        }
        if (UserID != null) {
            UserID.setText(storedStudentID);
        }
        if (UserProfile != null) {
            UserProfile.setImage(
                    loadImage(DEFAULT_PROFILE_IMAGE)
            );
        }
    }

    // =========================================================
    // BADGE
    // =========================================================

    private static void setBadgeInformation(String badgeName) {

        if (badgeName == null || badgeName.isBlank()) {
            badgeName = getBadgeFromPercentage(
                    diagnosticPercentage
            );
        }

        String normalizedBadge = badgeName
                .toLowerCase()
                .trim();

        if (normalizedBadge.contains("master")) {
            currentBadgeName =
                    "Read Bloom Master Badge";

            currentBadgeImagePath =
                    MASTER_BADGE_IMAGE;

        } else if (normalizedBadge.contains("blooming")) {
            currentBadgeName =
                    "Blooming Reader Badge";

            currentBadgeImagePath =
                    BLOOMING_READER_BADGE_IMAGE;

        } else if (normalizedBadge.contains("sprout")) {
            currentBadgeName =
                    "Sprout Badge";

            currentBadgeImagePath =
                    SPROUT_BADGE_IMAGE;

        } else {
            currentBadgeName =
                    "Seedling Badge";

            currentBadgeImagePath =
                    SEEDLING_BADGE_IMAGE;
        }
    }

    private static String getBadgeFromPercentage(
            int percentage
    ) {
        if (percentage < 50) {
            return "Seedling Badge";
        }
        if (percentage < 70) {
            return "Sprout Badge";
        }
        if (percentage < 90) {
            return "Blooming Reader Badge";
        }
        return "Read Bloom Master Badge";
    }

    private void displayCurrentBadge() {
        String badgeDisplayName;

        switch (currentBadgeName) {
            case "Seedling Badge" -> badgeDisplayName = "Current Badge:\nBeginner";
            case "Sprout Badge" -> badgeDisplayName = "Current Badge:\nIntermediate";
            case "Blooming Reader Badge" -> badgeDisplayName = "Current Badge:\nAdvanced";
            case "Read Bloom Master Badge" -> badgeDisplayName = "Current Badge:\nMaster";
            default -> badgeDisplayName = "Current Badge: Beginner";
        }

        if (Current_Badge != null) {
            Current_Badge.setText(badgeDisplayName);
        }

        if (UserBadge != null) {
            UserBadge.setImage(loadImage(currentBadgeImagePath));
        }
    }

    private static int getStartingModuleForBadge(
            String badgeName
    ) {
        if (badgeName == null) {
            return 1;
        }

        String normalizedBadge = badgeName
                .toLowerCase()
                .trim();

        if (normalizedBadge.contains("master")) {
            return 13;
        }

        if (normalizedBadge.contains("blooming")) {
            return 9;
        }

        if (normalizedBadge.contains("sprout")) {
            return 5;
        }

        return 1;
    }

    // =========================================================
    // MODULE QUEUE
    // =========================================================

    private static void rebuildModuleQueue() {

        MODULE_QUEUE.clear();

        /*
         * Weak-module remediation: queue the flagged
         * weak modules of the current tier FIRST so the
         * student retakes those activities before the
         * tier post-test becomes available again.
         */
        if (isWeakModuleReviewPending()) {

            for (int weakModule : weakModulesToReview) {
                MODULE_QUEUE.offer(weakModule);
            }

            int tierStart =
                    getTierStartModule(currentTier);
            int tierEnd =
                    getTierEndModule(currentTier);

            for (int module = tierStart;
                 module <= tierEnd;
                 module++) {

                if (!weakModulesToReview.contains(module)) {
                    MODULE_QUEUE.offer(module);
                }
            }

            return;
        }

        /*
         * PERSONALIZED ORDER: fill the queue with the
         * active tier's candidates in the order produced
         * by the PriorityQueue recommendation engine
         * (retry / weakest-skill / difficulty-fit rules).
         * getCurrentModuleFromQueue() then hands the
         * best-ranked module to displayCurrentModule()
         * and ContinueCurrentMod.
         */
        List<Integer> recommended = recommendModules();

        for (int moduleNumber : recommended) {
            MODULE_QUEUE.offer(moduleNumber);
        }

        System.out.println("Recommended order: " + recommended);

        System.out.println("Queue contents: " + MODULE_QUEUE);

        /*
         * Tail: keep the previous linear behaviour for
         * anything not already queued (completed modules
         * of the current tier for extra practice, plus
         * later modules that are already unlocked). The
         * queue therefore never behaves differently for
         * locked modules - isModuleAccessible(...) still
         * gates them at open time.
         */
        Set<Integer> queued = new HashSet<>(recommended);

        int firstModule =
                Math.max(1, currentModuleNumber);

        for (int module = firstModule;
             module <= TOTAL_MODULES;
             module++) {

            if (!queued.contains(module)) {
                MODULE_QUEUE.offer(module);
            }
        }
    }

    private static int getCurrentModuleFromQueue() {

        Integer module = MODULE_QUEUE.peek();

        if (module == null) {
            return Math.max(1, currentModuleNumber);
        }

        return module;
    }

    private void displayCurrentModule() {
        /*
         * All four modules of the current tier are done
         * and there is nothing left to review -> the
         * post-test gate takes over the main button.
         */

        System.out.println("Current Module = " + currentModuleNumber);
        System.out.println("Recommended Module = " + getCurrentModuleFromQueue());

        if (isTierPostTestReady()) {
            int tierStart = getTierStartModule(currentTier);
            if (CurrentMod != null) {
                CurrentMod.setImage(loadModuleImage(tierStart));
            }
            if (ContinueCurrentMod != null) {
                ContinueCurrentMod.setText("Take Tier Post-Test");
            }
            return;
        }

        /*
         * Failed post-test: show the first weak module
         * that must be reviewed before retaking the
         * post-test.
         */
        if (isWeakModuleReviewPending()) {

            int weakModule =
                    weakModulesToReview.get(0);

            if (CurrentMod != null) {
                CurrentMod.setImage(
                        loadModuleImage(weakModule)
                );
            }

            if (ContinueCurrentMod != null) {
                ContinueCurrentMod.setText(
                        "Review Module " + weakModule
                );
            }
            return;
        }

        int moduleNumber =
                getCurrentModuleFromQueue();

        if (CurrentMod != null) {
            CurrentMod.setImage(
                    loadModuleImage(moduleNumber)
            );
        }

        if (ContinueCurrentMod != null) {
            ContinueCurrentMod.setText(
                    "Open Module " + moduleNumber
            );
        }
    }

    // =========================================================
    // MODULE PROGRESS BAR
    // =========================================================

    private void updateModuleProgressBar() {

        if (ModuleProgress == null) {
            return;
        }

        int completedModules = MODULE_SCORES.size();

        double progress =
                (double) completedModules
                        / TOTAL_MODULES;

        ModuleProgress.setProgress(progress);
    }

    // =========================================================
    // ASSIGNED MODULE PROGRESS BAR
    // =========================================================

    /*
     * Progress inside the modules assigned to the
     * user's badge tier (e.g. Seedling = modules 1-4,
     * Sprout = modules 5-8, ...).
     */
    private static double computeAssignedModuleProgress() {

        int completedModules = MODULE_SCORES.size();

        return (double) completedModules / TOTAL_MODULES;
    }

    // =========================================================
    // MODULE IMAGE LOCKING
    // =========================================================

    private void configureModuleImages() {
        ImageView[] moduleImages = {
                Mod1, Mod2, Mod3, Mod4,
                Mod5, Mod6, Mod7, Mod8,
                Mod9, Mod10, Mod11, Mod12,
                Mod13, Mod14, Mod15, Mod16
        };

        for (int index = 0;
             index < moduleImages.length;
             index++) {
            ImageView moduleImage = moduleImages[index];

            if (moduleImage == null) {
                continue;
            }

            int moduleNumber = index + 1;

            moduleImage.setImage(
                    loadModuleImage(moduleNumber)
            );

            boolean accessible =
                    isModuleAccessible(moduleNumber);

            if (accessible) {
                unlockModuleImage(
                        moduleImage,
                        moduleNumber
                );
            } else {
                lockModuleImage(moduleImage);
            }
        }
    }

    private boolean isModuleAccessible(int moduleNumber) {

        // Completed modules always remain available
        if (MODULE_SCORES.containsKey(moduleNumber)) {
            return true;
        }

        // Weak-module remediation
        if (weakModulesToReview.contains(moduleNumber)) {
            return true;
        }

        // Current recommendation
        Integer recommendedModule = MODULE_QUEUE.peek();

        return recommendedModule != null
                && moduleNumber == recommendedModule;
    }

    private void unlockModuleImage(
            ImageView imageView,
            int moduleNumber
    ) {
        imageView.setDisable(false);
        imageView.setOpacity(1.0);
        imageView.setEffect(null);

        imageView.setPickOnBounds(true);

        imageView.setOnMouseClicked(event -> {
            if (isModuleAccessible(moduleNumber)) {
                openCurrentModule(imageView);
            }
        });
    }

    private void lockModuleImage(ImageView imageView) {
        ColorAdjust lockedEffect = new ColorAdjust();

        lockedEffect.setSaturation(-1.0);
        lockedEffect.setBrightness(0.25);
        lockedEffect.setContrast(-0.35);

        imageView.setEffect(lockedEffect);
        imageView.setOpacity(0.48);
        imageView.setDisable(true);
        imageView.setOnMouseClicked(null);
    }

    // =========================================================
    // MODULE IMAGE LOADING
    // =========================================================

    private Image loadModuleImage(int moduleNumber) {

        String exactModulePath = "/Pictures/Mod" + moduleNumber + ".png";

        Image exactModuleImage = loadImage(exactModulePath);

        if (exactModuleImage != null) {
            return exactModuleImage;
        }

        /*
         * If Module2.png through Module16.png do not yet exist,
         * use Module1.png as a temporary image.
         */
        return loadImage("/Pictures/Mod1.png");
    }

    // =========================================================
    // WEEKLY SCREEN-TIME TRACKING
    // =========================================================

    private static void initializeWeeklyScreenTime() {

        if (weeklyListInitialized) {
            return;
        }

        WEEKLY_SCREEN_TIME.addDay(DayOfWeek.MONDAY, 0.0);
        WEEKLY_SCREEN_TIME.addDay(DayOfWeek.TUESDAY, 0.0);
        WEEKLY_SCREEN_TIME.addDay(DayOfWeek.WEDNESDAY, 0.0);
        WEEKLY_SCREEN_TIME.addDay(DayOfWeek.THURSDAY, 0.0);
        WEEKLY_SCREEN_TIME.addDay(DayOfWeek.FRIDAY, 0.0);
        WEEKLY_SCREEN_TIME.addDay(DayOfWeek.SATURDAY, 0.0);
        WEEKLY_SCREEN_TIME.addDay(DayOfWeek.SUNDAY, 0.0);
        weeklyListInitialized = true;
    }

    private void startScreenTimeTracking() {
        stopScreenTimeTracking();
        screenTimeTimer = new Timeline(
                new KeyFrame(Duration.seconds(5), event -> {
                    DayOfWeek today = LocalDate.now().getDayOfWeek();
                    WEEKLY_SCREEN_TIME.addMinutes(today, 1.0);
                    System.out.println(WEEKLY_SCREEN_TIME.getMinutesForward());

                    configureWeeklyProgressChart();
                    System.out.println("Today = " + today + ", Minutes = " + WEEKLY_SCREEN_TIME.getMinutes(today));
                    saveUserProgressToJSON();
                }
                )
        );

        screenTimeTimer.setCycleCount(
                Timeline.INDEFINITE
        );

        screenTimeTimer.play();
    }

    private void stopScreenTimeTracking() {

        if (screenTimeTimer != null) {
            screenTimeTimer.stop();
            screenTimeTimer = null;

            // Save the minutes of the week (and the rest
            // of the progress) whenever the user leaves
            // this screen
            saveUserProgressToJSON();
        }
    }

    private void configureWeeklyProgressChart() {

        if (WeeklyProgress == null) {
            return;
        }

        WeeklyProgress.getData().clear();
        WeeklyProgress.setLegendVisible(false);
        WeeklyProgress.setAnimated(false);

        if (WeeklyProgress.getXAxis() instanceof CategoryAxis) {
            CategoryAxis categoryAxis =
                    (CategoryAxis) WeeklyProgress.getXAxis();

            categoryAxis.setLabel("Day");
        }

        WeeklyProgress.getYAxis()
                .setLabel("Minutes");

        XYChart.Series<String, Number> series =
                new XYChart.Series<>();

        series.setName("Screen Time");

        WeeklyTimeNode current =
                WEEKLY_SCREEN_TIME.getHead();

        while (current != null) {

            series.getData().add(
                    new XYChart.Data<>(
                            getShortDayName(
                                    current.day
                            ),
                            current.minutes
                    )
            );

            current = current.next;
        }

        WeeklyProgress
                .getData()
                .add(series);
    }

    private String getShortDayName(DayOfWeek day) {

        return switch (day) {
            case MONDAY -> "Mon";
            case TUESDAY -> "Tue";
            case WEDNESDAY -> "Wed";
            case THURSDAY -> "Thu";
            case FRIDAY -> "Fri";
            case SATURDAY -> "Sat";
            case SUNDAY -> "Sun";
        };
    }

    // =========================================================
    // ASSESSMENT STACK DISPLAY
    // =========================================================

    private void displayAssessmentHistory() {

        if (AssessmentHistoryBox != null) {

            AssessmentHistoryBox
                    .getChildren()
                    .clear();

            for (AssessmentRecord record
                    : ASSESSMENT_STACK) {

                Label resultLabel =
                        createAssessmentLabel(record);

                AssessmentHistoryBox
                        .getChildren()
                        .add(resultLabel);
            }

            if (ASSESSMENT_STACK.isEmpty()) {
                Label emptyLabel = new Label(
                        "No assessment results yet."
                );

                emptyLabel.setMaxWidth(
                        Double.MAX_VALUE
                );

                emptyLabel.setStyle(
                        "-fx-alignment: center;"
                                + "-fx-text-fill: #747b74;"
                                + "-fx-padding: 10;"
                );

                AssessmentHistoryBox
                        .getChildren()
                        .add(emptyLabel);
            }
        }

        /*
         * Supports your requested DiagnosticResult Label.
         */
        if (DiagnosticResult != null) {

            AssessmentRecord diagnostic =
                    findDiagnosticRecord();

            if (diagnostic != null) {
                DiagnosticResult.setText(
                        diagnostic.toString()
                );
            } else {
                DiagnosticResult.setText(
                        "Diagnostic Test - No result"
                );
            }
        }

        /*
         * Supports the existing label in the uploaded FXML.
         */
        if (CurrentModulesAssessmentResult != null) {

            AssessmentRecord newestRecord =
                    ASSESSMENT_STACK.peek();

            if (newestRecord != null) {
                CurrentModulesAssessmentResult.setText(
                        newestRecord.toString()
                );
            } else {
                CurrentModulesAssessmentResult.setText(
                        "No assessment result yet"
                );
            }
        }

        if (AssessmentScrollPane != null
                && AssessmentHistoryBox != null) {

            AssessmentScrollPane.setContent(
                    AssessmentHistoryBox
            );

            AssessmentScrollPane.setFitToWidth(true);
        }
    }

    private AssessmentRecord findDiagnosticRecord() {

        for (AssessmentRecord record
                : ASSESSMENT_STACK) {

            if (record.assessmentName()
                    .equalsIgnoreCase(
                            "Diagnostic Test"
                    )) {

                return record;
            }
        }

        return null;
    }

    private Label createAssessmentLabel(
            AssessmentRecord record
    ) {
        Label label = new Label(
                record.toString()
        );

        label.setMaxWidth(Double.MAX_VALUE);
        label.setMinHeight(34);
        label.setWrapText(true);
        label.setPadding(
                new Insets(6, 8, 6, 8)
        );

        label.setFont(
                Font.font(
                        "System",
                        FontWeight.BOLD,
                        12
                )
        );

        label.setTextFill(
                Color.web("#747B74")
        );

        label.setStyle(
                "-fx-background-color: #F3DE2C;"
                        + "-fx-border-color: white;"
                        + "-fx-border-width: 3;"
                        + "-fx-alignment: center;"
        );

        return label;
    }

    // =========================================================
    // BLOOMBEE IMAGES
    // =========================================================

    private void loadBloomBeeImages() {

        Image bloomBeeImage =
                loadImage(BLOOMBEE_IMAGE);

        if (BloomBee1 != null) {
            BloomBee1.setImage(bloomBeeImage);
        }

        if (BloomBee2 != null) {
            BloomBee2.setImage(bloomBeeImage);
        }

        if (BloomBee3 != null) {
            BloomBee3.setImage(bloomBeeImage);
        }
    }

    // =========================================================
    // NAVIGATION BUTTON CONFIGURATION
    // =========================================================

    private void configureNavigationButtons() {

        if (MainDashboard != null) {
            MainDashboard.setOnAction(
                    this::openMainDashboard
            );
        }

        if (Modules != null) {
            Modules.setOnAction(
                    this::openModulesDashboard
            );
        }

        if (User != null) {
            User.setOnAction(
                    this::openUserDashboard
            );
        }

        if (ContinueCurrentMod != null) {
            ContinueCurrentMod.setOnAction(
                    this::openCurrentModule
            );
        }
    }

    // =========================================================
    // NAVIGATION ACTIONS
    // =========================================================

    @FXML
    private void openMainDashboard(
            ActionEvent event
    ) {
        changeScene(
                event,
                MAIN_DASHBOARD_FXML
        );
    }

    @FXML
    private void openModulesDashboard(
            ActionEvent event
    ) {
        changeScene(
                event,
                MODULES_DASHBOARD_FXML
        );
    }

    @FXML
    private void openUserDashboard(
            ActionEvent event
    ) {
        changeScene(
                event,
                USER_DASHBOARD_FXML
        );
    }

    @FXML
    private void openCurrentModule(
            ActionEvent event
    ) {
        Node sourceNode =
                (Node) event.getSource();

        openCurrentModule(sourceNode);
    }

    private void openCurrentModule(Node sourceNode) {

        stopScreenTimeTracking();

        /*
         * Tier post-test gate: only the main dashboard
         * button ("Take Tier Post-Test") starts the
         * post-test; clicking a module image still opens
         * that module for extra practice.
         */
        if (isTierPostTestReady()
                && !(sourceNode instanceof ImageView)) {

            assessmentMode = TIER_POST_TEST_MODE;
            targetTier = currentTier;

            openReadBloomView(sourceNode);
            return;
        }

        // Regular module / weak-module review
        int moduleNumber =
                getCurrentModuleFromQueue();

        if (!isModuleAccessible(moduleNumber)) {
            System.err.println(
                    "Module " + moduleNumber
                            + " is locked."
            );
            return;
        }

        currentModuleNumber = moduleNumber;
        assessmentMode = MODULE_MODE;
        rebuildModuleQueue();

        openReadBloomView(sourceNode);
    }

    private void openReadBloomView(Node sourceNode) {

        try {
            FXMLLoader loader =
                    new FXMLLoader(
                            getClass().getResource(
                                    READ_BLOOM_VIEW_FXML
                            )
                    );

            Parent root = loader.load();

            Stage stage = (Stage) sourceNode
                    .getScene()
                    .getWindow();

            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException exception) {
            exception.printStackTrace();

            System.err.println(
                    "Unable to open "
                            + READ_BLOOM_VIEW_FXML
            );
        }
    }

    private void changeScene(
            ActionEvent event,
            String fxmlPath
    ) {
        stopScreenTimeTracking();

        try {
            FXMLLoader loader =
                    new FXMLLoader(
                            getClass().getResource(
                                    fxmlPath
                            )
                    );

            Parent root = loader.load();

            Node sourceNode =
                    (Node) event.getSource();

            Stage stage = (Stage) sourceNode
                    .getScene()
                    .getWindow();

            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException exception) {
            exception.printStackTrace();
            System.err.println(
                    "Unable to open page: "
                            + fxmlPath
            );
        }
    }

    // =========================================================
    // IMAGE LOADER
    // =========================================================

    private Image loadImage(String imagePath) {
        if (imagePath == null
                || imagePath.isBlank()) {
            return null;
        }
        try {InputStream imageStream = getClass().getResourceAsStream(imagePath);
            if (imageStream == null) {System.err.println("Image not found: " + imagePath);
                return null;
            }
            return new Image(imageStream);
        } catch (Exception exception) {
            exception.printStackTrace();
            System.err.println("Unable to load image: " + imagePath);
            return null;
        }
    }

    // =========================================================
    // GETTERS FOR READBLOOMCONTROLLER
    // =========================================================

    public static int getCurrentModuleNumber() {
        return currentModuleNumber;
    }

    public static String getCurrentBadgeName() {
        return currentBadgeName;
    }

    public static int getHighestCompletedModule() {
        return highestCompletedModule;
    }

    public static String getStoredUserName() {
        return storedUserName;
    }

    public static String getStoredUserEmail() {
        return storedUserEmail;
    }

    public static String getStoredStudentID() {
        return storedStudentID;
    }

    // =========================================================
    // DOUBLY LINKED LIST CLASSES
    // =========================================================

    private static class WeeklyTimeNode {
        private final DayOfWeek day;
        private double minutes;
        private WeeklyTimeNode previous;
        private WeeklyTimeNode next;

        private WeeklyTimeNode(
                DayOfWeek day,
                double minutes
        ) {
            this.day = day;
            this.minutes = minutes;
        }
    }

    private static class WeeklyTimeDoublyLinkedList {
        private WeeklyTimeNode head;
        private WeeklyTimeNode tail;
        public WeeklyTimeNode getHead() {
            return head;
        }

        /*
         * Removes every day so the list can be rebuilt
         * from the minutes loaded out of the JSON file.
         */
        public void clear() {
            head = null;
            tail = null;
        }

        public void addDay(DayOfWeek day, double minutes) {
            WeeklyTimeNode newNode = new WeeklyTimeNode(day, minutes);
            if (head == null) {
                head = newNode;
                tail = newNode;
                return;
            }
            tail.next = newNode;
            newNode.previous = tail;
            tail = newNode;
        }

        public void addMinutes(DayOfWeek day, double additionalMinutes) {
            WeeklyTimeNode current = head;
            while (current != null) {
                if (current.day == day) {
                    current.minutes +=
                            additionalMinutes;
                    return;
                }
                current = current.next;
            }
            addDay(day, additionalMinutes);
        }

        public double getMinutes(DayOfWeek day) {
            WeeklyTimeNode current = head;
            while (current != null) {
                if (current.day == day) {
                    return current.minutes;
                }
                current = current.next;
            }
            return 0.0;
        }

        public List<Double> getMinutesForward() {

            List<Double> minutes = new ArrayList<>();
            WeeklyTimeNode current = head;
            while (current != null) {
                minutes.add(current.minutes);
                current = current.next;
            }
            return minutes;
        }

        public List<Double> getMinutesBackward() {
            List<Double> minutes = new ArrayList<>();
            WeeklyTimeNode current = tail;
            while (current != null) {
                minutes.add(current.minutes);
                current = current.previous;
            }
            return minutes;
        }

    }
}
