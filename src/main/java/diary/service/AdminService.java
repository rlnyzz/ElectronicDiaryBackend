package diary.service;

import diary.domain.UserAccount;
import diary.dto.UserCreateRequest;
import diary.dto.UserUpdateRequest;
import diary.repository.UserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.UUID;

@Service
public class AdminService {
    private final UserAccountRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    public AdminService(UserAccountRepository userRepo, PasswordEncoder passwordEncoder, AuditService auditService) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    @Transactional
    public UserAccount createUser(UserCreateRequest request) {
        if (userRepo.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Пользователь с таким email уже существует");
        }
        
        String tempPassword = "Temp" + UUID.randomUUID().toString().substring(0, 8) + "!";
        
        UserAccount user = new UserAccount();
        user.setEmail(request.getEmail());
        user.setFullName(request.getFullName());
        user.setPassword(passwordEncoder.encode(tempPassword));
        user.setRoles(request.getRoles() != null ? request.getRoles() : new HashSet<>(List.of("VIEWER")));
        user.setEnabled(true);
        user.setTemporaryPassword(true);
        
        userRepo.save(user);
        auditService.log("SYSTEM", "CREATE_USER", "USER", user.getId(), "Создан пользователь: " + user.getEmail());
        
        System.out.println("Временный пароль для " + user.getEmail() + ": " + tempPassword);
        return user;
    }

    @Transactional
    public void updateUser(UUID id, UserUpdateRequest request) {
        UserAccount user = userRepo.findById(id).orElseThrow(() -> new RuntimeException("Пользователь не найден"));
        if (request.getFullName() != null) user.setFullName(request.getFullName());
        if (request.getRoles() != null) user.setRoles(request.getRoles());
        if (request.getEnabled() != null) user.setEnabled(request.getEnabled());
        userRepo.save(user);
    }

    @Transactional
    public void resetPassword(UUID id) {
        UserAccount user = userRepo.findById(id).orElseThrow(() -> new RuntimeException("Пользователь не найден"));
        String tempPassword = "Temp" + UUID.randomUUID().toString().substring(0, 8) + "!";
        user.setPassword(passwordEncoder.encode(tempPassword));
        user.setTemporaryPassword(true);
        userRepo.save(user);
        auditService.log("SYSTEM", "RESET_PASSWORD", "USER", user.getId(), "Сброшен пароль пользователя: " + user.getEmail());
        System.out.println("Новый временный пароль для " + user.getEmail() + ": " + tempPassword);
    }
}