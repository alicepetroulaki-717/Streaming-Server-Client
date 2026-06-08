package client;

import java.util.Random;

public class ConnectionSpeedEstimator {

    public double estimateConnectionSpeed() {

        long startTime = System.nanoTime();

        try {
            Thread.sleep(1200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        long endTime = System.nanoTime();
        double elapsedSeconds = (endTime - startTime) / 1_000_000_000.0;

        double simulatedDownloadedMb = 4.0 + Math.random() * 8.0;
        double speedMbps = simulatedDownloadedMb / elapsedSeconds;

        return Math.round(speedMbps * 100.0) / 100.0;

    }
}