package com.donatrack.serviciologistica.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import dev.morphia.Datastore;
import dev.morphia.Morphia;
import dev.morphia.config.MorphiaConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class MorphiaConfigClass {
    @Value("${spring.data.mongodb.uri}")
    private String mongoUri;

    @Value("${spring.data.mongodb.database}")
    private String databaseName;

    @Bean
    public MongoClient mongoClient() {
        return MongoClients.create(mongoUri);
    }

    @Bean
    public Datastore datastore(MongoClient mongoClient) {
        MorphiaConfig config = MorphiaConfig.load()
                .database(databaseName)
                .packages(List.of("com.donatrack.serviciologistica.domain"))
                .applyIndexes(true);

        return Morphia.createDatastore(mongoClient, config);
    }

}
