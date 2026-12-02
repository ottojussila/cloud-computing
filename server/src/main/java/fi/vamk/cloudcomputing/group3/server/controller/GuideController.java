package fi.vamk.cloudcomputing.group3.server.controller;

import fi.vamk.cloudcomputing.group3.server.entity.SupportGuide;
import fi.vamk.cloudcomputing.group3.server.repository.SupportGuideRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/guides")
public class GuideController {

    private final SupportGuideRepository guideRepository;

    public GuideController(SupportGuideRepository guideRepository) {
        this.guideRepository = guideRepository;
    }

    @GetMapping
    public List<SupportGuide> searchGuides(
            @RequestParam(name = "q", defaultValue = "") String q,
            @RequestParam(name = "status", defaultValue = "current") String status) {
        String trimmed = q.trim();
        if (trimmed.isEmpty()) {
            return guideRepository.findByStatusOrderByTitleAsc(status);
        }
        return guideRepository.fullTextSearch(trimmed, status);
    }

    @GetMapping("/{guideId}")
    public SupportGuide getCurrentGuide(@PathVariable String guideId) {
        return guideRepository.findByGuideIdAndStatus(guideId, "current")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Current guide not found"));
    }
}