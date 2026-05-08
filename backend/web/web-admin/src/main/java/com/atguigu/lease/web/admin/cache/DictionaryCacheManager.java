package com.atguigu.lease.web.admin.cache;

import com.atguigu.lease.model.entity.*;
import com.atguigu.lease.web.admin.mapper.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 字典数据缓存管理器（web-admin 端）
 */
@Component
@Slf4j
public class DictionaryCacheManager {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private PaymentTypeMapper paymentTypeMapper;

    @Autowired
    private FacilityInfoMapper facilityInfoMapper;

    @Autowired
    private LabelInfoMapper labelInfoMapper;

    @Autowired
    private LeaseTermMapper leaseTermMapper;

    @Autowired
    private FeeKeyMapper feeKeyMapper;

    @Autowired
    private FeeValueMapper feeValueMapper;

    // ==================== 对外提供的获取方法 ====================

    public List<PaymentType> getPaymentTypes() {
        String key = "dict:paymentTypes";
        return getOrCreate(key, () -> paymentTypeMapper.selectList(null));
    }

    public List<FacilityInfo> getFacilities() {
        String key = "dict:facilities";
        return getOrCreate(key, () -> facilityInfoMapper.selectList(null));
    }

    public List<LabelInfo> getLabels() {
        String key = "dict:labels";
        return getOrCreate(key, () -> labelInfoMapper.selectList(null));
    }

    public List<LeaseTerm> getLeaseTerms() {
        String key = "dict:leaseTerms";
        return getOrCreate(key, () -> leaseTermMapper.selectList(null));
    }

    public List<FeeKey> getFeeKeys() {
        String key = "dict:feeKeys";
        return getOrCreate(key, () -> feeKeyMapper.selectList(null));
    }

    public List<FeeValue> getFeeValuesByFeeKeyId(Long feeKeyId) {
        String key = "dict:feeValues:" + feeKeyId;
        return getOrCreate(key, () -> {
            LambdaQueryWrapper<FeeValue> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(FeeValue::getFeeKeyId, feeKeyId);
            return feeValueMapper.selectList(wrapper);
        });
    }

    // ==================== 通用方法 ====================

    @SuppressWarnings("unchecked")
    private <T> T getOrCreate(String key, DataLoader<T> loader) {
        T data = (T) redisTemplate.opsForValue().get(key);
        
        if (data != null) {
            log.debug("缓存命中：{}", key);
            return data;
        }
        
        log.warn("缓存未命中，从数据库加载：{}", key);
        data = loader.load();
        
        if (data != null) {
            redisTemplate.opsForValue().set(key, data, 24, TimeUnit.HOURS);
            log.info("已从数据库加载数据到缓存：{}, 大小={}", key, getDataSize(data));
        }
        
        return data;
    }

    private int getDataSize(Object data) {
        if (data instanceof List) {
            return ((List<?>) data).size();
        }
        return 1;
    }

    // ==================== 定时刷新 ====================

    @Scheduled(cron = "0 0 2 * * ?")
    public void refreshCache() {
        log.info("========== 开始定时刷新字典缓存 ==========");
        
        try {
            redisTemplate.delete("dict:paymentTypes");
            redisTemplate.delete("dict:facilities");
            redisTemplate.delete("dict:labels");
            redisTemplate.delete("dict:leaseTerms");
            redisTemplate.delete("dict:feeKeys");
            
            List<FeeKey> feeKeys = getFeeKeys();
            if (feeKeys != null) {
                for (FeeKey feeKey : feeKeys) {
                    redisTemplate.delete("dict:feeValues:" + feeKey.getId());
                }
            }
            
            log.info("========== 字典缓存刷新完成 ==========");
            
        } catch (Exception e) {
            log.error("刷新字典缓存失败", e);
        }
    }

    public void refreshCache(String key) {
        log.info("手动刷新缓存：{}", key);
        redisTemplate.delete(key);
    }

    @FunctionalInterface
    public interface DataLoader<T> {
        T load();
    }
}