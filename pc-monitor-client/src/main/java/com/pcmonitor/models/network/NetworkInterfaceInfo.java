package com.pcmonitor.models.network;

/**
 * Modèle représentant une interface réseau (eth0, wlan0, lo, etc.).
 */
public class NetworkInterfaceInfo {

    private String name;

    private long bytesReceived;
    private long packetsReceived;
    private long errorsReceived;
    private long dropsReceived;

    private long bytesSent;
    private long packetsSent;
    private long errorsSent;
    private long dropsSent;

    public String getName() { return name; }

    public long getBytesReceived() { return bytesReceived; }
    public long getPacketsReceived() { return packetsReceived; }
    public long getErrorsReceived() { return errorsReceived; }
    public long getDropsReceived() { return dropsReceived; }

    public long getBytesSent() { return bytesSent; }
    public long getPacketsSent() { return packetsSent; }
    public long getErrorsSent() { return errorsSent; }
    public long getDropsSent() { return dropsSent; }
}

