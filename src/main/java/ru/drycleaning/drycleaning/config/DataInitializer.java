
package ru.drycleaning.drycleaning.config;

import ru.drycleaning.drycleaning.entity.User;
import ru.drycleaning.drycleaning.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner createDirector(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {
            if (!userRepository.existsByEmail("director@cle anstyle.ru".replace(" ", ""))) {

                User director = new User();

                director.setName("Директор");
                director.setEmail("director@cleanstyle.ru");
                director.setPassword(passwordEncoder.encode("Director123!"));
                director.setRole("DIRECTOR");
                director.setActive(true);

                userRepository.save(director);
            }
        };
    }
}
