package com.docs.mcp.my.docsmcpserver.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Entity
@Table(name = "api_endpoints")
@Getter @Setter
public class ApiEndpoint {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "service_id")
    private ApiService apiService;

    private String path;
    private String method;
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String operationId;
    private String tags;

    @OneToMany(mappedBy = "endpoint", cascade = CascadeType.ALL)
    private List<ApiParameter> parameters;

    @OneToMany(mappedBy = "endpoint", cascade = CascadeType.ALL)
    private List<ApiSchema> schemas;
}