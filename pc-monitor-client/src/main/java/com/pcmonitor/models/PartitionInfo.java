package com.pcmonitor.models;

/**
 * Modèle représentant une partition / volume de stockage (côté client).
 */
public class PartitionInfo {

    private String name;
    private String mount;
    private String label;
    private String fileSystem;
    private String description;
    private String diskType;

    private long totalBytes;
    private long usedBytes;
    private long freeBytes;
    private double usagePercent;

    public String getName() { return name; }
    public String getMount() { return mount; }
    public String getLabel() { return label; }
    public String getFileSystem() { return fileSystem; }
    public String getDescription() { return description; }
    public String getDiskType() { return diskType; }

    public long getTotalBytes() { return totalBytes; }
    public long getUsedBytes() { return usedBytes; }
    public long getFreeBytes() { return freeBytes; }
    public double getUsagePercent() { return usagePercent; }
}

