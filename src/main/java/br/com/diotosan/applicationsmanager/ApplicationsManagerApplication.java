package br.com.diotosan.applicationsmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ApplicationsManagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApplicationsManagerApplication.class, args);
    }

}
