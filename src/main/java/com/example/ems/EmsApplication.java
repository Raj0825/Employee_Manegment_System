package com.example.ems;

import com.example.ems.model.*;
import com.example.ems.repo.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class EmsApplication {
    public static void main(String[] args) { SpringApplication.run(EmsApplication.class, args); }

    @Bean
    CommandLineRunner seed(UserRepo users, DepartmentRepo depts, PasswordEncoder enc) {
        return args -> {
            if (users.count() == 0) {
                users.save(new AppUser(null, "admin", enc.encode("admin123"), "ADMIN"));
                users.save(new AppUser(null, "employee", enc.encode("emp123"), "EMPLOYEE"));
            }
            if (depts.count() == 0) {
                for (String n : new String[]{"Engineering", "HR", "Sales"}) {
                    Department d = new Department(); d.setName(n); depts.save(d);
                }
            }
        };
    }
}
