# Trust Wallet 去中心化钱包 API 接口文档

## 📋 文档说明

- **项目名称**：Trust Wallet 去中心化钱包
- **API 版本**：v1.0
- **基础 URL**：`http://localhost:8080`
- **认证方式**：无需登录（去中心化模式）
- **数据格式**：JSON
- **编码格式**：UTF-8

---

## 🌐 统一响应格式

### 成功响应

```json
{
  "code": 200,
  "msg": "成功",
  "data": { /* 业务数据 */ }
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

### 响应码说明

| 状态码 | 说明 |
|-------|------|
| 200 | 成功 |
| 400 | 参数错误 |
| 404 | 资源不存在 |
| 500 | 服务器错误 |

---

## 1️⃣ 钱包地址配置

### 1.1 添加地址配置

**接口说明**：将钱包地址添加到后端配置（可选功能，用于监听交易等）

**请求方式**：`POST`

**接口地址**：`/api/wallet/config/add`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| address | String | 是 | 钱包地址 |
| chainType | String | 是 | 链类型（ETH/BSC/Polygon） |
| label | String | 否 | 地址标签 |

**请求示例**：

```bash
curl -X POST "http://localhost:8080/api/wallet/config/add?address=0x123...&chainType=ETH&label=我的钱包"
```

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "id": 1,
    "address": "0x123...",
    "chainType": "ETH",
    "label": "我的钱包",
    "isWatching": 1,
    "createdTime": "2026-01-10T18:00:00",
    "updatedTime": "2026-01-10T18:00:00"
  }
}
```

---

### 1.2 查询地址配置

**请求方式**：`GET`

**接口地址**：`/api/wallet/config`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| address | String | 是 | 钱包地址 |
| chainType | String | 是 | 链类型 |

**请求示例**：

```bash
curl "http://localhost:8080/api/wallet/config?address=0x123...&chainType=ETH"
```

---

### 1.3 更新地址标签

**请求方式**：`PUT`

**接口地址**：`/api/wallet/config/label`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| address | String | 是 | 钱包地址 |
| chainType | String | 是 | 链类型 |
| newLabel | String | 是 | 新标签 |

---

### 1.4 设置监听状态

**请求方式**：`PUT`

**接口地址**：`/api/wallet/config/watching`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| address | String | 是 | 钱包地址 |
| chainType | String | 是 | 链类型 |
| isWatching | Integer | 是 | 是否监听（0-否，1-是） |

---

### 1.5 删除地址配置

**请求方式**：`DELETE`

**接口地址**：`/api/wallet/config`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| address | String | 是 | 钱包地址 |
| chainType | String | 是 | 链类型 |

---

### 1.6 使用说明

**请求方式**：`GET`

**接口地址**：`/api/wallet/info`

**响应示例**：

```json
{
  "code": 200,
  "data": "去中心化钱包模式说明：\n\n1. 钱包生成：使用客户端..."
}
```

---

### 1.7 健康检查

**请求方式**：`GET`

**接口地址**：`/api/wallet/health`

---

## 2️⃣ 资产管理

### 2.1 获取钱包资产

**接口说明**：获取指定钱包的所有资产信息

**请求方式**：`GET`

**接口地址**：`/api/asset/wallet/{walletId}`

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| walletId | Long | 是 | 钱包ID |

**请求示例**：

```bash
curl "http://localhost:8080/api/asset/wallet/1"
```

**响应示例**：

```json
{
  "code": 200,
  "data": {
    "nativeBalance": "1.5",
    "nativeSymbol": "ETH",
    "tokens": [
      {
        "symbol": "USDT",
        "balance": "1000.00",
        "contractAddress": "0x..."
      }
    ],
    "totalValueUsd": 5000.00
  }
}
```

---

### 2.2 获取原生代币余额

**请求方式**：`GET`

**接口地址**：`/api/asset/native-balance`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| chainType | String | 是 | 链类型 |
| address | String | 是 | 钱包地址 |

**请求示例**：

```bash
curl "http://localhost:8080/api/asset/native-balance?chainType=ETH&address=0x123..."
```

**响应示例**：

```json
{
  "code": 200,
  "data": "1.5"
}
```

---

### 2.3 获取 Token 余额

**请求方式**：`GET`

**接口地址**：`/api/asset/token-balance`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| chainType | String | 是 | 链类型 |
| address | String | 是 | 钱包地址 |
| tokenContractAddress | String | 是 | Token 合约地址 |

**响应示例**：

```json
{
  "code": 200,
  "data": {
    "balance": "1000.00",
    "symbol": "USDT",
    "decimals": 6,
    "balanceRaw": "1000000000"
  }
}
```

---

### 2.4 获取 Token 列表

**请求方式**：`GET`

**接口地址**：`/api/asset/token-list/{walletId}`

---

### 2.5 添加 Token

**请求方式**：`POST`

**接口地址**：`/api/asset/add-token`

**请求体**：

```json
{
  "walletId": 1,
  "tokenContractAddress": "0x...",
  "tokenSymbol": "USDT",
  "decimals": 6
}
```

---

### 2.6 隐藏 Token

**请求方式**：`POST`

**接口地址**：`/api/asset/hide-token`

**请求体**：

```json
{
  "walletId": 1,
  "tokenId": 1
}
```

---

### 2.7 获取 Token 元数据

**请求方式**：`GET`

