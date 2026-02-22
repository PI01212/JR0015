package com.system.vo.Costom;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CostomLoginVo {
    private String token;
    private CostomInfoVo userInfo;

}
