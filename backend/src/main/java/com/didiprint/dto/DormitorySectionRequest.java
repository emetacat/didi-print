package com.didiprint.dto;

import com.didiprint.entity.DormitorySection;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "Payload for creating or updating a dormitory section")
public class DormitorySectionRequest {

    @NotNull(message = "Campus is required")
    @Schema(description = "Parent campus identifier", example = "1")
    private Long campusId;

    @NotBlank(message = "Section name is required")
    @Schema(description = "Section display name", example = "男生宿舍")
    private String name;

    @Schema(description = "Whether the section is locked for non-admin clients", example = "false")
    private Boolean locked;

    @Schema(description = "Ordering hint inside the campus", example = "1")
    private Integer displayOrder;

    public DormitorySection toEntity() {
        DormitorySection section = new DormitorySection();
        section.setCampusId(campusId);
        section.setName(name);
        section.setLocked(locked);
        section.setDisplayOrder(displayOrder);
        return section;
    }
}
