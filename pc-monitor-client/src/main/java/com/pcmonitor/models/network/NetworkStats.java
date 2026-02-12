package com.pcmonitor.models.network;

import java.util.List;

/**
 * Modèle représentant les statistiques réseau globales.
 * Correspond au JSON retourné par la commande GET_NETWORK du serveur unifié.
 */
public class NetworkStats {

    private long timestamp;
    private String localIpAddress;
    private String hostname;

    private long totalBytesReceived;
    private long totalBytesSent;
    private long totalPacketsReceived;
    private long totalPacketsSent;

    private double incomingRate; // bytes/sec
    private double outgoingRate; // bytes/sec

    private List<NetworkInterfaceInfo> interfaces;

    public long getTimestamp() { return timestamp; }
    public String getLocalIpAddress() { return localIpAddress; }
    public String getHostname() { return hostname; }

    public long getTotalBytesReceived() { return totalBytesReceived; }
    public long getTotalBytesSent() { return totalBytesSent; }
    public long getTotalPacketsReceived() { return totalPacketsReceived; }
    public long getTotalPacketsSent() { return totalPacketsSent; }

    public double getIncomingRate() { return incomingRate; }
    public double getOutgoingRate() { return outgoingRate; }

    public List<NetworkInterfaceInfo> getInterfaces() { return interfaces; }
}

