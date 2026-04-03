package com.fullstackcrud.tasktracker.config;

import com.fullstackcrud.tasktracker.entity.Category;
import com.fullstackcrud.tasktracker.entity.Task;
import com.fullstackcrud.tasktracker.entity.TaskPriority;
import com.fullstackcrud.tasktracker.entity.TaskStatus;
import com.fullstackcrud.tasktracker.entity.User;
import com.fullstackcrud.tasktracker.repository.CategoryRepository;
import com.fullstackcrud.tasktracker.repository.TaskRepository;
import com.fullstackcrud.tasktracker.repository.UserRepository;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedData(
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            TaskRepository taskRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            if (userRepository.count() > 0) {
                return;
            }

            User alice = userRepository.save(new User(null, "Alice Johnson", "alice@example.com", passwordEncoder.encode("password123")));
            User brian = userRepository.save(new User(null, "Brian Lee", "brian@example.com", passwordEncoder.encode("password123")));
            User diana = userRepository.save(new User(null, "Diana Reed", "diana@example.com", passwordEncoder.encode("password123")));

            Category planning = categoryRepository.save(new Category(null, "Planning", "Backlog and roadmap work"));
            Category engineering = categoryRepository.save(new Category(null, "Engineering", "Implementation-focused tasks"));
            Category qa = categoryRepository.save(new Category(null, "QA", "Validation and release readiness"));

            Task backlog = new Task();
            backlog.setTitle("Set up project backlog");
            backlog.setDescription("Create the initial backlog and assign first sprint items.");
            backlog.setPriority(TaskPriority.HIGH);
            backlog.setStatus(TaskStatus.IN_PROGRESS);
            backlog.setDueDate(LocalDate.now().plusDays(5));
            backlog.setCreator(alice);
            backlog.setAssignee(brian);
            backlog.setCategory(planning);
            taskRepository.save(backlog);

            Task api = new Task();
            api.setTitle("Review API contract");
            api.setDescription("Validate endpoint payloads before frontend integration.");
            api.setPriority(TaskPriority.MEDIUM);
            api.setStatus(TaskStatus.TODO);
            api.setDueDate(LocalDate.now().plusDays(8));
            api.setCreator(alice);
            api.setAssignee(diana);
            api.setCategory(engineering);
            taskRepository.save(api);

            Task regression = new Task();
            regression.setTitle("Run regression checklist");
            regression.setDescription("Execute smoke coverage before stakeholder demo.");
            regression.setPriority(TaskPriority.LOW);
            regression.setStatus(TaskStatus.DONE);
            regression.setDueDate(LocalDate.now().minusDays(1));
            regression.setCreator(brian);
            regression.setAssignee(diana);
            regression.setCategory(qa);
            taskRepository.save(regression);
        };
    }
}
