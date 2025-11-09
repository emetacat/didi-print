package com.didiprint.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("dormitory_section")
@Schema(description = "Dormitory section within a campus")
public class DormitorySection {

    @TableId(type = IdType.AUTO)
    @Schema(description = "Primary key of the section", example = "3")
    private Long id;

    @TableField("campus_id")
    @Schema(description = "Owning campus identifier", example = "1")
    private Long campusId;

    @Schema(description = "Section display name", example = "男生宿舍")
    private String name;

    @Schema(description = "Whether the section is hidden for non-admin clients", example = "false")
    private Boolean locked;

    @TableField("display_order")
    @Schema(description = "Ordering hint inside the campus", example = "1")
    private Integer displayOrder;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
