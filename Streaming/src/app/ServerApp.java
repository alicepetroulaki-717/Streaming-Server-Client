package app;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.List;
import java.util.logging.Logger;

import model.VideoFile;
import server.ClientSessionHandler;
import server.FfmpegCommandFactory;
import server.VideoConverter;
import server.VideoLibrary;

public class ServerApp {
    private static final Logger logger = Logger.getLogger(ServerApp.class.getName());

    private static final int SERVER_PORT = 5000;
    private static final String VIDEO_FOLDER_PATH = "videos";
    private static final String FFMPEG_COMMAND = "ffmpeg";

    public static void main(String[] args) {
        System.out.println("Εκκίνηση Streaming Server...");
        logger.info("Εκκίνηση Streaming Server...");

        VideoLibrary videoLibraryHandler = new VideoLibrary(VIDEO_FOLDER_PATH);
        videoLibraryHandler.loadVideoFiles();

        Map<String, List<VideoFile>> videoMap = videoLibraryHandler.groupVideos();

        VideoConverter videoConverter = new VideoConverter(VIDEO_FOLDER_PATH, FFMPEG_COMMAND);
        videoConverter.createMissingVideos(videoMap);

        videoLibraryHandler.loadVideoFiles();
        videoLibraryHandler.displayAllVideos();

        FfmpegCommandFactory commandFactory = new FfmpegCommandFactory(FFMPEG_COMMAND);

        try (ServerSocket serverSocket = new ServerSocket(SERVER_PORT)) {
            System.out.println("Ο Streaming Server ξεκίνησε επιτυχώς.");
            logger.info("Ο Streaming Server ξεκίνησε επιτυχώς.");

            System.out.println("Ο server ακούει στην πόρτα: " + SERVER_PORT);
            logger.info("Ο server ακούει στην πόρτα: " + SERVER_PORT);

            while (true) {
                System.out.println("Αναμονή για σύνδεση από πελάτη...");
                logger.info("Αναμονή για σύνδεση από πελάτη...");

                Socket clientSocket = serverSocket.accept();

                ClientSessionHandler clientHandler = new ClientSessionHandler(
                        clientSocket,
                        videoLibraryHandler,
                        commandFactory
                );

                Thread clientThread = new Thread(clientHandler);
                clientThread.start();
            }

        } catch (IOException e) {
            System.out.println("Σφάλμα κατά την εκκίνηση του server: " + e.getMessage());
            logger.severe("Σφάλμα κατά την εκκίνηση του server: " + e.getMessage());
        }
    }
}