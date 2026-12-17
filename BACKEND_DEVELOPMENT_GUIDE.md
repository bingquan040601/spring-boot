# 项目目录说明与 Java 后端开发规范

> 面向前端转后端开发者。本文先解释当前项目的真实结构，再给出后续业务接口开发的推荐分层与工程规范。

## 1. 当前项目概况

当前是一个单体 Spring Boot Web 示例项目，主要演示 Controller、请求参数绑定、路径参数和静态资源访问。

| 项目项 | 当前情况 |
| --- | --- |
| Java 语言级别 | Java 8 |
| Spring Boot | 2.6.13 |
| 构建工具 | Maven，根目录为 `pom.xml`；当前没有 `mvnw` 包装脚本 |
| Web | `spring-boot-starter-web`，包含 Spring MVC、Jackson 和内置 Tomcat |
| 数据库 | 只有 MySQL 驱动 `mysql-connector-j`，**尚未引入 ORM，也没有实际数据库访问代码** |
| 简化工具 | Lombok 已引入，但当前 `User` 仍手写了 getter/setter |
| 测试 | JUnit 5、`spring-boot-starter-test`，目前只有 Spring 上下文启动测试 |
| 服务端口 | `8080`，配置在 `src/main/resources/application.properties` |

注意：Java 8 和 Spring Boot 2.6 适合理解旧项目，但都属于较老的技术组合。真实项目应根据公司的维护要求选择仍受支持的版本，并评估安全更新；不要为了升级而直接修改本学习项目的所有代码。

## 2. 当前每个目录和文件的含义

```text
study-spring-boot-demo/
├── .git/                                  Git 仓库元数据，不要手工修改
├── .idea/                                 IntelliJ IDEA 的本地项目配置
├── src/
│   ├── main/                              正式运行代码
│   │   ├── java/                          Java 源码根目录
│   │   │   └── com/hbq/studyspringbootdemo/
│   │   │       ├── StudySpringBootDemoApplication.java
│   │   │       └── demos/web/
│   │   │           ├── BasicController.java
│   │   │           ├── PathVariableController.java
│   │   │           └── User.java
│   │   └── resources/                     非 Java 的运行时资源
│   │       ├── application.properties     应用配置
│   │       └── static/index.html          静态页面
│   └── test/                              测试代码，不会打入正式业务包
│       └── java/com/hbq/studyspringbootdemo/
│           └── StudySpringBootDemoApplicationTests.java
├── target/                                Maven 构建产物，自动生成
├── .gitignore                             Git 忽略规则
├── HELP.md                                Spring Initializr 生成的帮助文件
└── pom.xml                                Maven 项目配置和依赖清单
```

### 2.1 根目录

| 名称 | 作用 | 开发时的注意事项 |
| --- | --- | --- |
| `.git/` | 保存提交历史、分支等 Git 信息 | 不要手工修改 |
| `.idea/` | IDEA 窗口、运行配置等本地信息 | 已在 `.gitignore` 中；团队共享配置应使用统一方式管理 |
| `src/` | 源码主目录 | 日常开发主要修改这里 |
| `target/` | 编译后的 `.class`、测试报告、打包结果等 | 不手写业务代码、不提交 Git；删除后可重新构建 |
| `pom.xml` | 声明 Java 版本、依赖、依赖版本和构建插件 | 类似前端的 `package.json`，但 Maven 还负责完整的 Java 构建生命周期 |
| `.gitignore` | 忽略构建产物、IDE 文件等 | 还应确保密码、密钥、本地环境配置不会被提交 |
| `HELP.md` | 初始化工具生成的参考链接 | 当前已被 `.gitignore` 忽略，不是核心业务文档 |

### 2.2 `src/main/java`

正式 Java 代码放在这里。包名 `com.hbq.studyspringbootdemo` 对应目录 `com/hbq/studyspringbootdemo`。

- `StudySpringBootDemoApplication.java`：应用启动入口。
  - `main` 方法启动 Spring Boot。
  - `@SpringBootApplication` 组合了自动配置、组件扫描等能力。
  - 默认扫描启动类所在包及其子包，因此业务包应继续放在该根包下，不要随意放到它的同级或上级包。
- `demos/web/`：初始化示例代码，适合学习，不建议继续把所有正式业务都塞进去。

### 2.3 当前三个演示类

