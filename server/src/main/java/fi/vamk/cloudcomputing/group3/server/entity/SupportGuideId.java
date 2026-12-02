package fi.vamk.cloudcomputing.group3.server.entity;

import java.io.Serializable;
import java.util.Objects;

public class SupportGuideId implements Serializable {

    private String guideId;
    private String version;

    public SupportGuideId() {}

    public SupportGuideId(String guideId, String version) {
        this.guideId = guideId;
        this.version = version;
    }

    public String getGuideId() { return guideId; }
    public void setGuideId(String guideId) { this.guideId = guideId; }

    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SupportGuideId that)) return false;
        return Objects.equals(guideId, that.guideId) && Objects.equals(version, that.version);
    }

    @Override
    public int hashCode() {
        return Objects.hash(guideId, version);
    }
}