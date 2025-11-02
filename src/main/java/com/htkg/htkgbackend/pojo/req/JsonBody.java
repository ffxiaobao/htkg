package com.htkg.htkgbackend.pojo.req;

public class JsonBody {
    private String ext;
    private MsgBody msgBody;

    // Getters and Setters
    public String getExt() {
        return ext;
    }

    public void setExt(String ext) {
        this.ext = ext;
    }

    public MsgBody getMsgBody() {
        return msgBody;
    }

    public void setMsgBody(MsgBody msgBody) {
        this.msgBody = msgBody;
    }
}