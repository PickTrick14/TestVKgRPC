package com.picktrick.config;

import io.tarantool.client.TarantoolClient;
import io.tarantool.client.factory.TarantoolBoxClientBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(TarantoolProperties.class)
public class TarantoolConfig {

    @Bean
    public TarantoolClient tarantoolClient(TarantoolProperties properties) throws Exception {
        TarantoolBoxClientBuilder builder = new TarantoolBoxClientBuilder();
        builder.withHost(properties.getHost());
        builder.withUser(properties.getUsername());
        builder.withPassword(properties.getPassword());
        builder.withPort(properties.getPort());
        return builder.build();
    }
}
