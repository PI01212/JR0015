package com.system.vo.Costom;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CostomInfoVo {
    private Long id;
    //用户名（唯一）
    private String username;
    //用户昵称（可选）
    private String account;
    //邮箱地址（可选）
    private String email;

    private String address;
    //头像URL
    private String avatar;

    private String role;
}
