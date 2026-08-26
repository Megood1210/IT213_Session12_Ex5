package com.mcp.config;

import com.mcp.resources.SchemaMcpResource;
import com.mcp.tools.AnalyticsMcpTools;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

@Configuration
public class McpServerConfig {
    private final SchemaMcpResource schemaMcpResource;
    private final AnalyticsMcpTools analyticsMcpTools;

    public McpServerConfig(SchemaMcpResource schemaMcpResource, AnalyticsMcpTools analyticsMcpTools) {
        this.schemaMcpResource = schemaMcpResource;
        this.analyticsMcpTools = analyticsMcpTools;
    }

    @Bean
    public Map<String, Object> mcpServerMetadata() {
        return Map.of(
            "serverName", "Logistics-Analytics-MCP-Server",
            "version", "1.0.0",
            "protocolVersion", "2024-11-05",
            "resources", List.of(
                Map.of(
                    "uri", SchemaMcpResource.RESOURCE_URI,
                    "name", SchemaMcpResource.RESOURCE_NAME,
                    "mimeType", SchemaMcpResource.MIME_TYPE
                )
            ),
            "tools", List.of(
                Map.of(
                    "name", "execute_read_only_query",
                    "description", "Thực thi câu lệnh SQL chỉ đọc (SELECT) an toàn để tra cứu số liệu thống kê"
                ),
                Map.of(
                    "name", "export_markdown_report",
                    "description", "Lưu trữ nội dung báo cáo phân tích Markdown vào tệp C:/data/reports/"
                )
            )
        );
    }
}
