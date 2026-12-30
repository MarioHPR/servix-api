package com.oficina.dos.guri.api.infra;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
public class KeepAliveController {

    @GetMapping("/ping")
    public Map<String, Object> ping() {
        return Map.of(
                "status", "awake",
                "timestamp", Instant.now().toString()
        );
    }
}