**接口地址**：`/api/asset/token-metadata`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| chainType | String | 是 | 链类型 |
| tokenContractAddress | String | 是 | Token 合约地址 |

**响应示例**：

```json
{
  "code": 200,
  "data": {
    "name": "Tether USD",
    "symbol": "USDT",
    "decimals": 6,
    "totalSupply": "83000000000000000"
  }
}
```

---

## 3️⃣ 交易管理

### 3.1 构建交易

**接口说明**：构建转账交易信息（客户端签名后广播）

**请求方式**：`POST`

**接口地址**：`/api/transaction/build`

**请求体**：

```json
{
  "walletId": 1,
  "toAddress": "0x456...",
  "amount": "0.1",
  "tokenContractAddress": null
}
```

**响应示例**：

```json
{
  "code": 200,
  "data": {
    "from": "0x123...",
    "to": "0x456...",
    "value": "100000000000000000",
    "gasPrice": "20000000000",
    "gasLimit": "21000",
    "nonce": 5,
    "chainId": 1,
    "data": "0x"
  }
}
```

---

### 3.2 估算 Gas 费用

**请求方式**：`POST`

**接口地址**：`/api/transaction/estimate-gas`

**请求体**：

```json
{
  "chainType": "ETH",
  "fromAddress": "0x123...",
  "toAddress": "0x456...",
  "amount": "0.1",
  "tokenContractAddress": null
}
```

**响应示例**：

```json
{
  "code": 200,
  "data": {
    "gasLimit": "21000",
    "gasPrice": "20000000000",
    "gasFeeEth": "0.00042",
    "gasFeeUsd": 1.05
  }
}
```

---

### 3.3 广播交易

**接口说明**：将客户端签名后的交易广播到区块链网络

**请求方式**：`POST`

**接口地址**：`/api/transaction/broadcast`

**请求体**：

```json
{
  "chainType": "ETH",
  "signedTransaction": "0xf86c..."
}
```

**响应示例**：

```json
{
  "code": 200,
  "data": "0x123abc..." // 交易哈希
}
```

---

### 3.4 查询交易状态

**请求方式**：`GET`

**接口地址**：`/api/transaction/status`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| chainType | String | 是 | 链类型 |
| txHash | String | 是 | 交易哈希 |

**响应示例**：

```json
{
  "code": 200,
  "data": {
    "txHash": "0x123...",
    "status": "SUCCESS",
    "blockNumber": 12345678,
    "confirmations": 12,
    "gasUsed": "21000",
    "from": "0x123...",
    "to": "0x456...",
    "value": "0.1"
  }
}
```

---

### 3.5 获取交易历史

**请求方式**：`GET`

**接口地址**：`/api/transaction/history/{walletId}`

---

### 3.6 获取交易详情

**请求方式**：`GET`

**接口地址**：`/api/transaction/{transactionId}`

---

### 3.7 根据哈希获取交易

**请求方式**：`GET`

**接口地址**：`/api/transaction/by-hash`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| txHash | String | 是 | 交易哈希 |

---

## 4️⃣ 代币行情

### 4.1 获取热门代币

**接口说明**：获取热门代币列表及价格信息

**请求方式**：`GET`

**接口地址**：`/api/market/hot-tokens`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| chainType | String | 否 | 链类型（不传则返回所有） |

**请求示例**：

```bash
curl "http://localhost:8080/api/market/hot-tokens?chainType=ETH"
```

**响应示例**：

```json
{
  "code": 200,
  "data": [
    {
      "symbol": "ETH",
      "name": "Ethereum",
      "chainType": "ETH",
      "contractAddress": null,
      "currentPriceUsd": 2500.00,
      "currentPriceCny": 18100.00,
      "priceChange24h": 2.5,
      "marketCap": 300000000000,
      "volume24h": 15000000000,
      "logoUrl": "https://...",
      "isHot": true
    }
  ]
}
```

---

### 4.2 搜索代币

**请求方式**：`GET`

**接口地址**：`/api/market/search`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| keyword | String | 是 | 搜索关键词（代币名称或符号） |

**请求示例**：

```bash
curl "http://localhost:8080/api/market/search?keyword=USDT"
```

---

### 4.3 获取代币价格

**请求方式**：`GET`

**接口地址**：`/api/market/price`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| chainType | String | 是 | 链类型 |
| contractAddress | String | 否 | 合约地址（原生币可不传） |

**响应示例**：

```json
{
  "code": 200,
  "data": {
    "symbol": "ETH",
    "priceUsd": 2500.00,
    "priceCny": 18100.00,
    "priceChange24h": 2.5,
    "marketCap": 300000000000,
    "volume24h": 15000000000,
    "updatedTime": "2026-01-10T18:00:00"
  }
}
```

---

### 4.4 获取代币详细信息

**请求方式**：`GET`

**接口地址**：`/api/market/token-info`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| chainType | String | 是 | 链类型 |
| contractAddress | String | 否 | 合约地址 |

---

## 5️⃣ 代币兑换（DEX）

### 5.1 获取兑换报价

**接口说明**：获取代币兑换的实时报价

**请求方式**：`GET`

**接口地址**：`/api/swap/quote`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| chainType | String | 是 | 链类型 |
| fromToken | String | 是 | 源代币地址 |
| toToken | String | 是 | 目标代币地址 |
| amount | String | 是 | 兑换数量 |

