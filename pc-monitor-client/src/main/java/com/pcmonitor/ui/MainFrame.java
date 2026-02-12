package com.pcmonitor.ui;

import com.pcmonitor.client.MonitoringClient;
import com.pcmonitor.models.CompleteStats;
import com.pcmonitor.ui.components.SidebarPanel;
import com.pcmonitor.ui.panels.DashboardPanel;
import com.pcmonitor.ui.panels.NetworkPanel;
import com.pcmonitor.ui.panels.ProcessPanel;
import com.pcmonitor.ui.panels.SystemPanel;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

/**
 * Fenêtre principale de l'application UI
 */
public class MainFrame extends JFrame {
    
    private final MonitoringClient client;
    private final CardLayout cardLayout;
    private final JPanel contentPanel;
    
    private DashboardPanel dashboardPanel;
    private SystemPanel systemPanel;
    private NetworkPanel networkPanel;
    private ProcessPanel processPanel;
    
    private Timer updateTimer;
    private boolean connected = false;

    public MainFrame(MonitoringClient client) {
        this.client = client;
        
        setTitle("PC Monitor - Surveillance Système + Réseau + Processus");
        setSize(1400, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Layout principal
        setLayout(new BorderLayout());
        getContentPane().setBackground(DarkTheme.BACKGROUND);
        
        // Sidebar
        SidebarPanel sidebar = new SidebarPanel(
            this::showDashboard,
            this::showSystem,
            this::showNetwork,
            this::showProcesses
        );
        
        // Content area avec CardLayout
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(DarkTheme.BACKGROUND);
        
        dashboardPanel = new DashboardPanel();
        systemPanel = new SystemPanel();
        networkPanel = new NetworkPanel();
        processPanel = new ProcessPanel(client);
        
        contentPanel.add(dashboardPanel, "dashboard");
        contentPanel.add(systemPanel, "system");
        contentPanel.add(networkPanel, "network");
        contentPanel.add(processPanel, "processes");
        
        // Ajout des composants
        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
        
        // Afficher le dashboard par défaut
        showDashboard();
    }

    /**
     * Démarre la connexion et le rafraîchissement automatique
     */
    public void start() {
        // Connexion au serveur
        JDialog connectDialog = createConnectingDialog();
        
        // Connexion en arrière-plan
        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                System.out.println("Tentative de connexion à " + client.getHost() + ":" + client.getPort());
                return client.connect();
            }
            
            @Override
            protected void done() {
                // Fermer le dialogue
                connectDialog.setVisible(false);
                connectDialog.dispose();
                
                try {
                    connected = get();
                    if (connected) {
                        System.out.println("Connexion établie avec succès!");
                        startAutoRefresh(2000); // Rafraîchir toutes les 2 secondes
                        JOptionPane.showMessageDialog(
                            MainFrame.this,
                            "Connexion établie avec succès!",
                            "Connecté",
                            JOptionPane.INFORMATION_MESSAGE
                        );
                    } else {
                        System.err.println("Échec de connexion");
                        showConnectionError();
                    }
                } catch (Exception e) {
                    System.err.println("Erreur lors de la connexion: " + e.getMessage());
                    e.printStackTrace();
                    showConnectionError();
                }
            }
        };
        
        // Démarrer le worker puis afficher le dialogue
        worker.execute();
        connectDialog.setVisible(true);
    }

    private JDialog createConnectingDialog() {
        JDialog dialog = new JDialog(this, "Connexion en cours...", false); // Non-modal
        dialog.setLayout(new BorderLayout(20, 20));
        dialog.getContentPane().setBackground(DarkTheme.BACKGROUND);
        
        JLabel label = new JLabel("Connexion au serveur " + client.getHost() + ":" + client.getPort() + "...");
        label.setForeground(DarkTheme.TEXT_PRIMARY);
        label.setFont(DarkTheme.FONT_NORMAL);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        
        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setBackground(DarkTheme.BACKGROUND);
        progressBar.setForeground(DarkTheme.ACCENT_BLUE);
        
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(DarkTheme.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        panel.add(label, BorderLayout.CENTER);
        panel.add(progressBar, BorderLayout.SOUTH);
        
        dialog.add(panel);
        dialog.setSize(400, 150);
        dialog.setLocationRelativeTo(this);
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        
        return dialog;
    }

    private void showConnectionError() {
        JOptionPane.showMessageDialog(
            this,
            "Impossible de se connecter au serveur.\n" +
            "Assurez-vous que le serveur est démarré sur " + client.getHost() + ":" + client.getPort(),
            "Erreur de connexion",
            JOptionPane.ERROR_MESSAGE
        );
        System.exit(1);
    }

    private void startAutoRefresh(int intervalMs) {
        if (updateTimer != null) {
            updateTimer.stop();
        }
        
        updateTimer = new Timer(intervalMs, e -> updateData());
        updateTimer.start();
        
        // Première mise à jour immédiate
        updateData();
    }

    private void updateData() {
        if (!connected) return;
        
        SwingWorker<CompleteStats, Void> worker = new SwingWorker<>() {
            @Override
            protected CompleteStats doInBackground() {
                try {
                    return client.getCompleteStats();
                } catch (IOException e) {
                    System.err.println("Erreur lors de la récupération des stats: " + e.getMessage());
                    return null;
                }
            }
            
            @Override
            protected void done() {
                try {
                    CompleteStats stats = get();
                    if (stats != null) {
                        dashboardPanel.updateStats(stats);
                        systemPanel.updateStats(stats);
                        networkPanel.updateStats(stats);
                    }
                } catch (Exception e) {
                    System.err.println("Erreur lors de la mise à jour UI: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void showDashboard() {
        processPanel.setPanelActive(false);
        cardLayout.show(contentPanel, "dashboard");
    }

    private void showSystem() {
        processPanel.setPanelActive(false);
        cardLayout.show(contentPanel, "system");
    }

    private void showNetwork() {
        processPanel.setPanelActive(false);
        cardLayout.show(contentPanel, "network");
    }

    private void showProcesses() {
        cardLayout.show(contentPanel, "processes");
        processPanel.setPanelActive(true);
        processPanel.refresh(true);
    }

    /**
     * Arrête le rafraîchissement et ferme la connexion
     */
    public void shutdown() {
        if (updateTimer != null) {
            updateTimer.stop();
        }
        if (processPanel != null) {
            processPanel.setPanelActive(false);
        }
        if (client != null) {
            client.disconnect();
        }
    }
}
