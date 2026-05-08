package com.atguigu.lease.web.app.service;

import com.atguigu.lease.web.app.vo.user.LoginVo;
import com.atguigu.lease.web.app.vo.user.UserInfoVo;

public interface LoginService {
    void sendSMSCode(String phone);

    String login(LoginVo loginVo);

    UserInfoVo getUserInfo(Long userId);
}
