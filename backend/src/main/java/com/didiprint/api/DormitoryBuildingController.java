package com.didiprint.api;

import com.didiprint.common.R;
import com.didiprint.dto.DormitoryBuildingRequest;
import com.didiprint.entity.DormitoryBuilding;
import com.didiprint.service.DormitoryStructureService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dormitories/buildings")
@Tag(name = "Dormitory Buildings", description = "Manage dormitory buildings under sections")
public class DormitoryBuildingController {

    @Autowired
    private DormitoryStructureService structureService;

    @Operation(summary = "List buildings by section")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Buildings returned successfully")
    })
    @GetMapping
    public R list(
            @RequestParam Long sectionId,
            @RequestParam(name = "includeLocked", defaultValue = "true") boolean includeLocked) {
        List<DormitoryBuilding> buildings = structureService.listBuildingsBySection(sectionId, includeLocked);
        return R.ok(buildings);
    }

    @Operation(summary = "Create building")
    @PostMapping
    public R create(@Valid @RequestBody DormitoryBuildingRequest request) {
        DormitoryBuilding building = structureService.createBuilding(request.toEntity());
        return R.ok(building);
    }

    @Operation(summary = "Update building")
    @PutMapping("/{id}")
    public R update(
            @Parameter(name = "id", description = "Building ID", example = "5")
            @PathVariable Long id,
            @Valid @RequestBody DormitoryBuildingRequest request) {
        DormitoryBuilding building = structureService.updateBuilding(id, request.toEntity());
        return building == null ? R.error("not found") : R.ok(building);
    }

    @Operation(summary = "Delete building")
    @DeleteMapping("/{id}")
    public R delete(
            @Parameter(name = "id", description = "Building ID", example = "5")
            @PathVariable Long id) {
        boolean ok = structureService.deleteBuilding(id);
        return ok ? R.ok("deleted") : R.error("delete failed");
    }
}