| 类 | 当前用途 | 后续开发应如何理解 |
| --- | --- | --- |
| `BasicController` | 演示 `/hello`、`/user`、`/save_user`、`/html` | `@Controller + @ResponseBody` 可以返回 JSON；纯 REST 接口通常直接使用 `@RestController` |
| `PathVariableController` | 演示 `/user/{userId}/roles/{roleId}` 和带正则的路径变量 | 用于学习 `@PathVariable`，正式接口应明确 HTTP 方法和资源命名 |
| `User` | 一个普通 JavaBean，含 `name`、`age` | 它目前只是演示数据对象，**不会因为叫 `User` 就自动对应数据库表** |

现有代码还有几个学习时需要识别的点：

1. `@RequestMapping` 不指定方法时可匹配多种 HTTP 方法；正式接口应优先使用 `@GetMapping`、`@PostMapping` 等明确语义。
2. `save_user` 目前只是拼接字符串，没有保存数据库，也没有参数校验。
3. `BasicController` 上的 `@ModelAttribute` 方法会参与该 Controller 的模型处理，并写入固定用户数据；它不适合作为正式业务的通用用户初始化方式。
4. 当前 `User` 同时承担参数绑定和 JSON 返回只是演示。正式项目应区分请求对象、响应对象和数据库对象，避免数据库字段直接暴露给前端。

### 2.4 `src/main/resources`

这里的内容经构建后进入 classpath。

| 路径 | 用途 |
| --- | --- |
| `application.properties` | 端口、数据源、日志等公共配置；当前只配置了 `server.port=8080` |
| `static/` | 无需后端模板渲染的 HTML、JS、CSS、图片等静态资源 |
| `static/index.html` | Spring Boot 默认欢迎页，可通过 `/` 或 `/index.html` 访问 |

后续按需增加，而不是一次性全部创建：

| 可选路径 | 何时使用 |
| --- | --- |
| `templates/` | 引入 Thymeleaf、Freemarker 等服务端模板技术后存放模板；前后端分离项目通常不需要 |
| `mapper/` | 引入 MyBatis 且使用 XML SQL 时存放 Mapper XML |
| `db/migration/` | 引入 Flyway 后存放版本化数据库脚本 |
| `application-dev.yml` 等 | 需要按环境隔离配置时创建，密钥仍应放在环境变量或密钥系统中 |

`properties` 和 `yml` 都能配置 Spring Boot，团队统一即可。当前项目没有必要仅为形式把 `properties` 改成 `yml`。

### 2.5 `src/test`

测试包名通常与被测类一致。例如：

```text
src/test/java/com/hbq/studyspringbootdemo/user/service/UserServiceTest.java
src/test/java/com/hbq/studyspringbootdemo/user/controller/UserControllerTest.java
src/test/resources/application-test.yml
```

测试代码可以使用测试依赖，但不会被部署为正式业务代码。不要只保留 `contextLoads`，核心规则、异常分支和权限分支都需要测试。

### 2.6 `pom.xml` 中值得关注的配置

- `dependencyManagement` 导入 Spring Boot 依赖版本清单，子依赖通常不必重复写版本。
- `mysql-connector-j` 是运行时驱动，不等于已经具备 MyBatis/JPA 数据访问能力。
- `spring-boot-maven-plugin` 中当前配置了 `<skip>true</skip>`，会影响可执行 Spring Boot Jar 的重新打包。以后需要命令行构建可执行 Jar 时，应先理解并调整该配置，不要直接认为 `mvn package` 的产物一定可用 `java -jar` 启动。

## 3. 推荐的后续分包方式

本项目适合先采用 **“按业务模块分包，模块内部再分层”** 的方式。它比全项目只有一套巨大的 `controller/service/mapper` 更容易定位一个业务功能，也暂时不需要引入完整 DDD。

以下是目标示意，**不是当前已经存在的目录**：

```text
com.hbq.studyspringbootdemo
├── StudySpringBootDemoApplication.java
├── common/                              只放真正跨模块的通用能力
│   ├── api/
│   │   ├── ApiResponse.java             统一响应外壳，可选但需全项目一致
│   │   └── PageResponse.java
│   ├── exception/
│   │   ├── BizException.java
│   │   ├── ErrorCode.java
│   │   └── GlobalExceptionHandler.java
│   └── util/                            谨慎使用，避免成为杂物目录
├── config/                              全局 Spring 配置
│   ├── JacksonConfig.java
│   └── WebConfig.java
├── user/                                用户业务模块
│   ├── controller/
│   │   └── UserController.java
│   ├── service/
│   │   ├── UserService.java
│   │   └── impl/                        只有确需接口分离时才使用
│   │       └── UserServiceImpl.java
│   ├── mapper/                          选择 MyBatis 时使用
│   │   └── UserMapper.java
│   ├── domain/
│   │   ├── entity/
│   │   │   └── UserDO.java
│   │   ├── dto/
│   │   │   ├── UserCreateRequest.java
│   │   │   ├── UserUpdateRequest.java
│   │   │   └── UserQuery.java
│   │   └── vo/
│   │       └── UserVO.java
│   └── convert/
│       └── UserConverter.java
└── order/                               新业务按同样方式扩展
```

