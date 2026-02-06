package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.po.ChainConfig;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 区块链配置 Mapper 接口
 */
@Mapper
public interface ChainConfigMapper extends BaseMapper<ChainConfig> {

    /**
     * 根据链类型查询配置
     *
     * @param chainType 链类型
     * @return 链配置
     */
    ChainConfig selectByChainType(String chainType);

    /**
     * 查询所有启用的链配置
     *
     * @return 启用的链配置列表
     */
    List<ChainConfig> selectEnabledChains();

    /**
     * 更新链启用状态
     *
     * @param id        配置ID
     * @param isEnabled 是否启用
     * @return 影响行数
     */
    Integer updateEnabled(Long id, Integer isEnabled);
}

