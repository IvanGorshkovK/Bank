package dev.gorhskov.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@ComponentScan("dev.gorhskov")
@PropertySource("classpath:application.properties")
public class AppConfig {
}
