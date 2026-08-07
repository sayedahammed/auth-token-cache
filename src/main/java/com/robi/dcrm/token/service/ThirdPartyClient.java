package com.robi.dcrm.token.service;

import com.robi.dcrm.token.dto.LoginRequest;
import com.robi.dcrm.token.dto.RefreshRequest;
import com.robi.dcrm.token.dto.TokenResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.http.HttpStatusCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class ThirdPartyClient {

    private final Logger log = LoggerFactory.getLogger(ThirdPartyClient.class);
    private final RestClient restClient;

    // Autowire the specialized bean configuration
    public ThirdPartyClient(RestClient dummyJsonRestClient) {
        this.restClient = dummyJsonRestClient;
    }

    /**
     * Executes initial authentication against: POST https://dummyjson.com/auth/login
     */
    public TokenResponse fetchNewToken() {
        log.info("Dispatching RestClient execution for initial provider login.");
        
        LoginRequest loginPayload = new LoginRequest("emilys", "emilyspass", 60);

        TokenResponse tokenResponse = restClient.post()
                .uri("/login")
                .body(loginPayload) // Jackson converts payload automatically into JSON
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    log.error("Provider login rejected with code: {}", response.getStatusCode());
                    throw new RuntimeException("Failed initial authentication with DummyJSON");
                })
                .body(TokenResponse.class); // Translates structure straight to response target 

        log.info("TOKEN: {}", tokenResponse);

        return tokenResponse;
    }

    /**
     * Executes a token lifecycle extension via: POST https://dummyjson.com/auth/refresh
     */
    public TokenResponse refreshTheToken(String oldRefreshToken) {
        log.info("Dispatching RestClient execution for token rotation strategy.");
        
        RefreshRequest refreshPayload = new RefreshRequest(oldRefreshToken, 60);

        TokenResponse tokenResponse = restClient.post()
                .uri("/refresh")
                .body(refreshPayload)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    log.error("Provider token refresh rejected with code: {}", response.getStatusCode());
                    throw new RuntimeException("Refresh token has expired or is invalid at provider scope");
                })
                .body(TokenResponse.class);

        log.info("REFRESH TOKEN: {}", tokenResponse);

        return tokenResponse;
    }
}
