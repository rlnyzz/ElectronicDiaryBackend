package diary.service;

import diary.domain.Grade;
import diary.domain.GradeStatus;
import diary.domain.Student;
import diary.dto.BulkActionRequest;
import diary.dto.GradeCreateRequest;
import diary.dto.GradeDto;
import diary.repository.GradeRepository;
import diary.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class GradeService {
    private final GradeRepository gradeRepo;
    private final StudentRepository studentRepo;
    private final AuditService auditService;

    public GradeService(GradeRepository gradeRepo, StudentRepository studentRepo, AuditService auditService) {
        this.gradeRepo = gradeRepo;
        this.studentRepo = studentRepo;
        this.auditService = auditService;
    }

    @Transactional
    public GradeDto createGrade(GradeCreateRequest request, String userEmail) {
        Student student = studentRepo.findById(request.getStudentId())
                .orElseThrow(() -> new RuntimeException("Ученик не найден"));

        Grade grade = new Grade();
        grade.setStudent(student);
        grade.setSubject(request.getSubject());
        grade.setValue(request.getValue());
        grade.setDate(request.getDate());
        grade.setStatus(GradeStatus.ACTIVE);
        grade.setCreatedAt(LocalDateTime.now());
        grade.setUpdatedAt(LocalDateTime.now());

        grade = gradeRepo.save(grade);
        auditService.log(userEmail, "CREATE_GRADE", "GRADE", grade.getId(), "Создана оценка по предмету " + grade.getSubject());

        return mapToDto(grade);
    }

    public Page<GradeDto> getGrades(String search, GradeStatus status, Boolean archived, Pageable pageable) {
        Specification<Grade> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (search != null && !search.isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("subject")), "%" + search.toLowerCase() + "%"));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (archived != null) {
                predicates.add(cb.equal(root.get("archived"), archived));
            } else {
                predicates.add(cb.equal(root.get("archived"), false));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return gradeRepo.findAll(spec, pageable).map(this::mapToDto);
    }

    @Transactional
    public void archiveGrade(UUID id, String userEmail) {
        Grade grade = gradeRepo.findById(id).orElseThrow(() -> new RuntimeException("Оценка не найдена"));
        grade.setArchived(true);
        gradeRepo.save(grade);
        auditService.log(userEmail, "ARCHIVE_GRADE", "GRADE", grade.getId(), "Оценка отправлена в архив");
    }

    @Transactional
    public void restoreGrade(UUID id, String userEmail) {
        Grade grade = gradeRepo.findById(id).orElseThrow(() -> new RuntimeException("Оценка не найдена"));
        grade.setArchived(false);
        gradeRepo.save(grade);
        auditService.log(userEmail, "RESTORE_GRADE", "GRADE", grade.getId(), "Оценка восстановлена из архива");
    }

    @Transactional
    public void bulkAction(BulkActionRequest request, String userEmail) {
        List<Grade> grades = gradeRepo.findAllById(request.getIds());
        
        for (Grade grade : grades) {
            if ("ARCHIVE".equals(request.getAction())) {
                grade.setArchived(true);
            } else if ("RESTORE".equals(request.getAction())) {
                grade.setArchived(false);
            } else if ("CHANGE_STATUS".equals(request.getAction())) {
                grade.setStatus(GradeStatus.valueOf(request.getNewStatus()));
            }
        }
        gradeRepo.saveAll(grades);
        auditService.log(userEmail, "BULK_ACTION", "GRADE", null, "Массовая операция: " + request.getAction());
    }

    private GradeDto mapToDto(Grade grade) {
        GradeDto dto = new GradeDto();
        dto.setId(grade.getId());
        dto.setStudentId(grade.getStudent().getId());
        dto.setSubject(grade.getSubject());
        dto.setValue(grade.getValue());
        dto.setDate(grade.getDate());
        dto.setStatus(grade.getStatus().name());
        dto.setVersion(grade.getVersion());
        dto.setArchived(grade.isArchived());
        return dto;
    }
}