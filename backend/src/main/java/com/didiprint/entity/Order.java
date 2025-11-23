package com.didiprint.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("orders")
@Schema(description = "Print order record with pricing, contact info and lifecycle status")
public class Order {

    @TableId(type = IdType.AUTO)
    @Schema(description = "Primary identifier of the order", example = "5001")
    private Long id;

    @TableField("user_id")
    @Schema(description = "Submitting user ID", example = "1001")
    private Long userId;

    @TableField("printer_id")
    @Schema(description = "Printer ID", example = "2001")
    private Long printerId;

    @TableField("owner_id")
    @Schema(description = "Responsible owner ID", example = "3001")
    private Long ownerId;

    @TableField("paper_type")
    @Schema(description = "Selected paper type", example = "A4")
    private String paperType;

    @Schema(description = "Requested color mode", example = "color")
    private String color;

    @Schema(description = "Whether duplex printing is required", example = "true")
    private Boolean duplex;

    @Schema(description = "Number of copies requested", example = "2")
    private Integer copies;

    @TableField("subtotal_pages")
    @Schema(description = "Total number of pages counted for billing", example = "10")
    private Integer subtotalPages;

    @TableField("subtotal_price")
    @Schema(description = "Subtotal price before delivery fee", example = "8.50")
    private BigDecimal subtotalPrice;

    @TableField("delivery_method")
    @Schema(description = "Delivery method requested", example = "self_pickup")
    private String delivery;

    @TableField("delivery_fee")
    @Schema(description = "Delivery fee to charge", example = "2.00")
    private BigDecimal deliveryFee;

    @TableField("total_price")
    @Schema(description = "Total order price including delivery", example = "10.50")
    private BigDecimal totalPrice;

    @TableField("remark")
    @Schema(description = "Order remark supplied by the user", example = "Please print single-sided for page 3")
    private String note;

    @TableField("contact_name")
    @Schema(description = "Contact person name for fulfillment", example = "Chen Ming")
    private String contactName;

    @TableField("contact_phone")
    @Schema(description = "Contact phone number for fulfillment", example = "13800138000")
    private String contactPhone;

    @TableField("contact_address")
    @Schema(description = "Delivery/pickup address text", example = "上海市松江区大学路1号502室")
    private String contactAddress;

    @TableField("preview_snapshot")
    @Schema(description = "Optional preview asset path", example = "/previews/order-5001.png")
    private String previewSnapshot;

    @TableField("file_original_name")
    @Schema(description = "Original filename uploaded by the user", example = "brochure.pdf")
    private String fileOriginalName;

    @TableField("file_stored_name")
    @Schema(description = "Stored filename on the server", example = "a1b2c3d4.pdf")
    private String fileStoredName;

    @TableField("file_content_type")
    @Schema(description = "MIME type of the uploaded file", example = "application/pdf")
    private String fileContentType;

    @TableField("file_size")
    @Schema(description = "Size of the uploaded file in bytes", example = "102400")
    private Long fileSize;

    @TableField("file_path")
    @Schema(description = "Absolute or relative path of the stored file", example = "/orders/2025/01/15/a1b2c3d4.pdf")
    private String filePath;

    @TableField("assignment_status")
    @Schema(description = "Assignment status (PENDING/ASSIGNED/FAILED)", example = "PENDING")
    private String assignmentStatus;

    @TableField("payment_status")
    @Schema(description = "Payment status (UNPAID/PAID/REFUNDED)", example = "UNPAID")
    private String paymentStatus;

    @Schema(description = "Lifecycle status of the order", example = "AWAITING_PAYMENT")
    private String status;

    @TableField("after_sales_note")
    @Schema(description = "After-sales note recorded by support", example = "Refund issued on 05-01")
    private String afterSalesNote;

    @TableField("accept_note")
    @Schema(description = "Note recorded when the order was accepted", example = "Files verified, printing starts soon")
    private String acceptNote;

    @TableField("accepted_at")
    @Schema(description = "Timestamp when the order was accepted", example = "2025-01-15T09:00:00")
    private LocalDateTime acceptedAt;

    @TableField("accepted_by")
    @Schema(description = "Identifier of the user or admin who accepted the order", example = "3001")
    private Long acceptedBy;

    @TableField("paid_at")
    @Schema(description = "Timestamp when payment was completed")
    private LocalDateTime paidAt;

    @TableField("completed_at")
    @Schema(description = "Timestamp when order marked completed")
    private LocalDateTime completedAt;

    @TableField("cancelled_at")
    @Schema(description = "Timestamp when order was cancelled")
    private LocalDateTime cancelledAt;

    @TableField("created_at")
    @Schema(description = "Order creation timestamp", example = "2025-01-15T08:30:00")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    @Schema(description = "Order last update timestamp", example = "2025-01-15T09:00:00")
    private LocalDateTime updatedAt;
}
