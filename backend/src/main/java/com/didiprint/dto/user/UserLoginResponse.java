package com.didiprint.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "用户登录/注册响应")
public class UserLoginResponse {

    @Schema(description = "JWT Token，用于 Authorization Bearer 头")
    private String token;

    @Schema(description = "用户 ID", example = "1001")
    private Long id;

    @Schema(description = "用户昵称", example = "Alice")
    private String nickname;

    @Schema(description = "手机号", example = "13800138000")
    private String phone;

    @Schema(description = "联系地址", example = "上海市松江区文汇路800号5栋502")
    private String addressLine;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddressLine() {
        return addressLine;
    }

    public void setAddressLine(String addressLine) {
        this.addressLine = addressLine;
    }
}
