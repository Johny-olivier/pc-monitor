package com.pcmonitor.models.process;

import java.io.Serializable;

/**
 * Modèle représentant les informations d'un processus.
 */
public class ProcessInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private int pid;
    private String name;
    private double cpuPercent;
    private long memoryKB;
    private double memoryPercent;
    private String user;
    private String status;
    private String command;
    private double score;

    public ProcessInfo() {
    }

    public int getPid() {
        return pid;
    }

    public String getName() {
        return name;
    }

    public double getCpuPercent() {
        return cpuPercent;
    }

    public long getMemoryKB() {
        return memoryKB;
    }

    public double getMemoryPercent() {
        return memoryPercent;
    }

    public String getUser() {
        return user;
    }

    public String getStatus() {
        return status;
    }

    public String getCommand() {
        return command;
    }

    public double getScore() {
        return score;
    }
}

