package com.didiprint.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("orders")
@Schema(description = "Print order record with pricing and file metadata")
public class Order {
    // DB: orders.id 订单ID
    @TableId(type = IdType.AUTO)
    @Schema(description = "Primary identifier of the order", example = "5001")
    private Long id;

    // DB: orders.user_id 用户ID
    @TableField("user_id")
    @Schema(description = "User who submitted the order", example = "1001")
    private Long userId;

    // DB: orders.printer_id 打印机ID
    @TableField("printer_id")
    @Schema(description = "Printer involved in fulfilling the order", example = "2001")
    private Long printerId;

    // DB: orders.owner_id 机主ID
    @TableField("owner_id")
    @Schema(description = "Owner responsible for the printer", example = "3001")
    private Long ownerId;

    // DB: orders.paper_type 纸张类型
    @TableField("paper_type")
    @Schema(description = "Selected paper type", example = "A4")
    private String paperType;

    // DB: orders.color 颜色
    @Schema(description = "Requested color mode", example = "color")
    private String color;

    // DB: orders.duplex 是否双面打印
    @Schema(description = "Whether duplex printing is required", example = "true")
    private Boolean duplex;

    // DB: orders.copies 份数
    @Schema(description = "Number of copies requested", example = "2")
    private Integer copies;

    // DB: orders.subtotal_pages 总页数
    @TableField("subtotal_pages")
    @Schema(description = "Total number of pages counted for billing", example = "10")
    private Integer subtotalPages;

    // DB: orders.subtotal_price 小计价格
    @TableField("subtotal_price")
    @Schema(description = "Subtotal price before delivery fee", example = "8.50")
    private BigDecimal subtotalPrice;

    // DB: orders.file_original_name 原始文件名
    @TableField("file_original_name")
    @Schema(description = "Original filename uploaded by the user", example = "brochure.pdf")
    private String fileOriginalName;

    // DB: orders.file_stored_name 存储文件名
    @TableField("file_stored_name")
    @Schema(description = "Stored filename on the server", example = "a1b2c3d4.pdf")
    private String fileStoredName;

    // DB: orders.file_content_type 文件类型
    @TableField("file_content_type")
    @Schema(description = "MIME type of the uploaded file", example = "application/pdf")
    private String fileContentType;

    // DB: orders.file_size 文件大小
    @TableField("file_size")
    @Schema(description = "Size of the uploaded file in bytes", example = "102400")
    private Long fileSize;

    // DB: orders.file_path 文件路径
    @TableField("file_path")
    @Schema(description = "Absolute or relative path of the stored file", example = "/orders/2025/01/15/a1b2c3d4.pdf")
    private String filePath;

    // DB: orders.note 备注
    @TableField("remark")
    @Schema(description = "Order remark supplied by the user", example = "Please print single-sided for page 3")
    private String note;

    // DB: orders.delivery 取件方式
    @Schema(description = "Delivery method requested", example = "self_pickup")
    private String delivery;

    // DB: orders.delivery_fee 配送费
    @TableField("delivery_fee")
    @Schema(description = "Delivery fee to charge", example = "2.00")
    private BigDecimal deliveryFee;

    // DB: orders.total_price 总价
    @TableField("total_price")
    @Schema(description = "Total order price including delivery", example = "10.50")
    private BigDecimal totalPrice;

    // DB: orders.status 状态
    @Schema(description = "Current processing status", example = "pending")
    private String status;

    // DB: orders.created_at 创建时间
    @TableField("created_at")
    @Schema(description = "Order creation timestamp", example = "2025-01-15T08:30:00")
    private LocalDateTime createdAt;

    // DB: orders.accepted_at 接单时间
    @TableField("accepted_at")
    @Schema(description = "Timestamp when the order was accepted", example = "2025-01-15T09:00:00")
    private LocalDateTime acceptedAt;

    // DB: orders.accepted_by 接单人ID
    @TableField("accepted_by")
    @Schema(description = "Identifier of the user or admin who accepted the order", example = "3001")
    private Long acceptedBy;

    // DB: orders.accept_note 接单备注
    @TableField("accept_note")
    @Schema(description = "Note recorded when the order was accepted", example = "Files verified, printing starts in 5 minutes")
    private String acceptNote;
}
