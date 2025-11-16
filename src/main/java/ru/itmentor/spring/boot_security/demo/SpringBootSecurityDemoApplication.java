package ru.itmentor.spring.boot_security.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import ru.itmentor.spring.boot_security.demo.model.Role;
import ru.itmentor.spring.boot_security.demo.model.User;
import ru.itmentor.spring.boot_security.demo.service.RoleService;
import ru.itmentor.spring.boot_security.demo.service.UserService;

import java.util.Arrays;
import java.util.HashSet;

@SpringBootApplication
public class SpringBootSecurityDemoApplication {

    @Bean
    public CommandLineRunner init(RoleService roleService, UserService userService) {
        return args -> {
            Role adminRole = roleService.getByName("ADMIN");
            if (adminRole == null) adminRole = roleService.save(new Role("ADMIN"));

            Role userRole = roleService.getByName("USER");
            if (userRole == null) userRole = roleService.save(new Role("USER"));

            if (userService.getByUsername("admin") == null) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword("admin"); // закодируется в service
                admin.setFirstName("Super");
                admin.setLastName("Admin");
                admin.setRoles(new HashSet<>(Arrays.asList(adminRole, userRole)));
                userService.save(admin);
            }
        };
    }


    public static void main(String[] args) {
		SpringApplication.run(SpringBootSecurityDemoApplication.class, args);
	}

}
