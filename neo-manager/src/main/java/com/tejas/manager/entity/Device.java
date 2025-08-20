// package com.tejas.manager.entity;

// import lombok.*;
// import jakarta.persistence.*;
// import com.fasterxml.jackson.annotation.JsonIgnore;


// @Data
// @NoArgsConstructor
// @AllArgsConstructor
// @Entity
// @Table(name = "devices")
// // @EqualsAndHashCode(exclude = "user")
// public class Device {

//     @Id
//     @GeneratedValue(strategy = GenerationType.IDENTITY)
//     @Column(name="device_id")
//     private Long deviceId;

//     @Column(name="device_name", nullable=false, unique=true)
//     private String deviceName;

//     @Enumerated(EnumType.STRING)
//     @Column(name="device_status", nullable = false)
//     // private Status deviceStatus;
//     private Status deviceStatus = Status.TERMINATED;

//     @OneToOne(cascade=CascadeType.ALL)
//     @JoinColumn(name="fk_resource_id", referencedColumnName="resource_id")
//     // @JsonIgnore
//     private AddressResource addressResource;

//     @ManyToOne(cascade=CascadeType.ALL)
//     @JoinColumn(name="fk_cluster_id", referencedColumnName="cluster_id")
//     @JsonIgnore
//     private Cluster cluster;

//     public static enum Status {
//         RUNNING, INACTIVE, WAITING, TERMINATED
//     }

// }
