package com.didiprint.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("order_assignments")
@Schema(description = "History of order assignment decisions")
public class OrderAssignment {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("order_id")
    private Long orderId;

    @TableField("owner_id")
    private Long ownerId;

    @TableField("status")
    private String status;

    private String reason;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
