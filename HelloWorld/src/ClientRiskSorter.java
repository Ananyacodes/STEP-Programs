record Client(String id, int riskScore, double accountBalance) {}

public class ClientRiskSorter {
    public static void bubbleSortByRiskAsc(Client[] clients) {
        int n = clients.length;
        int swaps = 0;
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (clients[j].riskScore() > clients[j + 1].riskScore()) {
                    Client temp = clients[j];
                    clients[j] = clients[j + 1];
                    clients[j + 1] = temp;
                    swaps++;
                }
            }
        }
        System.out.println("Bubble Sort Swaps: " + swaps);
    }

    public static void insertionSortByRiskDescAndBalance(Client[] clients) {
        int n = clients.length;
        for (int i = 1; i < n; i++) {
            Client key = clients[i];
            int j = i - 1;
            while (j >= 0 && (clients[j].riskScore() < key.riskScore() ||
                    (clients[j].riskScore() == key.riskScore() && clients[j].accountBalance() > key.accountBalance()))) {
                clients[j + 1] = clients[j];
                j--;
            }
            clients[j + 1] = key;
        }
    }

    public static Client[] getTopHighRisk(Client[] clients, int topN) {
        Client[] top = new Client[Math.min(topN, clients.length)];
        System.arraycopy(clients, 0, top, 0, top.length);
        return top;
    }

    public static void main(String[] args) {
        Client[] clients = {
                new Client("clientC", 80, 10000),
                new Client("clientA", 20, 5000),
                new Client("clientB", 50, 7500)
        };

        // Bubble Sort ascending
        bubbleSortByRiskAsc(clients);
        System.out.println("Bubble Sorted (asc): " + java.util.Arrays.toString(clients));

        // Insertion Sort descending
        insertionSortByRiskDescAndBalance(clients);
        System.out.println("Insertion Sorted (desc): " + java.util.Arrays.toString(clients));

        Client[] top = getTopHighRisk(clients, 3);
        System.out.println("Top 3 risks: " + java.util.Arrays.toString(top));
    }
}