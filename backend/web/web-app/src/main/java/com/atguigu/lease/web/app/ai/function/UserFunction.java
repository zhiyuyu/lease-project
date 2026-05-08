package com.atguigu.lease.web.app.ai.function;

import com.atguigu.lease.model.entity.UserInfo;
import com.atguigu.lease.web.app.service.UserInfoService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserFunction {

    private final UserInfoService userInfoService;
    private final ObjectMapper objectMapper;

    @Tool(description = "根据用户ID查询用户基本信息，包含昵称、头像、手机号等用户资料。")
    public String getUserById(
            @ToolParam(description = "用户ID（必填）：用户的唯一标识数字") Long userId
    ) {
        try {
            UserInfo user = userInfoService.getById(userId);
            if (user == null) {
                return "{\"error\": \"未找到该用户信息\"}";
            }
            return objectMapper.writeValueAsString(user);
        } catch (Exception e) {
            return "{\"error\": \"查询失败: " + e.getMessage() + "\"}";
        }
    }

    @Tool(description = "根据手机号码查询用户信息，用于通过手机号验证或查找用户。")
    public String getUserByPhone(
            @ToolParam(description = "手机号码（必填）：用户的登录手机号，格式为11位数字") String phone
    ) {
        try {
            LambdaQueryWrapper<UserInfo> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(UserInfo::getPhone, phone);
            UserInfo user = userInfoService.getOne(wrapper);
            if (user == null) {
                return "{\"error\": \"未找到该用户信息\"}";
            }
            return objectMapper.writeValueAsString(user);
        } catch (Exception e) {
            return "{\"error\": \"查询失败: " + e.getMessage() + "\"}";
        }
    }
}
