package config;

import entity.*;
import repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Creates the first admin from environment variables (nobody can self-register as admin). */
@Configuration
public class AdminSeeder {
    @Bean
    CommandLineRunner seedAdmin(UserRepository repo, PasswordEncoder enc,
                                @Value("${admin.email}") String email, @Value("${admin.password}") String pw) {
        return args -> {
            if (!repo.existsByEmail(email))
                repo.save(new User("System Admin", email, "01000000000", enc.encode(pw), Role.ADMIN));
        };
    }
}
