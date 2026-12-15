package com.campus.runner.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Jackson 时间格式配置：LocalDateTime 统一输出 yyyy-MM-dd HH:mm:ss，
 * 反序列化同时兼容 yyyy-MM-dd HH:mm:ss 与 ISO-8601（yyyy-MM-dd'T'HH:mm:ss）。
 */
@Configuration
public class JacksonConfig {

    public static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer localDateTimeCustomizer() {
        return builder -> {
            builder.serializerByType(LocalDateTime.class, new LocalDateTimeSerializer(DATE_TIME_FORMATTER));
            builder.deserializerByType(LocalDateTime.class, new JsonDeserializer<LocalDateTime>() {
                @Override
                public LocalDateTime deserialize(JsonParser parser, DeserializationContext context) throws IOException {
                    String text = parser.getValueAsString();
                    if (text == null || text.isBlank()) {
                        return null;
                    }
                    String value = text.trim();
                    try {
                        return LocalDateTime.parse(value, DATE_TIME_FORMATTER);
                    } catch (DateTimeParseException ignored) {
                        try {
                            return LocalDateTime.parse(value, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                        } catch (DateTimeParseException exception) {
                            throw new IOException("时间格式应为 yyyy-MM-dd HH:mm:ss 或 ISO-8601", exception);
                        }
                    }
                }
            });
        };
    }
}
