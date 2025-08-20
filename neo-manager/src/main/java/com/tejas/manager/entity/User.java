// package com.tejas.manager.entity;

// import lombok.*;

// import java.util.LinkedList;
// import java.util.List;

// import jakarta.persistence.*;


// @Data
// @NoArgsConstructor
// @AllArgsConstructor
// @Entity
// @Table(name = "users")
// public class User {

//     @Id
//     @GeneratedValue(strategy = GenerationType.IDENTITY)
//     @Column(name="user_id")
//     private Long userId;

//     @Column(name="username", nullable=false, unique=true)
//     private String username;

//     @Column(name="passwd", nullable=false)
//     private String passwd;

//     @Enumerated(EnumType.STRING)
//     @Column(name="role", nullable=false)
//     private Role role;

//     // @ManyToOne
//     // @JoinColumn(name = "fk_group_id", referencedColumnName = "group_id")
//     // private UserGroup userGroup;

//     @OneToMany(mappedBy="user", cascade=CascadeType.ALL, orphanRemoval=true)
//     private List<Agent> agentsList = new LinkedList<Agent>();

//     public void addAgent(Agent agent) {
//         agent.setUser(this);
//         agentsList.add(agent);
//     }

//     public static enum Role {
//         ADMIN, MANAGER, ENGINEER
//     }
// }
