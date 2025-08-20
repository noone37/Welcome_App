package com.tejas.manager.entity;

import lombok.*;
import java.util.*;
import jakarta.persistence.*;

import org.hibernate.type.SqlTypes;
import org.hibernate.annotations.JdbcTypeCode;

import com.fasterxml.jackson.annotation.JsonIgnore;


@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"addressPoolList", "clustersList"})
@Entity
@Table(name = "agents")
public class Agent implements Cloneable {

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="agent_id")
    private Long agentId;

    @Column(nullable=false, unique=true)
    private String agentName;

    @Column(nullable=false, unique=true)
    private String agentIp;

    @Column(name="used_space", nullable=false)
    private String usedSpace;

    @Column(name="free_space", nullable=false)
    private String freeSpace;

    @Column(nullable=false)
    private String capacity;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name="inet_address", columnDefinition="json")
    private List<Map<String, String>> inetAddress;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name="reserved_ports", columnDefinition="json")
    private List<Map<String, String>> reservedPorts;

    @JsonIgnore
    @OneToMany(mappedBy="agent")
    // @OneToMany(mappedBy="agent", cascade=CascadeType.ALL, orphanRemoval=true)
    private List<AddressPool> addressPoolList = new LinkedList<AddressPool>();

    public void addAddressPool(AddressPool ar) {
        ar.setAgent(this);
        addressPoolList.add(ar);
    }

    public void addAddressPools(List<AddressPool> addressPool) {
        for (AddressPool ar : addressPool)
            addAddressPool(ar);
    }

    // @JsonIgnore
    @OneToMany(mappedBy="agent")
    // @OneToMany(mappedBy="agent", cascade=CascadeType.ALL, orphanRemoval=true)
    private List<Cluster> clustersList = new LinkedList<Cluster>();

    public void addCluster(Cluster cluster) {
        cluster.setAgent(this);
        clustersList.add(cluster);
    }

    public static double parseCapacityToMB(String space) {
        if (space == null) return 0.0;
        String s = space.trim();
        if (s.isEmpty()) return 0.0;

        int len = s.length();
        int i = len - 1;
        // Find where the unit starts (first non-digit/decimal from end)
        while (i >= 0 && (Character.isLetter(s.charAt(i)) || s.charAt(i) == ' ')) i--;
        String numPart = s.substring(0, i + 1).trim();
        String unitPart = s.substring(i + 1).trim().toUpperCase();

        double value;
        try {
            value = Double.parseDouble(numPart);
        } catch (NumberFormatException e) {
            return 0.0;
        }

        switch (unitPart) {
            case "GB":
                return value * 1024;
            case "MB":
                return value;
            case "KB":
                return value / 1024;
            default:
                // Assume MB if no unit
                return value;
        }
    }

    public static String subtractCapacity(String a, String b) {
        double aMB = parseCapacityToMB(a);
        double bMB = parseCapacityToMB(b);
        double resultMB = aMB - bMB;

        return String.format("%.2fMB", resultMB);
    }

    public static String addCapacity(String a, String b) {
        double aMB = parseCapacityToMB(a);
        double bMB = parseCapacityToMB(b);
        double resultMB = aMB + bMB;

        return String.format("%.2fMB", resultMB);
    }

    public static String timesOfCapacity(String a, int freq) {
        double aMB = parseCapacityToMB(a);
        double resultMB = aMB * freq;
        return String.format("%.2fMB", resultMB);
    }

    public boolean isSufficientSpace(String space) {
        double freeMB = parseCapacityToMB(freeSpace);
        double reqMB = parseCapacityToMB(space);
        return freeMB >= reqMB;
    }

    public boolean isSufficientSpace(String space, int frequency) {
        double freeMB = parseCapacityToMB(freeSpace);
        double reqMB = parseCapacityToMB(space) * frequency;
        return freeMB >= reqMB;
    }

    // @ManyToOne
    // @JoinColumn(name = "fk_group_id", referencedColumnName = "group_id")
    // @JsonIgnore
    // private UserGroup userGroup;
    // @ManyToOne
    // @JoinColumn(name="fk_user_id", referencedColumnName="user_id")
    // @JsonIgnore
    // private User user;

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
}
