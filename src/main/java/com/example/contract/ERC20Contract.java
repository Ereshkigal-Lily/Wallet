package com.example.contract;

import org.web3j.abi.FunctionEncoder;
import org.web3j.abi.FunctionReturnDecoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.Utf8String;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.abi.datatypes.generated.Uint8;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.request.Transaction;
import org.web3j.protocol.core.methods.response.EthCall;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * ERC20 代币合约交互类
 */
public class ERC20Contract {

    private final Web3j web3j;
    private final String contractAddress;

    public ERC20Contract(Web3j web3j, String contractAddress) {
        this.web3j = web3j;
        this.contractAddress = contractAddress;
    }

    /**
     * 获取代币名称
     */
    public String name() throws ExecutionException, InterruptedException {
        Function function = new Function(
                "name",
                Collections.emptyList(),
                Collections.singletonList(new TypeReference<Utf8String>() {})
        );
        return executeCallSingleValue(function, String.class);
    }

    /**
     * 获取代币符号
     */
    public String symbol() throws ExecutionException, InterruptedException {
        Function function = new Function(
                "symbol",
                Collections.emptyList(),
                Collections.singletonList(new TypeReference<Utf8String>() {})
        );
        return executeCallSingleValue(function, String.class);
    }

    /**
     * 获取代币精度
     */
    public BigInteger decimals() throws ExecutionException, InterruptedException {
        Function function = new Function(
                "decimals",
                Collections.emptyList(),
                Collections.singletonList(new TypeReference<Uint8>() {})
        );
        return executeCallSingleValue(function, BigInteger.class);
    }

    /**
     * 获取代币总供应量
     */
    public BigInteger totalSupply() throws ExecutionException, InterruptedException {
        Function function = new Function(
                "totalSupply",
                Collections.emptyList(),
                Collections.singletonList(new TypeReference<Uint256>() {})
        );
        return executeCallSingleValue(function, BigInteger.class);
    }

    /**
     * 获取指定地址的余额
     */
    public BigInteger balanceOf(String address) throws ExecutionException, InterruptedException {
        Function function = new Function(
                "balanceOf",
                Collections.singletonList(new org.web3j.abi.datatypes.Address(address)),
                Collections.singletonList(new TypeReference<Uint256>() {})
        );
        return executeCallSingleValue(function, BigInteger.class);
    }

    /**
     * 获取格式化后的余额（考虑精度）
     */
    public BigDecimal getFormattedBalance(String address) throws ExecutionException, InterruptedException {
        BigInteger balance = balanceOf(address);
        BigInteger decimals = decimals();
        return new BigDecimal(balance).divide(BigDecimal.TEN.pow(decimals.intValue()), decimals.intValue(), RoundingMode.HALF_DOWN);
    }

    /**
     * 编码 transfer 函数调用数据
     * @param toAddress 接收地址
     * @param amount 转账金额（原始值，未考虑精度）
     * @return 编码后的数据
     */
    public String encodeTransfer(String toAddress, BigInteger amount) {
        Function function = new Function(
                "transfer",
                java.util.Arrays.asList(
                        new org.web3j.abi.datatypes.Address(toAddress),
                        new Uint256(amount)
                ),
                Collections.emptyList()
        );
        return FunctionEncoder.encode(function);
    }

    /**
     * 执行合约调用并获取单个返回值
     */
    private <T> T executeCallSingleValue(Function function, Class<T> returnType) 
            throws ExecutionException, InterruptedException {
        String encodedFunction = FunctionEncoder.encode(function);
        
        EthCall response = web3j.ethCall(
                Transaction.createEthCallTransaction(null, contractAddress, encodedFunction),
                DefaultBlockParameterName.LATEST
        ).sendAsync().get();

        if (response.hasError()) {
            throw new RuntimeException("调用合约失败: " + response.getError().getMessage());
        }

        String value = response.getValue();
        @SuppressWarnings("rawtypes")
        List<Type> results = FunctionReturnDecoder.decode(value, function.getOutputParameters());
        
        if (results.isEmpty()) {
            throw new RuntimeException("合约返回值为空");
        }

        Object result = results.get(0).getValue();
        
        if (returnType == String.class) {
            return returnType.cast(result);
        } else if (returnType == BigInteger.class) {
            return returnType.cast(result);
        } else {
            throw new RuntimeException("不支持的返回类型: " + returnType.getName());
        }
    }
}

