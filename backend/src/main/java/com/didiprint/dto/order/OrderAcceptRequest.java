package com.didiprint.dto.order;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Payload used when accepting an order")
public class OrderAcceptRequest {

    @Schema(description = "Optional note recorded when the order is accepted", example = "Confirmed file integrity")
    private String note;

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