配套资源可按需演进为：

```text
src/main/resources/
├── application.properties               公共且可提交的配置
├── application-dev.yml                  开发环境非敏感配置
├── application-test.yml                 测试环境非敏感配置
├── mapper/user/UserMapper.xml           引入 MyBatis XML 后使用
└── db/migration/V1__create_user.sql     引入 Flyway 后使用
```

### 分包原则

1. `controller`、`service`、`mapper` 按职责分层，不是类名后缀不同就完成了分层。
2. `common` 只能放稳定的共享能力。只有用户模块使用的类应留在 `user`，不要提前放进 `common`。
3. `util` 不是默认目录。能放进明确业务概念的类，不要命名为 `StringUtils2`、`CommonUtil` 等杂物类。
4. 普通 CRUD 可以只写一个 `UserService` 类。存在多实现、插件化或明确 SPI 时再抽接口，不要机械地为每个类生成 `XxxImpl`。
5. MyBatis 通常使用 `mapper`，Spring Data JPA 通常使用 `repository`。根据实际技术选型使用，**不要为了“层次齐全”同时空建两套**。
6. 简单项目无需立刻拆分 `application/domain/infrastructure/interfaces` 等完整 DDD 层；业务复杂后再演进。

## 4. 一次接口请求经过哪些层

```text
HTTP 请求
   ↓
Filter / Interceptor（按需：认证、链路追踪、跨域等）
   ↓
Controller：接收请求、参数校验、组装响应
   ↓
Service：业务规则、权限规则、事务、流程编排
   ↓
Mapper / Repository：SQL 或 ORM 数据访问
   ↓
Database

数据库结果 → DO/Entity → Service 完成业务处理 → 转换为 VO → 统一 JSON 响应
```

核心依赖方向：

```text
Controller → Service → Mapper / Repository
```

- Controller 不应绕过 Service 直接写 SQL 或控制事务。
- Mapper 不应调用 Service，更不应依赖 HTTP 请求对象。
- 跨业务模块优先调用对方公开的 Service 能力，不要直接操作对方的数据表或 Mapper。
- 外部 HTTP/RPC 调用可新增 `client` 或 `infrastructure/client`，不要把第三方 SDK 代码散落在 Controller 中。

## 5. 各层到底放什么

| 层级 | 应该负责 | 不应该负责 |
| --- | --- | --- |
| `controller` | 定义 URL 和 HTTP 方法；接收参数；`@Valid` 校验；调用 Service；返回 VO/统一响应 | SQL、复杂业务判断、事务、数据库实体直接出参、大段对象转换 |
| `service` | 业务校验、状态流转、业务权限、事务、多个数据操作或外部能力的编排 | `HttpServletRequest`、JSON 字符串拼接、页面跳转、与 Web 强耦合的返回结构 |
| `mapper/repository` | 单表或持久化查询、SQL 映射、数据库存取 | 跨表业务流程、HTTP 参数处理、事务编排、发送消息等副作用 |
| `domain/entity` | 数据库映射，或业务中的核心领域状态 | 依赖 Controller、携带仅前端需要的展示字段 |
| `domain/dto` | 请求参数、跨层传输数据 | 数据库注解与 Web 注解无原则混用 |
| `domain/vo` | 面向调用方的稳定响应模型 | 暴露密码哈希、内部凭证、无必要的数据库字段 |
| `convert` | Request、DO、VO 等对象之间的转换 | 业务决策、数据库访问 |
| `config` | `@Configuration`、`@Bean`、`@ConfigurationProperties`、Web/Jackson 等配置 | 具体用户或订单业务流程 |
| `common/exception` | 业务异常、错误码、全局异常转换 | 在异常中执行具体业务流程 |

### Service 返回值如何选

- 简单 CRUD：可以返回 DO 或简单业务对象，再由 Converter 转成 VO，但**不能直接把 DO 当 HTTP 响应返回**。
- 复杂业务：可引入独立的领域对象或 BO，让 DO 尽量留在持久化边界内。
- 不要在同一项目中随意混用多种方式；团队约定和可维护性比后缀本身更重要。

## 6. Request、VO、DTO、DO、BO 怎么区分

这些名称是团队约定，不存在所有公司完全一致的定义。常见用法如下：

