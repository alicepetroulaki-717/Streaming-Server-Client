package util;

import model.VideoFile;
import model.VideoResolution;

import java.io.File;

public class VideoNameParser {

    public static boolean isValidType(String type) {
        if (type == null) {
            return false;
        }

        return type.equalsIgnoreCase("mp4")
                || type.equalsIgnoreCase("mkv")
                || type.equalsIgnoreCase("avi");
    }

    public static boolean isValidResolution(String analysi) {
        return VideoResolution.fromText(analysi) != null;
    }

    public static String findTypeFromFileName(String fileName) {
        int fullstopIndex = fileName.lastIndexOf('.');

        if (fullstopIndex == -1 || fullstopIndex == fileName.length() - 1) {
            return null;
        }

        return fileName.substring(fullstopIndex + 1);
    }

    public static String findFileNameWithoutEnd(String fileName) {
        int fullstopIndex = fileName.lastIndexOf('.');

        if (fullstopIndex == -1) {
            return fileName;
        }

        return fileName.substring(0, fullstopIndex);
    }

    public static String findVideoNameFromFileName(String fileName) {
        String fileNameWithoutEnd = findFileNameWithoutEnd(fileName);
        int lastDashIndex = fileNameWithoutEnd.lastIndexOf('-');

        if (lastDashIndex == -1) {
            return null;
        }

        return fileNameWithoutEnd.substring(0, lastDashIndex);
    }

    public static String findResolutionFromFileName(String onomaArxeiou) {
        String fileNameWithoutEnd = findFileNameWithoutEnd(onomaArxeiou);
        int lastDashIndex = fileNameWithoutEnd.lastIndexOf('-');

        if (lastDashIndex == -1 || lastDashIndex == fileNameWithoutEnd.length() - 1) {
            return null;
        }

        return fileNameWithoutEnd.substring(lastDashIndex + 1);
    }

    public static boolean isValidVideoNameFile(String fileName) {
        String videoName = findVideoNameFromFileName(fileName);
        String resolution = findResolutionFromFileName(fileName);
        String type = findTypeFromFileName(fileName);

        return videoName != null
                && !videoName.isBlank()
                && isValidResolution(resolution)
                && isValidType(type);
    }

    public static VideoFile createVideoFromFile(File file) {
        String fileName = file.getName();

        if (!isValidVideoNameFile(fileName)) {
            return null;
        }

        String videoName = findVideoNameFromFileName(fileName);
        String resolution = findResolutionFromFileName(fileName);
        String type = findTypeFromFileName(fileName);
        String filePath = file.getPath();

        return new VideoFile(videoName, resolution, type, filePath);
    }

    public static boolean ifLesserResolution(String initialResolution, String secondResolution) {
        VideoResolution initialObjResolution = VideoResolution.fromText(initialResolution);
        VideoResolution secondObjResolution = VideoResolution.fromText(secondResolution);

        if (initialObjResolution == null || secondObjResolution == null) {
            return false;
        }

        return initialObjResolution.getValue() <= secondObjResolution.getValue();
    }

    public static String findMaxResolution(String initialResolution, String secondResolution) {
        VideoResolution initialObjResolution = VideoResolution.fromText(initialResolution);
        VideoResolution secondObjResolution = VideoResolution.fromText(secondResolution);

        if (initialObjResolution == null && secondObjResolution == null) {
            return null;
        }

        if (initialObjResolution == null) {
            return secondResolution;
        }

        if (secondObjResolution == null) {
            return initialResolution;
        }

        if (initialObjResolution.getValue() >= secondObjResolution.getValue()) {
            return initialResolution;
        }

        return secondResolution;
    }
}