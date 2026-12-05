
        package com.linuxlab.backend.service;

import com.linuxlab.backend.dto.*;
import org.springframework.stereotype.Service;

@Service
public class SystemInfoService {

    public String getOperatingSystem() {
        return System.getProperty("os.name");
    }

    public String getOsVersion() {
        return System.getProperty("os.version");
    }

    public String getArchitecture() {
        return System.getProperty("os.arch");
    }

    public String getJavaVersion() {
        return System.getProperty("java.version");
    }

    public int getAvailableProcessors() {
        return Runtime.getRuntime().availableProcessors();
    }

    public long getTotalMemory() {
        return Runtime.getRuntime().totalMemory();
    }

    public long getFreeMemory() {
        return Runtime.getRuntime().freeMemory();
    }

    public long getUsedMemory() {
        return getTotalMemory() - getFreeMemory();
    }

    public boolean isMacOs() {
        return System.getProperty("os.name")
                .toLowerCase()
                .contains("mac");
    }

    private String runCommand() {

        try {
            Process process = new ProcessBuilder("vm_stat")
                    .redirectErrorStream(true)
                    .start();

            return new String(process.getInputStream().readAllBytes());

        } catch (Exception e) {
            return "Unable to retrieve OS memory information: "
                    + e.getMessage();
        }
    }

    public OsMemoryResponse getOsMemory() {

        if (isMacOs()) {

            String output = runCommand();

            long pageSize = extractPageSize(output);
            long freePages = extractPages(output, "Pages free");
            long activePages = extractPages(output, "Pages active");
            long inactivePages = extractPages(output, "Pages inactive");
            long wiredPages = extractPages(output, "Pages wired down");
            long compressedPages =
                    extractPages(output, "Pages occupied by compressor");

            return new OsMemoryResponse(
                    getOperatingSystem(),
                    pageSize,
                    freePages,
                    activePages,
                    inactivePages,
                    wiredPages,
                    compressedPages
            );
        }

        return new OsMemoryResponse(
                getOperatingSystem(),
                0,
                0,
                0,
                0,
                0,
                0
        );
    }

    private long extractPageSize(String output) {

        String line = output.lines()
                .filter(l -> l.contains("page size"))
                .findFirst()
                .orElse("");

        String[] parts = line.split("[()]");

        if (parts.length > 1) {

            String number = parts[1]
                    .replaceAll("[^0-9]", "");

            if (!number.isEmpty()) {
                return Long.parseLong(number);
            }
        }

        return 0;
    }

    private long extractPages(String output, String label) {

        String line = output.lines()
                .filter(l -> l.trim().startsWith(label))
                .findFirst()
                .orElse("");

        String number = line.replaceAll("[^0-9]", "");

        if (number.isEmpty()) {
            return 0;
        }

        return Long.parseLong(number);
    }

    public CpuInfoResponse getCpuInfo() {

        return new CpuInfoResponse(
                getAvailableProcessors(),
                getArchitecture(),
                getOperatingSystem()
        );
    }

    public DiskInfoResponse getDiskInfo() {

        java.io.File root = new java.io.File("/");

        return new DiskInfoResponse(
                root.getAbsolutePath(),
                root.getTotalSpace(),
                root.getFreeSpace(),
                root.getUsableSpace()
        );
    }

    public SystemSummaryResponse getSystemSummary() {

        MemoryInfoResponse jvmMemory = new MemoryInfoResponse(
                getTotalMemory(),
                getFreeMemory(),
                getUsedMemory()
        );

        OsMemoryResponse osMemory = getOsMemory();

        DiskInfoResponse disk = getDiskInfo();

        return new SystemSummaryResponse(
                getOperatingSystem(),
                getOsVersion(),
                getArchitecture(),
                getJavaVersion(),
                getAvailableProcessors(),
                jvmMemory,
                osMemory,
                disk,
                getUptime()
        );
    }

