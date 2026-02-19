package com.pcmonitor.ui.dialogs;

import com.pcmonitor.ui.DarkTheme;
import com.pcmonitor.ui.discovery.ServerScanner;
import com.pcmonitor.ui.models.ServerEndpoint;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.prefs.Preferences;

/**
 * Dialogue de selection (et scan) des serveurs disponibles.
 */
public class ServerSelectionDialog extends JDialog {

    private static final int DEFAULT_PORT = 8888;
    private static final int DEFAULT_TIMEOUT_MS = 200;
    private static final int DEFAULT_MAX_HOSTS = 512;
    private static final int MANUAL_PROBE_TIMEOUT_MS = 800;

    private final Preferences prefs = Preferences.userNodeForPackage(ServerSelectionDialog.class);

    private final ServerTableModel tableModel = new ServerTableModel();
    private JTable table;
    private JButton connectButton;
    private JButton scanButton;
    private JButton addButton;
    private JButton cancelButton;
    private JSpinner portSpinner;
    private JLabel statusLabel;
    private JProgressBar progressBar;

    private ServerEndpoint selected;
    private SwingWorker<List<ServerEndpoint>, Void> scanWorker;

    public static ServerEndpoint showDialog(Frame owner) {
        ServerSelectionDialog dialog = new ServerSelectionDialog(owner);
        dialog.setVisible(true);
        return dialog.selected;
    }

    private ServerSelectionDialog(Frame owner) {
        super(owner, "Choisir un serveur", true);

        setLayout(new BorderLayout(15, 15));
        getContentPane().setBackground(DarkTheme.BACKGROUND);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        add(createHeader(), BorderLayout.NORTH);
        add(createCenter(), BorderLayout.CENTER);
        add(createFooter(), BorderLayout.SOUTH);

        setSize(900, 520);
        setLocationRelativeTo(owner);

        loadDefaults();
        startScan();
    }

