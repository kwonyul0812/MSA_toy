package com.example.van.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
public class HealthController {

    @GetMapping("/ping")
    public String ping() {
        log.info("테스트 로그");
        return "van-service OK";
    }
}
