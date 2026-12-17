package com.oficina.dos.guri.api.auth;

import java.time.Instant;

public record LoginResponse(String token, Instant expiresAt) {
}
