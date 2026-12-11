package main.java.org.readbloom;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

import java.io.File;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class ReadBloomController {

    @FXML
    private Label headerTitleLabel;
    @FXML
    private Label headerScoreLabel;
    @FXML
    private Label timerLabel;
    @FXML
    private Label lessonIndicatorLabel;
    @FXML
    private Label mainPromptLabel;
    @FXML
    private Label feedbackLabel;
    @FXML
    private Label finalScoreLabel;
    @FXML
    private ImageView currentModuleview;
    @FXML
    private ImageView currentModuleviewLesson;
    @FXML
    private ImageView Background;
    @FXML
    private Label currentModText;

    @FXML
    private Label breakTitleLabel;
    @FXML
    private Label breakScoreLabel;

    @FXML
    private VBox startScreenPane;
    @FXML
    private VBox quizScreenPane;
    @FXML
    private VBox lessonBreakPane;
    @FXML
    private VBox resultsScreenPane;

    @FXML
    private Button optBtn1;
    @FXML
    private Button optBtn2;
    @FXML
    private Button optBtn3;
    @FXML
    private Button optBtn4;
    @FXML
    private Button startOrContinueBtn;
    @FXML
    private Button breakContinueBtn;
    @FXML
    private Button nextBtn;
    @FXML
    private Button BckToDashboard;

    private int score = 0;
    private int currentLesson = 1;
    private int highestCompletedLesson = 0;
    private int totalTasksInCurrentLesson = 0;

    // Score already earned before the current lesson
    // started, so each lesson's own score can be
    // recorded in the assessment result
    private int lessonStartScore = 0;
    private Timeline timer;
    private int secondsRemaining = 30;

    private Button returnToDashboardButton;
    private boolean moduleResultSaved = false;

    // ===== Gated tier post-test (see DashBoardController) =====
    private boolean isPostTestMode = false;
    private boolean postTestResultSaved = false;
    private final Map<Integer, Queue<Task>> tierPostTests =
            new HashMap<>();

    private static class Task {
        String prompt;
        String[] options;
        int correctIndex;

        public Task(String prompt, String[] options, int correctIndex) {
            this.prompt = prompt;
            this.options = options;
            this.correctIndex = correctIndex;
        }
    }

    private final Map<Integer, Queue<Task>> curriculum = new HashMap<>();
    private final Queue<Task> activeQueue = new LinkedList<>();
    private Task currentTask;
    private int selectedAnswer = -1;
    private Button selectedButton = null;





    @FXML
    public void initialize() {
        // seedling badge
        setupModule1Curriculum();
        setupModule2Curriculum();
        setupModule3Curriculum();
        setupModule4Curriculum();
        //
        setupModule5Curriculum();
        setupModule6Curriculum();
        setupModule7Curriculum();
        setupModule8Curriculum();
        //
        setupModule9Curriculum();
        setupModule10Curriculum();
        setupModule11Curriculum();
        setupModule12Curriculum();
        //
        setupModule13Curriculum();
        setupModule14Curriculum();
        setupModule15Curriculum();
        setupModule16Curriculum();

        updateCurrentModuleDisplay();

        int moduleNumber = DashBoardController.getCurrentModuleNumber();

        switch (moduleNumber) {
            case 1 -> setupModule1Curriculum();
            case 2 -> setupModule2Curriculum();
            case 3 -> setupModule3Curriculum();
            case 4 -> setupModule4Curriculum();
            case 5 -> setupModule5Curriculum();
            case 6 -> setupModule6Curriculum();
            case 7 -> setupModule7Curriculum();
            case 8 -> setupModule8Curriculum();
            case 9 -> setupModule9Curriculum();
            case 10 -> setupModule10Curriculum();
            case 11 -> setupModule11Curriculum();
            case 12 -> setupModule12Curriculum();
            case 13 -> setupModule13Curriculum();
            case 14 -> setupModule14Curriculum();
            case 15 -> setupModule15Curriculum();
            case 16 -> setupModule16Curriculum();
        }

        // Build the four tier post-test question banks
        setPostTest();

        /*
         * When the dashboard routes here with
         * assessmentMode = "TIER_POST_TEST", run the
         * current tier's post-test instead of a module.
         */
        if (DashBoardController.TIER_POST_TEST_MODE.equals(
                DashBoardController.assessmentMode)) {
            startTierPostTest();
        } else {
            showStartScreen();
        }

        setImageSafely(Background, "src/Pictures/MainDashBoardBg.jpg");
    }

    @FXML
    private void handleBackToDashboard(ActionEvent event) {
        DashBoardController.returnToMainDashboard(
                (Node) event.getSource()
        );
    }



    private void setPostTest(){

        Queue<Task> seedlingPostTest = new LinkedList<>();
        seedlingPostTest.add(new Task("Find the letter K", new String[]{"A. H", "B. K", "C. X", "D. N"}, 2));
        seedlingPostTest.add(new Task("What sound does BALL start with?", new String[]{"A. /b/", "B. /l/", "C. /a/", "D. /t/"}, 1));
        seedlingPostTest.add(new Task("Find the sight word LOOK", new String[]{"A. like", "B. live", "C. look", "D. love"}, 3));
        seedlingPostTest.add(new Task("Which item is used for writing?", new String[]{"A. Pencil", "B. Spoon", "C. Plate", "D. Pillow"}, 1));
        seedlingPostTest.add(new Task("Which word is an action?", new String[]{"A. Jump", "B. Desk", "C. Book", "D. Chair"}, 1));
        seedlingPostTest.add(new Task("Tom is eating lunch. Who is eating?", new String[]{"A. Lunch", "B. Tom", "C. Table", "D. School"}, 2));
        seedlingPostTest.add(new Task("The fish swims in the pond. Where is the fish?", new String[]{"A. Pond", "B. House", "C. Forest", "D. School"}, 1));
        seedlingPostTest.add(new Task("The dog _____ loudly.", new String[]{"A. Barks", "B. Chair", "C. Pencil", "D. Book"}, 1));
        seedlingPostTest.add(new Task("Who is the character in the story?", new String[]{"A. Ana", "B. House", "C. Tree", "D. Park"}, 1));
        seedlingPostTest.add(new Task("What comes first when planting?", new String[]{"A. Plant seed", "B. Harvest", "C. Eat", "D. Pick"}, 1));

        Queue<Task> sproutPostTest = new LinkedList<>();
        sproutPostTest.add(new Task(
                "A paragraph discusses dogs and their care. What is the main idea?",
                new String[]{"A. Dogs", "B. Food", "C. Toys", "D. Parks"}, 1));
        sproutPostTest.add(new Task(
                "Dogs need food and water. Which is a supporting detail?",
                new String[]{"A. Need water", "B. Dogs are animals", "C. Dogs bark", "D. Pets"}, 1));
        sproutPostTest.add(new Task(
                "The giant whale was enormous. Enormous means?",
                new String[]{"A. Tiny", "B. Huge", "C. Short", "D. Narrow"}, 2));
        sproutPostTest.add(new Task(
                "Which word is a synonym for quick?",
                new String[]{"A. Fast", "B. Slow", "C. Quiet", "D. Late"}, 1));
        sproutPostTest.add(new Task(
                "Which word is an antonym for cold?",
                new String[]{"A. Hot", "B. Chilly", "C. Cool", "D. Freezing"}, 1));
        sproutPostTest.add(new Task(
                "What comes after planting a seed?",
                new String[]{"A. Harvest", "B. Water", "C. Eat", "D. Cut"}, 2));
        sproutPostTest.add(new Task(
                "Ben studied hard and got a high grade. What happened first?",
                new String[]{"A. High grade", "B. Celebration", "C. Studying", "D. Vacation"}, 3));
        sproutPostTest.add(new Task(
                "Anna baked a cake. Who baked the cake?",
                new String[]{"A. Cake", "B. Anna", "C. Oven", "D. Kitchen"}, 2));
        sproutPostTest.add(new Task(
                "The children played in the park. Where did they play?",
                new String[]{"A. House", "B. School", "C. Park", "D. Store"}, 3));
        sproutPostTest.add(new Task(
                "Tom wore a raincoat because it was raining. Why did Tom wear a raincoat?",
                new String[]{"A. It was sunny", "B. It was raining", "C. It was hot", "D. He was tired"}, 2));

        Queue<Task> bloomingReaderPostTest = new LinkedList<>();
        bloomingReaderPostTest.add(new Task(
                "Dark clouds covered the sky and Ben carried an umbrella. Infer?",
                new String[]{"A. It may rain", "B. It is sunny", "C. It is snowing", "D. It is windy"}, 1));
        bloomingReaderPostTest.add(new Task(
                "The classroom was silent during the exam. Infer?",
                new String[]{"A. Students played", "B. Students were concentrating", "C. Students left", "D. Students slept"}, 2));
        bloomingReaderPostTest.add(new Task(
                "A news report about a typhoon. Author's purpose?",
                new String[]{"A. Entertain", "B. Inform", "C. Persuade", "D. Advertise"}, 2));
        bloomingReaderPostTest.add(new Task(
                "Vote for me as class president. Purpose?",
                new String[]{"A. Inform", "B. Entertain", "C. Persuade", "D. Explain"}, 3));
        bloomingReaderPostTest.add(new Task(
                "Cats and dogs are both pets. This is a?",
                new String[]{"A. Difference", "B. Similarity", "C. Theme", "D. Inference"}, 2));
        bloomingReaderPostTest.add(new Task(
                "Dogs bark and cats meow. This is a?",
                new String[]{"A. Similarity", "B. Difference", "C. Summary", "D. Opinion"}, 2));
        bloomingReaderPostTest.add(new Task(
                "What should every summary include?",
                new String[]{"A. Main idea", "B. Every detail", "C. Pictures", "D. Opinions"}, 1));
        bloomingReaderPostTest.add(new Task(
                "Which detail should be removed from a summary?",
                new String[]{"A. Minor detail", "B. Main idea", "C. Key fact", "D. Important event"}, 1));
        bloomingReaderPostTest.add(new Task(
                "Dogs need food, water, and exercise. Best summary?",
                new String[]{
                        "A. Dogs need care to stay healthy",
                        "B. Dogs drink water",
                        "C. Dogs exercise",
                        "D. Dogs eat food"
                }, 1));
        bloomingReaderPostTest.add(new Task(
                "The crowd clapped loudly. What is implied?",
                new String[]{"A. They were bored", "B. They enjoyed it", "C. They were sleeping", "D. They left"}, 2));

        Queue<Task> masteryPostTest = new LinkedList<>();
        masteryPostTest.add(new Task(
                "Which statement is a fact?",
                new String[]{
                        "A. Water freezes at 0°C",
                        "B. Summer is the best season",
                        "C. Pizza tastes better than burgers",
                        "D. Dogs are cutest"
                }, 1));
        masteryPostTest.add(new Task(
                "Which statement is an opinion?",
                new String[]{
                        "A. Reading is the best hobby",
                        "B. Books have pages",
                        "C. Libraries contain books",
                        "D. Water is wet"
                }, 1));
        masteryPostTest.add(new Task(
                "A story teaches honesty. What is the theme?",
                new String[]{"A. Honesty", "B. Weather", "C. Travel", "D. School"}, 1));
        masteryPostTest.add(new Task(
                "A shy child becomes confident. This shows?",
                new String[]{"A. Character Development", "B. Setting", "C. Plot", "D. Symbol"}, 1));
        masteryPostTest.add(new Task(
                "A dove often symbolizes?",
                new String[]{"A. Peace", "B. Fear", "C. Hunger", "D. Anger"}, 1));
        masteryPostTest.add(new Task(
                "Which best supports a claim?",
                new String[]{"A. Evidence", "B. Guess", "C. Rumor", "D. Feeling"}, 1));
        masteryPostTest.add(new Task(
                "Which source is generally most reliable?",
                new String[]{"A. Encyclopedia", "B. Rumor", "C. Anonymous Post", "D. Guess"}, 1));
        masteryPostTest.add(new Task(
                "Strong evidence should be?",
                new String[]{"A. Relevant", "B. Unrelated", "C. Random", "D. Misleading"}, 1));
        masteryPostTest.add(new Task(
                "Connecting a story to your own life is called?",
                new String[]{"A. Personal Connection", "B. Summary", "C. Contrast", "D. Inference"}, 1));
        masteryPostTest.add(new Task(
                "Different readers may have different?",
                new String[]{"A. Interpretations", "B. Fonts", "C. Covers", "D. Page Numbers"}, 1));

        // Register the four post-test banks by tier
        tierPostTests.put(1, seedlingPostTest);
        tierPostTests.put(2, sproutPostTest);
        tierPostTests.put(3, bloomingReaderPostTest);
        tierPostTests.put(4, masteryPostTest);
    }

    /*
     * Starts the tier post-test (10 questions, 10 points
     * each -> 100 total, >= 80 needed to advance) using
     * the existing quiz screen.
     */
    private void startTierPostTest() {

        isPostTestMode = true;
        score = 0;
        headerScoreLabel.setText("Score: 0");

        Queue<Task> postTest =
                tierPostTests.get(
                        DashBoardController.targetTier
                );

        activeQueue.clear();

        if (postTest != null) {
            activeQueue.addAll(postTest);
        }

        totalTasksInCurrentLesson = activeQueue.size();

        startScreenPane.setVisible(false);
        lessonBreakPane.setVisible(false);
        resultsScreenPane.setVisible(false);
        quizScreenPane.setVisible(true);

        headerTitleLabel.setText(
                "Tier " + DashBoardController.targetTier
                        + " Post-Test"
        );

        loadNextTask();
    }


    private void setupModule1Curriculum() {
        // LESSON 1: Letter Recognition (5 Tasks)
        Queue<Task> l1 = new LinkedList<>();
        l1.add(new Task("Find the letter B", new String[]{"A. D", "B. B", "C. P", "D. R"}, 2));
        l1.add(new Task("Find the letter a", new String[]{"A. e", "B. o", "C. a", "D. c"}, 3));
        l1.add(new Task("Find the letter M", new String[]{"A. W", "B. N", "C. M", "D. V"}, 3));
        l1.add(new Task("Find the letter S", new String[]{"A. Z", "B. S", "C. C", "D. G"}, 2));
        l1.add(new Task("Find the letter g", new String[]{"A. q", "B. p", "C. g", "D. y"}, 3));
        curriculum.put(1, l1);

        // LESSON 2: Phonics & Sounds (5 Tasks)
        Queue<Task> l2 = new LinkedList<>();
        l2.add(new Task("What sound does CAT start with?", new String[]{"A. /k/", "B. /æ/", "C. /t/", "D. /s/"}, 1));
        l2.add(new Task("What sound does DOG end with?", new String[]{"A. /o/", "B. /d/", "C. /g/", "D. /b/"}, 3));
        l2.add(new Task("What sound do you hear first in SUN?", new String[]{"A. /m/", "B. /p/", "C. /s/", "D. /t/"}, 3));
        l2.add(new Task("What sound do you hear last in MILK?", new String[]{"A. /k/", "B. /m/", "C. /l/", "D. /i/"}, 1));
        l2.add(new Task("What sound does PIG start with?", new String[]{"A. /p/", "B. /b/", "C. /t/", "D. /m/"}, 1));
        curriculum.put(2, l2);


        // LESSON 3: Sight Words (5 Tasks)
        Queue<Task> l3 = new LinkedList<>();
        l3.add(new Task("Find the word THE", new String[]{"A. they", "B. the", "C. then", "D. them"}, 2));
        l3.add(new Task("Find the word LOOK", new String[]{"A. look", "B. like", "C. love", "D. live"}, 1));
        l3.add(new Task("Find the word AND", new String[]{"A. any", "B. are", "C. and", "D. all"}, 3));
        l3.add(new Task("Find the word YOU", new String[]{"A. your", "B. you", "C. y'all", "D. ye"}, 2));
        l3.add(new Task("Find the word SAID", new String[]{"A. say", "B. saying", "C. said", "D. says"}, 3));

        curriculum.put(3, l3);

        // LESSON 4: Word-Picture Association (5 Tasks)
        Queue<Task> l4 = new LinkedList<>();
        l4.add(new Task("Which one is a CAT?", new String[]{"A. Dog", "B. Cat", "C. Fish", "D. Bird"}, 2));
        l4.add(new Task("Which one is the SUN?", new String[]{"A. Moon", "B. Cloud", "C. Sun", "D. Star"}, 3));
        l4.add(new Task("A TREE is a...", new String[]{"A. Plant", "B. Building", "C. Vehicle", "D. Tool"}, 1));
        l4.add(new Task("Which one is a BOOK?", new String[]{"A. Pencil", "B. Backpack", "C. Book", "D. Ruler"}, 3));
        l4.add(new Task("Where does a FISH live?", new String[]{"A. Sky", "B. Water", "C. Desert", "D. Forest"}, 2));
        curriculum.put(4, l4);

        // LESSON 5: Word Formation & Anagrams (5 Tasks)
        Queue<Task> l5 = new LinkedList<>();
        l5.add(new Task("Make the word from these letters: T A C", new String[]{"A. TAC", "B. CAT", "C. ATC", "D. CTA"}, 2));
        l5.add(new Task("Make the word from these letters: G I P", new String[]{"A. GIP", "B. PIG", "C. GPI", "D. IPG"}, 2));
        l5.add(new Task("Make the word from these letters: N U S", new String[]{"A. UNS", "B. SUN", "C. NUS", "D. SNU"}, 2));
        l5.add(new Task("Make the word from these letters: N E P", new String[]{"A. NEP", "B. PEN", "C. EPN", "D. PNE"}, 2));
        l5.add(new Task("Make the word from these letters: T A B", new String[]{"A. TAB", "B. BAT", "C. ABT", "D. TBA"}, 2));
        curriculum.put(5, l5);
    }

    private void setupModule2Curriculum() {

        curriculum.clear();

        // LESSON 1: Common Household Words
        Queue<Task> l1 = new LinkedList<>();
        l1.add(new Task("Which word names a place to sleep?", new String[]{"A. Chair", "B. Bed", "C. Spoon", "D. Bag"}, 2));
        l1.add(new Task("Which word names something used for eating?", new String[]{"A. Plate", "B. Pillow", "C. Shoes", "D. Door"}, 1));
        l1.add(new Task("Which object keeps food cold?", new String[]{"A. Stove", "B. Table", "C. Refrigerator", "D. Lamp"}, 3));
        l1.add(new Task("Which item is worn on your feet?", new String[]{"A. Gloves", "B. Hat", "C. Shoes", "D. Belt"}, 3));
        l1.add(new Task("Which item is used to write?", new String[]{"A. Pencil", "B. Plate", "C. Cup", "D. Fan"}, 1));
        curriculum.put(1, l1);

        // LESSON 2: School Vocabulary
        Queue<Task> l2 = new LinkedList<>();
        l2.add(new Task("Where do students sit?", new String[]{"A. Desk", "B. Ball", "C. Clock", "D. Tree"}, 1));
        l2.add(new Task("What is used for writing?", new String[]{"A. Pencil", "B. Spoon", "C. Bag", "D. Cup"}, 1));
        l2.add(new Task("Where are books kept?", new String[]{"A. Cabinet", "B. Backpack", "C. Refrigerator", "D. Bed"}, 2));
        l2.add(new Task("Who teaches students?", new String[]{"A. Doctor", "B. Teacher", "C. Farmer", "D. Driver"}, 2));
        l2.add(new Task("Where do students learn?", new String[]{"A. Classroom", "B. Market", "C. Park", "D. Beach"}, 1));
        curriculum.put(2, l2);

        // LESSON 3: Context Clues
        Queue<Task> l3 = new LinkedList<>();
        l3.add(new Task("The boy opened his umbrella because it was ____.", new String[]{"A. Sunny", "B. Rainy", "C. Windy", "D. Cold"}, 2));
        l3.add(new Task("She drank water because she was ____.", new String[]{"A. Hungry", "B. Sleepy", "C. Thirsty", "D. Angry"}, 3));
        l3.add(new Task("The child wore a jacket because it was ____.", new String[]{"A. Hot", "B. Warm", "C. Cold", "D. Bright"}, 3));
        l3.add(new Task("He used soap while taking a ____.", new String[]{"A. Bath", "B. Walk", "C. Meal", "D. Ride"}, 1));
        l3.add(new Task("They used a flashlight because it was ____.", new String[]{"A. Bright", "B. Dark", "C. Loud", "D. Sunny"}, 2));
        curriculum.put(3, l3);

        // LESSON 4: Action Words
        Queue<Task> l4 = new LinkedList<>();
        l4.add(new Task("Which word shows movement?", new String[]{"A. Run", "B. Chair", "C. Ball", "D. Book"}, 1));
        l4.add(new Task("Which word is an action?", new String[]{"A. Jump", "B. Table", "C. House", "D. Tree"}, 1));
        l4.add(new Task("Which word means to look at something?", new String[]{"A. Watch", "B. Pencil", "C. School", "D. Bag"}, 1));
        l4.add(new Task("Which word means to eat food?", new String[]{"A. Drink", "B. Sleep", "C. Eat", "D. Sit"}, 3));
        l4.add(new Task("Which word means to make sounds using words?", new String[]{"A. Read", "B. Speak", "C. Draw", "D. Walk"}, 2));
        curriculum.put(4, l4);

        // LESSON 5: Vocabulary Review
        Queue<Task> l5 = new LinkedList<>();
        l5.add(new Task("Which word means a place for learning?", new String[]{"A. School", "B. Beach", "C. Market", "D. River"}, 1));
        l5.add(new Task("Which word is an action?", new String[]{"A. Jump", "B. Desk", "C. Bed", "D. Lamp"}, 1));
        l5.add(new Task("Which word is used for writing?", new String[]{"A. Pencil", "B. Spoon", "C. Fork", "D. Plate"}, 1));
        l5.add(new Task("Which word means thirsty?", new String[]{"A. Needs water", "B. Needs food", "C. Needs sleep", "D. Needs shoes"}, 1));
        l5.add(new Task("Which word is found in a classroom?", new String[]{"A. Desk", "B. Boat", "C. Fish", "D. Tree"}, 1));
        curriculum.put(5, l5);
    }

    private void setupModule3Curriculum() {

        curriculum.clear();

        // LESSON 1: Identifying Who
        Queue<Task> l1 = new LinkedList<>();
        l1.add(new Task("Anna is reading a book. Who is reading?", new String[]{"A. Anna", "B. Book", "C. Reading", "D. Table"}, 1));
        l1.add(new Task("Tom is playing. Who is playing?", new String[]{"A. Tom", "B. Ball", "C. Park", "D. Dog"}, 1));
        l1.add(new Task("Maria sings loudly. Who sings?", new String[]{"A. Maria", "B. Loudly", "C. Song", "D. Stage"}, 1));
        l1.add(new Task("Ben eats lunch. Who eats?", new String[]{"A. Lunch", "B. Ben", "C. School", "D. Table"}, 2));
        l1.add(new Task("Liza runs fast. Who runs?", new String[]{"A. Fast", "B. Ground", "C. Liza", "D. Shoe"}, 3));
        curriculum.put(1, l1);

        // LESSON 2: Identifying What
        Queue<Task> l2 = new LinkedList<>();
        l2.add(new Task("The boy kicks the ball. What is kicked?", new String[]{"A. Boy", "B. Ball", "C. Shoe", "D. Field"}, 2));
        l2.add(new Task("Ana reads a story. What is read?", new String[]{"A. Story", "B. Ana", "C. Bookcase", "D. Chair"}, 1));
        l2.add(new Task("The cat drinks milk. What is drunk?", new String[]{"A. Cat", "B. Bowl", "C. Milk", "D. Table"}, 3));
        l2.add(new Task("Jay draws a house. What is drawn?", new String[]{"A. House", "B. Jay", "C. Pencil", "D. Paper"}, 1));
        l2.add(new Task("The girl opens the door. What is opened?", new String[]{"A. Girl", "B. Door", "C. Room", "D. Key"}, 2));
        curriculum.put(2, l2);

        // LESSON 3: Identifying Where
        Queue<Task> l3 = new LinkedList<>();
        l3.add(new Task("The children play in the park. Where do they play?", new String[]{"A. School", "B. Park", "C. House", "D. Mall"}, 2));
        l3.add(new Task("The fish swims in the pond. Where?", new String[]{"A. Pond", "B. Forest", "C. Road", "D. House"}, 1));
        l3.add(new Task("The teacher works in a classroom. Where?", new String[]{"A. Classroom", "B. Market", "C. Garden", "D. Beach"}, 1));
        l3.add(new Task("The bird sits on a tree. Where?", new String[]{"A. Tree", "B. Nest", "C. Sky", "D. House"}, 1));
        l3.add(new Task("The family eats in the kitchen. Where?", new String[]{"A. Bedroom", "B. Kitchen", "C. Garden", "D. Garage"}, 2));
        curriculum.put(3, l3);

        // LESSON 4: Sentence Completion
        Queue<Task> l4 = new LinkedList<>();
        l4.add(new Task("The dog _____ loudly.", new String[]{"A. Barks", "B. Table", "C. Chair", "D. Pencil"}, 1));
        l4.add(new Task("Ana _____ a book.", new String[]{"A. Reads", "B. Door", "C. School", "D. Desk"}, 1));
        l4.add(new Task("The bird can _____ .", new String[]{"A. Fly", "B. Chair", "C. Table", "D. Book"}, 1));
        l4.add(new Task("We drink _____ .", new String[]{"A. Water", "B. Pencil", "C. Bag", "D. Fan"}, 1));
        l4.add(new Task("Students go to _____ .", new String[]{"A. School", "B. Tree", "C. Beach", "D. River"}, 1));
        curriculum.put(4, l4);

        // LESSON 5: Sentence Review
        Queue<Task> l5 = new LinkedList<>();
        // Add 5 review questions
        curriculum.put(5, l5);
    }

    private void setupModule4Curriculum() {

        curriculum.clear();

        // LESSON 1: Characters
        Queue<Task> l1 = new LinkedList<>();
        l1.add(new Task("In the story, Ana and Ben are playing. Who are the characters?", new String[]{"A. Ana and Ben", "B. Park", "C. Ball", "D. Tree"}, 1));
        l1.add(new Task("Who helped the lost puppy?", new String[]{"A. Maria", "B. House", "C. Street", "D. Park"}, 1));
        l1.add(new Task("Who went to school?", new String[]{"A. Tom", "B. Classroom", "C. Teacher", "D. Bus"}, 1));
        l1.add(new Task("Who found the treasure?", new String[]{"A. Jake", "B. Cave", "C. Map", "D. Island"}, 1));
        l1.add(new Task("Who baked a cake?", new String[]{"A. Anna", "B. Kitchen", "C. Oven", "D. Plate"}, 1));
        curriculum.put(1, l1);

        // LESSON 2: Settings
        Queue<Task> l2 = new LinkedList<>();
        l2.add(new Task("The story happened at the beach. What is the setting?", new String[]{"A. Beach", "B. Boat", "C. Fish", "D. Sand"}, 1));
        l2.add(new Task("The children played in the park. Where did the story happen?", new String[]{"A. School", "B. Park", "C. House", "D. Store"}, 2));
        l2.add(new Task("The family ate dinner in the kitchen. Setting?", new String[]{"A. Kitchen", "B. Table", "C. Plate", "D. Spoon"}, 1));
        l2.add(new Task("The bird flew over the forest. Setting?", new String[]{"A. Forest", "B. Tree", "C. Nest", "D. Sky"}, 1));
        l2.add(new Task("The students studied in class. Setting?", new String[]{"A. Classroom", "B. Playground", "C. Library", "D. Hallway"}, 1));
        curriculum.put(2, l2);

        // LESSON 3: Events
        Queue<Task> l3 = new LinkedList<>();
        l3.add(new Task("What happened first? Anna woke up.", new String[]{"A. Woke up", "B. Ate lunch", "C. Slept", "D. Read"}, 1));
        l3.add(new Task("What happened after breakfast?", new String[]{"A. Went to school", "B. Slept", "C. Dinner", "D. Sunset"}, 1));
        l3.add(new Task("Which event came first?", new String[]{"A. Plant seed", "B. Water plant", "C. Flower blooms", "D. Pick flowers"}, 1));
        l3.add(new Task("Which happened last?", new String[]{"A. Game ended", "B. Started game", "C. Read rules", "D. Formed teams"}, 1));
        l3.add(new Task("What happened next?", new String[]{"A. Opened book", "B. Read story", "C. Answered questions", "D. Closed book"}, 2));
        curriculum.put(3, l3);

        // LESSON 4: Story Sequencing
        Queue<Task> l4 = new LinkedList<>();
        l4.add(new Task("What comes first when planting?", new String[]{"A. Plant seed", "B. Water", "C. Grow", "D. Harvest"}, 1));
        l4.add(new Task("What comes after planting?", new String[]{"A. Water", "B. Harvest", "C. Eat", "D. Pick"}, 1));
        l4.add(new Task("What comes before harvest?", new String[]{"A. Plant", "B. Grow", "C. Harvest", "D. Eat"}, 2));
        l4.add(new Task("What comes last?", new String[]{"A. Harvest", "B. Plant", "C. Water", "D. Grow"}, 1));
        l4.add(new Task("Put events in order.", new String[]{"A. Seed-Water-Grow", "B. Grow-Water-Seed", "C. Harvest-Plant-Water", "D. Water-Harvest-Grow"}, 1));
        curriculum.put(4, l4);

        // LESSON 5: Comprehension Quiz
        Queue<Task> l5 = new LinkedList<>();
        l5.add(new Task("Who is the main character?", new String[]{"A. Ana", "B. Tree", "C. House", "D. River"}, 1));
        l5.add(new Task("Where did the story happen?", new String[]{"A. School", "B. Forest", "C. Park", "D. Beach"}, 3));
        l5.add(new Task("What happened first?", new String[]{"A. Wake up", "B. Sleep", "C. Dinner", "D. Sunset"}, 1));
        l5.add(new Task("What happened last?", new String[]{"A. Go home", "B. Arrive", "C. Leave", "D. Start"}, 1));
        l5.add(new Task("What lesson was learned?", new String[]{"A. Kindness", "B. Anger", "C. Laziness", "D. Fear"}, 1));
        curriculum.put(5, l5);
    }

    private void setupModule5Curriculum() {

        curriculum.clear();

        // LESSON 1: Identifying Main Idea
        Queue<Task> l1 = new LinkedList<>();
        l1.add(new Task("A paragraph talks about dogs, their food, and their care. What is the main idea?", new String[]{"A. Dogs", "B. Food", "C. Toys", "D. Parks"}, 1));
        l1.add(new Task("A passage describes the importance of exercise. What is the main idea?", new String[]{"A. Exercise", "B. Sports", "C. Shoes", "D. Games"}, 1));
        l1.add(new Task("A text explains how plants grow. Main idea?", new String[]{"A. Soil", "B. Plants grow", "C. Water", "D. Sunlight"}, 2));
        l1.add(new Task("A story is mostly about making friends. Main idea?", new String[]{"A. School", "B. Friends", "C. Books", "D. Games"}, 2));
        l1.add(new Task("A passage explains healthy eating. Main idea?", new String[]{"A. Vegetables", "B. Healthy eating", "C. Exercise", "D. Sleep"}, 2));
        curriculum.put(1, l1);

        // LESSON 2: Supporting Details
        Queue<Task> l2 = new LinkedList<>();
        l2.add(new Task("Dogs need food, water, and exercise. Which is a supporting detail?", new String[]{"A. Dogs are pets", "B. Need water", "C. Animals", "D. Mammals"}, 2));
        l2.add(new Task("Plants need sunlight. This is a _____?", new String[]{"A. Main idea", "B. Detail", "C. Opinion", "D. Title"}, 2));
        l2.add(new Task("The story says Ana likes reading books. This is a _____?", new String[]{"A. Supporting detail", "B. Main idea", "C. Theme", "D. Plot"}, 1));
        l2.add(new Task("Exercise helps the body stay healthy. This supports which topic?", new String[]{"A. Exercise", "B. Reading", "C. Cooking", "D. Sleeping"}, 1));
        l2.add(new Task("Birds build nests in trees. This is a _____?", new String[]{"A. Detail", "B. Main idea", "C. Theme", "D. Setting"}, 1));
        curriculum.put(2, l2);

        // LESSON 3: Finding Main Idea
        Queue<Task> l3 = new LinkedList<>();
        l3.add(new Task("Cats are playful, clean, and friendly. Main idea?", new String[]{"A. Cats", "B. Clean", "C. Friendly", "D. Playful"}, 1));
        l3.add(new Task("The passage explains recycling. Main idea?", new String[]{"A. Trash", "B. Recycling", "C. Plastic", "D. Paper"}, 2));
        l3.add(new Task("The text discusses the solar system. Main idea?", new String[]{"A. Planets", "B. Solar system", "C. Sun", "D. Earth"}, 2));
        l3.add(new Task("The paragraph is about rainforests. Main idea?", new String[]{"A. Animals", "B. Weather", "C. Rainforests", "D. Trees"}, 3));
        l3.add(new Task("The story focuses on teamwork. Main idea?", new String[]{"A. Sports", "B. Teamwork", "C. Players", "D. Coaches"}, 2));
        curriculum.put(3, l3);

        // LESSON 4: Details Practice
        Queue<Task> l4 = new LinkedList<>();
        l4.add(new Task("Which detail supports healthy eating?", new String[]{"A. Eat vegetables", "B. Read books", "C. Play games", "D. Watch TV"}, 1));
        l4.add(new Task("Which detail supports exercise?", new String[]{"A. Walk daily", "B. Sleep late", "C. Skip meals", "D. Watch movies"}, 1));
        l4.add(new Task("Which detail supports learning?", new String[]{"A. Study regularly", "B. Avoid books", "C. Stay absent", "D. Sleep all day"}, 1));
        l4.add(new Task("Which detail supports recycling?", new String[]{"A. Reuse bottles", "B. Throw paper away", "C. Waste water", "D. Burn plastic"}, 1));
        l4.add(new Task("Which detail supports friendship?", new String[]{"A. Help others", "B. Ignore others", "C. Fight often", "D. Lie"}, 1));
        curriculum.put(4, l4);

        // LESSON 5: Main Idea Review
        Queue<Task> l5 = new LinkedList<>();
        l5.add(new Task("What tells what a paragraph is mostly about?", new String[]{"A. Main idea", "B. Detail", "C. Title", "D. Ending"}, 1));
        l5.add(new Task("A supporting detail helps explain the _____?", new String[]{"A. Main idea", "B. Character", "C. Setting", "D. Theme"}, 1));
        l5.add(new Task("Which comes first?", new String[]{"A. Main idea", "B. Supporting detail", "C. Opinion", "D. Example"}, 1));
        l5.add(new Task("Details help readers _____?", new String[]{"A. Understand", "B. Forget", "C. Skip", "D. Ignore"}, 1));
        l5.add(new Task("Main idea gives the _____ topic.", new String[]{"A. Main", "B. Small", "C. Hidden", "D. Random"}, 1));
        curriculum.put(5, l5);
    }

    private void setupModule6Curriculum() {

        curriculum.clear();

        // LESSON 1: Context Clues
        Queue<Task> l1 = new LinkedList<>();
        l1.add(new Task("The desert was arid, so no plants grew. What does arid mean?", new String[]{"A. Wet", "B. Dry", "C. Cold", "D. Dark"}, 2));
        l1.add(new Task("The child was joyful and smiling. Joyful means?", new String[]{"A. Sad", "B. Angry", "C. Happy", "D. Scared"}, 3));
        l1.add(new Task("The giant elephant was enormous. Enormous means?", new String[]{"A. Small", "B. Tiny", "C. Huge", "D. Short"}, 3));
        l1.add(new Task("The road was narrow, not wide. Narrow means?", new String[]{"A. Wide", "B. Thin", "C. Long", "D. High"}, 2));
        l1.add(new Task("The room was silent. Silent means?", new String[]{"A. Noisy", "B. Quiet", "C. Busy", "D. Bright"}, 2));
        curriculum.put(1, l1);

        // LESSON 2: Literal Meaning
        Queue<Task> l2 = new LinkedList<>();
        l2.add(new Task("The cat is under the table. Where is the cat?", new String[]{"A. On the roof", "B. Under the table", "C. Inside a box", "D. Outside"}, 2));
        l2.add(new Task("Maria carried a heavy backpack. What does heavy mean?", new String[]{"A. Light", "B. Weighty", "C. Empty", "D. Tiny"}, 2));
        l2.add(new Task("The boy drank cold water. What is the meaning of cold?", new String[]{"A. Warm", "B. Hot", "C. Chilly", "D. Dirty"}, 3));
        l2.add(new Task("The bird flew above the tree. Above means?", new String[]{"A. Below", "B. Beside", "C. Behind", "D. Over"}, 4));
        l2.add(new Task("The glass broke when it fell. Broke means?", new String[]{"A. Fixed", "B. Cracked", "C. Shiny", "D. Clean"}, 2));
        curriculum.put(2, l2);

        // LESSON 3: Contextual Meaning
        Queue<Task> l3 = new LinkedList<>();
        l3.add(new Task("The classroom was buzzing before the program started. Buzzing means?", new String[]{"A. Silent", "B. Full of activity", "C. Empty", "D. Broken"}, 2));
        l3.add(new Task("After hearing the good news, Ana was on cloud nine. This means she was?", new String[]{"A. Happy", "B. Angry", "C. Sleepy", "D. Lost"}, 1));
        l3.add(new Task("The coach told the players to keep their eyes on the ball. This means?", new String[]{"A. Look carefully", "B. Buy a ball", "C. Throw the ball away", "D. Paint the ball"}, 1));
        l3.add(new Task("The teacher said Ben is a bookworm. This means Ben?", new String[]{"A. Eats books", "B. Reads a lot", "C. Writes books", "D. Sells books"}, 2));
        l3.add(new Task("The town came alive during the festival. Came alive means?", new String[]{"A. Became active", "B. Fell asleep", "C. Disappeared", "D. Became smaller"}, 1));
        curriculum.put(3, l3);

        // LESSON 4: Synonyms
        Queue<Task> l4 = new LinkedList<>();
        l4.add(new Task("Which word is a synonym for 'happy'?", new String[]{"A. Joyful", "B. Sad", "C. Angry", "D. Tired"}, 1));
        l4.add(new Task("Which word is a synonym for 'large'?", new String[]{"A. Tiny", "B. Small", "C. Huge", "D. Narrow"}, 3));
        l4.add(new Task("Which word is a synonym for 'quick'?", new String[]{"A. Fast", "B. Slow", "C. Late", "D. Quiet"}, 1));
        l4.add(new Task("Which word is a synonym for 'begin'?", new String[]{"A. Finish", "B. End", "C. Start", "D. Stop"}, 3));
        l4.add(new Task("Which word is a synonym for 'smart'?", new String[]{"A. Clever", "B. Lazy", "C. Weak", "D. Loud"}, 1));
        curriculum.put(4, l4);

        // LESSON 5: Antonyms and Word Detective
        Queue<Task> l5 = new LinkedList<>();
        l5.add(new Task("Which word is an antonym for 'hot'?", new String[]{"A. Warm", "B. Cold", "C. Boiling", "D. Dry"}, 2));
        l5.add(new Task("Which word is an antonym for 'ancient'?", new String[]{"A. Old", "B. Historic", "C. Modern", "D. Past"}, 3));
        l5.add(new Task("The hikers were exhausted after walking all day. What does exhausted mean?", new String[]{"A. Energetic", "B. Tired", "C. Excited", "D. Hungry"}, 2));
        l5.add(new Task("The puppy was timid and hid behind its owner. Timid means?", new String[]{"A. Brave", "B. Friendly", "C. Shy", "D. Wild"}, 3));
        l5.add(new Task("The scientist carefully examined the evidence. Examined means?", new String[]{"A. Ignored", "B. Looked at closely", "C. Destroyed", "D. Hid"}, 2));
        curriculum.put(5, l5);
    }

    private void setupModule7Curriculum() {

        curriculum.clear();

        // LESSON 1: First, Next, Last
        Queue<Task> l1 = new LinkedList<>();
        l1.add(new Task("What comes first when planting?", new String[]{"A. Plant seed", "B. Harvest", "C. Eat fruit", "D. Grow tree"}, 1));
        l1.add(new Task("What comes after planting?", new String[]{"A. Water", "B. Harvest", "C. Eat", "D. Cut"}, 1));
        l1.add(new Task("What comes before harvest?", new String[]{"A. Grow", "B. Eat", "C. Sell", "D. Cook"}, 1));
        l1.add(new Task("First: Wake up. Next?", new String[]{"A. Get dressed", "B. Sleep", "C. Go home", "D. Dream"}, 1));
        l1.add(new Task("What usually happens last?", new String[]{"A. Sleep", "B. Wake up", "C. Eat breakfast", "D. Get dressed"}, 1));
        curriculum.put(1, l1);

        // LESSON 2: Chronological Order
        Queue<Task> l2 = new LinkedList<>();
        l2.add(new Task("Which happens first?", new String[]{"A. Eat lunch", "B. Cook food", "C. Wash dishes", "D. Clean table"}, 2));
        l2.add(new Task("What comes after writing a letter?", new String[]{"A. Mail it", "B. Read it", "C. Throw it away", "D. Buy paper"}, 1));
        l2.add(new Task("Which event comes last?", new String[]{"A. Buy ingredients", "B. Mix ingredients", "C. Bake cake", "D. Eat cake"}, 4));
        l2.add(new Task("What happens before going to school?", new String[]{"A. Go home", "B. Wake up", "C. Sleep", "D. Eat dinner"}, 2));
        l2.add(new Task("Arrange these events: Plant, Harvest, Water, Grow. Which is second?", new String[]{"A. Harvest", "B. Grow", "C. Water", "D. Plant"}, 3));
        curriculum.put(2, l2);

        // LESSON 3: Story Events
        Queue<Task> l3 = new LinkedList<>();
        l3.add(new Task("Tom found a seed. He planted it. Then he watered it. What happened first?", new String[]{"A. Watered it", "B. Found a seed", "C. Planted it", "D. Harvested it"}, 2));
        l3.add(new Task("Sara mixed flour and eggs, baked the cake, then ate it. What happened last?", new String[]{"A. Mixed ingredients", "B. Baked the cake", "C. Ate the cake", "D. Bought flour"}, 3));
        l3.add(new Task("Ben studied for the test and earned a high grade. What happened before the high grade?", new String[]{"A. Celebrated", "B. Slept", "C. Studied", "D. Graduated"}, 3));
        l3.add(new Task("The puppy barked, ran outside, and chased a ball. What happened second?", new String[]{"A. Barked", "B. Chased a ball", "C. Ran outside", "D. Slept"}, 3));
        l3.add(new Task("Mia packed her bag, left home, and arrived at school. What happened first?", new String[]{"A. Arrived at school", "B. Left home", "C. Packed her bag", "D. Took a test"}, 3));
        curriculum.put(3, l3);

        // LESSON 4: Cause and Effect
        Queue<Task> l4 = new LinkedList<>();
        l4.add(new Task("It rained heavily, so the streets became wet. What was the cause?", new String[]{"A. Wet streets", "B. Heavy rain", "C. Dry weather", "D. Sunshine"}, 2));
        l4.add(new Task("Jenny forgot her umbrella and got soaked. What was the effect?", new String[]{"A. Forgot her umbrella", "B. It rained", "C. Got soaked", "D. Went outside"}, 3));
        l4.add(new Task("The plant was watered every day. As a result, it grew tall. What caused the growth?", new String[]{"A. Tall plant", "B. Daily watering", "C. Harvesting", "D. Cutting leaves"}, 2));
        l4.add(new Task("The alarm clock rang, so Mark woke up. What was the effect?", new String[]{"A. Alarm rang", "B. Went to bed", "C. Woke up", "D. Dreamed"}, 3));
        l4.add(new Task("Ella studied hard for her exam and earned a high score. What was the effect?", new String[]{"A. Studied hard", "B. Took notes", "C. Earned a high score", "D. Went to class"}, 3));
        curriculum.put(4, l4);

        // LESSON 5: Review
        Queue<Task> l5 = new LinkedList<>();
        l5.add(new Task("Which comes first when making toast?", new String[]{"A. Eat toast", "B. Put bread in toaster", "C. Wash plate", "D. Put away toaster"}, 2));
        l5.add(new Task("The boy slipped because the floor was wet. What is the cause?", new String[]{"A. The boy slipped", "B. The wet floor", "C. He stood up", "D. He walked away"}, 2));
        l5.add(new Task("A seed was planted, watered, and grew into a flower. What happened second?", new String[]{"A. Grew into a flower", "B. Watered", "C. Planted", "D. Picked"}, 2));
        l5.add(new Task("Which event happens last?", new String[]{"A. Read a book", "B. Choose a book", "C. Return the book", "D. Borrow the book"}, 3));
        l5.add(new Task("The power went out, so the lights turned off. What was the effect?", new String[]{"A. Power went out", "B. Lights turned off", "C. People slept", "D. Sun went down"}, 2));
        curriculum.put(5, l5);
    }

    private void setupModule8Curriculum() {

        curriculum.clear();

        // LESSON 1: WHO Questions
        Queue<Task> l1 = new LinkedList<>();
        l1.add(new Task("Anna went to school. Who went to school?",
                new String[]{"A. Anna", "B. School", "C. Teacher", "D. Friend"}, 1));
        l1.add(new Task("Ben played soccer. Who played soccer?",
                new String[]{"A. Soccer", "B. Ben", "C. Team", "D. Coach"}, 2));
        l1.add(new Task("Maria baked cookies. Who baked cookies?",
                new String[]{"A. Maria", "B. Cookies", "C. Oven", "D. Kitchen"}, 1));
        l1.add(new Task("Tom read a book. Who read?",
                new String[]{"A. Book", "B. Tom", "C. Library", "D. Friend"}, 2));
        l1.add(new Task("Liza drew a flower. Who drew?",
                new String[]{"A. Flower", "B. Pencil", "C. Liza", "D. Paper"}, 3));
        curriculum.put(1, l1);

        // LESSON 2: WHAT Questions
        Queue<Task> l2 = new LinkedList<>();
        l2.add(new Task("Ana ate an apple. What did she eat?",
                new String[]{"A. Apple", "B. Ana", "C. Table", "D. Plate"}, 1));
        l2.add(new Task("Ben kicked the ball. What was kicked?",
                new String[]{"A. Ben", "B. Ball", "C. Goal", "D. Field"}, 2));
        l2.add(new Task("Tom opened the book. What was opened?",
                new String[]{"A. Tom", "B. Book", "C. Desk", "D. Bag"}, 2));
        l2.add(new Task("The child drank milk. What was drunk?",
                new String[]{"A. Child", "B. Glass", "C. Milk", "D. Table"}, 3));
        l2.add(new Task("Maria washed dishes. What was washed?",
                new String[]{"A. Dishes", "B. Maria", "C. Sink", "D. Soap"}, 1));
        curriculum.put(2, l2);

        // LESSON 3: WHERE Questions
        Queue<Task> l3 = new LinkedList<>();
        l3.add(new Task("The children played in the park. Where did they play?",
                new String[]{"A. School", "B. Park", "C. House", "D. Store"}, 2));
        l3.add(new Task("Ben left his backpack in the classroom. Where is the backpack?",
                new String[]{"A. Classroom", "B. Library", "C. Home", "D. Bus"}, 1));
        l3.add(new Task("The family ate dinner at a restaurant. Where did they eat?",
                new String[]{"A. Home", "B. Restaurant", "C. Park", "D. School"}, 2));
        l3.add(new Task("Maria borrowed a book from the library. Where did she get the book?",
                new String[]{"A. Store", "B. Home", "C. Library", "D. Office"}, 3));
        l3.add(new Task("The fish swam in the pond. Where was the fish?",
                new String[]{"A. Pond", "B. Tree", "C. Cage", "D. Beach"}, 1));
        curriculum.put(3, l3);

        // LESSON 4: WHY Questions
        Queue<Task> l4 = new LinkedList<>();
        l4.add(new Task("Jake wore a raincoat because it was raining. Why did Jake wear a raincoat?",
                new String[]{"A. It was sunny", "B. It was raining", "C. He was cold", "D. He was sleeping"}, 2));
        l4.add(new Task("Mia studied hard because she had a test. Why did she study?",
                new String[]{"A. She was bored", "B. She had a test", "C. She was hungry", "D. She lost a book"}, 2));
        l4.add(new Task("The boy drank water because he was thirsty. Why did he drink water?",
                new String[]{"A. He was thirsty", "B. He was tired", "C. He was running", "D. He was reading"}, 1));
        l4.add(new Task("Ana brought an umbrella because dark clouds appeared. Why did she bring it?",
                new String[]{"A. It was hot", "B. She was late", "C. Rain might come", "D. She was shopping"}, 3));
        l4.add(new Task("Tom went to bed early because he was tired. Why did Tom sleep early?",
                new String[]{"A. He was excited", "B. He was tired", "C. He was hungry", "D. He was busy"}, 2));
        curriculum.put(4, l4);

        // LESSON 5: Comprehension Review
        Queue<Task> l5 = new LinkedList<>();

        l5.add(new Task("Read: Sarah went to the zoo with her family. They saw lions and monkeys. Sarah's favorite animal was the lion. Who went to the zoo?", new String[]{"A. Lions", "B. Sarah", "C. Monkeys", "D. Zookeeper"}, 2));
        l5.add(new Task("Read: Sarah went to the zoo with her family. They saw lions and monkeys. Sarah's favorite animal was the lion. What animals did they see?", new String[]{"A. Lions and monkeys", "B. Dogs and cats", "C. Birds and fish", "D. Horses and cows"}, 1));
        l5.add(new Task("Read: Mark rode his bicycle to the store to buy bread. Where did Mark go?", new String[]{"A. School", "B. Park", "C. Store", "D. Library"}, 3));

        l5.add(new Task("Read: Mark rode his bicycle to the store to buy bread. Why did Mark go there?", new String[]{"A. To play", "B. To buy bread", "C. To study", "D. To rest"}, 2));

        l5.add(new Task("Read: Emma planted a flower in her garden. She watered it every day, and soon it bloomed. What is the best summary?", new String[]{
                "A. Emma planted and cared for a flower until it bloomed",
                "B. Emma bought flowers at a store",
                "C. Emma played in the garden",
                "D. Emma picked a flower"
        }, 1));

        curriculum.put(5, l5);
    }

    private void setupModule9Curriculum() {

        curriculum.clear();

        // LESSON 1: Drawing Conclusions
        Queue<Task> l1 = new LinkedList<>();
        l1.add(new Task("Tom brought an umbrella. Dark clouds filled the sky. What can you infer?", new String[]{"A. It is sunny", "B. It may rain", "C. It is snowing", "D. It is windy"}, 2));
        l1.add(new Task("Sara wore a jacket and gloves. What can you infer?", new String[]{"A. It is hot", "B. It is rainy", "C. It is cold", "D. It is summer"}, 3));
        l1.add(new Task("John studied all night before the test. What can you infer?", new String[]{"A. He is preparing", "B. He is sleeping", "C. He is playing", "D. He is traveling"}, 1));
        l1.add(new Task("A dog is barking at the door. What can you infer?", new String[]{"A. Someone arrived", "B. The dog is sleeping", "C. The dog is eating", "D. Nobody is outside"}, 1));
        l1.add(new Task("The ground is wet but it is not raining now. What can you infer?", new String[]{"A. It rained earlier", "B. It is dry", "C. It snowed", "D. Nothing happened"}, 1));
        curriculum.put(1, l1);

        // LESSON 2: Using Clues
        Queue<Task> l2 = new LinkedList<>();
        l2.add(new Task("The child yawned several times. What clue does this give?", new String[]{"A. Hungry", "B. Sleepy", "C. Excited", "D. Angry"}, 2));
        l2.add(new Task("Anna carried many books from the library. What can you infer?", new String[]{"A. She likes reading", "B. She likes sports", "C. She likes cooking", "D. She likes driving"}, 1));
        l2.add(new Task("The ice cream melted quickly. What can you infer?", new String[]{"A. It is cold", "B. It is windy", "C. It is hot", "D. It is raining"}, 3));
        l2.add(new Task("The classroom was silent during the exam. What can you infer?", new String[]{"A. Students were talking", "B. Students were concentrating", "C. Students left", "D. Students played"}, 2));
        l2.add(new Task("The lights were off and people were asleep. What can you infer?", new String[]{"A. Morning", "B. Noon", "C. Night", "D. Recess"}, 3));
        curriculum.put(2, l2);

        // LESSON 3: Implied Meaning
        Queue<Task> l3 = new LinkedList<>();
        l3.add(new Task("Ben crossed the finish line first. What is implied?", new String[]{"A. Ben lost", "B. Ben won", "C. Ben slept", "D. Ben stopped"}, 2));
        l3.add(new Task("The plant became green after being watered. What is implied?", new String[]{"A. Water helps plants", "B. Plants hate water", "C. Water kills plants", "D. Plants need darkness"}, 1));
        l3.add(new Task("The teacher smiled after reading Maria's essay. What is implied?", new String[]{"A. Essay was poor", "B. Essay was good", "C. Essay was missing", "D. Essay was unread"}, 2));
        l3.add(new Task("The crowd clapped loudly. What is implied?", new String[]{"A. They disapproved", "B. They enjoyed it", "C. They were leaving", "D. They were sleeping"}, 2));
        l3.add(new Task("The child hid behind his mother. What is implied?", new String[]{"A. Brave", "B. Scared", "C. Excited", "D. Happy"}, 2));
        curriculum.put(3, l3);

        // LESSON 4: Reading Scenarios
        Queue<Task> l4 = new LinkedList<>();
        l4.add(new Task("Lucy practiced singing every day. What may happen?", new String[]{"A. Improve singing", "B. Forget singing", "C. Stop singing", "D. Lose interest"}, 1));
        l4.add(new Task("Mark forgot his homework. What may happen?", new String[]{"A. Submit late", "B. Win a prize", "C. Graduate", "D. Vacation"}, 1));
        l4.add(new Task("The team trained hard before the game. Infer?", new String[]{"A. They want to win", "B. They want to quit", "C. They forgot", "D. They slept"}, 1));
        l4.add(new Task("Jenny studied vocabulary daily. Infer?", new String[]{"A. Improve vocabulary", "B. Forget words", "C. Stop reading", "D. Fail automatically"}, 1));
        l4.add(new Task("A student asks many questions. Infer?", new String[]{"A. Wants to learn", "B. Sleeping", "C. Leaving", "D. Ignoring class"}, 1));
        curriculum.put(4, l4);

        // LESSON 5: Inference Review
        Queue<Task> l5 = new LinkedList<>();
        l5.add(new Task("Inference means drawing _____ from clues.", new String[]{"A. Conclusions", "B. Pictures", "C. Colors", "D. Titles"}, 1));
        l5.add(new Task("Readers infer using _____?", new String[]{"A. Clues", "B. Guessing only", "C. Luck", "D. Titles only"}, 1));
        l5.add(new Task("An implied meaning is _____ stated directly.", new String[]{"A. Always", "B. Not", "C. Often", "D. Usually"}, 2));
        l5.add(new Task("Inference helps readers _____ text.", new String[]{"A. Understand", "B. Ignore", "C. Delete", "D. Skip"}, 1));
        l5.add(new Task("Good readers look for _____?", new String[]{"A. Clues", "B. Random words", "C. Fonts", "D. Colors"}, 1));
        curriculum.put(5, l5);
    }

    private void setupModule10Curriculum() {

        curriculum.clear();

        // LESSON 1: Inform
        Queue<Task> l1 = new LinkedList<>();
        l1.add(new Task("A text explains how rain forms. What is the author's purpose?", new String[]{"A. Inform", "B. Entertain", "C. Persuade", "D. Advertise"}, 1));
        l1.add(new Task("A textbook chapter about plants. Purpose?", new String[]{"A. Inform", "B. Entertain", "C. Persuade", "D. Joke"}, 1));
        l1.add(new Task("A news report about weather. Purpose?", new String[]{"A. Entertain", "B. Inform", "C. Persuade", "D. Sell"}, 2));
        l1.add(new Task("An article about volcanoes. Purpose?", new String[]{"A. Inform", "B. Entertain", "C. Persuade", "D. Amuse"}, 1));
        l1.add(new Task("A science report. Purpose?", new String[]{"A. Inform", "B. Entertain", "C. Persuade", "D. Storytell"}, 1));
        curriculum.put(1, l1);

        // LESSON 2: Entertain
        Queue<Task> l2 = new LinkedList<>();
        l2.add(new Task("A fairy tale about dragons. Purpose?", new String[]{"A. Inform", "B. Entertain", "C. Persuade", "D. Advertise"}, 2));
        l2.add(new Task("A funny comic strip. Purpose?", new String[]{"A. Entertain", "B. Inform", "C. Persuade", "D. Explain"}, 1));
        l2.add(new Task("A fantasy adventure story. Purpose?", new String[]{"A. Inform", "B. Entertain", "C. Persuade", "D. Report"}, 2));
        l2.add(new Task("A children's bedtime story. Purpose?", new String[]{"A. Entertain", "B. Inform", "C. Persuade", "D. Teach science"}, 1));
        l2.add(new Task("A fictional novel. Purpose?", new String[]{"A. Inform", "B. Entertain", "C. Persuade", "D. Advertise"}, 2));
        curriculum.put(2, l2);

        // LESSON 3: Persuade
        Queue<Task> l3 = new LinkedList<>();
        l3.add(new Task("Buy this new phone today! Purpose?", new String[]{"A. Inform", "B. Entertain", "C. Persuade", "D. Explain"}, 3));
        l3.add(new Task("Please recycle to save the environment. Purpose?", new String[]{"A. Inform", "B. Persuade", "C. Entertain", "D. Storytell"}, 2));
        l3.add(new Task("Vote for me as class president. Purpose?", new String[]{"A. Inform", "B. Entertain", "C. Persuade", "D. Report"}, 3));
        l3.add(new Task("Drink more water to stay healthy. Purpose?", new String[]{"A. Persuade", "B. Inform", "C. Entertain", "D. Joke"}, 1));
        l3.add(new Task("Advertisement for a new snack. Purpose?", new String[]{"A. Inform", "B. Entertain", "C. Persuade", "D. Explain"}, 3));
        curriculum.put(3, l3);

        // LESSON 4: Classifying Author's Purpose
        Queue<Task> l4 = new LinkedList<>();
        l4.add(new Task("Recipe instructions. Purpose?", new String[]{"A. Inform", "B. Entertain", "C. Persuade", "D. Advertise"}, 1));
        l4.add(new Task("Comic book. Purpose?", new String[]{"A. Inform", "B. Entertain", "C. Persuade", "D. Explain"}, 2));
        l4.add(new Task("Political campaign poster. Purpose?", new String[]{"A. Inform", "B. Entertain", "C. Persuade", "D. Storytell"}, 3));
        l4.add(new Task("Encyclopedia article. Purpose?", new String[]{"A. Inform", "B. Entertain", "C. Persuade", "D. Advertise"}, 1));
        l4.add(new Task("Product commercial. Purpose?", new String[]{"A. Inform", "B. Entertain", "C. Persuade", "D. Explain"}, 3));
        curriculum.put(4, l4);

        // LESSON 5: Review
        Queue<Task> l5 = new LinkedList<>();
        l5.add(new Task("Which purpose gives information?", new String[]{"A. Inform", "B. Entertain", "C. Persuade", "D. Joke"}, 1));
        l5.add(new Task("Which purpose tells stories?", new String[]{"A. Inform", "B. Entertain", "C. Persuade", "D. Advertise"}, 2));
        l5.add(new Task("Which purpose tries to change opinions?", new String[]{"A. Inform", "B. Persuade", "C. Entertain", "D. Explain"}, 2));
        l5.add(new Task("A commercial usually aims to _____?", new String[]{"A. Entertain", "B. Persuade", "C. Inform", "D. Report"}, 2));
        l5.add(new Task("A news article usually aims to _____?", new String[]{"A. Inform", "B. Persuade", "C. Entertain", "D. Advertise"}, 1));
        curriculum.put(5, l5);
    }

    private void setupModule11Curriculum() {

        curriculum.clear();

        // LESSON 1: Similarities
        Queue<Task> l1 = new LinkedList<>();
        l1.add(new Task("How are cats and dogs alike?", new String[]{"A. Both are pets", "B. Both fly", "C. Both swim only", "D. Both lay eggs"}, 1));
        l1.add(new Task("How are apples and oranges alike?", new String[]{"A. Fruits", "B. Vegetables", "C. Animals", "D. Vehicles"}, 1));
        l1.add(new Task("How are books and magazines alike?", new String[]{"A. Reading materials", "B. Foods", "C. Toys", "D. Clothes"}, 1));
        l1.add(new Task("How are teachers and principals alike?", new String[]{"A. Work in schools", "B. Drive buses", "C. Fish", "D. Farm"}, 1));
        l1.add(new Task("How are basketball and soccer alike?", new String[]{"A. Sports", "B. Fruits", "C. Animals", "D. Buildings"}, 1));
        curriculum.put(1, l1);

        // LESSON 2: Differences
        Queue<Task> l2 = new LinkedList<>();
        l2.add(new Task("What is a difference between cats and dogs?", new String[]{"A. One meows, one barks", "B. Both are pets", "C. Both have tails", "D. Both eat food"}, 1));
        l2.add(new Task("What is a difference between apples and oranges?", new String[]{"A. Color and taste", "B. Both are fruits", "C. Both have seeds", "D. Both grow on trees"}, 1));
        l2.add(new Task("Difference between day and night?", new String[]{"A. Sunlight", "B. Both are parts of a day", "C. Both last hours", "D. Both occur daily"}, 1));
        l2.add(new Task("Difference between fiction and nonfiction?", new String[]{"A. One is imagined", "B. Both use words", "C. Both have pages", "D. Both can be books"}, 1));
        l2.add(new Task("Difference between a bicycle and car?", new String[]{"A. Number of wheels", "B. Both are transportation", "C. Both move people", "D. Both travel"}, 1));
        curriculum.put(2, l2);

        // LESSON 3: Compare and Contrast Passages
        Queue<Task> l3 = new LinkedList<>();
        l3.add(new Task("Cats and dogs are pets, but dogs usually need more exercise. What is the difference?", new String[]{"A. Dogs need more exercise", "B. Both are pets", "C. Both eat food", "D. Both have fur"}, 1));
        l3.add(new Task("Both apples and bananas are fruits. What is the similarity?", new String[]{"A. Both are fruits", "B. Different colors", "C. Different shapes", "D. Different sizes"}, 1));
        l3.add(new Task("Summer is hot while winter is cold. Difference?", new String[]{"A. Temperature", "B. Seasons", "C. Weather", "D. Months"}, 1));
        l3.add(new Task("Birds and bats can fly. Similarity?", new String[]{"A. Flying", "B. Fur", "C. Teeth", "D. Swimming"}, 1));
        l3.add(new Task("Cars use engines, bicycles use pedals. Difference?", new String[]{"A. Movement source", "B. Transportation", "C. Wheels", "D. Travel"}, 1));
        curriculum.put(3, l3);

        // LESSON 4: Comparing Information
        Queue<Task> l4 = new LinkedList<>();
        l4.add(new Task("What does compare mean?", new String[]{"A. Find similarities", "B. Find differences only", "C. Ignore details", "D. Guess"}, 1));
        l4.add(new Task("What does contrast mean?", new String[]{"A. Find differences", "B. Find similarities only", "C. Summarize", "D. Infer"}, 1));
        l4.add(new Task("A Venn diagram helps show _____?", new String[]{"A. Similarities and differences", "B. Story endings", "C. Characters", "D. Themes"}, 1));
        l4.add(new Task("Compare and contrast helps readers _____?", new String[]{"A. Understand relationships", "B. Skip reading", "C. Memorize only", "D. Guess answers"}, 1));
        l4.add(new Task("Which tool is commonly used to compare and contrast?", new String[]{"A. Venn Diagram", "B. Pie Chart", "C. Timeline", "D. Calendar"}, 1));
        curriculum.put(4, l4);

        // LESSON 5: Review
        Queue<Task> l5 = new LinkedList<>();
        l5.add(new Task("Which identifies similarities?", new String[]{"A. Compare", "B. Contrast", "C. Infer", "D. Summarize"}, 1));
        l5.add(new Task("Which identifies differences?", new String[]{"A. Compare", "B. Contrast", "C. Main Idea", "D. Theme"}, 2));
        l5.add(new Task("Cats and dogs are both pets. This is a _____?", new String[]{"A. Similarity", "B. Difference", "C. Theme", "D. Opinion"}, 1));
        l5.add(new Task("Dogs bark and cats meow. This is a _____?", new String[]{"A. Difference", "B. Similarity", "C. Summary", "D. Inference"}, 1));
        l5.add(new Task("Compare and contrast is used to identify _____?", new String[]{"A. Similarities and Differences", "B. Characters Only", "C. Themes Only", "D. Opinions Only"}, 1));
        curriculum.put(5, l5);
    }

    private void setupModule12Curriculum() {

        curriculum.clear();

        // LESSON 1: Important Details
        Queue<Task> l1 = new LinkedList<>();
        l1.add(new Task("Which belongs in a summary?", new String[]{"A. Main idea", "B. Every tiny detail", "C. Random opinion", "D. Decorations"}, 1));
        l1.add(new Task("A summary should be _____?", new String[]{"A. Short", "B. Long", "C. Confusing", "D. Repetitive"}, 1));
        l1.add(new Task("Summaries focus on _____ ideas.", new String[]{"A. Main", "B. Small", "C. Unrelated", "D. Random"}, 1));
        l1.add(new Task("Important details support the _____?", new String[]{"A. Main idea", "B. Color", "C. Font", "D. Picture"}, 1));
        l1.add(new Task("A summary helps readers _____?", new String[]{"A. Understand quickly", "B. Forget details", "C. Skip reading", "D. Ignore text"}, 1));
        curriculum.put(1, l1);

        // LESSON 2: Main Ideas
        Queue<Task> l2 = new LinkedList<>();
        l2.add(new Task("Dogs are loyal pets that help people. Main idea?", new String[]{"A. Dogs help people", "B. People", "C. Pets", "D. Loyalty"}, 1));
        l2.add(new Task("The passage explains recycling. Main idea?", new String[]{"A. Recycling", "B. Trash", "C. Plastic", "D. Paper"}, 1));
        l2.add(new Task("Plants need sunlight and water to grow. Main idea?", new String[]{"A. Plant growth", "B. Water", "C. Sunlight", "D. Soil"}, 1));
        l2.add(new Task("Exercise keeps the body healthy. Main idea?", new String[]{"A. Exercise", "B. Body", "C. Health", "D. Running"}, 1));
        l2.add(new Task("Reading improves vocabulary and knowledge. Main idea?", new String[]{"A. Benefits of reading", "B. Vocabulary", "C. Knowledge", "D. Books"}, 1));
        curriculum.put(2, l2);

        // LESSON 3: Unimportant Details
        Queue<Task> l3 = new LinkedList<>();
        l3.add(new Task("Which detail is least important in a summary?", new String[]{"A. Shirt color", "B. Main problem", "C. Solution", "D. Main event"}, 1));
        l3.add(new Task("Which should be removed from a summary?", new String[]{"A. Minor detail", "B. Main idea", "C. Key point", "D. Important event"}, 1));
        l3.add(new Task("A good summary avoids _____?", new String[]{"A. Unimportant details", "B. Main ideas", "C. Important facts", "D. Key events"}, 1));
        l3.add(new Task("What should NOT be included?", new String[]{"A. Tiny details", "B. Main ideas", "C. Supporting facts", "D. Important information"}, 1));
        l3.add(new Task("Summaries contain only the _____ information.", new String[]{"A. Most important", "B. Every", "C. Smallest", "D. Funniest"}, 1));
        curriculum.put(3, l3);

        // LESSON 4: Creating Summaries
        Queue<Task> l4 = new LinkedList<>();
        l4.add(new Task("Which is the first step in summarizing?", new String[]{"A. Identify the main idea", "B. Copy everything", "C. Ignore details", "D. Guess"}, 1));
        l4.add(new Task("After finding the main idea, what comes next?", new String[]{"A. Find important details", "B. Stop reading", "C. Skip text", "D. Rewrite everything"}, 1));
        l4.add(new Task("A summary should be written in _____?", new String[]{"A. Your own words", "B. Random words", "C. Pictures", "D. Numbers only"}, 1));
        l4.add(new Task("Good summaries are _____?", new String[]{"A. Clear and concise", "B. Long and repetitive", "C. Confusing", "D. Detailed"}, 1));
        l4.add(new Task("What helps make a strong summary?", new String[]{"A. Main idea and key details", "B. Every detail", "C. Opinions only", "D. Titles only"}, 1));
        curriculum.put(4, l4);

        // LESSON 5: Summary Review
        Queue<Task> l5 = new LinkedList<>();
        l5.add(new Task("What is the purpose of summarizing?", new String[]{"A. Condense information", "B. Lengthen information", "C. Change information", "D. Ignore information"}, 1));
        l5.add(new Task("What should summaries include?", new String[]{"A. Main ideas", "B. All details", "C. Colors", "D. Pictures"}, 1));
        l5.add(new Task("What should summaries avoid?", new String[]{"A. Minor details", "B. Key facts", "C. Main ideas", "D. Important events"}, 1));
        l5.add(new Task("A summary is usually _____ than the original text.", new String[]{"A. Shorter", "B. Longer", "C. Equal", "D. Larger"}, 1));
        l5.add(new Task("Summarizing helps readers _____?", new String[]{"A. Understand important information", "B. Forget information", "C. Skip text", "D. Remove meaning"}, 1));
        curriculum.put(5, l5);
    }

    private void setupModule13Curriculum() {

        curriculum.clear();

        // LESSON 1: Fact vs Opinion
        Queue<Task> l1 = new LinkedList<>();
        l1.add(new Task("Which is a fact?", new String[]{"A. The Earth revolves around the Sun", "B. Summer is the best season", "C. Pizza is delicious", "D. Dogs are the cutest pets"}, 1));
        l1.add(new Task("Which is an opinion?", new String[]{"A. Water freezes at 0°C", "B. Basketball is the most exciting sport", "C. The Moon orbits Earth", "D. Plants need sunlight"}, 2));
        l1.add(new Task("Which statement can be proven true?", new String[]{"A. Fact", "B. Opinion", "C. Prediction", "D. Feeling"}, 1));
        l1.add(new Task("Which statement expresses a belief?", new String[]{"A. Opinion", "B. Fact", "C. Evidence", "D. Data"}, 1));
        l1.add(new Task("Facts are based on _____?", new String[]{"A. Evidence", "B. Feelings", "C. Preferences", "D. Opinions"}, 1));
        curriculum.put(1, l1);

        // LESSON 2: Identifying Facts
        Queue<Task> l2 = new LinkedList<>();
        l2.add(new Task("Which is a fact?", new String[]{"A. The Philippines is in Southeast Asia", "B. The Philippines is the best country", "C. Beaches are amazing", "D. Mangoes are tastiest"}, 1));
        l2.add(new Task("Which can be verified?", new String[]{"A. Fact", "B. Opinion", "C. Preference", "D. Feeling"}, 1));
        l2.add(new Task("Which statement is factual?", new String[]{"A. Cats are mammals", "B. Cats are better than dogs", "C. Cats are cutest", "D. Cats are funniest"}, 1));
        l2.add(new Task("Facts are usually supported by _____?", new String[]{"A. Evidence", "B. Personal feelings", "C. Preferences", "D. Wishes"}, 1));
        l2.add(new Task("A newspaper report should mainly include _____?", new String[]{"A. Facts", "B. Opinions", "C. Feelings", "D. Guesses"}, 1));
        curriculum.put(2, l2);

        // LESSON 3: Identifying Opinions
        Queue<Task> l3 = new LinkedList<>();
        l3.add(new Task("Which is an opinion?", new String[]{"A. Reading is the best hobby", "B. Reading uses words", "C. Books contain pages", "D. Libraries store books"}, 1));
        l3.add(new Task("Which statement shows personal belief?", new String[]{"A. Opinion", "B. Fact", "C. Evidence", "D. Data"}, 1));
        l3.add(new Task("Which is an opinion?", new String[]{"A. Chocolate ice cream tastes better than vanilla", "B. Ice cream melts in heat", "C. Ice is frozen water", "D. The Sun is hot"}, 1));
        l3.add(new Task("Opinions often contain _____?", new String[]{"A. Personal feelings", "B. Scientific proof", "C. Measurements", "D. Statistics"}, 1));
        l3.add(new Task("Which word often signals an opinion?", new String[]{"A. Best", "B. Is", "C. Are", "D. Has"}, 1));
        curriculum.put(3, l3);

        // LESSON 4: Evaluating Arguments
        Queue<Task> l4 = new LinkedList<>();
        l4.add(new Task("A strong argument uses _____?", new String[]{"A. Evidence", "B. Guessing", "C. Rumors", "D. Assumptions"}, 1));
        l4.add(new Task("Which supports a claim best?", new String[]{"A. Facts", "B. Feelings", "C. Preferences", "D. Opinions"}, 1));
        l4.add(new Task("Good arguments include _____?", new String[]{"A. Reliable evidence", "B. Random guesses", "C. Rumors", "D. Assumptions"}, 1));
        l4.add(new Task("Why evaluate arguments?", new String[]{"A. To judge their strength", "B. To ignore them", "C. To shorten them", "D. To rewrite them"}, 1));
        l4.add(new Task("Credible information comes from _____ sources.", new String[]{"A. Reliable", "B. Unknown", "C. Random", "D. Unverified"}, 1));
        curriculum.put(4, l4);

        // LESSON 5: Critical Reading Review
        Queue<Task> l5 = new LinkedList<>();
        l5.add(new Task("What can be proven true or false?", new String[]{"A. Fact", "B. Opinion", "C. Feeling", "D. Preference"}, 1));
        l5.add(new Task("What expresses personal belief?", new String[]{"A. Opinion", "B. Fact", "C. Evidence", "D. Data"}, 1));
        l5.add(new Task("Strong arguments require _____?", new String[]{"A. Evidence", "B. Guesses", "C. Rumors", "D. Assumptions"}, 1));
        l5.add(new Task("Critical reading helps readers _____ information.", new String[]{"A. Evaluate", "B. Ignore", "C. Avoid", "D. Remove"}, 1));
        l5.add(new Task("Facts should be _____?", new String[]{"A. Verifiable", "B. Imagined", "C. Assumed", "D. Guessed"}, 1));
        curriculum.put(5, l5);
    }

    private void setupModule14Curriculum() {

        curriculum.clear();

        // LESSON 1: Theme
        Queue<Task> l1 = new LinkedList<>();
        l1.add(new Task("A story teaches that helping others is important. What is the theme?", new String[]{"A. Kindness", "B. Weather", "C. School", "D. Sports"}, 1));
        l1.add(new Task("A character never gives up despite challenges. Theme?", new String[]{"A. Perseverance", "B. Laziness", "C. Anger", "D. Fear"}, 1));
        l1.add(new Task("A story shows the value of honesty. Theme?", new String[]{"A. Honesty", "B. Wealth", "C. Travel", "D. Adventure"}, 1));
        l1.add(new Task("Friends working together to solve a problem show which theme?", new String[]{"A. Teamwork", "B. Competition", "C. Loneliness", "D. Confusion"}, 1));
        l1.add(new Task("A story teaches readers to respect others. Theme?", new String[]{"A. Respect", "B. Science", "C. Nature", "D. Reading"}, 1));
        curriculum.put(1, l1);

        // LESSON 2: Characters
        Queue<Task> l2 = new LinkedList<>();
        l2.add(new Task("Who is the main person in a story?", new String[]{"A. Character", "B. Setting", "C. Theme", "D. Plot"}, 1));
        l2.add(new Task("The hero of a story is often called the _____?", new String[]{"A. Protagonist", "B. Villain", "C. Narrator", "D. Reader"}, 1));
        l2.add(new Task("A character who opposes the hero is called the _____?", new String[]{"A. Antagonist", "B. Protagonist", "C. Author", "D. Narrator"}, 1));
        l2.add(new Task("Characters can be people, animals, or _____?", new String[]{"A. Imaginary beings", "B. Buildings", "C. Roads", "D. Weather"}, 1));
        l2.add(new Task("Characters move the _____ forward.", new String[]{"A. Plot", "B. Cover", "C. Chapter Number", "D. Font"}, 1));
        curriculum.put(2, l2);

        // LESSON 3: Character Development
        Queue<Task> l3 = new LinkedList<>();
        l3.add(new Task("A shy child becomes confident. This shows _____?", new String[]{"A. Character Development", "B. Setting", "C. Theme", "D. Symbolism"}, 1));
        l3.add(new Task("A character learns from mistakes. What changed?", new String[]{"A. Character Growth", "B. Location", "C. Author", "D. Title"}, 1));
        l3.add(new Task("Development happens when a character _____?", new String[]{"A. Changes", "B. Disappears", "C. Sleeps", "D. Stops talking"}, 1));
        l3.add(new Task("A selfish character becoming generous shows _____?", new String[]{"A. Growth", "B. Setting", "C. Conflict", "D. Genre"}, 1));
        l3.add(new Task("Character development helps readers understand _____?", new String[]{"A. Changes in behavior", "B. Book pages", "C. Pictures", "D. Fonts"}, 1));
        curriculum.put(3, l3);

        // LESSON 4: Symbolism
        Queue<Task> l4 = new LinkedList<>();
        l4.add(new Task("A dove often symbolizes _____?", new String[]{"A. Peace", "B. Anger", "C. Hunger", "D. Fear"}, 1));
        l4.add(new Task("A heart symbol often represents _____?", new String[]{"A. Love", "B. Sports", "C. Work", "D. Travel"}, 1));
        l4.add(new Task("Symbolism means an object represents a _____ idea.", new String[]{"A. Deeper", "B. Smaller", "C. Random", "D. Unimportant"}, 1));
        l4.add(new Task("A bright light may symbolize _____?", new String[]{"A. Hope", "B. Darkness", "C. Fear", "D. Silence"}, 1));
        l4.add(new Task("A chain may symbolize _____?", new String[]{"A. Restriction", "B. Freedom", "C. Happiness", "D. Victory"}, 1));
        curriculum.put(4, l4);

        // LESSON 5: Literary Elements Review
        Queue<Task> l5 = new LinkedList<>();
        l5.add(new Task("The lesson or message of a story is the _____?", new String[]{"A. Theme", "B. Setting", "C. Character", "D. Symbol"}, 1));
        l5.add(new Task("People, animals, or creatures in stories are _____?", new String[]{"A. Characters", "B. Settings", "C. Themes", "D. Titles"}, 1));
        l5.add(new Task("Character development refers to _____?", new String[]{"A. Change and growth", "B. Story length", "C. Setting", "D. Author"}, 1));
        l5.add(new Task("A symbol represents a _____ meaning.", new String[]{"A. Deeper", "B. Smaller", "C. Literal only", "D. Random"}, 1));
        l5.add(new Task("Literary elements help readers _____ stories.", new String[]{"A. Analyze", "B. Ignore", "C. Delete", "D. Skip"}, 1));
        curriculum.put(5, l5);
    }

    private void setupModule15Curriculum() {

        curriculum.clear();

        // LESSON 1: Identifying Evidence
        Queue<Task> l1 = new LinkedList<>();
        l1.add(new Task("What supports a claim?", new String[]{"A. Evidence", "B. Guess", "C. Rumor", "D. Opinion"}, 1));
        l1.add(new Task("Statistics are a type of _____?", new String[]{"A. Evidence", "B. Fiction", "C. Opinion", "D. Prediction"}, 1));
        l1.add(new Task("A direct quotation can be used as _____?", new String[]{"A. Evidence", "B. Rumor", "C. Guess", "D. Opinion"}, 1));
        l1.add(new Task("Evidence helps prove a _____?", new String[]{"A. Claim", "B. Font", "C. Chapter", "D. Theme"}, 1));
        l1.add(new Task("Which supports an argument best?", new String[]{"A. Facts", "B. Guesses", "C. Feelings", "D. Rumors"}, 1));
        curriculum.put(1, l1);

        // LESSON 2: Reliable Sources
        Queue<Task> l2 = new LinkedList<>();
        l2.add(new Task("Which source is generally more reliable?", new String[]{"A. Encyclopedia", "B. Random Post", "C. Rumor", "D. Anonymous Comment"}, 1));
        l2.add(new Task("Reliable information comes from _____ sources.", new String[]{"A. Credible", "B. Unknown", "C. Random", "D. Fake"}, 1));
        l2.add(new Task("A trusted educational website is usually _____?", new String[]{"A. Reliable", "B. False", "C. Unverified", "D. Misleading"}, 1));
        l2.add(new Task("Before using information, you should _____?", new String[]{"A. Check the source", "B. Assume it is true", "C. Ignore it", "D. Delete it"}, 1));
        l2.add(new Task("Expert authors often provide more _____ information.", new String[]{"A. Reliable", "B. Random", "C. Incorrect", "D. Fictional"}, 1));
        curriculum.put(2, l2);

        // LESSON 3: Strong vs Weak Evidence
        Queue<Task> l3 = new LinkedList<>();
        l3.add(new Task("Which is stronger evidence?", new String[]{"A. Survey Results", "B. Personal Guess", "C. Rumor", "D. Opinion"}, 1));
        l3.add(new Task("Facts usually provide _____ evidence.", new String[]{"A. Stronger", "B. Weaker", "C. No", "D. Confusing"}, 1));
        l3.add(new Task("A rumor is considered _____ evidence.", new String[]{"A. Weak", "B. Strong", "C. Reliable", "D. Proven"}, 1));
        l3.add(new Task("Research findings are often _____ evidence.", new String[]{"A. Strong", "B. Weak", "C. Useless", "D. Fictional"}, 1));
        l3.add(new Task("Evidence should be _____ to the claim.", new String[]{"A. Relevant", "B. Unrelated", "C. Random", "D. Opposite"}, 1));
        curriculum.put(3, l3);

        // LESSON 4: Supporting Claims
        Queue<Task> l4 = new LinkedList<>();
        l4.add(new Task("A claim needs _____ to support it.", new String[]{"A. Evidence", "B. Guessing", "C. Opinion only", "D. Rumors"}, 1));
        l4.add(new Task("Which best supports 'Exercise is healthy'?", new String[]{"A. Medical Research", "B. Rumor", "C. Personal Guess", "D. Joke"}, 1));
        l4.add(new Task("Evidence should help readers _____ a claim.", new String[]{"A. Believe", "B. Ignore", "C. Forget", "D. Remove"}, 1));
        l4.add(new Task("Strong claims require _____ evidence.", new String[]{"A. Strong", "B. Weak", "C. No", "D. Random"}, 1));
        l4.add(new Task("The purpose of evidence is to _____?", new String[]{"A. Support arguments", "B. Decorate text", "C. Lengthen stories", "D. Entertain readers"}, 1));
        curriculum.put(4, l4);

        // LESSON 5: Evidence Review
        Queue<Task> l5 = new LinkedList<>();
        l5.add(new Task("What helps prove a statement?", new String[]{"A. Evidence", "B. Guess", "C. Opinion", "D. Rumor"}, 1));
        l5.add(new Task("Reliable evidence comes from _____ sources.", new String[]{"A. Credible", "B. Unknown", "C. Random", "D. Weak"}, 1));
        l5.add(new Task("Strong evidence is usually based on _____?", new String[]{"A. Facts", "B. Feelings", "C. Assumptions", "D. Guesses"}, 1));
        l5.add(new Task("Why evaluate evidence?", new String[]{"A. Determine quality", "B. Make it longer", "C. Remove facts", "D. Add rumors"}, 1));
        l5.add(new Task("Good readers check if evidence is _____?", new String[]{"A. Reliable and Relevant", "B. Funny", "C. Long", "D. Colorful"}, 1));
        curriculum.put(5, l5);
    }

    private void setupModule16Curriculum() {

        curriculum.clear();

        // LESSON 1: Personal Connections
        Queue<Task> l1 = new LinkedList<>();
        l1.add(new Task("A story describes helping a friend. What should you do first?", new String[]{"A. Connect it to your own experience", "B. Ignore it", "C. Memorize it", "D. Rewrite it"}, 1));
        l1.add(new Task("Making a text-to-self connection means _____?", new String[]{"A. Relating the story to your life", "B. Changing the story", "C. Ignoring the story", "D. Memorizing every word"}, 1));
        l1.add(new Task("Why connect stories to personal experiences?", new String[]{"A. Better understanding", "B. Make stories longer", "C. Change the ending", "D. Skip reading"}, 1));
        l1.add(new Task("If a character is nervous before a test and you felt the same, this is a _____?", new String[]{"A. Personal connection", "B. Theme", "C. Fact", "D. Symbol"}, 1));
        l1.add(new Task("Personal connections help readers become more _____?", new String[]{"A. Engaged", "B. Confused", "C. Forgetful", "D. Distracted"}, 1));
        curriculum.put(1, l1);

        // LESSON 2: Understanding Different Interpretations
        Queue<Task> l2 = new LinkedList<>();
        l2.add(new Task("Can two readers have different interpretations of the same story?", new String[]{"A. Yes", "B. No", "C. Never", "D. Impossible"}, 1));
        l2.add(new Task("Different interpretations come from different _____?", new String[]{"A. Experiences", "B. Colors", "C. Fonts", "D. Pages"}, 1));
        l2.add(new Task("A story may have more than one _____?", new String[]{"A. Meaning", "B. Page", "C. Character", "D. Cover"}, 1));
        l2.add(new Task("Readers interpret stories by using _____?", new String[]{"A. Prior knowledge", "B. Luck", "C. Guessing only", "D. Colors"}, 1));
        l2.add(new Task("Interpretation means _____ meaning from a text.", new String[]{"A. Explaining", "B. Ignoring", "C. Removing", "D. Hiding"}, 1));
        curriculum.put(2, l2);

        // LESSON 3: Lessons and Messages
        Queue<Task> l3 = new LinkedList<>();
        l3.add(new Task("A story about helping others may teach _____?", new String[]{"A. Kindness", "B. Laziness", "C. Anger", "D. Fear"}, 1));
        l3.add(new Task("The lesson learned from a story is often called the _____?", new String[]{"A. Message", "B. Cover", "C. Font", "D. Setting"}, 1));
        l3.add(new Task("A story about hard work succeeding may teach _____?", new String[]{"A. Perseverance", "B. Giving Up", "C. Complaining", "D. Avoidance"}, 1));
        l3.add(new Task("Readers can apply lessons from stories to _____?", new String[]{"A. Real Life", "B. Book Pages", "C. Covers", "D. Titles"}, 1));
        l3.add(new Task("Understanding a story's message helps readers _____?", new String[]{"A. Learn", "B. Forget", "C. Ignore", "D. Skip"}, 1));
        curriculum.put(3, l3);

        // LESSON 4: Reflection
        Queue<Task> l4 = new LinkedList<>();
        l4.add(new Task("Reflection means thinking deeply about what you _____?", new String[]{"A. Read", "B. Ignore", "C. Delete", "D. Skip"}, 1));
        l4.add(new Task("Why is reflection important after reading?", new String[]{"A. It deepens understanding", "B. It removes meaning", "C. It shortens stories", "D. It changes facts"}, 1));
        l4.add(new Task("A reflection journal records your _____?", new String[]{"A. Thoughts and reactions", "B. Grades only", "C. Book prices", "D. Page numbers"}, 1));
        l4.add(new Task("When reflecting, readers think about _____?", new String[]{"A. What they learned", "B. Font size", "C. Cover design", "D. Chapter numbers"}, 1));
        l4.add(new Task("Reflection can help improve _____?", new String[]{"A. Critical thinking", "B. Handwriting only", "C. Typing speed", "D. Drawing skills"}, 1));
        curriculum.put(4, l4);

        // LESSON 5: Reflection and Interpretation Review
        Queue<Task> l5 = new LinkedList<>();
        l5.add(new Task("Connecting a story to your own life is called _____?", new String[]{"A. Personal Connection", "B. Summarizing", "C. Comparing", "D. Fact Checking"}, 1));
        l5.add(new Task("Different readers may have different _____?", new String[]{"A. Interpretations", "B. Pages", "C. Fonts", "D. Covers"}, 1));
        l5.add(new Task("Stories can have multiple _____?", new String[]{"A. Meanings", "B. Covers", "C. Authors", "D. Pages"}, 1));
        l5.add(new Task("Reflection helps readers understand texts more _____?", new String[]{"A. Deeply", "B. Quickly", "C. Poorly", "D. Less"}, 1));
        l5.add(new Task("What is the final goal of reflection and interpretation?", new String[]{"A. Gain deeper understanding", "B. Memorize pages", "C. Count words", "D. Finish quickly"}, 1));
        curriculum.put(5, l5);
    }



    private void updateCurrentModuleDisplay() {

        int module = DashBoardController.getCurrentModuleNumber();

        switch (module) {

            case 1:
                currentModuleview.setImage(new Image("file:src/Pictures/Mod1.png"));
                currentModuleviewLesson.setImage(new Image("file:src/Pictures/Mod1.png"));
                currentModText.setText("Module 1: Letter & Word Recognition. Complete the sequential curriculum.");
                break;

            case 2:
                currentModuleview.setImage(new Image("file:src/Pictures/Mod2.png"));
                currentModuleviewLesson.setImage(new Image("file:src/Pictures/Mod2.png"));
                currentModText.setText("Module 2: Vocabulary Builder. Learn common everyday words and meanings.");
                break;

            case 3:
                currentModuleview.setImage(new Image("file:src/Pictures/Mod3.png"));
                currentModuleviewLesson.setImage(new Image("file:src/Pictures/Mod3.png"));
                currentModText.setText("Module 3: Simple Sentence Understanding. Read and understand short sentences.");
                break;

            case 4:
                currentModuleview.setImage(new Image("file:src/Pictures/Mod4.png"));
                currentModuleviewLesson.setImage(new Image("file:src/Pictures/Mod4.png"));
                currentModText.setText("Module 4: Basic Story Comprehension. Identify characters, settings, and events.");
                break;

            case 5:
                currentModuleview.setImage(new Image("file:src/Pictures/Mod5.png"));
                currentModuleviewLesson.setImage(new Image("file:src/Pictures/Mod5.png"));
                currentModText.setText("Module 5: Main Idea and Details.");
                break;

            case 6:
                currentModuleview.setImage(new Image("file:src/Pictures/Mod6.png"));
                currentModuleviewLesson.setImage(new Image("file:src/Pictures/Mod6.png"));
                currentModText.setText("Module 6: Vocabulary in Context.");
                break;

            case 7:
                currentModuleview.setImage(new Image("file:src/Pictures/Mod7.png"));
                currentModuleviewLesson.setImage(new Image("file:src/Pictures/Mod7.png"));
                currentModText.setText("Module 7: Sequencing Events.");
                break;

            case 8:
                currentModuleview.setImage(new Image("file:src/Pictures/Mod8.png"));
                currentModuleviewLesson.setImage(new Image("file:src/Pictures/Mod8.png"));
                currentModText.setText("Module 8: Paragraph Comprehension.");
                break;

            case 9:
                currentModuleview.setImage(new Image("file:src/Pictures/Mod9.png"));
                currentModuleviewLesson.setImage(new Image("file:src/Pictures/Mod9.png"));
                currentModText.setText("Module 9: Making Inferences.");
                break;

            case 10:
                currentModuleview.setImage(new Image("file:src/Pictures/Mod10.png"));
                currentModuleviewLesson.setImage(new Image("file:src/Pictures/Mod10.png"));
                currentModText.setText("Module 10: Author's Purpose.");
                break;

            case 11:
                currentModuleview.setImage(new Image("file:src/Pictures/Mod11.png"));
                currentModuleviewLesson.setImage(new Image("file:src/Pictures/Mod11.png"));
                currentModText.setText("Module 11: Compare and Contrast.");
                break;

            case 12:
                currentModuleview.setImage(new Image("file:src/Pictures/Mod12.png"));
                currentModuleviewLesson.setImage(new Image("file:src/Pictures/Mod12.png"));
                currentModText.setText("Module 12: Summarization Skills.");
                break;

            case 13:
                currentModuleview.setImage(new Image("file:src/Pictures/Mod13.png"));
                currentModuleviewLesson.setImage(new Image("file:src/Pictures/Mod13.png"));
                currentModText.setText("Module 13: Critical Reading.");
                break;

            case 14:
                currentModuleview.setImage(new Image("file:src/Pictures/Mod14.png"));
                currentModuleviewLesson.setImage(new Image("file:src/Pictures/Mod14.png"));
                currentModText.setText("Module 14: Analyzing Literary Elements.");
                break;

            case 15:
                currentModuleview.setImage(new Image("file:src/Pictures/Mod15.png"));
                currentModuleviewLesson.setImage(new Image("file:src/Pictures/Mod15.png"));
                currentModText.setText("Module 15: Evaluating Evidence.");
                break;

            case 16:
                currentModuleview.setImage(new Image("file:src/Pictures/Mod16.png"));
                currentModuleviewLesson.setImage(new Image("file:src/Pictures/Mod16.png"));
                currentModText.setText("Module 16: Reflection and Interpretation.");
                break;
        }
    }

    private void showStartScreen() {
        if (timer != null) timer.stop();
        timerLabel.setVisible(false);
        startScreenPane.setVisible(true);
        quizScreenPane.setVisible(false);
        lessonBreakPane.setVisible(false);
        resultsScreenPane.setVisible(false);
        headerTitleLabel.setText("ReadBloom");

        if (highestCompletedLesson == 0) {
            startOrContinueBtn.setText("Start Module");
        } else if (highestCompletedLesson < 5) {
            startOrContinueBtn.setText("Continue (Lesson " + (highestCompletedLesson + 1) + ")");
        } else {
            startOrContinueBtn.setText("Restart Module");
        }
    }

    @FXML
    public void handleStartOrContinue() {

        // The post-test never goes through the lesson
        // start screen flow.
        if (isPostTestMode) {
            startTierPostTest();
            return;
        }

        if (highestCompletedLesson >= 5) {
            score = 0;
            highestCompletedLesson = 0;
            headerScoreLabel.setText("Score: 0");
        }

        int targetLesson = (highestCompletedLesson == 0) ? 1 : highestCompletedLesson + 1;
        if (targetLesson > 5) targetLesson = 1;
        loadLesson(targetLesson);
    }

    private void loadLesson(int lessonNum) {
        currentLesson = lessonNum;
        lessonStartScore = score;
        activeQueue.clear();
        Queue<Task> tasks = curriculum.get(lessonNum);
        if (tasks != null) {
            activeQueue.addAll(tasks);
            totalTasksInCurrentLesson = activeQueue.size();
        }

        startScreenPane.setVisible(false);
        lessonBreakPane.setVisible(false);
        resultsScreenPane.setVisible(false);
        quizScreenPane.setVisible(true);
        loadNextTask();
    }

    private void loadNextTask() {
        if (activeQueue.isEmpty()) {
            if (timer != null) timer.stop();
            timerLabel.setVisible(false);

            // Tier post-test finished -> straight to the
            // results screen (no lesson bookkeeping).
            if (isPostTestMode) {
                showResultsScreen();
                return;
            }

            if (currentLesson > highestCompletedLesson) {
                highestCompletedLesson = currentLesson;
            }

            /*
             * Record this lesson's score in the
             * assessment result and save it to the
             * JSON file (5 tasks x 10 points = 50).
             */
            DashBoardController.storeLessonResult(
                    DashBoardController.getCurrentModuleNumber(),
                    currentLesson,
                    score - lessonStartScore,
                    50
            );

            if (currentLesson < 5) {
                showLessonBreakScreen();
            } else {
                showResultsScreen();
            }
            return;
        }

        currentTask = activeQueue.poll();
        int taskNumber = totalTasksInCurrentLesson - activeQueue.size();

        if (isPostTestMode) {
            lessonIndicatorLabel.setText(
                    "Tier " + DashBoardController.targetTier
                            + " Post-Test (Question "
                            + taskNumber + "/"
                            + totalTasksInCurrentLesson + ")");
        } else {
            lessonIndicatorLabel.setText("Lesson " + currentLesson + " of 5 (Task " + taskNumber + "/" + totalTasksInCurrentLesson + ")");
        }
        mainPromptLabel.setText(currentTask.prompt);
        optBtn1.setText(currentTask.options[0]);
        optBtn2.setText(currentTask.options[1]);
        optBtn3.setText(currentTask.options[2]);
        optBtn4.setText(currentTask.options[3]);

        setButtonsEnabled(true);
        feedbackLabel.setText(""); // Cleared out chatter

        selectedAnswer = -1;
        selectedButton = null;

        optBtn1.setStyle(DEFAULT_BUTTON_STYLE);
        optBtn2.setStyle(DEFAULT_BUTTON_STYLE);
        optBtn3.setStyle(DEFAULT_BUTTON_STYLE);
        optBtn4.setStyle(DEFAULT_BUTTON_STYLE);

        timerLabel.setVisible(true);
        startTaskTimer();
    }

    private void startTaskTimer() {
        secondsRemaining = 30;
        if (timer != null) {
            timer.stop();
        }

        timerLabel.setText("Time: " + secondsRemaining + "s");

        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            secondsRemaining--;
            timerLabel.setText("Time: " + secondsRemaining + "s");

            if (secondsRemaining <= 0) {
                timer.stop();
                checkAnswer(-1);
            }
        }));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
    }

    @FXML
    public void handleOption1() {
        selectAnswer(1, optBtn1);
    }

    @FXML
    public void handleOption2() {
        selectAnswer(2, optBtn2);
    }

    @FXML
    public void handleOption3() {
        selectAnswer(3, optBtn3);
    }

    @FXML
    public void handleOption4() {
        selectAnswer(4, optBtn4);
    }

    private void checkAnswer(int selected) {
        if (currentTask == null) return;

        if (timer != null) {
            timer.stop();
        }

        setButtonsEnabled(false);

        if (selected == currentTask.correctIndex) {
            score += 10;
            headerScoreLabel.setText("Score: " + score);
            feedbackLabel.setText("CORRECT");
            feedbackLabel.setStyle(
                    "-fx-text-fill: green;" +
                            "-fx-font-size: 14px;" +
                            "-fx-font-weight: bold;"
            );
        } else {
            feedbackLabel.setText("INCORRECT");
            feedbackLabel.setStyle(
                    "-fx-text-fill: red;" +
                            "-fx-font-size: 14px;" +
                            "-fx-font-weight: bold;"
            );
        }

        javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.millis(700));
        pause.setOnFinished(e -> loadNextTask());
        pause.play();
    }

    private static final String DEFAULT_BUTTON_STYLE =
            "-fx-padding: 10px;" +
                    "-fx-background-color: #5C8001;" +
                    "-fx-text-fill: white;" +
                    "-fx-background-radius: 8px;" +
                    "-fx-font-weight: bold;";

    private static final String SELECTED_BUTTON_STYLE =
            "-fx-padding: 10px;" +
                    "-fx-background-color: #7CB518;" +
                    "-fx-text-fill: white;" +
                    "-fx-background-radius: 8px;" +
                    "-fx-font-weight: bold;";

    private void selectAnswer(int answer, Button btn) {

        selectedAnswer = answer;

        optBtn1.setStyle(DEFAULT_BUTTON_STYLE);
        optBtn2.setStyle(DEFAULT_BUTTON_STYLE);
        optBtn3.setStyle(DEFAULT_BUTTON_STYLE);
        optBtn4.setStyle(DEFAULT_BUTTON_STYLE);

        selectedButton = btn;

        btn.setStyle(SELECTED_BUTTON_STYLE);
    }

    @FXML
    public void handleNextButton() {

        if (selectedAnswer == -1) {
            feedbackLabel.setText("Please select an answer first.");
            return;
        }
        checkAnswer(selectedAnswer);
    }

    private void setButtonsEnabled(boolean enabled) {
        optBtn1.setDisable(!enabled);
        optBtn2.setDisable(!enabled);
        optBtn3.setDisable(!enabled);
        optBtn4.setDisable(!enabled);
    }

    private void showLessonBreakScreen() {
        if (timer != null) timer.stop();
        timerLabel.setVisible(false);
        quizScreenPane.setVisible(false);
        lessonBreakPane.setVisible(true);
        breakTitleLabel.setText("Lesson " + currentLesson + " Complete!");
        breakScoreLabel.setText("Current Score: " + score);

        if (currentLesson < 5) {
            breakContinueBtn.setText("Continue to Lesson " + (currentLesson + 1));
            breakContinueBtn.setVisible(true);
        }
    }

    @FXML
    public void handleContinueFromBreak() {
        if (currentLesson < 5) {
            loadLesson(currentLesson + 1);
        } else {
            showResultsScreen();
        }
    }

    private void showResultsScreen() {

        if (timer != null) {
            timer.stop();
        }

        timerLabel.setVisible(false);
        quizScreenPane.setVisible(false);
        lessonBreakPane.setVisible(false);
        resultsScreenPane.setVisible(true);

        /*
         * ===== TIER POST-TEST RESULT =====
         * Evaluate the 80% gate exactly once:
         *   >= 80% unlocks the next tier + badge,
         *   <  80% queues the weak modules for review.
         */
        if (isPostTestMode) {

            finalScoreLabel.setText(
                    "Tier Post-Test Score: " + score
                            + " / 100  (need 80 to pass)"
            );

            if (!postTestResultSaved) {

                DashBoardController.evaluateTierPostTest(
                        DashBoardController.targetTier,
                        score,
                        100
                );

                // Back to normal module mode
                DashBoardController.assessmentMode =
                        DashBoardController.MODULE_MODE;

                postTestResultSaved = true;
            }

        } else {

            finalScoreLabel.setText(
                    "Final Score: " + score + " / 250"
            );

            /*
             * Save the module result only once.
             */
            if (!moduleResultSaved) {

                int completedModuleNumber =
                        DashBoardController.getCurrentModuleNumber();

                DashBoardController.completeCurrentModule(
                        completedModuleNumber,
                        score,
                        250
                );

                moduleResultSaved = true;
            }
        }

        /*
         * Create the dashboard button only once.
         */
        if (returnToDashboardButton == null) {

            returnToDashboardButton =
                    new Button("Return to Dashboard");

            returnToDashboardButton.setPrefWidth(250);
            returnToDashboardButton.setPrefHeight(47);

            returnToDashboardButton.setLayoutX(43);
            returnToDashboardButton.setLayoutY(530);

            returnToDashboardButton.setStyle(
                    "-fx-background-color: #F3DE2C;" +
                            "-fx-text-fill: #5C8001;" +
                            "-fx-font-size: 14px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-background-radius: 8px;" +
                            "-fx-cursor: hand;"
            );

            returnToDashboardButton.setOnAction(event -> {
                DashBoardController.returnToMainDashboard(
                        returnToDashboardButton
                );
            });
            resultsScreenPane.getChildren().add(
                    returnToDashboardButton
            );
        }

        returnToDashboardButton.setVisible(true);
        returnToDashboardButton.setManaged(true);
    }

    @FXML
    public void handleReturnToStart() {
        showStartScreen();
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
}