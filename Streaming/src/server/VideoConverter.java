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
    private final String videoFilePath;
    private final String ffmpegCommand;

    public VideoConverter(String videoFilePath, String FfmpegCommand) {
        this.videoFilePath = videoFilePath;
        this.ffmpegCommand = FfmpegCommand;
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
            System.out.println("Could not find file for video: " + videoName);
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

                    System.out.println("Missing file: " + newFileName);
                    System.out.println("New file creation started");

                    boolean conversionCompletion = startConversion(
                            referenceFile.getFilePath(),
                            outputPathInfo,
                            resolution.getValue()
                    );

                    if (conversionCompletion) {
                        System.out.println("File creation completed for: " + newFileName);
                    } else {
                        System.out.println("File creation failed for: " + newFileName);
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
        List<String> command = new ArrayList<>();

        command.add(ffmpegCommand);

        command.add("-nostdin");

        command.add("-y");

        command.add("-i");
        command.add(inputPath);

        command.add("-vf");
        command.add("scale=-2:" + resolutionHeight);

        command.add("-preset");
        command.add("ultrafast");

        command.add(outputPath);

        ProcessBuilder processBuilder = new ProcessBuilder(command);

        processBuilder.redirectErrorStream(true);
        processBuilder.redirectOutput(ProcessBuilder.Redirect.INHERIT);

        try {
            Process process = processBuilder.start();
            int exitCode = process.waitFor();

            return exitCode == 0;
        } catch (IOException e) {
            System.out.println("Error while converting video: " + e.getMessage());
            return false;
        } catch (InterruptedException e) {
            System.out.println("Video conversion was interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
            return false;
        }
    }
}