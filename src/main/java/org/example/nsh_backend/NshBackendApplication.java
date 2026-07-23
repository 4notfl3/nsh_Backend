package org.example.nsh_backend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
@MapperScan("org.example.nsh_backend.mapper")
public class NshBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(NshBackendApplication.class, args);
    }

}