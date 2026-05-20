package com.campustrade.common;

public enum ErrorCode {
    SUCCESS(200, "操作成功"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "方法不允许"),
    INTERNAL_ERROR(500, "服务器内部错误"),

    USER_NOT_FOUND(1001, "用户不存在"),
    USER_ALREADY_EXISTS(1002, "用户已存在"),
    PASSWORD_ERROR(1003, "密码错误"),
    VERIFICATION_CODE_ERROR(1004, "验证码错误"),
    USER_NOT_VERIFIED(1005, "用户未认证"),

    PRODUCT_NOT_FOUND(2001, "商品不存在"),
    PRODUCT_ALREADY_SOLD(2002, "商品已售出"),
    PRODUCT_OFF_SHELF(2003, "商品已下架"),
    PRODUCT_AUDITING(2004, "商品审核中"),
    PRODUCT_AUDIT_REJECTED(2005, "商品审核未通过"),

    ORDER_NOT_FOUND(3001, "订单不存在"),
    ORDER_STATUS_ERROR(3002, "订单状态错误"),

    CHAT_ROOM_NOT_FOUND(4001, "聊天室不存在");

    private final Integer code;
    private final String message;

    ErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
