CREATE TABLE IF NOT EXISTS `leave_apply` (
  `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  `number` INT NOT NULL COMMENT '员工工号',
  `name` VARCHAR(50) NOT NULL COMMENT '员工姓名',
  `leave_type` VARCHAR(20) NOT NULL COMMENT '请假类型（事假/病假/年假）',
  `start_date` DATE NOT NULL COMMENT '开始日期',
  `end_date` DATE NOT NULL COMMENT '结束日期',
  `days` DECIMAL(5,1) NOT NULL COMMENT '请假天数',
  `reason` TEXT COMMENT '请假原因',
  `status` VARCHAR(20) DEFAULT 'pending' COMMENT '审批状态（pending-待审批/approved-已批准/rejected-已拒绝）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX `idx_number` (`number`),
  INDEX `idx_status` (`status`),
  INDEX `idx_date` (`start_date`, `end_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='请假申请表';