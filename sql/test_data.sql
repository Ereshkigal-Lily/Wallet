/*
 * Trust Wallet 测试数据
 * 包含完整的模拟数据，用于测试所有功能
 * 
 * 使用方法：
 * 1. 确保已执行 trust_wallet.sql 创建数据库
 * 2. 执行此文件：mysql -u root -p trust_wallet < test_data.sql
 */

USE `trust_wallet`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ====================================================================
-- 清空现有测试数据（保留基础配置）
-- ====================================================================
TRUNCATE TABLE `wallet_address_config`;
TRUNCATE TABLE `transaction`;
TRUNCATE TABLE `address_token`;
TRUNCATE TABLE `watched_address`;
TRUNCATE TABLE `deposit_record`;
-- 注意：不清空 chain_config、token_metadata、block_scan_status 因为包含基础数据

-- ====================================================================
-- 1. 钱包地址配置表 - 模拟10个测试钱包
-- ====================================================================
INSERT INTO `wallet_address_config` (`address`, `chain_type`, `label`, `is_watching`, `created_time`, `updated_time`) VALUES
-- Ethereum 地址
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 'ETH', '主钱包', 1, '2026-01-01 10:00:00', '2026-01-01 10:00:00'),
('0x5A0b54D5dc17e0AadC383d2db43B0a0D3E029c4c', 'ETH', '交易钱包', 1, '2026-01-02 11:30:00', '2026-01-02 11:30:00'),
('0x8c4c7b62f7c9e4c6a4c1d4e5f6a7b8c9d0e1f2a3', 'ETH', '储蓄钱包', 1, '2026-01-03 09:15:00', '2026-01-03 09:15:00'),

-- BSC 地址
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 'BSC', '主钱包', 1, '2026-01-01 10:05:00', '2026-01-01 10:05:00'),
('0x1aE0EA34a72D944a8C7603FfB3eC30a6669E454C', 'BSC', 'DeFi钱包', 1, '2026-01-04 14:20:00', '2026-01-04 14:20:00'),

-- Polygon 地址
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 'Polygon', '主钱包', 1, '2026-01-01 10:10:00', '2026-01-01 10:10:00'),
('0x9b8f3d8c6b5a4e3d2c1b0a9f8e7d6c5b4a3d2e1f', 'Polygon', '游戏钱包', 1, '2026-01-05 16:45:00', '2026-01-05 16:45:00'),

-- 测试地址（不同场景）
('0xa1b2c3d4e5f6789012345678901234567890abcd', 'ETH', '测试钱包A', 0, '2026-01-06 08:00:00', '2026-01-06 08:00:00'),
('0xb2c3d4e5f67890123456789012345678901bcdef', 'BSC', '测试钱包B', 0, '2026-01-07 09:30:00', '2026-01-07 09:30:00'),
('0xc3d4e5f678901234567890123456789012cdef01', 'Polygon', '测试钱包C', 1, '2026-01-08 10:15:00', '2026-01-08 10:15:00');

-- ====================================================================
-- 2. 监听地址表 - 添加需要监听的地址
-- ====================================================================
INSERT INTO `watched_address` (`address`, `chain_type`, `label`, `is_watching`, `last_scan_block`, `created_time`, `updated_time`) VALUES
-- 主要监听地址
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 'ETH', '主钱包-ETH', 1, 18900000, '2026-01-01 10:00:00', '2026-01-12 20:00:00'),
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 'BSC', '主钱包-BSC', 1, 35000000, '2026-01-01 10:05:00', '2026-01-12 20:05:00'),
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 'Polygon', '主钱包-Polygon', 1, 52000000, '2026-01-01 10:10:00', '2026-01-12 20:10:00'),

-- 其他监听地址
('0x5A0b54D5dc17e0AadC383d2db43B0a0D3E029c4c', 'ETH', '交易钱包', 1, 18900000, '2026-01-02 11:30:00', '2026-01-12 20:00:00'),
('0x1aE0EA34a72D944a8C7603FfB3eC30a6669E454C', 'BSC', 'DeFi钱包', 1, 35000000, '2026-01-04 14:20:00', '2026-01-12 20:05:00'),
('0x9b8f3d8c6b5a4e3d2c1b0a9f8e7d6c5b4a3d2e1f', 'Polygon', '游戏钱包', 1, 52000000, '2026-01-05 16:45:00', '2026-01-12 20:10:00'),

