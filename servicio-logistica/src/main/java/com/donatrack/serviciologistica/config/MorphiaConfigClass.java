package com.donatrack.serviciologistica.config;

import com.donatrack.serviciologistica.domain.entregas.estados.Estado;
import com.donatrack.serviciologistica.domain.entregas.estados.Estados;
import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import dev.morphia.Datastore;
import dev.morphia.Morphia;
import dev.morphia.config.MorphiaConfig;
import dev.morphia.mapping.DateStorage;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.bson.BsonReader;
import org.bson.BsonType;
import org.bson.BsonWriter;
import org.bson.codecs.Codec;
import org.bson.codecs.DecoderContext;
import org.bson.codecs.EncoderContext;
import org.bson.codecs.configuration.CodecRegistries;
import org.bson.codecs.configuration.CodecRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MorphiaConfigClass {
    @Value("${spring.data.mongodb.uri}")
    private String mongoUri;

    @Value("${spring.data.mongodb.database}")
    private String databaseName;

    @Bean
    public MongoClient mongoClient() {
        CodecRegistry customCodecs = CodecRegistries.fromCodecs(
                new OffsetDateTimeCodec(),
                new EstadoCodec()
        );
        CodecRegistry codecRegistry = CodecRegistries.fromRegistries(
                customCodecs,
                MongoClientSettings.getDefaultCodecRegistry()
        );
        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(new ConnectionString(mongoUri))
                .codecRegistry(codecRegistry)
                .build();
        return MongoClients.create(settings);
    }

    @Bean
    public Datastore datastore(MongoClient mongoClient) {
        return Morphia.createDatastore(mongoClient, crearMorphiaConfig(databaseName));
    }

    static MorphiaConfig crearMorphiaConfig(String databaseName) {
        return MorphiaConfig.load()
                .database(databaseName)
                .applyIndexes(true)
                .dateStorage(DateStorage.SYSTEM_DEFAULT)
                .packages(List.of("com.donatrack.serviciologistica.domain.*"));
    }

    static final class OffsetDateTimeCodec implements Codec<OffsetDateTime> {
        @Override
        public OffsetDateTime decode(BsonReader reader, DecoderContext decoderContext) {
            if (reader.getCurrentBsonType() == BsonType.STRING) {
                return OffsetDateTime.parse(reader.readString());
            }
            return Instant.ofEpochMilli(reader.readDateTime()).atOffset(ZoneOffset.UTC);
        }

        @Override
        public void encode(BsonWriter writer, OffsetDateTime value, EncoderContext encoderContext) {
            writer.writeDateTime(value.toInstant().toEpochMilli());
        }

        @Override
        public Class<OffsetDateTime> getEncoderClass() {
            return OffsetDateTime.class;
        }
    }

    static final class EstadoCodec implements Codec<Estado> {
        @Override
        public Estado decode(BsonReader reader, DecoderContext decoderContext) {
            reader.readStartDocument();
            TipoEstado tipo = TipoEstado.PENDIENTE;
            while (reader.readBsonType() != BsonType.END_OF_DOCUMENT) {
                String fieldName = reader.readName();
                if ("tipoEstado".equals(fieldName)) {
                    tipo = TipoEstado.valueOf(reader.readString());
                } else {
                    reader.skipValue();
                }
            }
            reader.readEndDocument();
            return Estados.getEstado(tipo);
        }

        @Override
        public void encode(BsonWriter writer, Estado value, EncoderContext encoderContext) {
            writer.writeStartDocument();
            writer.writeString("tipoEstado", value.getTipoEstado().name());
            writer.writeString("className", Estado.class.getName());
            writer.writeEndDocument();
        }

        @Override
        public Class<Estado> getEncoderClass() {
            return Estado.class;
        }
    }
}
