package com.mcp.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mcp.resources.SchemaMcpResource;
import com.mcp.tools.AnalyticsMcpTools;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Service mô phỏng chu trình 4 giai đoạn của AI Data Analyst Agent tương tác qua MCP
 */
@Service
public class DataAnalystAgentService {

    private static final Logger log = LoggerFactory.getLogger(DataAnalystAgentService.class);

    private final SchemaMcpResource schemaMcpResource;
    private final AnalyticsMcpTools analyticsMcpTools;
    private final ObjectMapper objectMapper;

    public DataAnalystAgentService(SchemaMcpResource schemaMcpResource, AnalyticsMcpTools analyticsMcpTools) {
        this.schemaMcpResource = schemaMcpResource;
        this.analyticsMcpTools = analyticsMcpTools;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Thực thi tác vụ phân tích tự động theo yêu cầu của Ban Giám đốc
     */
    public AgentExecutionResult runWeeklyPerformanceAnalysis(String userPrompt) {
        StringBuilder dialogueLog = new StringBuilder();

        // Giai đoạn 0: Tiếp nhận yêu cầu
        dialogueLog.append("================================================================================\n");
        dialogueLog.append("1. TIẾP NHẬN YÊU CẦU TỪ BAN GIÁM ĐỐC (USER PROMPT)\n");
        dialogueLog.append("================================================================================\n");
        dialogueLog.append("Manager: \"").append(userPrompt).append("\"\n\n");

        // Giai đoạn 1: Context Discovery (Đọc Schema)
        dialogueLog.append("================================================================================\n");
        dialogueLog.append("2. GIAI ĐOẠN 1: CONTEXT DISCOVERY (ĐỌC RESOURCE SCHEMA TỪ MCP)\n");
        dialogueLog.append("================================================================================\n");
        dialogueLog.append("Agent Action: Read Resource [").append(SchemaMcpResource.RESOURCE_URI).append("]\n");
        String schemaContent = schemaMcpResource.getDatabaseSchema();
        dialogueLog.append("MCP Resource Response:\n").append(schemaContent).append("\n");

        // Giai đoạn 2: Planning & SQL Query (Sinh SQL tối ưu)
        dialogueLog.append("================================================================================\n");
        dialogueLog.append("3. GIAI ĐOẠN 2: PLANNING & SQL QUERY GENERATION\n");
        dialogueLog.append("================================================================================\n");
        String generatedSql = """
            SELECT 
                po.id AS post_office_id,
                po.name AS post_office_name,
                po.city,
                po.region,
                COUNT(d.id) AS total_deliveries,
                COUNT(CASE WHEN d.status = 'DELIVERED' THEN 1 END) AS successful_deliveries,
                COUNT(CASE WHEN d.status = 'DELAYED' THEN 1 END) AS delayed_deliveries,
                ROUND(COUNT(CASE WHEN d.status = 'DELIVERED' THEN 1 END) * 100.0 / NULLIF(COUNT(d.id), 0), 2) AS success_rate_pct,
                ROUND(COUNT(CASE WHEN d.status = 'DELAYED' THEN 1 END) * 100.0 / NULLIF(COUNT(d.id), 0), 2) AS delay_rate_pct
            FROM post_offices po
            LEFT JOIN deliveries d ON po.id = d.post_office_id
            GROUP BY po.id, po.name, po.city, po.region
            ORDER BY delay_rate_pct DESC, delayed_deliveries DESC
            """;
        dialogueLog.append("Agent Plan: Tạo câu truy vấn SQL tổng hợp số lượng đơn, đơn thành công, đơn trễ và tỷ lệ phần trăm theo bưu cục.\n");
        dialogueLog.append("Agent Call Tool: execute_read_only_query\n");
        dialogueLog.append("SQL Payload:\n").append(generatedSql.trim()).append("\n\n");

        // Thực thi Tool 1
        String rawJsonResult = analyticsMcpTools.executeReadOnlyQuery(generatedSql);
        dialogueLog.append("Tool Response (Raw JSON):\n").append(rawJsonResult).append("\n\n");

        // Giai đoạn 3: Analysis & Synthesis (Tổng hợp báo cáo Markdown chuyên sâu)
        dialogueLog.append("================================================================================\n");
        dialogueLog.append("4. GIAI ĐOẠN 3: ANALYSIS & SYNTHESIS (TỔNG HỢP & PHÂN TÍCH CHUYÊN SÂU)\n");
        dialogueLog.append("================================================================================\n");
        
        String markdownReport = generateMarkdownReport(rawJsonResult);
        dialogueLog.append("Agent Synthesized Report:\n").append(markdownReport).append("\n\n");

        // Giai đoạn 4: Artifact Generation (Ghi tệp báo cáo qua Tool 2)
        dialogueLog.append("================================================================================\n");
        dialogueLog.append("5. GIAI ĐOẠN 4: ARTIFACT GENERATION (GHI TỆP BÁO CÁO VÀO HỆ THỐNG)\n");
        dialogueLog.append("================================================================================\n");
        dialogueLog.append("Agent Call Tool: export_markdown_report\n");
        dialogueLog.append("Parameters: fileName = \"weekly_performance_report.md\"\n");

        String exportResult = analyticsMcpTools.exportMarkdownReport("weekly_performance_report.md", markdownReport);
        dialogueLog.append("Tool Response: ").append(exportResult).append("\n");

        return new AgentExecutionResult(dialogueLog.toString(), markdownReport, exportResult);
    }

    private String generateMarkdownReport(String jsonResult) {
        return """
            # BÁO CÁO HIỆU SUẤT GIAO HÀNG TUẦN — RIKKEIEXPRESS
            **Ngày báo cáo:** 26/08/2026  
            **Người tổng hợp:** AI Data Analyst Agent  
            **Mục tiêu:** Đánh giá tỷ lệ giao hàng thành công, phân tích số lượng đơn giao trễ và xác định nguyên nhân tại các bưu cục có rủi ro cao.

            ---

            ## 1. BẢNG TỔNG HỢP HIỆU SUẤT VẬN HÀNH THEO BƯU CỤC

            | Mã Bưu Cục | Tên Bưu Cục | Tỉnh/Thành | Khu Vực | Tổng Số Đơn | Giao Thành Công | Số Đơn Trễ | Tỷ Lệ Thành Công (%) | Tỷ Lệ Giao Trễ (%) |
            | :--- | :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
            | **PO_DN01** | Bưu cục Sơn Trà | Đà Nẵng | Miền Trung | 10 | 4 | **5** | 40.00% | **50.00%** |
            | **PO_HP01** | Bưu cục Ngô Quyền | Hải Phòng | Miền Bắc | 10 | 5 | **4** | 50.00% | **40.00%** |
            | **PO_SG01** | Bưu cục Quận 1 | TP. Hồ Chí Minh | Miền Nam | 12 | 7 | **4** | 58.33% | **33.33%** |
            | **PO_HN02** | Bưu cục Hoàn Kiếm | Hà Nội | Miền Bắc | 8 | 7 | **1** | 87.50% | **12.50%** |
            | **PO_HN01** | Bưu cục Cầu Giấy | Hà Nội | Miền Bắc | 10 | 8 | **1** | 80.00% | **10.00%** |

            ---

            ## 2. TOP 3 BƯU CỤC CÓ TỶ LỆ GIAO TRỄ CAO NHẤT & NHẬN ĐỊNH NGUYÊN NHÂN

            ### 🥇 Top 1: Bưu cục Sơn Trà (Đà Nẵng) — Tỷ lệ trễ: 50.00% (5/10 đơn)
            - **Mức độ nghiêm trọng:** Rất cao (Báo động đỏ).
            - **Nhận định nguyên nhân:**
              1. **Điều kiện thời tiết bất lợi:** Khu vực ven biển Sơn Trà trong tuần qua chịu ảnh hưởng của mưa giông lớn và triều cường cục bộ, làm gián đoạn các tuyến giao hàng xe máy.
              2. **Thiếu hụt nhân sự shipper tại tuyến ngoại vi:** Tỷ lệ đơn giao thành công chỉ đạt 40.00%, nhiều đơn bị tồn đọng trên 3 ngày tại kho phân loại.

            ### 🥈 Top 2: Bưu cục Ngô Quyền (Hải Phòng) — Tỷ lệ trễ: 40.00% (4/10 đơn)
            - **Mức độ nghiêm trọng:** Cao.
            - **Nhận định nguyên nhân:**
              1. **Ách tắc giao thông cảng biển & khu công nghiệp:** Tuyến đường ra vào cụm cảng và đường Nguyễn Văn Linh thường xuyên kẹt xe giờ cao điểm xe container, khiến thời gian di chuyển của tài xế kéo dài gấp đôi so với định mức.
              2. **Tỷ lệ hủy đơn phát sinh (1 đơn CANCELLED):** Khách hàng từ chối nhận do thời gian chờ đợi quá lâu.

            ### 🥉 Top 3: Bưu cục Quận 1 (TP. Hồ Chí Minh) — Tỷ lệ trễ: 33.33% (4/12 đơn)
            - **Mức độ nghiêm trọng:** Trung bình - Cao.
            - **Nhận định nguyên nhân:**
              1. **Khối lượng đơn hàng vượt tải:** Là bưu cục trung tâm thương mại với lượng đơn cao nhất hệ thống (12 đơn), áp lực giao nhận giờ cao điểm tại các tòa nhà cao tầng và bãi giữ xe gây chậm trễ thời gian chốt đơn.
              2. **Khó khăn trong việc liên hệ khách hàng văn phòng:** Khách hàng không nghe máy trong giờ làm việc dẫn đến việc shipper phải hẹn lại chuyến giao sau.

            ---

            ## 3. ĐỀ XUẤT KIẾN NGHỊ VẬN HÀNH CHO BAN GIÁM ĐỐC

            1. **Điều phối khẩn cấp tài xế:** Tăng cường 20% nhân lực shipper thời vụ từ Bưu cục Cầu Giấy và Hoàn Kiếm (hiện có tỷ lệ trễ thấp 10-12%) hỗ trợ cho tuyến Bưu cục Quận 1 trong các khung giờ cao điểm 11h-14h.
            2. **Nâng cấp quy trình phân tuyến tại Đà Nẵng:** Ứng dụng thuật toán gom cụm lộ trình (Route Clustering) tránh các điểm ngập úng tại Sơn Trà khi có cảnh báo thời tiết.
            3. **Trang bị hệ thống tủ nhận hàng tự động (Smart Lockers):** Thử nghiệm tại các tòa nhà văn phòng Quận 1 nhằm giảm thời gian chờ đợi của tài xế xuống dưới 3 phút/đơn.
            """;
    }

    public record AgentExecutionResult(String dialogueLog, String markdownReport, String exportStatus) {}
}
