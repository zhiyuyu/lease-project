package com.atguigu.lease.web.app.ai.function;

import com.atguigu.lease.model.entity.ApartmentInfo;
import com.atguigu.lease.web.app.service.ApartmentInfoService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ApartmentFunction {

    private final ApartmentInfoService apartmentInfoService;
    private final ObjectMapper objectMapper;

    @Tool(description = "按区域、城市、省份、关键词等条件查询公寓列表，如果没有传入条件则默认查询所有公寓信息。当用户询问有哪些公寓、帮我找公寓、查询公寓、想租公寓等相关问题时，必须使用此工具查询数据库获取实时数据。")
    public String queryApartments(
            @ToolParam(required = false,description = "区域名称（可选）：如\"朝阳区\"、\"海淀区\"、\"西城区\"等") String districtName,
            @ToolParam(required = false,description = "城市名称（可选）：如\"北京\"、\"上海\"、\"广州\"等") String cityName,
            @ToolParam(required = false,description = "省份名称（可选）：如\"北京\"、\"上海\"、\"广东\"等") String provinceName,
            @ToolParam(required = false,description = "公寓名称关键词（可选）：用于模糊搜索公寓名称") String keyword
    ) {
        try {
            LambdaQueryWrapper<ApartmentInfo> wrapper = new LambdaQueryWrapper<>();

            if (districtName != null && !districtName.isEmpty()) {
                wrapper.like(ApartmentInfo::getDistrictName, districtName);
            }
            if (cityName != null && !cityName.isEmpty()) {
                wrapper.like(ApartmentInfo::getCityName, cityName)
                       .or().like(ApartmentInfo::getProvinceName, cityName);
            }
            if (provinceName != null && !provinceName.isEmpty()) {
                wrapper.like(ApartmentInfo::getProvinceName, provinceName);
            }
            if (keyword != null && !keyword.isEmpty()) {
                wrapper.like(ApartmentInfo::getName, keyword);
            }

            wrapper.orderByDesc(ApartmentInfo::getCreateTime);

            List<ApartmentInfo> list = apartmentInfoService.list(wrapper);
            return objectMapper.writeValueAsString(list);
        } catch (Exception e) {
            return "{\"error\": \"查询失败: " + e.getMessage() + "\"}";
        }
    }

    @Tool(description = "根据公寓ID查询公寓详细信息，包含公寓名称、介绍、地址、联系电话、配套设置等完整信息。")
    public String getApartmentDetail(
            @ToolParam(description = "公寓ID（必填）：从公寓列表查询结果中获取的公寓唯一标识") Long apartmentId
    ) {
        try {
            ApartmentInfo apartment = apartmentInfoService.getById(apartmentId);
            if (apartment == null) {
                return "{\"error\": \"未找到该公寓信息\"}";
            }
            return objectMapper.writeValueAsString(apartment);
        } catch (Exception e) {
            return "{\"error\": \"查询失败: " + e.getMessage() + "\"}";
        }
    }
}
