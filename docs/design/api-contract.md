# 登录接口契约（LoginService）

版本：V1.1（V1.0 仅 AC-1 ~ AC-4，V1.1 为 USERLOGIN-5 变更）

## 1. 类与签名

```java
package com.demo;

public class LoginService {
    public String login(String username, String password);
    public boolean isLocked(String username);
    public long getRemainingLockMillis(String username);
    public int getFailCount(String username);
}
```

## 2. 入参

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| username | String | 是 | 用户名，允许为 null/空串，由服务端校验并返回 null |
| password | String | 是 | 密码，允许为 null/空串，由服务端校验并返回 null |

## 3. 返回值

| 场景 | 返回值 | 对应 AC |
|---|---|---|
| 账号密码正确且未锁定 | `"TOKEN-" + 时间戳` | AC-1 |
| 密码错误 | null | AC-2 |
| 用户名或密码为 null/空串 | null | AC-3 |
| 用户名不存在 | null | AC-4 |
| 连续失败 3 次后进入锁定 | null | AC-5 |
| 锁定期内输入正确密码 | null | AC-5 |
| 锁定 5 分钟到期后 | 自动解锁，可正常登录 | AC-6 |

## 4. 业务规则

| 规则 | 值 |
|---|---|
| 连续失败阈值 | 3 次 |
| 锁定时长 | 5 分钟 |
| 登录成功后失败计数 | 清空 |
| 预置合法账号（模拟数据库） | zhangsan / 123456 |
| 失败计数与锁定时间的存储 | 类内 static Map（不引入外部存储） |

## 5. 错误提示约定

所有失败场景统一提示“账号或密码错误”，不区分账号不存在与密码错误，避免账号枚举。
