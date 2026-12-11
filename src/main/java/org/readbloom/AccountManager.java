package main.java.org.readbloom;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class AccountManager {

    private static final String FILE_PATH =
            "data/accounts.json";

    private static final Gson gson =
            new Gson();

    public static ArrayList<Account> loadAccounts() {

        try {

            FileReader reader =
                    new FileReader(FILE_PATH);

            Type type =
                    new TypeToken<ArrayList<Account>>() {}.getType();

            ArrayList<Account> accounts =
                    gson.fromJson(reader, type);

            reader.close();

            return accounts == null
                    ? new ArrayList<>()
                    : accounts;

        } catch (Exception e) {

            return new ArrayList<>();
        }
    }

    public static void saveAccounts(
            ArrayList<Account> accounts) {

        try {

            FileWriter writer =
                    new FileWriter(FILE_PATH);

            gson.toJson(accounts, writer);

            writer.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Saves the module progress, assessment history
     * (module + lesson + diagnostic scores), current
     * module, assigned-module progress, and weekly
     * minutes of the account into the JSON file.
     *
     * Returns true if the account was found and saved.
     */
    public static boolean saveUserProgress(
            String studentID,
            String username,
            int currentModule,
            int highestCompletedModule,
            double assignedModuleProgress,
            List<Account.AssessmentEntry> assessmentHistory,
            List<Double> weeklyMinutes,
            List<Integer> weakModules,
            int currentTier,
            int pendingTierPostTest,
            boolean currentTierPostTestPassed)
    {

        ArrayList<Account> accounts =
                loadAccounts();

        for (Account account : accounts) {

            boolean matchesID =
                    account.getStudentID() != null
                            && account.getStudentID()
                            .equals(studentID);

            boolean matchesUsername =
                    account.getUsername() != null
                            && account.getUsername()
                            .equalsIgnoreCase(username);

            if (matchesID && matchesUsername) {

                account.setCurrentModule(currentModule);
                account.setHighestCompletedModule(
                        highestCompletedModule
                );
                account.setAssignedModuleProgress(
                        assignedModuleProgress
                );
                account.setAssessmentHistory(
                        assessmentHistory
                );
                account.setWeeklyMinutes(weeklyMinutes);
                account.setWeakModules(weakModules);
                account.setCurrentTier(currentTier);
                account.setPendingTierPostTest(pendingTierPostTest);
                account.setCurrentTierPostTestPassed(currentTierPostTestPassed);

                saveAccounts(accounts);
                return true;
            }
        }

        return false;
    }

    /**
     * Finds an account by studentID AND username.
     * Returns null if no matching account exists.
     */
    public static Account findAccount(
            String studentID,
            String username) {

        if (studentID == null || username == null) {
            return null;
        }

        ArrayList<Account> accounts =
                loadAccounts();

        for (Account account : accounts) {

            boolean matchesID =
                    account.getStudentID() != null
                            && account.getStudentID()
                            .equals(studentID);

            boolean matchesUsername =
                    account.getUsername() != null
                            && account.getUsername()
                            .equalsIgnoreCase(username);

            if (matchesID && matchesUsername) {
                return account;
            }
        }

        return null;
    }

    /**
     * Saves the diagnostic test results and badges
     * of the account with the given studentID/username
     * into the accounts JSON file.
     *
     * Returns true if the account was found and saved.
     */
    public static boolean saveDiagnosticResult(
            String studentID,
            String username,
            int vocabularyScore,
            int sentenceScore,
            int readingScore,
            List<String> badges,
            String badgeImagePath) {

        ArrayList<Account> accounts =
                loadAccounts();

        for (Account account : accounts) {

            boolean matchesID =
                    account.getStudentID()
                            .equals(studentID);

            boolean matchesUsername =
                    account.getUsername()
                            .equalsIgnoreCase(username);

            // Both must match so the result is saved to
            // the correct account even if an old duplicate
            // studentID exists in the JSON file
            if (matchesID && matchesUsername) {

                int totalScore =
                        vocabularyScore
                                + sentenceScore
                                + readingScore;

                account.setVocabularyScore(vocabularyScore);
                account.setSentenceScore(sentenceScore);
                account.setReadingScore(readingScore);
                account.setTotalScore(totalScore);
                account.setBadges(badges);
                account.setBadgeImagePath(badgeImagePath);

                saveAccounts(accounts);
                return true;
            }
        }

        return false;
    }
}
