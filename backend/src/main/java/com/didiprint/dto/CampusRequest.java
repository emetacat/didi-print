package com.didiprint.dto;

import com.didiprint.entity.Campus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Payload for creating or updating a campus")
public class CampusRequest {

    @NotBlank(message = "Campus name is required")
    @Schema(description = "Campus display name", example = "南通校区")
    private String name;

    @Schema(description = "Whether the campus is locked for non-admin clients", example = "false")
    private Boolean locked;

    @Schema(description = "Ordering hint for UI lists", example = "1")
    private Integer displayOrder;

    public Campus toEntity() {
        Campus campus = new Campus();
        campus.setName(name);
        campus.setLocked(locked);
        campus.setDisplayOrder(displayOrder);
        return campus;
    }
}
