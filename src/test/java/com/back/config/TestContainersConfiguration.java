package com.back.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.elasticsearch.ElasticsearchContainer;
import org.testcontainers.images.builder.ImageFromDockerfile;
import org.testcontainers.utility.DockerImageName;

import java.nio.file.Path;

@TestConfiguration(proxyBeanMethods = false)
public class TestContainersConfiguration {

    private static final String ES_IMAGE = "docker.elastic.co/elasticsearch/elasticsearch";

    @Bean
    @ServiceConnection
    ElasticsearchContainer elasticsearch() {
        String noriImage = new ImageFromDockerfile("es-nori:9.2.2", false)
                .withDockerfile(Path.of("docker/Dockerfile"))
                .get();

        return new ElasticsearchContainer(
                DockerImageName.parse(noriImage).asCompatibleSubstituteFor(ES_IMAGE))
                .withEnv("xpack.security.enabled", "false")
                .withEnv("xpack.security.http.ssl.enabled", "false");
    }
}

