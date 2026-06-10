package server;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import model.TransportProtocol;
import model.VideoFile;

public class StreamingStatisticsLogger {

    private static final String LOG_FOLDER = "logs";
    private static final String STATISTICS_FILE = "statistics.txt";
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public void logStreamRequest(
            String clientAddress,
            VideoFile videoFile,
            TransportProtocol protocol,
            int port
    ) {
        createLogsFolderIfNeeded();

        String logLine = LocalDateTime.now().format(FORMATTER)
                + " | Client: " + clientAddress
                + " | Video: " + videoFile.fullFile()
                + " | Resolution: " + videoFile.getResolution()
                + " | Format: " + videoFile.getType()
                + " | Protocol: " + protocol
                + " | Port: " + port
                + System.lineSeparator();

        try (FileWriter writer = new FileWriter(LOG_FOLDER + File.separator + STATISTICS_FILE, true)) {
            writer.write(logLine);
        } catch (IOException e) {
            System.out.println("Could not write statistics: " + e.getMessage());
        }
    }

    private void createLogsFolderIfNeeded() {
        File logsFolder = new File(LOG_FOLDER);

        if (!logsFolder.exists()) {
            logsFolder.mkdirs();
        }
    }
}