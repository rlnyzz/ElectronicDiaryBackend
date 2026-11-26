package diary.service;

import diary.domain.Grade;
import diary.domain.GradeStatus;
import diary.repository.GradeRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AnalyticsService {
    private final GradeRepository gradeRepo;

    public AnalyticsService(GradeRepository gradeRepo) {
        this.gradeRepo = gradeRepo;
    }

    public Map<String, Object> getSummary() {
        List<Grade> all = gradeRepo.findAll();
        long total = all.size();
        long active = all.stream().filter(g -> g.getStatus() == GradeStatus.ACTIVE).count();
        long archived = all.stream().filter(Grade::isArchived).count();
        
        double average = all.stream()
                .filter(g -> g.getStatus() == GradeStatus.ACTIVE)
                .mapToInt(Grade::getValue)
                .average().orElse(0.0);

        Map<String, Long> bySubject = new HashMap<>();
        for (Grade g : all) {
            bySubject.merge(g.getSubject(), 1L, Long::sum);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("totalGrades", total);
        result.put("activeGrades", active);
        result.put("archivedGrades", archived);
        result.put("averageGrade", Math.round(average * 100.0) / 100.0);
        result.put("gradesBySubject", bySubject);
        return result;
    }
}