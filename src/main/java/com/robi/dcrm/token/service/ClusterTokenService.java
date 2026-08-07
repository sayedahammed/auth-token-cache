package com.robi.dcrm.token.service;

import com.robi.dcrm.token.entity.DistributedTokenStore;
import com.robi.dcrm.token.model.CachedTokenInfo;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class ClusterTokenService {

    private final Logger log = LoggerFactory.getLogger(ClusterTokenService.class);

    private static final String REDIS_KEY = "thirdparty:auth:payload";
    private static final String ROW_ID = "THIRDPARTY_TOKEN_ROW";

    private final RedisTemplate<String, Object> redisTemplate;
    private final TokenTransactionService tokenTransactionService; // Injected proxy

    public String getValidToken() {
        try {
            CachedTokenInfo redisToken = (CachedTokenInfo) redisTemplate.opsForValue().get(REDIS_KEY);
            if (redisToken != null) {
                if (redisToken.requiresRefresh() || redisToken.requiresBrandNewToken()) {
                    log.info("TOKEN requiresRefresh requiresBrandNewToken");
                    return fetchViaDatabaseTransaction();
                }
                log.info("TOKEN FORM CACHE");
                return redisToken.getAccessToken();
            }
        } catch (Exception e) {
            // Redis down path
            log.warn("REDIS DOWN");
            log.error("REDIS FAILED: {}", e.getMessage(), e.getCause());
        }

        log.info("TOKEN FORM DB");
        return fetchViaDatabaseTransaction();
    }

    private String fetchViaDatabaseTransaction() {
        // This call passes through the Spring proxy bean smoothly!
        DistributedTokenStore dbStore = tokenTransactionService.getOrUpdateTokenClusterSafe(ROW_ID);
        syncRedisWithDbAsync(dbStore);
        return dbStore.getAccessToken();
    }

    private void syncRedisWithDbAsync(DistributedTokenStore dbStore) {
        try {
            CachedTokenInfo redisPayload = new CachedTokenInfo(dbStore.getAccessToken(), dbStore.getRefreshToken(), dbStore.getCreatedAtEpochSecond());
            redisTemplate.opsForValue().set(REDIS_KEY, redisPayload, Duration.ofHours(1));

            CachedTokenInfo redisToken = (CachedTokenInfo) redisTemplate.opsForValue().get(REDIS_KEY);
            log.info("REDIS VALUE: {}", redisToken.toString());
        } catch (Exception e) {
            log.error("syncRedisWithDbAsync {}", e.getMessage(), e.getCause());
        }
    }
}
