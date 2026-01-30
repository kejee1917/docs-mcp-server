package com.docs.mcp.my.docsmcpserver.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "api_parameters")
@Getter @Setter
public class ApiParameter {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "endpoint_id")
    private ApiEndpoint endpoint;

    private String name;
    private String inType; // query, path, header 등
    private boolean required;
    private String dataType;

    @Column(columnDefinition = "TEXT")
    private String description;
}