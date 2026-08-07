package com.robi.dcrm.token.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "distributed_token_store")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DistributedTokenStore {
    @Id
    private String id = "THIRDPARTY_TOKEN_ROW"; // Hardcoded single row ID

    @Column(name = "access_token", length = 3000)
    private String accessToken;
    @Column(name = "refresh_token", length = 3000)
    private String refreshToken;
    private long createdAtEpochSecond;


    // NEW: The exact absolute epoch second when the token turns completely invalid
    private long expiresAtEpochSecond;

    // NEW: Raw lifetime duration window returned by DummyJSON (e.g., 3600 seconds)
    private int expiresInSeconds;
}
