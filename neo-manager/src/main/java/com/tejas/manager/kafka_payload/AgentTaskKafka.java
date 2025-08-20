// package com.tejas.manager.kafka_payload;

// import java.io.Serializable;
// import java.util.*;

// import com.tejas.manager.dto.ClusterDTO;

// import lombok.*;


// @NoArgsConstructor
// @Data
// public class AgentTaskKafka  implements Serializable {

//     private String agentIp;
//     private String eventType;   // start, stop, restart
//     private String dockerImage;   // start, stop, restart
//     private ClusterDTO cluster;
//     private List<String> networkAddressList = new LinkedList<String>();
//     private Map<String, String> additionalFields;
//     // "SSH_AUTHENTICATION_TYPE": "1",
//     // "SSH_USERNAME": "netconf",
//     // "SSH_PASSWORD": "netconf",
//     // "SFTP_IP": "192.168.121.2",


// }