-- 暂停监听的地址
('0xa1b2c3d4e5f6789012345678901234567890abcd', 'ETH', '测试钱包A', 0, 18850000, '2026-01-06 08:00:00', '2026-01-10 12:00:00');

-- ====================================================================
-- 3. 地址Token表 - 用户添加的代币
-- ====================================================================
INSERT INTO `address_token` (`address`, `chain_type`, `token_contract_address`, `token_symbol`, `token_name`, `decimals`, `logo_url`, `is_visible`, `sort_order`, `created_time`, `updated_time`) VALUES
-- 主钱包 ETH 的代币
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 'ETH', '0xdAC17F958D2ee523a2206206994597C13D831ec7', 'USDT', 'Tether USD', 6, 'https://assets.coingecko.com/coins/images/325/small/Tether.png', 1, 1, '2026-01-01 10:05:00', '2026-01-01 10:05:00'),
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 'ETH', '0xA0b86991c6218b36c1d19D4a2e9Eb0cE3606eB48', 'USDC', 'USD Coin', 6, 'https://assets.coingecko.com/coins/images/6319/small/USD_Coin_icon.png', 1, 2, '2026-01-01 10:06:00', '2026-01-01 10:06:00'),
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 'ETH', '0x6B175474E89094C44Da98b954EedeAC495271d0F', 'DAI', 'Dai Stablecoin', 18, 'https://assets.coingecko.com/coins/images/9956/small/Badge_Dai.png', 1, 3, '2026-01-01 10:07:00', '2026-01-01 10:07:00'),
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 'ETH', '0x2260FAC5E5542a773Aa44fBCfeDf7C193bc2C599', 'WBTC', 'Wrapped Bitcoin', 8, 'https://assets.coingecko.com/coins/images/7598/small/wrapped_bitcoin_wbtc.png', 1, 4, '2026-01-01 10:08:00', '2026-01-01 10:08:00'),
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 'ETH', '0x514910771AF9Ca656af840dff83E8264EcF986CA', 'LINK', 'ChainLink Token', 18, 'https://assets.coingecko.com/coins/images/877/small/chainlink-new-logo.png', 1, 5, '2026-01-01 10:09:00', '2026-01-01 10:09:00'),
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 'ETH', '0x1f9840a85d5aF5bf1D1762F925BDADdC4201F984', 'UNI', 'Uniswap', 18, 'https://assets.coingecko.com/coins/images/12504/small/uniswap-uni.png', 0, 6, '2026-01-01 10:10:00', '2026-01-09 15:30:00'),

-- 交易钱包的代币
('0x5A0b54D5dc17e0AadC383d2db43B0a0D3E029c4c', 'ETH', '0xdAC17F958D2ee523a2206206994597C13D831ec7', 'USDT', 'Tether USD', 6, 'https://assets.coingecko.com/coins/images/325/small/Tether.png', 1, 1, '2026-01-02 11:35:00', '2026-01-02 11:35:00'),
('0x5A0b54D5dc17e0AadC383d2db43B0a0D3E029c4c', 'ETH', '0xA0b86991c6218b36c1d19D4a2e9Eb0cE3606eB48', 'USDC', 'USD Coin', 6, 'https://assets.coingecko.com/coins/images/6319/small/USD_Coin_icon.png', 1, 2, '2026-01-02 11:36:00', '2026-01-02 11:36:00'),

-- 主钱包 BSC 的代币
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 'BSC', '0x55d398326f99059fF775485246999027B3197955', 'USDT', 'Tether USD', 18, 'https://assets.coingecko.com/coins/images/325/small/Tether.png', 1, 1, '2026-01-01 10:15:00', '2026-01-01 10:15:00'),
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 'BSC', '0x8AC76a51cc950d9822D68b83fE1Ad97B32Cd580d', 'USDC', 'USD Coin', 18, 'https://assets.coingecko.com/coins/images/6319/small/USD_Coin_icon.png', 1, 2, '2026-01-01 10:16:00', '2026-01-01 10:16:00'),
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 'BSC', '0xe9e7CEA3DedcA5984780Bafc599bD69ADd087D56', 'BUSD', 'Binance USD', 18, 'https://assets.coingecko.com/coins/images/9576/small/BUSD.png', 1, 3, '2026-01-01 10:17:00', '2026-01-01 10:17:00'),
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 'BSC', '0x2170Ed0880ac9A755fd29B2688956BD959F933F8', 'ETH', 'Ethereum Token', 18, 'https://assets.coingecko.com/coins/images/279/small/ethereum.png', 1, 4, '2026-01-01 10:18:00', '2026-01-01 10:18:00'),

