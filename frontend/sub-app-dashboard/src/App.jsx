import React from 'react';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import { ConfigProvider } from 'antd';
import zhCN from 'antd/locale/zh_CN';
import Dashboard from './pages/Dashboard';

function App() {
  return (
    <ConfigProvider locale={zhCN}>
      <Router basename={window.__POWERED_BY_QIANKUN__ ? '/sub-app-1' : '/'}>
        <Routes>
          <Route path="/" element={<Dashboard />} />
        </Routes>
      </Router>
    </ConfigProvider>
  );
}

export default App;
