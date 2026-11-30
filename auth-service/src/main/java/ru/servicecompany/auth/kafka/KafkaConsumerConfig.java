package ru.servicecompany.auth.kafka;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;
import ru.servicecompany.auth.kafka.event.ProfileDeleteResponseEvent;
import ru.servicecompany.auth.kafka.event.ProfileFailedEvent;
import ru.servicecompany.auth.kafka.event.ProfileResponseEvent;
import ru.servicecompany.auth.kafka.event.ProfileUpdateResponseEvent;

import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableKafka
public class KafkaConsumerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    private static final String GROUP_ID = "auth-service-group";

    private <T> ConsumerFactory<String, T> createConsumerFactory(
            Class<T> eventClass,
            String groupId
    ) {
        Map<String, Object> properties = new HashMap<>();

        properties.put(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                bootstrapServers
        );

        properties.put(
                ConsumerConfig.GROUP_ID_CONFIG,
                groupId
        );

        properties.put(
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG,
                "earliest"
        );

        properties.put(
                ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG,
                true
        );

        properties.put(
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class
        );

        JacksonJsonDeserializer<T> deserializer =
                new JacksonJsonDeserializer<>(eventClass);

        deserializer.ignoreTypeHeaders();

        deserializer.trustedPackages(
                "ru.servicecompany.user.kafka.event",
                "ru.servicecompany.auth.kafka.event"
        );

        return new DefaultKafkaConsumerFactory<>(
                properties,
                new StringDeserializer(),
                deserializer
        );
    }

    private <T> ConcurrentKafkaListenerContainerFactory<String, T>
    createListenerFactory(ConsumerFactory<String, T> consumerFactory) {

        ConcurrentKafkaListenerContainerFactory<String, T> factory =
                new ConcurrentKafkaListenerContainerFactory<>();

        factory.setConsumerFactory(consumerFactory);

        return factory;
    }

    @Bean
    public ConsumerFactory<String, ProfileFailedEvent>
    profileFailedConsumerFactory() {
        return createConsumerFactory(
                ProfileFailedEvent.class,
                GROUP_ID
        );
    }

    @Bean(name = "profileFailedKafkaListenerContainerFactory")
    public ConcurrentKafkaListenerContainerFactory<String, ProfileFailedEvent>
    profileFailedKafkaListenerContainerFactory() {
        return createListenerFactory(profileFailedConsumerFactory());
    }

    @Bean
    public ConsumerFactory<String, ProfileResponseEvent>
    profileResponseConsumerFactory() {
        return createConsumerFactory(
                ProfileResponseEvent.class,
                "auth-profile-response-group"
        );
    }

    @Bean(name = "profileResponseKafkaListenerContainerFactory")
    public ConcurrentKafkaListenerContainerFactory<String, ProfileResponseEvent>
    profileResponseKafkaListenerContainerFactory() {
        return createListenerFactory(profileResponseConsumerFactory());
    }

    @Bean
    public ConsumerFactory<String, ProfileDeleteResponseEvent>
    profileDeleteResponseConsumerFactory() {
        return createConsumerFactory(
                ProfileDeleteResponseEvent.class,
                "auth-profile-delete-response-group"
        );
    }

    @Bean(name = "profileDeleteResponseKafkaListenerContainerFactory")
    public ConcurrentKafkaListenerContainerFactory<String, ProfileDeleteResponseEvent>
    profileDeleteResponseKafkaListenerContainerFactory() {
        return createListenerFactory(profileDeleteResponseConsumerFactory());
    }

    @Bean
    public ConsumerFactory<String, ProfileUpdateResponseEvent>
    profileUpdateResponseConsumerFactory() {
        return createConsumerFactory(
                ProfileUpdateResponseEvent.class,
                "auth-profile-update-response-group"
        );
    }

    @Bean(name = "profileUpdateResponseKafkaListenerContainerFactory")
    public ConcurrentKafkaListenerContainerFactory<String, ProfileUpdateResponseEvent>
    profileUpdateResponseKafkaListenerContainerFactory() {
        return createListenerFactory(profileUpdateResponseConsumerFactory());
    }
}