-- DeFi钱包的代币
('0x1aE0EA34a72D944a8C7603FfB3eC30a6669E454C', 'BSC', '0x55d398326f99059fF775485246999027B3197955', 'USDT', 'Tether USD', 18, 'https://assets.coingecko.com/coins/images/325/small/Tether.png', 1, 1, '2026-01-04 14:25:00', '2026-01-04 14:25:00'),
('0x1aE0EA34a72D944a8C7603FfB3eC30a6669E454C', 'BSC', '0x0E09FaBB73Bd3Ade0a17ECC321fD13a19e81cE82', 'CAKE', 'PancakeSwap Token', 18, 'https://assets.coingecko.com/coins/images/12632/small/pancakeswap-cake-logo.png', 1, 2, '2026-01-04 14:26:00', '2026-01-04 14:26:00'),

-- 主钱包 Polygon 的代币
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 'Polygon', '0xc2132D05D31c914a87C6611C10748AEb04B58e8F', 'USDT', 'Tether USD', 6, 'https://assets.coingecko.com/coins/images/325/small/Tether.png', 1, 1, '2026-01-01 10:20:00', '2026-01-01 10:20:00'),
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 'Polygon', '0x2791Bca1f2de4661ED88A30C99A7a9449Aa84174', 'USDC', 'USD Coin', 6, 'https://assets.coingecko.com/coins/images/6319/small/USD_Coin_icon.png', 1, 2, '2026-01-01 10:21:00', '2026-01-01 10:21:00');

-- ====================================================================
-- 4. 交易记录表 - 模拟各种交易场景
-- ====================================================================
INSERT INTO `transaction` (
    `address`, `tx_hash`, `chain_type`, `from_address`, `to_address`, 
    `amount`, `token_symbol`, `token_contract_address`, 
    `gas_price`, `gas_limit`, `gas_used`, `fee`, `nonce`, 
    `status`, `block_number`, `block_timestamp`, `created_time`, `updated_time`
) VALUES
-- ETH 主网交易
-- 1. 接收 ETH
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 
 '0x1a2b3c4d5e6f7890abcdef1234567890abcdef1234567890abcdef1234567890', 
 'ETH', '0x8c4c7b62f7c9e4c6a4c1d4e5f6a7b8c9d0e1f2a3', '0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1',
 1.500000000000000000, 'ETH', NULL,
 '50000000000', '21000', '21000', 0.001050000000000000, 125,
 'SUCCESS', 18890123, '2026-01-05 10:30:00', '2026-01-05 10:30:00', '2026-01-05 10:31:00'),

-- 2. 发送 ETH
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 
 '0x2b3c4d5e6f7890abcdef1234567890abcdef1234567890abcdef1234567891', 
 'ETH', '0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', '0x5A0b54D5dc17e0AadC383d2db43B0a0D3E029c4c',
 0.500000000000000000, 'ETH', NULL,
 '55000000000', '21000', '21000', 0.001155000000000000, 126,
 'SUCCESS', 18891456, '2026-01-06 14:20:00', '2026-01-06 14:20:00', '2026-01-06 14:21:00'),

-- 3. 接收 USDT
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 
 '0x3c4d5e6f7890abcdef1234567890abcdef1234567890abcdef1234567892', 
 'ETH', '0x8c4c7b62f7c9e4c6a4c1d4e5f6a7b8c9d0e1f2a3', '0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1',
 1000.000000, 'USDT', '0xdAC17F958D2ee523a2206206994597C13D831ec7',
 '60000000000', '65000', '52341', 0.003140460000000000, 127,
 'SUCCESS', 18892789, '2026-01-07 09:15:00', '2026-01-07 09:15:00', '2026-01-07 09:16:00'),

-- 4. 发送 USDT
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 
 '0x4d5e6f7890abcdef1234567890abcdef1234567890abcdef1234567893', 
 'ETH', '0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', '0x5A0b54D5dc17e0AadC383d2db43B0a0D3E029c4c',
 500.000000, 'USDT', '0xdAC17F958D2ee523a2206206994597C13D831ec7',
 '65000000000', '65000', '54123', 0.003517995000000000, 128,
 'SUCCESS', 18893234, '2026-01-07 15:45:00', '2026-01-07 15:45:00', '2026-01-07 15:46:00'),

