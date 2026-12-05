package com.linuxlab.backend.dto;

public class SystemInfoResponse {

    private String operatingSystem;
    private String osVersion;
    private String architecture;
    private String javaVersion;
    private int availableProcessors;

    public SystemInfoResponse(
            String operatingSystem,
            String osVersion,
            String architecture,
            String javaVersion,
            int availableProcessors) {

        this.operatingSystem = operatingSystem;
        this.osVersion = osVersion;
        this.architecture = architecture;
        this.javaVersion = javaVersion;
        this.availableProcessors = availableProcessors;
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
}
