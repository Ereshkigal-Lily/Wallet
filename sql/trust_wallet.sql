/*
 Trust Wallet 完整数据库
 包含所有功能所需的表结构
*/

drop database if exists `trust_wallet`;
create database if not exists `trust_wallet`;

use `trust_wallet`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 注意：去中心化钱包不需要用户表
-- 钱包信息存储在客户端，后端只提供数据服务
-- ----------------------------

-- ----------------------------
-- 1. 钱包地址配置表（可选，用于存储地址相关配置）
-- ----------------------------
DROP TABLE IF EXISTS `wallet_address_config`;
CREATE TABLE `wallet_address_config`
(
    `id`           bigint                                                        NOT NULL AUTO_INCREMENT COMMENT '配置ID',
    `address`      varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '钱包地址',
    `chain_type`   varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  NOT NULL COMMENT '链类型：ETH, BSC, Polygon, BTC等',
    `label`        varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '地址标签',
    `is_watching`  tinyint                                                      DEFAULT 1 COMMENT '是否监听: 0-否, 1-是',
    `created_time` datetime                                                     DEFAULT NULL COMMENT '创建时间',
    `updated_time` datetime                                                     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE KEY `idx_address_chain` (`address`, `chain_type`) USING BTREE,
    KEY `idx_address` (`address`) USING BTREE,
    KEY `idx_chain_type` (`chain_type`) USING BTREE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='钱包地址配置表';

-- ----------------------------
-- 2. 交易记录表
-- ----------------------------
DROP TABLE IF EXISTS `transaction`;
CREATE TABLE `transaction`
(
    `id`                     bigint                                                        NOT NULL AUTO_INCREMENT COMMENT '交易ID',
    `address`                varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '钱包地址',
    `tx_hash`                varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '交易哈希',
    `chain_type`             varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  DEFAULT NULL COMMENT '链类型',
    `from_address`           varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '发送地址',
    `to_address`             varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '接收地址',
    `amount`                 decimal(36, 18)                                               DEFAULT NULL COMMENT '金额',
    `token_symbol`           varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  DEFAULT NULL COMMENT '代币符号',
    `token_contract_address` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Token合约地址',
    `gas_price`              varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  DEFAULT NULL COMMENT 'Gas价格',
    `gas_limit`              varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  DEFAULT NULL COMMENT 'Gas限制',
    `gas_used`               varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  DEFAULT NULL COMMENT '实际使用的Gas',
    `fee`                    decimal(36, 18)                                               DEFAULT NULL COMMENT '手续费',
    `nonce`                  bigint                                                        DEFAULT NULL COMMENT 'Nonce值',
    `status`                 varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  DEFAULT NULL COMMENT '状态：PENDING, SUCCESS, FAILED',
    `block_number`           bigint                                                        DEFAULT NULL COMMENT '区块号',
    `block_timestamp`        datetime                                                      DEFAULT NULL COMMENT '区块时间',
    `created_time`           datetime                                                      DEFAULT NULL COMMENT '创建时间',
    `updated_time`           datetime                                                      DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE KEY `idx_tx_hash` (`tx_hash`) USING BTREE,
    KEY `idx_address` (`address`) USING BTREE,
    KEY `idx_from_address` (`from_address`) USING BTREE,
    KEY `idx_to_address` (`to_address`) USING BTREE,
    KEY `idx_status` (`status`) USING BTREE,
    KEY `idx_created_time` (`created_time`) USING BTREE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='交易记录表';

-- ----------------------------
-- 3. 地址Token表（地址添加的代币）
-- ----------------------------
DROP TABLE IF EXISTS `address_token`;
CREATE TABLE `address_token`
(
    `id`                     bigint                                                        NOT NULL AUTO_INCREMENT COMMENT 'Token ID',
    `address`                varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '钱包地址',
    `chain_type`             varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  NOT NULL COMMENT '链类型',
    `token_contract_address` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'Token合约地址',
    `token_symbol`           varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  NOT NULL COMMENT 'Token符号（如USDT）',
    `token_name`             varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci          DEFAULT NULL COMMENT 'Token名称',
    `decimals`               int                                                           NOT NULL DEFAULT 18 COMMENT 'Token精度',
    `logo_url`               varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci          DEFAULT NULL COMMENT 'Token图标URL',
    `is_visible`             tinyint                                                                DEFAULT 1 COMMENT '是否可见：1-显示，0-隐藏',
    `sort_order`             int                                                                    DEFAULT 0 COMMENT '排序顺序',
    `created_time`           datetime                                                               DEFAULT NULL COMMENT '添加时间',
    `updated_time`           datetime                                                               DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE KEY `idx_address_token` (`address`, `chain_type`, `token_contract_address`) USING BTREE,
    KEY `idx_address` (`address`) USING BTREE,
    KEY `idx_chain_type` (`chain_type`) USING BTREE,
    KEY `idx_is_visible` (`is_visible`) USING BTREE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='地址Token表（地址添加的ERC20等代币）';

-- ----------------------------
-- 4. 区块链配置表
-- ----------------------------
DROP TABLE IF EXISTS `chain_config`;
CREATE TABLE `chain_config`
(
    `id`            bigint                                                        NOT NULL AUTO_INCREMENT COMMENT '配置ID',
    `chain_type`    varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  NOT NULL COMMENT '链类型',
    `chain_name`    varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  NOT NULL COMMENT '链名称',
    `chain_id`      bigint                                                        DEFAULT NULL COMMENT '链ID（EVM链）',
    `rpc_url`       varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'RPC节点地址',
    `explorer_url`  varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '区块浏览器URL',
    `native_symbol` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  NOT NULL COMMENT '原生币符号',
    `decimals`      int                                                           DEFAULT 18 COMMENT '原生币精度',
    `is_enabled`    tinyint                                                       DEFAULT 1 COMMENT '是否启用：1-启用，0-禁用',
    `sort_order`    int                                                           DEFAULT 0 COMMENT '排序顺序',
    `created_time`  datetime                                                      DEFAULT NULL COMMENT '创建时间',
    `updated_time`  datetime                                                      DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE KEY `idx_chain_type` (`chain_type`) USING BTREE,
    KEY `idx_is_enabled` (`is_enabled`) USING BTREE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='区块链配置表';

-- ----------------------------
-- 插入默认的区块链配置
-- ----------------------------
INSERT INTO `chain_config` (`chain_type`, `chain_name`, `chain_id`, `rpc_url`, `explorer_url`, `native_symbol`,
                            `decimals`, `is_enabled`, `sort_order`, `created_time`)
VALUES ('ETH', 'Ethereum', 1, 'https://mainnet.infura.io/v3/YOUR_INFURA_KEY', 'https://etherscan.io', 'ETH', 18, 1, 1,
        NOW()),
       ('BSC', 'BNB Smart Chain', 56, 'https://bsc-dataseed.binance.org', 'https://bscscan.com', 'BNB', 18, 1, 2,
        NOW()),
       ('Polygon', 'Polygon', 137, 'https://polygon-rpc.com', 'https://polygonscan.com', 'MATIC', 18, 1, 3, NOW()),
       ('Arbitrum', 'Arbitrum One', 42161, 'https://arb1.arbitrum.io/rpc', 'https://arbiscan.io', 'ETH', 18, 1, 4,
        NOW()),
       ('Optimism', 'Optimism', 10, 'https://mainnet.optimism.io', 'https://optimistic.etherscan.io', 'ETH', 18, 1, 5,
        NOW());

-- ----------------------------
-- 插入常用的ERC20代币（示例数据）
-- ----------------------------
-- 注意：实际使用时，这些数据应该由用户自己添加到 wallet_token 表
-- 这里只是提供一个参考

-- USDT on Ethereum
-- 0xdAC17F958D2ee523a2206206994597C13D831ec7

-- USDC on Ethereum
-- 0xA0b86991c6218b36c1d19D4a2e9Eb0cE3606eB48

-- DAI on Ethereum
-- 0x6B175474E89094C44Da98b954EedeAC495271d0F

SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------
-- 创建索引优化查询性能
-- ----------------------------
-- 地址配置表索引已在建表时创建

-- 交易表索引已在建表时创建

-- Token表索引已在建表时创建

-- ----------------------------
-- 5. 代币元数据缓存表（用于缓存热门代币信息）
-- ----------------------------
DROP TABLE IF EXISTS `token_metadata`;
CREATE TABLE `token_metadata`
(
    `id`                 bigint                                                        NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `chain_type`         varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  NOT NULL COMMENT '链类型',
    `contract_address`   varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci          DEFAULT NULL COMMENT '合约地址（原生币为空）',
    `symbol`             varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  NOT NULL COMMENT '代币符号',
    `name`               varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '代币名称',
    `decimals`           int                                                           NOT NULL DEFAULT 18 COMMENT '精度',
    `logo_url`           varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci          DEFAULT NULL COMMENT '图标URL',
    `coingecko_id`       varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci          DEFAULT NULL COMMENT 'CoinGecko ID',
    `current_price_usd`  decimal(36, 18)                                                        DEFAULT NULL COMMENT '当前价格（美元）',
    `price_change_24h`   decimal(10, 4)                                                         DEFAULT NULL COMMENT '24小时涨跌幅（%）',
    `market_cap`         decimal(36, 2)                                                         DEFAULT NULL COMMENT '市值',
    `volume_24h`         decimal(36, 2)                                                         DEFAULT NULL COMMENT '24小时交易量',
    `is_hot`             tinyint                                                                DEFAULT 0 COMMENT '是否热门: 0-否, 1-是',
    `display_order`      int                                                                    DEFAULT 0 COMMENT '显示顺序',
    `price_updated_time` datetime                                                               DEFAULT NULL COMMENT '价格更新时间',
    `created_time`       datetime                                                               DEFAULT NULL COMMENT '创建时间',
    `updated_time`       datetime                                                               DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE KEY `uk_chain_contract` (`chain_type`, `contract_address`) USING BTREE,
    KEY `idx_symbol` (`symbol`) USING BTREE,
    KEY `idx_hot` (`is_hot`, `display_order`) USING BTREE,
    KEY `idx_coingecko_id` (`coingecko_id`) USING BTREE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='代币元数据缓存表';

-- ----------------------------
-- 6. 监听地址表（去中心化钱包模式）
-- ----------------------------
DROP TABLE IF EXISTS `watched_address`;
CREATE TABLE `watched_address`
(
    `id`              bigint                                                        NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `address`         varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '钱包地址',
    `chain_type`      varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  NOT NULL COMMENT '链类型',
    `label`           varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '地址标签',
    `is_watching`     tinyint                                                       DEFAULT 1 COMMENT '是否监听: 0-否, 1-是',
    `last_scan_block` bigint                                                        DEFAULT NULL COMMENT '最后扫描的区块号',
    `created_time`    datetime                                                      DEFAULT NULL COMMENT '创建时间',
    `updated_time`    datetime                                                      DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE KEY `uk_address_chain` (`address`, `chain_type`) USING BTREE,
    KEY `idx_address` (`address`) USING BTREE,
    KEY `idx_watching` (`is_watching`) USING BTREE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='监听地址表';

-- ----------------------------
-- 7. 充值记录表
-- ----------------------------
DROP TABLE IF EXISTS `deposit_record`;
CREATE TABLE `deposit_record`
(
    `id`                     bigint                                                        NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `address`                varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '充值地址',
    `chain_type`             varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  NOT NULL COMMENT '链类型',
    `tx_hash`                varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '交易哈希',
    `from_address`           varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '发送地址',
    `amount`                 varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  NOT NULL COMMENT '金额（原始值）',
    `token_contract_address` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Token合约地址（原生币为空）',
    `token_symbol`           varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  DEFAULT NULL COMMENT '代币符号',
    `block_number`           bigint                                                        NOT NULL COMMENT '区块号',
    `block_timestamp`        datetime                                                      DEFAULT NULL COMMENT '区块时间',
    `confirmations`          int                                                           DEFAULT 0 COMMENT '确认数',
    `status`                 varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  DEFAULT 'PENDING' COMMENT '状态：PENDING, CONFIRMED',
    `is_notified`            tinyint                                                       DEFAULT 0 COMMENT '是否已通知: 0-否, 1-是',
    `created_time`           datetime                                                      DEFAULT NULL COMMENT '创建时间',
    `updated_time`           datetime                                                      DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE KEY `uk_tx_hash` (`tx_hash`) USING BTREE,
    KEY `idx_address` (`address`) USING BTREE,
    KEY `idx_chain_type` (`chain_type`) USING BTREE,
    KEY `idx_status` (`status`) USING BTREE,
    KEY `idx_block_number` (`block_number`) USING BTREE,
    KEY `idx_created_time` (`created_time`) USING BTREE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='充值记录表';

-- ----------------------------
-- 8. 区块扫描状态表
-- ----------------------------
DROP TABLE IF EXISTS `block_scan_status`;
CREATE TABLE `block_scan_status`
(
    `id`                 bigint                                                       NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `chain_type`         varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '链类型',
    `last_scanned_block` bigint                                                       NOT NULL DEFAULT 0 COMMENT '最后扫描的区块号',
    `latest_block`       bigint                                                                DEFAULT NULL COMMENT '最新区块号',
    `scan_status`        varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci          DEFAULT 'RUNNING' COMMENT '扫描状态：RUNNING, STOPPED, ERROR',
    `error_message`      text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '错误信息',
    `updated_time`       datetime                                                              DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE KEY `uk_chain_type` (`chain_type`) USING BTREE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='区块扫描状态表';

-- ----------------------------
-- 插入初始的扫描状态
-- ----------------------------
INSERT INTO `block_scan_status` (`chain_type`, `last_scanned_block`, `scan_status`, `updated_time`)
VALUES ('ETH', 0, 'STOPPED', NOW()),
       ('BSC', 0, 'STOPPED', NOW()),
       ('Polygon', 0, 'STOPPED', NOW());

-- ----------------------------
-- 插入热门代币元数据（示例）
-- ----------------------------
INSERT INTO `token_metadata` (`chain_type`, `contract_address`, `symbol`, `name`, `decimals`, `coingecko_id`, `is_hot`,
                              `display_order`, `created_time`)
VALUES ('ETH', NULL, 'ETH', 'Ethereum', 18, 'ethereum', 1, 1, NOW()),
       ('ETH', '0xdAC17F958D2ee523a2206206994597C13D831ec7', 'USDT', 'Tether USD', 6, 'tether', 1, 2, NOW()),
       ('ETH', '0xA0b86991c6218b36c1d19D4a2e9Eb0cE3606eB48', 'USDC', 'USD Coin', 6, 'usd-coin', 1, 3, NOW()),
       ('ETH', '0x6B175474E89094C44Da98b954EedeAC495271d0F', 'DAI', 'Dai Stablecoin', 18, 'dai', 1, 4, NOW()),
       ('BSC', NULL, 'BNB', 'BNB', 18, 'binancecoin', 1, 5, NOW()),
       ('BSC', '0x55d398326f99059fF775485246999027B3197955', 'USDT', 'Tether USD', 18, 'tether', 1, 6, NOW()),
       ('Polygon', NULL, 'MATIC', 'Polygon', 18, 'matic-network', 1, 7, NOW());

-- ----------------------------
-- 完成
-- ----------------------------
SELECT '去中心化钱包数据库创建完成！无需用户表，纯地址模式' AS message;

CREATE TABLE `user_wallet_address`
(
    `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id`         bigint      DEFAULT NULL COMMENT '用户ID（可选）',
    `address`         varchar(128) NOT NULL COMMENT '钱包地址',
    `chain_type`      varchar(32)  NOT NULL COMMENT '链类型',
    `label`           varchar(64) DEFAULT NULL COMMENT '地址标签',
    `is_watching`     tinyint     DEFAULT 1 COMMENT '是否监听: 0-否, 1-是',
    `last_scan_block` bigint      DEFAULT NULL COMMENT '最后扫描的区块号',
    `created_time`    datetime    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time`    datetime    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `idx_address_chain` (`address`, `chain_type`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_is_watching` (`is_watching`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='用户钱包地址表';