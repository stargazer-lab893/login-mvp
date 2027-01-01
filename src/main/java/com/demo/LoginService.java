package com.demo;

/**
 * 用户登录验证（V1.0）。
 *
 * <p>对应 AC-1 ~ AC-4：账号密码校验，成功返回 Token，失败返回 null。</p>
 */
public class LoginService {

    private static final String VALID_USER = "zhangsan";
    private static final String VALID_PASS = "123456";

    /**
     * 登录校验。
     *
     * @param username 用户名
     * @param password 密码
     * @return 成功返回 "TOKEN-" 开头的凭证；失败返回 null
     */
    public String login(String username, String password) {
        if (username == null || username.isEmpty()
                || password == null || password.isEmpty()) {
            return null; // AC-3
        }
        if (VALID_USER.equals(username) && VALID_PASS.equals(password)) {
            return "TOKEN-" + System.currentTimeMillis(); // AC-1
        }
        return null; // AC-2 / AC-4
    }
}
