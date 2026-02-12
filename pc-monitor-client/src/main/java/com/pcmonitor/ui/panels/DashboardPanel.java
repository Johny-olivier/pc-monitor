package com.pcmonitor.ui.panels;

import com.pcmonitor.models.CompleteStats;
import com.pcmonitor.models.SystemStats;
import com.pcmonitor.ui.DarkTheme;
import com.pcmonitor.ui.components.MetricCard;
import com.pcmonitor.utils.FormatUtils;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.time.Second;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;

import javax.swing.*;
import java.awt.*;
import java.util.Date;

/**
 * Panneau principal du dashboard avec graphiques
 */
public class DashboardPanel extends JPanel {
    
    private MetricCard cpuCard;
    private MetricCard ramCard;
    private MetricCard diskCard;
    private MetricCard networkCard;
    
    private TimeSeries cpuSeries;
    private TimeSeries ramSeries;
    private ChartPanel cpuChartPanel;
    private ChartPanel ramChartPanel;
    
    private int dataPointCount = 0;
    private static final int MAX_DATA_POINTS = 60; // 1 minute à 1 sec par point
    private double maxTotalNetworkRate = 1.0; // bytes/sec (pour progress bar relative)

    public DashboardPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(DarkTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Header
        JPanel headerPanel = createHeader();
        
        // Cartes de métriques
        JPanel metricsPanel = createMetricsPanel();
        
        // Graphiques
        JPanel chartsPanel = createChartsPanel();
        
        // Layout principal
        JPanel contentPanel = new JPanel(new BorderLayout(20, 20));
        contentPanel.setOpaque(false);
        contentPanel.add(metricsPanel, BorderLayout.NORTH);
        contentPanel.add(chartsPanel, BorderLayout.CENTER);
        
        add(headerPanel, BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        JLabel titleLabel = new JLabel("Surveillance PC");
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);
        titleLabel.setFont(DarkTheme.FONT_TITLE);
        
        JLabel subtitleLabel = new JLabel("Dernière MAJ: --");
        subtitleLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        subtitleLabel.setFont(DarkTheme.FONT_SUBTITLE);
        
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(subtitleLabel);
        
        panel.add(textPanel, BorderLayout.WEST);
        
        return panel;
    }

