# Love Nest

Love Nest 是一个面向情侣/亲密关系的回忆记录应用。项目包含一个 Vue 2 前端和一个 Spring Boot 后端，支持记录恋爱瞬间、情书、相册、恋爱地图、心愿清单、时间胶囊、恋爱日记和分享访问。

## 功能概览

- 登录、注册、JWT 鉴权和刷新令牌
- 恋爱瞬间：文字、心情、日期、图片、地点和高德地图坐标
- 恋爱地图：根据带坐标的瞬间展示足迹标记、轨迹线和统计
- 时光轴：按时间浏览瞬间，支持心情和日期筛选
- 情书：创建、查看和秘密信件标识
- 相册：创建相册、上传封面、添加照片和说明
- 心愿清单：待办、进行中、已完成看板
- 时间胶囊：按日期解锁未来内容
- 恋爱日记：日历视图、按日期记录和编辑
- 分享链接：可设置密码和有效期，支持公开只读访问
- 设置：头像、昵称、主题、分享和密码修改

## 技术栈

前端 `loveNest-web`：

- Vue 2.6
- Vue Router 3
- Vuex 3
- Element UI
- Axios
- ECharts / vue-echarts
- 高德地图 JS API Loader

后端 `loveNest-server`：

- Java 17
- Spring Boot 3.2.5
- Spring Security
- MyBatis Plus 3.5.6
- MySQL 8
- JWT
- Lombok

## 目录结构

```text
loveNest
├── loveNest-web              # 前端 Vue 项目
├── loveNest-server           # 后端 Spring Boot 项目
├── uploads                   # 本地上传文件目录，已被 git 忽略
├── logs                      # 本地运行日志目录，已被 git 忽略
├── AGENTS.md                 # 项目协作说明
├── .gitignore
└── README.md
```

## 环境要求

- Node.js 16+，推荐 18+
- npm
- JDK 17
- Maven 3.8+
- MySQL 8+

注意：如果本机默认 `JAVA_HOME` 不是 JDK 17，需要在运行后端前切换到 JDK 17。

Windows PowerShell 示例：

```powershell
$env:JAVA_HOME='D:\javaApps\jdks\jdk-17.0.12'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
```

## 数据库初始化

默认数据库名为 `love_nest`，默认连接信息见：

[application.yml](E:/LIN_MAIN/loveNest/loveNest-server/src/main/resources/application.yml)

默认配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/love_nest?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai&useSSL=false
    username: root
    password: 123456
```

初始化 SQL 位于：

```text
loveNest-server/src/main/resources/db/migration/
```

当前项目没有启用自动迁移工具，首次运行前请按版本顺序手动执行：

```text
V1__init.sql
V2__single_user_refactor.sql
V3__moment_coordinates.sql
```

也可以根据自己的数据库账号修改环境变量：

```powershell
$env:DB_URL='jdbc:mysql://localhost:3306/love_nest?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai&useSSL=false'
$env:DB_USERNAME='root'
$env:DB_PASSWORD='你的密码'
```

## 前端配置

进入前端目录并安装依赖：

```bash
cd loveNest-web
npm install
```

如需使用恋爱地图和地点选择，请在 `loveNest-web/.env.local` 中配置高德地图 Key。不要提交 `.env.local`，它已被 `.gitignore` 忽略。

```text
VUE_APP_AMAP_KEY=你的高德 Web JS API Key
VUE_APP_AMAP_SECURITY_CODE=你的高德安全密钥
```

启动前端：

```bash
npm run serve
```

默认访问地址：

```text
http://localhost:3000
```

前端代理配置位于：

[vue.config.js](E:/LIN_MAIN/loveNest/loveNest-web/vue.config.js)

默认会把 `/api` 和 `/uploads` 转发到后端 `http://localhost:8080`。

## 后端启动

进入后端目录：

```bash
cd loveNest-server
```

运行测试/编译：

```bash
mvn test
```

启动后端：

```bash
mvn spring-boot:run
```

默认后端地址：

```text
http://localhost:8080
```

## 常用命令

前端：

```bash
cd loveNest-web
npm run serve
npm run build
```

后端：

```bash
cd loveNest-server
mvn test
mvn spring-boot:run
```

## 本地上传文件

图片上传默认保存到根目录下的 `uploads/`，通过后端静态资源映射访问：

```text
/uploads/文件名
```

可用环境变量修改上传目录：

```powershell
$env:UPLOAD_PATH='E:\LIN_MAIN\loveNest\uploads'
```

## 跨域配置

后端 CORS 默认允许：

```text
http://localhost:3000
http://127.0.0.1:3000
http://172.18.0.1:3000
```

如需自定义：

```powershell
$env:CORS_ALLOWED_ORIGINS='http://localhost:3000,http://127.0.0.1:3000'
```

修改后需要重启后端。

## 安全说明

- `.env.local`、数据库密码、JWT 密钥、高德安全密钥等本地敏感配置不要提交。
- 生产环境请设置更强的 `JWT_SECRET`。
- 生产环境建议限制高德 Key 的可用域名。
- 上传目录 `uploads/` 是运行时文件，不应进入 Git。
- 日志目录 `logs/` 是运行时文件，不应进入 Git。

## 常见问题

### 前端请求接口 403 或跨域失败

确认后端已重启，并检查 `cors.allowed-origins` 是否包含当前访问地址。例如使用 `http://172.18.0.1:3000` 访问前端时，后端也必须允许这个 origin。

### 后端启动失败，提示 Java 版本不兼容

项目需要 Java 17。请检查：

```bash
java -version
```

并确认 `JAVA_HOME` 指向 JDK 17。

### 提交瞬间时报字段或 JSON 解析错误

确认数据库已经执行到 `V3__moment_coordinates.sql`，并确认前后端都已重启或重新构建。

### 恋爱地图无法显示

检查 `loveNest-web/.env.local` 是否包含：

```text
VUE_APP_AMAP_KEY=
VUE_APP_AMAP_SECURITY_CODE=
```

配置后需要重启前端开发服务。

### 图片无法显示

确认后端运行正常，并检查 `uploads/` 目录是否存在、图片文件是否还在。前端通过 `/uploads/...` 访问图片，开发环境由 `vue.config.js` 代理到后端。

## 开发备注

- 前端 lint 脚本存在，但当前项目未安装 Vue CLI ESLint 插件；如需启用 lint，需要补齐对应依赖。
- 当前 Maven 全局配置可能会输出 `settings.xml` 的警告，但不影响项目编译。
- 数据库迁移 SQL 当前为手动执行模式；如果后续多人协作，建议接入 Flyway 或 Liquibase。
