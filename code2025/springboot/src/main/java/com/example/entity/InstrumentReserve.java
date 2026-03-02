package com.example.entity;

public class InstrumentReserve {
    // 仪器预约记录ID（唯一标识，具体根据业务确定）
    private String Id;
    // 用户ID
    private String userId;
    // 仪器ID
    private String instrumentId;
    // 用户名
    private String userName;
    // 仪器名称
    private String instrumentName;
    // 仪器类型
    private String instrumentKinds;
    // 仪器存放地点
    private String instrumentLocation;
    // 预约时间
    private String reserveTime;
    // 处理回复人姓名
    private String replyName;
    // 审核结果（yes/no）
    private String rYoN;
    // 拒绝原因
    private String reason;

    public String getId() {
        return Id;
    }

    public void setId(String Id) {
        this.Id = Id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getInstrumentId() {
        return instrumentId;
    }

    public void setInstrumentId(String instrumentId) {
        this.instrumentId = instrumentId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getInstrumentName() {
        return instrumentName;
    }

    public void setInstrumentName(String instrumentName) {
        this.instrumentName = instrumentName;
    }

    public String getInstrumentKinds() {
        return instrumentKinds;
    }

    public void setInstrumentKinds(String instrumentKinds) {
        this.instrumentKinds = instrumentKinds;
    }

    public String getInstrumentLocation() {
        return instrumentLocation;
    }

    public void setInstrumentLocation(String instrumentLocation) {
        this.instrumentLocation = instrumentLocation;
    }

    public String getReplyName() {
        return replyName;
    }

    public void setReplyName(String replyName) {
        this.replyName = replyName;
    }

    public String getRYoN() {
        return rYoN;
    }

    public void setRYoN(String rYoN) {
        this.rYoN = rYoN;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getReserveTime() {
        return reserveTime;
    }

    public void setReserveTime(String reserveTime) {
        this.reserveTime = reserveTime;
    }
}