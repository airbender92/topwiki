# Sub App Dashboard

这是一个基于 React + Redux + Ant Design 的子应用，用于展示 Dashboard 模块。

## 技术栈

- React 18
- Redux Toolkit
- React Router DOM 6
- Ant Design 5
- qiankun 2

## 安装依赖

由于网络问题，请使用以下命令安装依赖：

```bash
npm install --registry=https://registry.npmmirror.com
```

或者使用 yarn：

```bash
yarn install
```

## 开发模式

启动开发服务器：

```bash
npm run dev
```

服务将运行在 http://localhost:3001/

## 生产构建

构建生产版本：

```bash
npm run build
```

## 与主应用集成

该子应用已配置为 qiankun 子应用，可以被主应用动态加载。

在主应用中注册该子应用：

```javascript
registerMicroApps([
  {
    name: 'sub-app-dashboard',
    entry: '//localhost:3001',
    container: '#sub-app-container',
    activeRule: '/sub-app-1'
  }
])
```

## 项目结构

```
sub-app-dashboard/
├── public/
│   └── index.html
├── src/
│   ├── pages/
│   │   └── Dashboard.jsx
│   ├── store/
│   │   ├── slices/
│   │   │   └── dashboardSlice.js
│   │   └── index.js
│   ├── App.jsx
│   ├── index.js
│   └── index.css
├── webpack.common.js
├── webpack.dev.js
├── webpack.prod.js
└── package.json
```
