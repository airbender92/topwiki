import React from 'react';
import ReactDOM from 'react-dom/client';
import App from './App';
import { Provider } from 'react-redux';
import store from './store';
import './index.css';

let root = null;

/**
 * 渲染函数
 * @param {Object} props 来自主应用的 props
 */
function render(props = {}) {
  const { container } = props;
  
  root = ReactDOM.createRoot(
    container ? container.querySelector('#root') : document.querySelector('#root')
  );
  
  root.render(
    <React.StrictMode>
      <Provider store={store}>
        <App />
      </Provider>
    </React.StrictMode>
  );
}

/**
 * 独立运行时直接渲染
 * 开发环境允许直接访问，生产环境只允许通过主应用访问
 */
if (!window.__POWERED_BY_QIANKUN__) {
  // 检查是否为生产环境
  const isProduction = process.env.NODE_ENV === 'production'
  
  if (isProduction) {
    // 生产环境：限制直接访问
    const container = document.querySelector('#root')
    if (container) {
      container.innerHTML = `
        <div style="display: flex; height: 100vh; align-items: center; justify-content: center; flex-direction: column;">
          <h1 style="color: #ff4d4f;">403 Forbidden</h1>
          <p style="color: #666;">子应用只能通过主应用访问</p>
          <p style="color: #999; font-size: 14px;">Please access through the main application</p>
        </div>
      `
    }
    console.error('[sub-app-dashboard] Security Error: Sub-app can only be accessed through main app in production')
    throw new Error('Sub-app can only be accessed through main app in production')
  } else {
    // 开发环境：允许直接访问
    render()
  }
}

/**
 * qiankun 生命周期钩子
 */
export async function bootstrap() {
  console.log('[sub-app-dashboard] bootstraped');
}

export async function mount(props) {
  console.log('[sub-app-dashboard] props from main app', props);
  render(props);
  console.log('[sub-app-dashboard] mounted');
}

export async function unmount() {
  if (root) {
    root.unmount();
    root = null;
  }
  console.log('[sub-app-dashboard] unmounted');
}
