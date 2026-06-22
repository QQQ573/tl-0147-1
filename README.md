# 大图分月贴补钻订阅系统

材料商推出大图分月贴、缺钻自动补寄服务系统。

## 技术栈
- **后端**: Spring Boot 3 + JPA + MySQL + iText 7
- **前端**: Svelte 5 + Vite
- **部署**: Docker Compose

## 快速启动

```bash
docker-compose up -d
```

访问地址:
- 前端: http://localhost:5173
- 后端 API: http://localhost:8080/api
- 接口文档: http://localhost:8080/swagger-ui.html

## 项目结构
```
.
├── backend/          # Spring Boot 后端
├── frontend/         # Svelte 前端
├── docs/             # 接口文档与 PDF 字段说明
└── docker-compose.yml
```