| 类型 | 示例 | 主要用途 | 是否必须 |
| --- | --- | --- | --- |
| Request DTO | `UserCreateRequest` | 创建请求体，只包含允许客户端提交的字段 | 推荐 |
| Query | `UserQuery` | 分页、筛选、排序等查询条件 | 按需 |
| VO | `UserVO` | 返回前端的用户视图 | 推荐 |
| DTO | `UserDTO` | 跨层或跨系统传输的数据 | 按需 |
| DO / PO | `UserDO` | 与数据库表字段映射 | 使用持久层时推荐 |
| Entity | `UserEntity` | JPA 实体，或领域实体；语义取决于团队 | 按技术栈选择 |
| BO | `UserBO` | 聚合多个 DO、承载复杂内部业务逻辑 | 复杂业务再用 |
| Command | `CreateUserCommand` | 明确表达一次写操作意图 | 复杂业务再用 |

实用原则：

1. 不要用同一个 `User` 同时承担新增入参、修改入参、登录信息、数据库映射和响应。
2. 新增和修改通常分开：新增不要求 `id`，修改要求 `id`，必填字段也可能不同。
3. 创建时间、更新时间、创建人、删除标记等由服务端维护，不应让客户端随意提交。
4. DO 中即使有密码哈希、内部状态，也不能因为“前端不会看”就直接返回。
5. Java 8 没有 `record`，不要直接照搬高版本 Java 的 DTO 示例。
6. 转换字段少时手写转换很清晰；对象很多时可评估 MapStruct。避免运行时无差别反射拷贝掩盖字段错误。

## 7. REST API 设计规范

### 7.1 URL 与 HTTP 方法

推荐示例：

| 操作 | 方法与路径 | 常用成功状态 |
| --- | --- | --- |
| 查询用户详情 | `GET /api/v1/users/{id}` | 200 |
| 分页查询用户 | `GET /api/v1/users?pageNo=1&pageSize=20` | 200 |
| 创建用户 | `POST /api/v1/users` | 201，或团队统一为 200 |
| 全量更新 | `PUT /api/v1/users/{id}` | 200 |
| 局部更新 | `PATCH /api/v1/users/{id}` | 200 |
| 删除用户 | `DELETE /api/v1/users/{id}` | 204，或团队统一为 200 |

约定：

- URL 使用名词表达资源，常用小写复数；单词分隔使用 `-`，不要混用下划线和大小写。
- 使用 `@GetMapping`、`@PostMapping` 等，不用一个万能 `@RequestMapping` 接收所有方法。
- GET 应只查询，不执行创建、删除等副作用；GET 参数不要放密码等敏感信息。
- 不为追求“纯 REST”强行扭曲业务。确实属于命令的操作可在充分评估后使用明确路径，但整个项目要一致。
- 已上线接口要保持兼容。删除字段、修改字段类型、改变必填性通常都是破坏性变更，必要时升级 API 版本。
- 幂等性按操作设计：POST 创建在重试场景下需要唯一约束、幂等键或防重 token，不能只靠前端禁用按钮。

### 7.2 请求对象与参数校验

Spring Boot 2.6 使用 `javax.validation` 体系，示例依赖为 `spring-boot-starter-validation`，当前项目尚未引入。

- JSON 请求体：`@RequestBody @Valid UserCreateRequest request`。
- 简单查询参数：`@RequestParam`；路径参数：`@PathVariable`。
- 对 `@PathVariable`、`@RequestParam` 的约束校验，可在 Controller 上使用 `@Validated`。
- 常用注解：`@NotNull`、`@NotBlank`、`@Size`、`@Min`、`@Max`、`@Email`、`@Pattern`。
- `@NotBlank` 适合字符串；`@NotNull` 适合对象和数值；不要用 `@NotBlank` 校验 `Long`。
- 校验失败必须由全局异常处理器转成稳定错误结构，不能把默认堆栈直接返回前端。
- Web 校验只是第一道边界。Service 被定时任务、消息消费者等调用时，仍需保证关键业务规则不会被绕过。

### 7.3 响应结构

可以采用统一响应外壳，例如：

```json
{
  "code": "OK",
  "message": "success",
  "data": {
    "id": "123456789012345678",
    "name": "zhangsan"
  },
  "traceId": "7d4f...",
  "timestamp": "2026-12-17T12:00:00Z"
}
```

约定比字段名称更重要：

1. 全项目统一成功和失败结构，不要有的接口返回 `data`，有的返回 `result`，还有的突然返回裸数组。
2. HTTP 状态码仍应正确使用，不建议所有异常都返回 HTTP 200 后只让前端判断业务码。
3. 业务错误码应稳定、可供程序判断；`message` 用于给人看，不要让前端解析中文文本来判断逻辑。
4. `traceId` 用于串联前后端和日志排障，不能把堆栈、SQL、服务器路径返回给客户端。
5. 空列表优先返回 `[]`，分页结构保持固定，不要有时为 `null`、有时为对象。
6. 如果团队已有网关或统一响应标准，应直接遵循，不再发明第二套。

