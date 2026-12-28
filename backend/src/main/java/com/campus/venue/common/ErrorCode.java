package com.campus.venue.common;

import lombok.Getter;

/**
 * 业务错误码。业务码与 HTTP 状态码分离：业务码用于前端细分处理，HTTP 状态码用于语义表达。
 */
@Getter
public enum ErrorCode {

    SUCCESS(200, 200, "成功"),

    BAD_REQUEST(40001, 400, "参数校验失败"),
    USERNAME_EXISTS(40001, 400, "用户名已存在"),
    EMAIL_EXISTS(40001, 400, "邮箱已被注册"),
    ROLE_CODE_EXISTS(40001, 400, "角色编码已存在"),
    ADMIN_PROTECTED(40005, 400, "内置超级管理员账号或角色受保护，不能禁用或降权"),

    LOGIN_FAILED(40101, 401, "用户名或密码错误"),
    ACCOUNT_DISABLED(40102, 401, "账号已被禁用"),
    UNAUTHORIZED(40101, 401, "未认证或登录状态已失效"),

    FORBIDDEN(40301, 403, "无访问权限"),

    NOT_FOUND(40401, 404, "资源不存在"),
    METHOD_NOT_ALLOWED(40501, 405, "请求方法不支持"),

    ILLEGAL_STATUS_TRANSITION(40901, 409, "非法状态流转"),
    TIME_CONFLICT(40902, 409, "所选时段已有有效预约"),
    CATEGORY_IN_USE(40903, 409, "该分类下存在场地，无法删除"),
    VENUE_IN_USE(40904, 409, "该场地存在预约记录，无法删除"),
    CANCEL_NOT_ALLOWED(40905, 409, "活动已开始，不能取消预约"),

    INTERNAL_ERROR(50001, 500, "服务器内部错误");

    private final int code;
    private final int httpStatus;
    private final String message;

    ErrorCode(int code, int httpStatus, String message) {
        this.code = code;
        this.httpStatus = httpStatus;
        this.message = message;
    }
}
