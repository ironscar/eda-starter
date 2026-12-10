package com.eda.springtgt.config;

import com.eda.springtgt.domain.exception.CustomException;

import static net.logstash.logback.argument.StructuredArguments.kv;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.DeserializationException;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.util.backoff.FixedBackOff;

import lombok.extern.slf4j.Slf4j;

@Slf4j 
@Configuration 
public class KafkaConfig {

    @Bean 
    DefaultErrorHandler errorHandler() {
        DefaultErrorHandler errorHandler = new DefaultErrorHandler(
            // method to handle the error after all retries are exhausted
            (message, ex) -> {
                // this is usually where you would also write it to a DB as failed record or publish to a DLT
                log.error("Retries exhausted for : {}, {}", kv("message", message), kv("ex",ex));
            }
        );

        // set backoff strategy
        errorHandler.setBackOffFunction(
            (message, ex) -> {
                log.warn("Error processing message, will retry after backoff: {}, {}", kv("message", message), kv("ex",ex));
                if (ex instanceof CustomException) {
                    log.warn("CustomException encountered... waiting for 2 seconds before retrying");
                    return new FixedBackOff(2000L, 2L); // 2s fixed interval, 2 retries for this type of exception
                }
                log.warn("Other exception encountered... waiting for 1 second before retrying");
                return new FixedBackOff(1000L, 2L); // 1s interval, 2 retries for other exceptions
            }
        );

        // set non-retryable exceptions
        errorHandler.addNotRetryableExceptions(DeserializationException.class, IllegalArgumentException.class, 
            BadSqlGrammarException.class, NullPointerException.class);

        return errorHandler;
    }

}
