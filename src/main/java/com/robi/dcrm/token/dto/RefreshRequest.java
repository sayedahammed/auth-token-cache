package com.robi.dcrm.token.dto;

public record RefreshRequest(String refreshToken, int expiresInMins) {}