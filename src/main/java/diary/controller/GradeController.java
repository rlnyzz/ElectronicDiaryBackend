package diary.controller;

import diary.domain.Grade;
import diary.domain.GradeNote;
import diary.domain.GradeStatus;
import diary.dto.BulkActionRequest;
import diary.dto.GradeCreateRequest;
import diary.dto.GradeDto;
import diary.dto.NoteCreateRequest;
import diary.dto.NoteDto;
import diary.repository.GradeNoteRepository;
import diary.repository.GradeRepository;
import diary.service.GradeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/grades")
public class GradeController {
    private final GradeService gradeService;
    private final GradeNoteRepository noteRepo;
    private final GradeRepository gradeRepo;

    public GradeController(GradeService gradeService, GradeNoteRepository noteRepo, GradeRepository gradeRepo) {
        this.gradeService = gradeService;
        this.noteRepo = noteRepo;
        this.gradeRepo = gradeRepo;
    }

    @GetMapping
    public ResponseEntity<Page<GradeDto>> getGrades(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) GradeStatus status,
            @RequestParam(required = false) Boolean archived,
            @PageableDefault(size = 20, sort = "date") Pageable pageable) {
        return ResponseEntity.ok(gradeService.getGrades(search, status, archived, pageable));
    }

    @PostMapping
    public ResponseEntity<GradeDto> createGrade(@Valid @RequestBody GradeCreateRequest request) {
        String email = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return ResponseEntity.status(HttpStatus.CREATED).body(gradeService.createGrade(request, email));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> archiveGrade(@PathVariable UUID id) {
        String email = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        gradeService.archiveGrade(id, email);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/restore")
    public ResponseEntity<Void> restoreGrade(@PathVariable UUID id) {
        String email = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        gradeService.restoreGrade(id, email);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/bulk")
    public ResponseEntity<Void> bulkAction(@RequestBody BulkActionRequest request) {
        String email = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        gradeService.bulkAction(request, email);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/notes")
    public ResponseEntity<List<NoteDto>> getNotes(@PathVariable UUID id) {
        List<NoteDto> dtos = noteRepo.findByGradeIdOrderByCreatedAtDesc(id).stream().map(n -> {
            NoteDto dto = new NoteDto();
            dto.setId(n.getId());
            dto.setText(n.getText());
            dto.setAuthorEmail(n.getAuthorEmail());
            dto.setCreatedAt(n.getCreatedAt());
            return dto;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PostMapping("/{id}/notes")
    public ResponseEntity<Void> addNote(@PathVariable UUID id, @RequestBody NoteCreateRequest request) {
        String email = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Grade grade = gradeRepo.findById(id).orElseThrow(() -> new RuntimeException("Оценка не найдена"));
        
        GradeNote note = new GradeNote();
        note.setGrade(grade);
        note.setText(request.getText());
        note.setAuthorEmail(email);
        noteRepo.save(note);
        return ResponseEntity.ok().build();
    }
}