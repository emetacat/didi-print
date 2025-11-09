package com.didiprint.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("dormitory")
@Schema(description = "Dormitory room definition referencing campus, section, and building hierarchy")
public class Dormitory {

    @TableId(type = IdType.AUTO)
    @Schema(description = "Primary key of the dormitory record", example = "12")
    private Long id;

    @NotNull(message = "Campus is required")
    @TableField("campus_id")
    @Schema(description = "Parent campus identifier", example = "1")
    private Long campusId;

    @NotNull(message = "Section is required")
    @TableField("section_id")
    @Schema(description = "Parent section identifier", example = "3")
    private Long sectionId;

    @TableField("building_id")
    @Schema(description = "Parent building identifier; can be null for single-building sections", example = "5")
    private Long buildingId;

    @TableField("area")
    @Schema(description = "Campus display name snapshot (e.g. 南通校区)", example = "南通校区")
    private String area;

    @TableField("section")
    @Schema(description = "Dormitory section display name (e.g. 男生宿舍)", example = "男生宿舍")
    private String section;

    @TableField("building")
    @Schema(description = "Building display name; null when the section has no building differentiation", example = "4号楼")
    private String building;

    @Pattern(regexp = "^[1-9][0-9]{2}$", message = "Room number must be a three-digit value that does not start with 0")
    @TableField("room_number")
    @Schema(description = "Three-digit dormitory room number without leading zero", example = "944")
    private String roomNumber;

    @TableField("created_at")
    @Schema(description = "Record creation timestamp", example = "2025-10-20T12:30:00")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    @Schema(description = "Record last updated timestamp", example = "2025-10-21T08:30:00")
    private LocalDateTime updatedAt;
}
