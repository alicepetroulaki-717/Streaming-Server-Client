package server;

import java.util.ArrayList;
import java.util.List;

import model.TransportProtocol;

public class FfmpegCommandFactory {
    private String FfmpegCommand;

    public FfmpegCommandFactory(String FfmpegCommand) {
        this.FfmpegCommand = FfmpegCommand;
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
        List<String> entry = new ArrayList<>();

        entry.add(FfmpegCommand);
        entry.add("-re");
        entry.add("-i");
        entry.add(videoPath);
        entry.add("-f");
        entry.add("mpegts");
        entry.add("tcp://" + clientAddress + ":" + port + "?listen=0");

        return entry;
    }

    private List<String> createUdpCommand(String videoPath, String clientAddress, int port) {
        List<String> entry = new ArrayList<>();

        entry.add(FfmpegCommand);
        entry.add("-re");
        entry.add("-i");
        entry.add(videoPath);
        entry.add("-f");
        entry.add("mpegts");
        entry.add("udp://" + clientAddress + ":" + port);

        return entry;
    }

    private List<String> createRtpUdpCommand(String videoPath, String clientAddress, int port) {
        List<String> entry = new ArrayList<>();

        entry.add(FfmpegCommand);
        entry.add("-re");
        entry.add("-i");
        entry.add(videoPath);
        entry.add("-an");
        entry.add("-c:v");
        entry.add("libx264");
        entry.add("-f");
        entry.add("rtp");
        entry.add("rtp://" + clientAddress + ":" + port);

        return entry;
    }
}