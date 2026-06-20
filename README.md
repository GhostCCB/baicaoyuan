# 百草园社区老年人活动中心

百草园是一个面向养老院多角色协作的 Web 系统 Demo，覆盖家属、护工、老人、机构管理者、系统管理员五类角色。当前重点是把“真实养老业务流程”跑通：老人档案、健康数据、活动、排班任务、家属留言、预警、公告、实时通知和 AI 预留位。

真实 OpenAPI / AI API key / prompt 接入暂缓，当前 AI 报告、排班建议、任务建议均为 demo 规则生成，后续可替换为真实模型服务。

## 技术栈

- 前端：Vue 3、Vite、Pinia、Vue Router、Element Plus、ECharts、SockJS/STOMP。
- 后端：Spring Boot 3.4、Spring Security、JWT、MyBatis-Plus、Flyway、WebSocket/STOMP。
- 数据库：本地 Demo 使用 H2 内存库；开发/生产使用 MySQL + Flyway。
- 其他：Redis、RabbitMQ、MinIO 已保留配置，其中 Demo 主流程不依赖真实外部服务。

## 快速启动 Demo

推荐用 Demo profile 启动，不需要本地 MySQL。

```bash
# 终端 1：启动后端 H2 Demo
./scripts/start-demo.sh

# 终端 2：启动前端
./scripts/start-frontend.sh
```

默认访问：

- 前端：`http://localhost:5173`
- 后端：`http://localhost:8080`
- H2 控制台：`http://localhost:8080/h2-console`
- API 文档：`http://localhost:8080/doc.html`

前端开发代理会把 `/api` 转发到 `http://localhost:8080`。

## 演示账号

| 角色 | 账号 / 密码 | 登录入口 | 登录后入口 |
| --- | --- | --- | --- |
| 系统管理员 | `admin / admin123` | 管理员 | `/admin/system` |
| 机构管理者 | `center / center123` | 管理员 | `/admin/management` |
| 护工张三 | `caregiver / caregiver123` | 护工 | `/caregiver` |
| 护工赵六 | `caregiver2 / caregiver123` | 护工 | `/caregiver` |
| 家属 | `123 / 123` | 家属 | `/family` |
| 老人 | `elderly / elderly123` | 老人 | `/elderly` |

完整演示步骤见 [演示流程.md](./演示流程.md)。

## 常用命令

前端：

```bash
cd frontend
npm install
npm run dev
npm test
npm run test:demo
npm run build
npm audit
```

后端：

```bash
cd backend
./mvnw test
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

容器化：

```bash
# H2 Demo，一键拉起前后端
docker compose -f docker-compose.demo.yml up --build

# 完整开发栈：MySQL / Redis / RabbitMQ / MinIO / 后端 / 前端
docker compose up --build
```

当前本机已完成 compose YAML 结构校验；如果本地未安装 Docker，需要在装有 Docker Desktop/Engine 的环境中执行上述容器命令。

## 目录结构

```text
.
├── backend/                 # Spring Boot 后端
├── frontend/                # Vue 3 前端
├── docker-compose.yml        # 完整开发栈容器编排
├── docker-compose.demo.yml   # H2 Demo 容器编排
├── docs/                    # 部署、迁移、实时通知等技术文档
├── scripts/                 # 本地启动脚本
├── 演示流程.md               # 五类角色 Demo 验收流程
└── 项目开发优先级清单.md       # 当前完成度与后续优先级
```

## 已完成的核心模块

- 五类角色登录、路由守卫和独立工作区。
- 家属账号公开注册；护工、老人、机构管理者、系统管理员账号由后台开通。
- 家属端健康、活动、报告、消息、公告。
- 护工端服务老人、健康监控、任务、排班打卡、家属联系、公告。
- 机构管理者老人档案、人员、排班任务、活动、家属留言、预警、公告。
- 系统管理员机构、账号、业务只读、系统健康、操作日志、基础配置。
- 老人端基础框架、健康、活动协助、联系护工、一键求助、适老化开关。
- WebSocket/STOMP 演示级实时通知：健康预警、护工任务变化、家属留言回复。
- Flyway 数据库迁移、H2 Demo seed、MySQL baseline。
- 最新门禁：前端 `npm test` 133 项、`npm run test:demo` 15 项、`npm run build` 成功、`npm audit` 0 vulnerabilities；后端全量 `./mvnw test` 126 项通过，`./mvnw clean package -DskipTests` 成功，`./scripts/start-demo.sh` 启动后五角色核心接口 smoke 与家属注册 smoke 全部通过。开发服务器已修复 SockJS/Vite `globalThis` 兼容问题。

## 文档入口

- [项目开发优先级清单.md](./项目开发优先级清单.md)：当前完成情况和后续优先级。
- [docs/部署与协作说明.md](./docs/部署与协作说明.md)：环境、协作、最终上传前检查。
- [docs/数据库迁移与回滚手册.md](./docs/数据库迁移与回滚手册.md)：生产数据库迁移和回滚。
- [docs/实时通知说明.md](./docs/实时通知说明.md)：WebSocket topic、事件格式、前后端接入点。

## 协作注意事项

- 当前阶段先完成除真实 OpenAPI/AI 接入外的项目功能，不急于上传 Git。
- 后续统一上传私有仓库前，需要先确认大视频资源处理方式，避免再次卡在 Git/LFS。
- 首页、宣传页、活动页等视觉细节可由前端 UI 协作者继续处理；业务流程和接口契约以当前后端、测试和优先级清单为准。
- 真实 AI API key、prompt、安全话术由后续收尾阶段统一接入。
