package com.docs.mcp.my.docsmcpserver.config;

import com.docs.mcp.my.docsmcpserver.service.SwaggerImportService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataLoader {

    @Value("${swagger.import-url}")
    private String swaggerUrl;

    @Bean
    public ApplicationRunner initData(SwaggerImportService importService) {
        return args -> {
            //System.out.println("서버가 시작되었습니다. Swagger 데이터를 불러옵니다: " + swaggerUrl);
            // 외부 호출이므로 트랜잭션 프록시가 정상 작동합니다.
            importService.importSwagger(swaggerUrl, "TEST_API");
        };
    }
}