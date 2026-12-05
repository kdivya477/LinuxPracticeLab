package com.linuxlab.backend.dto;

public class ProcessInfoResponse {

    private String pid;
    private String cpu;
    private String memory;
    private String command;

    public ProcessInfoResponse(
            String pid,
            String cpu,
            String memory,
            String command) {

        this.pid = pid;
        this.cpu = cpu;
        this.memory = memory;
        this.command = command;
    }

    public String getPid() {
        return pid;
    }

    public String getCpu() {
        return cpu;
    }

    public String getMemory() {
        return memory;
    }

    public String getCommand() {
        return command;
    }
}