**请求示例**：

```bash
curl "http://localhost:8080/api/swap/quote?chainType=ETH&fromToken=0x...&toToken=0x...&amount=100"
```

**响应示例**：

```json
{
  "code": 200,
  "data": {
    "fromTokenAmount": "100",
    "toTokenAmount": "2485.5",
    "estimatedGas": "150000",
    "price": "24.855",
    "protocols": ["Uniswap", "Sushiswap"]
  }
}
```

---

### 5.2 构建兑换交易

**请求方式**：`POST`

**接口地址**：`/api/swap/build`

**请求参数**：

| 参数名 | 类型 | 必填 | 默认值 | 说明 |
|-------|------|------|--------|------|
| chainType | String | 是 | - | 链类型 |
| fromToken | String | 是 | - | 源代币地址 |
| toToken | String | 是 | - | 目标代币地址 |
| amount | String | 是 | - | 兑换数量 |
| fromAddress | String | 是 | - | 发送地址 |
| slippage | String | 否 | 1 | 滑点容忍度（%） |

**响应示例**：

```json
{
  "code": 200,
  "data": {
    "from": "0x123...",
    "to": "0x1inch...",
    "data": "0x...",
    "value": "0",
    "gasPrice": "20000000000",
    "gasLimit": "150000"
  }
}
```

---

### 5.3 获取支持的代币

**请求方式**：`GET`

**接口地址**：`/api/swap/tokens`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| chainType | String | 是 | 链类型 |

**响应示例**：

```json
{
  "code": 200,
  "data": {
    "tokens": [
      {
        "address": "0x...",
        "symbol": "USDT",
        "name": "Tether USD",
        "decimals": 6,
        "logoURI": "https://..."
      }
    ]
  }
}
```

---

## 6️⃣ 法币汇率

### 6.1 获取 CNY/USD 汇率

**请求方式**：`GET`

**接口地址**：`/api/fiat-rate/cny-usd`

**响应示例**：

```json
{
  "code": 200,
  "data": {
    "baseCurrency": "USD",
    "targetCurrency": "CNY",
    "rate": 7.2456,
    "description": "1 USD = 7.2456 CNY",
    "reverseRate": 0.138,
    "reverseDescription": "1 CNY = 0.138 USD"
  }
}
```

---

### 6.2 获取法币汇率

**请求方式**：`GET`

**接口地址**：`/api/fiat-rate/rate`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| from | String | 是 | 基础货币（如 USD） |
| to | String | 是 | 目标货币（如 CNY） |

**请求示例**：

```bash
curl "http://localhost:8080/api/fiat-rate/rate?from=USD&to=EUR"
```

---

### 6.3 货币转换

**请求方式**：`GET`

**接口地址**：`/api/fiat-rate/convert`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| from | String | 是 | 原货币 |
| to | String | 是 | 目标货币 |
| amount | BigDecimal | 是 | 金额 |

**请求示例**：

```bash
curl "http://localhost:8080/api/fiat-rate/convert?from=USD&to=CNY&amount=100"
```

**响应示例**：

```json
{
  "code": 200,
  "data": {
    "fromAmount": 100,
    "fromCurrency": "USD",
    "toAmount": 724.56,
    "toCurrency": "CNY",
    "rate": 7.2456,
    "calculation": "100 USD × 7.2456 = 724.56 CNY"
  }
}
```

---

### 6.4 批量获取汇率

**请求方式**：`GET`

**接口地址**：`/api/fiat-rate/rates`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| base | String | 是 | 基础货币 |
| targets | String | 是 | 目标货币列表（逗号分隔） |

**请求示例**：

```bash
curl "http://localhost:8080/api/fiat-rate/rates?base=USD&targets=CNY,EUR,JPY"
```

---

### 6.5 获取支持的法币

**请求方式**：`GET`

**接口地址**：`/api/fiat-rate/supported`

---

### 6.6 清除汇率缓存

**请求方式**：`POST`

**接口地址**：`/api/fiat-rate/cache/clear`

---

### 6.7 健康检查

**请求方式**：`GET`

**接口地址**：`/api/fiat-rate/health`

---

## 7️⃣ 汇率管理（新版）

### 7.1 获取汇率

**接口说明**：获取指定币种对的实时汇率（支持加密货币和法币）

**请求方式**：`GET`

**接口地址**：`/api/rate/get`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| fromSymbol | String | 是 | 源币种符号（如 BTC、ETH、USD） |
| toSymbol | String | 是 | 目标币种符号（如 USDT、CNY） |

**请求示例**：

```bash
curl "http://localhost:8080/api/rate/get?fromSymbol=BTC&toSymbol=USD"
```

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "fromSymbol": "BTC",
    "toSymbol": "USD",
    "rate": 0.000042,
    "provider": "CoinGecko",
    "timestamp": 1704892800000
  }
}
```

---

### 7.2 批量获取汇率

**接口说明**：批量获取指定源币种到多个目标币种的汇率

**请求方式**：`POST`

**接口地址**：`/api/rate/batch`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| fromSymbol | String | 是 | 源币种符号（Query参数） |
| toSymbols | Array[String] | 是 | 目标币种列表（Body，JSON数组） |

**请求示例**：

```bash
curl -X POST "http://localhost:8080/api/rate/batch?fromSymbol=ETH" \
  -H "Content-Type: application/json" \
  -d '["USD", "CNY", "EUR"]'
