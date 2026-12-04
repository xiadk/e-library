package com.example.elibrary;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 电子图书馆服务启动类。
 *
 * @author xiadk
 */
@MapperScan("com.example.elibrary.mapper")
@SpringBootApplication
public class ELibraryApplication {

    public static void main(String[] args) {
        SpringApplication.run(ELibraryApplication.class, args);
    }
}
