-- 百草园测试数据初始化脚本
-- 请在 MySQL 中执行此脚本

-- 先选择数据库（如果不存在先创建）
CREATE DATABASE IF NOT EXISTS baicaoyuan DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE baicaoyuan;

-- 检查 sys_user 表是否存在，如果不存在则创建
CREATE TABLE IF NOT EXISTS sys_user (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  username VARCHAR(50) NOT NULL COMMENT '用户名',
  password VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
  real_name VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
  phone VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  email VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  gender INT DEFAULT NULL COMMENT '性别: 0-未知, 1-男, 2-女',
  avatar VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
  role VARCHAR(20) NOT NULL COMMENT '角色: admin/center_admin/caregiver/elderly/family',
  center_id BIGINT DEFAULT NULL COMMENT '养老中心ID',
  status INT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-正常',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted INT NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
  PRIMARY KEY (id),
  UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

-- 删除可能存在的测试账号
DELETE FROM sys_user WHERE username IN ('123', 'admin', 'caregiver', 'center', 'elderly');

-- 验证删除结果
SELECT '删除后的账号列表:' AS '';
SELECT id, username, real_name, role, status FROM sys_user;
