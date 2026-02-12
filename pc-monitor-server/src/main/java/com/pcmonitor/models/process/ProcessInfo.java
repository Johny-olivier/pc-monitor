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

    public ProcessInfo(int pid, String name, double cpuPercent, long memoryKB,
                       double memoryPercent, String user, String status, String command) {
        this.pid = pid;
        this.name = name;
        this.cpuPercent = cpuPercent;
        this.memoryKB = memoryKB;
        this.memoryPercent = memoryPercent;
        this.user = user;
        this.status = status;
        this.command = command;
        updateScore();
    }

    private void updateScore() {
        this.score = this.cpuPercent + this.memoryPercent;
    }

    public int getPid() {
        return pid;
    }

    public void setPid(int pid) {
        this.pid = pid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getCpuPercent() {
        return cpuPercent;
    }

    public void setCpuPercent(double cpuPercent) {
        this.cpuPercent = cpuPercent;
        updateScore();
    }

    public long getMemoryKB() {
        return memoryKB;
    }

    public void setMemoryKB(long memoryKB) {
        this.memoryKB = memoryKB;
    }

    public double getMemoryPercent() {
        return memoryPercent;
    }

    public void setMemoryPercent(double memoryPercent) {
        this.memoryPercent = memoryPercent;
        updateScore();
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCommand() {
        return command;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }
}

