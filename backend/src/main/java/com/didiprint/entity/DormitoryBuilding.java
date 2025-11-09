package com.didiprint.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("dormitory_building")
@Schema(description = "Dormitory building grouped under a section")
public class DormitoryBuilding {

    @TableId(type = IdType.AUTO)
    @Schema(description = "Primary key of the building record", example = "12")
    private Long id;

    @TableField("section_id")
    @Schema(description = "Parent section identifier", example = "3")
    private Long sectionId;

    @Schema(description = "Building display name; null means the section has no building differentiation", example = "4号楼")
    private String name;

    @Schema(description = "Whether the building is hidden for non-admin clients", example = "false")
    private Boolean locked;

    @TableField("display_order")
    @Schema(description = "Ordering hint inside the section", example = "2")
    private Integer displayOrder;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
