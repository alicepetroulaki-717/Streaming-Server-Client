package model;

public class VideoFile {

    private final String videoName;
    private final String resolution;
    private final String type;
    private final String filePath;

    public VideoFile(String videoName, String resolution, String type, String filePath) {
        this.videoName = videoName;
        this.resolution = resolution;
        this.type = type;
        this.filePath = filePath;
    }

    public String getVideoName() {
        return videoName;
    }

    public String getResolution() {
        return resolution;
    }

    public String getType() {
        return type;
    }

    public String getFilePath() {
        return filePath;
    }

    public String fullFile() {
        return videoName + "-" + resolution + "." + type;
    }

    @Override
    public String toString() {
        return "Video: " + videoName +
                ", Resolution: " + resolution +
                ", Type: " + type +
                ", Path: " + filePath;
    }
}