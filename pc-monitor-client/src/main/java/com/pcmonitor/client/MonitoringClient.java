package com.pcmonitor.client;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.pcmonitor.models.CompleteStats;
import com.pcmonitor.models.SystemStats;
import com.pcmonitor.models.network.NetworkStats;
import com.pcmonitor.models.process.KillResult;
import com.pcmonitor.models.process.ProcessInfo;

import java.io.*;
import java.net.Socket;

/**
 * Client socket pour se connecter au serveur de monitoring
 */
public class MonitoringClient {
    
    private static final int DEFAULT_PORT = 8888;
    private static final String DEFAULT_HOST = "localhost";
    
    private final String host;
    private final int port;
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private final Gson gson;
    private volatile boolean connected;

    public MonitoringClient(String host, int port) {
        this.host = host;
        this.port = port;
        this.gson = new Gson();
        this.connected = false;
    }

    public MonitoringClient() {
        this(DEFAULT_HOST, DEFAULT_PORT);
    }

    /**
     * Établit la connexion avec le serveur
     */
    public synchronized boolean connect() {
        try {
            System.out.println("Tentative de connexion à " + host + ":" + port + "...");
            socket = new Socket(host, port);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            connected = true;
            
            System.out.println("✓ Connecté au serveur " + host + ":" + port);
            return true;
            
        } catch (IOException e) {
            System.err.println("✗ Erreur de connexion: " + e.getMessage());
            e.printStackTrace();
            connected = false;
            return false;
        }
    }

    /**
     * Envoie une commande au serveur et récupère la réponse
     */
    public synchronized String sendCommand(String command) throws IOException {
        if (!connected) {
            throw new IOException("Non connecté au serveur");
        }
        
        out.println(command);
        
        StringBuilder response = new StringBuilder();
        String line;
        
        while ((line = in.readLine()) != null) {
            if ("END_OF_RESPONSE".equals(line)) {
                break;
            }
            response.append(line).append("\n");
        }
        
        return response.toString().trim();
    }

    /**
     * Récupère les statistiques complètes (système + réseau) depuis le serveur
     */
    public CompleteStats getCompleteStats() throws IOException {
        String jsonResponse = sendCommand("GET_STATS");
        return parseJson(jsonResponse, CompleteStats.class);
    }

    /**
     * Récupère les statistiques système uniquement
     */
    public SystemStats getSystemStats() throws IOException {
        String jsonResponse = sendCommand("GET_SYSTEM");
        return parseJson(jsonResponse, SystemStats.class);
    }

    /**
     * Récupère les statistiques réseau uniquement
     */
    public NetworkStats getNetworkStats() throws IOException {
        String jsonResponse = sendCommand("GET_NETWORK");
        return parseJson(jsonResponse, NetworkStats.class);
    }

    /**
     * Récupère la liste des interfaces réseau disponibles
     */
    public String[] getInterfaces() throws IOException {
        String jsonResponse = sendCommand("GET_INTERFACES");
        return parseJson(jsonResponse, String[].class);
    }

    /**
     * Liste tous les processus (optionnellement limité)
     */
    public ProcessInfo[] getAllProcesses(int limit) throws IOException {
        String command = limit > 0 ? "GET_PROCESSES " + limit : "GET_PROCESSES";
        String jsonResponse = sendCommand(command);
        return parseJson(jsonResponse, ProcessInfo[].class);
    }

    public ProcessInfo[] getTopGreedyProcesses(int limit) throws IOException {
        String command = limit > 0 ? "TOP_GREEDY " + limit : "TOP_GREEDY";
        String jsonResponse = sendCommand(command);
        return parseJson(jsonResponse, ProcessInfo[].class);
    }

    public ProcessInfo[] getTopCpuProcesses(int limit) throws IOException {
        String command = limit > 0 ? "TOP_CPU " + limit : "TOP_CPU";
        String jsonResponse = sendCommand(command);
        return parseJson(jsonResponse, ProcessInfo[].class);
    }

    public ProcessInfo[] getTopMemoryProcesses(int limit) throws IOException {
        String command = limit > 0 ? "TOP_MEMORY " + limit : "TOP_MEMORY";
        String jsonResponse = sendCommand(command);
        return parseJson(jsonResponse, ProcessInfo[].class);
    }

    public KillResult killProcess(int pid) throws IOException {
        String jsonResponse = sendCommand("KILL " + pid);
        return parseJson(jsonResponse, KillResult.class);
    }

    private <T> T parseJson(String response, Class<T> clazz) throws IOException {
        if (response == null || response.trim().isEmpty()) {
            throw new IOException("Réponse vide du serveur");
        }
        if (response.startsWith("ERROR:")) {
            throw new IOException(response);
        }
        try {
            return gson.fromJson(response, clazz);
        } catch (JsonSyntaxException e) {
            throw new IOException("Erreur de parsing JSON: " + e.getMessage());
        }
    }

    /**
     * Teste la connexion avec le serveur
     */
    public boolean ping() {
        try {
            String response = sendCommand("PING");
            return "PONG".equals(response);
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Récupère le message d'aide
     */
    public String getHelp() throws IOException {
        return sendCommand("HELP");
    }

    /**
     * Ferme la connexion
     */
    public synchronized void disconnect() {
        try {
            if (connected) {
                sendCommand("EXIT");
            }
        } catch (IOException e) {
            // Ignorer les erreurs lors de la déconnexion
        } finally {
            closeResources();
        }
    }

    /**
     * Ferme toutes les ressources
     */
    private void closeResources() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null && !socket.isClosed()) socket.close();
            connected = false;
            System.out.println("✓ Déconnecté du serveur");
        } catch (IOException e) {
            System.err.println("✗ Erreur lors de la fermeture: " + e.getMessage());
        }
    }

    public boolean isConnected() {
        return connected && socket != null && !socket.isClosed();
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }
}
