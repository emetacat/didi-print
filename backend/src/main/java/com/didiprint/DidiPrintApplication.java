package com.didiprint;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@OpenAPIDefinition(info = @Info(title = "Didi Print API", version = "v1", description = "API documentation for the Didi Print backend service"))
@SpringBootApplication
@MapperScan("com.didiprint.mapper")
public class DidiPrintApplication {
    public static void main(String[] args) {
        SpringApplication.run(DidiPrintApplication.class, args);
    }
}