    private JPanel createHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 0, 15));

        JLabel titleLabel = new JLabel("Selection du serveur");
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);
        titleLabel.setFont(DarkTheme.FONT_TITLE);

        JLabel subtitleLabel = new JLabel("Scanner le reseau ou ajouter une adresse manuellement");
        subtitleLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        subtitleLabel.setFont(DarkTheme.FONT_SUBTITLE);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(subtitleLabel);

        panel.add(textPanel, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        JLabel portLabel = new JLabel("Port:");
        portLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        portLabel.setFont(DarkTheme.FONT_NORMAL);

        int lastPort = prefs.getInt("lastPort", DEFAULT_PORT);
        portSpinner = new JSpinner(new SpinnerNumberModel(lastPort, 1, 65535, 1));
        portSpinner.setFont(DarkTheme.FONT_NORMAL);
        ((JSpinner.DefaultEditor) portSpinner.getEditor()).getTextField().setColumns(5);

        scanButton = createActionButton("Scanner", DarkTheme.ACCENT_BLUE);
        scanButton.addActionListener(e -> startScan());

        right.add(portLabel);
        right.add(portSpinner);
        right.add(scanButton);

        panel.add(right, BorderLayout.EAST);

        return panel;
    }

    private JPanel createCenter() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 10));
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));

        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(DarkTheme.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DarkTheme.CARD_BORDER, 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel titleLabel = new JLabel("Serveurs actifs detectes");
        titleLabel.setForeground(DarkTheme.TEXT_PRIMARY);
        titleLabel.setFont(DarkTheme.FONT_HEADING);

        table = new JTable(tableModel);
        styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> updateButtonsState());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(DarkTheme.CARD_BORDER, 1));
        scroll.getViewport().setBackground(DarkTheme.BACKGROUND);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);

        wrapper.add(card, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel createFooter() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 15, 15, 15));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);

        statusLabel = new JLabel("--");
        statusLabel.setForeground(DarkTheme.TEXT_SECONDARY);
        statusLabel.setFont(DarkTheme.FONT_SMALL);

        progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setVisible(false);
        progressBar.setPreferredSize(new Dimension(180, 10));
        progressBar.setBackground(DarkTheme.BACKGROUND);
        progressBar.setForeground(DarkTheme.ACCENT_BLUE);

        left.add(statusLabel);
        left.add(progressBar);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        addButton = createActionButton("Ajouter", new Color(59, 130, 246, 35));
        addButton.addActionListener(e -> addManualServer());

        connectButton = createActionButton("Connecter", DarkTheme.ACCENT_GREEN);
        connectButton.addActionListener(e -> connectSelected());

        cancelButton = createActionButton("Annuler", new Color(148, 163, 184, 35));
        cancelButton.addActionListener(e -> {
            selected = null;
            dispose();
        });

        right.add(addButton);
        right.add(connectButton);
        right.add(cancelButton);

        panel.add(left, BorderLayout.WEST);
        panel.add(right, BorderLayout.EAST);

        updateButtonsState();
        return panel;
    }

    private void updateButtonsState() {
        boolean hasSelection = table != null && table.getSelectedRow() >= 0;
        if (connectButton != null) connectButton.setEnabled(hasSelection);
    }

    private void loadDefaults() {
        int lastPort = prefs.getInt("lastPort", DEFAULT_PORT);
        if (portSpinner != null) {
            portSpinner.setValue(lastPort);
        }
    }

    private void addManualServer() {
        JPanel form = new JPanel(new GridLayout(2, 2, 10, 10));
        form.setBackground(DarkTheme.BACKGROUND);

        JLabel hostLabel = new JLabel("Adresse / Host:");
        hostLabel.setForeground(DarkTheme.TEXT_PRIMARY);
        JTextField hostField = new JTextField("localhost");

        JLabel portLabel = new JLabel("Port:");
        portLabel.setForeground(DarkTheme.TEXT_PRIMARY);
        int currentPort = ((Integer) portSpinner.getValue()).intValue();
        JSpinner portField = new JSpinner(new SpinnerNumberModel(currentPort, 1, 65535, 1));

        form.add(hostLabel);
        form.add(hostField);
        form.add(portLabel);
        form.add(portField);

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                "Ajouter un serveur",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );
        if (result != JOptionPane.OK_OPTION) return;

        String host = hostField.getText() == null ? "" : hostField.getText().trim();
        int port = (Integer) portField.getValue();

        ServerEndpoint endpoint = ServerScanner.probeServer(host, port, MANUAL_PROBE_TIMEOUT_MS);
        if (endpoint == null || !endpoint.isValid()) {
            JOptionPane.showMessageDialog(this, "Serveur inactif ou inaccessible.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        tableModel.addServer(endpoint);
        statusLabel.setText("Ajoute: " + endpoint.getHost() + ":" + endpoint.getPort());
    }

    private void connectSelected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return;
        int modelRow = table.convertRowIndexToModel(viewRow);
        ServerEndpoint ep = tableModel.getAt(modelRow);
        if (ep == null || !ep.isValid()) return;

        prefs.put("lastHost", ep.getHost());
        prefs.putInt("lastPort", ep.getPort());

        selected = ep;
        dispose();
    }

    private void startScan() {
        stopScan();

        int port = (Integer) portSpinner.getValue();
        statusLabel.setText("Scan en cours sur le port " + port + "...");
        progressBar.setVisible(true);

        scanButton.setEnabled(false);
        addButton.setEnabled(false);
        connectButton.setEnabled(false);

        tableModel.clear();

        scanWorker = new SwingWorker<>() {
            @Override
            protected List<ServerEndpoint> doInBackground() {
                return ServerScanner.scanLocalNetwork(port, DEFAULT_TIMEOUT_MS, DEFAULT_MAX_HOSTS);
            }

            @Override
            protected void done() {
                progressBar.setVisible(false);
                scanButton.setEnabled(true);
                addButton.setEnabled(true);

                try {
                    List<ServerEndpoint> endpoints = get();
                    tableModel.setServers(endpoints);
                    if (endpoints.isEmpty()) {
                        statusLabel.setText("Aucun serveur actif detecte");
                    } else {
                        statusLabel.setText(endpoints.size() + " serveur(s) actif(s) detecte(s)");
                    }
                } catch (Exception e) {
                    statusLabel.setText("Erreur scan: " + e.getMessage());
                }

                updateButtonsState();
            }
        };
        scanWorker.execute();
    }

    private void stopScan() {
        if (scanWorker != null) {
            scanWorker.cancel(true);
            scanWorker = null;
        }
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
        table.setRowHeight(30);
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

        DefaultTableCellRenderer left = new DefaultTableCellRenderer();
        left.setOpaque(true);
        left.setBackground(DarkTheme.BACKGROUND);
        left.setForeground(DarkTheme.TEXT_PRIMARY);
        left.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        left.setHorizontalAlignment(SwingConstants.LEFT);

        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setOpaque(true);
        right.setBackground(DarkTheme.BACKGROUND);
        right.setForeground(DarkTheme.TEXT_PRIMARY);
        right.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        right.setHorizontalAlignment(SwingConstants.RIGHT);

        table.getColumnModel().getColumn(0).setPreferredWidth(260); // Machine
        table.getColumnModel().getColumn(1).setPreferredWidth(300); // Adresse
        table.getColumnModel().getColumn(2).setPreferredWidth(110); // Port
        table.getColumnModel().getColumn(3).setPreferredWidth(120); // Type

        table.getColumnModel().getColumn(0).setCellRenderer(left);
        table.getColumnModel().getColumn(1).setCellRenderer(left);
        table.getColumnModel().getColumn(2).setCellRenderer(right);
        table.getColumnModel().getColumn(3).setCellRenderer(left);
    }

    private static class ServerTableModel extends AbstractTableModel {

        private final String[] columns = new String[]{"Machine", "Adresse", "Port", "Type"};
        private final List<ServerEndpoint> servers = new ArrayList<>();

        public void clear() {
            servers.clear();
            fireTableDataChanged();
        }

        public void setServers(List<ServerEndpoint> endpoints) {
            servers.clear();
            if (endpoints != null) {
                for (ServerEndpoint ep : endpoints) {
                    if (ep != null && ep.isValid() && !servers.contains(ep)) {
                        servers.add(ep);
                    }
                }
            }
            fireTableDataChanged();
        }

        public void addServer(ServerEndpoint ep) {
            if (ep == null || !ep.isValid()) return;
            if (servers.contains(ep)) return;
            servers.add(ep);
            fireTableDataChanged();
        }

        public ServerEndpoint getAt(int row) {
            if (row < 0 || row >= servers.size()) return null;
            return servers.get(row);
        }

        @Override
        public int getRowCount() {
            return servers.size();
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
            ServerEndpoint ep = servers.get(rowIndex);
            switch (columnIndex) {
                case 0:
                    return ep.getDisplayName();
                case 1:
                    return ep.getHost();
                case 2:
                    return ep.getPort();
                case 3:
                    return "PC Monitor";
                default:
                    return "";
            }
        }
    }

    @Override
    public void dispose() {
        stopScan();
        super.dispose();
    }
}
