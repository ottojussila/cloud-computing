package fi.vamk.cloudcomputing.group3.client.model;

public record SupportGuide(String guideId, String version, String status, String slug, String title,
                           String markdownContent) {
}
