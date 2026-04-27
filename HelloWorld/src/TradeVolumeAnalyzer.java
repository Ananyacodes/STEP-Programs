record Trade(String id, int volume) {}

public class TradeVolumeAnalyzer {
    public static void mergeSortByVolume(Trade[] trades) {
        if (trades.length < 2) return;
        int mid = trades.length / 2;
        Trade[] left = java.util.Arrays.copyOfRange(trades, 0, mid);
        Trade[] right = java.util.Arrays.copyOfRange(trades, mid, trades.length);

        mergeSortByVolume(left);
        mergeSortByVolume(right);
        merge(left, right, trades);
    }

    private static void merge(Trade[] left, Trade[] right, Trade[] result) {
        int i = 0, j = 0, k = 0;
        while (i < left.length && j < right.length) {
            if (left[i].volume() <= right[j].volume()) {
                result[k++] = left[i++];
            } else {
                result[k++] = right[j++];
            }
        }
        while (i < left.length) result[k++] = left[i++];
        while (j < right.length) result[k++] = right[j++];
    }

    public static void quickSortByVolumeDesc(Trade[] trades, int low, int high) {
        if (low < high) {
            int pi = partition(trades, low, high);
            quickSortByVolumeDesc(trades, low, pi - 1);
            quickSortByVolumeDesc(trades, pi + 1, high);
        }
    }

    private static int partition(Trade[] trades, int low, int high) {
        int pivot = trades[high].volume(); // Simple last-element pivot
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (trades[j].volume() > pivot) { // Descending
                i++;
                Trade temp = trades[i];
                trades[i] = trades[j];
                trades[j] = temp;
            }
        }
        Trade temp = trades[i + 1];
        trades[i + 1] = trades[high];
        trades[high] = temp;
        return i + 1;
    }

    public static Trade[] mergeTwoSorted(Trade[] morning, Trade[] afternoon) {
        Trade[] merged = new Trade[morning.length + afternoon.length];
        System.arraycopy(morning, 0, merged, 0, morning.length);
        System.arraycopy(afternoon, 0, merged, morning.length, afternoon.length);
        mergeSortByVolume(merged); // Assuming ascending merge
        return merged;
    }

    public static int computeTotalVolume(Trade[] trades) {
        int total = 0;
        for (Trade t : trades) total += t.volume();
        return total;
    }

    public static void main(String[] args) {
        Trade[] trades = {
                new Trade("trade3", 500),
                new Trade("trade1", 100),
                new Trade("trade2", 300)
        };

        // Merge Sort ascending
        mergeSortByVolume(trades);
        System.out.println("Merge Sorted: " + java.util.Arrays.toString(trades));

        // Quick Sort descending
        quickSortByVolumeDesc(trades, 0, trades.length - 1);
        System.out.println("Quick Sorted (desc): " + java.util.Arrays.toString(trades));

        // Merge example (assuming sorted inputs)
        Trade[] morning = {new Trade("m1", 100), new Trade("m2", 300)};
        Trade[] afternoon = {new Trade("a1", 500)};
        Trade[] merged = mergeTwoSorted(morning, afternoon);
        System.out.println("Merged: " + java.util.Arrays.toString(merged));
        System.out.println("Total Volume: " + computeTotalVolume(merged));
    }
}