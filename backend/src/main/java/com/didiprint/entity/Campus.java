package com.didiprint.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("campus")
@Schema(description = "Campus definition for dormitory hierarchy")
public class Campus {

    @TableId(type = IdType.AUTO)
    @Schema(description = "Primary key of the campus record", example = "1")
    private Long id;

    @Schema(description = "Campus display name", example = "南通校区")
    private String name;

    @Schema(description = "Whether the campus is locked for non-admin clients", example = "false")
    private Boolean locked;

    @TableField("display_order")
    @Schema(description = "Ordering hint used in UI lists", example = "1")
    private Integer displayOrder;

    @TableField("created_at")
    @Schema(description = "Timestamp when the campus was created", example = "2025-01-01T08:00:00")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    @Schema(description = "Timestamp when the campus was last updated", example = "2025-01-02T08:00:00")
    private LocalDateTime updatedAt;
}
