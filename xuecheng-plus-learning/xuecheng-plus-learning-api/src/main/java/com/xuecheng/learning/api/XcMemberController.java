package com.xuecheng.learning.api;

import com.xuecheng.base.exception.XueChengPlusException;
import com.xuecheng.base.model.PageResult;
import com.xuecheng.learning.model.dto.MemberDto;
import com.xuecheng.learning.service.XcMemberService;
import com.xuecheng.learning.util.SecurityUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @description 机构成员管理接口
 * 本服务 context-path 为 /learning（Nacos 配置），网关不剥前缀转发 /learning/xc-member/**，
 * context-path 消费掉 /learning 后实际映射为 /xc-member
 * @author itcast
 */
@Api(value = "机构成员管理接口", tags = "机构成员管理接口")
@Slf4j
@RestController
@RequestMapping("/xc-member")
public class XcMemberController {

    @Autowired
    XcMemberService xcMemberService;

    /**
     * @description 机构id只从 JWT 取，前端传入一律忽略
     */
    private String getMyCompanyId() {
        SecurityUtil.XcUser user = SecurityUtil.getUser();
        if (user == null || StringUtils.isBlank(user.getCompanyId())) {
            XueChengPlusException.cast("当前账号未绑定机构");
        }
        return user.getCompanyId();
    }

    @ApiOperation("机构成员分页查询")
    @PreAuthorize("hasAnyAuthority('xc_teachmanager')")
    @PostMapping("/list")
    public PageResult<MemberDto> list(@RequestParam(value = "pageNo", defaultValue = "1") Long pageNo,
                                      @RequestParam(value = "pageSize", defaultValue = "10") Long pageSize) {
        return xcMemberService.pageList(getMyCompanyId(), pageNo, pageSize);
    }

    @ApiOperation("根据手机号查询用户")
    @PreAuthorize("hasAnyAuthority('xc_teachmanager')")
    @GetMapping("/get-by-phone")
    public MemberDto getByPhone(@RequestParam("phone") String phone) {
        return xcMemberService.findUserByPhone(phone);
    }

    @ApiOperation("绑定成员")
    @PreAuthorize("hasAnyAuthority('xc_teachmanager')")
    @PostMapping("/binding")
    public void binding(@RequestParam("phone") String phone, @RequestParam("userId") String userId) {
        xcMemberService.bind(getMyCompanyId(), phone, userId);
    }

    @ApiOperation("解绑成员")
    @PreAuthorize("hasAnyAuthority('xc_teachmanager')")
    @PostMapping("/unbinding/{memberId}")
    public void unbinding(@PathVariable("memberId") String memberId) {
        xcMemberService.unbind(getMyCompanyId(), memberId);
    }

}