-- 5. 接收 USDC
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 
 '0x5e6f7890abcdef1234567890abcdef1234567890abcdef1234567894', 
 'ETH', '0x1aE0EA34a72D944a8C7603FfB3eC30a6669E454C', '0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1',
 2000.000000, 'USDC', '0xA0b86991c6218b36c1d19D4a2e9Eb0cE3606eB48',
 '58000000000', '65000', '51234', 0.002971572000000000, 129,
 'SUCCESS', 18894567, '2026-01-08 11:20:00', '2026-01-08 11:20:00', '2026-01-08 11:21:00'),

-- 6. 待确认的交易
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 
 '0x6f7890abcdef1234567890abcdef1234567890abcdef1234567895', 
 'ETH', '0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', '0x8c4c7b62f7c9e4c6a4c1d4e5f6a7b8c9d0e1f2a3',
 0.100000000000000000, 'ETH', NULL,
 '52000000000', '21000', NULL, NULL, 130,
 'PENDING', NULL, NULL, '2026-01-12 20:00:00', '2026-01-12 20:00:00'),

-- 7. 失败的交易
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 
 '0x7890abcdef1234567890abcdef1234567890abcdef1234567896', 
 'ETH', '0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', '0x5A0b54D5dc17e0AadC383d2db43B0a0D3E029c4c',
 0.050000000000000000, 'ETH', NULL,
 '50000000000', '21000', '21000', 0.001050000000000000, 131,
 'FAILED', 18895789, '2026-01-09 16:30:00', '2026-01-09 16:30:00', '2026-01-09 16:31:00'),

-- BSC 链交易
-- 8. 接收 BNB
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 
 '0x890abcdef1234567890abcdef1234567890abcdef1234567897', 
 'BSC', '0x1aE0EA34a72D944a8C7603FfB3eC30a6669E454C', '0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1',
 0.500000000000000000, 'BNB', NULL,
 '5000000000', '21000', '21000', 0.000105000000000000, 88,
 'SUCCESS', 34990123, '2026-01-06 08:15:00', '2026-01-06 08:15:00', '2026-01-06 08:16:00'),

-- 9. 发送 BNB
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 
 '0x90abcdef1234567890abcdef1234567890abcdef1234567898', 
 'BSC', '0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', '0x1aE0EA34a72D944a8C7603FfB3eC30a6669E454C',
 0.200000000000000000, 'BNB', NULL,
 '5000000000', '21000', '21000', 0.000105000000000000, 89,
 'SUCCESS', 34991456, '2026-01-07 10:30:00', '2026-01-07 10:30:00', '2026-01-07 10:31:00'),

-- 10. 接收 USDT (BSC)
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 
 '0x0abcdef1234567890abcdef1234567890abcdef1234567899', 
 'BSC', '0x1aE0EA34a72D944a8C7603FfB3eC30a6669E454C', '0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1',
 5000.000000000000000000, 'USDT', '0x55d398326f99059fF775485246999027B3197955',
 '5000000000', '65000', '52341', 0.000261705000000000, 90,
 'SUCCESS', 34992789, '2026-01-08 13:45:00', '2026-01-08 13:45:00', '2026-01-08 13:46:00'),

-- Polygon 链交易
-- 11. 接收 MATIC
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 
 '0xabcdef12345678901234567890abcdef12345678901234567900', 
 'Polygon', '0x9b8f3d8c6b5a4e3d2c1b0a9f8e7d6c5b4a3d2e1f', '0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1',
 100.000000000000000000, 'MATIC', NULL,
 '50000000000', '21000', '21000', 0.001050000000000000, 45,
 'SUCCESS', 51990123, '2026-01-09 09:00:00', '2026-01-09 09:00:00', '2026-01-09 09:01:00'),

-- 12. 发送 MATIC
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 
 '0xbcdef12345678901234567890abcdef12345678901234567901', 
 'Polygon', '0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', '0x9b8f3d8c6b5a4e3d2c1b0a9f8e7d6c5b4a3d2e1f',
 50.000000000000000000, 'MATIC', NULL,
 '55000000000', '21000', '21000', 0.001155000000000000, 46,
 'SUCCESS', 51991456, '2026-01-10 11:15:00', '2026-01-10 11:15:00', '2026-01-10 11:16:00'),

