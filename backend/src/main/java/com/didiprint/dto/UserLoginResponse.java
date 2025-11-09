package com.didiprint.dto;

import com.didiprint.model.DormitorySelection;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "用户登录响应数据")
public class UserLoginResponse {

    @Schema(description = "会话令牌", example = "4f9ad4fa-35df-4f34-95df-1f68c4c29f1d")
    private String token;

    @Schema(description = "用户 ID", example = "1001")
    private Long id;

    @Schema(description = "用户昵称", example = "小张")
    private String nickname;

    @Schema(description = "注册手机号", example = "13800138000")
    private String phone;

    @Schema(description = "宿舍 ID", example = "12")
    private Long dormitoryId;

    @Schema(description = "宿舍房号", example = "305")
    private String dormitoryRoom;

    @Schema(description = "结构化宿舍信息")
    private DormitorySelection dormitory;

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

    public Long getDormitoryId() {
        return dormitoryId;
    }

    public void setDormitoryId(Long dormitoryId) {
        this.dormitoryId = dormitoryId;
    }

    public String getDormitoryRoom() {
        return dormitoryRoom;
    }

    public void setDormitoryRoom(String dormitoryRoom) {
        this.dormitoryRoom = dormitoryRoom;
    }

    public DormitorySelection getDormitory() {
        return dormitory;
    }

    public void setDormitory(DormitorySelection dormitory) {
        this.dormitory = dormitory;
    }
}
