package com.tejas.manager.entity;

import lombok.*;
import jakarta.persistence.*;
import java.util.Map;
import org.hibernate.type.SqlTypes;
import org.hibernate.annotations.JdbcTypeCode;
import com.fasterxml.jackson.annotation.JsonIgnore;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "clusters")
// @EqualsAndHashCode(exclude = "user")
// @TypeDef(name = "json", typeClass = JsonType.class)
public class Cluster implements Cloneable {

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="cluster_id")
    private Long clusterId;

    @Column(name="user_name", nullable=false)
    private String userName;

    @Column(name="cluster_name", nullable=false, unique=true)
    private String clusterName;

    @Enumerated(EnumType.STRING)
    @Column(name="cluster_status", nullable = false)
    private Status clusterStatus = Status.DOWN;
    public static enum Status {
        UP, DOWN
    }

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name="basic_fields", nullable=false, columnDefinition="json")
    private Map<String, Object> basicFields;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name="environment_fields", nullable=false, columnDefinition="json")
    private Map<String, Object> environmentFields;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name="volume_fields", columnDefinition="json")
    private Map<String, Object> volumeFields;

    // XXX: one cluster many addr-pool
    // Requirement Not Needed Presently
    @OneToOne(cascade=CascadeType.ALL, orphanRemoval=true)
    @JoinColumn(name="fk_addrpool_id", referencedColumnName="addrpool_id")
    // @JsonIgnore
    private AddressPool addressPool;

    @ManyToOne
    @JoinColumn(name="fk_agent_id", referencedColumnName="agent_id")
    @JsonIgnore
    private Agent agent;

    // @OneToMany(mappedBy="cluster", cascade = CascadeType.ALL, orphanRemoval = true)
    // private List<Device> devicesList = new LinkedList<Device>();

    // public void addToCluster(Device device) {
    //     device.setCluster(this);
    //     devicesList.add(device);
    // }

    public static enum NodeType {
        GENERIC, GNODEB, RU, TJ1600D
    }

    public static enum ConnType {
        SSH, TLS, SSH_CALLHOME, TLS_CALLHOME
    }

    // @Override
    // public Object clone() throws CloneNotSupportedException {
    //     return super.clone();
    // }
}
