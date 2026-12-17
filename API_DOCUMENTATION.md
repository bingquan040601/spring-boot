# 接口文档使用说明

项目使用 **Springdoc OpenAPI**，启动应用后会扫描 Controller 并自动生成接口文档，不需要再手工维护一份静态接口清单。

## 前端访问地址

启动项目后访问：

- 可视化文档及在线调试：<http://localhost:8080/swagger-ui.html>
- OpenAPI JSON：<http://localhost:8080/v3/api-docs>

前端可以使用 JSON 地址配合代码生成工具生成 TypeScript 类型或请求客户端。

## 新增接口时怎么写

Spring MVC 的 `@GetMapping`、`@PostMapping`、`@RequestMapping`、方法参数和返回值会被自动识别。为了让前端看得更清楚，建议补充以下注解：

```java
@Tag(name = "用户管理", description = "用户相关接口")
@RestController
@RequestMapping("/users")
public class UserController {

    @Operation(summary = "根据 ID 查询用户")
    @GetMapping("/{id}")
    public User getUser(
            @Parameter(description = "用户 ID", example = "1")
            @PathVariable Long id) {
        return new User();
    }
}
```

实体字段使用 `@Schema` 补充含义和示例：

```java
@Schema(description = "用户信息")
public class User {

    @Schema(description = "用户名称", example = "张三")
    private String name;
}
```

常用注解：

| 注解 | 用途 |
| --- | --- |
| `@Tag` | 对一组 Controller 接口分类 |
| `@Operation` | 描述单个接口的功能 |
| `@Parameter` | 描述路径参数、请求参数 |
| `@Schema` | 描述实体和字段 |
| `@Hidden` | 不展示非接口方法或内部接口 |

## 发布到生产环境

生产环境如果不希望公开接口文档，可以在生产配置中关闭：

```properties
springdoc.api-docs.enabled=false
springdoc.swagger-ui.enabled=false
```