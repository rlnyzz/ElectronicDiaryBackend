package diary.controller;

import diary.dto.UserCreateRequest;
import diary.dto.UserUpdateRequest;
import diary.repository.AuditEventRepository;
import diary.service.AdminService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final AdminService adminService;
    private final AuditEventRepository auditRepo;

    public AdminController(AdminService adminService, AuditEventRepository auditRepo) {
        this.adminService = adminService;
        this.auditRepo = auditRepo;
    }

    @PostMapping("/users")
    public ResponseEntity<Void> createUser(@RequestBody UserCreateRequest request) {
        adminService.createUser(request);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<Void> updateUser(@PathVariable UUID id, @RequestBody UserUpdateRequest request) {
        adminService.updateUser(id, request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/users/{id}/reset-password")
    public ResponseEntity<Void> resetPassword(@PathVariable UUID id) {
        adminService.resetPassword(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/audit")
    public ResponseEntity<Page<diary.domain.AuditEvent>> getAudit(
            @PageableDefault(size = 20, sort = "timestamp") Pageable pageable) {
        return ResponseEntity.ok(auditRepo.findAll(pageable));
    }
}