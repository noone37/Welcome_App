package com.tejas.manager.config;

import java.util.Map;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;

import com.fasterxml.jackson.databind.JsonDeserializer;
// import org.springframework.kafka.support.serializer.JsonDeserializer;


@Configuration
@EnableKafka
public class KafkaConsumerConfig {

    @Value("${kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${kafka.consumer.group-id.agent}")
    private String groupId;

    // public <V> ConsumerFactory<String, V> agentConsumerFactory(Class<?> valueDeserializerClass) {
    //     return new DefaultKafkaConsumerFactory<>(
    //         Map.of(
    //             ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers,
    //             ConsumerConfig.GROUP_ID_CONFIG, groupId,
    //             ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
    //             ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, valueDeserializerClass
    //         )
    //     );
    // }
    @Bean
    public ConsumerFactory<String, String> stringAgentConsumerFactory() {
        return new DefaultKafkaConsumerFactory<>(
            Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers,
                ConsumerConfig.GROUP_ID_CONFIG, groupId,
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class
            )
        );
    }

    @Bean
    public ConsumerFactory<String, Object> jsonAgentConsumerFactory() {
        return new DefaultKafkaConsumerFactory<>(
            Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers,
                ConsumerConfig.GROUP_ID_CONFIG, groupId,
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class
            )
        );
    }

    public ConcurrentKafkaListenerContainerFactory<String, String>
    createStringFactory(int concurrency) {
        var factory = new ConcurrentKafkaListenerContainerFactory<String, String>();
        factory.setConsumerFactory(stringAgentConsumerFactory());
        factory.setConcurrency(concurrency);
        return factory;
    }

    public <T> ConcurrentKafkaListenerContainerFactory<String, T>
    createJsonFactory(int concurrency, Class<T> valueType) {
        var factory = new ConcurrentKafkaListenerContainerFactory<String, T>();
        factory.setConsumerFactory(jsonAgentConsumerFactory());
        factory.setConcurrency(concurrency);
        return factory;
    }

    // @Bean(name = "stringKafkaListenerContainerFactory")
    // public ConcurrentKafkaListenerContainerFactory<String, String> stringKafkaListenerContainerFactory() {
    //     ConcurrentKafkaListenerContainerFactory<String, String> factory =
    //             new ConcurrentKafkaListenerContainerFactory<>();
    //     factory.setConsumerFactory(agentConsumerFactory(StringDeserializer.class));
    //     factory.setConcurrency(3);
    //     return factory;
    // }

    @Bean(name = "agentRequestFactory")
    public ConcurrentKafkaListenerContainerFactory<String, String> agentRequestFactory() {
        return createStringFactory(3);
    }

    @Bean(name = "agentResponseFactory")
    public ConcurrentKafkaListenerContainerFactory<String, String> agentResponseFactory() {
        return createStringFactory(3);
    }

    @Bean(name = "deviceStatsFactory")
    public ConcurrentKafkaListenerContainerFactory<String, String> deviceStatsFactory() {
        return createStringFactory(3);
    }
}
