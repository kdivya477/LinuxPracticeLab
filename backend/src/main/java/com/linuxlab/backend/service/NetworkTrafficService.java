package com.linuxlab.backend.service;

import com.linuxlab.backend.dto.NetworkTrafficResponse;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class NetworkTrafficService {

    public List<NetworkTrafficResponse> getNetworkTraffic() {

        Map<String, NetworkTrafficResponse> trafficMap =
                new LinkedHashMap<>();

        try {

            ProcessBuilder processBuilder =
                    new ProcessBuilder(
                            "netstat",
                            "-ib"
                    );

            Process process = processBuilder.start();

            BufferedReader reader =
                    new BufferedReader(
                            new InputStreamReader(
                                    process.getInputStream()
                            )
                    );

            String line;

            while ((line = reader.readLine()) != null) {

                line = line.trim();

                if (line.isEmpty()
                        || line.startsWith("Name")
                        || line.startsWith("Routing")) {
                    continue;
                }

                String[] parts = line.split("\\s+");

                if (parts.length < 10) {
                    continue;
                }

                try {

                    String interfaceName = parts[0];

                    long packetsReceived =
                            Long.parseLong(parts[4]);

                    long bytesReceived =
                            Long.parseLong(parts[6]);

                    long packetsTransmitted =
                            Long.parseLong(parts[7]);

                    long bytesTransmitted =
                            Long.parseLong(parts[9]);

                    NetworkTrafficResponse existing =
                            trafficMap.get(interfaceName);

                    if (existing == null) {

                        trafficMap.put(
                                interfaceName,
                                new NetworkTrafficResponse(
                                        interfaceName,
                                        bytesReceived,
                                        bytesTransmitted,
                                        packetsReceived,
                                        packetsTransmitted,
                                        0,
                                        0
                                )
                        );

                    }

                } catch (NumberFormatException ignored) {
                    // Skip lines that do not contain numeric traffic data.
                }
            }

            process.waitFor();

        } catch (Exception e) {

            return List.of();
        }

        return new ArrayList<>(trafficMap.values());
    }
}