package com.didiprint.api;

import com.didiprint.common.R;
import com.didiprint.dto.UserLoginRequest;
import com.didiprint.dto.UserLoginResponse;
import com.didiprint.dto.UserRegistrationRequest;
import com.didiprint.entity.Dormitory;
import com.didiprint.entity.User;
import com.didiprint.model.DormitorySelection;
import com.didiprint.service.DormitoryService;
import com.didiprint.service.UserService;
import com.didiprint.service.session.UserSessionManager;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;
import org.springframework.http.HttpHeaders;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/user-auth")
@Tag(name = "User Authentication", description = "终端用户注册、登录、个人信息接口")
public class UserAuthController {

    private final UserService userService;
    private final DormitoryService dormitoryService;
    private final UserSessionManager sessionManager;

    public UserAuthController(UserService userService,
                              DormitoryService dormitoryService,
                              UserSessionManager sessionManager) {
        this.userService = userService;
        this.dormitoryService = dormitoryService;
        this.sessionManager = sessionManager;
    }

    @Operation(summary = "用户注册", description = "手机号不重复即可注册成功，并返回登录会话")
    @PostMapping("/register")
    public R register(@Valid @RequestBody UserRegistrationRequest request) {
        String phone = normalizePhone(request.getPhone());
        if (phone == null) {
            return R.error("手机号格式不正确");
        }
        if (userService.findByPhone(phone) != null) {
            return R.error("该手机号已注册，请直接登录");
        }
        User user = new User();
        user.setPhone(phone);
        user.setNickname(normalizeNickname(request.getNickname()));
        applyDormitorySelection(user, Optional.ofNullable(request.getDormitory()));
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user = userService.create(user);
        String token = sessionManager.createSession(user.getId());
        return R.ok(buildResponse(user, token));
    }

    @Operation(summary = "用户登录", description = "手机号登录，成功后返回会话令牌")
    @PostMapping("/login")
    public R login(@Valid @RequestBody UserLoginRequest request) {
        String phone = normalizePhone(request.getPhone());
        if (phone == null) {
            return R.error("手机号格式不正确");
        }
        User user = userService.findByPhone(phone);
        if (user == null) {
            return R.error("未找到对应账号，请先注册");
        }
        String token = sessionManager.createSession(user.getId());
        return R.ok(buildResponse(user, token));
    }

    @Operation(summary = "获取当前用户信息", description = "根据登录令牌返回用户资料")
    @GetMapping("/me")
    public R profile(HttpServletRequest request) {
        Long userId = resolveUserId(request);
        if (userId == null) {
            return R.error("unauthorized");
        }
        User user = userService.findById(userId);
        if (user == null) {
            return R.error("unauthorized");
        }
        return R.ok(buildResponse(user, null));
    }

    @Operation(summary = "退出登录", description = "注销当前会话")
    @PostMapping("/logout")
    public R logout(HttpServletRequest request) {
        String token = resolveToken(request);
        if (StringUtils.hasText(token)) {
            sessionManager.invalidate(token);
        }
        return R.ok("logged out");
    }

    private Long resolveUserId(HttpServletRequest request) {
        Object attr = request.getAttribute("userId");
        if (attr instanceof Number number) {
            return number.longValue();
        }
        return null;
    }

    private void applyDormitorySelection(User user, Optional<DormitorySelection> selectionOpt) {
        DormitorySelection selection = selectionOpt
                .map(DormitorySelection::normalized)
                .orElse(null);
        if (selection == null) {
            user.setDormitoryId(null);
            user.setDormitoryRoom(null);
            return;
        }
        Dormitory dormitory = dormitoryService.findOrCreate(
                selection.getArea(),
                selection.getSection(),
                selection.getBuilding(),
                selection.getRoomNumber());
        if (dormitory != null) {
            user.setDormitoryId(dormitory.getId());
            user.setDormitoryRoom(dormitory.getRoomNumber());
        } else {
            user.setDormitoryId(null);
            user.setDormitoryRoom(selection.getRoomNumber());
        }
    }

    private UserLoginResponse buildResponse(User user, String token) {
        UserLoginResponse response = new UserLoginResponse();
        response.setToken(token);
        response.setId(user.getId());
        response.setNickname(user.getNickname());
        response.setPhone(user.getPhone());
        response.setDormitoryId(user.getDormitoryId());
        response.setDormitoryRoom(user.getDormitoryRoom());
        if (user.getDormitoryId() != null) {
            Dormitory dormitory = dormitoryService.findById(user.getDormitoryId());
            if (dormitory != null) {
                response.setDormitory(new DormitorySelection(
                        dormitory.getArea(),
                        dormitory.getSection(),
                        dormitory.getBuilding(),
                        dormitory.getRoomNumber()));
            }
        }
        return response;
    }

    private String normalizePhone(String phone) {
        if (!StringUtils.hasText(phone)) {
            return null;
        }
        String trimmed = phone.trim();
        if (trimmed.matches("^1[3-9]\\d{9}$")) {
            return trimmed;
        }
        return null;
    }

    private String normalizeNickname(String nickname) {
        if (!StringUtils.hasText(nickname)) {
            return null;
        }
        return nickname.trim();
    }

    private String resolveToken(HttpServletRequest request) {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (!StringUtils.hasText(header)) {
            return null;
        }
        String value = header.trim();
        if (value.toLowerCase(Locale.ROOT).startsWith("bearer ")) {
            return value.substring(7);
        }
        return value;
    }
}