### 7.4 前端转后端尤其要注意的数据契约

- **Long 精度**：JavaScript 的 `Number` 无法精确表示所有 `Long`。雪花 ID 等场景建议 ID 在 JSON 中统一序列化为字符串，数据库仍可继续使用 `BIGINT`。
- **金额**：不要用 `double/float` 计算金额。可用 `BigDecimal`；接口可传十进制字符串，或统一使用“分”为单位的整数，必须明确币种和单位。
- **时间**：统一格式、时区和精度。跨系统优先考虑带时区的 ISO 8601，例如 `2026-12-17T12:00:00Z`；不要让前端猜服务器时区。
- **布尔值和枚举**：字段含义与取值保持稳定。枚举建议使用明确编码，不要把数据库 `0/1/2` 的含义只写在某段代码里。
- **空值**：明确 `null`、空字符串、空数组、字段缺失的区别，更新接口尤其要区分“未传”和“清空”。

### 7.5 分页与排序

建议请求：

```http
GET /api/v1/users?pageNo=1&pageSize=20&status=ACTIVE
```

建议数据部分：

```json
{
  "list": [],
  "pageNo": 1,
  "pageSize": 20,
  "total": 0
}
```

- 明确页码从 0 还是 1 开始，本示例从 1 开始。
- 限制 `pageSize` 最大值，例如 100，避免一次查询拖垮服务。
- 排序字段必须使用服务端白名单，不能把前端字符串直接拼入 SQL。
- 深分页、超大结果集、是否必须返回精确 `total`，应根据数据量单独设计。

## 8. 一个 Controller 应有的样子

以下只是推荐骨架，相关类尚未在当前项目中实现：

```java
@RestController
@RequestMapping("/api/v1/users")
@Validated
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{id}")
    public ApiResponse<UserVO> getById(@PathVariable @Min(1) Long id) {
        UserDO user = userService.getById(id);
        return ApiResponse.success(UserConverter.toVO(user));
    }
}
```

要点：

- 使用构造器注入，依赖声明清晰且便于单元测试；不推荐到处使用字段 `@Autowired`。
- Controller 方法保持短小，业务不存在时由 Service 抛出明确异常，全局异常处理器负责转换。
- 真实项目新增、修改时，使用独立 Request DTO，并只把允许客户端修改的字段传入后续流程。
- 如果使用 Lombok，可用 `@RequiredArgsConstructor` 简化 final 依赖的构造器，但团队需要统一 Lombok 使用边界。

## 9. Service、事务与业务规则

### 9.1 Service 规范

- 用户是否存在、用户名是否唯一、订单能否取消等规则放 Service，不放 Controller。
- 多步业务操作由 Service 编排，避免 Mapper 中出现“先扣库存、再创建订单、再发消息”的流程代码。
- 方法名表达业务含义，例如 `createUser`、`disableUser`，避免 `doIt`、`handleData`。
- 外部 HTTP、邮件、对象存储等调用单独封装，明确超时、重试和失败策略。
- 不要在 Service 中返回 `ApiResponse`，否则定时任务、消息消费者等非 Web 调用方也会被迫依赖 Web 响应结构。

### 9.2 事务规范

事务通常放在 Service 的公开写方法上：

```java
@Transactional(rollbackFor = Exception.class)
public UserDO createUser(CreateUserCommand command) {
    validate(command);
    UserDO user = new UserDO();
    user.setUsername(command.getUsername());
    userMapper.insert(user);
    return user;
}
```

必须理解以下边界：

1. 一个业务写操作需要多次数据库写入时，明确哪些操作必须在同一事务中。
2. 查询方法可按需使用 `@Transactional(readOnly = true)`，不要为了整齐给所有类和方法乱加事务。
3. Spring 常见声明式事务基于代理。同类内部自调用、`private` 方法等可能导致注解不生效。
4. 捕获异常后直接吞掉可能让事务不按预期回滚；确需捕获时，要明确继续抛出、异常转换或手动处理回滚的策略。
5. 避免在数据库事务中执行慢 HTTP 请求、发送邮件等长耗时操作，否则容易长时间占用连接和锁。
6. 事务不能保证所有跨系统操作同时成功。消息、缓存、第三方接口需要单独设计最终一致性、补偿和幂等。
7. 唯一性最终应由数据库唯一约束兜底，不能只做“先查询，再插入”的应用层判断。

## 10. 数据库与持久层规范

