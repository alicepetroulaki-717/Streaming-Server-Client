package server;

import java.util.ArrayList;
import java.util.List;

import model.TransportProtocol;

public class FfmpegCommandFactory {

    private final String ffmpegCommand;

    public FfmpegCommandFactory(String ffmpegCommand) {
        this.ffmpegCommand = ffmpegCommand;
    }

    public List<String> createServerStreamCommands(
            String videoPath,
            TransportProtocol protocolType,
            String clientAddress,
            int port
    ) {
        switch (protocolType) {
            case TCP:
                return createTcpCommand(videoPath, clientAddress, port);
            case UDP:
                return createUdpCommand(videoPath, clientAddress, port);
            case RTP_UDP:
                return createRtpUdpCommand(videoPath, clientAddress, port);
            default:
                return null;
        }
    }

    private List<String> createTcpCommand(String videoPath, String clientAddress, int port) {
        List<String> command = new ArrayList<>();

        command.add(ffmpegCommand);
        command.add("-re");
        command.add("-i");
        command.add(videoPath);
        command.add("-f");
        command.add("mpegts");
        command.add("tcp://" + clientAddress + ":" + port + "?listen=0");

        return command;
    }

    private List<String> createUdpCommand(String videoPath, String clientAddress, int port) {
        List<String> command = new ArrayList<>();

        command.add(ffmpegCommand);
        command.add("-re");
        command.add("-i");
        command.add(videoPath);
        command.add("-f");
        command.add("mpegts");
        command.add("udp://" + clientAddress + ":" + port + "?buffer_size=1000000");

        return command;
    }

    private List<String> createRtpUdpCommand(String videoPath, String clientAddress, int port) {
        List<String> command = new ArrayList<>();

        command.add(ffmpegCommand);
        command.add("-re");
        command.add("-i");
        command.add(videoPath);
        command.add("-an");
        command.add("-c:v");
        command.add("libx264");
        command.add("-f");
        command.add("rtp");
        command.add("rtp://" + clientAddress + ":" + port);

        return command;
    }
}