package com.linuxlab.backend.dto;

import java.util.List;

public class NetworkInfoResponse {

    private String interfaceName;
    private String displayName;
    private String status;
    private List<String> ipAddresses;

    public NetworkInfoResponse(
            String interfaceName,
            String displayName,
            String status,
            List<String> ipAddresses) {

        this.interfaceName = interfaceName;
        this.displayName = displayName;
        this.status = status;
        this.ipAddresses = ipAddresses;
    }

    public String getInterfaceName() {
        return interfaceName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getStatus() {
        return status;
    }

    public List<String> getIpAddresses() {
        return ipAddresses;
    }
}