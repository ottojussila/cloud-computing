package fi.vamk.cloudcomputing.group3.server.repository;

import fi.vamk.cloudcomputing.group3.server.entity.SupportGuide;
import fi.vamk.cloudcomputing.group3.server.entity.SupportGuideId;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SupportGuideRepository extends JpaRepository<SupportGuide, SupportGuideId> {

    List<SupportGuide> findByStatusOrderByTitleAsc(String status);

    Optional<SupportGuide> findByGuideIdAndStatus(String guideId, String status);

    @Query(value = """
        SELECT *
        FROM support_guides
        WHERE status = :status
          AND search_vector @@ websearch_to_tsquery('simple', :q)
        ORDER BY ts_rank(search_vector, websearch_to_tsquery('simple', :q)) DESC, title ASC
        """, nativeQuery = true)
    List<SupportGuide> fullTextSearch(@Param("q") String query, @Param("status") String status);
}