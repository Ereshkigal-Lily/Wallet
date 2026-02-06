# Trust Wallet API 快速参考卡片

## 🚀 基础信息

- **基础 URL**：`http://localhost:8080`
- **认证方式**：无需登录
- **数据格式**：JSON
- **Swagger**：http://localhost:8080/swagger-ui/index.html

---

## 📌 常用接口速查

### 健康检查
```
GET /api/wallet/health
```

### 获取支持的链
```
GET /api/chain/supported
```

### 查询余额
```
GET /api/asset/native-balance?chainType=ETH&address=0x123...
```

### 查询代币价格
```
GET /api/market/price?chainType=ETH&contractAddress=
```

### 获取热门代币
```
GET /api/market/hot-tokens?chainType=ETH
```

### 搜索代币
```
GET /api/market/search?keyword=USDT
```

### 获取 CNY/USD 汇率
```
GET /api/fiat-rate/cny-usd
```

### 货币转换
```
GET /api/fiat-rate/convert?from=USD&to=CNY&amount=100
```

### 添加钱包配置
```
POST /api/wallet/config/add
Params: address=0x123...&chainType=ETH&label=我的钱包
```

### 构建交易
```
POST /api/transaction/build
Body: {
  "walletId": 1,
  "toAddress": "0x456...",
  "amount": "0.1"
}
```

### 估算 Gas
```
POST /api/transaction/estimate-gas
Body: {
  "chainType": "ETH",
  "fromAddress": "0x123...",
  "toAddress": "0x456...",
  "amount": "0.1"
}
```

### 广播交易
```
POST /api/transaction/broadcast
Body: {
  "chainType": "ETH",
  "signedTransaction": "0x..."
}
```

### 查询交易状态
```
GET /api/transaction/status?chainType=ETH&txHash=0x...
```

### 获取兑换报价
```
GET /api/swap/quote?chainType=ETH&fromToken=0x...&toToken=0x...&amount=1
```

---

## 🔢 状态码

| 状态码 | 说明 |
|-------|------|
| 200 | 成功 |
| 400 | 参数错误 |
| 404 | 资源不存在 |
| 500 | 服务器错误 |

---

## 🌍 支持的链

| 链类型 | 链名称 | Chain ID | 原生币 |
|--------|--------|----------|--------|
| ETH | Ethereum | 1 | ETH |
| BSC | BNB Chain | 56 | BNB |
| Polygon | Polygon | 137 | MATIC |

---

## 💱 支持的法币

USD, CNY, EUR, JPY, GBP, KRW, HKD, AUD, CAD, SGD, CHF, SEK, NZD

---

## 🧪 测试数据

### 测试地址
```
0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb
```

### 常用合约
```
USDT(ETH): 0xdac17f958d2ee523a2206206994597c13d831ec7
USDC(ETH): 0xa0b86991c6218b36c1d19d4a2e9eb0ce3606eb48
```

---

## 💡 快速测试命令

### cURL 测试

```bash
# 健康检查
curl http://localhost:8080/api/wallet/health

# 查询余额
curl "http://localhost:8080/api/asset/native-balance?chainType=ETH&address=0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb"

# 获取热门代币
curl "http://localhost:8080/api/market/hot-tokens?chainType=ETH"

# 获取汇率
curl http://localhost:8080/api/fiat-rate/cny-usd
```

### PowerShell 测试

```powershell
# 健康检查
Invoke-RestMethod http://localhost:8080/api/wallet/health

# 查询余额
Invoke-RestMethod "http://localhost:8080/api/asset/native-balance?chainType=ETH&address=0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb"

# 获取热门代币
Invoke-RestMethod "http://localhost:8080/api/market/hot-tokens?chainType=ETH"

# 获取汇率
Invoke-RestMethod http://localhost:8080/api/fiat-rate/cny-usd
```

---

## 📋 接口分类

### 基础功能 (2)
- 健康检查
- 使用说明

### 钱包管理 (5)
- 添加配置
- 查询配置
- 更新标签
- 设置监听
- 删除配置

### 资产管理 (7)
- 获取钱包资产
- 查询原生币余额
- 查询 Token 余额
- 获取 Token 列表
- 添加 Token
- 隐藏 Token
- 获取 Token 元数据

### 交易管理 (7)
- 构建交易
- 估算 Gas
- 广播交易
- 查询交易状态
- 获取交易历史
- 获取交易详情
- 根据哈希查询

### 代币行情 (4)
- 获取热门代币
- 搜索代币
- 获取代币价格
- 获取代币详情

### 代币兑换 (3)
- 获取兑换报价
- 构建兑换交易
- 获取支持的代币

### 法币汇率 (7)
- CNY/USD 汇率
- 获取法币汇率
- 货币转换
- 批量获取汇率
- 支持的法币列表
- 清除缓存
- 健康检查

### 钱包地址 (4)
- 添加监听地址
- 移除监听地址
- 获取地址余额
- 获取地址列表

### 充值记录 (2)
- 获取充值历史
- 获取待确认充值

### 区块链网络 (2)
- 获取链列表
- 获取链信息

---

## 📱 响应格式

### 成功响应
```json
{
  "code": 200,
  "msg": "成功",
  "data": {}
}
```

### 失败响应
```json
{
  "code": 500,
  "msg": "错误信息",
  "data": null
}
```

---

## 🔐 安全要点

✅ 私钥在客户端生成  
✅ 私钥永不离开客户端  
✅ 交易在客户端签名  
✅ 后端仅广播已签名交易  
✅ 地址配置是可选的  

---

## 📚 完整文档

- **详细文档**：`API接口文档.md`
- **调试指南**：`Apifox调试指南.md`
- **Swagger**：http://localhost:8080/swagger-ui/index.html

---

**快速参考版本**：v1.0  
**最后更新**：2026-01-10

