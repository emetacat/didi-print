package com.didiprint.api;

import com.didiprint.common.R;
import com.didiprint.entity.User;
import com.didiprint.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "User Management", description = "Operations related to users")
public class UserController {

    @Autowired
    private UserService userService;

    @Operation(summary = "Create user", description = "Create a new user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User created"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    @PostMapping("/create")
    public R create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "User info", required = true)
            @RequestBody User user) {
        User u = userService.create(user);
        return R.ok(u);
    }

    @Operation(summary = "Get user by ID", description = "Retrieve a user by its identifier")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping("/{id}")
    public R get(
            @Parameter(name = "id", description = "User ID", example = "1")
            @PathVariable Long id) {
        User u = userService.findById(id);
        if (u == null) return R.error("not found");
        return R.ok(u);
    }
}
