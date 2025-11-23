package com.didiprint.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "用户注册请求，采用自由地址输入")
public class UserRegistrationRequest {

    @Schema(description = "用户昵称", example = "小滴")
    @Size(max = 50, message = "昵称长度不能超过 50 个字符")
    private String nickname;

    @Schema(description = "登录手机号", example = "13800138000")
    @NotBlank(message = "请填写手机号")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入合法的 11 位手机号")
    private String phone;

    @Schema(description = "地址/自定义收货信息", example = "上海市松江区文汇路800号5栋502")
    @NotBlank(message = "请填写联系地址")
    private String addressLine;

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
