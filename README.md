# login-mvp —— 用户登录验证（软件过程综合项目）

《软件过程》综合项目实验：基于 **PingCode + Git/GitHub + JUnit** 的全流程工程化实践。
业务载体是一个极简 Java 控制台程序，只保留 `LoginService.login(username, password)` 一个核心方法。

## 目录结构

```
login-mvp/
├── pom.xml
├── docs/
│   └── design/
│       ├── api-contract.md      # 登录接口契约
│       ├── login-sequence.md    # 登录验证时序图
│       └── state-machine.md     # 登录状态转换图
└── src/
    ├── main/java/com/demo/
    │   └── LoginService.java    # 业务代码
    └── test/java/com/demo/
        └── LoginServiceTest.java # 单元测试
```

## 版本说明

| 版本 | 内容 | 对应需求 |
|---|---|---|
| V1.0 | 账号密码校验：正确返回 Token，错误/空值/账号不存在返回 null | USERLOGIN-1（AC-1 ~ AC-4） |
| V1.1 | 同一账号连续 3 次密码错误锁定 5 分钟，到期自动解锁 | USERLOGIN-5（AC-5 ~ AC-7） |

## 运行测试

```bash
mvn test
```

- 单元测试：JUnit 5（9 个用例）
- 覆盖率：JaCoCo，报告位于 `target/site/jacoco/index.html`

## 分支与提交规范

- `main`：受保护的基线分支，只接受 Pull Request 合并
- `feature/需求编号`：新功能（如 `feature/login-auth-USERLOGIN-2`）
- `fix/缺陷编号`：缺陷修复（如 `fix/simulate-ac2-bug`）
- 提交信息格式：`type(scope): subject #需求/缺陷编号`，如 `feat(auth): 实现基础登录验证逻辑 #USERLOGIN-2`
- PR 描述中写明 `Closes USERLOGIN-2`，实现需求 → 代码的追溯

## 需求与缺陷追溯

- 需求：PingCode 项目「用户登录验证」（标识 `USERLOGIN`）
  - USERLOGIN-1：账号密码验证（AC-1 ~ AC-4）
  - USERLOGIN-5：连续失败锁定（AC-5 ~ AC-7，V1.1 变更）
  - USERLOGIN-2 / USERLOGIN-3：实现 LoginService 核心逻辑
  - USERLOGIN-4：缺陷「AC-2 场景下，错误密码仍返回 Token」
- 测试用例：TC-001 ~ TC-004（手工，P0，均已执行通过）
