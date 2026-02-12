package com.pcmonitor.cli;

import com.pcmonitor.client.MonitoringClient;
import com.pcmonitor.models.CompleteStats;
import com.pcmonitor.models.SystemStats;
import com.pcmonitor.models.network.NetworkStats;
import com.pcmonitor.models.process.KillResult;
import com.pcmonitor.models.process.ProcessInfo;
import com.pcmonitor.utils.FormatUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Interface en ligne de commande pour le client de monitoring
 */
public class CommandLineInterface {
    
    private final MonitoringClient client;
    private final BufferedReader consoleReader;
    private boolean running;
    private Timer autoRefreshTimer;
    private AutoRefreshMode autoRefreshMode = AutoRefreshMode.COMPLETE;

    private enum AutoRefreshMode {
        COMPLETE,
        SYSTEM,
        NETWORK
    }

    public CommandLineInterface(MonitoringClient client) {
        this.client = client;
        this.consoleReader = new BufferedReader(new InputStreamReader(System.in));
        this.running = false;
    }

    /**
     * Démarre l'interface CLI
     */
    public void start() {
        displayBanner();
        
        if (!client.connect()) {
            System.err.println("\n✗ Impossible de se connecter au serveur.");
            System.err.println("  Assurez-vous que le serveur est démarré sur " + 
                             client.getHost() + ":" + client.getPort());
            return;
        }
        
        running = true;
        displayHelp();
        
        while (running) {
            try {
                System.out.print("\npc-monitor> ");
                String command = consoleReader.readLine();
                
                if (command == null || command.trim().isEmpty()) {
                    continue;
                }
                
                processCommand(command.trim());
                
            } catch (IOException e) {
                System.err.println("✗ Erreur de lecture: " + e.getMessage());
            }
        }
    }

    /**
     * Traite les commandes saisies par l'utilisateur
     */
    private void processCommand(String command) {
        String[] parts = command.split("\\s+");
        String cmd = parts[0].toLowerCase();
        
        try {
            switch (cmd) {
                case "stats":
                case "get":
                case "all":
                    displayCompleteStats();
                    break;

                case "system":
                    displaySystemStats();
                    break;

                case "network":
                    displayNetworkStats();
                    break;

                case "interfaces":
                    displayInterfaces();
                    break;

                case "process":
                case "proc":
                case "ps":
                    handleProcessCommand(parts);
                    break;
                    
                case "auto":
                    handleAutoCommand(parts);
                    break;
                    
                case "stop":
                    stopAutoRefresh();
                    break;
                    
                case "ping":
                    testConnection();
                    break;
                    
                case "clear":
                case "cls":
                    clearScreen();
                    break;
                    
                case "help":
                case "?":
                    displayHelp();
                    break;

                case "serverhelp":
                    displayServerHelp();
                    break;

                case "raw":
                    sendRawCommand(parts);
                    break;
                    
                case "exit":
                case "quit":
                    exit();
                    break;
                    
                default:
                    System.out.println("✗ Commande inconnue: " + cmd);
                    System.out.println("  Tapez 'help' pour voir les commandes disponibles");
            }
            
        } catch (NumberFormatException e) {
            System.err.println("✗ Format de nombre invalide");
        } catch (Exception e) {
            System.err.println("✗ Erreur: " + e.getMessage());
        }
    }

    /**
     * Affiche les statistiques complètes (système + réseau)
     */
    private void displayCompleteStats() {
        try {
            System.out.println("\n→ Récupération des statistiques...");
            CompleteStats stats = client.getCompleteStats();
            FormatUtils.displaySystemStats(stats);
            
        } catch (IOException e) {
            System.err.println("✗ Erreur lors de la récupération des stats: " + e.getMessage());
        }
    }

    /**
     * Affiche les statistiques système uniquement
     */
    private void displaySystemStats() {
        try {
            System.out.println("\n→ Récupération des statistiques système...");
            SystemStats stats = client.getSystemStats();
            FormatUtils.displaySystemStats(stats);
        } catch (IOException e) {
            System.err.println("✗ Erreur lors de la récupération des stats: " + e.getMessage());
        }
    }

    /**
     * Affiche les statistiques réseau uniquement
     */
    private void displayNetworkStats() {
        try {
            System.out.println("\n→ Récupération des statistiques réseau...");
            NetworkStats stats = client.getNetworkStats();
            FormatUtils.displayNetworkStats(stats);
        } catch (IOException e) {
            System.err.println("✗ Erreur lors de la récupération des stats réseau: " + e.getMessage());
        }
    }

