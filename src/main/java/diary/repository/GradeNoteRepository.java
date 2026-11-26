package diary.repository;

import diary.domain.GradeNote;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface GradeNoteRepository extends JpaRepository<GradeNote, UUID> {
    List<GradeNote> findByGradeIdOrderByCreatedAtDesc(UUID gradeId);
}