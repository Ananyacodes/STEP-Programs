import java.util.*;

class TrieNode {
    HashMap<Character, TrieNode> children;
    boolean isEndOfQuery;

    public TrieNode() {
        children = new HashMap<>();
        isEndOfQuery = false;
    }
}

class AutocompleteSystem {
    private TrieNode root;
    private HashMap<String, Integer> queryFrequency;

    public AutocompleteSystem() {
        root = new TrieNode();
        queryFrequency = new HashMap<>();
    }

    public void addQuery(String query) {
        queryFrequency.put(query, queryFrequency.getOrDefault(query, 0) + 1);

        TrieNode current = root;
        for (char ch : query.toCharArray()) {
            current.children.putIfAbsent(ch, new TrieNode());
            current = current.children.get(ch);
        }
        current.isEndOfQuery = true;
    }

    public void updateFrequency(String query) {
        addQuery(query);
        System.out.println(query + " → Frequency: " + queryFrequency.get(query));
    }

    public List<String> search(String prefix) {
        TrieNode current = root;

        for (char ch : prefix.toCharArray()) {
            if (!current.children.containsKey(ch)) {
                return new ArrayList<>();
            }
            current = current.children.get(ch);
        }

        List<String> matchedQueries = new ArrayList<>();
        collectQueries(current, new StringBuilder(prefix), matchedQueries);

        matchedQueries.sort((a, b) -> queryFrequency.get(b) - queryFrequency.get(a));

        if (matchedQueries.size() > 10) {
            return matchedQueries.subList(0, 10);
        }

        return matchedQueries;
    }

    private void collectQueries(TrieNode node, StringBuilder currentQuery, List<String> results) {
        if (node.isEndOfQuery) {
            results.add(currentQuery.toString());
        }

        for (Map.Entry<Character, TrieNode> entry : node.children.entrySet()) {
            currentQuery.append(entry.getKey());
            collectQueries(entry.getValue(), currentQuery, results);
            currentQuery.deleteCharAt(currentQuery.length() - 1);
        }
    }

    public String suggestCorrection(String input) {
        String bestMatch = null;
        int bestDistance = Integer.MAX_VALUE;

        for (String query : queryFrequency.keySet()) {
            int distance = levenshteinDistance(input, query);
            if (distance < bestDistance) {
                bestDistance = distance;
                bestMatch = query;
            }
        }

        return bestMatch;
    }

    private int levenshteinDistance(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];

        for (int i = 0; i <= a.length(); i++) {
            dp[i][0] = i;
        }
        for (int j = 0; j <= b.length(); j++) {
            dp[0][j] = j;
        }

        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                if (a.charAt(i - 1) == b.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    dp[i][j] = 1 + Math.min(dp[i - 1][j - 1],
                            Math.min(dp[i - 1][j], dp[i][j - 1]));
                }
            }
        }

        return dp[a.length()][b.length()];
    }
}

public class AutocompleteSystemApp {

    public static void main(String[] args) {
        AutocompleteSystem system = new AutocompleteSystem();

        system.addQuery("java tutorial");
        system.addQuery("javascript");
        system.addQuery("java download");
        system.addQuery("java tutorial");
        system.addQuery("java 21 features");
        system.addQuery("java 21 features");
        system.addQuery("java 21 features");
        system.addQuery("java stream api");

        List<String> suggestions = system.search("jav");
        System.out.println("search(\"jav\") →");
        for (int i = 0; i < suggestions.size(); i++) {
            String query = suggestions.get(i);
            System.out.println((i + 1) + ". \"" + query + "\"");
        }

        system.updateFrequency("java 21 features");
        System.out.println("Correction for \"jvaa tutorial\" → " + system.suggestCorrection("jvaa tutorial"));
    }
}