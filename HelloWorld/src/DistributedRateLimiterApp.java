import java.util.*;

class TokenBucket {
    private int tokens;
    private int maxTokens;
    private long lastRefillTime;
    private long refillIntervalMillis;

    public TokenBucket(int maxTokens, long refillIntervalMillis) {
        this.tokens = maxTokens;
        this.maxTokens = maxTokens;
        this.refillIntervalMillis = refillIntervalMillis;
        this.lastRefillTime = System.currentTimeMillis();
    }

    public synchronized String allowRequest() {
        refillTokens();

        if (tokens > 0) {
            tokens--;
            return "Allowed (" + tokens + " requests remaining)";
        } else {
            long retryAfter = getRetryAfterSeconds();
            return "Denied (0 requests remaining, retry after " + retryAfter + "s)";
        }
    }

    public synchronized String getStatus() {
        refillTokens();
        int used = maxTokens - tokens;
        long resetTime = (lastRefillTime + refillIntervalMillis) / 1000;
        return "{used: " + used + ", limit: " + maxTokens + ", reset: " + resetTime + "}";
    }

    private void refillTokens() {
        long currentTime = System.currentTimeMillis();

        if (currentTime - lastRefillTime >= refillIntervalMillis) {
            tokens = maxTokens;
            lastRefillTime = currentTime;
        }
    }

    private long getRetryAfterSeconds() {
        long currentTime = System.currentTimeMillis();
        long remainingMillis = refillIntervalMillis - (currentTime - lastRefillTime);
        return Math.max(0, remainingMillis / 1000);
    }
}

class RateLimiter {
    private HashMap<String, TokenBucket> clientBuckets;
    private int maxRequests;
    private long refillIntervalMillis;

    public RateLimiter(int maxRequests, long refillIntervalMillis) {
        this.clientBuckets = new HashMap<>();
        this.maxRequests = maxRequests;
        this.refillIntervalMillis = refillIntervalMillis;
    }

    public synchronized String checkRateLimit(String clientId) {
        clientBuckets.putIfAbsent(clientId, new TokenBucket(maxRequests, refillIntervalMillis));
        return clientBuckets.get(clientId).allowRequest();
    }

    public synchronized String getRateLimitStatus(String clientId) {
        if (!clientBuckets.containsKey(clientId)) {
            return "{used: 0, limit: " + maxRequests + ", reset: 0}";
        }
        return clientBuckets.get(clientId).getStatus();
    }
}

public class DistributedRateLimiterApp {

    public static void main(String[] args) {
        RateLimiter rateLimiter = new RateLimiter(5, 60 * 60 * 1000);

        System.out.println("checkRateLimit(clientId=\"abc123\") → " + rateLimiter.checkRateLimit("abc123"));
        System.out.println("checkRateLimit(clientId=\"abc123\") → " + rateLimiter.checkRateLimit("abc123"));
        System.out.println("checkRateLimit(clientId=\"abc123\") → " + rateLimiter.checkRateLimit("abc123"));
        System.out.println("checkRateLimit(clientId=\"abc123\") → " + rateLimiter.checkRateLimit("abc123"));
        System.out.println("checkRateLimit(clientId=\"abc123\") → " + rateLimiter.checkRateLimit("abc123"));
        System.out.println("checkRateLimit(clientId=\"abc123\") → " + rateLimiter.checkRateLimit("abc123"));

        System.out.println("getRateLimitStatus(\"abc123\") → " + rateLimiter.getRateLimitStatus("abc123"));
    }
}