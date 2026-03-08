import java.util.*;

class PlagiarismDetector {

    private HashMap<String, Set<String>> nGramIndex;
    private HashMap<String, List<String>> documentNGrams;
    private int n;

    public PlagiarismDetector(int n) {
        this.n = n;
        this.nGramIndex = new HashMap<>();
        this.documentNGrams = new HashMap<>();
    }

    public void addDocument(String documentId, String text) {
        List<String> nGrams = generateNGrams(text);
        documentNGrams.put(documentId, nGrams);

        for (String nGram : nGrams) {
            nGramIndex.putIfAbsent(nGram, new HashSet<>());
            nGramIndex.get(nGram).add(documentId);
        }
    }

    public void analyzeDocument(String documentId) {
        List<String> nGrams = documentNGrams.get(documentId);

        if (nGrams == null) {
            System.out.println("Document not found: " + documentId);
            return;
        }

        HashMap<String, Integer> matchCounts = new HashMap<>();

        for (String nGram : nGrams) {
            Set<String> matchingDocuments = nGramIndex.getOrDefault(nGram, new HashSet<>());

            for (String otherDocumentId : matchingDocuments) {
                if (!otherDocumentId.equals(documentId)) {
                    matchCounts.put(otherDocumentId, matchCounts.getOrDefault(otherDocumentId, 0) + 1);
                }
            }
        }

        System.out.println("Analyzing " + documentId);
        System.out.println("Extracted " + nGrams.size() + " n-grams");

        String mostSimilarDocument = null;
        int maxMatches = 0;

        for (Map.Entry<String, Integer> entry : matchCounts.entrySet()) {
            String otherDocumentId = entry.getKey();
            int matches = entry.getValue();
            double similarity = (matches * 100.0) / nGrams.size();

            System.out.println("Found " + matches + " matching n-grams with \"" + otherDocumentId + "\"");
            System.out.println("Similarity: " + String.format("%.1f", similarity) + "%");

            if (matches > maxMatches) {
                maxMatches = matches;
                mostSimilarDocument = otherDocumentId;
            }
        }

        if (mostSimilarDocument != null) {
            double maxSimilarity = (maxMatches * 100.0) / nGrams.size();
            System.out.println("Most similar document: " + mostSimilarDocument + " (" 
                    + String.format("%.1f", maxSimilarity) + "% similarity)");
        } else {
            System.out.println("No matching documents found.");
        }
    }

    private List<String> generateNGrams(String text) {
        List<String> nGrams = new ArrayList<>();
        String[] words = text.toLowerCase().split("\\s+");

        for (int i = 0; i <= words.length - n; i++) {
            StringBuilder nGram = new StringBuilder();

            for (int j = 0; j < n; j++) {
                if (j > 0) {
                    nGram.append(" ");
                }
                nGram.append(words[i + j]);
            }

            nGrams.add(nGram.toString());
        }

        return nGrams;
    }
}

public class PlagiarismDetectionApp {

    public static void main(String[] args) {
        PlagiarismDetector detector = new PlagiarismDetector(5);

        detector.addDocument("essay_089.txt",
                "artificial intelligence is transforming the world in many different ways today");
        detector.addDocument("essay_092.txt",
                "artificial intelligence is transforming the world in many different ways today");
        detector.addDocument("essay_123.txt",
                "artificial intelligence is transforming the world in many exciting ways for students");

        detector.analyzeDocument("essay_123.txt");
    }
}