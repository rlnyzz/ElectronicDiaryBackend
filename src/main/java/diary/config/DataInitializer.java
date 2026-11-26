package diary.config;

import diary.domain.UserAccount;
import diary.repository.UserAccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {
    private final UserAccountRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminName;
    private final String adminPassword;

    public DataInitializer(UserAccountRepository userRepo, PasswordEncoder passwordEncoder,
                           @Value("${app.bootstrap.email}") String adminEmail,
                           @Value("${app.bootstrap.name}") String adminName,
                           @Value("${app.bootstrap.password}") String adminPassword) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminName = adminName;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        // Проверяем, есть ли уже такой пользователь в БД
        if (userRepo.findByEmail(adminEmail).isEmpty()) {
            UserAccount admin = new UserAccount();
            admin.setEmail(adminEmail);
            admin.setFullName(adminName);
            // Шифруем пароль из .env перед сохранением
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setRoles(Set.of("ADMIN"));
            admin.setEnabled(true);
            userRepo.save(admin);
            System.out.println("✅ Администратор успешно создан: " + adminEmail);
        }
    }
}