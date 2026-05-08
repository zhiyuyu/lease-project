package com.atguigu.lease.web.app.ai.function;

import com.atguigu.lease.model.entity.RoomInfo;
import com.atguigu.lease.web.app.service.RoomInfoService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class RoomFunction {

    private final RoomInfoService roomInfoService;
    private final ObjectMapper objectMapper;

    private static final int MAX_RESULT_SIZE = 20;

    @Tool(description = "根据价格范围、公寓ID等条件查询房间列表。当用户询问租金、价格、价位、多少钱、便宜、贵等相关问题时，必须使用此工具进行数据库查询获取实时数据。")
    public String queryRooms(
            @ToolParam(description = "公寓ID（可选）：用户指定了某个公寓时传入，不指定则查询所有公寓的房间") Long apartmentId,
            @ToolParam(description = "最低价格（元/月）（可选）：筛选租金大于等于此金额的房间，例：传入2000表示查找2000元及以上的房间") Integer minPrice,
            @ToolParam(description = "最高价格（元/月）（可选）：筛选租金小于等于此金额的房间，例：传入2400表示查找2400元及以下的房间") Integer maxPrice
    ) {
        try {
            LambdaQueryWrapper<RoomInfo> wrapper = new LambdaQueryWrapper<>();

            if (apartmentId != null) {
                wrapper.eq(RoomInfo::getApartmentId, apartmentId);
            }
            if (minPrice != null && minPrice > 0) {
                wrapper.ge(RoomInfo::getRent, BigDecimal.valueOf(minPrice));
            }
            if (maxPrice != null && maxPrice > 0) {
                wrapper.le(RoomInfo::getRent, BigDecimal.valueOf(maxPrice));
            }

            wrapper.orderByDesc(RoomInfo::getCreateTime);
            wrapper.last("LIMIT " + MAX_RESULT_SIZE);

            List<RoomInfo> list = roomInfoService.list(wrapper);
            return objectMapper.writeValueAsString(list);
        } catch (Exception e) {
            return "{\"error\": \"查询失败: " + e.getMessage() + "\"}";
        }
    }

    @Tool(description = "根据房间ID查询房间详细信息，包含房间号、租金、配套设施、支付方式等完整信息。")
    public String getRoomDetail(
            @ToolParam(description = "房间ID（必填）：从查询结果中获取的房间唯一标识") Long roomId
    ) {
        try {
            var roomDetail = roomInfoService.getDetailById(roomId);
            if (roomDetail == null) {
                return "{\"error\": \"未找到该房间信息\"}";
            }
            return objectMapper.writeValueAsString(roomDetail);
        } catch (Exception e) {
            return "{\"error\": \"查询失败: " + e.getMessage() + "\"}";
        }
    }
}
