package com.tejas.manager.entity;

import lombok.*;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "address_pool")
public class AddressPool {

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name = "addrpool_id")
    private Long addrpoolId;

    @Column(name = "start_ip", nullable=false)
    private String startIp;

    @Column(name = "stop_ip", nullable=false)
    private String stopIp;

    @Column(name = "start_port", nullable=false)
    private Integer startPort;

    @Column(name = "stop_port", nullable=false)
    private Integer stopPort;

    @ManyToOne
    @JoinColumn(name="fk_agent_id", referencedColumnName="agent_id")
    @JsonIgnore
    private Agent agent;

    // @Enumerated(EnumType.STRING)
    // @Column(nullable = false)
    // private Status availability = Status.INACTIVE;

    // public static enum Status {
    //     ACTIVE, BLOCKED, INACTIVE
    // }
}
