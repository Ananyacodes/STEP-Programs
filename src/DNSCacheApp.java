import java.util.*;

class DNSEntry {
    String domain;
    String ipAddress;
    long timestamp;
    long expiryTime;

    public DNSEntry(String domain, String ipAddress, long ttlSeconds) {
        this.domain = domain;
        this.ipAddress = ipAddress;
        this.timestamp = System.currentTimeMillis();
        this.expiryTime = this.timestamp + (ttlSeconds * 1000);
    }

    public boolean isExpired() {
        return System.currentTimeMillis() > expiryTime;
    }
}

class DNSCache {
    private final int capacity;
    private final LinkedHashMap<String, DNSEntry> cache;
    private int cacheHits;
    private int cacheMisses;
    private long totalLookupTime;

    public DNSCache(int capacity) {
        this.capacity = capacity;
        this.cacheHits = 0;
        this.cacheMisses = 0;
        this.totalLookupTime = 0;

        this.cache = new LinkedHashMap<String, DNSEntry>(capacity, 0.75f, true) {
            protected boolean removeEldestEntry(Map.Entry<String, DNSEntry> eldest) {
                return size() > DNSCache.this.capacity;
            }
        };
    }

    public synchronized String resolve(String domain) {
        long startTime = System.nanoTime();

        removeExpiredEntries();

        if (cache.containsKey(domain)) {
            DNSEntry entry = cache.get(domain);
            if (!entry.isExpired()) {
                cacheHits++;
                totalLookupTime += (System.nanoTime() - startTime);
                return "Cache HIT → " + entry.ipAddress;
            }
        }

        cacheMisses++;
        String ipAddress = queryUpstreamDNS(domain);
        DNSEntry newEntry = new DNSEntry(domain, ipAddress, 300);
        cache.put(domain, newEntry);

        totalLookupTime += (System.nanoTime() - startTime);
        return "Cache MISS → Query upstream → " + ipAddress + " (TTL: 300s)";
    }

    private synchronized void removeExpiredEntries() {
        Iterator<Map.Entry<String, DNSEntry>> iterator = cache.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, DNSEntry> entry = iterator.next();
            if (entry.getValue().isExpired()) {
                iterator.remove();
            }
        }
    }

    private String queryUpstreamDNS(String domain) {
        HashMap<String, String> upstreamDNS = new HashMap<>();
        upstreamDNS.put("google.com", "172.217.14.206");
        upstreamDNS.put("youtube.com", "142.250.183.238");
        upstreamDNS.put("github.com", "140.82.121.3");
        upstreamDNS.put("openai.com", "104.18.33.45");

        return upstreamDNS.getOrDefault(domain, "192.168.1.1");
    }

    public String getCacheStats() {
        int totalRequests = cacheHits + cacheMisses;
        double hitRate = totalRequests == 0 ? 0 : (cacheHits * 100.0) / totalRequests;
        double avgLookupTime = totalRequests == 0 ? 0 : (totalLookupTime / 1_000_000.0) / totalRequests;

        return "Hit Rate: " + String.format("%.2f", hitRate) + "%, Avg Lookup Time: "
                + String.format("%.2f", avgLookupTime) + "ms";
    }
}

public class DNSCacheApp {
    public static void main(String[] args) {
        DNSCache dnsCache = new DNSCache(3);

        System.out.println(dnsCache.resolve("google.com"));
        System.out.println(dnsCache.resolve("google.com"));
        System.out.println(dnsCache.resolve("youtube.com"));
        System.out.println(dnsCache.resolve("github.com"));
        System.out.println(dnsCache.resolve("openai.com"));
        System.out.println(dnsCache.getCacheStats());
    }
}
