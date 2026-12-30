package com.oficina.dos.guri.api.infra;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class KeepAliveService {

    private static final Logger LOGGER = LoggerFactory.getLogger(KeepAliveService.class);

    private final RestClient restClient;
    private final String keepAliveUrl;

    public KeepAliveService(
            @Value("${app.keep-alive.url:}") String keepAliveUrl,
            @Value("${server.port:8080}") int serverPort
    ) {
        this.keepAliveUrl = keepAliveUrl == null || keepAliveUrl.isBlank()
                ? "http://localhost:" + serverPort + "/ping"
                : keepAliveUrl;
        this.restClient = RestClient.builder().build();
    }

    @Scheduled(fixedDelay = 540_000, initialDelay = 540_000)
    public void keepAlive() {
        try {
            restClient.get()
                    .uri(keepAliveUrl)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException exception) {
            LOGGER.warn("Não foi possível executar o keep-alive em {}.", keepAliveUrl);
        }
    }
}
