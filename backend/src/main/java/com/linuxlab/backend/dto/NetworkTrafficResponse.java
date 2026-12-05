package com.linuxlab.backend.dto;

public class NetworkTrafficResponse {

    private String interfaceName;
    private long bytesReceived;
    private long bytesTransmitted;
    private long packetsReceived;
    private long packetsTransmitted;
    private long inputErrors;
    private long outputErrors;

    public NetworkTrafficResponse(
            String interfaceName,
            long bytesReceived,
            long bytesTransmitted,
            long packetsReceived,
            long packetsTransmitted,
            long inputErrors,
            long outputErrors) {

        this.interfaceName = interfaceName;
        this.bytesReceived = bytesReceived;
        this.bytesTransmitted = bytesTransmitted;
        this.packetsReceived = packetsReceived;
        this.packetsTransmitted = packetsTransmitted;
        this.inputErrors = inputErrors;
        this.outputErrors = outputErrors;
    }

    public String getInterfaceName() {
        return interfaceName;
    }

    public long getBytesReceived() {
        return bytesReceived;
    }

    public long getBytesTransmitted() {
        return bytesTransmitted;
    }

    public long getPacketsReceived() {
        return packetsReceived;
    }

    public long getPacketsTransmitted() {
        return packetsTransmitted;
    }

    public long getInputErrors() {
        return inputErrors;
    }

    public long getOutputErrors() {
        return outputErrors;
    }
}
