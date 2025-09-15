package com.example.demo.kafkaConfigs;

import com.example.demo.dto.MailRequest;
import com.example.demo.dto.MessageRequest;
import com.example.demo.dto.UserRequest;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaConsumerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    private static final String mailGroupId = "mail-group";
    private static final String messageGroupId = "message-group";
    private static final String userGroupId = "user-group";
    private static final String loginGroupId = "login-group";

    private Map<String, Object> baseConsumerProps(String groupId) {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);

        // Explicit partition assignment strategy to avoid InconsistentGroupProtocolException
        props.put(ConsumerConfig.PARTITION_ASSIGNMENT_STRATEGY_CONFIG,
                "org.apache.kafka.clients.consumer.CooperativeStickyAssignor");

        return props;
    }

    @Bean
    public ConsumerFactory<String, MailRequest> mailConsumerFactory() {
        JsonDeserializer<MailRequest> deserializer = new JsonDeserializer<>(MailRequest.class);
        deserializer.addTrustedPackages("com.example.demo.model");
        return new DefaultKafkaConsumerFactory<>(baseConsumerProps(mailGroupId),
                new StringDeserializer(),
                deserializer);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, MailRequest> kafkaListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, MailRequest> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(mailConsumerFactory());
        return factory;
    }

    @Bean
    public ConsumerFactory<String, MessageRequest> messageConsumerFactory() {
        JsonDeserializer<MessageRequest> deserializer = new JsonDeserializer<>(MessageRequest.class);
        deserializer.addTrustedPackages("com.example.demo.model");
        return new DefaultKafkaConsumerFactory<>(baseConsumerProps(messageGroupId),
                new StringDeserializer(),
                deserializer);
    }

    @Bean
    public ConsumerFactory<String, UserRequest> userConsumerFactory() {
        JsonDeserializer<UserRequest> deserializer = new JsonDeserializer<>(UserRequest.class);
        deserializer.addTrustedPackages("com.example.demo.model");
        return new DefaultKafkaConsumerFactory<>(baseConsumerProps(userGroupId),
                new StringDeserializer(),
                deserializer);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, UserRequest> userListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, UserRequest> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(userConsumerFactory());
        return factory;
    }

    @Bean
    public ConsumerFactory<String, UserRequest.AppUserRequestLogin> userLoginConsumerFactory() {
        JsonDeserializer<UserRequest.AppUserRequestLogin> deserializer =
                new JsonDeserializer<>(UserRequest.AppUserRequestLogin.class);
        deserializer.addTrustedPackages("com.example.demo.model");
        return new DefaultKafkaConsumerFactory<>(baseConsumerProps(loginGroupId),
                new StringDeserializer(),
                deserializer);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, UserRequest.AppUserRequestLogin> userLoginListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, UserRequest.AppUserRequestLogin> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(userLoginConsumerFactory());
        return factory;
    }
}
