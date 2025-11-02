package com.htkg.htkgbackend.pojo.res;


import lombok.Data;

import java.io.Serializable;
public class InfoResult implements Serializable {
    private static final long serialVersionUID = 1L;
    private int status;
    private String reason;

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
