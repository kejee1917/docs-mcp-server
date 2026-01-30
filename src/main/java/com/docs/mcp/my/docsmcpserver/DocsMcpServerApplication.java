package com.docs.mcp.my.docsmcpserver;

import org.springframework.ai.autoonfigure.mcp.server.McpServerAutoConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
//local 에서 데이터 밀어넣을때 주석 해제하고 돌리기
//@SpringBootApplication(exclude = { McpServerAutoConfiguration.class })
public class DocsMcpServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(DocsMcpServerApplication.class, args);
    }

}
