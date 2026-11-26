package diary.service;

import diary.config.JwtProperties;
import diary.config.JwtService;
import diary.domain.RefreshSession;
import diary.domain.UserAccount;
import diary.dto.ChangePasswordRequest;
import diary.dto.LoginRequest;
import diary.dto.TokenResponse;
import diary.repository.RefreshSessionRepository;
import diary.repository.UserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class UserService {
    private final UserAccountRepository userRepo;
    private final RefreshSessionRepository sessionRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final AuditService auditService;

    public UserService(UserAccountRepository userRepo, RefreshSessionRepository sessionRepo,
                       PasswordEncoder passwordEncoder, JwtService jwtService,
                       JwtProperties jwtProperties, AuditService auditService) {
        this.userRepo = userRepo;
        this.sessionRepo = sessionRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
        this.auditService = auditService;
    }

    @Transactional
    public TokenResponse login(LoginRequest request) {
        UserAccount user = userRepo.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Неверный email или пароль"));

        if (!user.isEnabled()) {
            throw new RuntimeException("Учетная запись отключена");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Неверный email или пароль");
        }

        user.setFailedLoginAttempts(0);
        userRepo.save(user);

        String accessToken = jwtService.generateAccessToken(user.getEmail(), user.getRoles());
        String refreshToken = jwtService.generateRefreshToken();

        RefreshSession session = new RefreshSession();
        session.setUser(user);
        session.setToken(refreshToken);
        session.setExpiresAt(LocalDateTime.now().plusDays(jwtProperties.getRefreshDays()));
        sessionRepo.save(session);

        auditService.log(user.getEmail(), "LOGIN", "USER", user.getId(), "Успешный вход");

        return new TokenResponse(accessToken, refreshToken, user.getEmail(), user.isTemporaryPassword());
    }

    @Transactional
    public void logout(String refreshToken) {
        sessionRepo.findByToken(refreshToken).ifPresent(session -> {
            session.setRevoked(true);
            sessionRepo.save(session);
            auditService.log(session.getUser().getEmail(), "LOGOUT", "USER", session.getUser().getId(), "Выход из системы");
        });
    }

    @Transactional
    public void changePassword(String email, ChangePasswordRequest request) {
        UserAccount user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new RuntimeException("Текущий пароль неверен");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setTemporaryPassword(false); // Снимаем флаг временного пароля
        userRepo.save(user);

        auditService.log(user.getEmail(), "CHANGE_PASSWORD", "USER", user.getId(), "Смена пароля");
    }
}