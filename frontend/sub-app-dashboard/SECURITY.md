# 子应用安全配置说明

## 安全策略

子应用 `sub-app-dashboard` 采用了多层安全防护：

### 1. 应用层防护（已实现）

在子应用入口文件 `src/index.js` 中添加了安全检查：

```javascript
if (!window.__POWERED_BY_QIANKUN__) {
  // 显示 403 页面
  // 抛出错误阻止应用运行
}
```

**效果**：
- ✅ 通过主应用访问：正常加载
- ❌ 直接浏览器访问：显示 403 Forbidden

### 2. Nginx 层防护（可选）

#### 方案 A：在主应用 Nginx 中配置

在主应用的 Nginx 配置中添加：

```nginx
location /sub-app-1 {
    # 检查 Referer
    if ($http_referer !~ ^http://localhost) {
        return 403;
    }
    
    proxy_pass http://localhost:3001;
    # ... 其他配置
}
```

#### 方案 B：单独的子应用 Nginx 配置

```nginx
server {
    listen 8081;
    server_name localhost;
    
    set $allowed_referer "http://localhost:5173";
    
    if ($http_referer !~ ^$allowed_referer) {
        return 403;
    }
    
    location / {
        proxy_pass http://localhost:3001;
        # ... 其他配置
    }
}
```

## 测试方法

### 测试1：通过主应用访问（应该成功）
1. 访问 `http://localhost:5174`
2. 登录
3. 点击侧边栏的"子应用 Dashboard"
4. ✅ 应该正常显示子应用内容

### 测试2：直接访问子应用 URL（应该失败）
1. 直接访问 `http://localhost:3001`
2. 或者 `http://localhost:3001/sub-app-1`
3. ❌ 应该显示 403 Forbidden 或空白页面

### 测试3：通过主应用 Nginx 访问（如果配置了）
1. 访问 `http://localhost/sub-app-1`
2. ✅ 应该正常显示

## 安全最佳实践

1. **始终在应用层检查** `window.__POWERED_BY_QIANKUN__`
2. **在 Nginx 层添加 Referer 检查** 作为额外防护
3. **使用 HTTPS** 生产环境
4. **添加 CSP (Content Security Policy)** 头
5. **定期审查访问日志** 检测异常访问

## 当前配置状态

✅ 应用层防护：已实现
⬜ Nginx 层防护：需要在你的 Nginx 配置中添加

## 修改后的文件

- `src/index.js` - 添加了安全检查
- `nginx.conf` - 子应用 Nginx 配置示例
- `nginx-main-app.conf` - 主应用 Nginx 配置示例
