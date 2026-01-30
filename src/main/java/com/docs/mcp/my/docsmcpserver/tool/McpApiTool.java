package com.docs.mcp.my.docsmcpserver.tool;

import com.docs.mcp.my.docsmcpserver.entity.ApiEndpoint;
import com.docs.mcp.my.docsmcpserver.repository.ApiEndpointRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool; // 이 패키지를 사용합니다
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class McpApiTool {

    private final ApiEndpointRepository endpointRepo;

    /**
     * @Tool 어노테이션의 value가 도구의 설명(Description)이 됩니다.
     */
    @Tool(description = "키워드로 관련 API 엔드포인트를 검색합니다.")
    public String searchApi(String keyword) {
        List<ApiEndpoint> results = endpointRepo.findBySummaryContainingOrDescriptionContaining(keyword, keyword);

        if (results.isEmpty()) return "관련 API를 찾을 수 없습니다.";

        return results.stream()
                .map(e -> String.format("[%d] %s %s: %s", e.getId(), e.getMethod(), e.getPath(), e.getSummary()))
                .collect(Collectors.joining("\n"));
    }

    @Tool(description = "특정 API의 상세 정보(파라미터 등)를 조회합니다.")
    @Transactional(readOnly = true)
    public String getApiDetail(Long id) {
        return endpointRepo.findById(id)
                .map(e -> {
                    StringBuilder sb = new StringBuilder();
                    sb.append(String.format("### API: %s %s\n", e.getMethod(), e.getPath()));
                    sb.append("설명: ").append(e.getDescription()).append("\n");
                    sb.append("파라미터:\n");
                    e.getParameters().forEach(p ->
                        sb.append(String.format("- %s (%s): %s\n", p.getName(), p.getInType(), p.getDescription()))
                    );
                    return sb.toString();
                })
                .orElse("API를 찾을 수 없습니다.");
    }
}