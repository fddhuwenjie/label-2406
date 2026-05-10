# 用户管理系统 (User Management System)

基于 Spring Boot + Vue3 的用户注册登录系统，实现完整的用户认证流程。

## How to Run

### Docker启动（推荐）

```bash
# 克隆项目后，在根目录执行
docker compose up --build -d

# 查看服务状态
docker compose ps

# 查看日志
docker compose logs -f

# 停止服务
docker compose down

# 停止并删除数据卷
docker compose down -v
```

启动后访问：
- 前端页面：http://localhost:8081
- 后端API：http://localhost:8080
- MySQL：localhost:3406

### 本地启动

#### 1. 启动MySQL数据库

```bash
# 使用Docker启动MySQL
docker run -d \
  --name mysql-local \
  -e MYSQL_ROOT_PASSWORD=root123 \
  -e MYSQL_DATABASE=userdb \
  -p 3306:3306 \
  mysql:8.0

# 或使用本地MySQL，创建数据库
mysql -u root -p
CREATE DATABASE userdb;
```

#### 2. 启动后端服务

```bash
cd backend

# 使用Maven运行
mvn spring-boot:run

# 或打包后运行
mvn clean package -DskipTests
java -jar target/user-management-1.0.0.jar
```

#### 3. 启动前端服务

```bash
cd frontend

# 安装依赖
npm install

# 开发模式运行
npm run dev

# 或构建后预览
npm run build
npm run preview
```

## Services

| 服务 | 端口 | 说明 |
|------|------|------|
| Frontend | 8081 | Vue3前端应用 |
| Backend | 8080 | Spring Boot后端API |
| MySQL | 3406 | MySQL数据库 |

### API接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/users/register | 用户注册 |
| POST | /api/users/login | 用户登录 |
| GET | /api/users/{id} | 获取用户信息 |
| GET | /api/users/username/{username} | 根据用户名获取用户 |
| GET | /api/users/health | 健康检查 |

## 测试账号

系统启动后可自行注册账号，或使用以下测试流程：

1. 访问 http://localhost:8081/register
2. 注册新用户：
   - 用户名：testuser
   - 密码：123456
   - 邮箱：test@example.com
3. 登录后查看个人信息页面

## 题目内容

核心任务：基于Maven搭建Spring Boot工程，实现 “用户注册-登录-个人信息展示” 完整流程，集成Spring Web MVC实现RESTful API，要求覆盖环境搭建、注解使用、Starter配置、跨域处理等核心知识点。 
具体要求： 
工程源码（含pom.xml配置、控制器、实体类） 
需“Maven生命周期调用逻辑”“Spring MVC请求流转过程”“跨域配置核心代码解析”； 
运行页面（含注册成功、登录验证、跨域访问测试界面）。


### 核心任务
基于Maven搭建Spring Boot工程，实现 "用户注册-登录-个人信息展示" 完整流程，集成Spring Web MVC实现RESTful API，覆盖环境搭建、注解使用、Starter配置、跨域处理等核心知识点。

### 技术栈
- **后端**：Spring Boot 3.2 + Spring Data JPA + MySQL
- **前端**：Vue3 + Vue Router + Axios + Vite
- **部署**：Docker + Docker Compose

### 项目结构

```
├── backend/                    # Spring Boot后端
│   ├── src/main/java/
│   │   └── com/example/usermanagement/
│   │       ├── config/         # 配置类（跨域配置）
│   │       ├── controller/     # 控制器（RESTful API）
│   │       ├── dto/            # 数据传输对象
│   │       ├── entity/         # JPA实体类
│   │       ├── exception/      # 全局异常处理
│   │       ├── repository/     # 数据访问层
│   │       └── service/        # 业务逻辑层
│   ├── pom.xml                 # Maven配置
│   └── Dockerfile              # 后端Docker配置
├── frontend/                   # Vue3前端
│   ├── src/
│   │   ├── api/                # API请求封装
│   │   ├── router/             # 路由配置
│   │   └── views/              # 页面组件
│   ├── package.json            # npm配置
│   ├── nginx.conf              # Nginx配置
│   └── Dockerfile              # 前端Docker配置
├── docker compose.yml          # Docker编排配置
├── .gitignore                  # Git忽略文件
└── README.md                   # 项目说明
```

### 核心知识点

#### 1. Maven生命周期调用逻辑

```
validate → compile → test → package → verify → install → deploy
```

- `mvn clean`: 清理target目录
- `mvn compile`: 编译源代码
- `mvn package`: 打包成jar
- `mvn spring-boot:run`: 运行Spring Boot应用

#### 2. Spring MVC请求流转过程

```
客户端请求 → DispatcherServlet → HandlerMapping → HandlerAdapter 
    → Controller → Service → Repository → 数据库
    → 返回数据 → HttpMessageConverter → JSON响应
```

#### 3. 跨域配置核心代码解析

```java
@Configuration
public class CorsConfig {
    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        // 允许的来源
        config.addAllowedOriginPattern("*");
        // 允许携带凭证
        config.setAllowCredentials(true);
        // 允许的HTTP方法
        config.addAllowedMethod("*");
        // 允许的请求头
        config.addAllowedHeader("*");
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}
```

### 核心注解说明

| 注解 | 说明 |
|------|------|
| @SpringBootApplication | 组合注解，包含@Configuration、@EnableAutoConfiguration、@ComponentScan |
| @RestController | @Controller + @ResponseBody，返回JSON数据 |
| @RequestMapping | URL映射 |
| @GetMapping/@PostMapping | HTTP方法映射 |
| @RequestBody | 请求体JSON转Java对象 |
| @PathVariable | 获取URL路径参数 |
| @Valid | 触发参数校验 |
| @Entity | JPA实体标识 |
| @Service | 业务逻辑组件 |
| @Repository | 数据访问组件 |
| @Configuration | 配置类标识 |
| @Bean | 注册Spring Bean |

### Docker配置说明

- 使用多阶段构建减小镜像体积
- 基础镜像选用跨平台版本，支持ARM64和AMD64
- 后端使用 `eclipse-temurin:17-jre`
- 前端使用 `node:20-alpine` 构建 + `nginx:alpine` 运行
