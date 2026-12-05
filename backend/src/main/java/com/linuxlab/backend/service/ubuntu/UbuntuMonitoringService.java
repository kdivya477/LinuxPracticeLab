
package com.linuxlab.backend.service.ubuntu;

import com.linuxlab.backend.dto.UbuntuMetricsResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class UbuntuMonitoringService {

    private final RestClient restClient;
    private final String agentToken;

    public UbuntuMonitoringService(
            @Value("${ubuntu.agent.base-url}") String baseUrl,
            @Value("${ubuntu.agent.token}") String agentToken) {

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();

        this.agentToken = agentToken;
    }

    public UbuntuMetricsResponse getMetrics() {

        return restClient.get()
                .uri("/api/metrics")
                .header("X-Agent-Token", agentToken)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(UbuntuMetricsResponse.class);
    }
}