    /**
     * Affiche les interfaces réseau disponibles
     */
    private void displayInterfaces() {
        try {
            System.out.println("\n→ Récupération des interfaces réseau...");
            String[] interfaces = client.getInterfaces();
            FormatUtils.displayInterfaces(interfaces);
        } catch (IOException e) {
            System.err.println("✗ Erreur lors de la récupération des interfaces: " + e.getMessage());
        }
    }

    private void handleProcessCommand(String[] parts) {
        if (parts.length < 2) {
            displayProcessHelp();
            return;
        }

        String action = parts[1].toLowerCase();
        Integer limit = parts.length >= 3 && isInteger(parts[2]) ? Integer.parseInt(parts[2]) : null;

        try {
            switch (action) {
                case "help":
                case "?":
                    displayProcessHelp();
                    return;

                case "list":
                case "all":
                    displayProcessList(limit != null ? limit : 50);
                    return;

                case "greedy":
                case "top":
                    displayTopGreedy(limit != null ? limit : 10);
                    return;

                case "cpu":
                    displayTopCpu(limit != null ? limit : 10);
                    return;

                case "ram":
                case "mem":
                case "memory":
                    displayTopMemory(limit != null ? limit : 10);
                    return;

                case "kill":
                    if (parts.length < 3) {
                        System.out.println("Usage: process kill <PID>");
                        return;
                    }
                    int pid = Integer.parseInt(parts[2]);
                    killProcess(pid);
                    return;

                default:
                    System.out.println("✗ Sous-commande inconnue: " + action);
                    displayProcessHelp();
            }
        } catch (IOException e) {
            System.err.println("✗ Erreur processus: " + e.getMessage());
        }
    }

    private void displayProcessList(int limit) throws IOException {
        System.out.println("\n→ Récupération de la liste des processus...");
        ProcessInfo[] processes = client.getAllProcesses(limit);
        FormatUtils.displayProcesses(processes, "Liste (" + limit + ")");
    }

    private void displayTopGreedy(int limit) throws IOException {
        System.out.println("\n→ Récupération du top processus gourmands...");
        ProcessInfo[] processes = client.getTopGreedyProcesses(limit);
        FormatUtils.displayProcesses(processes, "Top Gourmands (" + limit + ")");
    }

    private void displayTopCpu(int limit) throws IOException {
        System.out.println("\n→ Récupération du top processus CPU...");
        ProcessInfo[] processes = client.getTopCpuProcesses(limit);
        FormatUtils.displayProcesses(processes, "Top CPU (" + limit + ")");
    }

    private void displayTopMemory(int limit) throws IOException {
        System.out.println("\n→ Récupération du top processus RAM...");
        ProcessInfo[] processes = client.getTopMemoryProcesses(limit);
        FormatUtils.displayProcesses(processes, "Top RAM (" + limit + ")");
    }

    private void killProcess(int pid) throws IOException {
        System.out.println("\n→ Arrêt du processus PID " + pid + "...");
        KillResult result = client.killProcess(pid);
        FormatUtils.displayKillResult(result);
    }

    private void displayProcessHelp() {
        System.out.println("\nCommandes processus:");
        System.out.println("  process list [limit]     - Liste des processus (défaut 50, 0=tous)");
        System.out.println("  process greedy [limit]   - Top gourmands CPU+RAM (défaut 10)");
        System.out.println("  process cpu [limit]      - Top CPU (défaut 10)");
        System.out.println("  process ram [limit]      - Top RAM (défaut 10)");
        System.out.println("  process kill <pid>       - Arrêter un processus");
    }

