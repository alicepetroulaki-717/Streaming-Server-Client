package model;

public class VideoFile {
    private String videoName;
    private String resolution;
    private String type;
    private String filePath;

    public VideoFile(String videoName, String resolution, String type, String filePath) {
        this.videoName = videoName;
        this.resolution = resolution;
        this.type = type;
        this.filePath = filePath;
    }

    public String getVideoName() {
        return videoName;
    }

    public void setVideoName(String videoName) {
        this.videoName = videoName;
    }

    public String getResolution() {
        return resolution;
    }

    public void setResolution(String resolution) {
        this.resolution = resolution;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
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