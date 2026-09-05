package com.campus.common;

import lombok.Data;

/**
 * 统一响应结果封装。
 */
@Data
public class Result<T> {

    /** 200 成功，其余为失败 */
    private Integer code;

    /** 提示信息 */
    private String msg;

    /** 响应数据 */
    private T data;

    public static <T> Result<T> ok() {
        return ok(null);
    }

    public static <T> Result<T> ok(T data) {
        Result<T> r = new Result<>();
        r.setCode(200);
        r.setMsg("操作成功");
        r.setData(data);
        return r;
    }

    public static <T> Result<T> fail(String msg) {
        return fail(500, msg);
    }

    /** 无返回数据的成功响应，可携带提示信息 */
    public static Result<Void> okMsg(String msg) {
        Result<Void> r = new Result<>();
        r.setCode(200);
        r.setMsg(msg);
        return r;
    }

    public static <T> Result<T> fail(Integer code, String msg) {
        Result<T> r = new Result<>();
        r.setCode(code);
        r.setMsg(msg);
        return r;
    }
}
