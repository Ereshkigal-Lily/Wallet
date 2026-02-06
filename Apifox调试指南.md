# Trust Wallet API - Apifox 调试指南

## 📋 目录

1. [Apifox 简介](#apifox-简介)
2. [项目导入](#项目导入)
3. [环境配置](#环境配置)
4. [接口测试](#接口测试)
5. [常见问题](#常见问题)

---

## 🎯 Apifox 简介

Apifox 是一个集 API 文档、API 调试、API Mock、API 自动化测试于一体的协作平台。

**官网**：https://www.apifox.cn/

**下载地址**：https://www.apifox.cn/download/

---

## 📦 项目导入

### 方式一：导入 Swagger/OpenAPI 文档（推荐）

#### 1. 启动后端服务

```bash
cd trust-wallet
mvn spring-boot:run
```

#### 2. 访问 Swagger 文档

浏览器打开：`http://localhost:8080/swagger-ui/index.html`

#### 3. 获取 OpenAPI JSON

访问：`http://localhost:8080/v3/api-docs`

保存返回的 JSON 内容到文件：`trust-wallet-api.json`

#### 4. 在 Apifox 中导入

1. 打开 Apifox
2. 点击【导入】→【OpenAPI/Swagger】
3. 选择【从 URL 导入】或【从文件导入】
   - **URL 导入**：`http://localhost:8080/v3/api-docs`
   - **文件导入**：选择保存的 `trust-wallet-api.json`
4. 点击【确认导入】

---

### 方式二：手动创建项目

#### 1. 创建新项目

1. 打开 Apifox
2. 点击【新建项目】
3. 输入项目名称：`Trust Wallet API`
4. 点击【确定】

#### 2. 配置项目基础信息

- **项目名称**：Trust Wallet API
- **基础 URL**：`http://localhost:8080`
- **描述**：去中心化钱包后端 API

---

## ⚙️ 环境配置

### 1. 创建环境

点击【环境管理】→【添加环境】

#### 本地开发环境

```
环境名称：本地环境
前置 URL：http://localhost:8080
描述：本地开发测试环境
```

#### 生产环境（示例）

```
环境名称：生产环境
前置 URL：https://api.trustwallet.com
描述：生产环境
```

---

### 2. 配置环境变量

在【环境管理】中添加以下变量：

| 变量名 | 本地环境值 | 生产环境值 | 说明 |
|-------|----------|----------|------|
| base_url | http://localhost:8080 | https://api.trustwallet.com | 基础URL |
| test_address | 0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb | - | 测试钱包地址 |
| test_chain | ETH | ETH | 测试链类型 |

---

### 3. 配置全局参数（可选）

在【项目设置】→【全局参数】中添加：

**Header 参数**：

| 参数名 | 参数值 | 说明 |
|-------|-------|------|
| Content-Type | application/json | 请求内容类型 |
| Accept | application/json | 接受内容类型 |

---

## 🧪 接口测试

### 测试流程

#### 1️⃣ 健康检查

**目的**：验证服务是否正常运行

**接口**：`GET /api/wallet/health`

**步骤**：
1. 在 Apifox 左侧找到【钱包地址配置】→【健康检查】
2. 点击【发送】按钮
3. 查看响应结果

**预期响应**：
```json
{
  "code": 200,
  "msg": "成功",
  "data": "Wallet service is running (Decentralized Mode - No User System)"
}
```

---

#### 2️⃣ 获取支持的链

**接口**：`GET /api/chain/supported`

**步骤**：
1. 找到【区块链网络】→【获取支持的链列表】
2. 点击【发送】

**预期响应**：
```json
{
  "code": 200,
  "data": [
    {
      "chainType": "ETH",
      "chainName": "Ethereum",
      "chainId": 1,
      "nativeSymbol": "ETH"
    }
  ]
}
```

---

#### 3️⃣ 查询地址余额

**接口**：`GET /api/asset/native-balance`

**步骤**：
1. 找到【资产管理】→【获取原生代币余额】
2. 填写参数：
   - **chainType**：`ETH`
   - **address**：`{{test_address}}`（使用环境变量）
3. 点击【发送】

**Params 示例**：
```
chainType: ETH
address: 0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb
```

**预期响应**：
```json
{
  "code": 200,
  "data": "1.523456789012345678"
}
```

---

#### 4️⃣ 获取热门代币

**接口**：`GET /api/market/hot-tokens`

**步骤**：
1. 找到【代币行情】→【获取热门代币】
2. 可选参数：`chainType=ETH`
3. 点击【发送】

**预期响应**：
```json
{
  "code": 200,
  "data": [
    {
      "symbol": "ETH",
      "currentPriceUsd": 2500.00,
      "currentPriceCny": 18100.00,
      "priceChange24h": 2.5
    }
  ]
}
```

---

#### 5️⃣ 获取法币汇率

**接口**：`GET /api/fiat-rate/cny-usd`

**步骤**：
1. 找到【法币汇率】→【获取CNY/USD汇率】
2. 点击【发送】

**预期响应**：
```json
{
  "code": 200,
  "data": {
    "baseCurrency": "USD",
    "targetCurrency": "CNY",
    "rate": 7.2456,
    "description": "1 USD = 7.2456 CNY"
  }
}
```

---

#### 6️⃣ 添加钱包地址配置

**接口**：`POST /api/wallet/config/add`

**步骤**：
1. 找到【钱包地址配置】→【添加地址配置】
2. 切换到【Params】标签
3. 填写参数：
   ```
   address: 0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb
   chainType: ETH
   label: 测试钱包
   ```
4. 点击【发送】

**预期响应**：
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "address": "0x742d35cc6634c0532925a3b844bc9e7595f0beb",
    "chainType": "ETH",
    "label": "测试钱包",
    "isWatching": 1
  }
}
```

---

#### 7️⃣ 构建交易

**接口**：`POST /api/transaction/build`

**步骤**：
1. 找到【交易管理】→【构建交易】
2. 切换到【Body】标签
3. 选择【JSON】
4. 填写请求体：
   ```json
   {
     "walletId": 1,
     "toAddress": "0x456...",
     "amount": "0.1",
     "tokenContractAddress": null
   }
   ```
5. 点击【发送】

**预期响应**：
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
    "chainId": 1
  }
}
```

---

#### 8️⃣ 估算 Gas 费用

**接口**：`POST /api/transaction/estimate-gas`

**步骤**：
1. 找到【交易管理】→【估算Gas】
2. 填写请求体：
   ```json
   {
     "chainType": "ETH",
     "fromAddress": "0x123...",
     "toAddress": "0x456...",
     "amount": "0.1",
     "tokenContractAddress": null
   }
   ```
3. 点击【发送】

**预期响应**：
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

#### 9️⃣ 查询代币价格

**接口**：`GET /api/market/price`

**步骤**：
1. 找到【代币行情】→【获取代币价格】
2. 填写参数：
   ```
   chainType: ETH
   contractAddress: （留空表示查询原生币）
   ```
3. 点击【发送】

**预期响应**：
```json
{
  "code": 200,
  "data": {
    "symbol": "ETH",
    "priceUsd": 2500.00,
    "priceCny": 18100.00,
    "priceChange24h": 2.5
  }
}
```

---

#### 🔟 搜索代币

**接口**：`GET /api/market/search`

**步骤**：
1. 找到【代币行情】→【搜索代币】
2. 填写参数：
   ```
   keyword: USDT
   ```
3. 点击【发送】

---

### 完整测试用例集

#### 测试集合：基础功能测试

```
1. 健康检查
2. 获取支持的链列表
3. 获取 ETH 链信息
4. 查询地址余额（ETH）
5. 获取热门代币
6. 搜索 USDT
7. 获取 ETH 价格
8. 获取 CNY/USD 汇率
```

#### 测试集合：钱包管理

```
1. 添加钱包地址配置
2. 查询地址配置
3. 更新地址标签
4. 设置监听状态
5. 删除地址配置
```

#### 测试集合：交易流程

```
1. 构建转账交易
2. 估算 Gas 费用
3. 广播交易（需要签名）
4. 查询交易状态
5. 获取交易历史
```

#### 测试集合：资产管理

```
1. 获取原生币余额
2. 获取 Token 余额
3. 获取 Token 列表
4. 添加 Token
5. 获取 Token 元数据
```

---

## 🔧 高级功能

### 1. 使用环境变量

在接口参数中使用 `{{variable_name}}` 引用环境变量：

```
地址参数：{{test_address}}
链类型：{{test_chain}}
基础URL：{{base_url}}
```

---

### 2. 前置脚本

在【前置操作】中添加脚本，动态生成参数：

```javascript
// 生成随机钱包地址（示例）
const randomAddress = '0x' + Math.random().toString(16).substr(2, 40);
pm.environment.set('random_address', randomAddress);

// 获取当前时间戳
pm.environment.set('timestamp', Date.now());
```

---

### 3. 后置脚本

在【后置操作】中提取响应数据：

```javascript
// 提取钱包ID
const response = pm.response.json();
if (response.code === 200) {
  pm.environment.set('wallet_id', response.data.id);
  console.log('钱包ID已保存:', response.data.id);
}

// 断言响应状态
pm.test('响应状态码为 200', function () {
  pm.expect(pm.response.code).to.equal(200);
});

pm.test('返回码为成功', function () {
  pm.expect(response.code).to.equal(200);
});
```

---

### 4. 批量测试

#### 创建测试集合

1. 点击【测试管理】→【新建测试用例】
2. 添加多个接口到测试用例
3. 配置测试数据
4. 运行测试集合

#### 示例：钱包完整流程测试

```
测试用例：钱包完整流程

步骤1：添加钱包地址配置
  - 断言：响应码 200
  - 提取：wallet_id

步骤2：查询地址配置
  - 使用：{{wallet_id}}
  - 断言：配置存在

步骤3：查询余额
  - 使用：{{test_address}}
  - 断言：余额 > 0

步骤4：删除配置
  - 使用：{{test_address}}
  - 断言：删除成功
```

---

### 5. Mock 服务

Apifox 支持自动生成 Mock 数据：

1. 选择接口
2. 点击【Mock】标签
3. 配置 Mock 规则
4. 使用 Mock URL：`https://mock.apifox.cn/m1/xxxxx-xxxx/api/xxx`

---

## 📊 接口测试完整示例

### 示例：测试代币兑换流程

#### 步骤 1：获取兑换报价

```
接口：GET /api/swap/quote
参数：
  chainType: ETH
  fromToken: 0xEeeeeEeeeEeEeeEeEeEeeEEEeeeeEeeeeeeeEEeE
  toToken: 0xdac17f958d2ee523a2206206994597c13d831ec7
  amount: 1

预期响应：
{
  "code": 200,
  "data": {
    "fromTokenAmount": "1",
    "toTokenAmount": "2485.5",
    "estimatedGas": "150000",
    "price": "2485.5"
  }
}
```

#### 步骤 2：构建兑换交易

```
接口：POST /api/swap/build
Body：
{
  "chainType": "ETH",
  "fromToken": "0xEeeeeEeeeEeEeeEeEeEeeEEEeeeeEeeeeeeeEEeE",
  "toToken": "0xdac17f958d2ee523a2206206994597c13d831ec7",
  "amount": "1",
  "fromAddress": "0x123...",
  "slippage": "1"
}

后置脚本：
// 提取交易数据
const response = pm.response.json();
pm.environment.set('swap_tx_data', JSON.stringify(response.data));
```

#### 步骤 3：广播交易（客户端签名后）

```
接口：POST /api/transaction/broadcast
Body：
{
  "chainType": "ETH",
  "signedTransaction": "{{signed_tx}}"
}

注意：实际使用时需要在客户端签名
```

---

## 📊 Tokenview 监控测试完整示例

### 示例：地址监控完整流程测试

#### 步骤 1：设置 Webhook URL

```
接口：POST /api/tokenview/monitor/webhook-url
Body：
{
  "webhookUrl": "https://abc123.ngrok.io/api/webhook/tokenview"
}

预期响应：
{
  "code": 200,
  "msg": "成功",
  "data": {
    "success": true,
    "webhookUrl": "https://abc123.ngrok.io/api/webhook/tokenview"
  }
}

后置脚本：
// 保存 Webhook URL 到环境变量
const response = pm.response.json();
if (response.code === 200 && response.data.success) {
  pm.environment.set('webhook_url', response.data.webhookUrl);
  console.log('Webhook URL 设置成功:', response.data.webhookUrl);
}
```

#### 步骤 2：查询 Webhook URL

```
接口：GET /api/tokenview/monitor/webhook-url

预期响应：
{
  "code": 200,
  "data": {
    "webhookUrl": "https://abc123.ngrok.io/api/webhook/tokenview"
  }
}
```

#### 步骤 3：添加监控地址

```
接口：POST /api/tokenview/monitor/address/add
参数：
  chainType: ETH
  address: 0x5A0b54D5dc17e0AadC383d2db43B0a0D3E029c4c

预期响应：
{
  "code": 200,
  "data": {
    "success": true,
    "chainType": "ETH",
    "address": "0x5a0b54d5dc17e0adc383d2db43b0a0d3e029c4c"
  }
}

后置脚本：
// 保存监控地址
const response = pm.response.json();
if (response.code === 200 && response.data.success) {
  pm.environment.set('monitor_address', response.data.address);
  pm.environment.set('monitor_chain', response.data.chainType);
  console.log('监控地址添加成功');
}
```

#### 步骤 4：查询监控地址列表

```
接口：GET /api/tokenview/monitor/address/list
参数：
  chainType: ETH
  page: 0

预期响应：
{
  "code": 200,
  "data": {
    "page": 0,
    "size": 10,
    "total": 1,
    "list": [
      "0x5a0b54d5dc17e0adc383d2db43b0a0d3e029c4c"
    ]
  }
}
```

#### 步骤 5：查询 Webhook 调用历史

```
接口：GET /api/tokenview/monitor/webhook-history
参数：
  chainType: ETH
  page: 1

预期响应：
{
  "code": 200,
  "data": {
    "page": 1,
    "size": 100,
    "total": 0,
    "list": []
  }
}
```

#### 步骤 6：测试 Webhook 接收

```
接口：GET /api/webhook/tokenview/test

预期响应：
Webhook endpoint is working
```

#### 步骤 7：模拟 Webhook 通知（开发测试）

```
接口：POST /api/webhook/tokenview/simulate
Body：
{
  "address": "0x5a0b54d5dc17e0adc383d2db43b0a0d3e029c4c",
  "coin": "ETH",
  "txid": "0xabc123def456...",
  "value": "1000000000000000000",
  "height": 19481566,
  "time": 1711006247,
  "confirmations": 1,
  "tokenAddress": null,
  "tokenSymbol": null,
  "tokenValue": null
}

预期响应：
ok

后置脚本：
// 验证充值记录是否创建
setTimeout(() => {
  pm.sendRequest({
    url: pm.environment.get('base_url') + '/api/deposit/history',
    method: 'GET',
    header: {
      'Content-Type': 'application/json'
    },
    params: {
      address: '0x5a0b54d5dc17e0adc383d2db43b0a0d3e029c4c',
      chainType: 'ETH'
    }
  }, (err, res) => {
    if (!err) {
      const deposits = res.json().data;
      console.log('充值记录数量:', deposits.length);
      if (deposits.length > 0) {
        console.log('最新充值记录:', deposits[0]);
      }
    }
  });
}, 2000);
```

#### 步骤 8：查询充值记录

```
接口：GET /api/deposit/history
参数：
  address: 0x5a0b54d5dc17e0adc383d2db43b0a0d3e029c4c
  chainType: ETH

预期响应：
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "address": "0x5a0b54d5dc17e0adc383d2db43b0a0d3e029c4c",
      "chainType": "ETH",
      "txHash": "0xabc123def456...",
      "amount": "1000000000000000000",
      "tokenSymbol": "ETH",
      "status": "PENDING",
      "confirmations": 1,
      "blockTimestamp": "2026-01-16T12:00:00Z"
    }
  ]
}
```

#### 步骤 9：删除监控地址

```
接口：DELETE /api/tokenview/monitor/address/remove
参数：
  chainType: ETH
  address: 0x5A0b54D5dc17e0AadC383d2db43B0a0D3E029c4c

预期响应：
{
  "code": 200,
  "data": {
    "success": true,
    "chainType": "ETH",
    "address": "0x5a0b54d5dc17e0adc383d2db43b0a0d3e029c4c"
  }
}
```

---

### 示例：批量操作测试

#### 批量添加监控地址

```
接口：POST /api/tokenview/monitor/address/batch-add
Query参数：
  chainType: ETH
Body：
[
  "0x5A0b54D5dc17e0AadC383d2db43B0a0D3E029c4c",
  "0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb",
  "0x8ba1f109551bD432803012645Hac136c22C9299"
]

预期响应：
{
  "code": 200,
  "data": {
    "total": 3,
    "successCount": 3,
    "failCount": 0,
    "chainType": "ETH"
  }
}
```

---

### 示例：交易监控测试

#### 设置交易监控 Webhook URL

```
接口：POST /api/tokenview/monitor/tx-monitor/webhook-url
Body：
{
  "webhookUrl": "https://abc123.ngrok.io/api/webhook/tokenview/tx"
}

预期响应：
{
  "code": 200,
  "data": {
    "success": true,
    "webhookUrl": "https://abc123.ngrok.io/api/webhook/tokenview/tx"
  }
}
```

#### 测试交易监控 Webhook

```
接口：GET /api/webhook/tokenview/tx/test

预期响应：
Transaction monitor webhook endpoint is working
```

---

## 📊 汇率管理接口测试示例

### 示例 1：获取汇率

```
接口：GET /api/rate/get
参数：
  fromSymbol: BTC
  toSymbol: USD

预期响应：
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

后置脚本：
// 保存汇率到环境变量
const response = pm.response.json();
if (response.code === 200) {
  pm.environment.set('btc_usd_rate', response.data.rate);
  console.log('BTC/USD 汇率:', response.data.rate);
}
```

### 示例 2：批量获取汇率

```
接口：POST /api/rate/batch
Query参数：fromSymbol: ETH
Body：
["USD", "CNY", "EUR"]

预期响应：
{
  "code": 200,
  "data": {
    "USD": { "rate": 0.00040, ... },
    "CNY": { "rate": 0.000055, ... },
    "EUR": { "rate": 0.000367, ... }
  }
}
```

### 示例 3：计算资产总估值

```
接口：POST /api/rate/total-value
Query参数：targetCurrency: USD
Body：
{
  "BTC": 0.5,
  "ETH": 2.0,
  "USDT": 1000
}

预期响应：
{
  "code": 200,
  "data": {
    "targetCurrency": "USD",
    "totalValue": 53300.00,
    "assetCount": 3
  }
}

后置脚本：
// 验证总估值
const response = pm.response.json();
pm.test('总估值计算正确', function () {
  pm.expect(response.data.totalValue).to.be.above(0);
  pm.expect(response.data.assetCount).to.equal(3);
});
```

---

## 📊 链配置管理接口测试示例

### 示例 1：创建链配置

```
接口：POST /api/chain/config
Body：
{
  "chainType": "ARB",
  "chainName": "Arbitrum One",
  "chainId": 42161,
  "nativeSymbol": "ETH",
  "rpcUrl": "https://arb1.arbitrum.io/rpc",
  "explorerUrl": "https://arbiscan.io",
  "isEnabled": 1
}

预期响应：
{
  "code": 200,
  "data": {
    "id": 5,
    "chainType": "ARB",
    "chainName": "Arbitrum One",
    ...
  }
}

后置脚本：
// 保存配置ID
const response = pm.response.json();
if (response.code === 200) {
  pm.environment.set('chain_config_id', response.data.id);
  pm.environment.set('chain_type', response.data.chainType);
}
```

### 示例 2：检查链是否支持

```
接口：GET /api/chain/config/check/ETH

预期响应：
{
  "code": 200,
  "data": true
}

后置脚本：
// 断言链支持状态
pm.test('ETH链已支持', function () {
  const response = pm.response.json();
  pm.expect(response.data).to.be.true;
});
```

### 示例 3：启用/禁用链

```
接口：PATCH /api/chain/config/{{chain_config_id}}/enabled
参数：
  isEnabled: 0

预期响应：
{
  "code": 200,
  "data": "链已禁用"
}

后置脚本：
// 验证链状态已更新
const response = pm.response.json();
pm.test('链已禁用', function () {
  pm.expect(response.data).to.include('禁用');
});
```

---

## 📊 Tokenview 服务接口测试示例

### 示例 1：获取所有链最新区块高度

```
接口：GET /api/tokenview/latest-heights

预期响应：
{
  "code": 200,
  "data": {
    "BTC": "839000",
    "ETH": "19481566",
    "BSC": "39000000",
    "TRX": "58000000"
  }
}

后置脚本：
// 保存ETH区块高度
const response = pm.response.json();
if (response.code === 200 && response.data.ETH) {
  pm.environment.set('eth_block_height', response.data.ETH);
  console.log('ETH最新区块高度:', response.data.ETH);
}
```

### 示例 2：检查链同步状态

```
接口：GET /api/tokenview/sync-status/ETH
参数：
  localBlockHeight: 19481560
  maxDiff: 10

预期响应：
{
  "code": 200,
  "data": {
    "chainType": "ETH",
    "localBlockHeight": 19481560,
    "latestHeight": 19481566,
    "synced": true,
    "blockDiff": 6
  }
}

后置脚本：
// 验证同步状态
pm.test('链已同步', function () {
  const response = pm.response.json();
  pm.expect(response.data.synced).to.be.true;
  pm.expect(response.data.blockDiff).to.be.at.most(10);
});
```

### 示例 3：获取指定链最新区块高度

```
接口：GET /api/tokenview/latest-height/ETH

预期响应：
{
  "code": 200,
  "data": {
    "chainType": "ETH",
    "latestHeight": 19481566,
    "success": true
  }
}

后置脚本：
// 断言区块高度有效
pm.test('区块高度有效', function () {
  const response = pm.response.json();
  pm.expect(response.data.success).to.be.true;
  pm.expect(response.data.latestHeight).to.be.above(0);
});
```

---

## 🐛 常见问题

### 1. 连接失败

**问题**：`Error: connect ECONNREFUSED 127.0.0.1:8080`

**解决方案**：
- 确认后端服务已启动
- 检查端口是否正确（默认 8080）
- 检查防火墙设置

```bash
# 检查服务是否运行
curl http://localhost:8080/api/wallet/health
```

---

### 2. 导入 Swagger 失败

**问题**：导入 OpenAPI 文档时报错

**解决方案**：
1. 确认 Swagger 文档可以访问：`http://localhost:8080/v3/api-docs`
2. 检查 JSON 格式是否正确
3. 尝试使用【从文件导入】

---

### 3. 参数格式错误

**问题**：`400 Bad Request - 参数错误`

**解决方案**：
- 检查必填参数是否都已填写
- 检查参数类型是否正确（字符串、数字等）
- 查看响应中的错误提示信息

---

### 4. 环境变量不生效

**问题**：使用 `{{variable}}` 时报错

**解决方案**：
1. 确认已选择正确的环境（左上角环境下拉框）
2. 检查变量名是否正确
3. 在【环境管理】中验证变量值

---

### 5. 响应数据为空

**问题**：接口返回成功但 `data` 为空

**解决方案**：
- 检查数据库是否有测试数据
- 查看后端日志了解详情
- 确认查询参数是否正确

---

### 6. Tokenview Webhook 未收到通知

**问题**：设置了监控地址但未收到 Webhook 通知

**解决方案**：
1. 确认 Webhook URL 已正确设置
   ```bash
   GET /api/tokenview/monitor/webhook-url
   ```

2. 确认地址已添加到监控列表
   ```bash
   GET /api/tokenview/monitor/address/list?chainType=ETH&page=0
   ```

3. 检查 Webhook URL 是否可公网访问
   - 使用 ngrok 等工具暴露本地服务
   - 确认防火墙和端口配置

4. 查看 Webhook 调用历史
   ```bash
   GET /api/tokenview/monitor/webhook-history?chainType=ETH&page=1
   ```

5. 测试 Webhook 端点
   ```bash
   GET /api/webhook/tokenview/test
   ```

---

### 7. 充值记录未创建

**问题**：收到 Webhook 通知但充值记录未创建

**解决方案**：
1. 检查地址是否在监听列表中
   ```bash
   GET /api/wallet-address/list
   ```

2. 查看后端日志
   - 搜索 "handleWebhookNotification"
   - 检查是否有错误信息

3. 手动模拟 Webhook 通知测试
   ```bash
   POST /api/webhook/tokenview/simulate
   ```

4. 检查数据库连接和表结构

---

## 📚 测试数据准备

### 测试钱包地址

```
ETH 测试地址（含余额）：
0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb

ETH 测试地址（无余额）：
0x0000000000000000000000000000000000000001
```

### 常用合约地址

```
USDT (ETH): 0xdac17f958d2ee523a2206206994597c13d831ec7
USDC (ETH): 0xa0b86991c6218b36c1d19d4a2e9eb0ce3606eb48
DAI (ETH): 0x6b175474e89094c44da98b954eedeac495271d0f

USDT (BSC): 0x55d398326f99059fF775485246999027B3197955
BUSD (BSC): 0xe9e7cea3dedca5984780bafc599bd69add087d56
```

### Tokenview 测试数据

```
测试监控地址（ETH）：
0x5A0b54D5dc17e0AadC383d2db43B0a0D3E029c4c
0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb

测试 Webhook URL（使用 ngrok）：
https://abc123.ngrok.io/api/webhook/tokenview

支持的链类型：
BTC, ETH, TRX, LTC, BCH, DOGE, ETC, DASH, USDT, RVN, BSC, ARB
```

### 汇率管理测试数据

```
常用币种符号：
加密货币：BTC, ETH, BNB, USDT, USDC, DAI, LINK, UNI, MATIC, AVAX
法币：USD, CNY, EUR, GBP, JPY, KRW, SGD, HKD

测试用例：
1. BTC -> USD: 预期汇率约为 0.000042（1 BTC ≈ 42000 USD）
2. ETH -> CNY: 预期汇率约为 0.000055（1 ETH ≈ 18125 CNY）
3. USD -> CNY: 预期汇率约为 7.2456
```

### 链配置管理测试数据

```
测试链配置数据：
{
  "chainType": "ARB",
  "chainName": "Arbitrum One",
  "chainId": 42161,
  "nativeSymbol": "ETH",
  "rpcUrl": "https://arb1.arbitrum.io/rpc",
  "explorerUrl": "https://arbiscan.io",
  "isEnabled": 1
}

常用链类型：
ETH, BSC, Polygon, Arbitrum, Optimism, Avalanche, Fantom
```

### Tokenview 服务测试数据

```
测试区块高度数据：
ETH: 19481566
BTC: 839000
BSC: 39000000
TRX: 58000000

测试同步状态：
本地区块高度: 19481560
最大允许差异: 10
预期结果: synced = true（差异为6，小于10）
```

---

## 🎯 测试检查清单

### 基础功能测试

- [ ] 健康检查通过
- [ ] 获取支持的链列表
- [ ] 获取链信息（ETH/BSC/Polygon）
- [ ] 查询地址余额
- [ ] 获取热门代币列表
- [ ] 搜索代币功能

### 钱包管理测试

- [ ] 添加钱包地址配置
- [ ] 查询地址配置
- [ ] 更新地址标签
- [ ] 设置监听状态
- [ ] 删除地址配置

### 资产管理测试

- [ ] 获取原生币余额
- [ ] 获取 Token 余额
- [ ] 获取 Token 列表
- [ ] 添加自定义 Token
- [ ] 隐藏 Token
- [ ] 获取 Token 元数据

### 交易管理测试

- [ ] 构建转账交易
- [ ] 估算 Gas 费用
- [ ] 广播交易（需签名）
- [ ] 查询交易状态
- [ ] 获取交易历史
- [ ] 根据哈希查询交易

### 代币行情测试

- [ ] 获取热门代币
- [ ] 搜索代币
- [ ] 获取代币价格
- [ ] 获取代币详细信息

### 代币兑换测试

- [ ] 获取兑换报价
- [ ] 构建兑换交易
- [ ] 获取支持的代币列表

### 法币汇率测试

- [ ] 获取 CNY/USD 汇率
- [ ] 获取任意法币汇率
- [ ] 货币转换
- [ ] 批量获取汇率
- [ ] 获取支持的法币列表

### 充值记录测试

- [ ] 获取充值历史
- [ ] 获取待确认充值

### Tokenview 地址监控测试

- [ ] 设置 Webhook URL
- [ ] 查询 Webhook URL
- [ ] 添加监控地址
- [ ] 删除监控地址
- [ ] 查询监控地址列表
- [ ] 批量添加监控地址
- [ ] 批量删除监控地址
- [ ] 查询 Webhook 调用历史
- [ ] 获取支持的链类型

### Tokenview 交易监控测试

- [ ] 设置交易监控 Webhook URL

### Webhook 通知测试

- [ ] Webhook 测试接口
- [ ] 模拟 Webhook 通知（开发测试）

### 汇率管理测试

- [ ] 获取汇率（BTC -> USD）
- [ ] 批量获取汇率（ETH -> USD,CNY,EUR）
- [ ] 币种转换（BTC -> USD，金额 0.5）
- [ ] 计算资产总估值
- [ ] 获取支持的币种列表
- [ ] 清除汇率缓存
- [ ] 清除指定币种对的缓存
- [ ] 检查汇率提供商状态
- [ ] 获取常用币种价格
- [ ] 获取市场行情摘要

### 链配置管理测试

- [ ] 获取所有启用的链配置
- [ ] 获取指定链配置（ETH）
- [ ] 创建链配置（Arbitrum）
- [ ] 更新链配置
- [ ] 启用/禁用链
- [ ] 删除链配置
- [ ] 检查链是否支持

### Tokenview 服务测试

- [ ] 获取所有链最新区块高度
- [ ] 获取指定链最新区块高度（ETH）
- [ ] 获取可用的链列表
- [ ] 检查链同步状态
- [ ] 清除缓存
- [ ] 健康检查

---

## 💡 最佳实践

### 1. 使用集合管理接口

将相关接口组织到文件夹中：

```
Trust Wallet API/
├── 1. 基础功能/
│   ├── 健康检查
│   └── 获取链列表
├── 2. 钱包管理/
│   ├── 添加配置
│   ├── 查询配置
│   └── 删除配置
├── 3. 资产管理/
│   ├── 查询余额
│   └── Token管理
├── 4. 交易管理/
│   ├── 构建交易
│   ├── 估算Gas
│   └── 广播交易
└── 5. 市场数据/
    ├── 代币行情
    ├── 代币兑换
    └── 法币汇率
```

---

### 2. 保存常用请求

将常用的测试请求保存为【快捷请求】，方便快速测试。

---

### 3. 使用测试套件

创建自动化测试套件，定期执行回归测试。

---

### 4. 文档同步

在 Apifox 中维护接口文档，保持与代码同步。

---

### 5. 团队协作

使用 Apifox 的团队协作功能，共享接口和测试用例。

---

### 6. Tokenview 监控测试环境配置

#### 使用 ngrok 暴露本地服务

```bash
# 1. 安装 ngrok
# 下载：https://ngrok.com/download

# 2. 启动本地服务
cd trust-wallet
mvn spring-boot:run

# 3. 在另一个终端启动 ngrok
ngrok http 8080

# 4. 复制 ngrok 提供的公网 URL
# 例如：https://abc123.ngrok.io

# 5. 在 Apifox 中设置 Webhook URL
POST /api/tokenview/monitor/webhook-url
Body: {
  "webhookUrl": "https://abc123.ngrok.io/api/webhook/tokenview"
}
```

#### 环境变量配置

在 Apifox 的【环境管理】中添加：

```
变量名：webhook_url
本地环境值：https://abc123.ngrok.io/api/webhook/tokenview
生产环境值：https://api.yourdomain.com/api/webhook/tokenview

变量名：monitor_address
本地环境值：0x5A0b54D5dc17e0AadC383d2db43B0a0D3E029c4c

变量名：monitor_chain
本地环境值：ETH
```

---

## 🚀 快速开始命令

### PowerShell 快速测试脚本

```powershell
# 测试脚本
$baseUrl = "http://localhost:8080"

Write-Host "======================================" -ForegroundColor Cyan
Write-Host "  Trust Wallet API 快速测试" -ForegroundColor Cyan
Write-Host "======================================" -ForegroundColor Cyan
Write-Host ""

# 1. 健康检查
Write-Host "1. 健康检查..." -ForegroundColor Yellow
$health = Invoke-RestMethod -Uri "$baseUrl/api/wallet/health"
Write-Host "   状态: $($health.data)" -ForegroundColor Green
Write-Host ""

# 2. 获取链列表
Write-Host "2. 获取链列表..." -ForegroundColor Yellow
$chains = Invoke-RestMethod -Uri "$baseUrl/api/chain/supported"
Write-Host "   支持链数量: $($chains.data.Count)" -ForegroundColor Green
Write-Host ""

# 3. 获取热门代币
Write-Host "3. 获取热门代币..." -ForegroundColor Yellow
$tokens = Invoke-RestMethod -Uri "$baseUrl/api/market/hot-tokens"
Write-Host "   热门代币数量: $($tokens.data.Count)" -ForegroundColor Green
Write-Host ""

# 4. 获取汇率
Write-Host "4. 获取 CNY/USD 汇率..." -ForegroundColor Yellow
$rate = Invoke-RestMethod -Uri "$baseUrl/api/fiat-rate/cny-usd"
Write-Host "   汇率: $($rate.data.rate)" -ForegroundColor Green
Write-Host ""

Write-Host "======================================" -ForegroundColor Cyan
Write-Host "  测试完成！" -ForegroundColor Green
Write-Host "======================================" -ForegroundColor Cyan
```

---

## 📖 相关资源

- **API 接口文档**：`API接口文档.md`
- **Swagger 文档**：`http://localhost:8080/swagger-ui/index.html`
- **Apifox 官方文档**：https://www.apifox.cn/help/
- **Apifox 教程**：https://www.apifox.cn/help/tutorial/

---

**文档版本**：v1.0  
**最后更新**：2026-01-10  
**维护者**：Trust Wallet Team

