package com.picktrick.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "tarantool")
@Getter
@Setter
public class TarantoolProperties {
    private String host;
    private int port;
    private String username;
    private String password;
}
