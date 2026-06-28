# Spring + Spring MVC User CRUD 项目复盘文档

## 1. 项目目标

本项目从 0 开始使用传统 Spring + Spring MVC + MyBatis 实现一个用户管理系统，不使用 Spring Boot。

目标不是只完成 CRUD，而是理解 Spring Boot 背后隐藏的基础设施：

- Servlet 容器如何启动 Web 项目
- `web.xml` 如何注册 `DispatcherServlet`
- Spring 根容器和 Spring MVC 子容器如何分工
- Controller、Service、Mapper 如何分层
- MyBatis 如何把接口方法绑定到 XML SQL
- `@Transactional` 如何依赖事务管理器生效
- JSON 请求和响应如何由 Jackson 处理

技术栈：

- Java 8
- Maven
- Spring Framework 5.x
- Spring MVC
- MyBatis
- MySQL
- Jetty Maven Plugin

## 2. 项目结构

核心目录如下：

```text
spring-mvc-user-management
├── pom.xml
├── src
│   └── main
│       ├── java
│       │   └── com
│       │       └── example
│       │           ├── common
│       │           ├── controller
│       │           ├── entity
│       │           ├── mapper
│       │           └── service
│       ├── resources
│       │   ├── applicationContext.xml
│       │   ├── spring-mvc.xml
│       │   ├── jdbc.properties
│       │   └── mapper
│       │       └── UserMapper.xml
│       └── webapp
│           ├── index.jsp
│           └── WEB-INF
│               └── web.xml
```

注意：

- Java 代码放在 `src/main/java`
- Spring/MyBatis 配置放在 `src/main/resources`
- Web 入口配置放在 `src/main/webapp/WEB-INF/web.xml`
- MyBatis XML 映射文件放在 `src/main/resources/mapper`

## 3. 开发流程

### 3.1 创建 Maven Web 项目

在 IDEA 中创建 Maven Web 项目，选择：

```text
org.apache.maven.archetypes:maven-archetype-webapp
```

正确项目应包含：

```text
src/main/webapp
src/main/webapp/WEB-INF/web.xml
pom.xml
```

如果缺少源码目录，需要手动创建：

```text
src/main/java
src/main/resources
```

### 3.2 配置 Maven 依赖

`pom.xml` 中加入：

- `spring-context`
- `spring-webmvc`
- `spring-jdbc`
- `mybatis`
- `mybatis-spring`
- `mysql-connector-j`
- `HikariCP`
- `jackson-databind`
- `javax.servlet-api`
- `validation-api`
- `hibernate-validator`
- `junit`
- `jetty-maven-plugin`

普通 Maven 项目没有 Spring Boot 的版本管理能力，所以依赖和插件通常都要显式写版本。

### 3.3 配置 Web 入口

在 `web.xml` 中完成三件事：

- 通过 `ContextLoaderListener` 启动 Spring 根容器
- 通过 `DispatcherServlet` 启动 Spring MVC 子容器
- 通过 `CharacterEncodingFilter` 处理请求编码

请求链路：

```text
浏览器 / Postman
  ↓
Jetty
  ↓
web.xml
  ↓
DispatcherServlet
  ↓
Controller
```

### 3.4 配置 Spring 根容器

`applicationContext.xml` 负责非 Web 层组件：

- 读取 `jdbc.properties`
- 扫描 Service 等组件
- 配置 Hikari 数据源
- 配置 MyBatis `SqlSessionFactory`
- 扫描 Mapper 接口
- 配置事务管理器
- 开启 `@Transactional`

根容器主要管理：

```text
Service
Mapper
DataSource
SqlSessionFactory
TransactionManager
```

### 3.5 配置 Spring MVC 子容器

`spring-mvc.xml` 负责 Web 层：

- 扫描 Controller
- 开启 Spring MVC 注解驱动
- 配置 JSON 请求和响应转换
- 放行静态资源

MVC 子容器主要管理：

