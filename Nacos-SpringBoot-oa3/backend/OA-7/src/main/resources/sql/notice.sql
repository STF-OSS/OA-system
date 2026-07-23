CREATE TABLE IF NOT EXISTS `sys_notice` (
  `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  `title` VARCHAR(200) NOT NULL COMMENT '公告标题',
  `content` TEXT NOT NULL COMMENT '公告内容',
  `type` VARCHAR(20) DEFAULT 'normal' COMMENT '公告类型（normal-普通/important-重要/urgent-紧急）',
  `status` VARCHAR(20) DEFAULT 'draft' COMMENT '状态（draft-草稿/published-已发布/expired-已过期）',
  `publish_time` DATETIME COMMENT '发布时间',
  `expire_time` DATETIME COMMENT '过期时间',
  `creator` VARCHAR(50) COMMENT '创建人',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX `idx_status` (`status`),
  INDEX `idx_publish_time` (`publish_time`),
  INDEX `idx_expire_time` (`expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告主表';

CREATE TABLE IF NOT EXISTS `sys_notice_target` (
  `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  `notice_id` INT NOT NULL COMMENT '公告ID',
  `target_type` VARCHAR(20) NOT NULL COMMENT '目标类型（all-全体/emp-单个员工/dept-部门）',
  `target_id` VARCHAR(100) COMMENT '目标ID（员工工号或部门ID）',
  `target_name` VARCHAR(100) COMMENT '目标名称（员工姓名或部门名称）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX `idx_notice_id` (`notice_id`),
  INDEX `idx_target` (`target_type`, `target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告目标关联表';

CREATE TABLE IF NOT EXISTS `sys_notice_read` (
  `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  `notice_id` INT NOT NULL COMMENT '公告ID',
  `emp_number` INT NOT NULL COMMENT '员工工号',
  `read_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '阅读时间',
  INDEX `idx_notice_emp` (`notice_id`, `emp_number`),
  INDEX `idx_emp_number` (`emp_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告阅读记录表';
