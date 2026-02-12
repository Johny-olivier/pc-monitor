package com.pcmonitor.ui.panels;

import com.pcmonitor.models.CompleteStats;
import com.pcmonitor.models.network.NetworkInterfaceInfo;
import com.pcmonitor.ui.DarkTheme;
import com.pcmonitor.utils.FormatUtils;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYAreaRenderer;
import org.jfree.data.time.Second;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Panneau affichant les informations réseau détaillées
 */
public class NetworkPanel extends JPanel {

    private JLabel lastUpdateLabel;

    private JLabel ipValue;
    private JLabel activeInterfaceValue;
    private JLabel activeInterfaceStatus;

    private JLabel downloadValueLabel;
    private JLabel downloadUnitLabel;
    private JLabel uploadValueLabel;
    private JLabel uploadUnitLabel;
    private JLabel totalRxValueLabel;
    private JLabel totalRxUnitLabel;
    private JLabel totalTxValueLabel;
    private JLabel totalTxUnitLabel;

    private JLabel inboundCurrentValue;
    private JLabel inboundTotalValue;
    private JLabel inboundPeakValue;
    private JLabel outboundCurrentValue;
    private JLabel outboundTotalValue;
    private JLabel outboundPeakValue;

    private double peakIncomingRate = 0.0; // bytes/sec
    private double peakOutgoingRate = 0.0; // bytes/sec

    private long previousInterfacesTimestamp = -1L;
    private final Map<String, Long> previousInterfaceTotalBytes = new HashMap<>();

    private TimeSeries incomingSeries;
    private TimeSeries outgoingSeries;
    private int dataPointCount = 0;
    private static final int MAX_DATA_POINTS = 60;

    private InterfaceTableModel interfaceTableModel;

    public NetworkPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(DarkTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(createHeader(), BorderLayout.NORTH);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);

