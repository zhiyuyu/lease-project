package com.atguigu.lease.web.app.service.impl;

import com.atguigu.lease.common.constant.RedisConstant;
import com.atguigu.lease.common.login.LoginUserHolder;
import com.atguigu.lease.model.dto.BrowsingHistoryMessage;
import com.atguigu.lease.model.entity.*;
import com.atguigu.lease.model.enums.ItemType;
import com.atguigu.lease.web.app.cache.DictionaryCacheManager;
import com.atguigu.lease.web.app.mapper.*;
import com.atguigu.lease.web.app.service.ApartmentInfoService;
import com.atguigu.lease.web.app.service.BrowsingHistoryService;
import com.atguigu.lease.web.app.service.RoomInfoService;
import com.atguigu.lease.web.app.vo.apartment.ApartmentItemVo;
import com.atguigu.lease.web.app.vo.attr.AttrValueVo;
import com.atguigu.lease.web.app.vo.fee.FeeValueVo;
import com.atguigu.lease.web.app.vo.graph.GraphVo;
import com.atguigu.lease.web.app.vo.room.RoomDetailVo;
import com.atguigu.lease.web.app.vo.room.RoomItemVo;
import com.atguigu.lease.web.app.vo.room.RoomQueryVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author liubo
 * @description 针对表【room_info(房间信息表)】的数据库操作Service实现
 * @createDate 2023-07-26 11:12:39
 */