```text
Controller
HandlerMapping
HandlerAdapter
HttpMessageConverter
```

### 3.6 创建数据库表

MySQL 建库建表：

```sql
CREATE DATABASE IF NOT EXISTS user_crud
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE user_crud;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL,
    phone VARCHAR(30),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_users_username (username)
);
```

`jdbc.properties` 中配置连接信息：

```properties
jdbc.driver=com.mysql.cj.jdbc.Driver
jdbc.url=jdbc:mysql://localhost:3306/user_crud?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false
jdbc.username=root
jdbc.password=你的密码
```

### 3.7 编写分层代码

项目采用经典三层结构：

```text
Controller -> Service -> Mapper -> MySQL
```

主要类：

- `User`：用户实体
- `UserMapper`：MyBatis Mapper 接口
- `UserMapper.xml`：SQL 映射文件
- `UserService`：业务接口
- `UserServiceImpl`：业务实现和事务控制
- `UserController`：REST API 入口
- `Result`：统一响应对象
- `PageResult`：分页响应对象
- `GlobalExceptionHandler`：统一异常处理

### 3.8 实现 REST API

接口列表：

```text
POST   /api/users
GET    /api/users/{id}
GET    /api/users?page=1&pageSize=10&keyword=alice
PUT    /api/users/{id}
PATCH  /api/users/{id}/status?status=DISABLED
DELETE /api/users/{id}
```

统一响应格式：

```json
{
  "code": 0,
  "message": "success",
  "data": {}
}
```

失败响应：

```json
{
  "code": 1,
  "message": "错误原因",
  "data": null
}
```

## 4. 开发中遇到的问题和解决方式

### 4.1 创建项目时目录结构不对

现象：

```text
src/main/resources/archetype-resources
META-INF/maven
```

原因：

选错了 Maven Archetype，创建成了“用于生成 Archetype 的项目”。

解决：

重新创建项目，选择：

```text
org.apache.maven.archetypes:maven-archetype-webapp
```

正确项目应出现：

```text
src/main/webapp
src/main/webapp/WEB-INF/web.xml
```

### 4.2 Maven 依赖或插件无法解析

现象：

```text
找不到依赖项
找不到插件
```

原因和解决：

- MySQL 驱动依赖坐标旧或缺少版本
- `maven-compiler-plugin` 的 `groupId` 拼写错误
- Maven 仓库或镜像配置问题

MySQL 驱动应使用：

```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>8.4.0</version>
</dependency>
```

编译插件应使用：

```xml
<groupId>org.apache.maven.plugins</groupId>
<artifactId>maven-compiler-plugin</artifactId>
```

### 4.3 Spring XML 命名空间错误

现象：

```text
元素 "context:component-scan" 的前缀 "context" 未绑定
```

原因：

XML 中使用了 `context:` 标签，但根节点没有声明命名空间。

解决：

在 `<beans>` 上声明：

```xml
xmlns:context="http://www.springframework.org/schema/context"
```

并在 `xsi:schemaLocation` 中加入：

```xml
http://www.springframework.org/schema/context http://www.springframework.org/schema/context/spring-context.xsd
```

### 4.4 Controller 找不到 UserService

现象：

```text
No qualifying bean of type 'com.example.service.UserService' available
```

原因：

Spring 容器中没有注册 `UserServiceImpl`。

排查点：

- `UserServiceImpl` 是否加了 `@Service`
- 包名是否在 `com.example` 下
- `applicationContext.xml` 是否扫描了 `com.example`

正确写法：

```java
@Service
public class UserServiceImpl implements UserService {
}
```

### 4.5 MyBatis 找不到 SQL 绑定

现象：

```text
Invalid bound statement (not found): com.example.mapper.UserMapper.selectById
```

原因：

`UserMapper` 接口被扫描到了，但 `UserMapper.xml` 没有被 MyBatis 加载。

本项目中实际原因：

`UserMapper.xml` 被错误放在：

