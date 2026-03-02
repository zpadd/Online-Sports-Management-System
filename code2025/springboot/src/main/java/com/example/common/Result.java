package com.example.common;

import com.example.entity.Schema;

import java.util.List;

public class Result {
    //包装类：作用是统一后端返回的数据类型
    private String code;    //请求代码
    private Object data;    //请求数据
    private String msg;     //携带信息
    private List<Schema> comments;
    private long total;

    public static Result success(Object data) {
        Result result = new Result();
        result.setCode("200");
        result.setData(data);
        result.setMsg("请求成功");
        return result;
    }

    public static Result success() {
        Result result = new Result();
        result.setCode("200");
        result.setMsg("请求成功");
        return result;
    }

    // 新增的 success 方法，用于同时传入评论列表和总数
    public static Result success(List<Schema> comments, long total) {
        Result result = new Result();
        result.setCode("200");
        result.setComments(comments);
        result.setTotal(total);
        result.setMsg("请求成功");
        return result;
    }

    public static Result error(String msg) {
        Result result = new Result();
        result.setCode("500");
        result.setMsg(msg);
        return result;
    }

    public static Result error(String code, String msg) {
        Result result = new Result();
        result.setCode(code);
        result.setMsg(msg);
        return result;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public List<Schema> getComments() {
        return comments;
    }

    public void setComments(List<Schema> comments) {
        this.comments = comments;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }
}