@Service
@Slf4j
public class RoomInfoServiceImpl extends ServiceImpl<RoomInfoMapper, RoomInfo>
        implements RoomInfoService {

    @Autowired
    private RoomInfoMapper roomInfoMapper;

    @Autowired
    private GraphInfoMapper graphInfoMapper;

    @Autowired
    private LeaseTermMapper leaseTermMapper;

    @Autowired
    private FacilityInfoMapper facilityInfoMapper;

    @Autowired
    private LabelInfoMapper labelInfoMapper;

    @Autowired
    private PaymentTypeMapper paymentTypeMapper;

    @Autowired
    private AttrValueMapper attrValueMapper;

    @Autowired
    private FeeValueMapper feeValueMapper;

    @Autowired
    private ApartmentInfoService apartmentInfoService;

//    @Autowired
//    private BrowsingHistoryService browsingHistoryService;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private DictionaryCacheManager cacheManager;

    @Override
    public IPage<RoomItemVo> pageItem(IPage<RoomItemVo> page, RoomQueryVo queryVo) {
        return roomInfoMapper.pageItem(page,queryVo);
    }

    @Override
    public IPage<RoomItemVo> pageItemByApartmentId(Page<RoomItemVo> page, Long id) {
        return roomInfoMapper.pageItemByApartmentId(page,id);
    }

    @Autowired
    private RedisTemplate<String,Object> redisTemplate;

    @Autowired
    private RedissonClient redissonClient;

    @Override
    public RoomDetailVo getDetailById(Long id) {
        //1.先从缓存中查询
        String key = RedisConstant.APP_ROOM_PREFIX + id;

        RoomDetailVo roomDetailVo = (RoomDetailVo)redisTemplate.opsForValue().get(key);
        boolean isLocked = false;
        String lockKey = "lock:room:" + id; //分布式锁的key
        RLock lock = redissonClient.getLock(lockKey);//获取锁
        if (roomDetailVo==null){
            try {
                //尝试获取锁
                isLocked = lock.tryLock(3, 10, TimeUnit.SECONDS);

                if (isLocked){
                    log.info("获取锁成功，id={}",id);
                    //双重检查缓存（防止其他线程已经写入缓存）
                    roomDetailVo = (RoomDetailVo)redisTemplate.opsForValue().get(key);
                    if (roomDetailVo!=null){
                        return roomDetailVo;
                    }
                    //1.查询房间信息
                    RoomInfo roomInfo = roomInfoMapper.selectById(id);

                    //优化缓存穿透
                    if (roomInfo == null) {
                        redisTemplate.opsForValue().set(key,null,5,TimeUnit.MINUTES);
                        return null;
                    }
                    //2.查询图片
                    List<GraphVo> graphVoList = graphInfoMapper.selectListByItemTypeAndId(ItemType.ROOM, id);
                    //3.查询租期
                    List<LeaseTerm> leaseTermList = leaseTermMapper.selectListByRoomId(id);
                    //4.查询配套
                    List<FacilityInfo> facilityInfoList = facilityInfoMapper.selectListByRoomId(id);
                    //5.查询标签
                    List<LabelInfo> labelInfoList = labelInfoMapper.selectListByRoomId(id);
                    //6.查询支付方式
                    List<PaymentType> paymentTypeList = paymentTypeMapper.selectListByRoomId(id);
                    //7.查询基本属性
                    List<AttrValueVo> attrValueVoList = attrValueMapper.selectListByRoomId(id);
                    //8.查询杂费信息
                    List<FeeValueVo> feeValueVoList = feeValueMapper.selectListByApartmentId(roomInfo.getApartmentId());
                    //9.查询公寓信息
                    ApartmentItemVo apartmentItemVo = apartmentInfoService.selectApartmentItemVoById(roomInfo.getApartmentId());

                    roomDetailVo = new RoomDetailVo();
                    BeanUtils.copyProperties(roomInfo, roomDetailVo);

                    roomDetailVo.setApartmentItemVo(apartmentItemVo);
                    roomDetailVo.setGraphVoList(graphVoList);
                    roomDetailVo.setAttrValueVoList(attrValueVoList);
                    roomDetailVo.setFacilityInfoList(facilityInfoList);
                    roomDetailVo.setLabelInfoList(labelInfoList);
                    roomDetailVo.setPaymentTypeList(paymentTypeList);
                    roomDetailVo.setFeeValueVoList(feeValueVoList);
                    roomDetailVo.setLeaseTermList(leaseTermList);

                    // 8. 写入缓存（随机过期时间，防雪崩）
                    long expireMinutes = 25 + (long)(Math.random() * 10);
                    redisTemplate.opsForValue().set(key, roomDetailVo, expireMinutes, TimeUnit.MINUTES);

                    log.info("缓存已写入，id={}, 过期时间={}分钟", id, expireMinutes);
                } else {
                    log.warn("获取锁失败，重试查询缓存，id={}", id);
                    // 获取锁失败，休眠后重试
                    Thread.sleep(50);
                    return getDetailById(id); // 递归重试
                }
            } catch (InterruptedException e) {
                log.error("获取锁异常，id={}", id, e);
                Thread.currentThread().interrupt();
                throw new RuntimeException("获取锁失败", e);
            } finally {
                // 9. 释放锁（只释放自己持有的锁）
                if (isLocked && lock.isHeldByCurrentThread()) {
                    lock.unlock();
                    log.info("释放锁，id={}", id);
                }
            }
        }

        //保存浏览记录
        //browsingHistoryService.saveHistory(LoginUserHolder.getLoginUser().getUserId(),id);

        // 保存浏览记录（仅在用户已登录时）
//        try {
//            var loginUser = LoginUserHolder.getLoginUser();
//            if (loginUser != null && loginUser.getUserId() != null) {
//                browsingHistoryService.saveHistory(loginUser.getUserId(), id);
//            }
//        } catch (Exception e) {
//            log.warn("保存浏览历史失败：{}", e.getMessage());
//        }

        // 将消息发送到名为 "browsing.history.exchange" 的交换机，路由键为 "save"
        //RabbitTemplate 是 Spring 提供的发送消息的工具。
        //convertAndSend(exchange, routingKey, message) 是最常用的方法。
        try {
            BrowsingHistoryMessage message = new BrowsingHistoryMessage();
            message.setUserId(LoginUserHolder.getLoginUser().getUserId());
            message.setRoomId(id);
            rabbitTemplate.convertAndSend("browsing.history.exchange","save",message);
        } catch (Exception e) {
            log.warn("发送浏览记录消息失败：{}", e.getMessage());
        }

        return roomDetailVo;
    }


}




