record Asset(String id, double returnRate, double volatility) {}

public class PortfolioReturnSorter {
    public static void mergeSortByReturn(Asset[] assets) {
        if (assets.length < 2) return;
        int mid = assets.length / 2;
        Asset[] left = java.util.Arrays.copyOfRange(assets, 0, mid);
        Asset[] right = java.util.Arrays.copyOfRange(assets, mid, assets.length);

        mergeSortByReturn(left);
        mergeSortByReturn(right);
        mergeByReturn(left, right, assets);
    }

    private static void mergeByReturn(Asset[] left, Asset[] right, Asset[] result) {
        int i = 0, j = 0, k = 0;
        while (i < left.length && j < right.length) {
            if (left[i].returnRate() <= right[j].returnRate()) {
                result[k++] = left[i++];
            } else {
                result[k++] = right[j++];
            }
        }
        while (i < left.length) result[k++] = left[i++];
        while (j < right.length) result[k++] = right[j++];
    }

    public static void quickSortByReturnDescAndVolatility(Asset[] assets, int low, int high) {
        if (low < high) {
            int pi = partitionByReturnDescAndVol(assets, low, high);
            quickSortByReturnDescAndVolatility(assets, low, pi - 1);
            quickSortByReturnDescAndVolatility(assets, pi + 1, high);
        }
    }

    private static int partitionByReturnDescAndVol(Asset[] assets, int low, int high) {
        Asset pivot = assets[high]; // Simple pivot
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (assets[j].returnRate() > pivot.returnRate() ||
                    (assets[j].returnRate() == pivot.returnRate() && assets[j].volatility() < pivot.volatility())) {
                i++;
                Asset temp = assets[i];
                assets[i] = assets[j];
                assets[j] = temp;
            }
        }
        Asset temp = assets[i + 1];
        assets[i + 1] = assets[high];
        assets[high] = temp;
        return i + 1;
    }

    public static void main(String[] args) {
        Asset[] assets = {
                new Asset("AAPL", 12.0, 5.0),
                new Asset("TSLA", 8.0, 10.0),
                new Asset("GOOG", 15.0, 3.0)
        };

        // Merge Sort ascending
        mergeSortByReturn(assets);
        System.out.println("Merge Sorted: " + java.util.Arrays.toString(assets));

        // Quick Sort descending + volatility asc
        quickSortByReturnDescAndVolatility(assets, 0, assets.length - 1);
        System.out.println("Quick Sorted (desc): " + java.util.Arrays.toString(assets));
    }
}