package com.demo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * LoginService 单元测试（V1.0）：覆盖 AC-1 ~ AC-4。
 */
class LoginServiceTest {

    private LoginService service;

    @BeforeEach
    void setUp() {
        service = new LoginService();
    }

    @Test
    @DisplayName("AC-1 输入正确的用户名和密码 → 返回非空 Token 字符串")
    void testValidLogin() {
        String token = service.login("zhangsan", "123456");
        assertNotNull(token);
        assertTrue(token.startsWith("TOKEN-"));
    }

    @Test
    @DisplayName("AC-2 正确用户名 + 错误密码 → 返回 null")
    void testWrongPassword() {
        assertNull(service.login("zhangsan", "wrongpass"));
    }

    @Test
    @DisplayName("AC-3 用户名或密码为空（null 或 \"\"） → 返回 null")
    void testEmptyInputs() {
        assertNull(service.login("", "123456"));
        assertNull(service.login(null, null));
        assertNull(service.login("zhangsan", ""));
        assertNull(service.login(null, "123456"));
    }

    @Test
    @DisplayName("AC-4 用户名不存在 → 返回 null")
    void testUserNotFound() {
        assertNull(service.login("unknown_user", "123456"));
    }
    @Test
    @DisplayName("AC-2 回归（USERLOGIN-4）：多种错误密码均不得返回 Token")
    void testWrongPasswordVariants() {
        assertNull(service.login("zhangsan", "1234567"));
        assertNull(service.login("zhangsan", "12345"));
    }
}