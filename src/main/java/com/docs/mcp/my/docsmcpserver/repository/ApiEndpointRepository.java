package com.docs.mcp.my.docsmcpserver.repository;

import com.docs.mcp.my.docsmcpserver.entity.ApiEndpoint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApiEndpointRepository extends JpaRepository<ApiEndpoint, Long> {
    List<ApiEndpoint> findBySummaryContainingOrDescriptionContaining(String summary, String description);

}