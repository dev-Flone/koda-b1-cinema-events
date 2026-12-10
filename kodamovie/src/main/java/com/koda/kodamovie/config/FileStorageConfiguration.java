package com.koda.kodamovie.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.koda.kodamovie.storage.FileStorageService;

@Configuration(proxyBeanMethods = false)
public class FileStorageConfiguration {

    @Bean
    public ApplicationRunner storageInitializer(FileStorageService service) {
        return args -> {
            service.initialize();
        };
    }

}
