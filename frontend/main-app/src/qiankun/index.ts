import { registerMicroApps, start, initGlobalState } from 'qiankun'
import type { MicroAppStateActions } from 'qiankun'
import { projectApi } from '@/api/project'

// 初始化全局状态
const initState = {
  userInfo: null
}

const actions: MicroAppStateActions = initGlobalState(initState)

// 注册的子应用列表
const microApps = [
  {
    name: 'sub-app-dashboard',
    entry: '//localhost:3001',
    container: '#sub-app-container',
    activeRule: '/sub-app-1',
    props: {
      actions
    }
  }
]

// 动态注册子应用
const registerSubApps = async () => {
  try {
    const response = await projectApi.getAllEnabledProjects()
    const projects = response.data.data
    
    const dynamicApps = projects.map((project: any) => ({
      name: project.code,
      entry: project.subAppEntry,
      container: '#sub-app-container',
      activeRule: project.activeRule,
      props: {
        actions
      }
    }))
    
    // 合并静态配置和动态配置的子应用
    registerMicroApps([...microApps, ...dynamicApps])
    console.log('Sub apps registered:', [...microApps, ...dynamicApps])
  } catch (error) {
    console.error('Failed to register sub apps:', error)
    // 如果获取项目失败，至少注册静态配置的子应用
    registerMicroApps(microApps)
    console.log('Sub apps registered with static config:', microApps)
  }
}

// 注册并启动 qiankun
const initQiankun = async () => {
  await registerSubApps()
  
  // 启动 qiankun
  start({
    sandbox: {
      strictStyleIsolation: true
    }
  })
}

initQiankun()

export { actions, registerSubApps }
