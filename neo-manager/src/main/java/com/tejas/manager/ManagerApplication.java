package com.tejas.manager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

@SpringBootApplication
@EnableScheduling
@EnableWebSecurity
public class ManagerApplication {

	public static void main(String[] args) {
		SpringApplication.run(ManagerApplication.class, args);
	}

}


// package com.tejas.manager;

// import com.tejas.manager.entity.User;
// import com.tejas.manager.repository.UserRepository;
// // import com.tejas.manager.entity.UserGroup;
// // import com.tejas.manager.repository.UserGroupRepository;

// import lombok.extern.slf4j.Slf4j;

// import org.springframework.boot.CommandLineRunner;
// import org.springframework.boot.SpringApplication;
// import org.springframework.boot.autoconfigure.SpringBootApplication;
// import org.springframework.context.annotation.Bean;
// import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

// @Slf4j
// @SpringBootApplication
// public class ManagerApplication {

// public static void main(String[] args) {
// SpringApplication.run(ManagerApplication.class, args);
// }

// @Bean
// public CommandLineRunner initializeData(UserRepository userRepository) {
// return args -> {
// // Check if the NMS-Admin group already exists
// // if (userGroupRepository.findByGroupName("nms-admin").isEmpty()) {
// if (userRepository.findByUsername("admin").isEmpty()) {

// // Create the admin user
// User adminUser = new User();
// adminUser.setUsername("admin");
// String hardcodedPassword = "Admin@123#";
// BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
// String hashedPassword = passwordEncoder.encode(hardcodedPassword);
// adminUser.setPasswd(hashedPassword);
// adminUser.setRole(User.Role.ADMIN);

// // // Create the NMS-Admin group
// // UserGroup nmsAdminGroup = new UserGroup();
// // nmsAdminGroup.setGroupName("nms-admin");
// // nmsAdminGroup.setManager(adminUser);
// // nmsAdminGroup.addUser(adminUser);

// // Save the group and the user
// // userGroupRepository.save(nmsAdminGroup);
// userRepository.save(adminUser);

// log.info("Admin user created successfully.");
// } else {
// log.info("Admin User already exists.");
// }
// };
// }
// }
