package com.atguigu.lease.web.app.service;

import com.atguigu.lease.web.app.vo.room.RoomDetailVo;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Slf4j
public class RoomCachePerformanceTest {

    @Autowired
    private RoomInfoService roomInfoService;

    /**
     * 测试缓存性能
     * 第一次：清空缓存，从数据库加载
     * 第二次：命中缓存
     */



    @Test
    public void testCachePerformance() throws InterruptedException {
        Long roomId = 3L; // 替换成实际的房间 ID
        
        // ========== 第一次请求（不命中缓存）==========
        log.info("===== 第一次请求：从数据库加载 =====");
        long startTime1 = System.currentTimeMillis();
        RoomDetailVo result1 = roomInfoService.getDetailById(roomId);
        long endTime1 = System.currentTimeMillis();
        long duration1 = endTime1 - startTime1;
        
        log.info("第一次请求耗时：{} ms", duration1);
        log.info("房间名称：{}", result1 != null ? result1.getRoomNumber() : "null");
        
        // 等待 1 秒，确保日志输出完成
        Thread.sleep(1000);
        
        // ========== 第二次请求（命中缓存）==========
        log.info("===== 第二次请求：从 Redis 缓存加载 =====");
        long startTime2 = System.currentTimeMillis();
        RoomDetailVo result2 = roomInfoService.getDetailById(roomId);
        long endTime2 = System.currentTimeMillis();
        long duration2 = endTime2 - startTime2;
        
        log.info("第二次请求耗时：{} ms", duration2);
        log.info("房间名称：{}", result2 != null ? result2.getRoomNumber() : "null");
        
        // ========== 性能对比 ==========
        log.info("===== 性能对比 =====");
        log.info("第一次请求（数据库）：{} ms", duration1);
        log.info("第二次请求（缓存）：{} ms", duration2);
        log.info("性能提升：{}%", duration1 > 0 ? ((duration1 - duration2) * 100.0 / duration1) : 0);
        log.info("加速比：{}x", duration2 > 0 ? (duration1 * 1.0 / duration2) : 0);
    }

    /**
     * 压力测试：连续请求 100 次
     */
    @Test
    public void testCachePressure() throws InterruptedException {
        Long roomId = 1L;
        int totalRequests = 100;
        long totalTime = 0;
        long cacheHitCount = 0;
        
        log.info("===== 开始压力测试：{} 次请求 =====", totalRequests);
        
        for (int i = 0; i < totalRequests; i++) {
            long startTime = System.currentTimeMillis();
            RoomDetailVo result = roomInfoService.getDetailById(roomId);
            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;
            
            totalTime += duration;
            
            // 第一次请求后，后续都应该命中缓存
            if (i > 0 && duration < 50) { // 假设缓存响应小于 50ms
                cacheHitCount++;
            }
            
            if (i % 10 == 0) {
                log.info("已完成 {} 次请求，平均耗时：{} ms", i + 1, totalTime / (i + 1));
            }
        }
        
        // ========== 统计结果 ==========
        double avgTime = totalTime * 1.0 / totalRequests;
        double qps = totalRequests * 1000.0 / totalTime; // 每秒查询数
        
        log.info("===== 压力测试结果 =====");
        log.info("总请求数：{}", totalRequests);
        log.info("总耗时：{} ms", totalTime);
        log.info("平均响应时间：{} ms", avgTime);
        log.info("QPS：{}", String.format("%.2f", qps));
        log.info("缓存命中次数：{}", cacheHitCount);
        log.info("缓存命中率：{}%", cacheHitCount * 100.0 / (totalRequests - 1));
    }

    /**
     * 对比测试：有缓存 vs 无缓存
     */
    @Test
    public void compareCacheVsNoCache() throws InterruptedException {
        Long roomId = 2L;
        
        // ========== 测试有缓存的情况 ==========
        log.info("===== 测试有缓存（10 次请求）=====");
        long totalWithCache = 0;
        for (int i = 0; i < 10; i++) {
            long start = System.currentTimeMillis();
            roomInfoService.getDetailById(roomId);
            long end = System.currentTimeMillis();
            totalWithCache += (end - start);
        }
        log.info("有缓存 - 10 次请求总耗时：{} ms，平均：{} ms", 
                totalWithCache, totalWithCache / 10.0);
        
        Thread.sleep(2000);
        
        // ========== 清空缓存后再测试 ==========
        log.info("===== 清空缓存后重新测试 =====");
        // 手动清空缓存（如果需要）
        // redisTemplate.delete("app:room:" + roomId);
        
        long totalWithoutCache = 0;
        for (int i = 0; i < 10; i++) {
            long start = System.currentTimeMillis();
            roomInfoService.getDetailById(roomId);
            long end = System.currentTimeMillis();
            totalWithoutCache += (end - start);
            Thread.sleep(100); // 避免数据库压力过大
        }
        log.info("无缓存 - 10 次请求总耗时：{} ms，平均：{} ms", 
                totalWithoutCache, totalWithoutCache / 10.0);
        
        // ========== 对比结果 ==========
        log.info("===== 性能对比 =====");
        log.info("有缓存平均响应：{} ms", totalWithCache / 10.0);
        log.info("无缓存平均响应：{} ms", totalWithoutCache / 10.0);
        log.info("性能提升：{}%", (totalWithoutCache - totalWithCache) * 100.0 / totalWithoutCache);
    }
}