    private JPanel createMetricsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 15, 0));
        panel.setOpaque(false);
        
        cpuCard = new MetricCard("CPU", "🔧", DarkTheme.CPU_COLOR, DarkTheme.BORDER_LEFT_BLUE);
        ramCard = new MetricCard("RAM", "🧠", DarkTheme.RAM_COLOR, DarkTheme.BORDER_LEFT_GREEN);
        diskCard = new MetricCard("Disque", "💾", DarkTheme.DISK_COLOR, DarkTheme.BORDER_LEFT_ORANGE);
        networkCard = new MetricCard("Réseau", "📡", DarkTheme.ACCENT_CYAN, DarkTheme.BORDER_LEFT_CYAN);
        
        panel.add(cpuCard);
        panel.add(ramCard);
        panel.add(diskCard);
        panel.add(networkCard);
        
        return panel;
    }

    private JPanel createChartsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 15));
        panel.setOpaque(false);
        
        // Graphique CPU
        cpuSeries = new TimeSeries("CPU");
        TimeSeriesCollection cpuDataset = new TimeSeriesCollection(cpuSeries);
        JFreeChart cpuChart = createChart("Utilisation CPU", cpuDataset, DarkTheme.CPU_COLOR);
        cpuChartPanel = new ChartPanel(cpuChart);
        styleChartPanel(cpuChartPanel);
        
        // Graphique RAM
        ramSeries = new TimeSeries("RAM");
        TimeSeriesCollection ramDataset = new TimeSeriesCollection(ramSeries);
        JFreeChart ramChart = createChart("Utilisation RAM", ramDataset, DarkTheme.RAM_COLOR);
        ramChartPanel = new ChartPanel(ramChart);
        styleChartPanel(ramChartPanel);
        
        panel.add(createChartCard("Utilisation CPU", cpuChartPanel));
        panel.add(createChartCard("Utilisation RAM", ramChartPanel));
        
        return panel;
    }

    private JPanel createChartCard(String title, ChartPanel chartPanel) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(DarkTheme.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DarkTheme.CARD_BORDER, 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);
        titleLabel.setFont(DarkTheme.FONT_HEADING);
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(chartPanel, BorderLayout.CENTER);
        
        return card;
    }

    private JFreeChart createChart(String title, TimeSeriesCollection dataset, Color color) {
        JFreeChart chart = ChartFactory.createTimeSeriesChart(
            null, // Pas de titre (on l'ajoute dans la carte)
            "Temps",
            "Utilisation (%)",
            dataset,
            false, // Pas de légende
            false,
            false
        );
        
        // Thème sombre
        chart.setBackgroundPaint(DarkTheme.CARD_BG);
        
        XYPlot plot = chart.getXYPlot();
        plot.setBackgroundPaint(DarkTheme.BACKGROUND);
        plot.setDomainGridlinePaint(DarkTheme.CARD_BORDER);
        plot.setRangeGridlinePaint(DarkTheme.CARD_BORDER);
        plot.setOutlinePaint(DarkTheme.CARD_BORDER);
        
        // Axes
        plot.getDomainAxis().setLabelPaint(DarkTheme.TEXT_SECONDARY);
        plot.getDomainAxis().setTickLabelPaint(DarkTheme.TEXT_SECONDARY);
        plot.getRangeAxis().setLabelPaint(DarkTheme.TEXT_SECONDARY);
        plot.getRangeAxis().setTickLabelPaint(DarkTheme.TEXT_SECONDARY);
        plot.getRangeAxis().setRange(0, 100);
        
        // Ligne
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer(true, false);
        renderer.setSeriesPaint(0, color);
        renderer.setSeriesStroke(0, new BasicStroke(2.5f));
        plot.setRenderer(renderer);
        
        return chart;
    }

    private void styleChartPanel(ChartPanel chartPanel) {
        chartPanel.setBackground(DarkTheme.CARD_BG);
        chartPanel.setBorder(null);
        chartPanel.setPreferredSize(new Dimension(0, 200));
    }

    /**
     * Met à jour le dashboard avec de nouvelles statistiques
     */
    public void updateStats(SystemStats stats) {
        if (stats == null) return;
        
        // Mise à jour des cartes
        cpuCard.updateValue(
            String.format("%.1f%%", stats.getCpuUsagePercent()),
            stats.getCpuCores() + " cœurs",
            (int) stats.getCpuUsagePercent()
        );
        
        ramCard.updateValue(
            FormatUtils.formatBytes(stats.getUsedMemory()),
            "/ " + FormatUtils.formatBytes(stats.getTotalMemory()),
            (int) stats.getMemoryUsagePercent()
        );
        
        diskCard.updateValue(
            FormatUtils.formatBytes(stats.getUsedDiskSpace()),
            "/ " + FormatUtils.formatBytes(stats.getTotalDiskSpace()),
            (int) stats.getDiskUsagePercent()
        );
        
        if (stats instanceof CompleteStats) {
            CompleteStats completeStats = (CompleteStats) stats;

            double incoming = Math.max(0.0, completeStats.getIncomingRate());
            double outgoing = Math.max(0.0, completeStats.getOutgoingRate());
            double total = incoming + outgoing;

            maxTotalNetworkRate = Math.max(maxTotalNetworkRate, total);
            int percent = (int) Math.round(Math.min(100.0, (total / maxTotalNetworkRate) * 100.0));

            networkCard.updateValue(
                "↓ " + FormatUtils.formatRate(incoming),
                "↑ " + FormatUtils.formatRate(outgoing),
                percent
            );
        } else {
            networkCard.updateValue("--", "Non disponible", 0);
        }
        
        // Mise à jour des graphiques
        Second now = new Second(new Date());
        
        try {
            if (dataPointCount >= MAX_DATA_POINTS) {
                cpuSeries.delete(0, 0);
                ramSeries.delete(0, 0);
            }
            
            cpuSeries.add(now, stats.getCpuUsagePercent());
            ramSeries.add(now, stats.getMemoryUsagePercent());
            dataPointCount++;
            
        } catch (Exception e) {
            System.err.println("Erreur lors de la mise à jour des graphiques: " + e.getMessage());
        }
    }

    /**
     * Réinitialise les graphiques
     */
    public void clearCharts() {
        cpuSeries.clear();
        ramSeries.clear();
        dataPointCount = 0;
    }
}
