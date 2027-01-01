# 登录验证时序图

```mermaid
sequenceDiagram
    actor U as 用户
    participant C as 客户端
    participant S as LoginService
    participant D as 预置凭据(静态常量)

    U->>C: 输入账号、密码
    C->>S: login(username, password)
    S->>S: 是否处于锁定期?
    alt 锁定中
        S-->>C: null（提示账号或密码错误）
    else 未锁定
        S->>S: 非空校验
        alt 任一为空
            S-->>C: null
        else 非空
            S->>D: 比对账号与密码
            alt 匹配
                S->>S: 失败计数清零
                S-->>C: "TOKEN-" + 时间戳
            else 不匹配
                S->>S: failCount +1
                alt failCount ≥ 5
                    S->>S: 锁定 15 分钟
                end
                S-->>C: null
            end
        end
    end
    C-->>U: 展示结果（成功进入登录态 / 失败统一提示）
```

## 说明

- 锁定窗口内不再比对密码，直接返回 null。
- 失败计数仅在登录成功后清零，锁定期结束后保留原计数。