```

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "USD": {
      "fromSymbol": "ETH",
      "toSymbol": "USD",
      "rate": 0.00040,
      "provider": "CoinGecko",
      "timestamp": 1704892800000
    },
    "CNY": {
      "fromSymbol": "ETH",
      "toSymbol": "CNY",
      "rate": 0.000055,
      "provider": "CoinGecko",
      "timestamp": 1704892800000
    }
  }
}
```

---

### 7.3 币种转换

**接口说明**：将指定金额从源币种转换为目标币种

**请求方式**：`POST`

**接口地址**：`/api/rate/convert`

**请求体**：

```json
{
  "fromSymbol": "BTC",
  "toSymbol": "USD",
  "amount": 0.5
}
```

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| fromSymbol | String | 是 | 源币种符号 |
| toSymbol | String | 是 | 目标币种符号 |
| amount | BigDecimal | 是 | 金额 |

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "fromSymbol": "BTC",
    "toSymbol": "USD",
    "amount": 0.5,
    "convertedAmount": 21000.00,
    "rate": 0.000042,
    "provider": "CoinGecko",
    "timestamp": 1704892800000
  }
}
```

---

### 7.4 计算资产总估值

**接口说明**：计算多个币种资产的总估值（按指定法币）

**请求方式**：`POST`

**接口地址**：`/api/rate/total-value`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| targetCurrency | String | 是 | 目标法币（如 USD、CNY） |
| assets | Map | 是 | 资产映射（Body，JSON对象） |

**请求体**：

```json
{
  "BTC": 0.5,
  "ETH": 2.0,
  "USDT": 1000
}
```

**请求示例**：

```bash
curl -X POST "http://localhost:8080/api/rate/total-value?targetCurrency=USD" \
  -H "Content-Type: application/json" \
  -d '{
    "BTC": 0.5,
    "ETH": 2.0,
    "USDT": 1000
  }'
```

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "targetCurrency": "USD",
    "totalValue": 53300.00,
    "assetCount": 3
  }
}
```

---

### 7.5 获取支持的币种列表

**接口说明**：获取系统支持的所有加密货币和法币列表

**请求方式**：`GET`

**接口地址**：`/api/rate/supported-currencies`

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "cryptocurrencies": ["BTC", "ETH", "BNB", "USDT", "USDC", "DAI", "LINK", "UNI", "MATIC", "AVAX"],
    "fiatCurrencies": ["USD", "CNY", "EUR", "GBP", "JPY", "KRW", "SGD", "HKD"],
    "provider": "CoinGecko"
  }
}
```

---

### 7.6 清除汇率缓存

**接口说明**：清除所有汇率缓存数据

**请求方式**：`POST`

**接口地址**：`/api/rate/cache/clear`

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": "缓存已清除"
}
```

---

### 7.7 清除指定币种对的缓存

**接口说明**：清除指定币种对的汇率缓存

**请求方式**：`DELETE`

**接口地址**：`/api/rate/cache`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| fromSymbol | String | 是 | 源币种符号 |
| toSymbol | String | 是 | 目标币种符号 |

**请求示例**：

```bash
curl -X DELETE "http://localhost:8080/api/rate/cache?fromSymbol=BTC&toSymbol=USD"
```

---

### 7.8 检查汇率提供商状态

**接口说明**：检查汇率提供商是否可用

**请求方式**：`GET`

**接口地址**：`/api/rate/provider/status`

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "provider": "CoinGecko",
    "available": true
  }
}
```

---

### 7.9 获取常用币种价格

**接口说明**：获取常用加密货币的美元价格

**请求方式**：`GET`

**接口地址**：`/api/rate/prices`

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "BTC": 42000.00,
    "ETH": 2500.00,
    "USDT": 1.00,
    "BNB": 300.00,
    "USDC": 1.00
  }
}
```

---

### 7.10 获取市场行情摘要

**接口说明**：获取主要币种的市场行情摘要（多币种对多法币）

**请求方式**：`GET`

**接口地址**：`/api/rate/market-summary`

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "BTC": {
      "USD": 42000.00,
      "CNY": 304200.00,
      "EUR": 38500.00
    },
    "ETH": {
      "USD": 2500.00,
      "CNY": 18125.00,
      "EUR": 2291.67
    }
  }
}
```

---

## 8️⃣ 钱包地址管理

### 7.1 添加监听地址

**请求方式**：`POST`

**接口地址**：`/api/wallet-address/add`

**请求体**：

```json
{
  "address": "0x123...",
  "chainType": "ETH",
  "label": "我的地址"
}
```

---

### 7.2 移除监听地址

**请求方式**：`DELETE`

**接口地址**：`/api/wallet-address/remove`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| address | String | 是 | 钱包地址 |
| chainType | String | 是 | 链类型 |

---

### 7.3 获取地址余额

**请求方式**：`GET`

**接口地址**：`/api/wallet-address/balance`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| address | String | 是 | 钱包地址 |
| chainType | String | 是 | 链类型 |

---

### 7.4 获取监听地址列表

**请求方式**：`GET`

**接口地址**：`/api/wallet-address/list`

**接口说明**：获取所有监听地址列表，可按链类型筛选（去中心化模式，无需 userId）

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| chainType | String | 否 | 链类型（如 ETH、BSC），不传则返回所有链的监听地址 |

**请求示例**：

```bash
# 获取所有监听地址
curl "http://localhost:8080/api/wallet-address/list"