        contentPanel.add(createSummarySection());
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(createChartCard());
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(createTrafficCards());
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(createInterfacesCard());

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(DarkTheme.BACKGROUND);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel titleLabel = new JLabel("Réseau");
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);
        titleLabel.setFont(DarkTheme.FONT_TITLE);

        JLabel subtitleLabel = new JLabel("Débits et interfaces en temps réel");
        subtitleLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        subtitleLabel.setFont(DarkTheme.FONT_SUBTITLE);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(subtitleLabel);

        panel.add(textPanel, BorderLayout.WEST);

        lastUpdateLabel = new JLabel("Dernière MAJ: --");
        lastUpdateLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        lastUpdateLabel.setFont(DarkTheme.FONT_SMALL);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightPanel.setOpaque(false);
        rightPanel.add(lastUpdateLabel);
        panel.add(rightPanel, BorderLayout.EAST);

        return panel;
    }

    private JPanel createSummarySection() {
        JPanel wrapper = new JPanel();
        wrapper.setOpaque(false);
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));

        // Ligne 1 : IP + interface active
        JPanel topRow = new JPanel(new GridLayout(1, 2, 15, 0));
        topRow.setOpaque(false);

        ipValue = createValueLabel("--", 22);
        JPanel ipCard = createWideInfoCard(
                "🌐",
                "Adresse IP locale",
                DarkTheme.ACCENT_BLUE,
                DarkTheme.BORDER_LEFT_BLUE,
                ipValue,
                null
        );

        activeInterfaceValue = createValueLabel("--", 22);
        activeInterfaceStatus = createSubtitleLabel("Non disponible", DarkTheme.TEXT_SECONDARY);
        JPanel activeInterfaceCard = createWideInfoCard(
                "🖧",
                "Interface active",
                DarkTheme.ACCENT_CYAN,
                DarkTheme.BORDER_LEFT_CYAN,
                activeInterfaceValue,
                activeInterfaceStatus
        );

        topRow.add(ipCard);
        topRow.add(activeInterfaceCard);

        // Ligne 2 : download / upload / total reçu / total envoyé
        JPanel metricsRow = new JPanel(new GridLayout(1, 4, 15, 0));
        metricsRow.setOpaque(false);

        downloadValueLabel = createValueLabel("--", 26);
        downloadUnitLabel = createUnitLabel("");
        JPanel downloadCard = createMetricTile(
                "⬇️",
                "Téléchargement",
                DarkTheme.NETWORK_DOWN_COLOR,
                DarkTheme.NETWORK_DOWN_COLOR,
                downloadValueLabel,
                downloadUnitLabel
        );

        uploadValueLabel = createValueLabel("--", 26);
        uploadUnitLabel = createUnitLabel("");
        JPanel uploadCard = createMetricTile(
                "⬆️",
                "Envoi",
                DarkTheme.NETWORK_UP_COLOR,
                DarkTheme.NETWORK_UP_COLOR,
                uploadValueLabel,
                uploadUnitLabel
        );

        totalRxValueLabel = createValueLabel("--", 24);
        totalRxUnitLabel = createUnitLabel("");
        JPanel totalRxCard = createMetricTile(
                "📥",
                "Total reçu",
                DarkTheme.NETWORK_DOWN_COLOR,
                DarkTheme.NETWORK_DOWN_COLOR,
                totalRxValueLabel,
                totalRxUnitLabel
        );

        totalTxValueLabel = createValueLabel("--", 24);
        totalTxUnitLabel = createUnitLabel("");
        JPanel totalTxCard = createMetricTile(
                "📤",
                "Total envoyé",
                DarkTheme.NETWORK_UP_COLOR,
                DarkTheme.NETWORK_UP_COLOR,
                totalTxValueLabel,
                totalTxUnitLabel
        );

        metricsRow.add(downloadCard);
        metricsRow.add(uploadCard);
        metricsRow.add(totalRxCard);
        metricsRow.add(totalTxCard);

        wrapper.add(topRow);
        wrapper.add(Box.createVerticalStrut(15));
        wrapper.add(metricsRow);

        return wrapper;
    }

    private JPanel createWideInfoCard(
            String icon,
            String title,
            Color iconColor,
            Color borderColor,
            JLabel valueLabel,
            JLabel subtitleLabel
    ) {
        JPanel card = createCardContainer(borderColor);
        card.setLayout(new BorderLayout(0, 10));

        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        headerPanel.setOpaque(false);

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setForeground(iconColor);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        titleLabel.setFont(DarkTheme.FONT_SMALL);

        headerPanel.add(iconLabel);
        headerPanel.add(titleLabel);

        JPanel valuePanel = new JPanel();
        valuePanel.setLayout(new BoxLayout(valuePanel, BoxLayout.Y_AXIS));
        valuePanel.setOpaque(false);

        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        valuePanel.add(valueLabel);

        if (subtitleLabel != null) {
            subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            valuePanel.add(Box.createVerticalStrut(6));
            valuePanel.add(subtitleLabel);
        }

        card.add(headerPanel, BorderLayout.NORTH);
        card.add(valuePanel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createMetricTile(
            String icon,
            String title,
            Color iconColor,
            Color borderColor,
            JLabel valueLabel,
            JLabel unitLabel
    ) {
        JPanel card = createCardContainer(borderColor);
        card.setLayout(new BorderLayout(0, 10));

        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        headerPanel.setOpaque(false);

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setForeground(iconColor);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        titleLabel.setFont(DarkTheme.FONT_SMALL);

        headerPanel.add(iconLabel);
        headerPanel.add(titleLabel);

        JPanel valuePanel = new JPanel();
        valuePanel.setLayout(new BoxLayout(valuePanel, BoxLayout.Y_AXIS));
        valuePanel.setOpaque(false);

        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        unitLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        valuePanel.add(valueLabel);
        valuePanel.add(Box.createVerticalStrut(4));
        valuePanel.add(unitLabel);

        card.add(headerPanel, BorderLayout.NORTH);
        card.add(valuePanel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createCardContainer(Color leftBorderColor) {
        JPanel card = new JPanel();
        card.setBackground(DarkTheme.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DarkTheme.CARD_BORDER, 1),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 3, 0, 0, leftBorderColor),
                        BorderFactory.createEmptyBorder(16, 16, 16, 16)
                )
        ));
        return card;
    }

    private JLabel createValueLabel(String value, int size) {
        JLabel label = new JLabel(value);
        label.setForeground(DarkTheme.TEXT_PRIMARY);
        label.setFont(new Font("Segoe UI", Font.BOLD, size));
        return label;
    }

    private JLabel createUnitLabel(String unit) {
        JLabel label = new JLabel(unit);
        label.setForeground(DarkTheme.TEXT_SECONDARY);
        label.setFont(DarkTheme.FONT_SMALL);
        return label;
    }

    private JLabel createSubtitleLabel(String value, Color color) {
        JLabel label = new JLabel(value);
        label.setForeground(color);
        label.setFont(DarkTheme.FONT_SMALL);
        return label;
    }

    private JPanel createChartCard() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(DarkTheme.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DarkTheme.CARD_BORDER, 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 340));

        JLabel titleLabel = new JLabel("Débit réseau");
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);
        titleLabel.setFont(DarkTheme.FONT_HEADING);

        incomingSeries = new TimeSeries("Download");
        outgoingSeries = new TimeSeries("Upload");
        TimeSeriesCollection dataset = new TimeSeriesCollection();
        dataset.addSeries(incomingSeries);
        dataset.addSeries(outgoingSeries);

        JFreeChart chart = ChartFactory.createTimeSeriesChart(
                null,
                "Temps",
                "Débit (KB/s)",
                dataset,
                true,
                false,
                false
        );

        chart.setBackgroundPaint(DarkTheme.CARD_BG);
        XYPlot plot = chart.getXYPlot();
        plot.setBackgroundPaint(DarkTheme.BACKGROUND);
        plot.setDomainGridlinePaint(DarkTheme.CARD_BORDER);
        plot.setRangeGridlinePaint(DarkTheme.CARD_BORDER);
        plot.setOutlinePaint(DarkTheme.CARD_BORDER);

        plot.getDomainAxis().setLabelPaint(DarkTheme.TEXT_SECONDARY);
        plot.getDomainAxis().setTickLabelPaint(DarkTheme.TEXT_SECONDARY);
        plot.getRangeAxis().setLabelPaint(DarkTheme.TEXT_SECONDARY);
        plot.getRangeAxis().setTickLabelPaint(DarkTheme.TEXT_SECONDARY);

        XYAreaRenderer renderer = new XYAreaRenderer(XYAreaRenderer.AREA);
        renderer.setOutline(true);
        renderer.setSeriesPaint(0, new Color(34, 197, 94, 70));
        renderer.setSeriesPaint(1, new Color(249, 115, 22, 70));
        renderer.setSeriesOutlinePaint(0, DarkTheme.NETWORK_DOWN_COLOR);
        renderer.setSeriesOutlinePaint(1, DarkTheme.NETWORK_UP_COLOR);
        renderer.setSeriesOutlineStroke(0, new BasicStroke(2.5f));
        renderer.setSeriesOutlineStroke(1, new BasicStroke(2.5f));
        plot.setRenderer(renderer);

        if (plot.getRangeAxis() instanceof NumberAxis) {
            NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
            rangeAxis.setAutoRangeIncludesZero(true);
        }

        if (chart.getLegend() != null) {
            chart.getLegend().setBackgroundPaint(DarkTheme.CARD_BG);
            chart.getLegend().setItemPaint(DarkTheme.TEXT_PRIMARY);
        }

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setBackground(DarkTheme.CARD_BG);
        chartPanel.setBorder(null);
        chartPanel.setPreferredSize(new Dimension(0, 260));

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(chartPanel, BorderLayout.CENTER);
        return card;
    }

    private JPanel createTrafficCards() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 15, 0));
        panel.setOpaque(false);

        JPanel inbound = createTrafficDetailCard(
                "⬇️",
                "Trafic entrant",
                DarkTheme.NETWORK_DOWN_COLOR
        );

        JPanel outbound = createTrafficDetailCard(
                "⬆️",
                "Trafic sortant",
                DarkTheme.NETWORK_UP_COLOR
        );

        panel.add(inbound);
        panel.add(outbound);

        return panel;
    }

    private JPanel createTrafficDetailCard(String icon, String title, Color borderColor) {
        JPanel card = createCardContainer(borderColor);
        card.setLayout(new BorderLayout(0, 12));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        header.setOpaque(false);

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setForeground(borderColor);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);
        titleLabel.setFont(DarkTheme.FONT_HEADING);

        header.add(iconLabel);
        header.add(titleLabel);

        JPanel grid = new JPanel(new GridLayout(3, 2, 10, 10));
        grid.setOpaque(false);

        JLabel currentLabel = createDetailLabel("Débit actuel");
        JLabel totalLabel = createDetailLabel("Volume total");
        JLabel peakLabel = createDetailLabel("Pic observé");

        JLabel currentValue = createDetailValue("--");
        JLabel totalValue = createDetailValue("--");
        JLabel peakValue = createDetailValue("--");

        if (title.toLowerCase().contains("entrant")) {
            inboundCurrentValue = currentValue;
            inboundTotalValue = totalValue;
            inboundPeakValue = peakValue;
        } else {
            outboundCurrentValue = currentValue;
            outboundTotalValue = totalValue;
            outboundPeakValue = peakValue;
        }

        grid.add(currentLabel);
        grid.add(currentValue);
        grid.add(totalLabel);
        grid.add(totalValue);
        grid.add(peakLabel);
        grid.add(peakValue);

        card.add(header, BorderLayout.NORTH);
        card.add(grid, BorderLayout.CENTER);

        return card;
    }

    private JLabel createDetailLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(DarkTheme.TEXT_SECONDARY);
        label.setFont(DarkTheme.FONT_SMALL);
        return label;
    }

    private JLabel createDetailValue(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(DarkTheme.TEXT_PRIMARY);
        label.setFont(DarkTheme.FONT_NORMAL);
        label.setHorizontalAlignment(SwingConstants.RIGHT);
        return label;
    }

    private JPanel createInterfacesCard() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(DarkTheme.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DarkTheme.CARD_BORDER, 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 420));

        JLabel titleLabel = new JLabel("Interfaces");
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);
        titleLabel.setFont(DarkTheme.FONT_HEADING);

        interfaceTableModel = new InterfaceTableModel();
        JTable table = new JTable(interfaceTableModel);
        styleTable(table);

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createLineBorder(DarkTheme.CARD_BORDER, 1));
        tableScroll.getViewport().setBackground(DarkTheme.BACKGROUND);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(tableScroll, BorderLayout.CENTER);

        return card;
    }

    private void styleTable(JTable table) {
        table.setFillsViewportHeight(true);
        table.setRowHeight(28);
        table.setBackground(DarkTheme.BACKGROUND);
        table.setForeground(DarkTheme.TEXT_PRIMARY);
        table.setGridColor(DarkTheme.CARD_BORDER);
        table.setFont(DarkTheme.FONT_NORMAL);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(59, 130, 246, 40));
        table.setSelectionForeground(DarkTheme.TEXT_PRIMARY);

        JTableHeader header = table.getTableHeader();
        header.setBackground(DarkTheme.CARD_BG);
        header.setForeground(DarkTheme.TEXT_PRIMARY);
        header.setFont(DarkTheme.FONT_SMALL);
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer leftRenderer = new DefaultTableCellRenderer();
        leftRenderer.setBackground(DarkTheme.BACKGROUND);
        leftRenderer.setForeground(DarkTheme.TEXT_PRIMARY);
        leftRenderer.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        leftRenderer.setOpaque(true);
        leftRenderer.setHorizontalAlignment(SwingConstants.LEFT);

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setBackground(DarkTheme.BACKGROUND);
        rightRenderer.setForeground(DarkTheme.TEXT_PRIMARY);
        rightRenderer.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        rightRenderer.setOpaque(true);
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);

        if (table.getColumnCount() > 0) {
            table.getColumnModel().getColumn(0).setCellRenderer(leftRenderer);
        }
        for (int i = 1; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(rightRenderer);
        }
    }

    public void updateStats(CompleteStats stats) {
        if (stats == null) return;

        ipValue.setText(safe(stats.getLocalIpAddress()));

        lastUpdateLabel.setText("Dernière MAJ: " + formatTime(stats.getTimestamp()));

        peakIncomingRate = Math.max(peakIncomingRate, Math.max(0.0, stats.getIncomingRate()));
        peakOutgoingRate = Math.max(peakOutgoingRate, Math.max(0.0, stats.getOutgoingRate()));

        updateActiveInterface(stats);

        ValueUnit download = splitValueUnit(FormatUtils.formatRate(stats.getIncomingRate()));
        downloadValueLabel.setText(download.value);
        downloadUnitLabel.setText(download.unit);

        ValueUnit upload = splitValueUnit(FormatUtils.formatRate(stats.getOutgoingRate()));
        uploadValueLabel.setText(upload.value);
        uploadUnitLabel.setText(upload.unit);

        ValueUnit totalRx = splitValueUnit(FormatUtils.formatBytes(stats.getTotalBytesReceived()));
        totalRxValueLabel.setText(totalRx.value);
        totalRxUnitLabel.setText(totalRx.unit);

        ValueUnit totalTx = splitValueUnit(FormatUtils.formatBytes(stats.getTotalBytesSent()));
        totalTxValueLabel.setText(totalTx.value);
        totalTxUnitLabel.setText(totalTx.unit);

        if (inboundCurrentValue != null) {
            inboundCurrentValue.setText(FormatUtils.formatRate(stats.getIncomingRate()));
            inboundTotalValue.setText(FormatUtils.formatBytes(stats.getTotalBytesReceived()));
            inboundPeakValue.setText(FormatUtils.formatRate(peakIncomingRate));
        }
        if (outboundCurrentValue != null) {
            outboundCurrentValue.setText(FormatUtils.formatRate(stats.getOutgoingRate()));
            outboundTotalValue.setText(FormatUtils.formatBytes(stats.getTotalBytesSent()));
            outboundPeakValue.setText(FormatUtils.formatRate(peakOutgoingRate));
        }

        addChartPoint(stats);

        List<NetworkInterfaceInfo> interfaces = stats.getInterfaces();
        interfaceTableModel.setInterfaces(interfaces != null ? interfaces : List.of());
    }

    private void addChartPoint(CompleteStats stats) {
        Second now = new Second(new Date());

        try {
            if (dataPointCount >= MAX_DATA_POINTS) {
                incomingSeries.delete(0, 0);
                outgoingSeries.delete(0, 0);
            }

            double incomingKbps = Math.max(0.0, stats.getIncomingRate()) / 1024.0;
            double outgoingKbps = Math.max(0.0, stats.getOutgoingRate()) / 1024.0;

            incomingSeries.add(now, incomingKbps);
            outgoingSeries.add(now, outgoingKbps);
            dataPointCount++;

        } catch (Exception e) {
            System.err.println("Erreur lors de la mise à jour du graphique réseau: " + e.getMessage());
        }
    }

    private void updateActiveInterface(CompleteStats stats) {
        List<NetworkInterfaceInfo> interfaces = stats.getInterfaces();
        if (interfaces == null || interfaces.isEmpty()) {
            activeInterfaceValue.setText("--");
            activeInterfaceStatus.setText("Non disponible");
            activeInterfaceStatus.setForeground(DarkTheme.TEXT_SECONDARY);
            return;
        }

        long timestamp = stats.getTimestamp();
        double seconds = -1.0;
        if (previousInterfacesTimestamp > 0 && timestamp > previousInterfacesTimestamp) {
            seconds = (timestamp - previousInterfacesTimestamp) / 1000.0;
        }

        String best = null;
        double bestRate = -1.0;

        for (NetworkInterfaceInfo iface : interfaces) {
            String name = iface.getName();
            if (name == null || name.isBlank()) continue;
            if (isIgnoredInterface(name)) continue;

            long totalBytes = safeAdd(iface.getBytesReceived(), iface.getBytesSent());
            Long prevTotal = previousInterfaceTotalBytes.get(name);
            if (prevTotal == null) continue;

            long delta = totalBytes - prevTotal;
            if (delta < 0) delta = 0;

            double rate = seconds > 0 ? (delta / seconds) : delta;
            if (rate > bestRate) {
                bestRate = rate;
                best = name;
            }
        }

        // Mise à jour des références pour le prochain calcul
        previousInterfaceTotalBytes.clear();
        for (NetworkInterfaceInfo iface : interfaces) {
            if (iface.getName() == null || iface.getName().isBlank()) continue;
            long totalBytes = safeAdd(iface.getBytesReceived(), iface.getBytesSent());
            previousInterfaceTotalBytes.put(iface.getName(), totalBytes);
        }
        previousInterfacesTimestamp = timestamp;

        if (best == null) {
            for (NetworkInterfaceInfo iface : interfaces) {
                String name = iface.getName();
                if (name == null || name.isBlank()) continue;
                if (isIgnoredInterface(name)) continue;
                best = name;
                break;
            }
        }

        if (best == null) {
            activeInterfaceValue.setText("--");
            activeInterfaceStatus.setText("Non disponible");
            activeInterfaceStatus.setForeground(DarkTheme.TEXT_SECONDARY);
            return;
        }

        InterfaceDisplay display = toInterfaceDisplay(best);
        activeInterfaceValue.setText(display.type);
        activeInterfaceStatus.setText(display.detail + " • Connectée");
        activeInterfaceStatus.setForeground(DarkTheme.SUCCESS);
    }

    private boolean isIgnoredInterface(String name) {
        String n = name.toLowerCase();
        return n.equals("lo") ||
                n.startsWith("docker") ||
                n.startsWith("br-") ||
                n.startsWith("veth") ||
                n.startsWith("virbr") ||
                n.startsWith("vmnet") ||
                n.startsWith("tun") ||
                n.startsWith("tap");
    }

    private InterfaceDisplay toInterfaceDisplay(String name) {
        if (name == null || name.isBlank()) return new InterfaceDisplay("--", "--");
        String n = name.toLowerCase();
        if (n.startsWith("wl") || n.startsWith("wlan")) {
            return new InterfaceDisplay("Wi-Fi", name);
        }
        if (n.startsWith("en") || n.startsWith("eth")) {
            return new InterfaceDisplay("Ethernet", name);
        }
        return new InterfaceDisplay(name, name);
    }

    private String formatTime(long timestamp) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
            return sdf.format(new Date(timestamp));
        } catch (Exception e) {
            return "--";
        }
    }

    private long safeAdd(long a, long b) {
        long sum = a + b;
        if (((a ^ sum) & (b ^ sum)) < 0) {
            return Long.MAX_VALUE;
        }
        return sum;
    }

    private ValueUnit splitValueUnit(String formatted) {
        if (formatted == null || formatted.isBlank() || "N/A".equalsIgnoreCase(formatted)) {
            return new ValueUnit("--", "");
        }
        String[] parts = formatted.trim().split("\\s+", 2);
        if (parts.length == 1) {
            return new ValueUnit(parts[0], "");
        }
        return new ValueUnit(parts[0], parts[1]);
    }

    private String safe(String value) {
        return value == null || value.isBlank() ? "--" : value;
    }

    private static class ValueUnit {
        final String value;
        final String unit;

        ValueUnit(String value, String unit) {
            this.value = value;
            this.unit = unit;
        }
    }

    private static class InterfaceDisplay {
        final String type;
        final String detail;

        InterfaceDisplay(String type, String detail) {
            this.type = type;
            this.detail = detail;
        }
    }

    private static class InterfaceTableModel extends AbstractTableModel {

        private final String[] columns = new String[]{
                "Interface", "RX", "TX", "Packets RX", "Packets TX"
        };

        private List<NetworkInterfaceInfo> interfaces = new ArrayList<>();

        public void setInterfaces(List<NetworkInterfaceInfo> interfaces) {
            this.interfaces = interfaces != null ? interfaces : List.of();
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return interfaces.size();
        }

        @Override
        public int getColumnCount() {
            return columns.length;
        }

        @Override
        public String getColumnName(int column) {
            return columns[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            NetworkInterfaceInfo iface = interfaces.get(rowIndex);
            switch (columnIndex) {
                case 0:
                    return iface.getName();
                case 1:
                    return FormatUtils.formatBytes(iface.getBytesReceived());
                case 2:
                    return FormatUtils.formatBytes(iface.getBytesSent());
                case 3:
                    return iface.getPacketsReceived();
                case 4:
                    return iface.getPacketsSent();
                default:
                    return "";
            }
        }
    }
}
