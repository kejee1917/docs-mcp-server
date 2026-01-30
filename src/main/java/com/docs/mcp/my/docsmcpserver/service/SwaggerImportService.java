package com.docs.mcp.my.docsmcpserver.service;

import com.docs.mcp.my.docsmcpserver.entity.ApiEndpoint;
import com.docs.mcp.my.docsmcpserver.entity.ApiParameter;
import com.docs.mcp.my.docsmcpserver.entity.ApiSchema;
import com.docs.mcp.my.docsmcpserver.entity.ApiService;
import com.docs.mcp.my.docsmcpserver.repository.ApiEndpointRepository;
import com.docs.mcp.my.docsmcpserver.repository.ApiParameterRepository;
import com.docs.mcp.my.docsmcpserver.repository.ApiSchemaRepository;
import com.docs.mcp.my.docsmcpserver.repository.ApiServiceRepository;
import io.swagger.v3.core.util.Json;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.parser.OpenAPIV3Parser;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SwaggerImportService {

    private final ApiServiceRepository serviceRepo;
    private final ApiEndpointRepository endpointRepo;
    private final ApiParameterRepository parameterRepo;
    private final ApiSchemaRepository schemaRepo;

//    @Value("${swagger.import-url}")
//    private String swaggerUrl;
//
//    /**
//     * 애플리케이션 시작 시 자동으로 Swagger를 읽어오고 싶다면
//     * @PostConstruct를 활용할 수 있습니다.
//     */
//    @PostConstruct
//    public void init() {
//        System.out.println("설정된 Swagger URL: " + swaggerUrl);
//        // 여기서 바로 import 로직을 실행할 수 있습니다.
//        importSwagger(swaggerUrl, "TEST_API");
//    }

    @Transactional
    public void importSwagger(String url, String serviceName) {
        OpenAPI openAPI = new OpenAPIV3Parser().read(url);
        if (openAPI == null) throw new RuntimeException("Swagger를 읽을 수 없습니다.");

        // 1. 서비스 정보 저장
        ApiService apiService = new ApiService();
        apiService.setServiceName(serviceName);
        apiService.setBaseUrl(openAPI.getServers().isEmpty() ? "" : openAPI.getServers().get(0).getUrl());
        apiService.setSwaggerUrl(url);
        final ApiService savedService = serviceRepo.save(apiService);

        // 2. 경로(Paths) 순회
        openAPI.getPaths().forEach((path, pathItem) -> {
            pathItem.readOperationsMap().forEach((method, operation) -> {
                // 엔드포인트 저장
                ApiEndpoint endpoint = new ApiEndpoint();
                endpoint.setApiService(savedService);
                endpoint.setPath(path);
                endpoint.setMethod(method.name());
                endpoint.setSummary(operation.getSummary());
                endpoint.setDescription(operation.getDescription());
                endpoint.setOperationId(operation.getOperationId());
                final ApiEndpoint savedEndpoint = endpointRepo.save(endpoint);

                // 3. 파라미터 저장 (Query, Path, Header 등)
                if (operation.getParameters() != null) {
                    operation.getParameters().forEach(p -> {
                        ApiParameter param = new ApiParameter();
                        param.setEndpoint(savedEndpoint);
                        param.setName(p.getName());
                        param.setInType(p.getIn());
                        param.setRequired(p.getRequired() != null && p.getRequired());
                        param.setDataType(p.getSchema() != null ? p.getSchema().getType() : "unknown");
                        param.setDescription(p.getDescription());
                        parameterRepo.save(param);
                    });
                }

                // 4. Request Body 저장 (스키마)
                if (operation.getRequestBody() != null) {
                    saveSchema(savedEndpoint, "REQUEST", "200", operation.getRequestBody().getContent());
                }

                // 5. Responses 저장 (스키마)
                if (operation.getResponses() != null) {
                    operation.getResponses().forEach((code, response) -> {
                        saveSchema(savedEndpoint, "RESPONSE", code, response.getContent());
                    });
                }
            });
        });
    }

    private void saveSchema(ApiEndpoint endpoint, String type, String statusCode, Content content) {
        if (content == null) return;
        content.forEach((mediaType, media) -> {
            ApiSchema schema = new ApiSchema();
            schema.setEndpoint(endpoint);
            schema.setType(type);
            schema.setStatusCode(statusCode);
            schema.setContentType(mediaType);
            // 스키마 객체를 JSON 문자열로 변환하여 저장
            schema.setSchemaJson(Json.pretty(media.getSchema()));
            schema.setSchemaJson(Json.pretty(media.getSchema()));
            schemaRepo.save(schema);
        });
    }
}