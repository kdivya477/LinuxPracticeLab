package com.linuxlab.backend.dto;

public class SystemSummaryResponse {

    private String operatingSystem;
    private String osVersion;
    private String architecture;
    private String javaVersion;
    private int availableProcessors;

    private MemoryInfoResponse jvmMemory;
    private OsMemoryResponse osMemory;

    private DiskInfoResponse disk;
    private String uptime;

    public SystemSummaryResponse(
            String operatingSystem,
            String osVersion,
            String architecture,
            String javaVersion,
            int availableProcessors,
            MemoryInfoResponse jvmMemory,
            OsMemoryResponse osMemory,
            DiskInfoResponse disk,
            String uptime) {

        this.operatingSystem = operatingSystem;
        this.osVersion = osVersion;
        this.architecture = architecture;
        this.javaVersion = javaVersion;
        this.availableProcessors = availableProcessors;
        this.jvmMemory = jvmMemory;
        this.osMemory = osMemory;
        this.disk = disk;
        this.uptime = uptime;
    }

    public String getOperatingSystem() {
        return operatingSystem;
    }

    public String getOsVersion() {
        return osVersion;
    }

    public String getArchitecture() {
        return architecture;
    }

    public String getJavaVersion() {
        return javaVersion;
    }

    public int getAvailableProcessors() {
        return availableProcessors;
    }

    public MemoryInfoResponse getJvmMemory() {
        return jvmMemory;
    }

    public OsMemoryResponse getOsMemory() {
        return osMemory;
    }

    public DiskInfoResponse getDisk() {
        return disk;
    }

    public String getUptime() {
        return uptime;
    }
}