package com.didiprint.dto;

import java.util.List;

public record DormitoryHierarchyNode(
        Long campusId,
        String campusName,
        boolean locked,
        long roomCount,
        List<SectionNode> sections
) {
    public record SectionNode(
            Long sectionId,
            String sectionName,
            boolean locked,
            long roomCount,
            List<BuildingNode> buildings
    ) {
    }

    public record BuildingNode(
            Long buildingId,
            String buildingName,
            boolean locked,
            long roomCount,
            List<RoomNode> rooms
    ) {
    }

    public record RoomNode(
            Long roomId,
            String roomNumber,
            Long buildingId
    ) {
    }
}