```text
src/main/java/com/example/mapper/UserMapper.xml
```

但配置中写的是：

```xml
<property name="mapperLocations" value="classpath*:mapper/*.xml"/>
```

所以正确位置应该是：

```text
src/main/resources/mapper/UserMapper.xml
```

移动后执行：

```bash
mvn clean compile
```

确认生成：

```text
target/classes/mapper/UserMapper.xml
```

### 4.6 INSERT SQL 语法错误

现象：

```text
SQLSyntaxErrorException
insert info users ...
```

原因：

SQL 写错：

```sql
insert info users
```

应为：

```sql
INSERT INTO users
```

同时参数中多写了一个 `}`：

```xml
#{status}}
```

应改为：

```xml
#{status}
```

正确写法：

```xml
<insert id="insert" parameterType="User" useGeneratedKeys="true" keyProperty="id">
    INSERT INTO users (username, email, phone, status)
    VALUES (#{username}, #{email}, #{phone}, #{status})
</insert>
```

### 4.7 LocalDateTime 无法返回 JSON

现象：

```text
Java 8 date/time type java.time.LocalDateTime not supported by default
```

原因：

Jackson 默认不支持 Java 8 的 `LocalDateTime`。

可选解决方案：

- 引入 `jackson-datatype-jsr310`
- 在 Spring MVC 中配置 `JavaTimeModule`
- 或者将实体中的时间字段改为 `java.sql.Timestamp`

本项目为了减少配置复杂度，采用：

```java
private Timestamp createdAt;
private Timestamp updatedAt;
```

数据库中仍然存储为：

```text
DATETIME
```

`Timestamp` 只是 Java/JDBC 读取数据库时间后的对象类型。

### 4.8 UPDATE 请求 JSON 格式错误

现象：

```text
JsonParseException: Unexpected character ('}')
```

原因：

请求体 JSON 格式错误，例如多了逗号或多了 `}`。

正确请求体：

```json
{
  "email": "alice.new@example.com",
  "phone": "13800000002"
}
```

### 4.9 UPDATE SQL 少逗号

现象：

```text
near 'phone = ... updated_at = NOW()'
```

原因：

`UPDATE SET` 多个字段之间少了逗号。

错误写法：

```sql
UPDATE users
SET email = #{email}
    phone = #{phone}
    updated_at = NOW()
WHERE id = #{id}
```

正确写法：

```xml
<update id="update" parameterType="User">
    UPDATE users
    SET email = #{email},
        phone = #{phone},
        updated_at = NOW()
    WHERE id = #{id}
</update>
```

`updateStatus` 同理：

```xml
<update id="updateStatus">
    UPDATE users
    SET status = #{status},
        updated_at = NOW()
    WHERE id = #{id}
</update>
```

### 4.10 UPDATE 时 id 为 null

现象：

```text
where id = null
```

原因：

请求路径中的 id：

```text
PUT /api/users/2
```

没有自动进入请求体对象 `User`。

如果 Controller 接收：

```java
public Result<User> update(@PathVariable Long id, @RequestBody User user)
```

那么 `id` 来自 URL，`user` 来自 JSON 请求体。请求体中不传 `id` 时，`user.getId()` 就是 `null`。

解决：

在 Service 中把路径 id 设置回实体对象：

```java
@Override
@Transactional
public User update(Long id, User user) {
    getById(id);
    user.setId(id);
    userMapper.update(user);
    return userMapper.selectById(id);
}
```

更稳的写法是先查旧数据，再覆盖允许修改的字段：

```java
@Override
@Transactional
public User update(Long id, User user) {
    User oldUser = getById(id);
    oldUser.setEmail(user.getEmail());
    oldUser.setPhone(user.getPhone());
    userMapper.update(oldUser);
    return userMapper.selectById(id);
}
```

### 4.11 MyBatis 单参数对象为什么不用 @Param

`UserMapper.update` 的定义：

```java
int update(User user);
```

