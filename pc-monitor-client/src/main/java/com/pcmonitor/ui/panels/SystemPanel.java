package com.pcmonitor.ui.panels;

import com.pcmonitor.models.PartitionInfo;
import com.pcmonitor.models.SystemStats;
import com.pcmonitor.ui.DarkTheme;
import com.pcmonitor.utils.FormatUtils;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Panneau affichant les informations système détaillées
 */
public class SystemPanel extends JPanel {
    
    private JLabel osNameValue;
    private JLabel hostnameValue;
    private JLabel processorValue;
    
    private JLabel cpuPercentLabel;
    private JProgressBar cpuProgressBar;
    
    private JLabel ramPercentLabel;
    private JProgressBar ramProgressBar;
    private JLabel ramTotalLabel;
    private JLabel ramUsedLabel;
    private JLabel ramFreeLabel;
    
    private JLabel diskPercentLabel;
    private JProgressBar diskProgressBar;
    private JLabel diskTotalLabel;
    private JLabel diskUsedLabel;
    private JLabel diskFreeLabel;

    private JTable partitionsTable;
    private PartitionTableModel partitionsTableModel;
    private JLabel partitionsHintLabel;

    public SystemPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(DarkTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Header
        JPanel headerPanel = createHeader();
        
        // Content
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        
        contentPanel.add(createSystemInfoPanel());
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(createResourcesPanel());
        
        // Scroll pane
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(DarkTheme.BACKGROUND);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        JLabel titleLabel = new JLabel("Informations Système");
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);
        titleLabel.setFont(DarkTheme.FONT_TITLE);
        
        JLabel subtitleLabel = new JLabel("Détails matériels et logiciels de la machine surveillée");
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

    private JPanel createSystemInfoPanel() {
        JPanel mainCard = new JPanel();
        mainCard.setLayout(new GridLayout(1, 3, 15, 0));
        mainCard.setOpaque(false);
        
        // Carte Système d'exploitation
        JPanel osCard = createInfoCard("💻", "Système d'exploitation", DarkTheme.ACCENT_BLUE);
        osNameValue = new JLabel("--");
        osNameValue.setForeground(DarkTheme.TEXT_PRIMARY);
        osNameValue.setFont(new Font("Segoe UI", Font.BOLD, 16));
        osCard.add(osNameValue);
        
        // Carte Nom de machine
        JPanel hostCard = createInfoCard("🖥️", "Nom de la machine", DarkTheme.ACCENT_CYAN);
        hostnameValue = new JLabel("--");
        hostnameValue.setForeground(DarkTheme.TEXT_PRIMARY);
        hostnameValue.setFont(new Font("Segoe UI", Font.BOLD, 16));
        hostCard.add(hostnameValue);
        
        // Carte Processeur
        JPanel cpuCard = createInfoCard("⚙️", "Processeur", DarkTheme.ACCENT_GREEN);
        processorValue = new JLabel("--");
        processorValue.setForeground(DarkTheme.TEXT_PRIMARY);
        processorValue.setFont(new Font("Segoe UI", Font.BOLD, 16));
        cpuCard.add(processorValue);
        
        mainCard.add(osCard);
        mainCard.add(hostCard);
        mainCard.add(cpuCard);
        
        return mainCard;
    }

    private JPanel createInfoCard(String icon, String title, Color iconColor) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(DarkTheme.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DarkTheme.CARD_BORDER, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Icône
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        iconLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Titre
        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        titleLabel.setFont(DarkTheme.FONT_SMALL);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        card.add(iconLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(5));
        
        return card;
    }

    private JPanel createResourcesPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        
        // Titre de section
        JLabel sectionTitle = new JLabel("🔧 Utilisation des ressources");
        sectionTitle.setForeground(DarkTheme.TEXT_PRIMARY);
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        panel.add(sectionTitle);
        panel.add(Box.createVerticalStrut(15));
        
        // Carte CPU
        panel.add(createCPUCard());
        panel.add(Box.createVerticalStrut(15));
        
        // Carte RAM
        panel.add(createRAMCard());
        panel.add(Box.createVerticalStrut(15));
        
        // Carte Stockage
        panel.add(createDiskCard());
        panel.add(Box.createVerticalStrut(15));

        // Partitions
        panel.add(createPartitionsCard());
        
