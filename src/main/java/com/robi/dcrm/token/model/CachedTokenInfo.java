package com.robi.dcrm.token.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.time.Instant;

@ToString
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CachedTokenInfo implements Serializable {
    private String accessToken;
    private String refreshToken;
    protected long createdAtEpochSecond;

    private long getTokenAgeInMinutes() {
        return (Instant.now().getEpochSecond() - createdAtEpochSecond) / 60;
    }

    public boolean requiresBrandNewToken() {
        return getTokenAgeInMinutes() >= 55;
    }

    public boolean requiresRefresh() {
        return getTokenAgeInMinutes() >= 50;
    }

}
