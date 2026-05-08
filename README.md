# 🏠 智慧租房系统 - Smart Rental System

基于 Spring Boot + Vue3 + Spring AI 构建的现代化租房管理平台，提供移动端H5应用和后台管理系统。

## ✨ 功能特性

### 🏢 移动端功能
- 🏠 **房源浏览** - 支持区域筛选、价格排序、标签筛选
- 🔍 **智能搜索** - 支持关键词搜索和条件筛选
- 💬 **AI智能客服** - 基于阿里云DashScope的智能问答系统
- 📱 **在线预约** - 看房预约功能
- 📋 **合同管理** - 租赁合同查看和管理
- ❤️ **收藏功能** - 收藏喜欢的房源
- 👤 **个人中心** - 用户信息管理

### 🖥️ 后台管理系统
- 📊 **数据统计** - 房源、用户、订单数据统计
- 🏠 **房源管理** - 房源信息的增删改查
- 👥 **用户管理** - 用户信息管理和权限控制
- 📝 **合同管理** - 租赁合同审核和管理
- 📅 **预约管理** - 看房预约审核
- 🔧 **系统设置** - 系统参数配置

### 🤖 AI智能客服功能
- 📚 **知识库问答** - 基于知识库的智能问答
- 💬 **闲聊对话** - 支持自然语言对话
- 🔍 **语义理解** - 智能理解用户意图

## 🛠️ 技术栈

### 后端技术
| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.2.x | 后端框架 |
| Spring AI | 1.0.x | AI集成框架 |
| MyBatis Plus | 3.5.x | ORM框架 |
| Redis | 7.0+ | 缓存服务 |
| RabbitMQ | 3.12+ | 消息队列 |
| MinIO | 8.5+ | 对象存储 |
| JDK | 17 | 编程语言 |

### 前端技术
| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.4.x | 前端框架 |
| TypeScript | 5.4.x | 类型安全 |
| Vite | 5.2.x | 构建工具 |
| Tailwind CSS | 3.4.x | 样式框架 |
| Pinia | 2.1.x | 状态管理 |
| Vue Router | 4.3.x | 路由管理 |

### AI服务
- **阿里云DashScope** - 提供大模型API服务

## 🚀 快速开始

### 环境要求
- JDK 17+
- Node.js 18+
- Maven 3.9+
- Redis 7.0+
- RabbitMQ 3.12+

### 后端启动

```bash
# 进入后端目录
cd backend

# 编译项目
mvn clean package -DskipTests

# 启动移动端服务
java -jar web/web-app/target/web-app-1.0-SNAPSHOT.jar

# 启动后台管理服务
java -jar web/web-admin/target/web-admin-1.0-SNAPSHOT.jar
```

### 前端启动

```bash
# 进入前端目录
cd frontend/rentHouseH5

# 安装依赖
npm install

# 开发模式运行
npm run dev

# 生产构建
npm run build
```

### 环境变量配置

后端需要配置以下环境变量：

```bash
# AI服务配置
export DASHSCOPE_API_KEY=your_api_key

# 数据库配置
export DB_HOST=localhost
export DB_PORT=3306
export DB_NAME=lease_db
export DB_USERNAME=root
export DB_PASSWORD=password
```

## 📁 项目结构

```
lease-project/
├── backend/                           # 后端代码
│   ├── common/                        # 公共模块
│   │   ├── src/main/java/com/atguigu/lease/common/
│   │   │   ├── cache/                 # 缓存配置
│   │   │   ├── config/                # 配置类
│   │   │   ├── exception/             # 异常处理
│   │   │   ├── login/                 # 登录相关
│   │   │   ├── minio/                 # MinIO配置
│   │   │   ├── mybatisplus/           # MyBatis配置
│   │   │   ├── redis/                 # Redis配置
│   │   │   ├── result/                # 返回结果封装
│   │   │   └── utils/                 # 工具类
│   │   └── pom.xml
│   ├── model/                         # 数据模型
│   │   ├── src/main/java/com/atguigu/lease/model/
│   │   │   ├── dto/                   # 数据传输对象
│   │   │   ├── entity/                # 实体类
│   │   │   └── enums/                 # 枚举类
│   │   └── pom.xml
│   ├── web/                           # Web模块
│   │   ├── web-admin/                 # 后台管理API
│   │   ├── web-app/                   # 移动端API
│   │   └── pom.xml
│   └── pom.xml
├── frontend/                          # 前端代码
│   └── rentHouseH5/                   # 移动端H5应用
│       ├── src/
│       │   ├── api/                   # API接口
│       │   ├── components/            # 组件
│       │   ├── hooks/                 # 自定义hooks
│       │   ├── router/                # 路由配置
│       │   ├── store/                 # 状态管理
│       │   ├── views/                 # 页面视图
│       │   └── utils/                 # 工具函数
│       └── package.json
├── docs/                              # 文档目录
├── .gitignore
├── LICENSE
└── README.md
```

## 🎨 界面预览

### 移动端界面
- 首页 - 房源列表展示
- 搜索页 - 条件筛选搜索
- 详情页 - 房源详情展示
- AI客服 - 智能问答界面
- 个人中心 - 用户信息管理

### 后台管理界面
- 仪表盘 - 数据统计展示
- 房源管理 - 房源CRUD操作
- 用户管理 - 用户信息管理
- 订单管理 - 订单状态管理

## 🔧 API接口文档

### 移动端API
| 接口 | 方法 | 说明 |
|------|------|------|
| `/app/room/list` | GET | 获取房源列表 |
| `/app/room/detail/{id}` | GET | 获取房源详情 |
| `/app/user/login` | POST | 用户登录 |
| `/app/ai/ragChat` | GET | AI智能问答 |
| `/app/appointment/create` | POST | 创建预约 |

### 后台管理API
| 接口 | 方法 | 说明 |
|------|------|------|
| `/admin/room/list` | GET | 获取房源列表 |
| `/admin/room/save` | POST | 保存房源 |
| `/admin/user/list` | GET | 获取用户列表 |
| `/admin/order/list` | GET | 获取订单列表 |

## 🤝 贡献指南

欢迎提交Issue和PR！

### 开发流程
1. Fork仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 创建Pull Request

### 代码规范
- Java代码遵循阿里巴巴Java开发规范
- TypeScript代码遵循ESLint规则
- 提交信息遵循Conventional Commits规范

## 📄 许可证

MIT License - 详见 [LICENSE](LICENSE) 文件

## 📧 联系方式

如有问题或建议，欢迎通过以下方式联系：
- Email: your.email@example.com
- GitHub Issues: [提交问题](https://github.com/yourusername/lease-project/issues)

---

⭐ 如果这个项目对你有帮助，请给个Star！
