package com.didiprint.dto.owner;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "店主注册提交后的状态反馈")
public class OwnerRegistrationResponse {

    @Schema(description = "注册申请 ID", example = "5001")
    private Long id;

    @Schema(description = "当前审核状态：PENDING / APPROVED / REJECTED", example = "PENDING")
    private String status;

    @Schema(description = "提示信息", example = "资料已提交，请等待管理员审核")
    private String message;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