-- 交易钱包的交易
-- 13. 接收 USDT
('0x5A0b54D5dc17e0AadC383d2db43B0a0D3E029c4c', 
 '0xcdef12345678901234567890abcdef12345678901234567902', 
 'ETH', '0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', '0x5A0b54D5dc17e0AadC383d2db43B0a0D3E029c4c',
 500.000000, 'USDT', '0xdAC17F958D2ee523a2206206994597C13D831ec7',
 '62000000000', '65000', '53456', 0.003314272000000000, 67,
 'SUCCESS', 18893234, '2026-01-07 15:45:00', '2026-01-07 15:45:00', '2026-01-07 15:46:00'),

-- 14. 发送 USDT
('0x5A0b54D5dc17e0AadC383d2db43B0a0D3E029c4c', 
 '0xdef12345678901234567890abcdef12345678901234567903', 
 'ETH', '0x5A0b54D5dc17e0AadC383d2db43B0a0D3E029c4c', '0x8c4c7b62f7c9e4c6a4c1d4e5f6a7b8c9d0e1f2a3',
 300.000000, 'USDT', '0xdAC17F958D2ee523a2206206994597C13D831ec7',
 '63000000000', '65000', '54789', 0.003451707000000000, 68,
 'SUCCESS', 18895012, '2026-01-09 12:30:00', '2026-01-09 12:30:00', '2026-01-09 12:31:00'),

-- 15. 接收 ETH
('0x5A0b54D5dc17e0AadC383d2db43B0a0D3E029c4c', 
 '0xef12345678901234567890abcdef12345678901234567904', 
 'ETH', '0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', '0x5A0b54D5dc17e0AadC383d2db43B0a0D3E029c4c',
 0.500000000000000000, 'ETH', NULL,
 '55000000000', '21000', '21000', 0.001155000000000000, 69,
 'SUCCESS', 18891456, '2026-01-06 14:20:00', '2026-01-06 14:20:00', '2026-01-06 14:21:00');

-- ====================================================================
-- 5. 充值记录表 - 监听到的充值交易
-- ====================================================================
INSERT INTO `deposit_record` (
    `address`, `chain_type`, `tx_hash`, `from_address`, `amount`, 
    `token_contract_address`, `token_symbol`, `block_number`, `block_timestamp`, 
    `confirmations`, `status`, `is_notified`, `created_time`, `updated_time`
) VALUES
-- ETH 充值记录
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 'ETH', 
 '0x1a2b3c4d5e6f7890abcdef1234567890abcdef1234567890abcdef1234567890', 
 '0x8c4c7b62f7c9e4c6a4c1d4e5f6a7b8c9d0e1f2a3', '1500000000000000000',
 NULL, 'ETH', 18890123, '2026-01-05 10:30:00',
 120, 'CONFIRMED', 1, '2026-01-05 10:30:00', '2026-01-05 10:50:00'),

-- USDT 充值记录
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 'ETH', 
 '0x3c4d5e6f7890abcdef1234567890abcdef1234567890abcdef1234567892', 
 '0x8c4c7b62f7c9e4c6a4c1d4e5f6a7b8c9d0e1f2a3', '1000000000',
 '0xdAC17F958D2ee523a2206206994597C13D831ec7', 'USDT', 18892789, '2026-01-07 09:15:00',
 85, 'CONFIRMED', 1, '2026-01-07 09:15:00', '2026-01-07 09:32:00'),

-- USDC 充值记录
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 'ETH', 
 '0x5e6f7890abcdef1234567890abcdef1234567890abcdef1234567894', 
 '0x1aE0EA34a72D944a8C7603FfB3eC30a6669E454C', '2000000000',
 '0xA0b86991c6218b36c1d19D4a2e9Eb0cE3606eB48', 'USDC', 18894567, '2026-01-08 11:20:00',
 65, 'CONFIRMED', 1, '2026-01-08 11:20:00', '2026-01-08 11:33:00'),

