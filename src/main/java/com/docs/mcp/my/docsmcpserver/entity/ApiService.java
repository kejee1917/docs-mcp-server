package com.docs.mcp.my.docsmcpserver.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "api_services")
@Getter @Setter
public class ApiService {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String serviceName;
    private String baseUrl;
    private String swaggerUrl;

    @Column(updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "apiService", cascade = CascadeType.ALL)
    private List<ApiEndpoint> endpoints;
}