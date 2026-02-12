package com.pcmonitor.server;

import com.pcmonitor.services.MonitoringService;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Arrays;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Serveur socket qui écoute les connexions clients et envoie les statistiques système + réseau
 */
public class MonitoringServer {
    
    private static final int DEFAULT_PORT = 8888;
    private static final int THREAD_POOL_SIZE = 10;
    
    private final int port;
    private final MonitoringService monitoringService;
    private final ExecutorService executorService;
    private ServerSocket serverSocket;
    private volatile boolean running;

    public MonitoringServer(int port, MonitoringService monitoringService) {
        this.port = port;
        this.monitoringService = monitoringService;
        this.executorService = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
        this.running = false;
    }

    public MonitoringServer(int port) {
        this(port, new MonitoringService());
    }

    public MonitoringServer() {
        this(DEFAULT_PORT, new MonitoringService());
    }

    /**
     * Démarre le serveur
     */
    public void start() {
        try {
            serverSocket = new ServerSocket(port);
            running = true;
            
            System.out.println("╔═══════════════════════════════════════════════════════╗");
            System.out.println("║  PC MONITOR SERVER - Système + Réseau + Processus    ║");
            System.out.println("╚═══════════════════════════════════════════════════════╝");
            System.out.println();
            System.out.println("✓ Serveur démarré sur le port: " + port);
            System.out.println("✓ En attente de connexions clients...");
            System.out.println("✓ Appuyez sur Ctrl+C pour arrêter le serveur");
            System.out.println();
            
            while (running) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    System.out.println("→ Nouvelle connexion: " + clientSocket.getInetAddress().getHostAddress());
                    
                    // Traiter chaque client dans un thread séparé
                    executorService.submit(() -> handleClient(clientSocket));
                    
                } catch (IOException e) {
                    if (running) {
                        System.err.println("✗ Erreur lors de l'acceptation de connexion: " + e.getMessage());
                    }
                }
            }
            
        } catch (IOException e) {
            System.err.println("✗ Erreur lors du démarrage du serveur: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Gère la communication avec un client
     */
    private void handleClient(Socket clientSocket) {
        String clientAddress = clientSocket.getInetAddress().getHostAddress();
        
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)
        ) {
            String command;
            
            while ((command = in.readLine()) != null) {
                System.out.println("← [" + clientAddress + "] Commande reçue: " + command);
                
                String response = processCommand(command);
                out.println(response);
                out.println("END_OF_RESPONSE");
                
                String trimmed = command.trim();
                if ("EXIT".equalsIgnoreCase(trimmed) || "QUIT".equalsIgnoreCase(trimmed)) {
                    break;
                }
            }
            
        } catch (IOException e) {
            System.err.println("✗ Erreur avec le client " + clientAddress + ": " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
                System.out.println("✓ Connexion fermée avec: " + clientAddress);
            } catch (IOException e) {
                System.err.println("✗ Erreur lors de la fermeture du socket: " + e.getMessage());
            }
        }
    }

    /**
     * Traite les commandes reçues du client
     */
    private String processCommand(String command) {
        if (command == null || command.trim().isEmpty()) {
            return "ERROR: Commande vide";
        }
        
        String[] tokens = command.trim().split("\\s+");
        String cmd = tokens[0].toUpperCase();
        String[] args = tokens.length > 1 ? Arrays.copyOfRange(tokens, 1, tokens.length) : new String[0];
        
        switch (cmd) {
            case "GET_STATS":
                // Commande originale - retourne TOUTES les stats (système + réseau)
                return monitoringService.collectAndSerializeAll();
                
            case "GET_SYSTEM":
                // Nouvellement ajouté - retourne seulement système
                return monitoringService.collectAndSerializeSystem();
                
            case "GET_NETWORK":
            case "NETWORK":
                // Nouvellement ajouté - retourne seulement réseau
                return monitoringService.collectAndSerializeNetwork();
                
            case "GET_INTERFACES":
            case "INTERFACES":
                // Nouvellement ajouté - liste des interfaces réseau
                return monitoringService.getAvailableInterfaces();

            case "GET_PROCESSES":
            case "PROCESSES":
                return monitoringService.collectAndSerializeProcesses(parseLimit(args, 0));

            case "GET_TOP_GREEDY":
            case "TOP_GREEDY":
                return monitoringService.collectAndSerializeTopGreedyProcesses(parseLimit(args, 5));

            case "GET_TOP_CPU":
            case "TOP_CPU":
                return monitoringService.collectAndSerializeTopCpuProcesses(parseLimit(args, 5));

            case "GET_TOP_MEMORY":
            case "TOP_MEMORY":
            case "TOP_RAM":
                return monitoringService.collectAndSerializeTopMemoryProcesses(parseLimit(args, 5));

            case "KILL":
            case "KILL_PROCESS":
                if (args.length < 1) {
                    return "ERROR: Usage: KILL <PID>";
                }
                try {
                    int pid = Integer.parseInt(args[0]);
                    return monitoringService.killAndSerializeProcess(pid);
                } catch (NumberFormatException e) {
                    return "ERROR: PID invalide";
                }
                
            case "PING":
                return "PONG";
                
            case "EXIT":
            case "QUIT":
                return "Goodbye!";
                
            case "HELP":
                return getHelpMessage();
                
            default:
                return "ERROR: Commande inconnue: " + cmd + "\nUtilisez HELP pour voir les commandes disponibles.";
        }
    }

    private int parseLimit(String[] args, int defaultValue) {
        if (args == null || args.length == 0) {
            return defaultValue;
        }
        try {
            int value = Integer.parseInt(args[0]);
            return Math.max(0, value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Retourne le message d'aide
     */
    private String getHelpMessage() {
        return "Commandes disponibles:\n" +
               "  GET_STATS      - Récupère TOUTES les statistiques (système + réseau) en JSON\n" +
               "  GET_SYSTEM     - Récupère seulement les statistiques système en JSON\n" +
               "  GET_NETWORK    - Récupère seulement les statistiques réseau en JSON\n" +
               "  GET_INTERFACES - Liste les interfaces réseau disponibles\n" +
               "  GET_PROCESSES [limit]   - Liste les processus (optionnellement limité) en JSON\n" +
               "  TOP_GREEDY [limit]      - Top processus gourmands (CPU+RAM)\n" +
               "  TOP_CPU [limit]         - Top processus CPU\n" +
               "  TOP_MEMORY [limit]      - Top processus RAM\n" +
               "  KILL <PID>              - Arrêter un processus\n" +
               "  PING           - Teste la connexion\n" +
               "  HELP           - Affiche ce message\n" +
               "  EXIT           - Ferme la connexion";
    }

    /**
     * Arrête le serveur
     */
    public void stop() {
        running = false;
        executorService.shutdown();
        
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            System.out.println("✓ Serveur arrêté");
        } catch (IOException e) {
            System.err.println("✗ Erreur lors de l'arrêt du serveur: " + e.getMessage());
        }
    }

    public boolean isRunning() {
        return running;
    }
}
