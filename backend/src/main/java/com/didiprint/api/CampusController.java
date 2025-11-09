package com.didiprint.api;

import com.didiprint.common.R;
import com.didiprint.dto.CampusRequest;
import com.didiprint.entity.Campus;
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
@RequestMapping("/api/v1/dormitories/campuses")
@Tag(name = "Campus Management", description = "Manage campuses in the dormitory hierarchy")
public class CampusController {

    @Autowired
    private DormitoryStructureService structureService;

    @Operation(summary = "List campuses")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Campuses returned successfully")
    })
    @GetMapping
    public R list(@RequestParam(name = "includeLocked", defaultValue = "true") boolean includeLocked) {
        List<Campus> campuses = structureService.listCampuses(includeLocked);
        return R.ok(campuses);
    }

    @Operation(summary = "Create campus")
    @PostMapping
    public R create(@Valid @RequestBody CampusRequest request) {
        Campus campus = structureService.createCampus(request.toEntity());
        return R.ok(campus);
    }

    @Operation(summary = "Update campus")
    @PutMapping("/{id}")
    public R update(
            @Parameter(name = "id", description = "Campus ID", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody CampusRequest request) {
        Campus campus = structureService.updateCampus(id, request.toEntity());
        return campus == null ? R.error("not found") : R.ok(campus);
    }

    @Operation(summary = "Delete campus")
    @DeleteMapping("/{id}")
    public R delete(
            @Parameter(name = "id", description = "Campus ID", example = "1")
            @PathVariable Long id) {
        boolean ok = structureService.deleteCampus(id);
        return ok ? R.ok("deleted") : R.error("delete failed");
    }
}
