package com.pcmonitor.models.system;

import java.io.Serializable;
import java.util.List;

/**
 * Modèle représentant les statistiques système
 */
public class SystemStats implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private long timestamp;
    private String hostname;
    private String osName;
    private String osVersion;
    private String osArch;
    
    // RAM
    private long totalMemory;
    private long freeMemory;
    private long usedMemory;
    private double memoryUsagePercent;
    
    // Stockage
    private long totalDiskSpace;
    private long freeDiskSpace;
    private long usedDiskSpace;
    private double diskUsagePercent;
    private List<PartitionInfo> partitions;
    
    // CPU
    private int cpuCores;
    private double cpuUsagePercent;
    private String cpuModel;
    
    // Système
    private long uptime;
    private int processCount;

    public SystemStats() {
        this.timestamp = System.currentTimeMillis();
    }

    // Getters et Setters
    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getHostname() {
        return hostname;
    }

    public void setHostname(String hostname) {
        this.hostname = hostname;
    }

    public String getOsName() {
        return osName;
    }

    public void setOsName(String osName) {
        this.osName = osName;
    }

    public String getOsVersion() {
        return osVersion;
    }

    public void setOsVersion(String osVersion) {
        this.osVersion = osVersion;
    }

    public String getOsArch() {
        return osArch;
    }

    public void setOsArch(String osArch) {
        this.osArch = osArch;
    }

    public long getTotalMemory() {
        return totalMemory;
    }

    public void setTotalMemory(long totalMemory) {
        this.totalMemory = totalMemory;
    }

    public long getFreeMemory() {
        return freeMemory;
    }

    public void setFreeMemory(long freeMemory) {
        this.freeMemory = freeMemory;
    }

    public long getUsedMemory() {
        return usedMemory;
    }

    public void setUsedMemory(long usedMemory) {
        this.usedMemory = usedMemory;
    }

    public double getMemoryUsagePercent() {
        return memoryUsagePercent;
    }

    public void setMemoryUsagePercent(double memoryUsagePercent) {
        this.memoryUsagePercent = memoryUsagePercent;
    }

    public long getTotalDiskSpace() {
        return totalDiskSpace;
    }

    public void setTotalDiskSpace(long totalDiskSpace) {
        this.totalDiskSpace = totalDiskSpace;
    }

    public long getFreeDiskSpace() {
        return freeDiskSpace;
    }

    public void setFreeDiskSpace(long freeDiskSpace) {
        this.freeDiskSpace = freeDiskSpace;
    }

    public long getUsedDiskSpace() {
        return usedDiskSpace;
    }

    public void setUsedDiskSpace(long usedDiskSpace) {
        this.usedDiskSpace = usedDiskSpace;
    }

    public double getDiskUsagePercent() {
        return diskUsagePercent;
    }

    public void setDiskUsagePercent(double diskUsagePercent) {
        this.diskUsagePercent = diskUsagePercent;
    }

    public List<PartitionInfo> getPartitions() {
        return partitions;
    }

    public void setPartitions(List<PartitionInfo> partitions) {
        this.partitions = partitions;
    }

    public int getCpuCores() {
        return cpuCores;
    }

    public void setCpuCores(int cpuCores) {
        this.cpuCores = cpuCores;
    }

    public double getCpuUsagePercent() {
        return cpuUsagePercent;
    }

    public void setCpuUsagePercent(double cpuUsagePercent) {
        this.cpuUsagePercent = cpuUsagePercent;
    }

    public String getCpuModel() {
        return cpuModel;
    }

    public void setCpuModel(String cpuModel) {
        this.cpuModel = cpuModel;
    }

    public long getUptime() {
        return uptime;
    }

    public void setUptime(long uptime) {
        this.uptime = uptime;
    }

    public int getProcessCount() {
        return processCount;
    }

    public void setProcessCount(int processCount) {
        this.processCount = processCount;
    }

    @Override
    public String toString() {
        return "SystemStats{" +
                "timestamp=" + timestamp +
                ", hostname='" + hostname + '\'' +
                ", osName='" + osName + '\'' +
                ", memoryUsagePercent=" + String.format("%.2f", memoryUsagePercent) + "%" +
                ", diskUsagePercent=" + String.format("%.2f", diskUsagePercent) + "%" +
                ", cpuUsagePercent=" + String.format("%.2f", cpuUsagePercent) + "%" +
                '}';
    }
}
