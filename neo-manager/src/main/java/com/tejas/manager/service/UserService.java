// package com.tejas.manager.service;

// import java.util.*;
// import org.springframework.stereotype.Service;

// import com.tejas.manager.dto.*;
// import com.tejas.manager.entity.*;
// import com.tejas.manager.repository.UserRepository;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

// import jakarta.transaction.Transactional;


// @Service
// public class UserService {

//     @Autowired
//     private UserRepository userRepository;

//     @Autowired
//     private BCryptPasswordEncoder passwordEncoder;

    // public User authenticateUser(User2DTO user2DTO) {

    //     if (user2DTO == null)
    //         throw new NullPointerException("User Info must not be null");

    //     User user = userRepository.findByUsername(user2DTO.getUsername())
    //             .orElseThrow(() -> new IllegalAccessError("User not found with ID: " + user2DTO.getUsername()));

    //     if (!passwordEncoder.matches(user2DTO.getPasswd(), user.getPasswd()))
    //         throw new IllegalAccessError("Invalid User Password");

    //     return user;
    // }

    // public User2DTO createUser (User2DTO user2DTO) {

    //     if (user2DTO == null)
    //         throw new NullPointerException("User2DTO must not be null");

    //     user2DTO.validateDTO(OperationType.CREATE);

    //     if (userRepository.existsByUsername(user2DTO.getUsername()))
    //         throw new IllegalArgumentException("Username already exists!");

    //     String encryptedPassword = passwordEncoder.encode(user2DTO.getPasswd());
    //     user2DTO.setPasswd(encryptedPassword);

    //     User user = User2DTO.toEntity(user2DTO);
    //     User savedUser  = userRepository.save(user);
    //     return User2DTO.fromEntity(savedUser);
    // }

    // public List<User> fetchUsers() {
    //     return userRepository.findAll();
    // }

    // public List<Agent> fetchUserAgents(User2DTO user2DTO) {
    //     return this.authenticateUser(user2DTO).getAgentsList();
    // }

    // @Transactional
    // public User2DTO deleteUser(User2DTO user2DTO) {
    //     User user = this.authenticateUser(user2DTO);
    //     userRepository.delete(user);
    //     return User2DTO.fromEntity(user);
    // }
// }
