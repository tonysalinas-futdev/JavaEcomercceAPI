package com.example.ecommerce.config.containers;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class TestContainerConfig {

    static class ContainerConfig {
        @Value("${testcontainers.postgres-image}")
        private  String postgresImage;

        @Value("${testcontainers.redis-image}")
        private String redisImage;
        @Bean
        @ServiceConnection
        public PostgreSQLContainer postgreSQLContainer() {
            return new PostgreSQLContainer(postgresImage).withReuse(true);
        }

        @Bean
        @ServiceConnection(name = "redis")
        public GenericContainer<?> redisGenericCOntainer(){
            var redis = new GenericContainer<>(redisImage)
                    .withExposedPorts(6379).withReuse(true);
            redis.start();

            return redis;

        }
    }


}

