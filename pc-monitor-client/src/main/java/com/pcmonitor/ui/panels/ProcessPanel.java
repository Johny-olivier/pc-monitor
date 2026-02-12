package com.pcmonitor.ui.panels;

import com.pcmonitor.client.MonitoringClient;
import com.pcmonitor.models.process.KillResult;
import com.pcmonitor.models.process.ProcessInfo;
import com.pcmonitor.ui.DarkTheme;
import com.pcmonitor.utils.FormatUtils;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
// import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.Locale;
import java.util.List;

/**
 * Panneau affichant la liste des processus et les tops (CPU/RAM).
 */
public class ProcessPanel extends JPanel {

    private static final long MIN_REFRESH_INTERVAL_MS = 1200L;
    private static final int REALTIME_INTERVAL_MS = 2000;
    private static final String SEARCH_PLACEHOLDER = "Rechercher un processus...";

    private static final double CPU_HIGH_THRESHOLD = 25.0;
    private static final long RAM_HIGH_MB_THRESHOLD = 1024;
    // private static final NumberFormat INT_FR = NumberFormat.getIntegerInstance(Locale.FRANCE);

    private final MonitoringClient client;

    private JLabel lastUpdateLabel;
    private JLabel statusLabel;

    private JLabel totalValue;
    private JLabel runningValue;
    private JLabel highCpuValue;
    private JLabel highRamValue;

    private JPanel greedyCard;
    private JLabel greedySubtitle;
    private JLabel cpuBadge;
    private JLabel ramBadge;

    private JTextField searchField;
    private JLabel listCountLabel;

    private JComboBox<ViewMode> viewModeCombo;
    private JSpinner limitSpinner;
    private JButton refreshButton;
    private JToggleButton realtimeToggle;

    private JTable processTable;
    private ProcessTableModel processTableModel;
    private TableRowSorter<ProcessTableModel> sorter;

    private boolean refreshInProgress = false;
    private long lastRefreshAtMs = 0L;

    private Timer realtimeTimer;
    private boolean panelActive = false;

    public ProcessPanel(MonitoringClient client) {
        this.client = client;

        setLayout(new BorderLayout(20, 20));
        setBackground(DarkTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(createHeader(), BorderLayout.NORTH);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);

        contentPanel.add(createSummarySection());
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(createGreedyCard());
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(createTableCard());

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(DarkTheme.BACKGROUND);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel titleLabel = new JLabel("Processus");
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);
        titleLabel.setFont(DarkTheme.FONT_TITLE);

        JLabel subtitleLabel = new JLabel("Gestion et surveillance des processus en cours d'exécution");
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

        JPanel row = new JPanel(new GridLayout(1, 4, 15, 0));
        row.setOpaque(false);

        totalValue = createValueLabel("--", 26);
        JPanel totalCard = createSummaryTile("🧾", "Total", DarkTheme.ACCENT_CYAN, DarkTheme.BORDER_LEFT_CYAN, totalValue);

        runningValue = createValueLabel("--", 26);
        JPanel runningCard = createSummaryTile("✅", "En cours", DarkTheme.ACCENT_GREEN, DarkTheme.BORDER_LEFT_GREEN, runningValue);

        highCpuValue = createValueLabel("--", 26);
        JPanel cpuCard = createSummaryTile("⚠️", "CPU élevé", DarkTheme.DISK_COLOR, DarkTheme.BORDER_LEFT_ORANGE, highCpuValue);

        highRamValue = createValueLabel("--", 26);
        JPanel ramCard = createSummaryTile("⛔", "RAM élevée", DarkTheme.ERROR, DarkTheme.ERROR, highRamValue);

        row.add(totalCard);
        row.add(runningCard);
        row.add(cpuCard);
        row.add(ramCard);

