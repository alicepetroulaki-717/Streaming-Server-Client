package server;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.VideoFile;
import util.VideoNameParser;

public class VideoLibrary {
    private final String videoFilePath;
    private final List<VideoFile> videoList;

    public VideoLibrary(String videoFilePath) {
        this.videoFilePath = videoFilePath;
        this.videoList = new ArrayList<>();
    }

    public void loadVideoFiles() {
        videoList.clear();

        File videoFile = new File(videoFilePath);

        if (!videoFile.exists()) {
            System.out.println("Folder for videos does not exist: " + videoFilePath);
            return;
        }

        if (!videoFile.isDirectory()) {
            System.out.println("Path does not match the folder: " + videoFilePath);
            return;
        }

        File[] files = videoFile.listFiles();

        if (files == null) {
            System.out.println("Could not read files from folder");
            return;
        }

        for (File file : files) {
            if (!file.isFile()) {
                continue;
            }

            VideoFile videoFromFile = VideoNameParser.createVideoFromFile(file);

            if (videoFromFile != null) {
                videoList.add(videoFromFile);
                System.out.println("Found valid video file: " + videoFromFile.fullFile());
            } else {
                System.out.println("Skipping invalid file: " + file.getName());
            }
        }

        System.out.println("Loading files completed. Valid files: " + videoList.size());
    }

    public List<VideoFile> findListOfVideoFiles() {
        return videoList;
    }

    public List<VideoFile> findVideoByType(String type) {
        List<VideoFile> filteredVideoList = new ArrayList<>();

        for (VideoFile videoFile : videoList) {
            if (videoFile.getType().equalsIgnoreCase(type)) {
                filteredVideoList.add(videoFile);
            }
        }

        return filteredVideoList;
    }

    public List<VideoFile> findVideoByResolutionAndType(String type, String maxResolution) {
        List<VideoFile> filteredVideoList = new ArrayList<>();

        for (VideoFile videoFile : videoList) {
            boolean hasCorrectType = videoFile.getType().equalsIgnoreCase(type);
            boolean hasCorrectResolution = VideoNameParser.ifLesserResolution(videoFile.getResolution(), maxResolution);

            if (hasCorrectType && hasCorrectResolution) {
                filteredVideoList.add(videoFile);
            }
        }

        return filteredVideoList;
    }

    public Map<String, List<VideoFile>> groupVideos() {
        Map<String, List<VideoFile>> videoMap = new HashMap<>();

        for (VideoFile videoFile : videoList) {
            String videoName = videoFile.getVideoName();

            if (!videoMap.containsKey(videoName)) {
                videoMap.put(videoName, new ArrayList<>());
            }

            videoMap.get(videoName).add(videoFile);
        }

        return videoMap;
    }

    public void displayAllVideos() {
        if (videoList.isEmpty()) {
            System.out.println("No available video files");
            return;
        }

        System.out.println("Available video files:");
        for (VideoFile videoFile : videoList) {
            System.out.println("- " + videoFile.fullFile());
        }
    }
}