package com.webapp.bankingportal.type;



import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CacheKeyType {

    IDEMPOTENCY(
            "IDPT:%s:%s:%s",
            Duration.ofDays(1).toSeconds(),
            CacheValueType.JSON);

    private final String prefix;
    private final long ttlSeconds;
    private final CacheValueType cacheValueType;

    public String generateKey(String... arguments) {
        try {
            return String.format(prefix, (Object[]) arguments);
        } catch (Exception e) {
            throw new IllegalArgumentException(
                    "Invalid cache key arguments", e);
        }
    }
}