当前项目只有 MySQL 驱动。开始数据库开发前，先选择一种主要持久化方案并学习其事务和映射规则：

- MyBatis：SQL 控制直观，Java 接口通常放 `mapper`，XML 放 `resources/mapper`。
- Spring Data JPA：使用 Entity 和 Repository，需理解实体生命周期、懒加载和 N+1 查询。
- 不要同时引入多套 ORM 只为了比较目录；先完成一个业务的纵向闭环。

通用规范：

1. 表名、字段名、主键策略、逻辑删除、审计字段由团队统一，不在每个类中随意变化。
2. 根据查询条件设计索引，为业务唯一性建立唯一索引；索引不是越多越好。
3. 所有用户输入使用参数绑定。MyBatis 一般使用 `#{}`，不要直接 `${}` 拼接；动态排序等场景使用服务端白名单。
4. 禁止 `SELECT *` 成为所有接口的默认习惯，只取需要的字段，尤其是大字段和分页列表。
5. 注意 N+1 查询、无上限分页、大事务、全表更新和全表删除。
6. 更新和删除 SQL 必须审查条件，关键业务可增加影响行数检查。
7. 使用 Flyway/Liquibase 等管理环境间的表结构演进后，不要手工修改各环境数据库造成漂移；已发布迁移脚本不要直接改写。
8. 数据库连接账号遵循最小权限，不在 Git 中保存生产密码。

## 11. 异常、错误码与 HTTP 状态

推荐通过 `@RestControllerAdvice` 建立唯一的 `GlobalExceptionHandler`，集中处理：

- 请求参数和请求体校验失败；
- JSON 格式错误、参数类型错误、缺少必填参数；
- 业务异常，如用户不存在、状态不允许操作；
- 认证和授权异常；
- 未预期系统异常。

常见映射：

| HTTP 状态 | 典型含义 |
| --- | --- |
| 400 | 参数格式或校验错误 |
| 401 | 未认证、凭证失效 |
| 403 | 已认证但无权限 |
| 404 | 资源不存在，或按安全策略不暴露其存在性 |
| 409 | 唯一值冲突、状态冲突、重复提交等 |
| 422 | 语义正确但业务规则无法处理，可按团队约定使用 |
| 429 | 请求过于频繁 |
| 500 | 未预期的服务端错误 |

规范：

- Service 抛出有意义的 `BizException` 或更具体的业务异常，不用 `return null` 表达所有失败。
- 不要到处 `try/catch` 后打印日志再返回 `null`，这会让错误难以追踪。
- 同一异常不要每一层都记录一次 ERROR 日志，避免刷屏。
- 未预期异常应在服务端记录完整堆栈和 `traceId`，客户端只得到安全、可理解的错误信息。
- 不要用异常实现普通的高频分支流程，也不要把所有异常都简单映射成 500。

## 12. 日志与可观测性

- 使用 SLF4J 日志接口，不使用 `System.out.println` 或只打印 `e.printStackTrace()`。
- 使用占位符：`log.info("User created, userId={}", userId)`，避免无意义的字符串拼接。
- 记录关键业务结果、外部依赖失败和系统异常，不记录无价值的每一步。
- 日志携带 `traceId`、必要的业务 ID 和操作结果，便于定位一次请求。
- 密码、token、Cookie、完整身份证号、银行卡号、手机号、详细地址等必须脱敏或不记录。
- 不在循环中大量输出 INFO/ERROR，不在正常高并发路径输出大对象 JSON。
- 生产排障还需要指标、告警、健康检查和链路追踪，但应随项目需要逐步引入，不是只加日志就算完成。

## 13. 配置与环境管理

- `application.properties` 放各环境共享、可提交的默认配置。
- `application-dev.yml`、`application-test.yml`、`application-prod.yml` 只放对应环境的非敏感配置。
- 通过 `SPRING_PROFILES_ACTIVE` 等外部环境变量选择环境，不在代码中写死“当前是生产环境”。
- 数据库密码、AccessKey、私钥等使用环境变量、CI/CD 密钥或公司密钥管理系统，不提交 Git。
- 本地私有配置可放 `application-local.yml`，并确保对应文件被 `.gitignore` 忽略。
- 一组相关配置优先使用 `@ConfigurationProperties` 绑定，避免项目中散落大量 `@Value`。
- 配置项应有明确单位，例如超时是毫秒还是秒；外部 HTTP 调用必须设置连接和读取超时。
- 不打印生产数据源密码等完整配置，启动日志也要防止泄露敏感信息。

## 14. 安全底线

