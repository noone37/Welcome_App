// package com.tejas.manager.entity;

// import lombok.*;
// import java.util.*;
// import jakarta.persistence.*;


// @Data
// @NoArgsConstructor
// @AllArgsConstructor
// @Entity
// @Table(name = "user_groups")
// public class UserGroup {

//     @Id
//     @GeneratedValue(strategy = GenerationType.IDENTITY)
//     @Column(name="group_id")
//     private Long groupId;

//     @Column(name="group_name", nullable=false, unique=true)
//     private String groupName;

//     @OneToOne
//     @JoinColumn(name = "fk_manager_id", referencedColumnName="user_id")
//     private User manager;

//     @OneToMany(mappedBy = "userGroup", cascade = CascadeType.ALL, orphanRemoval = true)
//     private List<User> usersList = new LinkedList<User>();

//     public void addUser(User user) {
//         user.setUserGroup(this);
//         usersList.add(user);
//     }

//     @OneToMany(mappedBy = "userGroup", cascade = CascadeType.ALL, orphanRemoval = true)
//     private List<Agent> agentsList = new LinkedList<Agent>();

//     public void addAgent(Agent agent) {
//         agent.setUserGroup(this);
//         agentsList.add(agent);
//     }

// }
