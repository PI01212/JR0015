package com.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.Costom.CostomLoginDTO;
import com.system.dto.User.UserChangePwdDTO;
import com.system.dto.User.UserUpdateDTO;
import com.system.entity.Costom;
import com.system.entity.ResponseResult;
import com.system.entity.User;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.CostomMapper;
import com.system.service.CostomService;
import com.system.utils.BeanCopyUtils;
import com.system.utils.JwtUtil;
import com.system.utils.Md5Util;
import com.system.utils.RedisCache;
import com.system.vo.Costom.CostomInfoVo;
import com.system.vo.Costom.CostomLoginVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class CostomServiceImpl extends ServiceImpl<CostomMapper, Costom> implements CostomService {
    @Autowired
    private CostomMapper costomMapper;
    @Autowired
    private RedisCache redisCache;
    @Override
    public ResponseResult register(String username, String account, String password) {
        //判断是否存在这个用户
        LambdaQueryWrapper<Costom> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Costom::getUsername, username);
        Costom u = costomMapper.selectOne(queryWrapper);
        //用户存在
        if (!Objects.isNull(u)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.USERNAME_EXIST);
        }
        //用户不存在，进行注册
        Costom costom = new Costom();
        costom.setUsername(username);
        costom.setAccount(account);
        costom.setRole("costom");
        //加密密码
        String md5String = Md5Util.getMD5String(password);
        costom.setPasswordHash(md5String);
        costomMapper.insert(costom);
        return ResponseResult.okResult();
    }

    @Override
    public ResponseResult login(CostomLoginDTO request) {

        String account = request.getAccount();
        String password = request.getPassword();
        String role = request.getRole(); // 获取角色参数

        // 根据用户名查询用户信息
        LambdaQueryWrapper<Costom> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Costom::getAccount, account);
        Costom costom = costomMapper.selectOne(queryWrapper);

        // 用户不存在或者密码错误就返回错误信息
        if (Objects.isNull(costom)||!Md5Util.getMD5String(password).equals(costom.getPasswordHash())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.LOGIN_ERROR);
        }

        if (!"costom".equals(role)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.ROLE_ERROR, "角色权限不足");
        }

        // 密码正确就生成token
        String costomId = costom.getId().toString();
        String jwt = JwtUtil.createJWT(costomId);
        // 返回用户信息和token
        CostomInfoVo costomInfoVo = BeanCopyUtils.copyBean(costom, CostomInfoVo.class);
        // 把用户信息存入redis
        redisCache.setCacheObject("login:"+costomId,costomInfoVo);
        return ResponseResult.okResult(new CostomLoginVo(jwt,costomInfoVo));
    }

    @Override
    public ResponseResult getIdandName() {
        try {
            // 方式1: 直接查询所有数据，不添加条件
            List<Map<String, Object>> result = costomMapper.selectMaps(
                    Wrappers.<Costom>query()
                            .select("id", "username")
            );

            if (result == null || result.isEmpty()) {
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
            }

            return ResponseResult.okResult(result);

        } catch (Exception e) {
            log.error("获取客户ID和用户名列表失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public String getUserName(Long authorCustomId) {
        if (authorCustomId == null) {
            return "未知作者";
        }

        Costom costom = this.getById(authorCustomId);
        if (costom != null && costom.getUsername() != null) {
            return costom.getUsername();
        }

        return "未知作者";
    }
    public String getAvatar(Long authorCustomId) {
        Costom costom = this.getById(authorCustomId);
            return costom.getAvatar();
    }

    @Override
    public ResponseResult updateInfo(UserUpdateDTO request) {
        Costom costom = BeanCopyUtils.copyBean(request, Costom.class);
        //更新用户信息
        costomMapper.updateById(costom);
        return ResponseResult.okResult();
    }

    @Override
    public ResponseResult changePassword(UserChangePwdDTO request) {
        Long id = request.getId();
        Costom costom = costomMapper.selectById(id);
        if (Objects.isNull(costom) ||!Md5Util.getMD5String(request.getOldPassword()).equals(costom.getPasswordHash())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.OLD_PASSWORD_ERROR);
        }
        //加密密码
        String md5String = Md5Util.getMD5String(request.getNewPassword());
        //使用update查找id等于request.getId()的用户，并更新密码
        costom.setPasswordHash(md5String);
        costomMapper.updateById(costom);
        return ResponseResult.okResult();
    }
}
