package com.enelrith.execonomy;

import org.springframework.boot.SpringApplication;

public class TestExeconomyApplication {

    public static void main(String[] args) {
        SpringApplication.from(ExeconomyApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
