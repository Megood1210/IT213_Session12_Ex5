package com.mcp.tools;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.mcp.security.SafeSqlValidator;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;


@Component
public class AnalyticsMcpTools {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;
    private final String reportDirectoryPath;

    public AnalyticsMcpTools(
        JdbcTemplate jdbcTemplate,
        @Value("${mcp.reports.directory:C:/data/reports/}") String reportDirectoryPath
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
        this.reportDirectoryPath = reportDirectoryPath;
    }

    /**
     * Tool 1: execute_read_only_query
     * Thực thi câu lệnh SQL chỉ đọc (SELECT) an toàn để tra cứu số liệu thống kê.
     */
    @Tool(
        name = "execute_read_only_query",
        description = "Thực thi câu lệnh SQL chỉ đọc (SELECT) an toàn để tra cứu số liệu thống kê vận chuyển từ cơ sở dữ liệu"
    )
    public String executeReadOnlyQuery(
        @ToolParam(description = "Câu lệnh SQL SELECT cần thực thi, ví dụ: SELECT * FROM post_offices") String sqlQuery
    ) {
        try {
            // Bước 1: Kiểm duyệt an toàn và cưỡng chế LIMIT qua SafeSqlValidator
            String sanitizedSql = SafeSqlValidator.validateAndSanitize(sqlQuery);

            // Bước 2: Thực thi câu lệnh trên CSDL
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(sanitizedSql);

            // Bước 3: Chuyển đổi kết quả thành định dạng JSON chuẩn
            return objectMapper.writeValueAsString(rows);
        } catch (SecurityException e) {
            return "{\"error\": \"BẢO MẬT TỪ CHỐI: " + e.getMessage() + "\"}";
        } catch (Exception e) {
            return "{\"error\": \"LỖI THỰC THI SQL: " + e.getMessage() + "\"}";
        }
    }

    /**
     * Tool 2: export_markdown_report
     * Ghi tệp báo cáo Markdown an toàn vào thư mục hệ thống C:/data/reports/ (chống Path Traversal).
     */
    @Tool(
        name = "export_markdown_report",
        description = "Lưu trữ nội dung báo cáo phân tích Markdown vào tệp trên hệ thống tại thư mục C:/data/reports/"
    )
    public String exportMarkdownReport(
        @ToolParam(description = "Tên tệp báo cáo, ví dụ: weekly_performance_report.md") String fileName,
        @ToolParam(description = "Nội dung báo cáo chi tiết định dạng Markdown") String markdownContent
    ) {
        try {
            // Kiểm tra rỗng
            if (fileName == null || fileName.trim().isEmpty()) {
                throw new IllegalArgumentException("Tên tệp không được để trống.");
            }

            String cleanFileName = fileName.trim();

            // Kiểm tra chống tấn công Path Traversal (chặn các ký tự .., /, \, :)
            if (cleanFileName.contains("..") || cleanFileName.contains("/") || cleanFileName.contains("\\") || cleanFileName.contains(":")) {
                throw new SecurityException("Phát hiện nguy cơ Path Traversal trong tên tệp: " + cleanFileName);
            }

            // Đảm bảo đuôi mở rộng là .md
            if (!cleanFileName.toLowerCase().endsWith(".md")) {
                cleanFileName = cleanFileName + ".md";
            }

            // Khởi tạo thư mục lưu trữ
            Path reportDir = Paths.get(reportDirectoryPath);
            try {
                if (!Files.exists(reportDir)) {
                    Files.createDirectories(reportDir);
                }
            } catch (Exception ex) {
                // Fallback nếu không có quyền ghi trực tiếp vào ổ C:/ trên môi trường hạn chế
                reportDir = Paths.get("data/reports");
                if (!Files.exists(reportDir)) {
                    Files.createDirectories(reportDir);
                }
            }

            // Ghi nội dung tệp với chuẩn UTF-8
            Path targetFile = reportDir.resolve(cleanFileName);
            Files.writeString(targetFile, markdownContent, StandardCharsets.UTF_8);

            return "SUCCESS: Báo cáo đã được lưu trữ thành công tại: " + targetFile.toAbsolutePath().normalize();
        } catch (SecurityException e) {
            return "ERROR_SECURITY: " + e.getMessage();
        } catch (IOException e) {
            return "ERROR_IO: Không thể ghi tệp: " + e.getMessage();
        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }
}