# 获取指定链的监听地址
curl "http://localhost:8080/api/wallet-address/list?chainType=ETH"
```

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": [
    {
      "id": 2001,
      "address": "0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb",
      "chainType": "ETH",
      "label": "测试地址1",
      "isWatching": 1,
      "lastScanBlock": 0,
      "createdTime": "2026-01-18T10:00:00",
      "updatedTime": "2026-01-18T10:00:00"
    }
  ]
}
```

---

## 8️⃣ 充值记录

### 8.1 获取充值历史

**请求方式**：`GET`

**接口地址**：`/api/deposit/history`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| address | String | 是 | 钱包地址 |
| chainType | String | 是 | 链类型 |

**响应示例**：

```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "address": "0x123...",
      "chainType": "ETH",
      "txHash": "0xabc...",
      "fromAddress": "0x456...",
      "amount": 1.5,
      "tokenSymbol": "ETH",
      "status": "CONFIRMED",
      "confirmations": 12,
      "blockNumber": 12345678,
      "createdTime": "2026-01-10T18:00:00"
    }
  ]
}
```

---

### 8.2 获取待确认充值

**请求方式**：`GET`

**接口地址**：`/api/deposit/pending`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| chainType | String | 是 | 链类型 |

---

## 9️⃣ 区块链网络

### 9.1 获取支持的链列表

**请求方式**：`GET`

**接口地址**：`/api/chain/supported`

**响应示例**：

```json
{
  "code": 200,
  "data": [
    {
      "chainType": "ETH",
      "chainName": "Ethereum",
      "chainId": 1,
      "nativeSymbol": "ETH",
      "rpcUrl": "https://...",
      "explorerUrl": "https://etherscan.io"
    },
    {
      "chainType": "BSC",
      "chainName": "BNB Smart Chain",
      "chainId": 56,
      "nativeSymbol": "BNB",
      "rpcUrl": "https://...",
      "explorerUrl": "https://bscscan.com"
    }
  ]
}
```

---

### 9.2 获取链信息

**请求方式**：`GET`

**接口地址**：`/api/chain/info/{chainType}`

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| chainType | String | 是 | 链类型（ETH/BSC/Polygon） |

**请求示例**：

```bash
curl "http://localhost:8080/api/chain/info/ETH"
```

---

## 🔗 链配置管理

### 10.1 获取所有启用的链配置

**接口说明**：返回所有已启用的区块链配置列表

**请求方式**：`GET`

**接口地址**：`/api/chain/config/list`

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": [
    {
      "id": 1,
      "chainType": "ETH",
      "chainName": "Ethereum",
      "chainId": 1,
      "nativeSymbol": "ETH",
      "rpcUrl": "https://eth-mainnet.g.alchemy.com/v2/xxx",
      "explorerUrl": "https://etherscan.io",
      "isEnabled": 1,
      "createdTime": "2026-01-10T10:00:00",
      "updatedTime": "2026-01-10T10:00:00"
    }
  ]
}
```

---

### 10.2 获取指定链配置

**接口说明**：根据链类型获取区块链配置详情

**请求方式**：`GET`

**接口地址**：`/api/chain/config/{chainType}`

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| chainType | String | 是 | 链类型（如 ETH、BSC） |

**请求示例**：

```bash
curl "http://localhost:8080/api/chain/config/ETH"
```

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "id": 1,
    "chainType": "ETH",
    "chainName": "Ethereum",
    "chainId": 1,
    "nativeSymbol": "ETH",
    "rpcUrl": "https://eth-mainnet.g.alchemy.com/v2/xxx",
    "explorerUrl": "https://etherscan.io",
    "isEnabled": 1
  }
}
```

---

### 10.3 创建链配置

**接口说明**：添加新的区块链配置

**请求方式**：`POST`

**接口地址**：`/api/chain/config`

**请求体**：

```json
{
  "chainType": "ARB",
  "chainName": "Arbitrum One",
  "chainId": 42161,
  "nativeSymbol": "ETH",
  "rpcUrl": "https://arb1.arbitrum.io/rpc",
  "explorerUrl": "https://arbiscan.io",
  "isEnabled": 1
}
```

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| chainType | String | 是 | 链类型（唯一） |
| chainName | String | 是 | 链名称 |
| chainId | Integer | 是 | 链ID |
| nativeSymbol | String | 是 | 原生币符号 |
| rpcUrl | String | 是 | RPC节点URL |
| explorerUrl | String | 否 | 区块浏览器URL |
| isEnabled | Integer | 否 | 是否启用（1-启用，0-禁用，默认1） |

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "id": 5,
    "chainType": "ARB",
    "chainName": "Arbitrum One",
    "chainId": 42161,
    "nativeSymbol": "ETH",
    "rpcUrl": "https://arb1.arbitrum.io/rpc",
    "explorerUrl": "https://arbiscan.io",
    "isEnabled": 1,
    "createdTime": "2026-01-16T12:00:00",
    "updatedTime": "2026-01-16T12:00:00"
  }
}
```

---

### 10.4 更新链配置

**接口说明**：修改已存在的区块链配置

**请求方式**：`PUT`

**接口地址**：`/api/chain/config/{id}`

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| id | Long | 是 | 配置ID |

**请求体**：

```json
{
  "chainName": "Ethereum Mainnet",
  "rpcUrl": "https://new-rpc-url.com",
  "explorerUrl": "https://etherscan.io"
}
```

---

### 10.5 启用/禁用链

**接口说明**：切换区块链配置的启用状态

**请求方式**：`PATCH`

**接口地址**：`/api/chain/config/{id}/enabled`

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| id | Long | 是 | 配置ID |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| isEnabled | Integer | 是 | 是否启用（1-启用，0-禁用） |

**请求示例**：

```bash
curl -X PATCH "http://localhost:8080/api/chain/config/1/enabled?isEnabled=0"
```

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": "链已禁用"
}
```

