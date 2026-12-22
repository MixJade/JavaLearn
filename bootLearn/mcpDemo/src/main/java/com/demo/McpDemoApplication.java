package com.demo;

import org.mybatis.spring.annotation.MapperScan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.demo.mapper")
public class McpDemoApplication {
    private static final Logger log = LoggerFactory.getLogger(McpDemoApplication.class);
    public static void main(String[] args) {
        SpringApplication.run(McpDemoApplication.class, args);
        log.info("启动成功，可在控制台执行以下命令：");
        log.info("    npx @modelcontextprotocol/inspector http://localhost:23048/mcp");
    }

}