-- BNB 充值记录
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 'BSC', 
 '0x890abcdef1234567890abcdef1234567890abcdef1234567897', 
 '0x1aE0EA34a72D944a8C7603FfB3eC30a6669E454C', '500000000000000000',
 NULL, 'BNB', 34990123, '2026-01-06 08:15:00',
 45, 'CONFIRMED', 1, '2026-01-06 08:15:00', '2026-01-06 08:20:00'),

-- USDT (BSC) 充值记录
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 'BSC', 
 '0x0abcdef1234567890abcdef1234567890abcdef1234567899', 
 '0x1aE0EA34a72D944a8C7603FfB3eC30a6669E454C', '5000000000000000000000',
 '0x55d398326f99059fF775485246999027B3197955', 'USDT', 34992789, '2026-01-08 13:45:00',
 38, 'CONFIRMED', 1, '2026-01-08 13:45:00', '2026-01-08 13:51:00'),

-- MATIC 充值记录
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 'Polygon', 
 '0xabcdef12345678901234567890abcdef12345678901234567900', 
 '0x9b8f3d8c6b5a4e3d2c1b0a9f8e7d6c5b4a3d2e1f', '100000000000000000000',
 NULL, 'MATIC', 51990123, '2026-01-09 09:00:00',
 256, 'CONFIRMED', 1, '2026-01-09 09:00:00', '2026-01-09 09:12:00'),

-- 待确认的充值（刚监听到）
('0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', 'ETH', 
 '0xf12345678901234567890abcdef12345678901234567905', 
 '0x8c4c7b62f7c9e4c6a4c1d4e5f6a7b8c9d0e1f2a3', '200000000',
 '0xdAC17F958D2ee523a2206206994597C13D831ec7', 'USDT', 18896234, '2026-01-12 19:50:00',
 3, 'PENDING', 0, '2026-01-12 19:50:00', '2026-01-12 19:53:00'),

-- 交易钱包的充值
('0x5A0b54D5dc17e0AadC383d2db43B0a0D3E029c4c', 'ETH', 
 '0xef12345678901234567890abcdef12345678901234567904', 
 '0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', '500000000000000000',
 NULL, 'ETH', 18891456, '2026-01-06 14:20:00',
 95, 'CONFIRMED', 1, '2026-01-06 14:20:00', '2026-01-06 14:35:00'),

('0x5A0b54D5dc17e0AadC383d2db43B0a0D3E029c4c', 'ETH', 
 '0xcdef12345678901234567890abcdef12345678901234567902', 
 '0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb1', '500000000',
 '0xdAC17F958D2ee523a2206206994597C13D831ec7', 'USDT', 18893234, '2026-01-07 15:45:00',
 72, 'CONFIRMED', 1, '2026-01-07 15:45:00', '2026-01-07 15:57:00');

-- ====================================================================
-- 6. 更新代币元数据 - 添加更多代币和价格信息
-- ====================================================================
-- 更新已有代币的价格信息
UPDATE `token_metadata` SET 
    `current_price_usd` = 2450.50,
    `price_change_24h` = 2.35,
    `market_cap` = 295000000000.00,
    `volume_24h` = 15000000000.00,
    `price_updated_time` = '2026-01-12 20:00:00',
    `updated_time` = '2026-01-12 20:00:00'
WHERE `symbol` = 'ETH' AND `chain_type` = 'ETH';

UPDATE `token_metadata` SET 
    `current_price_usd` = 1.0005,
    `price_change_24h` = 0.02,
    `market_cap` = 95000000000.00,
    `volume_24h` = 45000000000.00,
    `price_updated_time` = '2026-01-12 20:00:00',
    `updated_time` = '2026-01-12 20:00:00'
WHERE `symbol` = 'USDT';

UPDATE `token_metadata` SET 
    `current_price_usd` = 1.0001,
    `price_change_24h` = -0.01,
    `market_cap` = 28000000000.00,
    `volume_24h` = 5000000000.00,
    `price_updated_time` = '2026-01-12 20:00:00',
    `updated_time` = '2026-01-12 20:00:00'
WHERE `symbol` = 'USDC';

UPDATE `token_metadata` SET 
    `current_price_usd` = 1.0003,
    `price_change_24h` = 0.01,
    `market_cap` = 5400000000.00,
    `volume_24h` = 150000000.00,
    `price_updated_time` = '2026-01-12 20:00:00',
    `updated_time` = '2026-01-12 20:00:00'
WHERE `symbol` = 'DAI';

