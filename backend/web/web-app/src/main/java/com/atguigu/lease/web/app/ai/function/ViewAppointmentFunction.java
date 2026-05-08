package com.atguigu.lease.web.app.ai.function;

import com.atguigu.lease.model.entity.ViewAppointment;
import com.atguigu.lease.web.app.service.ViewAppointmentService;
import com.atguigu.lease.web.app.vo.appointment.AppointmentDetailVo;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ViewAppointmentFunction {

    private final ViewAppointmentService viewAppointmentService;
    private final ObjectMapper objectMapper;

    @Tool(description = "查询当前登录用户的所有预约看房记录列表，包含预约的公寓名称、预约时间、预约状态等信息。")
    public String listMyAppointments() {
        try {
            List<?> list = viewAppointmentService.listItem();
            return objectMapper.writeValueAsString(list);
        } catch (Exception e) {
            return "{\"error\": \"查询失败: " + e.getMessage() + "\"}";
        }
    }

    @Tool(description = "根据预约ID查询预约详情，包含公寓信息、预约时间、状态等完整信息。")
    public String getAppointmentDetail(
            @ToolParam(description = "预约ID（必填）：从预约列表中获取的预约唯一标识") Long appointmentId
    ) {
        try {
            AppointmentDetailVo detail = viewAppointmentService.getDetailById(appointmentId);
            if (detail == null) {
                return "{\"error\": \"未找到该预约信息\"}";
            }
            return objectMapper.writeValueAsString(detail);
        } catch (Exception e) {
            return "{\"error\": \"查询失败: " + e.getMessage() + "\"}";
        }
    }

    @Tool(description = "创建新的看房预约。重要：调用此工具前必须先收集并确认用户的完整信息：公寓ID、姓名、手机号、预约时间。")
    public String createAppointment(
            @ToolParam(description = "公寓ID（必填）：用户想预约看房的公寓唯一标识") Long apartmentId,
            @ToolParam(description = "用户姓名（必填）：预约人的真实姓名") String name,
            @ToolParam(description = "联系电话（必填）：预约人的手机号，11位数字") String phone,
            @ToolParam(description = "预约时间（必填）：看房时间，格式为 yyyy-MM-dd HH:mm:ss，例如：2024-06-01 14:00:00") String appointmentTime,
            @ToolParam(description = "备注信息（可选）：用户的特殊需求或说明") String additionalInfo
    ) {
        try {
            ViewAppointment appointment = new ViewAppointment();
            appointment.setApartmentId(apartmentId);
            appointment.setName(name);
            appointment.setPhone(phone);
            appointment.setAdditionalInfo(additionalInfo);

            boolean success = viewAppointmentService.save(appointment);
            if (success) {
                return objectMapper.writeValueAsString(appointment);
            } else {
                return "{\"error\": \"预约创建失败\"}";
            }
        } catch (Exception e) {
            return "{\"error\": \"创建失败: " + e.getMessage() + "\"}";
        }
    }
}
