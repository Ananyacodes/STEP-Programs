import java.util.*;

class VideoData {
    String videoId;
    String content;

    public VideoData(String videoId, String content) {
        this.videoId = videoId;
        this.content = content;
    }

    @Override
    public String toString() {
        return "VideoData{videoId='" + videoId + "'}";
    }
}

class LRUCache<K, V> extends LinkedHashMap<K, V> {
    private int capacity;

    public LRUCache(int capacity) {
        super(capacity, 0.75f, true);
        this.capacity = capacity;
    }

    @Override
    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return size() > capacity;
    }
}

class MultiLevelCache {
    private LRUCache<String, VideoData> l1Cache;
    private LRUCache<String, VideoData> l2Cache;
    private HashMap<String, VideoData> l3Database;
    private HashMap<String, Integer> accessCount;

    private int l1Hits;
    private int l2Hits;
    private int l3Hits;

    public MultiLevelCache(int l1Capacity, int l2Capacity) {
        l1Cache = new LRUCache<>(l1Capacity);
        l2Cache = new LRUCache<>(l2Capacity);
        l3Database = new HashMap<>();
        accessCount = new HashMap<>();
        l1Hits = 0;
        l2Hits = 0;
        l3Hits = 0;
    }

    public void addVideoToDatabase(String videoId, String content) {
        l3Database.put(videoId, new VideoData(videoId, content));
    }

    public String getVideo(String videoId) {
        if (l1Cache.containsKey(videoId)) {
            l1Hits++;
            accessCount.put(videoId, accessCount.getOrDefault(videoId, 0) + 1);
            return "L1 Cache HIT (0.5ms) → " + l1Cache.get(videoId);
        }

        if (l2Cache.containsKey(videoId)) {
            l2Hits++;
            accessCount.put(videoId, accessCount.getOrDefault(videoId, 0) + 1);

            VideoData video = l2Cache.get(videoId);
            l1Cache.put(videoId, video);

            return "L1 Cache MISS → L2 Cache HIT (5ms) → Promoted to L1 → Total: 5.5ms";
        }

        if (l3Database.containsKey(videoId)) {
            l3Hits++;
            accessCount.put(videoId, accessCount.getOrDefault(videoId, 0) + 1);

            VideoData video = l3Database.get(videoId);
            l2Cache.put(videoId, video);

            if (accessCount.get(videoId) > 1) {
                l1Cache.put(videoId, video);
            }

            return "L1 Cache MISS → L2 Cache MISS → L3 Database HIT (150ms) → Added to L2";
        }

        return "Video not found";
    }

    public void invalidateVideo(String videoId) {
        l1Cache.remove(videoId);
        l2Cache.remove(videoId);
        l3Database.remove(videoId);
        accessCount.remove(videoId);
    }

    public String getStatistics() {
        int totalHits = l1Hits + l2Hits + l3Hits;
        if (totalHits == 0) {
            return "No cache activity yet";
        }

        double l1Rate = (l1Hits * 100.0) / totalHits;
        double l2Rate = (l2Hits * 100.0) / totalHits;
        double l3Rate = (l3Hits * 100.0) / totalHits;

        return "L1: Hit Rate " + String.format("%.1f", l1Rate) + "%, Avg Time: 0.5ms\n"
                + "L2: Hit Rate " + String.format("%.1f", l2Rate) + "%, Avg Time: 5ms\n"
                + "L3: Hit Rate " + String.format("%.1f", l3Rate) + "%, Avg Time: 150ms\n"
                + "Overall: Hit Rate 100%, Avg Time: calculated from accesses";
    }
}

public class MultiLevelCacheApp {

    public static void main(String[] args) {
        MultiLevelCache cache = new MultiLevelCache(3, 5);

        cache.addVideoToDatabase("video_123", "Video Content A");
        cache.addVideoToDatabase("video_999", "Video Content B");
        cache.addVideoToDatabase("video_456", "Video Content C");

        System.out.println("getVideo(\"video_123\") → " + cache.getVideo("video_123"));
        System.out.println("getVideo(\"video_123\") → " + cache.getVideo("video_123"));
        System.out.println("getVideo(\"video_999\") → " + cache.getVideo("video_999"));
        System.out.println("getVideo(\"video_123\") → " + cache.getVideo("video_123"));
        System.out.println("getStatistics() →\n" + cache.getStatistics());
    }
}