    /**
     * Démarre le rafraîchissement automatique
     */
    private void startAutoRefresh(int intervalSeconds) {
        stopAutoRefresh();

        String modeLabel;
        switch (autoRefreshMode) {
            case SYSTEM:
                modeLabel = "SYSTEM";
                break;
            case NETWORK:
                modeLabel = "NETWORK";
                break;
            case COMPLETE:
            default:
                modeLabel = "STATS";
                break;
        }

        System.out.println("✓ Rafraîchissement automatique activé (" + modeLabel + ", toutes les " +
                intervalSeconds + " secondes)");
        System.out.println("  Tapez 'stop' pour arrêter");

        autoRefreshTimer = new Timer();
        autoRefreshTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                clearScreen();
                switch (autoRefreshMode) {
                    case SYSTEM:
                        displaySystemStats();
                        break;
                    case NETWORK:
                        displayNetworkStats();
                        break;
                    case COMPLETE:
                    default:
                        displayCompleteStats();
                        break;
                }
            }
        }, 0, intervalSeconds * 1000L);
    }

    private void handleAutoCommand(String[] parts) {
        autoRefreshMode = AutoRefreshMode.COMPLETE;
        int intervalSeconds = 5;

        if (parts.length == 2) {
            if (isInteger(parts[1])) {
                intervalSeconds = Integer.parseInt(parts[1]);
            } else {
                autoRefreshMode = parseAutoMode(parts[1]);
            }
        } else if (parts.length >= 3) {
            autoRefreshMode = parseAutoMode(parts[1]);
            intervalSeconds = Integer.parseInt(parts[2]);
        }

        if (intervalSeconds <= 0) {
            throw new NumberFormatException("Intervalle invalide");
        }

        startAutoRefresh(intervalSeconds);
    }

    private AutoRefreshMode parseAutoMode(String mode) {
        String m = mode.toLowerCase();
        switch (m) {
            case "system":
            case "sys":
                return AutoRefreshMode.SYSTEM;
            case "network":
            case "net":
                return AutoRefreshMode.NETWORK;
            case "stats":
            case "get":
            case "all":
                return AutoRefreshMode.COMPLETE;
            default:
                throw new IllegalArgumentException("Mode auto inconnu: " + mode);
        }
    }

    private boolean isInteger(String value) {
        try {
            Integer.parseInt(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Arrête le rafraîchissement automatique
     */
    private void stopAutoRefresh() {
        if (autoRefreshTimer != null) {
            autoRefreshTimer.cancel();
            autoRefreshTimer = null;
            System.out.println("✓ Rafraîchissement automatique arrêté");
        }
    }

    private void displayServerHelp() {
        try {
            System.out.println("\n→ Aide du serveur:\n");
            System.out.println(client.getHelp());
        } catch (IOException e) {
            System.err.println("✗ Erreur lors de la récupération de l'aide: " + e.getMessage());
        }
    }

    private void sendRawCommand(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: raw <COMMANDE_SERVEUR>");
            System.out.println("Exemple: raw GET_STATS");
            return;
        }

        StringBuilder command = new StringBuilder();
        for (int i = 1; i < parts.length; i++) {
            if (i > 1) command.append(' ');
            command.append(parts[i]);
        }

        try {
            String response = client.sendCommand(command.toString());
            System.out.println("\n" + response);
        } catch (IOException e) {
            System.err.println("✗ Erreur lors de l'envoi de la commande: " + e.getMessage());
        }
    }

    /**
     * Teste la connexion avec le serveur
     */
    private void testConnection() {
        System.out.print("→ Test de connexion... ");
        if (client.ping()) {
            System.out.println("✓ OK");
        } else {
            System.out.println("✗ ÉCHEC");
        }
    }

    /**
     * Efface l'écran
     */
    private void clearScreen() {
        try {
            if (System.getProperty("os.name").contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {
            // Si échec, afficher des lignes vides
            for (int i = 0; i < 50; i++) {
                System.out.println();
            }
        }
    }

    /**
     * Affiche la bannière de bienvenue
     */
    private void displayBanner() {
        System.out.println("\n╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║                                                           ║");
        System.out.println("║        PC MONITORING CLIENT - Informations Système       ║");
        System.out.println("║                     Version 1.0.0                         ║");
        System.out.println("║                                                           ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝");
    }

    /**
     * Affiche l'aide
     */
    private void displayHelp() {
        System.out.println("\n╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║                   COMMANDES DISPONIBLES                   ║");
        System.out.println("╠═══════════════════════════════════════════════════════════╣");
        System.out.println("║ stats, get, all     - Afficher stats (système + réseau)  ║");
        System.out.println("║ system              - Afficher stats système uniquement  ║");
        System.out.println("║ network             - Afficher stats réseau uniquement   ║");
        System.out.println("║ interfaces          - Lister interfaces réseau           ║");
        System.out.println("║ process ...         - Commandes processus (help)         ║");
        System.out.println("║ auto [mode] [sec]   - Auto (modes: stats|system|network) ║");
        System.out.println("║ stop                - Arrêter le rafraîchissement auto   ║");
        System.out.println("║ ping                - Tester la connexion serveur        ║");
        System.out.println("║ serverhelp          - Afficher l'aide du serveur         ║");
        System.out.println("║ raw <cmd>           - Envoyer une commande brute         ║");
        System.out.println("║ clear, cls          - Effacer l'écran                    ║");
        System.out.println("║ help, ?             - Afficher cette aide                ║");
        System.out.println("║ exit, quit          - Quitter l'application              ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝");
    }

    /**
     * Quitte l'application
     */
    private void exit() {
        System.out.println("\n→ Fermeture de l'application...");
        stopAutoRefresh();
        client.disconnect();
        running = false;
        System.out.println("✓ Au revoir !");
    }
}