        wrapper.add(row);
        return wrapper;
    }

    private JPanel createSummaryTile(String icon, String title, Color accentColor, Color borderColor, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout(10, 6));
        card.setBackground(DarkTheme.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 3, 0, 0, borderColor),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        header.setOpaque(false);

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setForeground(accentColor);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        titleLabel.setFont(DarkTheme.FONT_METRIC_LABEL);

        header.add(iconLabel);
        header.add(titleLabel);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(valueLabel, BorderLayout.WEST);

        card.add(header, BorderLayout.NORTH);
        card.add(center, BorderLayout.CENTER);

        return card;
    }

    private JLabel createValueLabel(String text, int fontSize) {
        JLabel label = new JLabel(text);
        label.setForeground(DarkTheme.TEXT_PRIMARY);
        label.setFont(new Font("Segoe UI", Font.BOLD, fontSize));
        return label;
    }

    private JPanel createGreedyCard() {
        greedyCard = new JPanel(new BorderLayout(10, 10));
        greedyCard.setBackground(new Color(10, 14, 20));
        greedyCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(249, 115, 22, 80), 1),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));
        greedyCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titleRow.setOpaque(false);

        JLabel iconLabel = new JLabel("⚠️");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));

        JLabel titleLabel = new JLabel("Processus gourmands détectés");
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);
        titleLabel.setFont(DarkTheme.FONT_HEADING);

        titleRow.add(iconLabel);
        titleRow.add(titleLabel);

        greedySubtitle = new JLabel("Aucun processus gourmand détecté");
        greedySubtitle.setForeground(DarkTheme.TEXT_SECONDARY);
        greedySubtitle.setFont(DarkTheme.FONT_SMALL);

        JPanel badges = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        badges.setOpaque(false);

        cpuBadge = createBadge("CPU élevé (0)", new Color(249, 115, 22, 35), new Color(249, 115, 22));
        ramBadge = createBadge("RAM élevée (0)", new Color(239, 68, 68, 35), new Color(239, 68, 68));

        badges.add(cpuBadge);
        badges.add(ramBadge);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);
        center.add(greedySubtitle);
        center.add(Box.createVerticalStrut(8));
        center.add(badges);

        greedyCard.add(titleRow, BorderLayout.NORTH);
        greedyCard.add(center, BorderLayout.CENTER);

        return greedyCard;
    }

    private JLabel createBadge(String text, Color bg, Color fg) {
        JLabel label = new JLabel(text);
        label.setOpaque(true);
        label.setBackground(bg);
        label.setForeground(fg);
        label.setFont(DarkTheme.FONT_SMALL);
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(fg.getRed(), fg.getGreen(), fg.getBlue(), 90), 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        return label;
    }

    private JPanel createTableCard() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(DarkTheme.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DarkTheme.CARD_BORDER, 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        card.add(createListHeader(), BorderLayout.NORTH);

        processTableModel = new ProcessTableModel();
        processTable = new JTable(processTableModel);
        styleTable(processTable);
        processTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        sorter = new TableRowSorter<>(processTableModel);
        processTable.setRowSorter(sorter);
        sorter.setSortKeys(List.of(new RowSorter.SortKey(2, SortOrder.DESCENDING)));
        sorter.setComparator(0, (a, b) -> Integer.compare(toInt(a), toInt(b)));
        sorter.setComparator(2, (a, b) -> Double.compare(toDouble(a), toDouble(b)));
        sorter.setComparator(3, (a, b) -> Long.compare(toLong(a), toLong(b)));

        processTable.getColumnModel().getColumn(5).setCellRenderer(new ActionButtonRenderer());
        installActionClickHandler(processTable);

        JScrollPane tableScroll = new JScrollPane(processTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(DarkTheme.CARD_BORDER, 1));
        tableScroll.getViewport().setBackground(DarkTheme.BACKGROUND);

        card.add(tableScroll, BorderLayout.CENTER);

        return card;
    }

    private JPanel createListHeader() {
        JPanel header = new JPanel(new BorderLayout(10, 10));
        header.setOpaque(false);

        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setOpaque(false);

        searchField = new JTextField(SEARCH_PLACEHOLDER);
        searchField.setFont(DarkTheme.FONT_NORMAL);
        searchField.setForeground(DarkTheme.TEXT_SECONDARY);
        searchField.setBackground(DarkTheme.BACKGROUND);
        searchField.setCaretColor(DarkTheme.TEXT_PRIMARY);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DarkTheme.CARD_BORDER, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        searchField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (SEARCH_PLACEHOLDER.equals(searchField.getText())) {
                    searchField.setText("");
                    searchField.setForeground(DarkTheme.TEXT_PRIMARY);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (searchField.getText() == null || searchField.getText().trim().isEmpty()) {
                    searchField.setText(SEARCH_PLACEHOLDER);
                    searchField.setForeground(DarkTheme.TEXT_SECONDARY);
                }
            }
        });

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applyFilter();
            }
        });

        listCountLabel = new JLabel("0 processus");
        listCountLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        listCountLabel.setFont(DarkTheme.FONT_SMALL);

        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(listCountLabel, BorderLayout.EAST);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        controls.setOpaque(false);

        viewModeCombo = new JComboBox<>(ViewMode.values());
        viewModeCombo.setFont(DarkTheme.FONT_NORMAL);
        viewModeCombo.setBackground(DarkTheme.BACKGROUND);
        viewModeCombo.setForeground(DarkTheme.TEXT_PRIMARY);
        viewModeCombo.setSelectedItem(ViewMode.TOP_CPU);
        viewModeCombo.addActionListener(e -> refresh(true));

        limitSpinner = new JSpinner(new SpinnerNumberModel(12, 1, 200, 1));
        limitSpinner.setFont(DarkTheme.FONT_NORMAL);
        ((JSpinner.DefaultEditor) limitSpinner.getEditor()).getTextField().setColumns(3);
        limitSpinner.addChangeListener(e -> refresh(true));

        refreshButton = createActionButton("Rafraîchir", DarkTheme.ACCENT_BLUE);
        refreshButton.addActionListener(e -> refresh(true));

        realtimeToggle = new JToggleButton("En temps réel");
        realtimeToggle.setFont(DarkTheme.FONT_NORMAL);
        realtimeToggle.setForeground(DarkTheme.TEXT_PRIMARY);
        realtimeToggle.setBackground(new Color(59, 130, 246, 35));
        realtimeToggle.setFocusPainted(false);
        realtimeToggle.setBorderPainted(false);
        realtimeToggle.setOpaque(true);
        realtimeToggle.setCursor(new Cursor(Cursor.HAND_CURSOR));
        realtimeToggle.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        realtimeToggle.addActionListener(e -> updateRealtimeTimer());

        statusLabel = new JLabel("--");
        statusLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        statusLabel.setFont(DarkTheme.FONT_SMALL);

        controls.add(viewModeCombo);
        controls.add(limitSpinner);
        controls.add(refreshButton);
        controls.add(realtimeToggle);
        controls.add(statusLabel);

        header.add(searchPanel, BorderLayout.CENTER);
        header.add(controls, BorderLayout.EAST);
        return header;
    }

    private JButton createActionButton(String text, Color background) {
        JButton button = new JButton(text);
        button.setFont(DarkTheme.FONT_NORMAL);
        button.setForeground(DarkTheme.TEXT_PRIMARY);
        button.setBackground(background);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        return button;
    }

    private void styleTable(JTable table) {
        table.setFillsViewportHeight(true);
        table.setRowHeight(32);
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

        // DefaultTableCellRenderer leftRenderer = new HighlightRenderer(SwingConstants.LEFT);
        DefaultTableCellRenderer rightRenderer = new HighlightRenderer(SwingConstants.RIGHT);

        DefaultTableCellRenderer nameRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                          boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                applyRowStyle((JComponent) c, table, isSelected, row);

                int modelRow = table.convertRowIndexToModel(row);
                ProcessInfo p = processTableModel.getProcessAt(modelRow);
                String cmd = p != null ? safe(p.getCommand()) : "";

                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                setHorizontalAlignment(SwingConstants.LEFT);
                setForeground(DarkTheme.TEXT_PRIMARY);
                setToolTipText(cmd.isBlank() ? null : cmd);
                return c;
            }
        };

        // Largeurs + renderers
        if (table.getColumnCount() >= 6) {
            table.getColumnModel().getColumn(0).setPreferredWidth(80);   // PID
            table.getColumnModel().getColumn(1).setPreferredWidth(260);  // Nom
            table.getColumnModel().getColumn(2).setPreferredWidth(120);  // CPU
            table.getColumnModel().getColumn(3).setPreferredWidth(150);  // RAM
            table.getColumnModel().getColumn(4).setPreferredWidth(140);  // Statut
            table.getColumnModel().getColumn(5).setPreferredWidth(90);   // Action
        }

        if (table.getColumnCount() >= 6) {
            table.getColumnModel().getColumn(0).setCellRenderer(rightRenderer);
            table.getColumnModel().getColumn(1).setCellRenderer(nameRenderer);
            table.getColumnModel().getColumn(2).setCellRenderer(rightRenderer);
            table.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);
            table.getColumnModel().getColumn(4).setCellRenderer(new StatusRenderer());
        }
    }

    private void installActionClickHandler(JTable table) {
        if (table == null) return;

        MouseAdapter adapter = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                if (!table.isEnabled()) {
                    table.setCursor(Cursor.getDefaultCursor());
                    return;
                }
                int viewCol = table.columnAtPoint(e.getPoint());
                if (viewCol < 0) {
                    table.setCursor(Cursor.getDefaultCursor());
                    return;
                }
                int modelCol = table.convertColumnIndexToModel(viewCol);
                table.setCursor(modelCol == 5 ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (!table.isEnabled() || refreshInProgress) return;
                if (!SwingUtilities.isLeftMouseButton(e) || e.getClickCount() != 1) return;

                int viewRow = table.rowAtPoint(e.getPoint());
                int viewCol = table.columnAtPoint(e.getPoint());
                if (viewRow < 0 || viewCol < 0) return;

                int modelCol = table.convertColumnIndexToModel(viewCol);
                if (modelCol != 5) return;

                table.setRowSelectionInterval(viewRow, viewRow);

                int modelRow = table.convertRowIndexToModel(viewRow);
                ProcessInfo selected = processTableModel.getProcessAt(modelRow);
                killProcess(selected);
            }
        };

        table.addMouseListener(adapter);
        table.addMouseMotionListener(adapter);
    }

    public void setPanelActive(boolean active) {
        this.panelActive = active;
        updateRealtimeTimer();
    }

    private void updateRealtimeTimer() {
        if (realtimeToggle == null) return;
        if (!panelActive || !realtimeToggle.isSelected()) {
            stopRealtimeTimer();
            return;
        }
        startRealtimeTimer();
    }

    private void startRealtimeTimer() {
        if (realtimeTimer != null && realtimeTimer.isRunning()) {
            return;
        }
        realtimeTimer = new Timer(REALTIME_INTERVAL_MS, e -> refresh(false));
        realtimeTimer.setRepeats(true);
        realtimeTimer.start();
        setStatus("En temps réel activé", DarkTheme.SUCCESS);
    }

    private void stopRealtimeTimer() {
        if (realtimeTimer != null) {
            realtimeTimer.stop();
            realtimeTimer = null;
        }
        if (panelActive && realtimeToggle != null && !realtimeToggle.isSelected()) {
            setStatus("--", DarkTheme.TEXT_SECONDARY);
        }
    }

    private void killProcess(ProcessInfo selected) {
        if (client == null || !client.isConnected()) {
            setStatus("Non connecté", DarkTheme.ERROR);
            return;
        }

        if (refreshInProgress) {
            return;
        }

        if (selected == null) {
            setStatus("Processus invalide", DarkTheme.ERROR);
            return;
        }

        int pid = selected.getPid();
        String name = selected.getName() == null ? "" : selected.getName();
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Arrêter le processus " + pid + (name.isBlank() ? "" : " (" + name + ")") + " ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) return;

        refreshInProgress = true;
        setControlsEnabled(false);
        setStatus("Arrêt en cours…", DarkTheme.TEXT_SECONDARY);

        SwingWorker<KillResult, Void> worker = new SwingWorker<>() {
            @Override
            protected KillResult doInBackground() throws Exception {
                return client.killProcess(pid);
            }

            @Override
            protected void done() {
                refreshInProgress = false;
                setControlsEnabled(true);
                try {
                    KillResult result = get();
                    String message = result != null ? result.getMessage() : "Résultat indisponible";
                    if (result != null && result.isKilled()) {
                        setStatus(message, DarkTheme.SUCCESS);
                    } else {
                        setStatus(message, DarkTheme.ERROR);
                    }
                    JOptionPane.showMessageDialog(ProcessPanel.this, message, "Résultat", JOptionPane.INFORMATION_MESSAGE);
                    refresh(true);
                } catch (Exception e) {
                    setStatus("Erreur: " + e.getMessage(), DarkTheme.ERROR);
                }
            }
        };
        worker.execute();
    }

    private void setStatus(String message, Color color) {
        if (statusLabel == null) return;
        statusLabel.setText(message == null || message.isBlank() ? "--" : message);
        statusLabel.setForeground(color != null ? color : DarkTheme.TEXT_SECONDARY);
    }

    private void setControlsEnabled(boolean enabled) {
        if (refreshButton != null) refreshButton.setEnabled(enabled);
        if (viewModeCombo != null) viewModeCombo.setEnabled(enabled);
        if (limitSpinner != null) limitSpinner.setEnabled(enabled);
        if (searchField != null) searchField.setEnabled(enabled);
        if (realtimeToggle != null) realtimeToggle.setEnabled(enabled);
        if (processTable != null) processTable.setEnabled(enabled);
    }

    public void refresh(boolean force) {
        if (client == null || !client.isConnected()) {
            setStatus("Non connecté", DarkTheme.ERROR);
            return;
        }
        if (refreshInProgress) return;

        long now = System.currentTimeMillis();
        if (!force && now - lastRefreshAtMs < MIN_REFRESH_INTERVAL_MS) {
            return;
        }

        refreshInProgress = true;
        setControlsEnabled(false);
        setStatus("Mise à jour…", DarkTheme.TEXT_SECONDARY);

        ViewMode mode = (ViewMode) viewModeCombo.getSelectedItem();
        int limit = (Integer) limitSpinner.getValue();

        SwingWorker<ProcessInfo[], Void> worker = new SwingWorker<>() {
            @Override
            protected ProcessInfo[] doInBackground() throws Exception {
                if (mode == null) {
                    return client.getTopGreedyProcesses(limit);
                }
                switch (mode) {
                    case ALL:
                        return client.getAllProcesses(limit);
                    case TOP_CPU:
                        return client.getTopCpuProcesses(limit);
                    case TOP_MEMORY:
                        return client.getTopMemoryProcesses(limit);
                    case TOP_GREEDY:
                    default:
                        return client.getTopGreedyProcesses(limit);
                }
            }

            @Override
            protected void done() {
                refreshInProgress = false;
                setControlsEnabled(true);
                lastRefreshAtMs = System.currentTimeMillis();

                try {
                    ProcessInfo[] processes = get();
                    processTableModel.setProcesses(processes);

                    updateSummary(processes);
                    applyFilter();
                    updateListCount();
                    lastUpdateLabel.setText("Dernière MAJ: " + formatTime(lastRefreshAtMs));

                    if (panelActive && realtimeToggle != null && realtimeToggle.isSelected()) {
                        setStatus("En temps réel activé", DarkTheme.SUCCESS);
                    } else {
                        setStatus("--", DarkTheme.TEXT_SECONDARY);
                    }
                } catch (Exception e) {
                    setStatus("Erreur: " + e.getMessage(), DarkTheme.ERROR);
                }
            }
        };
        worker.execute();
    }

    private void updateSummary(ProcessInfo[] processes) {
        int total = processes != null ? processes.length : 0;
        int running = 0;
        int highCpu = 0;
        int highRam = 0;

        if (processes != null) {
            for (ProcessInfo p : processes) {
                if (p == null) continue;
                if (isRunning(p)) running++;
                if (p.getCpuPercent() >= CPU_HIGH_THRESHOLD) highCpu++;
                if (getRamMb(p) >= RAM_HIGH_MB_THRESHOLD) highRam++;
            }
        }

        if (totalValue != null) totalValue.setText(String.valueOf(total));
        if (runningValue != null) runningValue.setText(String.valueOf(running));
        if (highCpuValue != null) highCpuValue.setText(String.valueOf(highCpu));
        if (highRamValue != null) highRamValue.setText(String.valueOf(highRam));

        if (cpuBadge != null) cpuBadge.setText("CPU élevé (" + highCpu + ")");
        if (ramBadge != null) ramBadge.setText("RAM élevée (" + highRam + ")");

        if (greedySubtitle != null) {
            if (highCpu == 0 && highRam == 0) {
                greedySubtitle.setText("Aucun processus gourmand détecté");
            } else {
                greedySubtitle.setText("Anomalies détectées (seuils: CPU ≥ " + CPU_HIGH_THRESHOLD + "%, RAM ≥ " + RAM_HIGH_MB_THRESHOLD + " MB)");
            }
        }

    }

    private void applyFilter() {
        if (sorter == null || searchField == null) return;

        String raw = searchField.getText();
        String text = raw == null ? "" : raw.trim();
        if (text.isEmpty() || SEARCH_PLACEHOLDER.equals(text)) {
            sorter.setRowFilter(null);
            updateListCount();
            return;
        }

        String query = text.toLowerCase(Locale.ROOT);
        sorter.setRowFilter(new RowFilter<>() {
            @Override
            public boolean include(Entry<? extends ProcessTableModel, ? extends Integer> entry) {
                for (int i = 0; i < 5; i++) {
                    Object v = entry.getValue(i);
                    if (v != null && v.toString().toLowerCase(Locale.ROOT).contains(query)) {
                        return true;
                    }
                }
                return false;
            }
        });
        updateListCount();
    }

    private void updateListCount() {
        if (listCountLabel == null || processTableModel == null || processTable == null) return;
        int total = processTableModel.getRowCount();
        int filtered = processTable.getRowCount();
        if (filtered == total) {
            listCountLabel.setText(total + " processus");
        } else {
            listCountLabel.setText(filtered + " / " + total + " processus");
        }
    }

    private String formatTime(long timestampMs) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
            return sdf.format(new Date(timestampMs));
        } catch (Exception e) {
            return "--";
        }
    }

    // private String truncate(String value, int maxLength) {
    //     if (value == null) return "";
    //     if (value.length() <= maxLength) return value;
    //     return value.substring(0, Math.max(0, maxLength - 3)) + "...";
    // }

    private enum ViewMode {
        TOP_GREEDY("Top gourmands"),
        TOP_CPU("Top CPU"),
        TOP_MEMORY("Top RAM"),
        ALL("Tous");

        private final String label;

        ViewMode(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static class ProcessTableModel extends AbstractTableModel {

        private final String[] columns = new String[]{
                "PID", "Nom", "CPU", "RAM", "Statut", "Actions"
        };

        private List<ProcessInfo> processes = new ArrayList<>();

        public void setProcesses(ProcessInfo[] processes) {
            if (processes == null) {
                this.processes = List.of();
            } else {
                this.processes = new ArrayList<>(Arrays.asList(processes));
            }
            fireTableDataChanged();
        }

        public ProcessInfo getProcessAt(int modelRow) {
            if (modelRow < 0 || modelRow >= processes.size()) return null;
            return processes.get(modelRow);
        }

        @Override
        public int getRowCount() {
            return processes.size();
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
            ProcessInfo p = processes.get(rowIndex);
            if (p == null) return "";

            switch (columnIndex) {
                case 0:
                    return p.getPid();
                case 1:
                    return safe(p.getName());
                case 2:
                    return p.getCpuPercent();
                case 3:
                    return Math.max(0L, p.getMemoryKB()) * 1024L;
                case 4:
                    return formatStatus(p);
                case 5:
                    return "⛔";
                default:
                    return "";
            }
        }

        private String safe(String value) {
            return value == null ? "" : value;
        }

        private static String formatStatus(ProcessInfo p) {
            if (p == null) return "";
            String s = p.getStatus();
            if (s == null) return "";
            return s.toLowerCase(Locale.ROOT);
        }
    }

    private boolean isRunning(ProcessInfo p) {
        if (p == null) return false;
        String s = p.getStatus();
        if (s == null) return false;
        return s.toUpperCase(Locale.ROOT).contains("RUNNING");
    }

    private long getRamMb(ProcessInfo p) {
        if (p == null) return 0L;
        long kb = Math.max(0L, p.getMemoryKB());
        return kb / 1024L;
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private void applyRowStyle(JComponent c, JTable table, boolean isSelected, int viewRow) {
        if (isSelected) {
            c.setBackground(table.getSelectionBackground());
            c.setForeground(table.getSelectionForeground());
            return;
        }

        int modelRow = table.convertRowIndexToModel(viewRow);
        ProcessInfo p = processTableModel.getProcessAt(modelRow);
        double cpu = p != null ? p.getCpuPercent() : 0.0;
        long ramMb = p != null ? getRamMb(p) : 0L;

        Color base = DarkTheme.BACKGROUND;
        Color highlight = null;

        if (cpu >= 60.0 || ramMb >= 2048) {
            highlight = new Color(239, 68, 68, 35);
        } else if (cpu >= CPU_HIGH_THRESHOLD || ramMb >= RAM_HIGH_MB_THRESHOLD) {
            highlight = new Color(249, 115, 22, 25);
        }

        c.setBackground(highlight != null ? highlight : base);
        c.setForeground(DarkTheme.TEXT_PRIMARY);
    }

    private class HighlightRenderer extends DefaultTableCellRenderer {
        private final int align;

        HighlightRenderer(int align) {
            this.align = align;
            setOpaque(true);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                      boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            applyRowStyle((JComponent) c, table, isSelected, row);
            setHorizontalAlignment(align);

            if (column == 2) { // CPU %
                setText(String.format("%.1f%%", toDouble(value)));
            } else if (column == 3) { // RAM MB
                setText(FormatUtils.formatBytes(toLong(value)));
            }

            // Couleurs conditionnelles CPU/RAM
            if (!isSelected) {
                int modelRow = table.convertRowIndexToModel(row);
                ProcessInfo p = processTableModel.getProcessAt(modelRow);
                if (p != null) {
                    if (column == 2) { // CPU
                        double cpu = p.getCpuPercent();
                        if (cpu >= 60.0) {
                            setForeground(DarkTheme.ERROR);
                        } else if (cpu >= CPU_HIGH_THRESHOLD) {
                            setForeground(DarkTheme.DISK_COLOR);
                        }
                    } else if (column == 3) { // RAM MB
                        long ramMb = getRamMb(p);
                        if (ramMb >= 2048) {
                            setForeground(DarkTheme.ERROR);
                        } else if (ramMb >= RAM_HIGH_MB_THRESHOLD) {
                            setForeground(DarkTheme.DISK_COLOR);
                        }
                    }
                }
            }

            return c;
        }
    }

    private class StatusRenderer extends DefaultTableCellRenderer {
        StatusRenderer() {
            setOpaque(true);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                      boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            applyRowStyle((JComponent) c, table, isSelected, row);
            setHorizontalAlignment(SwingConstants.LEFT);

            int modelRow = table.convertRowIndexToModel(row);
            ProcessInfo p = processTableModel.getProcessAt(modelRow);

            if (p != null && isRunning(p)) {
                setText("● running");
                if (!isSelected) setForeground(DarkTheme.SUCCESS);
            } else {
                String status = p != null ? safe(p.getStatus()) : "";
                setText(status.isBlank() ? "--" : status.toLowerCase(Locale.ROOT));
                if (!isSelected) setForeground(DarkTheme.TEXT_SECONDARY);
            }

            return c;
        }
    }

    private class ActionButtonRenderer implements TableCellRenderer {
        private final JButton button;

        ActionButtonRenderer() {
            button = new JButton("⛔");
            button.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
            button.setForeground(DarkTheme.ERROR);
            button.setBackground(new Color(239, 68, 68, 20));
            button.setBorder(BorderFactory.createLineBorder(new Color(239, 68, 68, 90), 1));
            button.setFocusPainted(false);
            button.setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                      boolean hasFocus, int row, int column) {
            if (!isSelected) {
                int modelRow = table.convertRowIndexToModel(row);
                ProcessInfo p = processTableModel.getProcessAt(modelRow);
                if (p != null && (p.getCpuPercent() >= CPU_HIGH_THRESHOLD || getRamMb(p) >= RAM_HIGH_MB_THRESHOLD)) {
                    button.setBackground(new Color(239, 68, 68, 30));
                } else {
                    button.setBackground(new Color(239, 68, 68, 20));
                }
            } else {
                button.setBackground(new Color(59, 130, 246, 25));
            }
            return button;
        }
    }

    private static int toInt(Object value) {
        if (value == null) return 0;
        if (value instanceof Number) return ((Number) value).intValue();
        try {
            return Integer.parseInt(value.toString().replaceAll("[^0-9-]", ""));
        } catch (Exception e) {
            return 0;
        }
    }

    private static long toLong(Object value) {
        if (value == null) return 0L;
        if (value instanceof Number) return ((Number) value).longValue();
        try {
            return Long.parseLong(value.toString().replaceAll("[^0-9-]", ""));
        } catch (Exception e) {
            return 0L;
        }
    }

    private static double toDouble(Object value) {
        if (value == null) return 0.0;
        if (value instanceof Number) return ((Number) value).doubleValue();
        try {
            String s = value.toString().replace("%", "").trim();
            return Double.parseDouble(s);
        } catch (Exception e) {
            return 0.0;
        }
    }
}
