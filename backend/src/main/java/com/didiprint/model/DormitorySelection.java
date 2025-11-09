package com.didiprint.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.util.Objects;

@Schema(description = "Dormitory selection composed of campus area, section, building, and three-digit room number")
public class DormitorySelection implements Serializable {

    @NotBlank(message = "Area is required")
    @Size(max = 50, message = "Area must not exceed 50 characters")
    @Schema(description = "Campus area (e.g. 南通校区)", example = "南通校区")
    private String area;

    @NotBlank(message = "Section is required")
    @Size(max = 50, message = "Section must not exceed 50 characters")
    @Schema(description = "Dormitory section or zone", example = "男生公寓")
    private String section;

    @Size(max = 50, message = "Building must not exceed 50 characters")
    @Schema(description = "Building identifier; optional for single-building sections", example = "4号楼")
    private String building;

    @NotBlank(message = "Room number is required")
    @Pattern(regexp = "^[1-9][0-9]{2}$", message = "Room number must be a three-digit value not starting with 0")
    @Schema(description = "Three-digit dormitory room number without leading zero", example = "944")
    private String roomNumber;

    public DormitorySelection() {
    }

    public DormitorySelection(String area, String section, String building, String roomNumber) {
        this.area = area;
        this.section = section;
        this.building = building;
        this.roomNumber = roomNumber;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getSection() {
        return section;
    }

    public void setSection(String section) {
        this.section = section;
    }

    public String getBuilding() {
        return building;
    }

    public void setBuilding(String building) {
        this.building = building;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public DormitorySelection normalized() {
        return new DormitorySelection(
                trimToNull(area),
                trimToNull(section),
                trimToNull(building),
                trimToNull(roomNumber)
        );
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DormitorySelection that = (DormitorySelection) o;
        return Objects.equals(area, that.area)
                && Objects.equals(section, that.section)
                && Objects.equals(building, that.building)
                && Objects.equals(roomNumber, that.roomNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(area, section, building, roomNumber);
    }

    @Override
    public String toString() {
        return "DormitorySelection{" +
                "area='" + area + '\'' +
                ", section='" + section + '\'' +
                ", building='" + building + '\'' +
                ", roomNumber='" + roomNumber + '\'' +
                '}';
    }
}
