import java.util.ArrayList;
import java.util.List;

record Transaction(String id, double fee, String timestamp) {}

public class TransactionFeeSorter {
    public static void bubbleSortByFee(List<Transaction> transactions) {
        int n = transactions.size();
        int swaps = 0;
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - i - 1; j++) {
                if (transactions.get(j).fee() > transactions.get(j + 1).fee()) {
                    // Swap
                    Transaction temp = transactions.get(j);
                    transactions.set(j, transactions.get(j + 1));
                    transactions.set(j + 1, temp);
                    swapped = true;
                    swaps++;
                }
            }
            if (!swapped) break; // Early termination
        }
        System.out.println("Bubble Sort: " + n + " passes, " + swaps + " swaps");
    }

    public static void insertionSortByFeeAndTimestamp(List<Transaction> transactions) {
        int n = transactions.size();
        for (int i = 1; i < n; i++) {
            Transaction key = transactions.get(i);
            int j = i - 1;
            while (j >= 0 && (transactions.get(j).fee() > key.fee() ||
                    (transactions.get(j).fee() == key.fee() && transactions.get(j).timestamp().compareTo(key.timestamp()) > 0))) {
                transactions.set(j + 1, transactions.get(j));
                j--;
            }
            transactions.set(j + 1, key);
        }
    }

    public static List<Transaction> flagHighFeeOutliers(List<Transaction> transactions) {
        List<Transaction> outliers = new ArrayList<>();
        for (Transaction t : transactions) {
            if (t.fee() > 50) outliers.add(t);
        }
        return outliers;
    }

    public static void main(String[] args) {
        List<Transaction> txns = new ArrayList<>();
        txns.add(new Transaction("id1", 10.5, "10:00"));
        txns.add(new Transaction("id2", 25.0, "09:30"));
        txns.add(new Transaction("id3", 5.0, "10:15"));

        // Bubble Sort (small batch)
        bubbleSortByFee(txns);
        System.out.println("Bubble Sorted: " + txns);

        // Insertion Sort (medium batch, assuming re-sort)
        insertionSortByFeeAndTimestamp(txns);
        System.out.println("Insertion Sorted: " + txns);

        List<Transaction> outliers = flagHighFeeOutliers(txns);
        System.out.println("High-fee outliers: " + (outliers.isEmpty() ? "none" : outliers));
    }
}