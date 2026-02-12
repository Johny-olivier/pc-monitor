package com.pcmonitor;

import com.pcmonitor.client.MonitoringClient;
import com.pcmonitor.ui.MainFrame;
import com.pcmonitor.ui.dialogs.ServerSelectionDialog;
import com.pcmonitor.ui.models.ServerEndpoint;

import javax.swing.*;

/**
 * Point d'entrée de l'application avec interface graphique
 */
public class UIApplication {
    
    public static void main(String[] args) {
        // Lancer l'interface graphique dans le thread EDT
        SwingUtilities.invokeLater(() -> {
            try {
                ServerEndpoint endpoint = ServerSelectionDialog.showDialog(null);
                if (endpoint == null || !endpoint.isValid()) {
                    System.exit(0);
                    return;
                }

                // Création du client
                MonitoringClient client = new MonitoringClient(endpoint.getHost(), endpoint.getPort());
                
                // Création de la fenêtre principale
                MainFrame frame = new MainFrame(client);
                
                // Gestion de la fermeture
                frame.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        frame.shutdown();
                        System.exit(0);
                    }
                });
                
                // Affichage de la fenêtre
                frame.setVisible(true);
                
                // Démarrage de la connexion
                frame.start();
                
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(
                    null,
                    "Erreur lors du démarrage de l'application:\n" + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
                );
                System.exit(1);
            }
        });
    }
}
