package client;

import javax.swing.*;
import java.awt.*;
import java.util.List;

import model.TransportProtocol;

public class ClientGui extends JFrame {

    private JComboBox<String> formatComboBox;
    private JComboBox<String> protocolComboBox;
    private DefaultListModel<String> videoListModel;
    private JList<String> videoList;
    private JButton loadButton;
    private JButton playButton;
    private JLabel speedLabel;
    private JLabel statusLabel;

    public ClientGui() {
        setTitle("Video Streaming Client");
        setSize(600, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        createComponents();
        buildLayout();
    }

    private void createComponents() {
        formatComboBox = new JComboBox<>(new String[]{"mp4", "mkv", "avi"});
        protocolComboBox = new JComboBox<>(new String[]{"AUTO", "TCP", "UDP", "RTP_UDP"});

        videoListModel = new DefaultListModel<>();
        videoList = new JList<>(videoListModel);

        loadButton = new JButton("Φόρτωση διαθέσιμων βίντεο");
        playButton = new JButton("Έναρξη αναπαραγωγής");

        speedLabel = new JLabel("Ταχύτητα σύνδεσης: - Mbps");
        statusLabel = new JLabel("Κατάσταση: αναμονή");
    }

    private void buildLayout() {
        JPanel topPanel = new JPanel(new GridLayout(3, 2, 8, 8));
        topPanel.setBorder(BorderFactory.createTitledBorder("Ρυθμίσεις"));

        topPanel.add(new JLabel("Μορφή βίντεο:"));
        topPanel.add(formatComboBox);

        topPanel.add(new JLabel("Πρωτόκολλο μετάδοσης:"));
        topPanel.add(protocolComboBox);

        topPanel.add(speedLabel);
        topPanel.add(loadButton);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createTitledBorder("Διαθέσιμα βίντεο"));
        centerPanel.add(new JScrollPane(videoList), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(playButton, BorderLayout.EAST);
        bottomPanel.add(statusLabel, BorderLayout.CENTER);

        setLayout(new BorderLayout(10, 10));
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    public String getSelectedFormat() {
        return (String) formatComboBox.getSelectedItem();
    }

    public String getSelectedVideo() {
        return videoList.getSelectedValue();
    }

    public TransportProtocol getSelectedProtocol() {
        String selected = (String) protocolComboBox.getSelectedItem();

        if (selected == null || selected.equals("AUTO")) {
            return null;
        }

        return TransportProtocol.valueOf(selected);
    }

    public void setConnectionSpeed(double speedMbps) {
        speedLabel.setText("Ταχύτητα σύνδεσης: " + speedMbps + " Mbps");
    }

    public void showVideos(List<String> videos) {
        videoListModel.clear();

        for (String video : videos) {
            videoListModel.addElement(video);
        }
    }

    public JButton getLoadButton() {
        return loadButton;
    }

    public JButton getPlayButton() {
        return playButton;
    }

    public void setStatus(String message) {
        statusLabel.setText("Κατάσταση: " + message);
    }

    public void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Πληροφορία", JOptionPane.INFORMATION_MESSAGE);
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Σφάλμα", JOptionPane.ERROR_MESSAGE);
    }
}