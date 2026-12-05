
        package com.linuxlab.backend.service;

import com.linuxlab.backend.dto.ProcessInfo;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProcessService {

    private static final int MAX_LIMIT = 100;

    /**
     * Get all running/system processes.
     */
    public List<ProcessInfo> getProcesses() {

        List<ProcessInfo> processes = new ArrayList<>();

        try {
            Process process = new ProcessBuilder(
                    "ps",
                    "-axo",
                    "pid=,comm=,state=,user=,%cpu=,%mem=,command="
            ).start();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {

                String line;

                while ((line = reader.readLine()) != null) {

                    line = line.trim();

                    if (line.isEmpty()) {
                        continue;
                    }

                    String[] parts = line.split("\\s+", 7);

                    if (parts.length < 7) {
                        continue;
                    }

                    try {
                        long pid = Long.parseLong(parts[0]);

                        String name = parts[1];
                        String state = parts[2];
                        String user = parts[3];

                        double cpuUsage = Double.parseDouble(parts[4]);
                        double memoryUsage = Double.parseDouble(parts[5]);

                        String command = parts[6];

                        processes.add(
                                new ProcessInfo(
                                        pid,
                                        name,
                                        state,
                                        user,
                                        command,
                                        cpuUsage,
                                        memoryUsage
                                )
                        );

                    } catch (NumberFormatException ignored) {
                        // Ignore malformed process entries
                    }
                }
            }

            int exitCode = process.waitFor();

            if (exitCode != 0) {
                throw new RuntimeException(
                        "ps command failed with exit code: " + exitCode
                );
            }

        } catch (Exception e) {
            throw new RuntimeException(
                    "Unable to retrieve process information",
                    e
            );
        }

        return processes;
    }

    /**
     * Get a process by PID.
     */
    public ProcessInfo getProcessByPid(long pid) {

        if (pid <= 0) {
            throw new IllegalArgumentException(
                    "PID must be greater than 0"
            );
        }

        try {
            Process process = new ProcessBuilder(
                    "ps",
                    "-p",
                    String.valueOf(pid),
                    "-o",
                    "pid=,comm=,state=,user=,%cpu=,%mem=,command="
            ).start();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {

                String line;

                while ((line = reader.readLine()) != null) {

                    line = line.trim();

                    if (line.isEmpty()) {
                        continue;
                    }

                    String[] parts = line.split("\\s+", 7);

                    if (parts.length < 7) {
                        continue;
                    }

                    try {
                        long processId = Long.parseLong(parts[0]);

                        String name = parts[1];
                        String state = parts[2];
                        String user = parts[3];

                        double cpuUsage = Double.parseDouble(parts[4]);
                        double memoryUsage = Double.parseDouble(parts[5]);

                        String command = parts[6];

                        return new ProcessInfo(
                                processId,
                                name,
                                state,
                                user,
                                command,
                                cpuUsage,
                                memoryUsage
                        );

                    } catch (NumberFormatException ignored) {
                        // Ignore malformed process entry
                    }
                }
            }

            process.waitFor();

        } catch (Exception e) {
            throw new RuntimeException(
                    "Unable to retrieve process information for PID " + pid,
                    e
            );
        }

        return null;
    }

    /**
     * Get processes above a minimum CPU percentage.
     */
    public List<ProcessInfo> getProcessesByMinCpu(double minCpu) {

        validatePercentage(minCpu, "Minimum CPU");

        return getProcesses().stream()
                .filter(process -> process.getCpuUsage() >= minCpu)
                .toList();
    }

    /**
     * Get processes above a minimum memory percentage.
     */
    public List<ProcessInfo> getProcessesByMinMemory(double minMemory) {

        validatePercentage(minMemory, "Minimum memory");

        return getProcesses().stream()
                .filter(process -> process.getMemoryUsage() >= minMemory)
                .toList();
    }

    /**
     * Get processes matching both CPU and memory thresholds.
     */
    public List<ProcessInfo> getProcessesByCpuAndMemory(
            double minCpu,
            double minMemory) {

        validatePercentage(minCpu, "Minimum CPU");
        validatePercentage(minMemory, "Minimum memory");

        return getProcesses().stream()
                .filter(process -> process.getCpuUsage() >= minCpu)
                .filter(process -> process.getMemoryUsage() >= minMemory)
                .toList();
    }

    /**
     * Get all processes sorted by CPU usage descending.
     */
    public List<ProcessInfo> getProcessesSortedByCpu() {

        return getProcesses().stream()
                .sorted((p1, p2) ->
                        Double.compare(
                                p2.getCpuUsage(),
                                p1.getCpuUsage()
                        ))
                .toList();
    }

    /**
     * Get all processes sorted by memory usage descending.
     */
    public List<ProcessInfo> getProcessesSortedByMemory() {

        return getProcesses().stream()
                .sorted((p1, p2) ->
                        Double.compare(
                                p2.getMemoryUsage(),
                                p1.getMemoryUsage()
                        ))
                .toList();
    }

    /**
     * Get top processes by CPU usage.
     */
    public List<ProcessInfo> getTopProcessesByCpu(int limit) {

        validateLimit(limit);

        return getProcesses().stream()
                .sorted((p1, p2) ->
                        Double.compare(
                                p2.getCpuUsage(),
                                p1.getCpuUsage()
                        ))
                .limit(limit)
                .toList();
    }

    /**
     * Get top processes by memory usage.
     */
    public List<ProcessInfo> getTopProcessesByMemory(int limit) {

        validateLimit(limit);

        return getProcesses().stream()
                .sorted((p1, p2) ->
                        Double.compare(
                                p2.getMemoryUsage(),
                                p1.getMemoryUsage()
                        ))
                .limit(limit)
                .toList();
    }

    /**
     * Search processes by name, command, or username.
     */
    public List<ProcessInfo> searchProcesses(String keyword) {

        if (keyword == null || keyword.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Search keyword cannot be empty"
            );
        }

        String searchTerm = keyword.trim().toLowerCase();

        return getProcesses().stream()
                .filter(process ->
                        containsIgnoreCase(process.getName(), searchTerm)
                                || containsIgnoreCase(process.getCommand(), searchTerm)
                                || containsIgnoreCase(process.getUser(), searchTerm)
                )
                .toList();
    }

    private boolean containsIgnoreCase(String value, String searchTerm) {

        return value != null
                && value.toLowerCase().contains(searchTerm);
    }

    private void validateLimit(int limit) {

        if (limit < 1 || limit > MAX_LIMIT) {
            throw new IllegalArgumentException(
                    "Limit must be between 1 and " + MAX_LIMIT
            );
        }
    }

    private void validatePercentage(double value, String fieldName) {

        if (Double.isNaN(value)
                || Double.isInfinite(value)
                || value < 0
                || value > 100) {

            throw new IllegalArgumentException(
                    fieldName + " must be between 0 and 100"
            );
        }
    }
}