1. 认证解决“你是谁”，授权解决“你能做什么”，两者不能混淆。
2. 用户 ID、角色、价格、权限等不能直接信任前端提交；服务端必须校验资源归属和数据权限。
3. 密码使用 BCrypt、Argon2 等专用算法哈希，不能明文或可逆加密保存。
4. SQL 使用参数绑定；文件上传限制类型、大小和存储位置；外部地址访问需防 SSRF。
5. CORS 使用明确来源白名单，不要随意允许任意来源携带凭证。
6. Cookie 认证场景需要评估 CSRF； token 存储方式、XSS 和刷新机制需要前后端共同设计。
7. 登录、短信、支付回调等敏感接口按场景增加限流、验证码、签名校验、防重放或幂等控制。
8. 依赖和基础镜像要持续进行安全更新，生产环境关闭不必要的调试端点和详细错误信息。

## 15. 测试怎么放、怎么测

| 测试类型 | 推荐位置/工具 | 重点 |
| --- | --- | --- |
| Service 单元测试 | `XxxServiceTest`，JUnit 5 + Mockito | 业务规则、状态流转、异常和边界，尽量不启动整个 Spring |
| Controller Web 测试 | `@WebMvcTest` | URL、参数绑定、校验、状态码和响应结构 |
| 持久层测试 | 对应 ORM 的切片测试或真实测试库 | SQL、映射、约束、分页和事务 |
| 集成测试 | `@SpringBootTest` 等 | 多组件协作、关键业务链路，数量不必过多 |
| 契约/接口测试 | 按团队基础设施选择 | 防止前后端字段、状态和错误结构被意外破坏 |

测试要求：

- 至少覆盖成功、参数失败、资源不存在、无权限、重复操作和关键边界。
- 测试不能依赖开发人员的本地数据库数据或执行顺序。
- 测试数据独立，测试配置放 `src/test/resources`。
- 测试名称说明场景和预期，断言业务结果，不只断言“没有报错”。
- 修复 Bug 时优先补一个能复现问题的测试，防止回归。

## 16. Java 编码习惯

### 命名与代码组织

- 类名使用大驼峰，方法和变量使用小驼峰，常量使用 `UPPER_SNAKE_CASE`。
- 包名全小写；数据库常用 `snake_case`；JSON 字段风格全项目统一，常见为 `camelCase`。
- 一个类聚焦一个清晰职责，方法保持短小，但不要为了短而拆出大量无意义的一层转发。
- 业务状态使用枚举，魔法值、正则和固定配置集中管理；常量不能替代有业务语义的枚举。
- 注释解释“为什么”和约束，不逐行翻译代码；公共 API 和复杂算法应有文档。
- 优先使用 Java 标准库或成熟依赖，不重复发明日期、加解密、集合等工具。

### 空值、依赖与并发

- 对边界入参尽早校验；内部返回值语义明确，避免把 `null` 当成万能结果。
- `Optional` 常用于返回值，不建议作为实体字段或所有方法参数的通用替代品。
- 使用构造器注入，避免循环依赖；字段注入会隐藏依赖关系并增加测试难度。
- 日期时间优先使用 `java.time`，不要把线程不安全的 `SimpleDateFormat` 做成共享静态实例。
- 金额使用 `BigDecimal`，并明确精度和舍入模式；比较金额是否相等时关注 `equals` 的 scale 语义。
- 不要默认所有工具类、缓存和集合都是线程安全的；共享可变状态必须评估并发问题。

### Lombok

- 可使用 `@Getter`、`@RequiredArgsConstructor` 等减少样板代码。
- 对 JPA 实体、敏感对象谨慎使用 `@Data`，避免无控制的 setter、`toString` 泄密及不当的 `equals/hashCode`。
- Lombok 只是简化工具，不会替代参数校验、不可变设计和业务封装。

## 17. 开发一个接口的推荐流程

以“创建用户”为例，按一个完整业务纵向推进：

1. **明确契约**：URL、方法、认证、请求字段、响应字段、错误码、权限、幂等和分页规则。
2. **设计数据**：表、字段、唯一约束、索引、审计字段和迁移脚本。
3. **定义边界对象**：`UserCreateRequest`、`UserVO`，必要时定义 `UserDO`，禁止客户端提交服务端字段。
4. **实现持久层**：Mapper/Repository 和必要 SQL，验证映射及约束。
5. **实现 Service**：唯一性、状态规则、业务权限、事务和异常。
6. **实现 Controller**：接收参数、校验、调用 Service、转换 VO，不写业务流程。
7. **统一异常和响应**：确保参数失败、重复创建、资源不存在等都有稳定契约。
8. **补测试**：Service 单测、Controller Web 测试、关键数据库和集成场景。
9. **补文档和日志**：接口文档、traceId、必要业务日志，不记录敏感数据。
10. **自测与评审**：验证兼容、性能、权限、SQL、异常和回滚策略，再提交小而易审查的变更。

