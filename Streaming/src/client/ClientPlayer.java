package client;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import model.TransportProtocol;

public class ClientPlayer {

    private static final Logger logger = Logger.getLogger(ClientPlayer.class.getName());

    private static final String RECORDINGS_FOLDER = "recordings";

    private final String ffmpegCommand;
    private final String ffplayCommand;

    public ClientPlayer(String ffmpegCommand, String ffplayCommand) {
        this.ffmpegCommand = ffmpegCommand;
        this.ffplayCommand = ffplayCommand;
    }

    public boolean startReceptionAndPlayback(
            TransportProtocol protocol,
            int port,
            boolean saveVideo,
            String selectedVideo
    ) {
        List<String> clientCommand = createClientCommand(protocol, port, saveVideo, selectedVideo);

        if (clientCommand == null || clientCommand.isEmpty()) {
            System.out.println("Failed creating playback command");
            logger.warning("Failed creating playback command");
            return false;
        }

        System.out.println("Client FFmpeg/FFplay command:");
        System.out.println(String.join(" ", clientCommand));

        ProcessBuilder processBuilder = new ProcessBuilder(clientCommand);
        processBuilder.redirectErrorStream(true);
        processBuilder.redirectOutput(ProcessBuilder.Redirect.INHERIT);

        try {
            processBuilder.start();

            System.out.println("Video reception has started");
            logger.info("Video reception has started");

            if (saveVideo) {
                System.out.println("Recording is enabled");
                logger.info("Recording is enabled");
            } else {
                System.out.println("Playback is enabled with ffplay");
                logger.info("Playback is enabled with ffplay");
            }

            return true;
        } catch (IOException e) {
            System.out.println("Error starting playback/recording: " + e.getMessage());
            logger.severe("Error starting playback/recording: " + e.getMessage());
            return false;
        }
    }

    private List<String> createClientCommand(
            TransportProtocol protocol,
            int port,
            boolean saveVideo,
            String selectedVideo
    ) {
        if (saveVideo) {
            return createRecordingCommand(protocol, port, selectedVideo);
        }

        return createPlaybackCommand(protocol, port);
    }

    private List<String> createPlaybackCommand(TransportProtocol protocol, int port) {
        List<String> command = new ArrayList<>();

        command.add(ffplayCommand);

        command.add("-fflags");
        command.add("nobuffer");

        command.add("-flags");
        command.add("low_delay");

        command.add("-framedrop");

        command.add("-window_title");
        command.add("PlaybackWindow");

        command.add(createInputUrl(protocol, port));

        return command;
    }

    private List<String> createRecordingCommand(
            TransportProtocol protocol,
            int port,
            String selectedVideo
    ) {
        createRecordingsFolderIfNeeded();

        List<String> command = new ArrayList<>();

        command.add(ffmpegCommand);

        command.add("-y");

        command.add("-i");
        command.add(createInputUrl(protocol, port));

        command.add("-c");
        command.add("copy");

        command.add("-f");
        command.add("mpegts");

        command.add(createRecordingFilePath(selectedVideo));

        return command;
    }

    private String createInputUrl(TransportProtocol protocol, int port) {
        switch (protocol) {
            case TCP:
                return "tcp://0.0.0.0:" + port + "?listen=1";

            case UDP:
                return "udp://0.0.0.0:" + port + "?buffer_size=1000000";

            case RTP_UDP:
                return "rtp://0.0.0.0:" + port;

            default:
                return null;
        }
    }

    private String createRecordingFilePath(String selectedVideo) {
        String fileNameWithoutExtension = selectedVideo;

        int lastDotIndex = selectedVideo.lastIndexOf('.');

        if (lastDotIndex != -1) {
            fileNameWithoutExtension = selectedVideo.substring(0, lastDotIndex);
        }

        return RECORDINGS_FOLDER + File.separator + fileNameWithoutExtension + "_received.ts";
    }

    private void createRecordingsFolderIfNeeded() {
        File recordingsFolder = new File(RECORDINGS_FOLDER);

        if (!recordingsFolder.exists()) {
            recordingsFolder.mkdirs();
        }
    }
}