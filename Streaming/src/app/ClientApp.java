package app;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import javax.swing.SwingUtilities;

import client.ClientGui;
import client.ClientPlayer;
import client.ConnectionSpeedEstimator;
import model.ProtocolMessages;
import model.TransportProtocol;

public class ClientApp {

    private static final Logger logger = Logger.getLogger(ClientApp.class.getName());

    private static final String SERVER_HOST = "127.0.0.1";
    private static final int SERVER_PORT = 5000;
    private static final int STREAM_PORT = 6000;
    private static final String FFMPEG_COMMAND = "ffmpeg";

    private static ClientGui clientGui;
    private static ConnectionSpeedEstimator speedEstimator;
    private static ClientPlayer clientPlayer;

    private static Socket socket;
    private static BufferedReader reader;
    private static PrintWriter writer;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            System.out.println("Εκκίνηση Streaming Client...");
            logger.info("Εκκίνηση Streaming Client...");

            clientGui = new ClientGui();
            speedEstimator = new ConnectionSpeedEstimator();
            clientPlayer = new ClientPlayer(FFMPEG_COMMAND);

            clientGui.setVisible(true);
            clientGui.setStatus("Ετοιμο για συνδεση");

            double connectionSpeedMbps = speedEstimator.estimateConnectionSpeed();
            clientGui.setConnectionSpeed(connectionSpeedMbps);

            clientGui.getLoadButton().addActionListener(event -> loadAvailableVideos(connectionSpeedMbps));
            clientGui.getPlayButton().addActionListener(event -> startSelectedVideo());
        });
    }

    private static void loadAvailableVideos(double connectionSpeedMbps) {
        try {
            clientGui.setStatus("Συνδεση με τον server...");

            socket = new Socket(SERVER_HOST, SERVER_PORT);
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            writer = new PrintWriter(socket.getOutputStream(), true);

            System.out.println("Επιτυχής σύνδεση με τον server.");
            logger.info("Επιτυχής σύνδεση με τον server.");

            String selectedFormat = clientGui.getSelectedFormat();
            String initialRequest = connectionSpeedMbps + "|" + selectedFormat;

            writer.println(initialRequest);

            List<String> availableVideos = readVideoListFromServer(reader);

            if (availableVideos == null || availableVideos.isEmpty()) {
                clientGui.showError("Δεν βρέθηκαν διαθέσιμα βίντεο για τη μορφή και την ταχύτητά σου.");
                clientGui.setStatus("Δεν βρεθηκαν διαθεσιμα βιντεο");
                closeConnection();
                return;
            }

            clientGui.showVideos(availableVideos);
            clientGui.setStatus("Βρεθηκαν " + availableVideos.size() + " διαθεσιμα βιντεο");
            clientGui.showInfo("Η λίστα διαθέσιμων βίντεο φορτώθηκε επιτυχώς.");

        } catch (Exception e) {
            System.out.println("Σφάλμα κατά την επικοινωνία με τον server: " + e.getMessage());
            logger.severe("Σφάλμα κατά την επικοινωνία με τον server: " + e.getMessage());

            clientGui.showError("Δεν ήταν δυνατή η επικοινωνία με τον server.");
            clientGui.setStatus("Σφαλμα συνδεσης");
            closeConnection();
        }
    }

    private static void startSelectedVideo() {
        try {
            if (socket == null || socket.isClosed() || writer == null || reader == null) {
                clientGui.showError("Πρέπει πρώτα να φορτώσεις τη λίστα διαθέσιμων βίντεο.");
                return;
            }

            String selectedVideo = clientGui.getSelectedVideo();

            if (selectedVideo == null || selectedVideo.isBlank()) {
                clientGui.showError("Δεν επιλέχθηκε αρχείο βίντεο.");
                return;
            }

            TransportProtocol selectedProtocol = clientGui.getSelectedProtocol();

            if (selectedProtocol == null) {
                selectedProtocol = chooseAutomaticProtocol(selectedVideo);
                System.out.println("Δεν επιλέχθηκε πρωτόκολλο. Χρησιμοποιείται αυτόματα το: " + selectedProtocol);
                logger.info("Δεν επιλέχθηκε πρωτόκολλο. Χρησιμοποιείται αυτόματα το: " + selectedProtocol);
            }

            boolean playerStarted = clientPlayer.startReceptionAndPlayback(selectedProtocol, STREAM_PORT);

            if (!playerStarted) {
                clientGui.showError("Απέτυχε η εκκίνηση της λήψης βίντεο.");
                clientGui.setStatus("Αποτυχια εκκινησης player");
                return;
            }

            String streamRequest = selectedVideo + "|" + selectedProtocol.name() + "|" + STREAM_PORT;
            writer.println(streamRequest);

            String serverResponse = reader.readLine();

            if (serverResponse == null) {
                clientGui.showError("Ο server δεν απάντησε.");
                clientGui.setStatus("Ο server δεν απαντησε");
                closeConnection();
                return;
            }

            if (serverResponse.startsWith(ProtocolMessages.READY)) {
                clientGui.showInfo("Η μετάδοση ξεκίνησε επιτυχώς.");
                logger.info("Η μετάδοση ξεκίνησε επιτυχώς.");

                clientGui.setStatus("Η μεταδοση ξεκινησε");
                System.out.println("Η μετάδοση ξεκίνησε επιτυχώς.");
            } else if (serverResponse.startsWith(ProtocolMessages.ERROR)) {
                clientGui.showError("Ο server επέστρεψε σφάλμα: " + serverResponse);
                clientGui.setStatus("Σφαλμα απο server");
            } else {
                clientGui.showInfo("Ελήφθη απάντηση από τον server: " + serverResponse);
                clientGui.setStatus("Απαντηση απο server");
            }

        } catch (Exception e) {
            System.out.println("Σφάλμα κατά την εκκίνηση του stream: " + e.getMessage());
            logger.severe("Σφάλμα κατά την εκκίνηση του stream: " + e.getMessage());

            clientGui.showError("Παρουσιάστηκε σφάλμα κατά την εκκίνηση του stream.");
            clientGui.setStatus("Σφαλμα κατα την εκκινηση stream");
        } finally {
            closeConnection();
        }
    }

    private static List<String> readVideoListFromServer(BufferedReader reader) throws Exception {
        List<String> availableVideos = new ArrayList<>();
        String line = reader.readLine();

        if (line == null) {
            return availableVideos;
        }

        if (line.equals(ProtocolMessages.EMPTY_LIST)) {
            return availableVideos;
        }

        if (!line.equals(ProtocolMessages.LIST_START)) {
            throw new Exception("Μη αναμενόμενη απάντηση από τον server.");
        }

        while ((line = reader.readLine()) != null) {
            if (line.equals(ProtocolMessages.LIST_END)) {
                break;
            }

            availableVideos.add(line);
        }

        return availableVideos;
    }

    private static TransportProtocol chooseAutomaticProtocol(String videoName) {
        if (videoName.contains("240p")) {
            return TransportProtocol.TCP;
        }

        if (videoName.contains("360p") || videoName.contains("480p")) {
            return TransportProtocol.UDP;
        }

        return TransportProtocol.RTP_UDP;
    }

    private static void closeConnection() {
        try {
            if (reader != null) {
                reader.close();
            }

            if (writer != null) {
                writer.close();
            }

            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (Exception e) {
            System.out.println("Σφάλμα κατά το κλείσιμο της σύνδεσης: " + e.getMessage());
            logger.warning("Σφάλμα κατά το κλείσιμο της σύνδεσης: " + e.getMessage());
        } finally {
            reader = null;
            writer = null;
            socket = null;
        }
    }
}