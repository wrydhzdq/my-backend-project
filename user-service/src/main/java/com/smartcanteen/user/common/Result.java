package com.smartcanteen.user.common;

import lombok.Data;

@Data
public class Result<T> {
    //状态码 200 成功    其他 失败
    private Integer code;

    //提示信息
    private String message;

    //数据
    private T data;

    //时间
    private Long timestamp;

    private Result(){
        this.timestamp = System.currentTimeMillis();
    }

    //成功返回(无数据)
    public static <T> Result<T> success(){
        Result<T> result = new Result<T>();
        result.setCode(200);
        result.setMessage("success");
        return result;
    }

    //成功返回(有数据)
    public static <T> Result<T> success(T data){
        Result<T> result = new Result<T>();
        result.setCode(200);
        result.setMessage("success");
        result.setData(data);
        return result;
    }

    //成功返回(有数据,有消息)
    public static <T> Result<T> success(T data, String message){
        Result<T> result = new Result<T>();
        result.setCode(200);
        result.setData(data);
        result.setMessage(message);
        return result;
    }

    //返回失败
    public static <T> Result<T> error(Integer code, String message) {
        Result<T> result = new Result<T>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }

    /**
     * 失败返回（默认400）
     */
    public static <T> Result<T> error(String message) {
        Result<T> resrlt = new Result<T>();
        resrlt.setCode(400);
        resrlt.setMessage(message);
        return resrlt;
    }
}
