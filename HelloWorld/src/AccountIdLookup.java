import java.util.Arrays;

public class AccountIdLookup {
    public static int linearSearchFirst(String[] logs, String target) {
        int comparisons = 0;
        for (int i = 0; i < logs.length; i++) {
            comparisons++;
            if (logs[i].equals(target)) return i;
        }
        return -1; // Not found
    }

    public static int linearSearchLast(String[] logs, String target) {
        int comparisons = 0;
        int last = -1;
        for (int i = 0; i < logs.length; i++) {
            comparisons++;
            if (logs[i].equals(target)) last = i;
        }
        return last;
    }

    public static int binarySearch(String[] sortedLogs, String target) {
        int low = 0, high = sortedLogs.length - 1;
        int comparisons = 0;
        while (low <= high) {
            comparisons++;
            int mid = low + (high - low) / 2;
            int cmp = sortedLogs[mid].compareTo(target);
            if (cmp == 0) return mid;
            else if (cmp < 0) low = mid + 1;
            else high = mid - 1;
        }
        return -1;
    }

    public static int countOccurrences(String[] sortedLogs, String target) {
        int first = findFirstOccurrence(sortedLogs, target);
        if (first == -1) return 0;
        int last = findLastOccurrence(sortedLogs, target);
        return last - first + 1;
    }

    private static int findFirstOccurrence(String[] sortedLogs, String target) {
        int low = 0, high = sortedLogs.length - 1, result = -1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (sortedLogs[mid].equals(target)) {
                result = mid;
                high = mid - 1;
            } else if (sortedLogs[mid].compareTo(target) < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return result;
    }

    private static int findLastOccurrence(String[] sortedLogs, String target) {
        int low = 0, high = sortedLogs.length - 1, result = -1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (sortedLogs[mid].equals(target)) {
                result = mid;
                low = mid + 1;
            } else if (sortedLogs[mid].compareTo(target) < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return result;
    }

    public static void main(String[] args) {
        String[] logs = {"accB", "accA", "accB", "accC"};
        Arrays.sort(logs); // For binary search

        System.out.println("Linear first accB: index " + linearSearchFirst(logs, "accB") + " (comparisons: " + logs.length + ")");
        System.out.println("Binary accB: index " + binarySearch(logs, "accB") + " (comparisons ~log n)");
        System.out.println("Occurrences of accB: " + countOccurrences(logs, "accB"));
    }
}