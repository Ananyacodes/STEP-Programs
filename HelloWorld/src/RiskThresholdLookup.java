import java.util.Arrays;

public class RiskThresholdLookup {
    public static int linearSearch(int[] risks, int threshold) {
        int comparisons = 0;
        for (int risk : risks) {
            comparisons++;
            if (risk == threshold) return risk;
        }
        return -1; // Not found
    }

    public static int binaryFloor(int[] sortedRisks, int target) {
        int low = 0, high = sortedRisks.length - 1;
        int result = -1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (sortedRisks[mid] <= target) {
                result = sortedRisks[mid];
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return result;
    }

    public static int binaryCeiling(int[] sortedRisks, int target) {
        int low = 0, high = sortedRisks.length - 1;
        int result = -1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (sortedRisks[mid] >= target) {
                result = sortedRisks[mid];
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }
        return result;
    }

    public static void main(String[] args) {
        int[] risks = {10, 25, 50, 100};
        int threshold = 30;

        // Linear on unsorted (but sample is sorted, for demo)
        System.out.println("Linear threshold=30: " + linearSearch(risks, threshold) + " (comps: " + risks.length + ")");

        // Assume sorted for binary
        Arrays.sort(risks);
        System.out.println("Binary floor(30): " + binaryFloor(risks, threshold));
        System.out.println("Binary ceiling(30): " + binaryCeiling(risks, threshold) + " (comps ~log n)");
    }
}