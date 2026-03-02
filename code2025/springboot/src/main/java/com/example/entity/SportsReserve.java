package com.example.entity;

public class SportsReserve {
    // 目标ID（可能是比赛成绩相关的唯一标识，具体根据业务确定）
    private String goalsId;
    // 用户ID
    private String userId;
    // 比赛ID
    private String sportsId;
    // 用户名
    private String userName;
    // 比赛名称
    private String sportsName;
    // 比赛类型
    private String sportsKinds;
    // 比赛地点
    private String sportsLocation;
    //预约时间
    private String reserveTime;
    // 裁判姓名
    private String refereeName;
    // 审核结果（YesS/YesN/No）
    private String rYoN;
    // 拒绝原因
    private String reason;

    public String getGoalsId() {
        return goalsId;
    }

    public void setGoalsId(String goalsId) {
        this.goalsId = goalsId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getSportsId() {
        return sportsId;
    }

    public void setSportsId(String sportsId) {
        this.sportsId = sportsId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getSportsName() {
        return sportsName;
    }

    public void setSportsName(String sportsName) {
        this.sportsName = sportsName;
    }

    public String getSportsKinds() {
        return sportsKinds;
    }

    public void setSportsKinds(String sportsKinds) {
        this.sportsKinds = sportsKinds;
    }

    public String getSportsLocation() {
        return sportsLocation;
    }

    public void setSportsLocation(String sportsLocation) {
        this.sportsLocation = sportsLocation;
    }

    public String getRefereeName() {
        return refereeName;
    }

    public void setRefereeName(String refereeName) {
        this.refereeName = refereeName;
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