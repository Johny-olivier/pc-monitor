package com.pcmonitor.models;

import java.io.Serializable;
import java.util.List;

/**
 * Modèle représentant les statistiques système (côté client)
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

    // Getters
    public long getTimestamp() { return timestamp; }
    public String getHostname() { return hostname; }
    public String getOsName() { return osName; }
    public String getOsVersion() { return osVersion; }
    public String getOsArch() { return osArch; }
    public long getTotalMemory() { return totalMemory; }
    public long getFreeMemory() { return freeMemory; }
    public long getUsedMemory() { return usedMemory; }
    public double getMemoryUsagePercent() { return memoryUsagePercent; }
    public long getTotalDiskSpace() { return totalDiskSpace; }
    public long getFreeDiskSpace() { return freeDiskSpace; }
    public long getUsedDiskSpace() { return usedDiskSpace; }
    public double getDiskUsagePercent() { return diskUsagePercent; }
    public List<PartitionInfo> getPartitions() { return partitions; }
    public int getCpuCores() { return cpuCores; }
    public double getCpuUsagePercent() { return cpuUsagePercent; }
    public String getCpuModel() { return cpuModel; }
    public long getUptime() { return uptime; }
    public int getProcessCount() { return processCount; }
}
