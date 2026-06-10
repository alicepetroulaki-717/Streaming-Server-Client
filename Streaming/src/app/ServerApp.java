package app;

import java.io.File;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import model.VideoFile;
import server.ClientSessionHandler;
import server.FfmpegCommandFactory;
import server.VideoConverter;
import server.VideoLibrary;

public class ServerApp {

    private static final Logger logger = Logger.getLogger(ServerApp.class.getName());

    private static final int SERVER_PORT = 5000;
    private static final String FFMPEG_COMMAND = "C:\\Users\\user\\OneDrive\\Desktop\\ffmpeg-8.1.1-essentials_build\\bin\\ffmpeg.exe";

    public static void main(String[] args) {
        System.out.println("Starting Streaming Server...");
        logger.info("Starting Streaming Server...");

        String videoFolderPath = findVideosFolderPath();

        System.out.println("Using videos folder: " + new File(videoFolderPath).getAbsolutePath());
        logger.info("Using videos folder: " + new File(videoFolderPath).getAbsolutePath());

        VideoLibrary videoLibraryHandler = new VideoLibrary(videoFolderPath);
        videoLibraryHandler.loadVideoFiles();

        Map<String, List<VideoFile>> videoMap = videoLibraryHandler.groupVideos();

        VideoConverter videoConverter = new VideoConverter(videoFolderPath, FFMPEG_COMMAND);
        videoConverter.createMissingVideos(videoMap);

        videoLibraryHandler.loadVideoFiles();
        videoLibraryHandler.displayAllVideos();

        FfmpegCommandFactory commandFactory = new FfmpegCommandFactory(FFMPEG_COMMAND);

        try (ServerSocket serverSocket = new ServerSocket(SERVER_PORT)) {
            System.out.println("Streaming Server started");
            logger.info("Streaming Server started");

            System.out.println("Server listening to port: " + SERVER_PORT);
            logger.info("Server listening to port: " + SERVER_PORT);

            while (true) {
                System.out.println("Waiting for connection from client");
                logger.info("Waiting for connection from client");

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
            System.out.println("Error starting server: " + e.getMessage());
            logger.severe("Error starting server: " + e.getMessage());
        }
    }

    private static String findVideosFolderPath() {
        File directVideosFolder = new File("videos");

        if (directVideosFolder.exists() && directVideosFolder.isDirectory()) {
            return "videos";
        }

        File nestedVideosFolder = new File("Streaming/videos");

        if (nestedVideosFolder.exists() && nestedVideosFolder.isDirectory()) {
            return "Streaming/videos";
        }

        File projectNestedVideosFolder = new File("StreamingServerClient/Streaming/videos");

        if (projectNestedVideosFolder.exists() && projectNestedVideosFolder.isDirectory()) {
            return "StreamingServerClient/Streaming/videos";
        }

        return "videos";
    }
}