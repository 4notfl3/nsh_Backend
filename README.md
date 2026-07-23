# 逆水寒攻略组 - 后端文档

> Spring Boot 3.4.5 + MyBatis-Plus 3.5.7 + JWT + MySQL

---

## 一、项目结构

```
nsh_backend/
├── pom.xml                          # Maven 依赖
└── src/main/
    ├── java/org/example/nsh_backend/
    │   ├── NshBackendApplication.java   # 启动类 + @MapperScan
    │   ├── config/
    │   │   └── CorsConfig.java          # 跨域
    │   ├── controller/
    │   │   └── LoginController.java     # POST /api/login
    │   ├── entity/
    │   │   └── User.java                # 用户实体 → User 表
    │   ├── mapper/
    │   │   └── UserMapper.java          # MyBatis-Plus 数据访问
    │   └── utils/
    │       ├── JwtUtils.java            # JWT 生成
    │       └── Result.java              # 统一响应格式
    └── resources/
        └── application.yml              # 数据库 + JWT + 端口配置
```

---

## 二、分层说明

| 层 | 包名 | 职责 |
|---|---|---|
| 控制器 | `controller` | 接收 HTTP 请求，调 Mapper，返回 Result |
| 实体 | `entity` | 映射数据库表，`@TableName` 绑定 |
| 数据访问 | `mapper` | `extends BaseMapper<T>` 零 SQL 自动 CRUD |
| 工具 | `utils` | JWT 生成、统一响应封装 |
| 配置 | `config` | 跨域放行 |

---

## 三、已实现功能

### 3.1 注册接口

`POST /api/register`

请求体：`{ username, password }`

逻辑：
1. 校验用户名非空、密码 ≥ 6 位
2. 查库判断用户名是否已占用
3. BCrypt 加密密码，设置默认角色 `user`
4. Insert 入库 → 返回 "注册成功"

### 3.2 登录接口

`POST /api/login`

请求体：`{ username, password }`

返回：
```json
{
  "code": 200,
  "message": "成功",
  "data": {
    "token": "eyJhbG...",
    "userInfo": { "id": 1, "username": "admin", "role": "admin" }
  }
}
```

安全措施：
- BCrypt 密码哈希，数据库不存明文
- 用户名不存在和密码错误返回相同提示，防撞库
- JWT 2小时过期，HMAC-SHA256 签名防篡改

### 3.2 CORS 跨域

允许 `localhost:5173`（Vite 前端）跨域请求 `localhost:8080`（后端）。

---

## 四、配置项

`application.yml`：

| 配置 | 值 | 说明 |
|---|---|---|
| `server.port` | 8080 | 后端端口 |
| `spring.datasource.url` | `jdbc:mysql://localhost:3306/test_db` | 数据库 |
| `jwt.secret` | `abcd1234...` | JWT 签名密钥 |
| `jwt.expire` | `7200000` | Token 有效期 2h |

---

## 五、启动方式

```bash
# IntelliJ IDEA 直接运行 NshBackendApplication.main()
# 或命令行：
./mvnw spring-boot:run
```

前提：本地 MySQL 运行中，`test_db` 库下有 `User` 表。