---

### 10.6 删除链配置

**接口说明**：删除指定的区块链配置

**请求方式**：`DELETE`

**接口地址**：`/api/chain/config/{id}`

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| id | Long | 是 | 配置ID |

**请求示例**：

```bash
curl -X DELETE "http://localhost:8080/api/chain/config/5"
```

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": "链配置删除成功"
}
```

---

### 10.7 检查链是否支持

**接口说明**：检查指定的链类型是否已配置且启用

**请求方式**：`GET`

**接口地址**：`/api/chain/config/check/{chainType}`

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| chainType | String | 是 | 链类型（如 ETH、BSC） |

**请求示例**：

```bash
curl "http://localhost:8080/api/chain/config/check/ETH"
```

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": true
}
```

---

## 📊 Tokenview 区块链服务

### 13.1 获取所有链最新区块高度

**接口说明**：从 Tokenview 获取所有支持链的最新区块高度

**请求方式**：`GET`

**接口地址**：`/api/tokenview/latest-heights`

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "BTC": "839000",
    "ETH": "19481566",
    "BSC": "39000000",
    "TRX": "58000000"
  }
}
```

---

### 13.2 获取指定链最新区块高度

**接口说明**：获取指定链的最新区块高度

**请求方式**：`GET`

**接口地址**：`/api/tokenview/latest-height/{chainType}`

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| chainType | String | 是 | 链类型（BTC、ETH、BSC等） |

**请求示例**：

```bash
curl "http://localhost:8080/api/tokenview/latest-height/ETH"
```

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "chainType": "ETH",
    "latestHeight": 19481566,
    "success": true
  }
}
```

---

### 13.3 获取可用的链列表

**接口说明**：获取所有可用的链及其最新区块高度（排除高度为0的链）

**请求方式**：`GET`

**接口地址**：`/api/tokenview/available-chains`

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "BTC": 839000,
    "ETH": 19481566,
    "BSC": 39000000,
    "TRX": 58000000
  }
}
```

---

### 13.4 检查链同步状态

**接口说明**：检查链的区块高度是否与 Tokenview 同步

**请求方式**：`GET`

**接口地址**：`/api/tokenview/sync-status/{chainType}`

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| chainType | String | 是 | 链类型 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| localBlockHeight | Long | 是 | 本地区块高度 |
| maxDiff | Integer | 否 | 最大允许差异（默认10） |

**请求示例**：

```bash
curl "http://localhost:8080/api/tokenview/sync-status/ETH?localBlockHeight=19481560&maxDiff=10"
```

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "chainType": "ETH",
    "localBlockHeight": 19481560,
    "latestHeight": 19481566,
    "synced": true,
    "maxDiff": 10,
    "blockDiff": 6
  }
}
```

---

### 13.5 清除缓存

**接口说明**：清除 Tokenview 区块高度缓存

**请求方式**：`POST`

**接口地址**：`/api/tokenview/cache/clear`

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": "缓存已清除"
}
```

---

### 13.6 健康检查

**接口说明**：检查 Tokenview 服务是否可用

**请求方式**：`GET`

**接口地址**：`/api/tokenview/health`

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "available": true,
    "service": "Tokenview",
    "apiUrl": "https://services.tokenview.io/vipapi"
  }
}
```

---

## 🔔 Tokenview 地址监控

### 14.1 设置 Webhook URL

**接口说明**：设置接收地址余额变化通知的 Webhook URL（必须是公网可访问的地址）

**请求方式**：`POST`

**接口地址**：`/api/tokenview/monitor/webhook-url`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| webhookUrl | String | 是 | Webhook 接收地址（如：https://your-domain.com/api/webhook/tokenview） |

**请求示例**：

```bash
curl -X POST "http://localhost:8080/api/tokenview/monitor/webhook-url" \
  -H "Content-Type: application/json" \
  -d '{
    "webhookUrl": "https://abc123.ngrok.io/api/webhook/tokenview"
  }'
```

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "success": true,
    "webhookUrl": "https://abc123.ngrok.io/api/webhook/tokenview"
  }
}
```

---

### 14.2 查询 Webhook URL

**请求方式**：`GET`

**接口地址**：`/api/tokenview/monitor/webhook-url`

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "webhookUrl": "https://abc123.ngrok.io/api/webhook/tokenview"
  }
}
```

---

### 14.3 添加监控地址

**接口说明**：添加需要监控的钱包地址（ETH地址会自动转为小写）

**请求方式**：`POST`

**接口地址**：`/api/tokenview/monitor/address/add`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| chainType | String | 是 | 链类型（ETH/BTC/TRX/BSC等） |
| address | String | 是 | 钱包地址 |

