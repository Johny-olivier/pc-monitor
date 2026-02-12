package com.pcmonitor.ui;

import java.awt.Color;
import java.awt.Font;

/**
 * Thème sombre moderne pour l'interface
 */
public class DarkTheme {
    
    // Couleurs principales
    public static final Color BACKGROUND = new Color(15, 23, 42);          // Bleu très foncé
    public static final Color SIDEBAR = new Color(30, 41, 59);             // Bleu foncé
    public static final Color CARD_BG = new Color(30, 41, 59);             // Fond des cartes
    public static final Color CARD_BORDER = new Color(51, 65, 85);         // Bordure des cartes
    
    // Couleurs de texte
    public static final Color TEXT_PRIMARY = new Color(241, 245, 249);     // Blanc cassé
    public static final Color TEXT_SECONDARY = new Color(148, 163, 184);   // Gris clair
    public static final Color TEXT_ACCENT = new Color(96, 165, 250);       // Bleu clair
    
    // Couleurs des métriques
    public static final Color CPU_COLOR = new Color(59, 130, 246);         // Bleu
    public static final Color RAM_COLOR = new Color(34, 197, 94);          // Vert
    public static final Color DISK_COLOR = new Color(249, 115, 22);        // Orange
    public static final Color NETWORK_DOWN_COLOR = new Color(34, 197, 94); // Vert
    public static final Color NETWORK_UP_COLOR = new Color(249, 115, 22);  // Orange
    
    // Couleurs d'accent
    public static final Color ACCENT_BLUE = new Color(59, 130, 246);
    public static final Color ACCENT_GREEN = new Color(34, 197, 94);
    public static final Color ACCENT_CYAN = new Color(6, 182, 212);
    public static final Color SUCCESS = new Color(34, 197, 94);
    public static final Color ERROR = new Color(239, 68, 68);
    
    // Couleurs de bordure
    public static final Color BORDER_LEFT_BLUE = new Color(59, 130, 246);
    public static final Color BORDER_LEFT_GREEN = new Color(34, 197, 94);
    public static final Color BORDER_LEFT_ORANGE = new Color(249, 115, 22);
    public static final Color BORDER_LEFT_CYAN = new Color(6, 182, 212);
    
    // Fonts
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_METRIC_VALUE = new Font("Segoe UI", Font.BOLD, 32);
    public static final Font FONT_METRIC_LABEL = new Font("Segoe UI", Font.PLAIN, 12);
    
    // Dimensions
    public static final int SIDEBAR_WIDTH = 240;
    public static final int CARD_PADDING = 20;
    public static final int CARD_RADIUS = 8;
    public static final int BORDER_WIDTH = 3;
}