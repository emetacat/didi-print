package com.didiprint.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("users")
@Schema(description = "User profile record")
public class User {
    @TableId(type = IdType.AUTO)
    @Schema(description = "Primary identifier of the user", example = "1001")
    private Long id;

    @Schema(description = "Display nickname of the user", example = "Alice")
    private String nickname;

    @Schema(description = "Contact phone number", example = "13800000000")
    private String phone;

    @TableField("address_line")
    @Schema(description = "Free-form delivery/contact address provided by the user", example = "上海市松江大学城文汇路800号5栋502")
    private String addressLine;

    @TableField("created_at")
    @Schema(description = "Timestamp when the user was created in the system", example = "2025-01-15T08:30:00")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    @Schema(description = "Timestamp when the user was last updated in the system", example = "2025-01-15T08:30:00")
    private LocalDateTime updatedAt;
}