    public String getUptime() {

        if (isMacOs()) {

            String output = runSystemCommand(
                    "sysctl",
                    "-n",
                    "kern.boottime"
            );

            return formatMacUptime(output);
        }

        return "Unavailable";
    }

    private String runSystemCommand(String... command) {

        try {

            ProcessBuilder processBuilder =
                    new ProcessBuilder(command);

            Process process = processBuilder.start();

            java.io.BufferedReader reader =
                    new java.io.BufferedReader(
                            new java.io.InputStreamReader(
                                    process.getInputStream()
                            )
                    );

            StringBuilder output = new StringBuilder();

            String line;

            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }

            process.waitFor();

            return output.toString().trim();

        } catch (Exception e) {

            return "";
        }
    }

    private String formatMacUptime(String output) {

        if (output == null || output.isEmpty()) {
            return "Unavailable";
        }

        try {

            int secIndex = output.indexOf("sec =");

            if (secIndex == -1) {
                return "Unavailable";
            }

            String afterSec = output.substring(secIndex + 5);

            int commaIndex = afterSec.indexOf(",");

            if (commaIndex == -1) {
                return "Unavailable";
            }

            String secondsText =
                    afterSec.substring(0, commaIndex).trim();

            long bootSeconds = Long.parseLong(secondsText);

            long currentSeconds =
                    System.currentTimeMillis() / 1000;

            long uptimeSeconds =
                    currentSeconds - bootSeconds;

            long days = uptimeSeconds / 86400;
            long hours = (uptimeSeconds % 86400) / 3600;
            long minutes = (uptimeSeconds % 3600) / 60;

            return days + " days, "
                    + hours + " hours, "
                    + minutes + " minutes";

        } catch (Exception e) {

            return "Unavailable";
        }
    }

    public java.util.List<ProcessInfoResponse> getProcesses() {

        String output;

        if (isMacOs()) {

            output = runSystemCommand(
                    "ps",
                    "-axo",
                    "pid,%cpu,%mem,comm"
            );

        } else {

            return java.util.List.of();
        }

        java.util.List<ProcessInfoResponse> processes =
                new java.util.ArrayList<>();

        String[] lines = output.split("\\R");

        for (int i = 1; i < lines.length; i++) {

            String line = lines[i].trim();

            if (line.isEmpty()) {
                continue;
            }

            String[] parts = line.split("\\s+", 4);

            if (parts.length < 4) {
                continue;
            }

            processes.add(
                    new ProcessInfoResponse(
                            parts[0],
                            parts[1],
                            parts[2],
                            parts[3]
                    )
            );
        }

        return processes;
    }

    public ProcessSummaryResponse getProcessSummary() {

        String output;

        if (isMacOs()) {

            output = runSystemCommand(
                    "ps",
                    "-axo",
                    "pid,state"
            );

        } else {

            return new ProcessSummaryResponse(
                    0,
                    0,
                    0,
                    0,
                    0,
                    0
            );
        }

        int totalProcesses = 0;
        int runningProcesses = 0;
        int sleepingProcesses = 0;
        int stoppedProcesses = 0;
        int zombieProcesses = 0;
        int otherProcesses = 0;

        String[] lines = output.split("\\R");

        for (int i = 1; i < lines.length; i++) {

            String line = lines[i].trim();

            if (line.isEmpty()) {
                continue;
            }

            String[] parts = line.split("\\s+");

            if (parts.length < 2) {
                continue;
            }

            String state = parts[1];

            totalProcesses++;

            if (state.startsWith("R")) {

                runningProcesses++;

            } else if (state.startsWith("S")) {

                sleepingProcesses++;

            } else if (state.startsWith("T")) {

                stoppedProcesses++;

            } else if (state.startsWith("Z")) {

                zombieProcesses++;

            } else {

                otherProcesses++;
            }
        }

        return new ProcessSummaryResponse(
                totalProcesses,
                runningProcesses,
                sleepingProcesses,
                stoppedProcesses,
                zombieProcesses,
                otherProcesses
        );
    }
}