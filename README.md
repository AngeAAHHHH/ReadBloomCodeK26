
Read Bloom
Read Bloom is a JavaFX-based literacy learning application designed to help learners develop foundational reading skills through structured lessons, assessments, progress tracking, and personalized module recommendations.
The application guides learners through a sequence of reading modules, records assessment results, identifies areas that need improvement, and recommends suitable learning activities based on individual performance.
Features

- User registration and login
- Automatically generated student IDs
- Diagnostic reading assessment
- Module-based literacy lessons
- Multiple-choice learning activities
- Post-tests for measuring module mastery
- Personalized module recommendations
- Weak-skill and weak-module detection
- Tier-based learning progression
- Learner badges and achievement levels
- Assessment history tracking
- Weekly learning-time tracking
- Module completion and progress monitoring
- BloomBee notification popups
- Local JSON-based account and progress storage
Learning Progression
Read Bloom organizes its learning content into progressive modules and difficulty tiers. Learners begin with foundational reading activities and unlock additional content as they complete lessons and assessments.
The recommendation system considers information such as:

- Diagnostic assessment results
- Previous module scores
- Lesson performance
- Skill mastery
- Module difficulty
- Incomplete or weak modules
- Tier requirements
- Post-test results
Modules that require additional practice may be recommended again before the learner continues to more difficult material.
Badges
Learners can earn different reading badges as they progress through the system:

- Seedling
- Sprout
- Blooming Reader
- Master
These badges represent the learner’s current stage in the Read Bloom learning progression.
Technologies Used

- Java
- JavaFX
- FXML
- CSS
- Gson
- JSON
- Object-oriented programming
- Java Collections Framework
The project uses data structures such as arrays, lists, queues, linked lists, sets, maps, deques, and priority queues to manage learner data, assessment history, module access, and personalized recommendations.
Project Structure
A recommended project structure is shown below:
ReadBloom/
├── data/
│   └── accounts.json
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── org/
│   │   │       └── readbloom/
│   │   │           ├── Account.java
│   │   │           ├── AccountManager.java
│   │   │           ├── BloomBeePopupManager.java
│   │   │           ├── DashBoardController.java
│   │   │           ├── DIAGNOSTICInstructionsController.java
│   │   │           ├── DIAGNOSTICTestController.java
│   │   │           ├── LandingPageController.java
│   │   │           ├── LogInController.java
│   │   │           ├── Main.java
│   │   │           ├── ReadBloomApplication.java
│   │   │           ├── ReadBloomController.java
│   │   │           └── ResultsController.java
│   │   └── resources/
│   │       └── org/
│   │           └── readbloom/
│   │               ├── LandingPage.fxml
│   │               ├── LogInPage.fxml
│   │               ├── DIAGNOSTIC_Instructions.fxml
│   │               ├── Diagnostic_Tests.fxml
│   │               ├── Results.fxml
│   │               ├── MainDashBoard.fxml
│   │               ├── ModulesDashBoard.fxml
│   │               ├── UserDashBoard.fxml
│   │               └── ReadBloomView.fxml
│   └── Pictures/
│       ├── logo.png
│       ├── MainDashBoardBg.jpg
│       ├── BLOOMBEE(LETTER).png
│       ├── BLOOMBEE(envelope).png
│       ├── Seedling.png
│       ├── Sprout.png
│       ├── BloomingReader.png
│       ├── Master.png
│       └── module images
└── README.md
Adjust the folders if the current project uses a different resource layout. The FXML files, images, and JSON data file must remain accessible through the paths referenced in the Java source code.
Requirements
Before running the application, install the following:

- Java Development Kit, or JDK
- JavaFX SDK
- An IDE with Java support, such as IntelliJ IDEA
- Gson library
The Java version and JavaFX version should be compatible with each other.
Required JavaFX Modules
The application uses the following JavaFX modules:
javafx.controls
javafx.fxml
If the project uses a module-info.java file, it may require a configuration similar to the following:
module org.readbloom {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;

    opens main.java.org.readbloom to javafx.fxml;
    exports main.java.org.readbloom;
}
Update the module and package names if the project structure is different.
Installation
1. Clone the repository
Open a terminal and run:
git clone https://github.com/YOUR-USERNAME/read-bloom.git
cd read-bloom
Replace YOUR-USERNAME with the GitHub username or organization that owns the repository.
2. Open the project
Open the cloned project folder in IntelliJ IDEA or another Java IDE.
If IntelliJ IDEA does not automatically detect the source folder:

