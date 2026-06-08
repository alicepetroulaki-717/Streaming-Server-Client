package client;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import model.TransportProtocol;

public class ClientPlayer {

    private static final Logger logger = Logger.getLogger(ClientPlayer.class.getName());

    private String entryFfmpeg;

    public ClientPlayer(String entoliFfmpeg) {
        this.entryFfmpeg = entoliFfmpeg;
    }

    public boolean startReceptionAndPlayback(TransportProtocol protocol, int port) {
        List<String> clientEntry = createClientEntry(protocol, port);

        if (clientEntry == null || clientEntry.isEmpty()) {
            System.out.println("Αδυναμία δημιουργίας εντολής λήψης.");
            return false;
        }

        ProcessBuilder processBuilder = new ProcessBuilder(clientEntry);
        processBuilder.redirectErrorStream(true);

        try {
            processBuilder.start();
            System.out.println("Η λήψη και αναπαραγωγή του βίντεο ξεκίνησε.");
            return true;
        } catch (IOException e) {
            System.out.println("Σφάλμα κατά την εκκίνηση της αναπαραγωγής: " + e.getMessage());
            return false;
        }
    }

    private List<String> createClientEntry(TransportProtocol protocol, int port) {
        switch (protocol) {
            case TCP:
                return createTcpEntry(port);
            case UDP:
                return createUdpEntry(port);
            case RTP_UDP:
                return createRtpUdpEntry(port);
            default:
                return null;
        }
    }

    private List<String> createTcpEntry(int receptionPort) {
        List<String> entry = new ArrayList<>();

        entry.add(entryFfmpeg);
        entry.add("-i");
        entry.add("tcp://0.0.0.0:" + receptionPort + "?listen=1");
        entry.add("-f");
        entry.add("sdl");
        entry.add("ParathyroAnaparagogis");

        return entry;
    }

    private List<String> createUdpEntry(int receptionPort) {
        List<String> entry = new ArrayList<>();

        entry.add(entryFfmpeg);
        entry.add("-i");
        entry.add("udp://0.0.0.0:" + receptionPort);
        entry.add("-f");
        entry.add("sdl");
        entry.add("ParathyroAnaparagogis");

        return entry;
    }

    private List<String> createRtpUdpEntry(int receptionPort) {
        List<String> entry = new ArrayList<>();

        entry.add(entryFfmpeg);
        entry.add("-protocol_whitelist");
        entry.add("file,udp,rtp");
        entry.add("-i");
        entry.add("rtp://0.0.0.0:" + receptionPort);
        entry.add("-f");
        entry.add("sdl");
        entry.add("ParathyroAnaparagogis");

        return entry;
    }
}