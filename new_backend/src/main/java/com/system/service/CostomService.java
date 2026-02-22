package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.Costom.CostomLoginDTO;
import com.system.dto.User.UserChangePwdDTO;
import com.system.dto.User.UserUpdateDTO;
import com.system.entity.Costom;
import com.system.entity.ResponseResult;

public interface CostomService extends IService<Costom> {
    ResponseResult register(String username, String account, String password);

    ResponseResult login(CostomLoginDTO request);

    ResponseResult getIdandName();

    String getUserName(Long authorCustomId);
    String getAvatar(Long authorCustomId);

    ResponseResult updateInfo(UserUpdateDTO request);

    ResponseResult changePassword(UserChangePwdDTO request);
}
