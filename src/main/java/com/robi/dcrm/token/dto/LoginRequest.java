package com.robi.dcrm.token.dto;

public record LoginRequest(String username, String password, int expiresInMins) {}