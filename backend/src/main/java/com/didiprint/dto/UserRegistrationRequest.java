package com.didiprint.dto;

import com.didiprint.model.DormitorySelection;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "用户注册请求体")
public class UserRegistrationRequest {

    @Schema(description = "用户昵称", example = "小张")
    @Size(max = 50, message = "昵称长度不能超过 50 个字符")
    private String nickname;

    @Schema(description = "注册手机号", example = "13800138000")
    @NotBlank(message = "请填写手机号")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Schema(description = "宿舍定位信息（可选）")
    @Valid
    private DormitorySelection dormitory;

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

    public DormitorySelection getDormitory() {
        return dormitory;
    }

    public void setDormitory(DormitorySelection dormitory) {
        this.dormitory = dormitory;
    }
}