UPDATE `token_metadata` SET 
    `current_price_usd` = 315.75,
    `price_change_24h` = 3.20,
    `market_cap` = 95000000000.00,
    `volume_24h` = 1200000000.00,
    `price_updated_time` = '2026-01-12 20:00:00',
    `updated_time` = '2026-01-12 20:00:00'
WHERE `symbol` = 'BNB' AND `chain_type` = 'BSC';

UPDATE `token_metadata` SET 
    `current_price_usd` = 0.8523,
    `price_change_24h` = 1.85,
    `market_cap` = 7800000000.00,
    `volume_24h` = 350000000.00,
    `price_updated_time` = '2026-01-12 20:00:00',
    `updated_time` = '2026-01-12 20:00:00'
WHERE `symbol` = 'MATIC';

-- 添加更多热门代币
INSERT INTO `token_metadata` (`chain_type`, `contract_address`, `symbol`, `name`, `decimals`, `logo_url`, `coingecko_id`, `current_price_usd`, `price_change_24h`, `market_cap`, `volume_24h`, `is_hot`, `display_order`, `price_updated_time`, `created_time`, `updated_time`) VALUES
-- Ethereum 生态
('ETH', '0x2260FAC5E5542a773Aa44fBCfeDf7C193bc2C599', 'WBTC', 'Wrapped Bitcoin', 8, 'https://assets.coingecko.com/coins/images/7598/small/wrapped_bitcoin_wbtc.png', 'wrapped-bitcoin', 90500.00, 1.45, 14500000000.00, 250000000.00, 1, 8, '2026-01-12 20:00:00', NOW(), NOW()),
('ETH', '0x514910771AF9Ca656af840dff83E8264EcF986CA', 'LINK', 'ChainLink Token', 18, 'https://assets.coingecko.com/coins/images/877/small/chainlink-new-logo.png', 'chainlink', 15.25, 2.80, 8500000000.00, 450000000.00, 1, 9, '2026-01-12 20:00:00', NOW(), NOW()),
('ETH', '0x1f9840a85d5aF5bf1D1762F925BDADdC4201F984', 'UNI', 'Uniswap', 18, 'https://assets.coingecko.com/coins/images/12504/small/uniswap-uni.png', 'uniswap', 8.75, -1.20, 6500000000.00, 180000000.00, 1, 10, '2026-01-12 20:00:00', NOW(), NOW()),
('ETH', '0x7Fc66500c84A76Ad7e9c93437bFc5Ac33E2DDaE9', 'AAVE', 'Aave Token', 18, 'https://assets.coingecko.com/coins/images/12645/small/AAVE.png', 'aave', 145.30, 3.50, 2100000000.00, 95000000.00, 1, 11, '2026-01-12 20:00:00', NOW(), NOW()),

-- BSC 生态
('BSC', '0x8AC76a51cc950d9822D68b83fE1Ad97B32Cd580d', 'USDC', 'USD Coin', 18, 'https://assets.coingecko.com/coins/images/6319/small/USD_Coin_icon.png', 'usd-coin', 1.0001, -0.01, 28000000000.00, 800000000.00, 1, 12, '2026-01-12 20:00:00', NOW(), NOW()),
('BSC', '0xe9e7CEA3DedcA5984780Bafc599bD69ADd087D56', 'BUSD', 'Binance USD', 18, 'https://assets.coingecko.com/coins/images/9576/small/BUSD.png', 'binance-usd', 1.0002, 0.00, 4500000000.00, 2500000000.00, 1, 13, '2026-01-12 20:00:00', NOW(), NOW()),
('BSC', '0x2170Ed0880ac9A755fd29B2688956BD959F933F8', 'ETH', 'Ethereum Token', 18, 'https://assets.coingecko.com/coins/images/279/small/ethereum.png', 'ethereum', 2450.50, 2.35, 295000000000.00, 1200000000.00, 1, 14, '2026-01-12 20:00:00', NOW(), NOW()),
('BSC', '0x0E09FaBB73Bd3Ade0a17ECC321fD13a19e81cE82', 'CAKE', 'PancakeSwap Token', 18, 'https://assets.coingecko.com/coins/images/12632/small/pancakeswap-cake-logo.png', 'pancakeswap-token', 3.45, -0.85, 580000000.00, 45000000.00, 1, 15, '2026-01-12 20:00:00', NOW(), NOW()),

