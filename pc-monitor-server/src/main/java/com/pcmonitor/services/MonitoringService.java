package com.pcmonitor.services;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.pcmonitor.collectors.NetworkCollector;
import com.pcmonitor.collectors.ProcessCollector;
import com.pcmonitor.collectors.SystemCollector;
import com.pcmonitor.models.system.SystemStats;
import com.pcmonitor.models.CompleteStats;
import com.pcmonitor.models.network.NetworkStats;
import com.pcmonitor.models.process.KillResult;
import com.pcmonitor.models.process.ProcessInfo;

import java.util.List;

/**
 * Service de monitoring unifié combinant système, réseau et processus
 */
public class MonitoringService {
    
    private final SystemCollector systemCollector;
    private final NetworkCollector networkCollector;
    private final ProcessCollector processCollector;
    private final Gson gson;

    public MonitoringService() {
        this.systemCollector = new SystemCollector();
        this.networkCollector = new NetworkCollector();
        this.processCollector = new ProcessCollector();
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();
    }

    /**
     * Collecte TOUTES les statistiques (système + réseau)
     */
    public CompleteStats collectAllStats() {
        SystemStats systemStats = systemCollector.collect();
        NetworkStats networkStats = networkCollector.collectNetworkStats();
        
        return new CompleteStats(systemStats, networkStats);
    }

    /**
     * Collecte seulement les statistiques système
     */
    public SystemStats collectSystemStats() {
        return systemCollector.collect();
    }

    /**
     * Collecte seulement les statistiques réseau
     */
    public NetworkStats collectNetworkStats() {
        return networkCollector.collectNetworkStats();
    }

    /**
     * Convertit les statistiques complètes en JSON
     */
    public String toJson(CompleteStats stats) {
        return gson.toJson(stats);
    }

    /**
     * Convertit les statistiques système en JSON
     */
    public String toJson(SystemStats stats) {
        return gson.toJson(stats);
    }

    /**
     * Convertit les statistiques réseau en JSON
     */
    public String toJson(NetworkStats stats) {
        return gson.toJson(stats);
    }

    /**
     * Collecte et sérialise toutes les stats
     */
    public String collectAndSerializeAll() {
        CompleteStats stats = collectAllStats();
        return toJson(stats);
    }

    /**
     * Collecte et sérialise seulement le système
     */
    public String collectAndSerializeSystem() {
        SystemStats stats = collectSystemStats();
        return toJson(stats);
    }

    /**
     * Collecte et sérialise seulement le réseau
     */
    public String collectAndSerializeNetwork() {
        NetworkStats stats = collectNetworkStats();
        return toJson(stats);
    }

    /**
     * Récupère la liste des interfaces réseau disponibles
     */
    public String getAvailableInterfaces() {
        return gson.toJson(networkCollector.getAvailableInterfaces());
    }

    /**
     * Liste les processus (optionnellement limité)
     */
    public List<ProcessInfo> collectProcesses(int limit) {
        return processCollector.getAllProcesses(limit);
    }

    public List<ProcessInfo> collectTopGreedyProcesses(int limit) {
        return processCollector.getTopGreedyProcesses(limit);
    }

    public List<ProcessInfo> collectTopCpuProcesses(int limit) {
        return processCollector.getTopCpuProcesses(limit);
    }

    public List<ProcessInfo> collectTopMemoryProcesses(int limit) {
        return processCollector.getTopMemoryProcesses(limit);
    }

    public KillResult killProcess(int pid) {
        return processCollector.killProcess(pid);
    }

    public String collectAndSerializeProcesses(int limit) {
        return gson.toJson(collectProcesses(limit));
    }

    public String collectAndSerializeTopGreedyProcesses(int limit) {
        return gson.toJson(collectTopGreedyProcesses(limit));
    }

    public String collectAndSerializeTopCpuProcesses(int limit) {
        return gson.toJson(collectTopCpuProcesses(limit));
    }

    public String collectAndSerializeTopMemoryProcesses(int limit) {
        return gson.toJson(collectTopMemoryProcesses(limit));
    }

    public String killAndSerializeProcess(int pid) {
        return gson.toJson(killProcess(pid));
    }
}
