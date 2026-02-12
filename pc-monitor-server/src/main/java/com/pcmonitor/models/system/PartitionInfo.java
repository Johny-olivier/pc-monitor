package com.pcmonitor.models.system;

import java.io.Serializable;

/**
 * Modèle représentant une partition / volume de stockage.
 */
public class PartitionInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;        // ex: C:, /dev/nvme0n1p1
    private String mount;       // ex: C:\, /
    private String label;       // ex: "Windows", "Data" (si disponible)
    private String fileSystem;  // ex: NTFS, ext4, FAT32...
    private String description; // ex: "Local Disk"
    private String diskType;    // ex: NVMe, SSD, HDD, Unknown

    private long totalBytes;
    private long usedBytes;
    private long freeBytes;
    private double usagePercent;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getMount() { return mount; }
    public void setMount(String mount) { this.mount = mount; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public String getFileSystem() { return fileSystem; }
    public void setFileSystem(String fileSystem) { this.fileSystem = fileSystem; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDiskType() { return diskType; }
    public void setDiskType(String diskType) { this.diskType = diskType; }

    public long getTotalBytes() { return totalBytes; }
    public void setTotalBytes(long totalBytes) { this.totalBytes = totalBytes; }

    public long getUsedBytes() { return usedBytes; }
    public void setUsedBytes(long usedBytes) { this.usedBytes = usedBytes; }

    public long getFreeBytes() { return freeBytes; }
    public void setFreeBytes(long freeBytes) { this.freeBytes = freeBytes; }

    public double getUsagePercent() { return usagePercent; }
    public void setUsagePercent(double usagePercent) { this.usagePercent = usagePercent; }
}