**请求示例**：

```bash
curl -X POST "http://localhost:8080/api/tokenview/monitor/address/add?chainType=ETH&address=0x5A0b54D5dc17e0AadC383d2db43B0a0D3E029c4c"
```

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "success": true,
    "chainType": "ETH",
    "address": "0x5a0b54d5dc17e0adc383d2db43b0a0d3e029c4c"
  }
}
```

---

### 14.4 删除监控地址

**请求方式**：`DELETE`

**接口地址**：`/api/tokenview/monitor/address/remove`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| chainType | String | 是 | 链类型 |
| address | String | 是 | 钱包地址 |

**请求示例**：

```bash
curl -X DELETE "http://localhost:8080/api/tokenview/monitor/address/remove?chainType=ETH&address=0x5A0b54D5dc17e0AadC383d2db43B0a0D3E029c4c"
```

---

### 14.5 查询监控地址列表

**请求方式**：`GET`

**接口地址**：`/api/tokenview/monitor/address/list`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| chainType | String | 是 | 链类型 |
| page | Integer | 否 | 页码（从0开始，默认0） |

**请求示例**：

```bash
curl "http://localhost:8080/api/tokenview/monitor/address/list?chainType=ETH&page=0"
```

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "page": 0,
    "size": 10,
    "total": 25,
    "list": [
      "0x5a0b54d5dc17e0adc383d2db43b0a0d3e029c4c",
      "0x742d35cc6634c0532925a3b844bc9e2385c532b0"
    ]
  }
}
```

---

### 14.6 批量添加监控地址

**请求方式**：`POST`

**接口地址**：`/api/tokenview/monitor/address/batch-add`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| chainType | String | 是 | 链类型（Query参数） |
| addresses | Array[String] | 是 | 地址列表（Body） |

**请求示例**：

```bash
curl -X POST "http://localhost:8080/api/tokenview/monitor/address/batch-add?chainType=ETH" \
  -H "Content-Type: application/json" \
  -d '[
    "0x5A0b54D5dc17e0AadC383d2db43B0a0D3E029c4c",
    "0x742d35cc6634c0532925a3b844bc9e2385c532b0"
  ]'
```

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "total": 2,
    "successCount": 2,
    "failCount": 0,
    "chainType": "ETH"
  }
}
```

---

### 14.7 批量删除监控地址

**请求方式**：`DELETE`

**接口地址**：`/api/tokenview/monitor/address/batch-remove`

**请求参数**：同批量添加

---

### 14.8 查询 Webhook 调用历史

**请求方式**：`GET`

**接口地址**：`/api/tokenview/monitor/webhook-history`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| chainType | String | 是 | 链类型 |
| page | Integer | 否 | 页码（从1开始，默认1） |

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "page": 1,
    "size": 100,
    "total": 150,
    "list": [
      {
        "coin": "ETH",
        "address": "0x5a0b54d5dc17e0adc383d2db43b0a0d3e029c4c",
        "txid": "0xabc123...",
        "height": 19481566,
        "confirmations": 12,
        "time": 1711006247,
        "statusCode": 200,
        "tryTimes": 1
      }
    ]
  }
}
```

---

### 14.9 获取支持的链类型

**请求方式**：`GET`

**接口地址**：`/api/tokenview/monitor/supported-chains`

**响应示例**：

```json
{
  "code": 200,
  "msg": "成功",
  "data": [
    "BTC",
    "ETH",
    "TRX",
    "LTC",
    "BCH",
    "DOGE",
    "ETC",
    "DASH",
    "USDT",
    "RVN",
    "BSC",
    "ARB"
  ]
}
```

---

## 🔔 Tokenview 交易监控

### 15.1 设置交易监控 Webhook URL

**接口说明**：设置接收交易监控通知的 Webhook URL（代币上链、大额异动、Web3 Event）

**请求方式**：`POST`

**接口地址**：`/api/tokenview/monitor/tx-monitor/webhook-url`

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| webhookUrl | String | 是 | Webhook 接收地址 |

**请求示例**：

```bash
curl -X POST "http://localhost:8080/api/tokenview/monitor/tx-monitor/webhook-url" \
  -H "Content-Type: application/json" \
  -d '{
    "webhookUrl": "https://abc123.ngrok.io/api/webhook/tokenview/tx"
  }'
```

---

## 📡 Webhook 通知接收

### 16.1 接收地址余额变化通知

**接口说明**：接收 Tokenview 推送的地址余额变化通知（由 Tokenview 调用，非用户调用）

**请求方式**：`POST`

**接口地址**：`/api/webhook/tokenview`

**请求头**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| X-Tokenview-Signature | String | 否 | HMAC SHA-256 签名（用于验证） |
| Content-Type | String | 是 | application/json |

**请求体示例**：

```json
{
  "address": "0x5a0b54d5dc17e0adc383d2db43b0a0d3e029c4c",
  "coin": "ETH",
  "txid": "0xabc123...",
  "value": "1000000000000000000",
  "height": 19481566,
  "time": 1711006247,
  "confirmations": 1,
  "tokenAddress": null,
  "tokenSymbol": null,
  "tokenValue": null
}
```

**响应**：

- 状态码：`200`
- 响应体：`"ok"`（必须返回非空文本）

**注意事项**：
1. 响应码必须是 200
2. 响应 body 必须返回非空文本（如 "ok"）
3. 如发送失败，Tokenview 会自动重试 3 次

