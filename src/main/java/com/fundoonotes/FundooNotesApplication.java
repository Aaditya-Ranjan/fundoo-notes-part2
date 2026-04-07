package com.fundoonotes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * FundooNotesApplication - Part 2 main class
 *
 * @EnableCaching  : activates Spring Cache support (@Cacheable, @CachePut, @CacheEvict)
 * @EnableDiscoveryClient : registers this service with Eureka for service discovery
 */
@SpringBootApplication
@EnableCaching
@EnableDiscoveryClient
public class FundooNotesApplication {

    public static void main(String[] args) {
        SpringApplication.run(FundooNotesApplication.class, args);
    }
}
