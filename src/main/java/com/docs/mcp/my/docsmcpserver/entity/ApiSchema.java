package com.docs.mcp.my.docsmcpserver.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "api_schemas")
@Getter @Setter
public class ApiSchema {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "endpoint_id")
    private ApiEndpoint endpoint;

    private String type; // REQUEST or RESPONSE
    private String statusCode; // 예: 200, 404
    private String contentType;

    @Column(columnDefinition = "JSON") // MySQL의 JSON 타입과 매핑
    private String schemaJson;
}