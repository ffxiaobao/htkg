package com.htkg.htkgbackend.pojo.res;

import lombok.Data;

@Data
public class Res<T> {
    private int code;    // 状态码，200 表示成功
    private String msg;  // 消息，成功或失败的原因
    private T data;      // 数据，泛型类型，支持不同结构

    // 构造方法：成功
    public static <T> Res<T> success(T data) {
        Res<T> result = new Res<>();
        result.setCode(200);
        result.setMsg("Success");
        result.setData(data);
        return result;
    }

    // 构造方法：失败
    public static <T> Res<T> error(int code, String msg) {
        Res<T> result = new Res<>();
        result.setCode(code);
        result.setMsg(msg);
        return result;
    }
}
