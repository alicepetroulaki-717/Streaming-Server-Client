package server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;
import java.util.logging.Logger;

import model.ProtocolMessages;
import model.TransportProtocol;
import model.VideoFile;

public class ClientSessionHandler implements Runnable {

    private static final Logger logger = Logger.getLogger(ClientSessionHandler.class.getName());

    private final Socket clientSocket;
    private final VideoLibrary videoLibraryHandler;
    private final FfmpegCommandFactory streamCommands;
    private final StreamingStatisticsLogger statisticsLogger;

    public ClientSessionHandler(
            Socket clientSocket,
            VideoLibrary videoLibraryHandler,
            FfmpegCommandFactory streamCommands
    ) {
        this.clientSocket = clientSocket;
        this.videoLibraryHandler = videoLibraryHandler;
        this.streamCommands = streamCommands;
        this.statisticsLogger = new StreamingStatisticsLogger();
    }

    @Override
    public void run() {
        String clientAddress = clientSocket.getInetAddress().getHostAddress();

        System.out.println("New client connected from: " + clientAddress);
        logger.info("New client connected from: " + clientAddress);

        try (
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                PrintWriter printWriter = new PrintWriter(clientSocket.getOutputStream(), true)
        ) {
            String message = bufferedReader.readLine();

            if (message == null || message.isBlank()) {
                System.out.println("Didn't receive initial message");
                logger.warning("Didn't receive initial message");
                return;
            }

            String[] messageSections = message.split("\\|");

            if (messageSections.length != 2) {
                printWriter.println(ProtocolMessages.ERROR + "|Bad Request");
                logger.warning("Bad initial request from client");
                return;
            }

            double connectionSpeed;

            try {
                connectionSpeed = Double.parseDouble(messageSections[0]);
            } catch (NumberFormatException e) {
                printWriter.println(ProtocolMessages.ERROR + "|Invalid connection speed");
                logger.warning("Invalid connection speed received");
                return;
            }

            String type = messageSections[1];
            String maxResolution = calculateMaxResolution(connectionSpeed);

            logger.info("Client speed: " + connectionSpeed + " Mbps, format: " + type
                    + ", max resolution: " + maxResolution);

            List<VideoFile> videoFiles = videoLibraryHandler.findVideoByResolutionAndType(type, maxResolution);

            if (videoFiles.isEmpty()) {
                printWriter.println(ProtocolMessages.EMPTY_LIST);
                System.out.println("No valid files found for client");
                logger.info("No valid files found for client");
                return;
            }

            printWriter.println(ProtocolMessages.LIST_START);

            for (VideoFile videoFile : videoFiles) {
                printWriter.println(videoFile.fullFile());
            }

            printWriter.println(ProtocolMessages.LIST_END);

            logger.info("Video list sent to client. Files: " + videoFiles.size());

            String message2 = bufferedReader.readLine();

            if (message2 == null || message2.isBlank()) {
                System.out.println("No second message received from client");
                logger.warning("No second message received from client");
                return;
            }

            String[] message2Sections = message2.split("\\|");

            if (message2Sections.length != 3) {
                printWriter.println(ProtocolMessages.ERROR + "|Invalid Stream choice");
                logger.warning("Invalid stream choice message");
                return;
            }

            String fileName = message2Sections[0];

            TransportProtocol protocolType;
            int port;

            try {
                protocolType = TransportProtocol.valueOf(message2Sections[1]);
                port = Integer.parseInt(message2Sections[2]);
            } catch (IllegalArgumentException e) {
                printWriter.println(ProtocolMessages.ERROR + "|Invalid Protocol or Port");
                logger.warning("Invalid protocol or port");
                return;
            }

            VideoFile videoFile = findVideoByFileName(fileName);

            if (videoFile == null) {
                printWriter.println(ProtocolMessages.ERROR + "|File not found");
                logger.warning("Requested file not found: " + fileName);
                return;
            }

            List<String> commands = streamCommands.createServerStreamCommands(
                    videoFile.getFilePath(),
                    protocolType,
                    clientAddress,
                    port
            );

            if (commands == null || commands.isEmpty()) {
                printWriter.println(ProtocolMessages.ERROR + "|Cannot create stream command");
                logger.warning("Could not create FFmpeg stream command");
                return;
            }

            statisticsLogger.logStreamRequest(clientAddress, videoFile, protocolType, port);

            printWriter.println(ProtocolMessages.READY + "|Start Stream");

            boolean startCompleted = startStream(commands);

            if (startCompleted) {
                System.out.println("Broadcast started for file: " + fileName);
                logger.info("Broadcast started for file: " + fileName);
            } else {
                System.out.println("Failed starting broadcast for file: " + fileName);
                logger.warning("Failed starting broadcast for file: " + fileName);
            }

        } catch (Exception e) {
            System.out.println("Error with client: " + e.getMessage());
            logger.severe("Error with client: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
                System.out.println("Ended connection with client");
                logger.info("Ended connection with client");
            } catch (IOException e) {
                System.out.println("Error closing client socket: " + e.getMessage());
                logger.warning("Error closing client socket: " + e.getMessage());
            }
        }
    }

    private String calculateMaxResolution(double connectionSpeed) {
        if (connectionSpeed >= 6.0) {
            return "1080p";
        }

        if (connectionSpeed >= 3.0) {
            return "720p";
        }

        if (connectionSpeed >= 1.5) {
            return "480p";
        }

        return "240p";
    }

    private VideoFile findVideoByFileName(String fullFileName) {
        for (VideoFile videoFile : videoLibraryHandler.findListOfVideoFiles()) {
            if (videoFile.fullFile().equalsIgnoreCase(fullFileName)) {
                return videoFile;
            }
        }

        return null;
    }

    private boolean startStream(List<String> streamCommand) {
        ProcessBuilder processBuilder = new ProcessBuilder(streamCommand);
        processBuilder.redirectErrorStream(true);

        try {
            processBuilder.start();
            return true;
        } catch (IOException e) {
            System.out.println("Failed starting ffmpeg stream: " + e.getMessage());
            logger.severe("Failed starting ffmpeg stream: " + e.getMessage());
            return false;
        }
    }
}