-- Polygon 生态
('Polygon', '0xc2132D05D31c914a87C6611C10748AEb04B58e8F', 'USDT', 'Tether USD', 6, 'https://assets.coingecko.com/coins/images/325/small/Tether.png', 'tether', 1.0005, 0.02, 95000000000.00, 3500000000.00, 1, 16, '2026-01-12 20:00:00', NOW(), NOW()),
('Polygon', '0x2791Bca1f2de4661ED88A30C99A7a9449Aa84174', 'USDC', 'USD Coin', 6, 'https://assets.coingecko.com/coins/images/6319/small/USD_Coin_icon.png', 'usd-coin', 1.0001, -0.01, 28000000000.00, 650000000.00, 1, 17, '2026-01-12 20:00:00', NOW(), NOW()),
('Polygon', '0x7ceB23fD6bC0adD59E62ac25578270cFf1b9f619', 'WETH', 'Wrapped Ether', 18, 'https://assets.coingecko.com/coins/images/2518/small/weth.png', 'weth', 2450.50, 2.35, 7500000000.00, 420000000.00, 1, 18, '2026-01-12 20:00:00', NOW(), NOW());

-- ====================================================================
-- 7. 更新区块扫描状态
-- ====================================================================
UPDATE `block_scan_status` SET 
    `last_scanned_block` = 18896500,
    `latest_block` = 18896800,
    `scan_status` = 'RUNNING',
    `error_message` = NULL,
    `updated_time` = '2026-01-12 20:00:00'
WHERE `chain_type` = 'ETH';

UPDATE `block_scan_status` SET 
    `last_scanned_block` = 34993200,
    `latest_block` = 34993400,
    `scan_status` = 'RUNNING',
    `error_message` = NULL,
    `updated_time` = '2026-01-12 20:05:00'
WHERE `chain_type` = 'BSC';

UPDATE `block_scan_status` SET 
    `last_scanned_block` = 51991800,
    `latest_block` = 51992100,
    `scan_status` = 'RUNNING',
    `error_message` = NULL,
    `updated_time` = '2026-01-12 20:10:00'
WHERE `chain_type` = 'Polygon';

-- ====================================================================
-- 数据统计查询（验证数据）
-- ====================================================================
SELECT 
    '钱包地址配置' AS '数据表',
    COUNT(*) AS '记录数'
FROM `wallet_address_config`
UNION ALL
SELECT 
    '监听地址',
    COUNT(*)
FROM `watched_address`
UNION ALL
SELECT 
    '地址代币',
    COUNT(*)
FROM `address_token`
UNION ALL
SELECT 
    '交易记录',
    COUNT(*)
FROM `transaction`
UNION ALL
SELECT 
    '充值记录',
    COUNT(*)
FROM `deposit_record`
UNION ALL
SELECT 
    '代币元数据',
    COUNT(*)
FROM `token_metadata`
UNION ALL
SELECT 
    '区块链配置',
    COUNT(*)
FROM `chain_config`
UNION ALL
SELECT 
    '区块扫描状态',
    COUNT(*)
FROM `block_scan_status`;

-- ====================================================================
-- 按地址统计交易数据
-- ====================================================================
SELECT 
    address AS '钱包地址',
    chain_type AS '链类型',
    COUNT(*) AS '交易数量',
    SUM(CASE WHEN status = 'SUCCESS' THEN 1 ELSE 0 END) AS '成功交易',
    SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END) AS '待确认',
    SUM(CASE WHEN status = 'FAILED' THEN 1 ELSE 0 END) AS '失败交易'
FROM `transaction`
GROUP BY address, chain_type
ORDER BY address, chain_type;

-- ====================================================================
-- 按地址统计充值记录
-- ====================================================================
SELECT 
    address AS '充值地址',
    chain_type AS '链类型',
    COUNT(*) AS '充值次数',
    SUM(CASE WHEN status = 'CONFIRMED' THEN 1 ELSE 0 END) AS '已确认',
    SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END) AS '待确认'
FROM `deposit_record`
GROUP BY address, chain_type
ORDER BY address, chain_type;

SET FOREIGN_KEY_CHECKS = 1;

-- ====================================================================
-- 测试数据插入完成
-- ====================================================================
SELECT '✅ 测试数据已成功插入！' AS '状态',
       '包含 10 个钱包地址，15 笔交易，9 笔充值记录，18 种代币' AS '说明';