---

### 16.2 接收交易监控通知

**接口说明**：接收代币上链、大额异动、Web3 Event 等交易监控通知

**请求方式**：`POST`

**接口地址**：`/api/webhook/tokenview/tx`

**请求头**：

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| X-Tokenview-Signature | String | 否 | HMAC SHA-256 签名 |
| X-Tokenview-TxChangeType | String | 是 | 消息类型（tokencreate/tokentransfervolume/event） |

**请求体示例（代币上链）**：

```json
{
  "txChangeType": "tokencreate",
  "coin": "ETH",
  "tokenAddress": "0xadff34ea821f1be68a610f9266733302c07c5d57",
  "tokenSymbol": "CAI",
  "tokenName": "Chain AI",
  "creator": "0x8d47eaac5f9ccbe55de70801439fdd4613d74289",
  "txid": "0xa6be4a5781cd7ff649b6191352c39f522bbdcfeb400506873b8336bbd9a74be8",
  "height": 19481566,
  "time": 1711006247,
  "confirmations": 1
}
```

**响应**：同地址余额变化通知

---

### 16.3 Webhook 测试接口

**请求方式**：`GET`

**接口地址**：`/api/webhook/tokenview/test`

**响应**：

```
Webhook endpoint is working
```

---

### 16.4 模拟 Webhook 通知（开发测试）

**请求方式**：`POST`

**接口地址**：`/api/webhook/tokenview/simulate`

**请求体**：同地址余额变化通知的请求体

---

## 📊 错误码说明

| 错误码 | 说明 |
|-------|------|
| PARAM_ERROR | 参数错误 |
| WALLET_NOT_FOUND | 钱包不存在 |
| ASSET_NOT_FOUND | 资产不存在 |
| ASSET_QUERY_FAILED | 资产查询失败 |
| TRANSACTION_BUILD_FAILED | 交易构建失败 |
| TRANSACTION_BROADCAST_FAILED | 交易广播失败 |
| TRANSACTION_QUERY_FAILED | 交易查询失败 |
| RATE_PROVIDER_ERROR | 汇率服务错误 |
| CURRENCY_NOT_SUPPORTED | 不支持的货币 |
| SYSTEM_ERROR | 系统错误 |

---

## 🔐 安全说明

### 去中心化架构

1. **私钥管理**
   - 私钥和助记词完全由客户端生成和管理
   - 后端永不接触私钥
   - 使用 ethers.js 或 web3.js 在客户端生成钱包

2. **交易签名**
   - 所有交易在客户端使用私钥签名
   - 后端仅构建未签名交易数据
   - 签名后的交易由后端广播到区块链网络

3. **地址配置**
   - 后端仅存储地址配置信息（用于监听、标签等）
   - 地址配置是可选的，不影响钱包核心功能
   - 可以直接查询链上数据，无需先添加配置

---

## 🚀 快速开始

### 1. 客户端生成钱包

```javascript
// 使用 ethers.js 生成钱包
const wallet = ethers.Wallet.createRandom();
console.log('地址:', wallet.address);
console.log('私钥:', wallet.privateKey);
console.log('助记词:', wallet.mnemonic.phrase);

// 保存到客户端本地存储
localStorage.setItem('wallet', JSON.stringify({
  address: wallet.address,
  privateKey: wallet.privateKey, // 加密存储！
  mnemonic: wallet.mnemonic.phrase // 加密存储！
}));
```

### 2. 查询余额

```javascript
// 直接查询链上余额（无需后端配置）
const response = await fetch(
  `http://localhost:8080/api/asset/native-balance?chainType=ETH&address=${wallet.address}`
);
const result = await response.json();
console.log('余额:', result.data);
```

### 3. 发送交易

```javascript
// 步骤1: 构建交易
const buildResponse = await fetch('http://localhost:8080/api/transaction/build', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({
    walletId: 1,
    toAddress: '0x456...',
    amount: '0.1',
    tokenContractAddress: null
  })
});
const txData = await buildResponse.json();

// 步骤2: 客户端签名
const signedTx = await wallet.signTransaction(txData.data);

// 步骤3: 广播交易
const broadcastResponse = await fetch('http://localhost:8080/api/transaction/broadcast', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({
    chainType: 'ETH',
    signedTransaction: signedTx
  })
});
const txHash = await broadcastResponse.json();
console.log('交易哈希:', txHash.data);
```

---

## 📞 技术支持

- **Swagger 文档**：`http://localhost:8080/swagger-ui/index.html`
- **健康检查**：`http://localhost:8080/api/wallet/health`
- **使用说明**：`http://localhost:8080/api/wallet/info`

---

**文档版本**：v1.2  
**最后更新**：2026-01-18  
**维护者**：Trust Wallet Team  
**更新内容**：
- ✅ 新增汇率管理 API（7.1-7.10）- 新版汇率查询接口
- ✅ 新增链配置管理 API（10.1-10.7）- 区块链配置增删改查
- ✅ 新增 Tokenview 区块链服务 API（13.1-13.6）- 区块高度查询和同步检查
- ✅ 完善 Tokenview 地址监控 API（14.1-14.9）
- ✅ 完善 Tokenview 交易监控 API（15.1）
- ✅ 完善 Webhook 通知接收 API（16.1-16.4）
