package dev.gorhskov;

import dev.gorhskov.config.AppConfig;
import dev.gorhskov.console.ConsoleListener;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class Main {
    public static void main(String[] args) {
        ApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);
        context.getBean(ConsoleListener.class);
    }
}
