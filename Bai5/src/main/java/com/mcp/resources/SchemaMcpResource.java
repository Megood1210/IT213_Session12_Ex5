package com.mcp.resources;

import org.springframework.stereotype.Component;

@Component
public class SchemaMcpResource {
    public static final String RESOURCE_URI = "resource://db/logistics-schema";
    public static final String RESOURCE_NAME = "Logistics Database Schema";
    public static final String MIME_TYPE = "text/plain";

    /**
     * Trả về chi tiết DDL và mô tả ngữ nghĩa của các bảng trong CSDL Logistics
     */
    public String getDatabaseSchema() {
        return """
            === LOGISTICS DATABASE SCHEMA ===
            
            1. Table: post_offices (Thông tin danh mục các bưu cục)
               - id: VARCHAR(10) PRIMARY KEY (Mã định danh bưu cục, ví dụ: 'PO_HN01', 'PO_SG01')
               - name: VARCHAR(100) NOT NULL (Tên bưu cục, ví dụ: 'Bưu cục Cầu Giấy', 'Bưu cục Quận 1')
               - city: VARCHAR(50) NOT NULL (Tên tỉnh/thành phố, ví dụ: 'Hà Nội', 'TP. Hồ Chí Minh', 'Đà Nẵng')
               - region: VARCHAR(20) NOT NULL (Khu vực địa lý: 'Miền Bắc', 'Miền Trung', 'Miền Nam')
            
            2. Table: deliveries (Thông tin vận hành và trạng thái đơn hàng)
               - id: VARCHAR(20) PRIMARY KEY (Mã định danh bản ghi đơn hàng, ví dụ: 'DEL_HN_01')
               - tracking_code: VARCHAR(20) UNIQUE NOT NULL (Mã vận đơn công khai, ví dụ: 'RK-HN-001')
               - post_office_id: VARCHAR(10) REFERENCES post_offices(id) (Khóa ngoại liên kết tới bưu cục quản lý)
               - status: VARCHAR(20) NOT NULL (Trạng thái đơn hàng: 'DELIVERED', 'DELAYED', 'IN_TRANSIT', 'CANCELLED')
               - created_at: TIMESTAMP NOT NULL (Thời điểm đơn hàng được tiếp nhận vào hệ thống)
               - delivered_at: TIMESTAMP (Thời điểm giao hàng thành công, NULL nếu chưa giao xong)
               - shipping_fee: DECIMAL(10,2) NOT NULL (Cước phí vận chuyển tính bằng VNĐ)
            
            Relationship:
            - post_offices.id (1) <---> (N) deliveries.post_office_id
            
            Business Rules:
            - Đơn giao trễ: status = 'DELAYED'
            - Đơn giao thành công: status = 'DELIVERED'
            - Tổng số đơn của bưu cục: COUNT(deliveries.id)
            - Tỷ lệ giao thành công: (COUNT(CASE WHEN status = 'DELIVERED' THEN 1 END) * 100.0 / COUNT(*))
            - Tỷ lệ giao trễ: (COUNT(CASE WHEN status = 'DELAYED' THEN 1 END) * 100.0 / COUNT(*))
            """;
    }
}
