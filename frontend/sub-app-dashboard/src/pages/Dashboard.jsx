import React, { useEffect, useState } from 'react';
import { useSelector, useDispatch } from 'react-redux';
import { Card, Row, Col, Statistic, Spin, Alert } from 'antd';
import {
  UserOutlined,
  SafetyCertificateOutlined,
  LockOutlined,
  ProjectOutlined
} from '@ant-design/icons';
import { setStats, setLoading } from '../store/slices/dashboardSlice';

const Dashboard = () => {
  const dispatch = useDispatch();
  const { stats, loading } = useSelector((state) => state.dashboard);
  const [error, setError] = useState(null);

  useEffect(() => {
    const fetchStats = async () => {
      dispatch(setLoading(true));
      try {
        // 模拟数据，实际项目中应该从 API 获取
        const mockStats = {
          totalUsers: 150,
          totalRoles: 8,
          totalPermissions: 25,
          totalProjects: 12
        };
        dispatch(setStats(mockStats));
        setError(null);
      } catch (err) {
        setError('获取统计数据失败');
      } finally {
        dispatch(setLoading(false));
      }
    };

    fetchStats();
  }, [dispatch]);

  if (loading) {
    return (
      <div style={{ textAlign: 'center', padding: '100px' }}>
        <Spin size="large" />
      </div>
    );
  }

  if (error) {
    return (
      <Alert
        message="错误"
        description={error}
        type="error"
        showIcon
        style={{ margin: '20px' }}
      />
    );
  }

  return (
    <div style={{ padding: '24px' }}>
      <h1 style={{ marginBottom: '24px', fontSize: '28px' }}>Dashboard</h1>
      
      <Row gutter={[16, 16]}>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic
              title="总用户数"
              value={stats.totalUsers}
              prefix={<UserOutlined />}
              valueStyle={{ color: '#1890ff' }}
            />
          </Card>
        </Col>
        
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic
              title="总角色数"
              value={stats.totalRoles}
              prefix={<SafetyCertificateOutlined />}
              valueStyle={{ color: '#52c41a' }}
            />
          </Card>
        </Col>
        
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic
              title="总权限数"
              value={stats.totalPermissions}
              prefix={<LockOutlined />}
              valueStyle={{ color: '#faad14' }}
            />
          </Card>
        </Col>
        
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic
              title="总项目数"
              value={stats.totalProjects}
              prefix={<ProjectOutlined />}
              valueStyle={{ color: '#722ed1' }}
            />
          </Card>
        </Col>
      </Row>

      <Row gutter={[16, 16]} style={{ marginTop: '24px' }}>
        <Col span={24}>
          <Card title="系统信息" style={{ minHeight: '300px' }}>
            <div style={{ padding: '20px 0' }}>
              <h3>欢迎使用 TopWiki 统一认证平台</h3>
              <p style={{ marginTop: '16px', color: '#666' }}>
                本平台提供统一的用户认证和授权服务，支持多子应用的微前端架构。
              </p>
              <ul style={{ marginTop: '16px', lineHeight: '2' }}>
                <li>用户管理：支持用户的创建、编辑、删除和查询</li>
                <li>角色管理：支持角色的创建、编辑、删除和权限分配</li>
                <li>权限管理：支持权限的树形管理和按钮级权限控制</li>
                <li>项目管理：支持子应用的动态注册和加载</li>
              </ul>
            </div>
          </Card>
        </Col>
      </Row>
    </div>
  );
};

export default Dashboard;