1. Right-click the Java source folder.
2. Select Mark Directory as.
3. Select Sources Root.
Mark the folder containing the FXML files and other application resources as Resources Root.
3. Add JavaFX

1. Download and extract the JavaFX SDK.
2. Open File → Project Structure → Libraries.
3. Select Add → Java.
4. Choose the lib folder inside the extracted JavaFX SDK.
5. Apply the library to the project.
4. Add Gson
Add the Gson JAR file to the project libraries:

1. Download the Gson library.
2. Open File → Project Structure → Libraries.
3. Select Add → Java.
4. Locate and select the Gson JAR file.
5. Apply the library to the project.
If the repository already contains a dependency manager configuration, add Gson through that dependency manager instead.
5. Configure the JavaFX virtual machine options
Open the run configuration for the application and add:
--module-path "PATH_TO_JAVAFX/lib" --add-modules javafx.controls,javafx.fxml
Replace PATH_TO_JAVAFX with the actual location of the JavaFX SDK.
Example for Windows:
--module-path "C:\javafx-sdk\lib" --add-modules javafx.controls,javafx.fxml
Example for macOS or Linux:
--module-path "/home/user/javafx-sdk/lib" --add-modules javafx.controls,javafx.fxml
Data File Setup
Read Bloom stores registered accounts and learner progress in:
data/accounts.json
Before running the program:

1. Create a folder named data in the project root if the folder does not exist.
2. Create an accounts.json file inside the folder.
3. Add an empty JSON array:
[]
The file should initially look like this:
ReadBloom/
└── data/
    └── accounts.json
The system uses this file to save account information, diagnostic results, badges, module progress, assessment history, weak modules, tier progress, and weekly learning time.
Running the Application
The main entry point is:
main.java.org.readbloom.Main
To run the application in IntelliJ IDEA:

1. Open Main.java.
2. Right-click inside the editor.
3. Select Run 'Main.main()'.
The Main class launches ReadBloomApplication, which opens the login interface from:
/org/readbloom/LogInPage.fxml
Basic Usage

1. Launch the application.
2. Create a learner account or sign in with an existing account.
3. Complete the diagnostic assessment.
4. View the assigned badge and recommended learning module.
5. Open an available module.
6. Complete its lessons and assessment activities.
7. Take the required post-test.
8. Review assessment history and progress.
9. Follow BloomBee’s recommendations for the next module or additional practice.
Troubleshooting
JavaFX runtime components are missing
Confirm that the JavaFX SDK is installed and that the following virtual machine options are present:
--module-path "PATH_TO_JAVAFX/lib" --add-modules javafx.controls,javafx.fxml
FXML file cannot be found
Check that:

- The FXML files are inside the resources directory.
- The resources directory is marked as a Resources Root.
- The capitalization of each filename matches the Java code.
- The resource paths begin with the correct /org/readbloom/ location.
Images are not displayed
Some image paths may depend on the working directory. Make sure that:

- The Pictures folder exists.
- Image filenames use the correct capitalization.
- The expected BloomBee, badge, background, and module images are present.
- The application is started from the project root.
Account data is not saved
Check that:

- The data folder exists.
- data/accounts.json exists.
- The JSON file contains valid JSON.
- The application has permission to write to the file.
- The working directory is set to the project root.
Gson classes cannot be found
Make sure the Gson library is included in the project dependencies and applied to the module.
Important Notes

- Do not rename FXML controls without updating their corresponding @FXML fields and event methods.
- Keep resource filenames and capitalization consistent.
- Back up data/accounts.json before changing its structure.
- Avoid committing real learner account information to a public repository.
- Consider adding data/accounts.json to .gitignore and providing an empty example file instead.
Example .gitignore entry:
data/accounts.json
An example data file may be committed as:
data/accounts.example.json
with the following content:
[]
Future Improvements
Possible improvements include:

- Password hashing
- Input validation and clearer error messages
- Automated unit and integration tests
- Maven or Gradle dependency management
- Improved accessibility
- Expanded lesson content
- Exportable learner progress reports
- Teacher or administrator dashboards
- Database-based account storage
- Packaged desktop releases
Contributors

- Ace Ablao
- Add the names of the remaining project contributors here.
License
This project was created for educational purposes.
Add a license file before distributing, modifying, or reusing the project outside its intended academic use.
