package com.demo;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;

/**
 * 用户登录验证（V1.1）。
 *
 * <p>V1.0：账号密码校验，对应 AC-1 ~ AC-4。
 * V1.1（USERLOGIN-5 变更）：同一账号连续 3 次密码错误锁定 5 分钟，对应 AC-5 ~ AC-7；
 * 失败计数与锁定时间用类内 static Map 保存，不引入外部存储。</p>
 */
public class LoginService {

    private static final String VALID_USER = "zhangsan";
    private static final String VALID_PASS = "123456";

    /** AC-5 连续失败阈值。 */
    private static final int MAX_FAIL_COUNT = 3;
    /** AC-6 锁定时长：5 分钟。 */
    private static final long LOCK_MILLIS = 5 * 60 * 1000L;

    private static final Map<String, Integer> FAIL_COUNTS = new ConcurrentHashMap<>();
    private static final Map<String, Long> LOCK_UNTIL = new ConcurrentHashMap<>();

    private final LongSupplier clock;

    public LoginService() {
        this(System::currentTimeMillis);
    }

    /** 测试用：注入可控时钟。 */
    LoginService(LongSupplier clock) {
        this.clock = clock;
    }

    /** 清空全部账号的失败计数与锁定状态（测试用）。 */
    static void resetState() {
        FAIL_COUNTS.clear();
        LOCK_UNTIL.clear();
    }

    /**
     * 登录校验。
     *
     * @param username 用户名
     * @param password 密码
     * @return 成功返回 "TOKEN-" 开头的凭证；失败或锁定中返回 null
     */
    public String login(String username, String password) {
        if (username == null || username.isEmpty()
                || password == null || password.isEmpty()) {
            return null; // AC-3
        }
        if (isLocked(username)) {
            return null; // AC-5 锁定期间即使密码正确也返回 null
        }
        if (VALID_USER.equals(username) && VALID_PASS.equals(password)) {
            FAIL_COUNTS.remove(username); // AC-7 登录成功后清空失败计数
            return "TOKEN-" + clock.getAsLong(); // AC-1
        }
        int fails = FAIL_COUNTS.merge(username, 1, Integer::sum);
        if (fails >= MAX_FAIL_COUNT) {
            LOCK_UNTIL.put(username, clock.getAsLong() + LOCK_MILLIS); // AC-5
        }
        return null; // AC-2 / AC-4
    }

    /** 指定账号是否处于锁定期（AC-5）。 */
    public boolean isLocked(String username) {
        Long until = LOCK_UNTIL.get(username);
        if (until == null) {
            return false;
        }
        if (clock.getAsLong() >= until) {
            LOCK_UNTIL.remove(username); // AC-6 锁定到期自动解锁
            FAIL_COUNTS.remove(username);
            return false;
        }
        return true;
    }

    /** 指定账号的剩余锁定时长（毫秒），未锁定返回 0。 */
    public long getRemainingLockMillis(String username) {
        Long until = LOCK_UNTIL.get(username);
        if (until == null) {
            return 0L;
        }
        long remain = until - clock.getAsLong();
        return remain > 0 ? remain : 0L;
    }

    /** 指定账号当前的失败计数。 */
    public int getFailCount(String username) {
        return FAIL_COUNTS.getOrDefault(username, 0);
    }
}
