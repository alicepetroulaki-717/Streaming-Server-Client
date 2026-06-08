package server;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.VideoFile;
import util.VideoNameParser;

public class VideoLibrary {
    private String videoFilePath;
    private List<VideoFile> videoList;

    public VideoLibrary(String videoFilePath) {
        this.videoFilePath = videoFilePath;
        this.videoList = new ArrayList<>();
    }

    public void loadVideoFiles() {
        videoList.clear();

        File videoFile = new File(videoFilePath);

        if (!videoFile.exists()) {
            System.out.println("Ο φάκελος των βίντεο δεν υπάρχει: " + videoFilePath);
            return;
        }

        if (!videoFile.isDirectory()) {
            System.out.println("Το μονοπάτι δεν αντιστοιχεί σε φάκελο: " + videoFilePath);
            return;
        }

        File[] files = videoFile.listFiles();

        if (files == null) {
            System.out.println("Δεν ήταν δυνατή η ανάγνωση των αρχείων του φακέλου βίντεο.");
            return;
        }

        for (File file : files) {
            if (!file.isFile()) {
                continue;
            }

            VideoFile videoFromFile = VideoNameParser.createVideoFromFile(file);

            if (videoFromFile != null) {
                videoList.add(videoFromFile);
                System.out.println("Βρέθηκε έγκυρο αρχείο βίντεο: " + videoFromFile.fullFile());
            } else {
                System.out.println("Παραλείπεται μη έγκυρο αρχείο: " + file.getName());
            }
        }

        System.out.println("Η φόρτωση των αρχείων ολοκληρώθηκε. Συνολικά έγκυρα αρχεία: " + videoList.size());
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
            System.out.println("Δεν υπάρχουν διαθέσιμα αρχεία βίντεο.");
            return;
        }

        System.out.println("Διαθέσιμα αρχεία βίντεο:");
        for (VideoFile videoFile : videoList) {
            System.out.println("- " + videoFile.fullFile());
        }
    }
}