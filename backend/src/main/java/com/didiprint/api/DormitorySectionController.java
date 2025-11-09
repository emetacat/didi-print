package com.didiprint.api;

import com.didiprint.common.R;
import com.didiprint.dto.DormitorySectionRequest;
import com.didiprint.entity.DormitorySection;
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
@RequestMapping("/api/v1/dormitories/sections")
@Tag(name = "Dormitory Sections", description = "Manage dormitory sections inside campuses")
public class DormitorySectionController {

    @Autowired
    private DormitoryStructureService structureService;

    @Operation(summary = "List sections by campus")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Sections returned successfully")
    })
    @GetMapping
    public R list(
            @RequestParam Long campusId,
            @RequestParam(name = "includeLocked", defaultValue = "true") boolean includeLocked) {
        List<DormitorySection> sections = structureService.listSectionsByCampus(campusId, includeLocked);
        return R.ok(sections);
    }

    @Operation(summary = "Create section")
    @PostMapping
    public R create(@Valid @RequestBody DormitorySectionRequest request) {
        DormitorySection section = structureService.createSection(request.toEntity());
        return R.ok(section);
    }

    @Operation(summary = "Update section")
    @PutMapping("/{id}")
    public R update(
            @Parameter(name = "id", description = "Section ID", example = "3")
            @PathVariable Long id,
            @Valid @RequestBody DormitorySectionRequest request) {
        DormitorySection section = structureService.updateSection(id, request.toEntity());
        return section == null ? R.error("not found") : R.ok(section);
    }

    @Operation(summary = "Delete section")
    @DeleteMapping("/{id}")
    public R delete(
            @Parameter(name = "id", description = "Section ID", example = "3")
            @PathVariable Long id) {
        boolean ok = structureService.deleteSection(id);
        return ok ? R.ok("deleted") : R.error("delete failed");
    }
}
