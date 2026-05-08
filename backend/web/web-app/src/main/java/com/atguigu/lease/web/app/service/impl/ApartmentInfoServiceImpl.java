package com.atguigu.lease.web.app.service.impl;

import com.atguigu.lease.common.constant.RedisConstant;
import com.atguigu.lease.model.entity.ApartmentInfo;
import com.atguigu.lease.model.entity.LabelInfo;
import com.atguigu.lease.model.enums.ItemType;
import com.atguigu.lease.web.app.mapper.ApartmentInfoMapper;
import com.atguigu.lease.web.app.mapper.GraphInfoMapper;
import com.atguigu.lease.web.app.mapper.LabelInfoMapper;
import com.atguigu.lease.web.app.mapper.RoomInfoMapper;
import com.atguigu.lease.web.app.service.ApartmentInfoService;
import com.atguigu.lease.web.app.vo.apartment.ApartmentItemVo;
import com.atguigu.lease.web.app.vo.graph.GraphVo;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author liubo
 * @description 针对表【apartment_info(公寓信息表)】的数据库操作Service实现
 * @createDate 2023-07-26 11:12:39
 */
@Service
@Slf4j
public class ApartmentInfoServiceImpl extends ServiceImpl<ApartmentInfoMapper, ApartmentInfo>
        implements ApartmentInfoService {

    @Autowired
    private ApartmentInfoMapper apartmentInfoMapper;
    @Autowired
    private LabelInfoMapper labelInfoMapper;
    @Autowired
    private GraphInfoMapper graphInfoMapper;
    @Autowired
    private RoomInfoMapper roomInfoMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private RedissonClient redissonClient;

    @Override
    @Cacheable(value = "apartmentItem", key = "#id", unless = "#result == null")
    public ApartmentItemVo selectApartmentItemVoById(Long id) {
        boolean isLocked = false;
        String lockKey = "lock:apartment:" + id;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            isLocked = lock.tryLock(3, 10, TimeUnit.SECONDS);
            if (isLocked){
                String key = RedisConstant.APP_APARTMENT_PREFIX + id;
                ApartmentItemVo apartmentItemVo = (ApartmentItemVo)redisTemplate.opsForValue().get(key);
                if (apartmentItemVo!=null){
                    return apartmentItemVo;
                }
                ApartmentInfo apartmentInfo = apartmentInfoMapper.selectById(id);
                // 缓存穿透
                if (apartmentInfo == null){
                    redisTemplate.opsForValue().set(key,null,5,TimeUnit.MINUTES);
                    return null;
                }

                List<LabelInfo> labelInfoList = labelInfoMapper.selectListByApartmentId(id);

                List<GraphVo> graphVoList = graphInfoMapper.selectListByItemTypeAndId(ItemType.APARTMENT, id);

                BigDecimal minRent = roomInfoMapper.selectMinRentByApartmentId(id);

                apartmentItemVo = new ApartmentItemVo();
                BeanUtils.copyProperties(apartmentInfo, apartmentItemVo);

                apartmentItemVo.setGraphVoList(graphVoList);
                apartmentItemVo.setLabelInfoList(labelInfoList);
                apartmentItemVo.setMinRent(minRent);

                // 缓存雪崩
                redisTemplate.opsForValue().set(key,apartmentItemVo,RedisConstant.REDIS_CACHE_TTL_SEC,TimeUnit.MINUTES);
                return apartmentItemVo;
            } else {
                // 递归重试
                Thread.sleep(50);
                return selectApartmentItemVoById(id);
            }

        } catch (InterruptedException e) {
            log.error("获取锁异常，id={}", id, e);
            Thread.currentThread().interrupt();
            throw new RuntimeException("获取锁失败", e);
        } finally {
            // 释放锁
            if (isLocked && lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.info("释放锁，id={}", id);
            }
        }


    }
}




