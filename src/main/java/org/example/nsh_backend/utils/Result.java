package org.example.nsh_backend.utils;

/**
 * @author notfl
 * @date 2026/7/21 16:58
 */

import lombok.Data;

@Data
public class Result<T> {
    private Integer code;    // 状态码，200 成功，401 失败
    private String message;  // 提示信息
    private T data;          // 实际返回的数据

    // 静态方法：成功时调用，直接传数据
    public static <T> Result<T> success(T data){
        Result<T> r =new Result<>();
        r.setCode(200);
        r.setMessage("成功");
        r.setData(data);
        return r;
    }
    // 静态方法：失败时调用，传错误码和错误信息
    public static <T> Result<T> error(Integer code, String message) {
        Result<T> r = new Result<>();
        r.setCode(code);
        r.setMessage(message);
        return r;
    }
}
