package server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;

import model.ProtocolMessages;
import model.TransportProtocol;
import model.VideoFile;

public class ClientSessionHandler implements Runnable {
    private Socket clientSocket;
    private VideoLibrary videoLibraryHandler;
    private FfmpegCommandFactory streamCommands;

    public ClientSessionHandler(
            Socket clientSocket,
            VideoLibrary videoLibraryHandler,
            FfmpegCommandFactory streamCommands
    ) {
        this.clientSocket = clientSocket;
        this.videoLibraryHandler = videoLibraryHandler;
        this.streamCommands = streamCommands;
    }

    @Override
    public void run() {
        System.out.println("Συνδέθηκε νέος πελάτης από: " + clientSocket.getInetAddress().getHostAddress());

        try (
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                PrintWriter printWriter = new PrintWriter(clientSocket.getOutputStream(), true)
        ) {
            String message = bufferedReader.readLine();

            if (message == null || message.isBlank()) {
                System.out.println("Δεν ελήφθη έγκυρο πρώτο μήνυμα από τον πελάτη.");
                return;
            }

            String[] messageSections = message.split("\\|");

            if (messageSections.length != 2) {
                printWriter.println(ProtocolMessages.ERROR + "|Bad Request");
                return;
            }

            double connectionSpeed ;

            try {
                connectionSpeed = Double.parseDouble(messageSections[0]);
            } catch (NumberFormatException e) {
                printWriter.println(ProtocolMessages.ERROR + "|Invalid connection speed");
                return;
            }
            String type = messageSections[1];

            String maxResolution = calculateMaxResolution(connectionSpeed);

            List<VideoFile> videoFiles = videoLibraryHandler.findVideoByResolutionAndType(type, maxResolution);

            if (videoFiles.isEmpty()) {
                printWriter.println(ProtocolMessages.EMPTY_LIST);
                System.out.println("Δεν βρέθηκαν κατάλληλα αρχεία για τον πελάτη.");
                return;
            }

            printWriter.println(ProtocolMessages.LIST_START);
            for (VideoFile videoFile : videoFiles) {
                printWriter.println(videoFile.fullFile());
            }
            printWriter.println(ProtocolMessages.LIST_END);

            String message2 = bufferedReader.readLine();

            if (message2 == null || message2.isBlank()) {
                System.out.println("Δεν ελήφθη δεύτερο μήνυμα από τον πελάτη.");
                return;
            }

            String[] message2Sections = message2.split("\\|");

            if (message2Sections.length != 3) {
                printWriter.println(ProtocolMessages.ERROR + "|Invalid Stream choice");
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
                return;
            }

            VideoFile videoFile = findVideoByFileName(fileName);

            if (videoFile == null) {
                printWriter.println(ProtocolMessages.ERROR + "|File not found");
                return;
            }

            List<String> commands = streamCommands.createServerStreamCommands(
                    videoFile.getFilePath(),
                    protocolType,
                    clientSocket.getInetAddress().getHostAddress(),
                    port
            );

            if (commands == null || commands.isEmpty()) {
                printWriter.println(ProtocolMessages.ERROR + "|Cannot create stram command");
                return;
            }

            printWriter.println(ProtocolMessages.READY + "|Start Stream");

            boolean startCompleted = startStream(commands);

            if (startCompleted) {
                System.out.println("Η μετάδοση ξεκίνησε για το αρχείο: " + fileName);
            } else {
                System.out.println("Απέτυχε η εκκίνηση της μετάδοσης για το αρχείο: " + fileName);
            }

        } catch (Exception e) {
            System.out.println("Σφάλμα κατά την επικοινωνία με τον πελάτη: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
                System.out.println("Η σύνδεση με τον πελάτη τερματίστηκε.");
            } catch (IOException e) {
                System.out.println("Σφάλμα κατά το κλείσιμο του socket πελάτη: " + e.getMessage());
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
            System.out.println("Σφάλμα κατά την εκκίνηση του ffmpeg stream: " + e.getMessage());
            return false;
        }
    }
}