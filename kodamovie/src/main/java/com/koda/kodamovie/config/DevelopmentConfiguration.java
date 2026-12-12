package com.koda.kodamovie.config;

import java.util.Optional;

import org.springframework.aop.support.AopUtils;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import com.koda.kodamovie.ticket.configs.TicketProperties;
import com.koda.kodamovie.ticket.services.TicketService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration(proxyBeanMethods = false)
@Profile("dev")
public class DevelopmentConfiguration {
    // private static final Logger log =
    // LoggerFactory.getLogger(DevelopmentConfiguration.class);
    // REPLACED BY LOMBOK @Slf4j

    @Bean
    public ApplicationRunner developmentStratupLogger(TicketProperties properties) {
        return args -> {
            log.info("Development environment is active");

            log.info("Ticket configuration: minPrice={}, maxPageSize={}", properties.minPrice(),
                    properties.maxPageSize());
        };
    }

    @Bean
    @ConditionalOnProperty(prefix = "kodamovie.demo", name = "proxy-enabled", havingValue = "true")
    public ApplicationRunner proxyDemonstration(TicketService ticketService) {

        return args -> {
            log.info("[DEMO] is AOP Proxy: {}", AopUtils.isAopProxy(ticketService));
            log.info("[DEMO] is CGLIB Proxy: {}", AopUtils.isCglibProxy(ticketService));

            // CASE 1
            log.info("[DEMO] Case 1: Direct proxy invocation");

            var directResult = ticketService.findById(1L);

            log.info("[DEMO] Case 1: Ticket found: {}", Optional.ofNullable(directResult));

            // CASE 2
            log.info("[DEMO] Case 2: Self-Invocation");

            var selfResult = ticketService.findByIdViaSelfInvocation(1L);

            log.info("[DEMO] Case 2: Ticket found: {}", Optional.ofNullable(selfResult));

        };

    }
}
