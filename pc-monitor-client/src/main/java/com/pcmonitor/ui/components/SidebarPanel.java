package com.pcmonitor.ui.components;

import com.pcmonitor.ui.DarkTheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Barre latérale de navigation
 */
public class SidebarPanel extends JPanel {
    
    private final ButtonGroup buttonGroup;
    private final Runnable onDashboardClick;
    private final Runnable onSystemClick;
    private final Runnable onNetworkClick;
    private final Runnable onProcessClick;

    public SidebarPanel(Runnable onDashboardClick, Runnable onSystemClick, Runnable onNetworkClick, Runnable onProcessClick) {
        this.onDashboardClick = onDashboardClick;
        this.onSystemClick = onSystemClick;
        this.onNetworkClick = onNetworkClick;
        this.onProcessClick = onProcessClick;
        this.buttonGroup = new ButtonGroup();
        
        setLayout(new BorderLayout());
        setBackground(DarkTheme.SIDEBAR);
        setPreferredSize(new Dimension(DarkTheme.SIDEBAR_WIDTH, 0));
        
        // Header
        JPanel headerPanel = createHeader();
        
        // Menu
        JPanel menuPanel = createMenu();
        
        // Footer avec statut
        JPanel footerPanel = createFooter();
        
        add(headerPanel, BorderLayout.NORTH);
        add(menuPanel, BorderLayout.CENTER);
        add(footerPanel, BorderLayout.SOUTH);
    }

    private JPanel createHeader() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(DarkTheme.SIDEBAR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Logo/Icône
        JLabel iconLabel = new JLabel("💻");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        
        // Titre
        JLabel titleLabel = new JLabel("PC Monitor");
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        
        JPanel textPanel = new JPanel(new BorderLayout());
        textPanel.setOpaque(false);
        textPanel.add(titleLabel, BorderLayout.CENTER);
        
        panel.add(iconLabel, BorderLayout.WEST);
        panel.add(textPanel, BorderLayout.CENTER);
        
        return panel;
    }

    private JPanel createMenu() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(DarkTheme.SIDEBAR);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        // Section titre
        JLabel sectionLabel = new JLabel("NAVIGATION");
        sectionLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        sectionLabel.setFont(DarkTheme.FONT_SMALL);
        sectionLabel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        panel.add(sectionLabel);
        
        // Boutons de menu
        SidebarButton dashboardBtn = new SidebarButton("📊 Tableau de bord", true);
        dashboardBtn.addActionListener(e -> {
            if (onDashboardClick != null) onDashboardClick.run();
        });
        
        SidebarButton systemBtn = new SidebarButton("💻 Système", false);
        systemBtn.addActionListener(e -> {
            if (onSystemClick != null) onSystemClick.run();
        });

        SidebarButton networkBtn = new SidebarButton("📡 Réseau", false);
        networkBtn.addActionListener(e -> {
            if (onNetworkClick != null) onNetworkClick.run();
        });

        SidebarButton processBtn = new SidebarButton("⚙️ Processus", false);
        processBtn.addActionListener(e -> {
            if (onProcessClick != null) onProcessClick.run();
        });

        buttonGroup.add(dashboardBtn);
        buttonGroup.add(systemBtn);
        buttonGroup.add(networkBtn);
        buttonGroup.add(processBtn);
        
        panel.add(dashboardBtn);
        panel.add(systemBtn);
        panel.add(networkBtn);
        panel.add(processBtn);
        
        // Sélectionner dashboard par défaut
        dashboardBtn.setSelected(true);
        
        return panel;
    }

    private JPanel createFooter() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(DarkTheme.SIDEBAR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Statut de connexion
        JLabel statusLabel = new JLabel("● Connecté");
        statusLabel.setForeground(DarkTheme.SUCCESS);
        statusLabel.setFont(DarkTheme.FONT_SMALL);
        
        panel.add(statusLabel, BorderLayout.CENTER);
        
        return panel;
    }

    /**
     * Bouton de menu personnalisé
     */
    private class SidebarButton extends JToggleButton {
        private boolean hovered = false;

        public SidebarButton(String text, boolean selected) {
            super(text);
            setSelected(selected);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setForeground(DarkTheme.TEXT_SECONDARY);
            setFont(DarkTheme.FONT_NORMAL);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
            
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            if (isSelected()) {
                g2d.setColor(new Color(59, 130, 246, 20));
                g2d.fillRoundRect(10, 2, getWidth() - 20, getHeight() - 4, 8, 8);
                
                g2d.setColor(DarkTheme.ACCENT_BLUE);
                g2d.fillRoundRect(10, 2, 3, getHeight() - 4, 3, 3);
                
                setForeground(DarkTheme.TEXT_PRIMARY);
            } else if (hovered) {
                g2d.setColor(new Color(255, 255, 255, 10));
                g2d.fillRoundRect(10, 2, getWidth() - 20, getHeight() - 4, 8, 8);
                setForeground(DarkTheme.TEXT_PRIMARY);
            } else {
                setForeground(DarkTheme.TEXT_SECONDARY);
            }
            
            g2d.dispose();
            super.paintComponent(g);
        }
    }
}
