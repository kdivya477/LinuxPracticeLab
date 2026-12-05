package com.linuxlab.backend.service;

import com.linuxlab.backend.dto.CpuUsageResponse;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;

@Service
public class CpuUsageService {

    public CpuUsageResponse getCpuUsage() {

        try {

            ProcessBuilder processBuilder =
                    new ProcessBuilder(
                            "top",
                            "-l",
                            "1",
                            "-n",
                            "0"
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

                if (line.startsWith("CPU usage:")) {

                    String cpuLine =
                            line.substring("CPU usage:".length()).trim();

                    String[] parts = cpuLine.split(",");

                    double user = 0;
                    double sys = 0;

                    for (String part : parts) {

                        part = part.trim();

                        if (part.endsWith("% user")) {

                            String value =
                                    part.replace("% user", "").trim();

                            user = Double.parseDouble(value);
                        }

                        if (part.endsWith("% sys")) {

                            String value =
                                    part.replace("% sys", "").trim();

                            sys = Double.parseDouble(value);
                        }
                    }

                    double cpuUsage = user + sys;

                    process.waitFor();

                    return new CpuUsageResponse(cpuUsage);
                }
            }

            process.waitFor();

        } catch (Exception e) {

            e.printStackTrace();
        }

        return new CpuUsageResponse(0);
    }
}