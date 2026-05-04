-- 社区垃圾分类积分管理系统数据库初始化脚本
-- MySQL 8.x

-- 创建数据库
CREATE DATABASE IF NOT EXISTS waste_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE waste_management;

-- ============================================
-- 社区表
-- ============================================
CREATE TABLE IF NOT EXISTS community (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '社区名称',
    address VARCHAR(255) COMMENT '地址',
    building_count INT DEFAULT 0 COMMENT '楼栋数量',
    resident_count INT DEFAULT 0 COMMENT '居民户数',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社区表';

-- ============================================
-- 居民表
-- ============================================
CREATE TABLE IF NOT EXISTS resident (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    phone VARCHAR(20) NOT NULL COMMENT '手机号',
    password VARCHAR(255) COMMENT '密码（加密）',
    community_id BIGINT NOT NULL COMMENT '社区ID',
    building_id INT COMMENT '楼栋号',
    unit_no INT COMMENT '单元号',
    household_id VARCHAR(50) COMMENT '户号',
    member_count INT DEFAULT 1 COMMENT '家庭成员数',
    points_balance INT DEFAULT 0 COMMENT '积分余额',
    total_points_earned INT DEFAULT 0 COMMENT '累计获得积分',
    total_points_used INT DEFAULT 0 COMMENT '累计使用积分',
    level VARCHAR(20) DEFAULT 'BRONZE' COMMENT '等级：BRONZE/SILVER/GOLD/GREEN_HERO',
    registered_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    UNIQUE KEY uk_phone (phone),
    INDEX idx_community (community_id),
    INDEX idx_points_balance (points_balance),
    INDEX idx_level (level)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='居民表';

-- ============================================
-- 督导员表
-- ============================================
CREATE TABLE IF NOT EXISTS supervisor (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    phone VARCHAR(20) NOT NULL COMMENT '手机号',
    password VARCHAR(255) COMMENT '密码（加密）',
    community_id BIGINT NOT NULL COMMENT '负责社区ID',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE/INACTIVE',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    UNIQUE KEY uk_phone (phone),
    INDEX idx_community (community_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='督导员表';

-- ============================================
-- 垃圾分类表
-- ============================================
CREATE TABLE IF NOT EXISTS waste_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    color VARCHAR(20) COMMENT '标识色（HEX颜色码）',
    icon VARCHAR(255) COMMENT '图标URL',
    description VARCHAR(500) COMMENT '分类描述',
    examples JSON COMMENT '常见物品示例（JSON数组）',
    sorting_tips TEXT COMMENT '分类小贴士',
    parent_id BIGINT DEFAULT NULL COMMENT '父分类ID（支持多级分类）',
    points_multiplier DECIMAL(10,2) DEFAULT 1.00 COMMENT '积分系数（每公斤积分）',
    sort_order INT DEFAULT 0 COMMENT '排序顺序',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_parent (parent_id),
    INDEX idx_sort (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='垃圾分类表';

-- ============================================
-- 分类知识表
-- ============================================
CREATE TABLE IF NOT EXISTS waste_knowledge (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    item_name VARCHAR(100) NOT NULL COMMENT '物品名称',
    correct_category VARCHAR(50) NOT NULL COMMENT '正确分类',
    common_mistakes JSON COMMENT '常见错误分类（JSON数组）',
    image_url VARCHAR(255) COMMENT '物品图片URL',
    search_keywords JSON COMMENT '搜索关键词（JSON数组）',
    tips TEXT COMMENT '投放小贴士',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_category (category_id),
    INDEX idx_item_name (item_name),
    FULLTEXT KEY ft_keywords (item_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分类知识表';

-- ============================================
-- 投放记录表
-- ============================================
CREATE TABLE IF NOT EXISTS disposal_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    resident_id BIGINT NOT NULL COMMENT '居民ID',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    weight DECIMAL(10,2) NOT NULL COMMENT '重量（公斤）',
    points INT DEFAULT 0 COMMENT '获得积分',
    quality_level VARCHAR(20) DEFAULT 'QUALIFIED' COMMENT '投放质量：QUALIFIED/NEEDS_IMPROVEMENT/UNQUALIFIED',
    supervisor_id BIGINT COMMENT '督导员ID（居民自助投放可为空）',
    supervisor_name VARCHAR(50) COMMENT '督导员姓名',
    disposal_method VARCHAR(30) NOT NULL COMMENT '投放方式：RESIDENT_DROP_OFF/SUPERVISOR_PICKUP/SMART_BIN',
    image_url VARCHAR(255) COMMENT '投放照片URL',
    location VARCHAR(255) COMMENT '投放地点',
    verified_at DATETIME COMMENT '确认时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_resident (resident_id),
    INDEX idx_category (category_id),
    INDEX idx_supervisor (supervisor_id),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投放记录表';

-- ============================================
-- 积分记录表
-- ============================================
CREATE TABLE IF NOT EXISTS points_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    resident_id BIGINT NOT NULL COMMENT '居民ID',
    type VARCHAR(20) NOT NULL COMMENT '积分类型：EARNED/USED/EXPIRED/ADJUSTED',
    points INT NOT NULL COMMENT '积分数量（正数为增加，负数为减少）',
    balance_after INT NOT NULL COMMENT '变动后余额',
    related_id BIGINT COMMENT '关联ID（投放记录ID或兑换记录ID）',
    reason VARCHAR(255) COMMENT '变动原因',
    expires_at DATE COMMENT '过期日期（仅适用于EARNED类型）',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_resident (resident_id),
    INDEX idx_type (type),
    INDEX idx_created_at (created_at),
    INDEX idx_expires_at (expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分记录表';

-- ============================================
-- 积分商品表
-- ============================================
CREATE TABLE IF NOT EXISTS reward_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '商品名称',
    description TEXT COMMENT '商品描述',
    image_url VARCHAR(255) COMMENT '商品图片URL',
    points_cost INT NOT NULL COMMENT '所需积分',
    stock INT DEFAULT 0 COMMENT '库存数量',
    category VARCHAR(20) DEFAULT 'DAILY_GOODS' COMMENT '商品分类：DAILY_GOODS/FOOD/COUPON/SERVICE',
    status VARCHAR(20) DEFAULT 'AVAILABLE' COMMENT '状态：AVAILABLE/SOLD_OUT/OFF_SHELF',
    sort_order INT DEFAULT 0 COMMENT '排序顺序',
    expires_at DATE COMMENT '有效期限',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_category (category),
    INDEX idx_status (status),
    INDEX idx_points_cost (points_cost)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分商品表';

-- ============================================
-- 兑换记录表
-- ============================================
CREATE TABLE IF NOT EXISTS reward_redemption (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    resident_id BIGINT NOT NULL COMMENT '居民ID',
    reward_item_id BIGINT NOT NULL COMMENT '商品ID',
    quantity INT DEFAULT 1 COMMENT '兑换数量',
    points_cost INT NOT NULL COMMENT '消耗积分',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态：PENDING/CONFIRMED/DELIVERED/CANCELLED',
    redeemed_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '兑换时间',
    delivered_at DATETIME COMMENT '交付时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_resident (resident_id),
    INDEX idx_reward (reward_item_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='兑换记录表';

-- ============================================
-- 社区排名表
-- ============================================
CREATE TABLE IF NOT EXISTS community_ranking (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    community_id BIGINT NOT NULL COMMENT '社区ID',
    period VARCHAR(20) NOT NULL COMMENT '周期类型：MONTHLY/QUARTERLY/YEARLY',
    period_value VARCHAR(20) NOT NULL COMMENT '周期值（如：2024-01、2024-Q1、2024）',
    avg_points DECIMAL(10,2) DEFAULT 0.00 COMMENT '平均积分',
    total_weight DECIMAL(10,2) DEFAULT 0.00 COMMENT '总重量（公斤）',
    total_points INT DEFAULT 0 COMMENT '总积分',
    `rank` INT COMMENT '排名',
    calculated_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '计算时间',
    INDEX idx_community (community_id),
    INDEX idx_period (period, period_value),
    INDEX idx_rank (`rank`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社区排名表';

-- ============================================
-- 督导任务表
-- ============================================
CREATE TABLE IF NOT EXISTS supervision_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    supervisor_id BIGINT NOT NULL COMMENT '督导员ID',
    community_id BIGINT NOT NULL COMMENT '社区ID',
    `date` DATE NOT NULL COMMENT '任务日期',
    time_slot VARCHAR(20) NOT NULL COMMENT '时间段：MORNING/AFTERNOON',
    location VARCHAR(255) COMMENT '任务地点',
    status VARCHAR(20) DEFAULT 'PLANNED' COMMENT '状态：PLANNED/IN_PROGRESS/COMPLETED',
    notes TEXT COMMENT '备注',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_supervisor (supervisor_id),
    INDEX idx_community (community_id),
    INDEX idx_date (`date`),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='督导任务表';

-- ============================================
-- 初始化基础数据
-- ============================================

-- 插入四大分类
INSERT INTO waste_category (id, name, color, icon, description, examples, sorting_tips, parent_id, points_multiplier, sort_order) VALUES
(1, '可回收物', '#0069d9', 'recyclable-icon', '适宜回收和资源利用的废弃物', 
 '["纸张", "塑料瓶", "玻璃瓶", "金属罐", "旧衣服", "电子产品"]', 
 '轻投轻放，清洁干燥，避免污染；废纸尽量平整；立体包装物请清空内容物，清洁后压扁投放；有尖锐边角的，应包裹后投放。',
 NULL, 10.00, 1),
(2, '有害垃圾', '#dc3545', 'hazardous-icon', '对人体健康或自然环境造成直接或潜在危害的废弃物',
 '["废电池", "废灯管", "废药品", "废油漆", "废杀虫剂", "废温度计"]',
 '投放时请注意轻放；易破损的请连带包装或包裹后轻放；如易挥发，请密封后投放。',
 NULL, 0.00, 2),
(3, '湿垃圾', '#28a745', 'wet-icon', '日常生活产生的易腐性废弃物',
 '["剩菜剩饭", "果皮果核", "茶渣", "蛋壳", "过期食品", "花卉绿植"]',
 '纯流质的食物垃圾，如牛奶等，应直接倒进下水口；有包装物的湿垃圾应将包装物去除后分类投放，包装物请投放到对应的可回收物或干垃圾容器。',
 NULL, 5.00, 3),
(4, '干垃圾', '#6c757d', 'dry-icon', '除上述垃圾之外的其他生活垃圾',
 '["餐巾纸", "纸尿裤", "烟蒂", "陶瓷", "旧毛巾", "一次性餐具"]',
 '尽量沥干水分；难以辨识类别的生活垃圾投入干垃圾容器内。',
 NULL, 2.00, 4);

-- 插入可回收物子分类
INSERT INTO waste_category (name, color, icon, description, parent_id, points_multiplier, sort_order) VALUES
('纸类', '#0069d9', 'paper-icon', '报纸、书本、纸箱、办公用纸等', 1, 10.00, 1),
('塑料', '#0069d9', 'plastic-icon', '塑料瓶、塑料盆、塑料玩具等', 1, 10.00, 2),
('金属', '#0069d9', 'metal-icon', '易拉罐、金属厨具、金属零件等', 1, 12.00, 3),
('玻璃', '#0069d9', 'glass-icon', '玻璃瓶、镜子、窗户玻璃等', 1, 8.00, 4),
('织物', '#0069d9', 'textile-icon', '旧衣服、床单、毛巾、书包等', 1, 6.00, 5);

-- 插入分类知识示例
INSERT INTO waste_knowledge (category_id, item_name, correct_category, common_mistakes, search_keywords, tips) VALUES
(1, '牛奶盒', '可回收物', '["湿垃圾", "干垃圾"]', '["牛奶盒", "纸盒", "饮料盒"]', '清空内容物，清洗晾干后压扁投放'),
(1, '快递纸箱', '可回收物', '["干垃圾"]', '["快递盒", "纸箱", "包装纸箱"]', '拆除胶带，拆开压平后投放'),
(3, '剩菜剩饭', '湿垃圾', '["干垃圾"]', '["剩菜", "剩饭", "厨余"]', '沥干水分后投放，纯液体直接倒入下水道'),
(3, '果皮果核', '湿垃圾', '["干垃圾"]', '["果皮", "果核", "香蕉皮", "西瓜皮"]', '大果核如榴莲壳、椰子壳属于干垃圾'),
(2, '废电池', '有害垃圾', '["干垃圾"]', '["电池", "纽扣电池", "充电电池"]', '单独投放至有害垃圾收集点'),
(2, '过期药品', '有害垃圾', '["湿垃圾", "干垃圾"]', '["过期药", "药品", "药片"]', '连同包装一起投放至社区药品回收点'),
(4, '餐巾纸', '干垃圾', '["可回收物", "湿垃圾"]', '["纸巾", "卫生纸", "面巾纸"]', '使用过的纸巾已污染，不可回收'),
(4, '陶瓷碎片', '干垃圾', '["可回收物"]', '["陶瓷", "瓷器", "碗碟碎片"]', '包裹后投放，避免伤人');

-- 插入示例社区
INSERT INTO community (name, address, building_count, resident_count) VALUES
('阳光花园', '北京市朝阳区阳光路100号', 12, 360),
('幸福家园', '北京市海淀区幸福大街50号', 8, 240),
('绿色小区', '北京市西城区环保路88号', 15, 450);

-- 插入示例居民（密码为123456的BCrypt加密）
INSERT INTO resident (name, phone, password, community_id, building_id, unit_no, household_id, member_count, points_balance, total_points_earned, level) VALUES
('张三', '13800138001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', 1, 1, 1, '1-101', 3, 250, 250, 'BRONZE'),
('李四', '13800138002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', 1, 1, 2, '1-201', 4, 1200, 1200, 'SILVER'),
('王五', '13800138003', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', 2, 3, 1, '3-101', 2, 6500, 6500, 'GOLD');

-- 插入示例督导员
INSERT INTO supervisor (name, phone, password, community_id, status) VALUES
('赵督导', '13900139001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', 1, 'ACTIVE'),
('钱督导', '13900139002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', 2, 'ACTIVE');

-- 插入示例积分商品
INSERT INTO reward_item (name, description, image_url, points_cost, stock, category, status, sort_order) VALUES
('洗洁精', '500ml瓶装洗洁精', '/images/detergent.jpg', 200, 50, 'DAILY_GOODS', 'AVAILABLE', 1),
('抽纸', '10包抽纸一提', '/images/tissue.jpg', 150, 100, 'DAILY_GOODS', 'AVAILABLE', 2),
('洗衣液', '2kg瓶装洗衣液', '/images/laundry.jpg', 500, 30, 'DAILY_GOODS', 'AVAILABLE', 3),
('有机蔬菜兑换券', '可兑换价值50元有机蔬菜', '/images/vegetable-coupon.jpg', 800, 20, 'COUPON', 'AVAILABLE', 4),
('家政服务券', '可兑换2小时家政清洁服务', '/images/housekeeping.jpg', 1500, 10, 'SERVICE', 'AVAILABLE', 5);
