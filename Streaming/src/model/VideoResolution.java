package model;

public enum VideoResolution {
    P240("240p", 240),
    P360("360p", 360),
    P480("480p", 480),
    P720("720p", 720),
    P1080("1080p", 1080);

    private String description;
    private int value;

    VideoResolution(String description, int value) {
        this.description = description;
        this.value = value;
    }

    public String getDescription() {
        return description;
    }

    public int getValue() {
        return value;
    }

    public static VideoResolution fromText(String text) {
        for (VideoResolution resolution : VideoResolution.values()) {
            if (resolution.getDescription().equalsIgnoreCase(text)) {
                return resolution;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return description;
    }
}