package main.java.org.readbloom;

import java.util.ArrayList;
import java.util.List;

public class Account {

    private String studentID;
    private String username;
    private String email;
    private String password;

    // Diagnostic test results
    private int vocabularyScore = 0;
    private int sentenceScore = 0;
    private int readingScore = 0;
    private int totalScore = 0;

    // Badges earned from the diagnostic test
    private List<String> badges = new ArrayList<>();
    private String badgeImagePath = "";


    // Weak modules flagged for review after a failed
    // tier post-test - persisted so the remediation
    // loop survives an app restart
    private List<Integer> weakModules = new ArrayList<>();
    private int currentTier = 1;
    private int pendingTierPostTest = 0;
    private boolean currentTierPostTestPassed = false;

    // =========================================================
    // MODULE / LESSON / WEEKLY PROGRESS
    // =========================================================

    // The module the user is currently on
    private int currentModule = 1;

    // The highest fully completed module
    private int highestCompletedModule = 0;

    // Progress inside the assigned badge modules
    // (e.g. Seedling = modules 1-4), 0.0 to 1.0
    private double assignedModuleProgress = 0.0;

    // All assessment results (diagnostic, module
    // scores, and lesson scores)
    private List<AssessmentEntry> assessmentHistory =
            new ArrayList<>();

    // Minutes spent each day of the week
    // (Monday -> Sunday)
    private List<Double> weeklyMinutes = new ArrayList<>();



    /*
     * One row of the assessment history.
     * Serialized into data/accounts.json by Gson.
     */
    public static class AssessmentEntry {

        private String name;
        private int score;
        private int totalItems;
        private int percentage;

        public AssessmentEntry(
                String name,
                int score,
                int totalItems,
                int percentage) {
            this.name = name;
            this.score = score;
            this.totalItems = totalItems;
            this.percentage = percentage;
        }

        public String getName() {
            return name;
        }

        public int getScore() {
            return score;
        }

        public int getTotalItems() {
            return totalItems;
        }

        public int getPercentage() {
            return percentage;
        }
    }

    public Account(
            String studentID,
            String username,
            String email,
            String password) {

        this.studentID = studentID;
        this.username = username;
        this.email = email;
        this.password = password;
    }

    public String getStudentID() {
        return studentID;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public int getVocabularyScore() {
        return vocabularyScore;
    }

    public int getSentenceScore() {
        return sentenceScore;
    }

    public int getReadingScore() {
        return readingScore;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public List<String> getBadges() {
        // Gson may leave this null for accounts saved
        // before the badges field existed
        if (badges == null) {
            badges = new ArrayList<>();
        }
        return badges;
    }

    public void setVocabularyScore(int vocabularyScore) {
        this.vocabularyScore = vocabularyScore;
    }

    public void setSentenceScore(int sentenceScore) {
        this.sentenceScore = sentenceScore;
    }

    public void setReadingScore(int readingScore) {
        this.readingScore = readingScore;
    }

    public void setTotalScore(int totalScore) {
        this.totalScore = totalScore;
    }

    public void setBadges(List<String> badges) {
        this.badges = badges;
    }

    public String getBadgeImagePath() {
        return badgeImagePath == null
                ? ""
                : badgeImagePath;
    }

    public void setBadgeImagePath(String badgeImagePath) {
        this.badgeImagePath = badgeImagePath;
    }

    public int getCurrentModule() {
        return currentModule;
    }

    public void setCurrentModule(int currentModule) {
        this.currentModule = currentModule;
    }

    public int getHighestCompletedModule() {
        return highestCompletedModule;
    }

    public void setHighestCompletedModule(
            int highestCompletedModule) {
        this.highestCompletedModule =
                highestCompletedModule;
    }

    public double getAssignedModuleProgress() {
        return assignedModuleProgress;
    }

    public void setAssignedModuleProgress(
            double assignedModuleProgress) {
        this.assignedModuleProgress = assignedModuleProgress;
    }

    public List<AssessmentEntry> getAssessmentHistory() {
        // May be null for accounts saved before
        // this field existed
        if (assessmentHistory == null) {
            assessmentHistory = new ArrayList<>();
        }
        return assessmentHistory;
    }

    public void setAssessmentHistory(
            List<AssessmentEntry> assessmentHistory) {
        this.assessmentHistory = assessmentHistory;
    }

    public List<Double> getWeeklyMinutes() {
        // May be null for accounts saved before
        // this field existed
        if (weeklyMinutes == null) {
            weeklyMinutes = new ArrayList<>();
        }
        return weeklyMinutes;
    }

    public List<Integer> getWeakModules() {
        // May be null for accounts saved before
        // this field existed
        if (weakModules == null) {
            weakModules = new ArrayList<>();
        }
        return weakModules;
    }

    public void setWeakModules(List<Integer> weakModules) {
        this.weakModules = weakModules;
    }

    public void setWeeklyMinutes(
            List<Double> weeklyMinutes) {
        this.weeklyMinutes = weeklyMinutes;
    }

    public int getCurrentTier() {
        return currentTier;
    }

    public void setCurrentTier(int currentTier) {
        this.currentTier = currentTier;
    }

    public int getPendingTierPostTest() {
        return pendingTierPostTest;
    }

    public void setPendingTierPostTest(int pendingTierPostTest) {
        this.pendingTierPostTest = pendingTierPostTest;
    }

    public boolean isCurrentTierPostTestPassed() {
        return currentTierPostTestPassed;
    }

    public void setCurrentTierPostTestPassed(
            boolean currentTierPostTestPassed) {
        this.currentTierPostTestPassed =
                currentTierPostTestPassed;
    }
}
