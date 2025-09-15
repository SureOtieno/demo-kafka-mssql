package com.example.demo.kafkaConfigs;

import com.example.demo.dto.MailRequest;
import com.example.demo.dto.MessageRequest;
import com.example.demo.dto.UserRequest;
import com.example.demo.model.Mails;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaProducerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    public Map<String, Object> producerConfigs() {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        return props;
    }

    @Bean
    public ProducerFactory<String, MailRequest> mailFactory() {
        return new DefaultKafkaProducerFactory<>(producerConfigs());
    }

    @Bean
    public KafkaTemplate<String, MailRequest> kafkaMailTemplate() {
        return new KafkaTemplate<>(mailFactory());
    }

    @Bean
    public ProducerFactory<String, Mails> mailActionFactory() {
        return new DefaultKafkaProducerFactory<>(producerConfigs());
    }

    @Bean
    public KafkaTemplate<String, Mails> kafkaActionTemplate() {
        return new KafkaTemplate<>(mailActionFactory());
    }

    @Bean
    public ProducerFactory<String, MessageRequest> messageActionFactory() {
        return new DefaultKafkaProducerFactory<>(producerConfigs());
    }

    @Bean
    public KafkaTemplate<String, MessageRequest> kafkaMessageActionTemplate() {
        return new KafkaTemplate<>(messageActionFactory());
    }

    @Bean
    public ProducerFactory<String, UserRequest> userFactory() {
        return new DefaultKafkaProducerFactory<>(producerConfigs());
    }

    @Bean
    public KafkaTemplate<String, UserRequest> kafkaUserTemplate() {
        return new KafkaTemplate<>(userFactory());
    }


    @Bean
    public ProducerFactory<String, UserRequest.AppUserRequestLogin> userLoginFactory() {
        return new DefaultKafkaProducerFactory<>(producerConfigs());
    }

    @Bean
    public KafkaTemplate<String, UserRequest.AppUserRequestLogin> kafkaUserLoginTemplate() {
        return new KafkaTemplate<>(userLoginFactory());
    }

}

