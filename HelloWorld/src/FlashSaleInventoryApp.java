import java.util.*;

class InventoryManager {

    private HashMap<String, Integer> stockMap;
    private HashMap<String, LinkedHashMap<Integer, Integer>> waitingListMap;

    public InventoryManager() {
        stockMap = new HashMap<>();
        waitingListMap = new HashMap<>();
    }

    public void addProduct(String productId, int stockCount) {
        stockMap.put(productId, stockCount);
        waitingListMap.put(productId, new LinkedHashMap<>());
    }

    public String checkStock(String productId) {
        int stock = stockMap.getOrDefault(productId, 0);
        return productId + " → " + stock + " units available";
    }

    public synchronized String purchaseItem(String productId, int userId) {
        int stock = stockMap.getOrDefault(productId, 0);

        if (stock > 0) {
            stockMap.put(productId, stock - 1);
            return "Success, " + (stock - 1) + " units remaining";
        } else {
            LinkedHashMap<Integer, Integer> waitingList = waitingListMap.get(productId);

            if (waitingList == null) {
                waitingList = new LinkedHashMap<>();
                waitingListMap.put(productId, waitingList);
            }

            int position = waitingList.size() + 1;
            waitingList.put(userId, position);

            return "Added to waiting list, position #" + position;
        }
    }

    public void restockItem(String productId, int quantity) {
        int currentStock = stockMap.getOrDefault(productId, 0);
        stockMap.put(productId, currentStock + quantity);
    }

    public void showWaitingList(String productId) {
        LinkedHashMap<Integer, Integer> waitingList = waitingListMap.get(productId);

        if (waitingList == null || waitingList.isEmpty()) {
            System.out.println("Waiting list is empty for " + productId);
            return;
        }

        System.out.println("Waiting list for " + productId + ":");
        for (Map.Entry<Integer, Integer> entry : waitingList.entrySet()) {
            System.out.println("UserId: " + entry.getKey() + ", Position: " + entry.getValue());
        }
    }
}

public class FlashSaleInventoryApp {

    public static void main(String[] args) {

        InventoryManager manager = new InventoryManager();

        manager.addProduct("IPHONE15_256GB", 100);

        System.out.println(manager.checkStock("IPHONE15_256GB"));
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 12345));
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 67890));

        for (int i = 1; i <= 98; i++) {
            manager.purchaseItem("IPHONE15_256GB", 20000 + i);
        }

        System.out.println(manager.purchaseItem("IPHONE15_256GB", 99999));
        manager.showWaitingList("IPHONE15_256GB");
    }
}