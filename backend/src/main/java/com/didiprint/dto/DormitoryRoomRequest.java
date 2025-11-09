package com.didiprint.dto;

import com.didiprint.entity.Dormitory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
@Schema(description = "Payload for creating or updating a dormitory room")
public class DormitoryRoomRequest {

    @NotNull(message = "Campus is required")
    @Schema(description = "Parent campus identifier", example = "1")
    private Long campusId;

    @NotNull(message = "Section is required")
    @Schema(description = "Parent section identifier", example = "3")
    private Long sectionId;

    @Schema(description = "Parent building identifier; null for sections without building differentiation", example = "5")
    private Long buildingId;

    @NotBlank(message = "Room number is required")
    @Pattern(regexp = "^[1-9][0-9]{2}$", message = "Room number must be a three-digit value that does not start with 0")
    @Schema(description = "Three-digit dormitory room number", example = "944")
    private String roomNumber;

    public Dormitory toEntity() {
        Dormitory dormitory = new Dormitory();
        dormitory.setCampusId(campusId);
        dormitory.setSectionId(sectionId);
        dormitory.setBuildingId(buildingId);
        dormitory.setRoomNumber(roomNumber);
        return dormitory;
    }
}
