-- ============================================================
-- GameMonitor 游戏运营监控平台 数据库初始化脚本
-- 适用: MySQL 8.x  建议使用 Navicat 执行
-- ============================================================
DROP DATABASE IF EXISTS game_monitor;
CREATE DATABASE game_monitor DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE game_monitor;

-- 1. 用户表
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(50)  NOT NULL COMMENT '用户名',
    password    VARCHAR(100) NOT NULL COMMENT '密码(BCrypt加密)',
    role        VARCHAR(20)  NOT NULL DEFAULT 'OPERATOR' COMMENT '角色: ADMIN管理员 / OPERATOR运营',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '后台用户表';

-- 2. 游戏信息表
DROP TABLE IF EXISTS game;
CREATE TABLE game (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    name        VARCHAR(50)  NOT NULL COMMENT '游戏名称',
    type        VARCHAR(20)  NOT NULL COMMENT '游戏类型(MOBA/射击/角色扮演等)',
    status      VARCHAR(20)  NOT NULL DEFAULT '已上线' COMMENT '上线状态: 已上线/内测/已停运',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '游戏信息表';

-- 3. 游戏数据统计表
DROP TABLE IF EXISTS game_data;
CREATE TABLE game_data (
    id                BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    game_id           BIGINT        NOT NULL COMMENT '游戏ID',
    user_count        INT           NOT NULL DEFAULT 0 COMMENT '用户数量(累计)',
    new_user_count    INT           NOT NULL DEFAULT 0 COMMENT '新增用户',
    active_user_count INT           NOT NULL DEFAULT 0 COMMENT '活跃人数',
    income            DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '收入',
    date              DATE          NOT NULL COMMENT '统计日期',
    PRIMARY KEY (id),
    KEY idx_game_date (game_id, date),
    CONSTRAINT fk_game_data_game FOREIGN KEY (game_id) REFERENCES game (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '游戏数据统计表';

-- 4. AI分析报告表
DROP TABLE IF EXISTS ai_report;
CREATE TABLE ai_report (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    game_id     BIGINT       COMMENT '关联游戏ID',
    content     TEXT         COMMENT '分析报告内容',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '生成时间',
    PRIMARY KEY (id),
    KEY idx_report_game (game_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = 'AI分析报告表';

-- ============================================================
-- 初始化数据
-- ============================================================

-- 游戏信息
INSERT INTO game (name, type, status) VALUES
('王者荣耀', 'MOBA', '已上线'),
('和平精英', '射击', '已上线'),
('原神', '角色扮演', '已上线'),
('蛋仔派对', '休闲竞技', '内测'),
('梦幻西游', '回合制', '已上线');

-- 近 30 天运营数据(自动生成, 每个游戏 30 条)
INSERT INTO game_data (game_id, user_count, new_user_count, active_user_count, income, date)
WITH RECURSIVE seq (n) AS (
    SELECT 1
    UNION ALL
    SELECT n + 1 FROM seq WHERE n < 30
)
SELECT
    g.id,
    50000 + g.id * 15000 + n * 400 + (n % 5) * 700 AS user_count,
    1500 + g.id * 500 + n * 60 + (n % 4) * 180     AS new_user_count,
    9000 + g.id * 2000 + n * 150 + (n % 3) * 600   AS active_user_count,
    ROUND(30000 + g.id * 8000 + n * 250 + ((n * 7) % 9) * 900, 2) AS income,
    DATE_SUB(CURDATE(), INTERVAL 30 - n DAY) AS date
FROM game g, seq;

-- 示例 AI 报告
INSERT INTO ai_report (game_id, content, create_time) VALUES
(1, '## 运营分析报告\n### 一、当前运营情况分析\n近 30 天「王者荣耀」运营数据表现稳定，累计用户数位居全平台第一，日活跃人数维持在较高水平，收入贡献占比最大。\n### 二、数据变化趋势\n新增用户与收入整体呈缓慢上升趋势，周末存在明显的活跃高峰，工作日略有回落。\n### 三、运营优化建议\n1. 建议在周末高峰期加大活动投放力度；\n2. 针对流失用户设计召回礼包；\n3. 关注新用户次日留存，优化新手引导。', DATE_SUB(NOW(), INTERVAL 1 DAY));
