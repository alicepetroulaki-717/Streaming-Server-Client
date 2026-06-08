package server;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import model.VideoResolution;
import model.VideoFile;
import util.VideoNameParser;

public class VideoConverter {
    private String videoFilePath;
    private String FfmpegCommand;

    public VideoConverter(String videoFilePath, String FfmpegCommand) {
        this.videoFilePath = videoFilePath;
        this.FfmpegCommand = FfmpegCommand;
    }

    public void createMissingVideos(Map<String, List<VideoFile>> videoMap) {
        for (String videoName : videoMap.keySet()) {
            List<VideoFile> videoList = videoMap.get(videoName);
            createMissingVideoFiles(videoName, videoList);
        }
    }

    private void createMissingVideoFiles(String videoName, List<VideoFile> videoList) {
        String[] types = {"mp4", "mkv", "avi"};
        VideoResolution[] availableResolutions = VideoResolution.values();

        String maxResolution = findMaxResolution(videoList);
        VideoFile referenceFile = findReferenceFile(videoList);

        if (maxResolution == null || referenceFile == null) {
            System.out.println("Αδυναμία εύρεσης αρχείου αναφοράς για την ταινία: " + videoName);
            return;
        }

        for (VideoResolution resolution : availableResolutions) {
            if (!VideoNameParser.ifLesserResolution(resolution.getDescription(), maxResolution)) {
                continue;
            }

            for (String videoType : types) {
                boolean alreadyExisting = fileExists(videoList, resolution.getDescription(), videoType);

                if (!alreadyExisting) {
                    String newFileName = videoName + "-" + resolution.getDescription() + "." + videoType;
                    String outputPathInfo = videoFilePath + File.separator + newFileName;

                    System.out.println("Λείπει το αρχείο: " + newFileName);
                    System.out.println("Ξεκινά δημιουργία νέου αρχείου...");

                    boolean conversionCompletion = startConversion(
                            referenceFile.getFilePath(),
                            outputPathInfo,
                            resolution.getValue()
                    );

                    if (conversionCompletion) {
                        System.out.println("Η δημιουργία ολοκληρώθηκε επιτυχώς για το αρχείο: " + newFileName);
                    } else {
                        System.out.println("Αποτυχία δημιουργίας για το αρχείο: " + newFileName);
                    }
                }
            }
        }
    }

    private String findMaxResolution(List<VideoFile> videoList) {
        String maxResolution = null;

        for (VideoFile videoArxeio : videoList) {
            maxResolution = VideoNameParser.findMaxResolution(maxResolution, videoArxeio.getResolution());
        }

        return maxResolution;
    }

    private VideoFile findReferenceFile(List<VideoFile> videoList) {
        if (videoList == null || videoList.isEmpty()) {
            return null;
        }

        VideoFile idealFile = videoList.get(0);

        for (VideoFile videoFile : videoList) {
            String currentResolution = videoFile.getResolution();
            String bestResolution = idealFile.getResolution();

            String maxResolution = VideoNameParser.findMaxResolution(currentResolution, bestResolution);

            if (maxResolution != null && maxResolution.equals(currentResolution)) {
                idealFile = videoFile;
            }
        }

        return idealFile;
    }

    private boolean fileExists(List<VideoFile> videoList, String resolution, String type) {
        for (VideoFile videoFile : videoList) {
            boolean sameResolution = videoFile.getResolution().equalsIgnoreCase(resolution);
            boolean sameType = videoFile.getType().equalsIgnoreCase(type);

            if (sameResolution && sameType) {
                return true;
            }
        }

        return false;
    }

    private boolean startConversion(String inputPath, String outputPath, int resolutionHeight) {
        List<String> entoli = new ArrayList<>();
        entoli.add(FfmpegCommand);
        entoli.add("-i");
        entoli.add(inputPath);
        entoli.add("-vf");
        entoli.add("scale=-2:" + resolutionHeight);
        entoli.add("-y");
        entoli.add(outputPath);

        ProcessBuilder processBuilder = new ProcessBuilder(entoli);
        processBuilder.redirectErrorStream(true);

        try {
            Process process = processBuilder.start();
            int exitCode = process.waitFor();

            return exitCode == 0;
        } catch (IOException | InterruptedException e) {
            System.out.println("Παρουσιάστηκε σφάλμα κατά τη μετατροπή βίντεο: " + e.getMessage());
            return false;
        }
    }
}