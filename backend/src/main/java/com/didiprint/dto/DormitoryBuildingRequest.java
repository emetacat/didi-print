package com.didiprint.dto;

import com.didiprint.entity.DormitoryBuilding;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "Payload for creating or updating a dormitory building")
public class DormitoryBuildingRequest {

    @NotNull(message = "Section is required")
    @Schema(description = "Parent section identifier", example = "3")
    private Long sectionId;

    @Schema(description = "Building display name; leave blank to represent a section without building differentiation", example = "4号楼")
    private String name;

    @Schema(description = "Whether the building is locked for non-admin clients", example = "false")
    private Boolean locked;

    @Schema(description = "Ordering hint inside the section", example = "1")
    private Integer displayOrder;

    public DormitoryBuilding toEntity() {
        DormitoryBuilding building = new DormitoryBuilding();
        building.setSectionId(sectionId);
        building.setName(name);
        building.setLocked(locked);
        building.setDisplayOrder(displayOrder);
        return building;
    }
}
