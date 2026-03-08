import java.util.*;

class UsernameChecker {

    private HashMap<String, Integer> usernameToUserId;
    private HashMap<String, Integer> attemptFrequency;

    public UsernameChecker() {
        usernameToUserId = new HashMap<>();
        attemptFrequency = new HashMap<>();
    }

    public void registerUser(String username, int userId) {
        usernameToUserId.put(username, userId);
    }

    public boolean checkAvailability(String username) {
        attemptFrequency.put(username, attemptFrequency.getOrDefault(username, 0) + 1);
        return !usernameToUserId.containsKey(username);
    }

    public List<String> suggestAlternatives(String username) {
        List<String> suggestions = new ArrayList<>();

        if (!usernameToUserId.containsKey(username)) {
            suggestions.add(username);
            return suggestions;
        }

        int count = 1;
        while (suggestions.size() < 3) {
            String suggestion = username + count;
            if (!usernameToUserId.containsKey(suggestion)) {
                suggestions.add(suggestion);
            }
            count++;
        }

        String modified = username.replace("_", ".");
        if (!usernameToUserId.containsKey(modified)) {
            suggestions.add(modified);
        }

        return suggestions;
    }

    public String getMostAttempted() {
        String mostAttempted = null;
        int max = 0;

        for (Map.Entry<String, Integer> entry : attemptFrequency.entrySet()) {
            if (entry.getValue() > max) {
                max = entry.getValue();
                mostAttempted = entry.getKey();
            }
        }

        return mostAttempted + " (" + max + " attempts)";
    }
}

public class UsernameAvailabilityCheckerApp {

    public static void main(String[] args) {

        UsernameChecker checker = new UsernameChecker();

        checker.registerUser("john_doe", 101);
        checker.registerUser("admin", 102);
        checker.registerUser("user123", 103);

        System.out.println("checkAvailability(\"john_doe\") → " + checker.checkAvailability("john_doe"));
        System.out.println("checkAvailability(\"jane_smith\") → " + checker.checkAvailability("jane_smith"));

        System.out.println("suggestAlternatives(\"john_doe\") → " + checker.suggestAlternatives("john_doe"));

        checker.checkAvailability("admin");
        checker.checkAvailability("admin");
        checker.checkAvailability("admin");
        checker.checkAvailability("john_doe");

        System.out.println("getMostAttempted() → " + checker.getMostAttempted());
    }
}