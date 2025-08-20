package com.tejas.manager.config;

import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;

import java.util.HashMap;
import java.util.Map;


@Configuration
public class KafkaTopicConfig {

    @Value("${kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Bean
    public KafkaAdmin kafkaAdmin() {
        Map<String, Object> configs = new HashMap<>();
        configs.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        return new KafkaAdmin(configs);
    }

    // @Bean
    // public List<NewTopic> createTopics() {
    //     Map<String, String> retentionConfig = Map.of(
    //         "retention.ms", String.valueOf(2 * 24 * 60 * 60 * 1000),    // 2 days
    //         "cleanup.policy", "delete",         // delete old records (default)
    //         "max.message.bytes", "1048576",     // 1 MB max message size
    //         "retention.bytes", "1073741824"     // retain up to 1 GB per partition
    //     );

    //     return List.of(
    //         new NewTopic("agent-request", 3, (short) 1).configs(retentionConfig),
    //         new NewTopic("agent-response", 3, (short) 1).configs(retentionConfig),
    //         new NewTopic("device-stats", 3, (short) 1).configs(retentionConfig)
    //     );
    // }

    @Bean
    public Map<String, String> getTopicConfig() {
        return Map.of(
            "retention.ms", String.valueOf(2 * 24 * 60 * 60 * 1000),    // 2 days
            "cleanup.policy", "delete",         // delete old records (default)
            "max.message.bytes", "1048576",     // 1 MB max message size
            "retention.bytes", "1073741824"     // retain up to 1 GB per partition
        );
    }

    @Bean
    public NewTopic agent_request() {
        return TopicBuilder.name("agent-request")
            .partitions(3)
            .replicas(1)
            .build().configs(getTopicConfig());
    }
    @Bean
    public NewTopic agent_response() {
        return TopicBuilder.name("agent-response")
            .partitions(3)
            .replicas(1)
            .build().configs(getTopicConfig());
    }
    @Bean
    public NewTopic device_stats() {
        return TopicBuilder.name("device-stats")
            .partitions(3)
            .replicas(1)
            .build().configs(getTopicConfig());
    }

}
