import java.util.*;

class Transaction {
    int id;
    int amount;
    String merchant;
    String account;
    String time;

    public Transaction(int id, int amount, String merchant, String account, String time) {
        this.id = id;
        this.amount = amount;
        this.merchant = merchant;
        this.account = account;
        this.time = time;
    }

    public int getMinutes() {
        String[] parts = time.split(":");
        return Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
    }

    @Override
    public String toString() {
        return "{id:" + id + ", amount:" + amount + ", merchant:\"" + merchant
                + "\", account:\"" + account + "\", time:\"" + time + "\"}";
    }
}

class FinancialAnalyzer {

    public List<String> findTwoSum(List<Transaction> transactions, int target) {
        HashMap<Integer, Transaction> map = new HashMap<>();
        List<String> result = new ArrayList<>();

        for (Transaction transaction : transactions) {
            int complement = target - transaction.amount;

            if (map.containsKey(complement)) {
                result.add("(" + map.get(complement) + ", " + transaction + ")");
            }

            map.put(transaction.amount, transaction);
        }

        return result;
    }

    public List<String> findTwoSumWithinOneHour(List<Transaction> transactions, int target) {
        HashMap<Integer, List<Transaction>> map = new HashMap<>();
        List<String> result = new ArrayList<>();

        for (Transaction transaction : transactions) {
            int complement = target - transaction.amount;

            if (map.containsKey(complement)) {
                for (Transaction other : map.get(complement)) {
                    if (Math.abs(transaction.getMinutes() - other.getMinutes()) <= 60) {
                        result.add("(" + other + ", " + transaction + ")");
                    }
                }
            }

            map.putIfAbsent(transaction.amount, new ArrayList<>());
            map.get(transaction.amount).add(transaction);
        }

        return result;
    }

    public List<String> detectDuplicates(List<Transaction> transactions) {
        HashMap<String, List<Transaction>> map = new HashMap<>();
        List<String> duplicates = new ArrayList<>();

        for (Transaction transaction : transactions) {
            String key = transaction.amount + "-" + transaction.merchant;

            map.putIfAbsent(key, new ArrayList<>());
            map.get(key).add(transaction);
        }

        for (Map.Entry<String, List<Transaction>> entry : map.entrySet()) {
            List<Transaction> group = entry.getValue();

            if (group.size() > 1) {
                HashSet<String> accounts = new HashSet<>();
                for (Transaction transaction : group) {
                    accounts.add(transaction.account);
                }

                if (accounts.size() > 1) {
                    duplicates.add(group.toString());
                }
            }
        }

        return duplicates;
    }

    public List<List<Transaction>> findKSum(List<Transaction> transactions, int k, int target) {
        List<List<Transaction>> result = new ArrayList<>();
        backtrack(transactions, k, target, 0, new ArrayList<>(), result);
        return result;
    }

    private void backtrack(List<Transaction> transactions, int k, int target, int start,
                           List<Transaction> current, List<List<Transaction>> result) {
        if (k == 0 && target == 0) {
            result.add(new ArrayList<>(current));
            return;
        }

        if (k == 0 || target < 0) {
            return;
        }

        for (int i = start; i < transactions.size(); i++) {
            current.add(transactions.get(i));
            backtrack(transactions, k - 1, target - transactions.get(i).amount, i + 1, current, result);
            current.remove(current.size() - 1);
        }
    }
}

public class FinancialTransactionsApp {

    public static void main(String[] args) {
        List<Transaction> transactions = new ArrayList<>();
        transactions.add(new Transaction(1, 500, "Store A", "acc1", "10:00"));
        transactions.add(new Transaction(2, 300, "Store B", "acc2", "10:15"));
        transactions.add(new Transaction(3, 200, "Store C", "acc3", "10:30"));
        transactions.add(new Transaction(4, 500, "Store A", "acc4", "10:45"));
        transactions.add(new Transaction(5, 700, "Store D", "acc5", "11:00"));

        FinancialAnalyzer analyzer = new FinancialAnalyzer();

        System.out.println("findTwoSum(target=500) → " + analyzer.findTwoSum(transactions, 500));
        System.out.println("findTwoSumWithinOneHour(target=1000) → "
                + analyzer.findTwoSumWithinOneHour(transactions, 1000));
        System.out.println("detectDuplicates() → " + analyzer.detectDuplicates(transactions));
        System.out.println("findKSum(k=3, target=1000) → " + analyzer.findKSum(transactions, 3, 1000));
    }
}