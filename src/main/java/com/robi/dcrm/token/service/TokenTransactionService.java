package com.robi.dcrm.token.service;

import com.robi.dcrm.token.dto.TokenResponse;
import com.robi.dcrm.token.entity.DistributedTokenStore;
import com.robi.dcrm.token.repository.TokenStoreRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

@Slf4j
@Service
public class TokenTransactionService {

    private final TokenStoreRepository dbRepository;
    private final ThirdPartyClient thirdPartyClient;

    public TokenTransactionService(TokenStoreRepository dbRepository, ThirdPartyClient thirdPartyClient) {
        this.dbRepository = dbRepository;
        this.thirdPartyClient = thirdPartyClient;
    }

    @Transactional
    public DistributedTokenStore getOrUpdateTokenClusterSafe(String rowId) {
        // 1. Lock the database row across the whole cluster
        DistributedTokenStore dbStore = dbRepository.findByIdForUpdate(rowId)
                .orElseGet(() -> dbRepository.saveAndFlush(new DistributedTokenStore()));

        long ageInMinutes = (Instant.now().getEpochSecond() - dbStore.getCreatedAtEpochSecond()) / 60;

        // Double-Check Lock Pattern inside the active transaction
        if (dbStore.getAccessToken() != null && ageInMinutes < 50) {
            log.info("Another pod already fixed it");
            return dbStore; // Another pod already fixed it
        }

        // Scenario A: Missing or critically old (>= 55 mins)
        if (dbStore.getAccessToken() == null || ageInMinutes >= 55) {
            TokenResponse res = thirdPartyClient.fetchNewToken();
            log.info("NEW TOKEN: {}", res.toString());
            return updateDbStore(dbStore, res);
        }

        // Scenario B: Warning state (>= 50m and < 55m)
        try {
            TokenResponse res = thirdPartyClient.refreshTheToken(dbStore.getRefreshToken());
            return updateDbStore(dbStore, res);
        } catch (Exception ex) {
            TokenResponse res = thirdPartyClient.fetchNewToken();
            log.info("NEW TOKEN: {}", res.toString());
            return updateDbStore(dbStore, res);
        }
    }


    private DistributedTokenStore updateDbStore(DistributedTokenStore dbStore, TokenResponse res) {
        long currentEpoch = Instant.now().getEpochSecond();

        // Assuming DummyJSON provides 60 minutes or a custom expiration time config
        int tokenLifetimeSeconds = 60 * 60; // 3600 seconds (1 hour)

        dbStore.setAccessToken(res.accessToken());
        dbStore.setRefreshToken(res.refreshToken());
        dbStore.setCreatedAtEpochSecond(currentEpoch);

        // Calculate and populate the exact expiration marker
        dbStore.setExpiresInSeconds(tokenLifetimeSeconds);
        dbStore.setExpiresAtEpochSecond(currentEpoch + tokenLifetimeSeconds);

        return dbRepository.saveAndFlush(dbStore);
    }
}
