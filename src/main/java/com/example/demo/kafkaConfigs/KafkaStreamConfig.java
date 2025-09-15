package com.example.demo.kafkaConfigs;


import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.kstream.Produced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafkaStreams;

@Configuration
@EnableKafkaStreams
public class KafkaStreamConfig {

    @Bean
    public KStream<String, String> kafkaStreams(StreamsBuilder streamsBuilder){
        KStream<String, String> kStream = streamsBuilder.stream("user", Consumed.with(Serdes.String(), Serdes.String()));

        kStream.mapValues(value -> value.toUpperCase())
                .to("user-topic", Produced.with(Serdes.String(), Serdes.String()));

        return kStream;
    }

}
