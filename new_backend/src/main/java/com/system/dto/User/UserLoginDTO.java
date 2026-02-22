package com.system.dto.User;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UserLoginDTO {
    @NotBlank(message = "账号不能为空")
    @Pattern(regexp = "^\\S{5,16}$", message = "用户名长度为5-16位，不能包含空格")
    private String account;

    @NotBlank(message = "密码不能为空")
    @Pattern(regexp = "^\\S{5,16}$", message = "密码长度为5-16位，不能包含空格")
    private String password;

    @NotBlank(message = "角色不能为空")
    @Pattern(regexp = "^(admin)$", message = "角色必须为admin") // 修改正则只允许admin
    private String role;
}
