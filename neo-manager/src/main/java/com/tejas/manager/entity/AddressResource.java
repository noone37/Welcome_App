// package com.tejas.manager.entity;

// import lombok.*;
// import jakarta.persistence.*;
// // import com.fasterxml.jackson.annotation.JsonIgnore;


// @Data
// @NoArgsConstructor
// @AllArgsConstructor
// @Entity
// @Table(name = "address_resource")
// public class AddressResource {

//     @Id
//     @GeneratedValue(strategy = GenerationType.IDENTITY)
//     @Column(name = "resource_id")
//     private Long resourseId;

//     @Column(name = "network_address", nullable=false)
//     private String networkAddress;



//     // @Enumerated(EnumType.STRING)
//     // @Column(nullable = false)
//     // private Status availability = Status.INACTIVE;

//     // @ManyToOne
//     // @JoinColumn(name = "fk_agent_id", referencedColumnName = "agent_id")
//     // @JsonIgnore
//     // private Agent agent;
//     // private Agent agent = new Agent();

//     // public static enum Status {
//     //     ACTIVE, BLOCKED, INACTIVE
//     // }
// }
