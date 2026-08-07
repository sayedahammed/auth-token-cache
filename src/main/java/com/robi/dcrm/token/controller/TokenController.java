package com.robi.dcrm.token.controller;

import com.robi.dcrm.token.service.ClusterTokenService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/tokens")
public class TokenController {

    private static final Logger log = LoggerFactory.getLogger(TokenController.class);
    private final ClusterTokenService clusterTokenService;

    // Standard constructor injection
    public TokenController(ClusterTokenService clusterTokenService) {
        this.clusterTokenService = clusterTokenService;
    }

    /**
     * Endpoint to fetch the current valid third-party access token.
     * Route: GET /api/v1/tokens/thirdparty
     */
    @GetMapping("/thirdparty")
    public ResponseEntity<Map<String, String>> getThirdPartyToken() {
        log.info("REST request received to fetch valid third-party auth token.");
        
        // This triggers your multi-pod, database-backed, Redis-cached strategy
        String validToken = clusterTokenService.getValidToken();

        // Return the token wrapped cleanly in a JSON object structure
        return ResponseEntity.ok(Map.of(
            "status", "success",
            "accessToken", validToken
        ));
    }
}
