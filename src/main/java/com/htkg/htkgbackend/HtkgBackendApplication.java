package com.htkg.htkgbackend;

//import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;


@EnableConfigurationProperties
//@MapperScan(basePackages = "com.htkg.htkgbackend.mapper")
@EnableScheduling
@SpringBootApplication(scanBasePackages = "com.htkg.htkgbackend")
public class HtkgBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(HtkgBackendApplication.class, args);
    }

}