因为只有一个 Java Bean 参数，所以 XML 中可以直接写属性名：

```xml
#{email}
#{phone}
#{id}
```

MyBatis 会从：

```java
user.getEmail()
user.getPhone()
user.getId()
```

中取值。

多个参数时建议使用 `@Param`：

```java
int updateStatus(@Param("id") Long id,
                 @Param("status") String status);
```

如果单个对象也加 `@Param("user")`，XML 就要写：

```xml
#{user.email}
#{user.phone}
#{user.id}
```

### 4.12 分页参数命名不一致

问题点：

Mapper 接口中参数名如果写：

```java
@Param("pageNum") int pageNum
```

但 XML 中使用：

```xml
LIMIT #{offset}, #{pageSize}
```

就会参数对不上。

应保持一致：

```java
List<User> selectPage(@Param("keyword") String keyword,
                      @Param("offset") int offset,
                      @Param("pageSize") int pageSize);
```

XML：

```xml
ORDER BY id DESC
LIMIT #{offset}, #{pageSize}
```

## 5. 最终接口测试结果

项目最终通过以下接口测试：

```text
POST   /api/users
GET    /api/users/{id}
GET    /api/users?page=1&pageSize=10
GET    /api/users?page=1&pageSize=10&keyword=alice
PUT    /api/users/{id}
PATCH  /api/users/{id}/status?status=DISABLED
DELETE /api/users/{id}
```

说明完整链路已经跑通：

```text
HTTP 请求
  ↓
DispatcherServlet
  ↓
UserController
  ↓
UserServiceImpl
  ↓
UserMapper 代理对象
  ↓
UserMapper.xml
  ↓
MySQL
  ↓
Result JSON 响应
```

## 6. 和 Spring Boot 的对应关系

本项目中手写的内容，在 Spring Boot 中通常由自动配置完成：

| 本项目手写内容 | Spring Boot 中的对应能力 |
| --- | --- |
| `web.xml` | 内嵌 Servlet 容器自动注册 |
| `DispatcherServlet` | `DispatcherServletAutoConfiguration` |
| `spring-mvc.xml` | `WebMvcAutoConfiguration` |
| `applicationContext.xml` | `@SpringBootApplication` + 自动配置 |
| `DataSource` | `DataSourceAutoConfiguration` |
| `SqlSessionFactory` | MyBatis Starter 自动配置 |
| `MapperScannerConfigurer` | `@MapperScan` 或 Starter 自动扫描 |
| `TransactionManager` | `TransactionAutoConfiguration` |
| Jackson JSON 转换 | `JacksonAutoConfiguration` |

通过这个项目可以看到：Spring Boot 并不是替代 Spring，而是把传统 Spring 项目中的大量固定配置自动化了。

## 7. 常用启动和验证命令

编译：

```bash
mvn clean compile
```

启动：

```bash
mvn jetty:run
```

健康检查：

```text
http://localhost:8080/api/health
```

分页查询：

```text
http://localhost:8080/api/users?page=1&pageSize=10
```

## 8. 复盘重点

这个项目最值得记住的点：

- 传统 Spring MVC 项目的入口是 `web.xml`
- `DispatcherServlet` 是 Spring MVC 的请求入口
- 根容器和 MVC 子容器职责不同
- Mapper 接口没有实现类，运行时由 MyBatis 生成代理
- `UserMapper.xml` 的 `namespace` 必须等于 Mapper 接口全限定名
- XML 的 SQL `id` 必须等于 Mapper 接口方法名
- `src/main/resources` 下的文件会复制到 `target/classes`
- Jetty 实际运行时读取的是 `target/classes` 和 `src/main/webapp`
- 修改 XML 后要重新 `mvn clean compile`
- 单个 Java Bean 参数可以直接用 `#{属性名}`
- 多个参数建议用 `@Param`
- URL 路径参数不会自动进入 `@RequestBody` 对象
- SQL 语法错误要看日志中打印出的实际 SQL