## 18. 提交前的检查清单

### 接口

- [ ] HTTP 方法、路径、状态码符合统一约定。
- [ ] Request 和 VO 分离，没有直接暴露 DO 或敏感字段。
- [ ] 参数校验、错误码、异常结构和分页格式完整。
- [ ] Long、金额、时间、枚举、空值的序列化规则明确。
- [ ] 已考虑权限、越权、重复提交和接口兼容性。

### 业务与数据库

- [ ] 业务规则在 Service，Controller 和 Mapper 没有越权承担职责。
- [ ] 事务边界、回滚、外部调用失败和幂等策略明确。
- [ ] SQL 使用参数绑定，排序字段有白名单。
- [ ] 有必要的唯一约束和索引，无失控分页、全表写和明显 N+1。
- [ ] 数据库结构变更有可重复执行的迁移方案。

### 工程质量

- [ ] 构造器注入，无随意字段注入和循环依赖。
- [ ] 无 `System.out`、吞异常、敏感日志和写死的环境配置。
- [ ] 核心成功和失败分支有测试，测试可重复执行。
- [ ] 未提交 `target`、`.idea`、密钥和本地私有配置。
- [ ] 接口文档已更新，变更足够小，便于 Code Review 和回滚。

## 19. 这个学习项目的推荐迭代顺序

不要一次重写所有示例，建议按以下顺序逐步练习：

1. **整理 Web 示例**：保留 `demos` 作为学习区；新建一个 `user` 业务模块，Controller 改用明确 HTTP 方法。
2. **建立接口边界**：加入 validation，创建 Request/VO、统一响应和全局异常处理。
3. **选择一种持久化方案**：MyBatis 或 JPA 先选一个，完成 MySQL 连接和一张用户表，不要把“有驱动”误认为“已能访问数据库”。
4. **完成用户纵向闭环**：详情、分页、创建、修改、删除，各层职责清晰，并验证事务和唯一约束。
5. **补测试**：优先 Service 单测和 Controller 参数/响应测试，再补数据库集成测试。
6. **完善工程能力**：多环境配置、数据库迁移、接口文档、traceId、日志、健康检查。
7. **最后再学高级主题**：缓存、消息队列、分布式锁、微服务和 DDD 都应由实际问题驱动，不要一开始堆技术。

## 20. 前端经验如何迁移到后端

| 前端已有概念 | 后端可对应理解 | 不能简单等同的地方 |
| --- | --- | --- |
| 路由与页面事件 | Controller 的 URL 和 HTTP 方法 | 后端接口必须独立保证权限和业务规则，不能相信页面已经限制 |
| TypeScript 类型 | Request、VO、DTO、DO | Java 对象还涉及校验、序列化、数据库映射和不同层边界 |
| API Service / Repository 封装 | Service、Mapper、外部 Client | 后端 Service 还负责事务、状态一致性和业务权限 |
| 前端 Store | 数据库、缓存、服务端状态 | 数据库有事务、索引、锁和并发问题，不是简单内存对象 |
| 环境变量和构建配置 | Spring Profiles、`application*.yml` | 后端保存高权限密钥，泄露后果更严重 |
| 表单校验 | Bean Validation + Service 业务校验 | 前端校验只能改善体验，服务端必须重新校验 |
| 单元测试、组件测试 | Service 单测、Controller 测试、集成测试 | 后端还要验证 SQL、事务、并发和外部依赖失败 |

最重要的思维转变是：**前端主要描述界面和交互，后端必须对数据、权限、并发、一致性和失败负责。**

## 21. 一页速记

```text
新功能先按 user/order 等业务模块分包，模块内再分 controller/service/mapper。

Controller：薄。接收参数、校验、调用 Service、返回 VO。
Service：业务核心。业务规则、权限、事务、流程编排。
Mapper/Repository：只做数据访问，不写跨表业务流程。
Request：客户端允许传什么。
VO：客户端允许看什么。
DO：数据库里有什么，不直接返回给客户端。
Converter：负责转换，不做业务决策。
Config：放全局配置。
Common：只放真正共享的代码。
Exception：统一异常和稳定错误码。
Test：成功、失败、权限、边界都要覆盖。

不要为了分层而分层，不要把所有代码放进 common/util，不要信任前端。
```

---

本文依据当前项目的 `pom.xml`、现有源码和资源目录整理。其中标注为“推荐”“可选”或“目标示意”的内容并未直接创建或修改到业务代码中。
