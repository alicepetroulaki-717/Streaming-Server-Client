package client;

import java.util.logging.Logger;

public class ConnectionSpeedEstimator {

    private static final Logger logger = Logger.getLogger(ConnectionSpeedEstimator.class.getName());

    public double estimateConnectionSpeed() {
        long startTime = System.nanoTime();

        try {
            Thread.sleep(1200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warning("Speed estimation was interrupted");
        }

        long endTime = System.nanoTime();
        double elapsedSeconds = (endTime - startTime) / 1_000_000_000.0;

        double simulatedDownloadedMb = 4.0 + Math.random() * 8.0;
        double speedMbps = simulatedDownloadedMb / elapsedSeconds;

        double roundedSpeed = Math.round(speedMbps * 100.0) / 100.0;

        logger.info("Estimated connection speed: " + roundedSpeed + " Mbps");

        return roundedSpeed;
    }
}