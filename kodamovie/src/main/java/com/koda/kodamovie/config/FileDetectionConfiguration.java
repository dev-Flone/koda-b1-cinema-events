package com.koda.kodamovie.config;

import org.apache.tika.Tika;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Profile;

@Configuration(proxyBeanMethods = false)
public class FileDetectionConfiguration {

    private static final Logger log = LoggerFactory.getLogger(FileDetectionConfiguration.class);

    @Bean
    @Lazy
    public Tika tika() {
        log.info("Initializing Apache Tika Bean");

        return new Tika();
    }

    @Bean
    @Profile("dev")
    public ApplicationRunner tikaDemoRunner(ObjectProvider<Tika> provider) {

        return args -> {
            if (args.containsOption("demo-tika")) {
                provider.getObject();
                log.info("Apache Tika bean requested");
            }
        };

    }

}
