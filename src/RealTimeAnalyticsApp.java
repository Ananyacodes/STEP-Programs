import java.util.*;

class PageViewEvent {
    String url;
    String userId;
    String source;

    public PageViewEvent(String url, String userId, String source) {
        this.url = url;
        this.userId = userId;
        this.source = source;
    }
}

class AnalyticsDashboard {

    private HashMap<String, Integer> pageVisitCount;
    private HashMap<String, Set<String>> uniqueVisitorsPerPage;
    private HashMap<String, Integer> trafficSourceCount;

    public AnalyticsDashboard() {
        pageVisitCount = new HashMap<>();
        uniqueVisitorsPerPage = new HashMap<>();
        trafficSourceCount = new HashMap<>();
    }

    public void processEvent(PageViewEvent event) {
        pageVisitCount.put(event.url, pageVisitCount.getOrDefault(event.url, 0) + 1);

        uniqueVisitorsPerPage.putIfAbsent(event.url, new HashSet<>());
        uniqueVisitorsPerPage.get(event.url).add(event.userId);

        trafficSourceCount.put(event.source, trafficSourceCount.getOrDefault(event.source, 0) + 1);
    }

    public void getDashboard() {
        System.out.println("Top Pages:");

        List<Map.Entry<String, Integer>> pages = new ArrayList<>(pageVisitCount.entrySet());
        pages.sort((a, b) -> b.getValue() - a.getValue());

        int limit = Math.min(10, pages.size());
        for (int i = 0; i < limit; i++) {
            String url = pages.get(i).getKey();
            int visits = pages.get(i).getValue();
            int uniqueVisitors = uniqueVisitorsPerPage.get(url).size();

            System.out.println((i + 1) + ". " + url + " - " + visits + " views (" + uniqueVisitors + " unique)");
        }

        System.out.println("Traffic Sources:");

        int totalSources = 0;
        for (int count : trafficSourceCount.values()) {
            totalSources += count;
        }

        for (Map.Entry<String, Integer> entry : trafficSourceCount.entrySet()) {
            double percentage = totalSources == 0 ? 0 : (entry.getValue() * 100.0) / totalSources;
            System.out.println(entry.getKey() + ": " + String.format("%.1f", percentage) + "%");
        }
    }
}

public class RealTimeAnalyticsApp {

    public static void main(String[] args) {
        AnalyticsDashboard dashboard = new AnalyticsDashboard();

        dashboard.processEvent(new PageViewEvent("/article/breaking-news", "user_123", "google"));
        dashboard.processEvent(new PageViewEvent("/article/breaking-news", "user_456", "facebook"));
        dashboard.processEvent(new PageViewEvent("/sports/championship", "user_789", "direct"));
        dashboard.processEvent(new PageViewEvent("/article/breaking-news", "user_123", "google"));
        dashboard.processEvent(new PageViewEvent("/sports/championship", "user_222", "google"));
        dashboard.processEvent(new PageViewEvent("/tech/ai-update", "user_333", "direct"));

        dashboard.getDashboard();
    }
}