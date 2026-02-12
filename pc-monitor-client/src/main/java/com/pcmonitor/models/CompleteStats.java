package com.pcmonitor.models;

import com.pcmonitor.models.network.NetworkInterfaceInfo;

import java.util.List;

/**
 * Modèle unifié : statistiques système (héritées) + réseau.
 * Correspond au JSON retourné par la commande GET_STATS du serveur unifié.
 */
public class CompleteStats extends SystemStats {

    // Réseau
    private String localIpAddress;
    private long totalBytesReceived;
    private long totalBytesSent;
    private long totalPacketsReceived;
    private long totalPacketsSent;
    private double incomingRate; // bytes/sec
    private double outgoingRate; // bytes/sec
    private List<NetworkInterfaceInfo> interfaces;

    public String getLocalIpAddress() { return localIpAddress; }
    public long getTotalBytesReceived() { return totalBytesReceived; }
    public long getTotalBytesSent() { return totalBytesSent; }
    public long getTotalPacketsReceived() { return totalPacketsReceived; }
    public long getTotalPacketsSent() { return totalPacketsSent; }
    public double getIncomingRate() { return incomingRate; }
    public double getOutgoingRate() { return outgoingRate; }
    public List<NetworkInterfaceInfo> getInterfaces() { return interfaces; }
}
