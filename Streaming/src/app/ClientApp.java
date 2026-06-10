package app;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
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
    private static final String FFMPEG_COMMAND = "C:\\Users\\user\\OneDrive\\Desktop\\ffmpeg-8.1.1-essentials_build\\bin\\ffmpeg.exe";
    private static final String FFPLAY_COMMAND = "C:\\Users\\user\\OneDrive\\Desktop\\ffmpeg-8.1.1-essentials_build\\bin\\ffplay.exe";

    private static ClientGui clientGui;
    private static ConnectionSpeedEstimator speedEstimator;
    private static ClientPlayer clientPlayer;

    private static Socket socket;
    private static BufferedReader reader;
    private static PrintWriter writer;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            System.out.println("Starting Streaming Client");
            logger.info("Starting Streaming Client");

            clientGui = new ClientGui();
            speedEstimator = new ConnectionSpeedEstimator();
            clientPlayer = new ClientPlayer(FFMPEG_COMMAND, FFPLAY_COMMAND);

            clientGui.setVisible(true);
            clientGui.setStatus("Ready for connection");

            double connectionSpeedMbps = speedEstimator.estimateConnectionSpeed();
            clientGui.setConnectionSpeed(connectionSpeedMbps);

            clientGui.getLoadButton().addActionListener(event -> loadAvailableVideos(connectionSpeedMbps));
            clientGui.getPlayButton().addActionListener(event -> startSelectedVideo());
        });
    }

    private static void loadAvailableVideos(double connectionSpeedMbps) {
        try {
            clientGui.setStatus("Connecting with the server");

            socket = new Socket(SERVER_HOST, SERVER_PORT);
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            writer = new PrintWriter(socket.getOutputStream(), true);

            System.out.println("Successful connection with server");
            logger.info("Successful connection with server");

            String selectedFormat = clientGui.getSelectedFormat();
            String initialRequest = connectionSpeedMbps + "|" + selectedFormat;

            writer.println(initialRequest);

            List<String> availableVideos = readVideoListFromServer(reader);

            if (availableVideos == null || availableVideos.isEmpty()) {
                clientGui.showError("No videos found for this format and speed");
                clientGui.setStatus("No videos found");
                closeConnection();
                return;
            }

            clientGui.showVideos(availableVideos);
            clientGui.setStatus("There are " + availableVideos.size() + " available videos");
            clientGui.showInfo("List of available videos loaded successfully");

        } catch (Exception e) {
            System.out.println("Error connecting with server: " + e.getMessage());
            logger.severe("Error connecting with server: " + e.getMessage());

            clientGui.showError("Error connecting with server");
            clientGui.setStatus("Connection error");
            closeConnection();
        }
    }

    private static void startSelectedVideo() {
        try {
            if (socket == null || socket.isClosed() || writer == null || reader == null) {
                clientGui.showError("You must load the list of available videos first");
                return;
            }

            String selectedVideo = clientGui.getSelectedVideo();

            if (selectedVideo == null || selectedVideo.isBlank()) {
                clientGui.showError("No video file selected");
                return;
            }

            TransportProtocol selectedProtocol = clientGui.getSelectedProtocol();

            if (selectedProtocol == null) {
                selectedProtocol = chooseAutomaticProtocol(selectedVideo);
                System.out.println("No protocol selected. Automatically selected: " + selectedProtocol);
                logger.info("No protocol selected. Automatically selected: " + selectedProtocol);
            }

            int streamPort = findFreePort();
            boolean saveVideo = clientGui.isSaveVideoSelected();

            boolean playerStarted = clientPlayer.startReceptionAndPlayback(
                    selectedProtocol,
                    streamPort,
                    saveVideo,
                    selectedVideo
            );

            if (!playerStarted) {
                clientGui.showError("Failed to start video reception");
                clientGui.setStatus("Failed to start player");
                return;
            }

            String streamRequest = selectedVideo + "|" + selectedProtocol.name() + "|" + streamPort;
            writer.println(streamRequest);

            String serverResponse = reader.readLine();

            if (serverResponse == null) {
                clientGui.showError("Server is not responding");
                clientGui.setStatus("Server did not respond");
                closeConnection();
                return;
            }

            if (serverResponse.startsWith(ProtocolMessages.READY)) {
                clientGui.showInfo("Stream started successfully");
                logger.info("Stream started successfully");

                clientGui.setStatus("Stream started");
                System.out.println("Stream started successfully");
            } else if (serverResponse.startsWith(ProtocolMessages.ERROR)) {
                clientGui.showError("Server got an error: " + serverResponse);
                clientGui.setStatus("Error from server");
            } else {
                clientGui.showInfo("Received response from server: " + serverResponse);
                clientGui.setStatus("Response from server");
            }

        } catch (Exception e) {
            System.out.println("Error starting stream: " + e.getMessage());
            logger.severe("Error starting stream: " + e.getMessage());

            clientGui.showError("Error starting stream");
            clientGui.setStatus("Error starting stream");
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
            throw new Exception("Unexpected response from server");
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

    private static int findFreePort() throws Exception {
        try (ServerSocket serverSocket = new ServerSocket(0)) {
            return serverSocket.getLocalPort();
        }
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
            System.out.println("Error ending connection: " + e.getMessage());
            logger.warning("Error ending connection: " + e.getMessage());
        } finally {
            reader = null;
            writer = null;
            socket = null;
        }
    }
}