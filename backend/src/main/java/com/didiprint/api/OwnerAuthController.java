package com.didiprint.api;

import com.didiprint.common.R;
import com.didiprint.dto.owner.OwnerLoginRequest;
import com.didiprint.dto.owner.OwnerLoginResponse;
import com.didiprint.dto.owner.OwnerProfileUpdateRequest;
import com.didiprint.dto.owner.OwnerRegistrationRequest;
import com.didiprint.dto.owner.OwnerRegistrationResponse;
import com.didiprint.entity.Owner;
import com.didiprint.service.OwnerService;
import com.didiprint.service.password.OwnerPasswordService;
import com.didiprint.service.session.OwnerSessionManager;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.Locale;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/owner-auth")
@Tag(name = "Owner Self-service Auth", description = "打印店主注册、登录及资料维护接口（去宿舍化）")
public class OwnerAuthController {

    @Autowired
    private OwnerService ownerService;

    @Autowired
    private OwnerSessionManager sessionManager;

    @Autowired
    private OwnerPasswordService passwordService;

    @Operation(summary = "店主注册")
    @PostMapping("/register")
    public R register(@Valid @RequestBody OwnerRegistrationRequest request) {
        if (ownerService.findByPhone(request.getPhone()) != null) {
            return R.error("该手机号已注册，请直接登录或联系管理员");
        }
        Owner owner = buildOwnerFromRegistration(request);
        owner = ownerService.create(owner);
        OwnerRegistrationResponse response = new OwnerRegistrationResponse();
        response.setId(owner.getId());
        response.setStatus(owner.getStatus());
        response.setMessage("资料已提交，待管理员审核");
        return R.ok(response);
    }

    @Operation(summary = "店主登录")
    @PostMapping("/login")
    public R login(@Valid @RequestBody OwnerLoginRequest request) {
        Owner owner = ownerService.findByPhone(request.getPhone());
        if (owner == null) {
            return R.error("未找到对应账号，请先注册");
        }
        if (!passwordService.matches(request.getPassword(), owner.getPassword())) {
            return R.error("手机号或密码不正确");
        }
        if (!isApproved(owner)) {
            return R.error(resolveStatusMessage(owner.getStatus()));
        }
        String token = sessionManager.createSession(owner.getId());
        return R.ok(buildLoginResponse(owner, token));
    }

    @Operation(summary = "获取店主资料")
    @GetMapping("/me")
    public R profile(HttpServletRequest request) {
        Owner owner = requireCurrentOwner(request);
        if (owner == null) {
            return R.error("unauthorized");
        }
        return R.ok(owner);
    }

    @Operation(summary = "更新店主资料")
    @PutMapping("/me")
    public R updateProfile(HttpServletRequest request,
                           @Valid @RequestBody OwnerProfileUpdateRequest payload) {
        Owner owner = requireCurrentOwner(request);
        if (owner == null) {
            return R.error("unauthorized");
        }
        owner.setName(payload.getName());
        owner.setContact(payload.getContact().toUpperCase(Locale.ROOT));
        owner.setContactValue(payload.getContactValue());
        owner.setAddressLine(payload.getAddressLine());
        owner.setServiceRadiusKm(normalized(payload.getServiceRadiusKm()));
        owner.setSupportDelivery(payload.getSupportDelivery());
        owner.setDeliveryFee(normalized(payload.getDeliveryFee()));
        owner.setDeliveryThreshold(normalized(payload.getDeliveryThreshold()));
        Owner updated = ownerService.update(owner.getId(), owner);
        return R.ok(updated);
    }

    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public R logout(HttpServletRequest request) {
        String token = resolveToken(request);
        sessionManager.invalidate(token);
        return R.ok("logged out");
    }

    private Owner requireCurrentOwner(HttpServletRequest request) {
        String token = resolveToken(request);
        if (token == null) {
            return null;
        }
        Optional<Long> ownerId = sessionManager.resolveOwnerId(token);
        if (ownerId.isEmpty()) {
            return null;
        }
        return ownerService.findById(ownerId.get());
    }

    private String resolveToken(HttpServletRequest request) {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || header.isBlank()) {
            return null;
        }
        if (header.toLowerCase(Locale.ROOT).startsWith("bearer ")) {
            return header.substring(7);
        }
        return header;
    }

    private Owner buildOwnerFromRegistration(OwnerRegistrationRequest request) {
        Owner owner = new Owner();
        owner.setName(request.getName());
        owner.setPhone(request.getPhone());
        owner.setPassword(passwordService.encodeIfNeeded(request.getPassword()));
        owner.setContact(request.getContact().toUpperCase(Locale.ROOT));
        owner.setContactValue(request.getContactValue());
        owner.setAddressLine(request.getAddressLine());
        owner.setServiceRadiusKm(normalized(request.getServiceRadiusKm()));
        owner.setSupportDelivery(request.getSupportDelivery());
        owner.setDeliveryFee(normalized(request.getDeliveryFee()));
        owner.setDeliveryThreshold(normalized(request.getDeliveryThreshold()));
        owner.setStatus("PENDING");
        return owner;
    }

    private OwnerLoginResponse buildLoginResponse(Owner owner, String token) {
        OwnerLoginResponse response = new OwnerLoginResponse();
        response.setToken(token);
        response.setId(owner.getId());
        response.setName(owner.getName());
        response.setPhone(owner.getPhone());
        response.setContact(owner.getContact());
        response.setContactValue(owner.getContactValue());
        response.setAddressLine(owner.getAddressLine());
        response.setServiceRadiusKm(owner.getServiceRadiusKm());
        response.setSupportDelivery(owner.getSupportDelivery());
        response.setDeliveryFee(owner.getDeliveryFee());
        response.setDeliveryThreshold(owner.getDeliveryThreshold());
        response.setRating(owner.getRating());
        response.setStatus(owner.getStatus());
        return response;
    }

    private BigDecimal normalized(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private boolean isApproved(Owner owner) {
        return owner != null && owner.getStatus() != null
                && "APPROVED".equalsIgnoreCase(owner.getStatus());
    }

    private String resolveStatusMessage(String status) {
        if (status == null) {
            return "账号状态异常，请联系管理员";
        }
        return switch (status.trim().toUpperCase(Locale.ROOT)) {
            case "PENDING" -> "资料审核中，请等待管理员确认后再登录";
            case "REJECTED" -> "审核未通过，请修改资料或联系管理员";
            default -> "账号状态异常，请联系管理员";
        };
    }
}