        return panel;
    }

    private JPanel createCPUCard() {
        JPanel card = new JPanel(new BorderLayout(15, 15));
        card.setBackground(DarkTheme.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DarkTheme.CARD_BORDER, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        
        JLabel iconLabel = new JLabel("🔧 CPU");
        iconLabel.setForeground(DarkTheme.TEXT_PRIMARY);
        iconLabel.setFont(DarkTheme.FONT_HEADING);
        
        cpuPercentLabel = new JLabel("0.0%");
        cpuPercentLabel.setForeground(DarkTheme.TEXT_PRIMARY);
        cpuPercentLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        
        headerPanel.add(iconLabel, BorderLayout.WEST);
        headerPanel.add(cpuPercentLabel, BorderLayout.EAST);
        
        // Progress bar
        cpuProgressBar = createStyledProgressBar(DarkTheme.CPU_COLOR);
        
        card.add(headerPanel, BorderLayout.NORTH);
        card.add(cpuProgressBar, BorderLayout.CENTER);
        
        return card;
    }

    private JPanel createRAMCard() {
        JPanel card = new JPanel(new BorderLayout(15, 15));
        card.setBackground(DarkTheme.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DarkTheme.CARD_BORDER, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        
        JLabel iconLabel = new JLabel("🧠 Mémoire RAM");
        iconLabel.setForeground(DarkTheme.TEXT_PRIMARY);
        iconLabel.setFont(DarkTheme.FONT_HEADING);
        
        ramPercentLabel = new JLabel("0.0%");
        ramPercentLabel.setForeground(DarkTheme.TEXT_PRIMARY);
        ramPercentLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        
        headerPanel.add(iconLabel, BorderLayout.WEST);
        headerPanel.add(ramPercentLabel, BorderLayout.EAST);
        
        // Progress bar
        ramProgressBar = createStyledProgressBar(DarkTheme.RAM_COLOR);
        
        // Détails
        JPanel detailsPanel = createDetailsGrid();
        
        ramTotalLabel = addDetailRow(detailsPanel, "RAM totale", "--");
        ramUsedLabel = addDetailRow(detailsPanel, "RAM utilisée", "--");
        ramFreeLabel = addDetailRow(detailsPanel, "RAM disponible", "--");
        
        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setOpaque(false);
        centerPanel.add(ramProgressBar, BorderLayout.NORTH);
        centerPanel.add(detailsPanel, BorderLayout.CENTER);
        
        card.add(headerPanel, BorderLayout.NORTH);
        card.add(centerPanel, BorderLayout.CENTER);
        
        return card;
    }

    private JPanel createDiskCard() {
        JPanel card = new JPanel(new BorderLayout(15, 15));
        card.setBackground(DarkTheme.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DarkTheme.CARD_BORDER, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        
        JLabel iconLabel = new JLabel("💾 Stockage");
        iconLabel.setForeground(DarkTheme.TEXT_PRIMARY);
        iconLabel.setFont(DarkTheme.FONT_HEADING);
        
        diskPercentLabel = new JLabel("0.0%");
        diskPercentLabel.setForeground(DarkTheme.TEXT_PRIMARY);
        diskPercentLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        
        headerPanel.add(iconLabel, BorderLayout.WEST);
        headerPanel.add(diskPercentLabel, BorderLayout.EAST);
        
        // Progress bar
        diskProgressBar = createStyledProgressBar(DarkTheme.DISK_COLOR);
        
        // Détails
        JPanel detailsPanel = createDetailsGrid();
        
        diskTotalLabel = addDetailRow(detailsPanel, "Capacité totale", "--");
        diskUsedLabel = addDetailRow(detailsPanel, "Espace utilisé", "--");
        diskFreeLabel = addDetailRow(detailsPanel, "Espace libre", "--");
        
        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setOpaque(false);
        centerPanel.add(diskProgressBar, BorderLayout.NORTH);
        centerPanel.add(detailsPanel, BorderLayout.CENTER);
        
        card.add(headerPanel, BorderLayout.NORTH);
        card.add(centerPanel, BorderLayout.CENTER);
        
        return card;
    }

    private JPanel createPartitionsCard() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(DarkTheme.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DarkTheme.CARD_BORDER, 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 420));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("🗂️ Partitions");
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);
        titleLabel.setFont(DarkTheme.FONT_HEADING);

        partitionsHintLabel = new JLabel("—");
        partitionsHintLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        partitionsHintLabel.setFont(DarkTheme.FONT_SMALL);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(partitionsHintLabel, BorderLayout.EAST);

        partitionsTableModel = new PartitionTableModel();
        partitionsTable = new JTable(partitionsTableModel);
        stylePartitionsTable(partitionsTable);

        TableRowSorter<PartitionTableModel> sorter = new TableRowSorter<>(partitionsTableModel);
        sorter.setSortKeys(List.of(new RowSorter.SortKey(7, SortOrder.DESCENDING)));
        partitionsTable.setRowSorter(sorter);

        JScrollPane tableScroll = new JScrollPane(partitionsTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(DarkTheme.CARD_BORDER, 1));
        tableScroll.getViewport().setBackground(DarkTheme.BACKGROUND);
        tableScroll.getVerticalScrollBar().setUnitIncrement(16);
        tableScroll.setPreferredSize(new Dimension(0, 260));

        card.add(headerPanel, BorderLayout.NORTH);
        card.add(tableScroll, BorderLayout.CENTER);

        return card;
    }

    private void stylePartitionsTable(JTable table) {
        table.setFillsViewportHeight(true);
        table.setRowHeight(30);
        table.setBackground(DarkTheme.BACKGROUND);
        table.setForeground(DarkTheme.TEXT_PRIMARY);
        table.setGridColor(DarkTheme.CARD_BORDER);
        table.setFont(DarkTheme.FONT_NORMAL);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(59, 130, 246, 40));
        table.setSelectionForeground(DarkTheme.TEXT_PRIMARY);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JTableHeader header = table.getTableHeader();
        header.setBackground(DarkTheme.CARD_BG);
        header.setForeground(DarkTheme.TEXT_PRIMARY);
        header.setFont(DarkTheme.FONT_SMALL);
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer left = new DefaultTableCellRenderer();
        left.setHorizontalAlignment(SwingConstants.LEFT);
        left.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

        DefaultTableCellRenderer rightBytes = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                          boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.RIGHT);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                long bytes = value instanceof Number ? ((Number) value).longValue() : 0L;
                setText(FormatUtils.formatBytes(bytes));
                return this;
            }
        };

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        center.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

        if (table.getColumnCount() >= 8) {
            table.getColumnModel().getColumn(0).setPreferredWidth(230); // Partition
            table.getColumnModel().getColumn(1).setPreferredWidth(180); // Montage
            table.getColumnModel().getColumn(2).setPreferredWidth(90);  // Type disque
            table.getColumnModel().getColumn(3).setPreferredWidth(80);  // FS
            table.getColumnModel().getColumn(4).setPreferredWidth(120); // Total
            table.getColumnModel().getColumn(5).setPreferredWidth(120); // Utilisé
            table.getColumnModel().getColumn(6).setPreferredWidth(120); // Libre
            table.getColumnModel().getColumn(7).setPreferredWidth(160); // Usage

            table.getColumnModel().getColumn(0).setCellRenderer(left);
            table.getColumnModel().getColumn(1).setCellRenderer(left);
            table.getColumnModel().getColumn(2).setCellRenderer(center);
            table.getColumnModel().getColumn(3).setCellRenderer(center);
            table.getColumnModel().getColumn(4).setCellRenderer(rightBytes);
            table.getColumnModel().getColumn(5).setCellRenderer(rightBytes);
            table.getColumnModel().getColumn(6).setCellRenderer(rightBytes);
            table.getColumnModel().getColumn(7).setCellRenderer(new UsageBarRenderer());
        }
    }

    private static class UsageBarRenderer extends JProgressBar implements TableCellRenderer {
        UsageBarRenderer() {
            super(0, 100);
            setBorderPainted(false);
            setStringPainted(true);
            setOpaque(true);
            setBackground(DarkTheme.BACKGROUND);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                      boolean hasFocus, int row, int column) {
            int percent = 0;
            if (value instanceof Number) {
                percent = Math.max(0, Math.min(100, ((Number) value).intValue()));
            }
            setValue(percent);
            setString(percent + "%");

            Color fg = DarkTheme.SUCCESS;
            if (percent >= 90) {
                fg = DarkTheme.ERROR;
            } else if (percent >= 75) {
                fg = DarkTheme.DISK_COLOR;
            }
            setForeground(fg);

            if (isSelected) {
                setBackground(table.getSelectionBackground());
            } else {
                setBackground(DarkTheme.BACKGROUND);
            }
            return this;
        }
    }

    private static class PartitionTableModel extends AbstractTableModel {
        private final String[] columns = new String[]{
                "Partition", "Montage", "Type", "FS", "Total", "Utilisé", "Libre", "Usage"
        };

        private List<PartitionInfo> partitions = new ArrayList<>();

        public void setPartitions(List<PartitionInfo> partitions) {
            this.partitions = partitions == null ? List.of() : new ArrayList<>(partitions);
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return partitions.size();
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
        public Class<?> getColumnClass(int columnIndex) {
            switch (columnIndex) {
                case 4:
                case 5:
                case 6:
                    return Long.class;
                case 7:
                    return Integer.class;
                default:
                    return String.class;
            }
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            PartitionInfo p = partitions.get(rowIndex);
            if (p == null) return "";

            switch (columnIndex) {
                case 0:
                    return partitionLabel(p);
                case 1:
                    return safe(p.getMount());
                case 2:
                    return safe(p.getDiskType());
                case 3:
                    return safe(p.getFileSystem());
                case 4:
                    return Math.max(0L, p.getTotalBytes());
                case 5:
                    return Math.max(0L, p.getUsedBytes());
                case 6:
                    return Math.max(0L, p.getFreeBytes());
                case 7:
                    return (int) Math.round(Math.max(0.0, Math.min(100.0, p.getUsagePercent())));
                default:
                    return "";
            }
        }

        private static String partitionLabel(PartitionInfo p) {
            String label = safe(p.getLabel());
            String name = safe(p.getName());
            if (!label.isBlank() && !name.isBlank() && !label.equalsIgnoreCase(name)) {
                return label + " (" + name + ")";
            }
            if (!label.isBlank()) return label;
            if (!name.isBlank()) return name;
            return "--";
        }

        private static String safe(String value) {
            return value == null ? "" : value;
        }
    }

    private JProgressBar createStyledProgressBar(Color color) {
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setPreferredSize(new Dimension(0, 12));
        bar.setBackground(DarkTheme.BACKGROUND);
        bar.setForeground(color);
        bar.setBorderPainted(false);
        bar.setStringPainted(false);
        return bar;
    }

    private JPanel createDetailsGrid() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 8));
        panel.setOpaque(false);
        return panel;
    }

    private JLabel addDetailRow(JPanel parent, String label, String value) {
        JLabel labelComp = new JLabel(label);
        labelComp.setForeground(DarkTheme.TEXT_SECONDARY);
        labelComp.setFont(DarkTheme.FONT_SMALL);
        
        JLabel valueComp = new JLabel(value);
        valueComp.setForeground(DarkTheme.TEXT_PRIMARY);
        valueComp.setFont(DarkTheme.FONT_NORMAL);
        valueComp.setHorizontalAlignment(SwingConstants.RIGHT);
        
        parent.add(labelComp);
        parent.add(valueComp);
        
        return valueComp;
    }

    /**
     * Met à jour le panneau avec de nouvelles statistiques
     */
    public void updateStats(SystemStats stats) {
        if (stats == null) return;
        
        // Informations système
        osNameValue.setText(stats.getOsName() + " " + stats.getOsVersion());
        hostnameValue.setText(stats.getHostname());
        processorValue.setText(stats.getCpuModel());
        
        // CPU
        cpuPercentLabel.setText(String.format("%.1f%%", stats.getCpuUsagePercent()));
        cpuProgressBar.setValue((int) stats.getCpuUsagePercent());
        
        // RAM
        ramPercentLabel.setText(String.format("%.1f%%", stats.getMemoryUsagePercent()));
        ramProgressBar.setValue((int) stats.getMemoryUsagePercent());
        ramTotalLabel.setText(FormatUtils.formatBytes(stats.getTotalMemory()));
        ramUsedLabel.setText(FormatUtils.formatBytes(stats.getUsedMemory()));
        ramFreeLabel.setText(FormatUtils.formatBytes(stats.getFreeMemory()));
        
        // Stockage
        diskPercentLabel.setText(String.format("%.1f%%", stats.getDiskUsagePercent()));
        diskProgressBar.setValue((int) stats.getDiskUsagePercent());
        diskTotalLabel.setText(FormatUtils.formatBytes(stats.getTotalDiskSpace()));
        diskUsedLabel.setText(FormatUtils.formatBytes(stats.getUsedDiskSpace()));
        diskFreeLabel.setText(FormatUtils.formatBytes(stats.getFreeDiskSpace()));

        if (partitionsTableModel != null) {
            List<PartitionInfo> partitions = stats.getPartitions();
            partitionsTableModel.setPartitions(partitions);
            if (partitionsHintLabel != null) {
                int count = partitions == null ? 0 : partitions.size();
                partitionsHintLabel.setText(count == 0 ? "Aucune partition détectée" : (count + " partition(s)"));
            }
        }
    }
}
