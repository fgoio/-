package com.yupi.yuaiagent.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/health")
@Tag(name = "系统健康检查", description = "用于检测服务是否正常运行的健康检查接口")
public class HealthController {

    @Operation(summary = "健康检查接口")
    @GetMapping
    public String healthCheck() {
        return "ok";
    }
}
