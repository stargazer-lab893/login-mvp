package com.demo;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * LoginService 单元测试：V1.0 覆盖 AC-1 ~ AC-4，V1.1 覆盖 AC-5 ~ AC-7。
 */
class LoginServiceTest {

    private static final long LOCK_MILLIS = 5 * 60 * 1000L;

    private AtomicLong now;
    private LoginService service;

    @BeforeEach
    void setUp() {
        LoginService.resetState();
        now = new AtomicLong(1_700_000_000_000L);
        service = new LoginService(now::get);
    }

    @AfterEach
    void tearDown() {
        LoginService.resetState();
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
    @DisplayName("AC-5 同一账号连续 3 次密码错误 → 锁定，锁定期内正确密码也返回 null")
    void testLockAfterThreeFailures() {
        for (int i = 0; i < 3; i++) {
            assertNull(service.login("zhangsan", "wrong"));
        }
        assertTrue(service.isLocked("zhangsan"));
        assertEquals(3, service.getFailCount("zhangsan"));
        assertNull(service.login("zhangsan", "123456"));
    }

    @Test
    @DisplayName("AC-6 锁定 5 分钟到期后自动解锁，输入正确密码可正常返回 Token")
    void testUnlockAfterFiveMinutes() {
        for (int i = 0; i < 3; i++) {
            assertNull(service.login("zhangsan", "wrong"));
        }
        assertTrue(service.isLocked("zhangsan"));

        now.addAndGet(LOCK_MILLIS - 1);
        assertTrue(service.isLocked("zhangsan"), "到期前 1 毫秒仍锁定");

        now.addAndGet(1);
        assertFalse(service.isLocked("zhangsan"));
        assertNotNull(service.login("zhangsan", "123456"));
    }

    @Test
    @DisplayName("AC-7 登录成功后清空失败计数")
    void testFailCountResetAfterSuccess() {
        assertNull(service.login("zhangsan", "wrong"));
        assertNull(service.login("zhangsan", "wrong"));
        assertEquals(2, service.getFailCount("zhangsan"));

        assertNotNull(service.login("zhangsan", "123456"));
        assertEquals(0, service.getFailCount("zhangsan"));
    }

    @Test
    @DisplayName("补充 TC-009 剩余锁定时长：未锁定为 0，锁定后按剩余时间递减，到期后为 0")
    void testRemainingLockMillis() {
        assertEquals(0L, service.getRemainingLockMillis("zhangsan"));

        for (int i = 0; i < 3; i++) {
            assertNull(service.login("zhangsan", "wrong"));
        }
        assertEquals(LOCK_MILLIS, service.getRemainingLockMillis("zhangsan"));

        now.addAndGet(60_000L);
        assertEquals(LOCK_MILLIS - 60_000L, service.getRemainingLockMillis("zhangsan"));

        now.addAndGet(LOCK_MILLIS);
        assertEquals(0L, service.getRemainingLockMillis("zhangsan"));
    }

    @Test
    @DisplayName("补充 TC-010 默认构造：使用系统时钟可正常登录")
    void testDefaultConstructor() {
        LoginService real = new LoginService();
        assertNotNull(real.login("zhangsan", "123456"));
    }

    @Test
    @DisplayName("AC-2 回归（USERLOGIN-4）：多种错误密码均不得返回 Token")
    void testWrongPasswordVariants() {
        assertNull(service.login("zhangsan", "1234567"));
        assertNull(service.login("zhangsan", "12345"));
    }
}
