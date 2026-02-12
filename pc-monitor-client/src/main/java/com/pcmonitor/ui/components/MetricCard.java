package com.pcmonitor.ui.components;

import com.pcmonitor.ui.DarkTheme;

import javax.swing.*;
import java.awt.*;

/**
 * Carte affichant une métrique (CPU, RAM, Disk, etc.)
 */
public class MetricCard extends JPanel {
    
    private final JLabel iconLabel;
    private final JLabel titleLabel;
    private final JLabel valueLabel;
    private final JLabel subtextLabel;
    private final JProgressBar progressBar;
    // private final Color accentColor;
    // private final Color borderColor;

    public MetricCard(String title, String icon, Color accentColor, Color borderColor) {
        // this.accentColor = accentColor;
        // this.borderColor = borderColor;
        
        setLayout(new BorderLayout(10, 10));
        setBackground(DarkTheme.CARD_BG);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 3, 0, 0, borderColor),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        // Header avec icône et titre
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        headerPanel.setOpaque(false);
        
        iconLabel = new JLabel(icon);
        iconLabel.setForeground(accentColor);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        
        titleLabel = new JLabel(title);
        titleLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        titleLabel.setFont(DarkTheme.FONT_METRIC_LABEL);
        
        headerPanel.add(iconLabel);
        headerPanel.add(titleLabel);
        
        // Valeur principale
        valueLabel = new JLabel("--");
        valueLabel.setForeground(DarkTheme.TEXT_PRIMARY);
        valueLabel.setFont(DarkTheme.FONT_METRIC_VALUE);
        
        // Sous-texte
        subtextLabel = new JLabel(" ");
        subtextLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        subtextLabel.setFont(DarkTheme.FONT_SMALL);
        
        // Barre de progression
        progressBar = new JProgressBar(0, 100);
        progressBar.setPreferredSize(new Dimension(0, 8));
        progressBar.setBackground(DarkTheme.BACKGROUND);
        progressBar.setForeground(accentColor);
        progressBar.setBorderPainted(false);
        progressBar.setStringPainted(false);
        
        // Centre avec valeur
        JPanel centerPanel = new JPanel(new BorderLayout(0, 5));
        centerPanel.setOpaque(false);
        centerPanel.add(valueLabel, BorderLayout.CENTER);
        centerPanel.add(subtextLabel, BorderLayout.SOUTH);
        
        // Layout principal
        add(headerPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(progressBar, BorderLayout.SOUTH);
    }

    public void updateValue(String value, String subtext, int percentage) {
        valueLabel.setText(value);
        subtextLabel.setText(subtext);
        progressBar.setValue(percentage);
    }
    
    public void updateValue(String value, String subtext) {
        valueLabel.setText(value);
        subtextLabel.setText(subtext);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Fond avec coins arrondis
        g2d.setColor(getBackground());
        g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        
        g2d.dispose();
    }
}