package com.dealership.service.controller;

import com.dealership.service.common.Result;
import com.dealership.service.dto.LoginDTO;
import com.dealership.service.dto.LoginVO;
import com.dealership.service.entity.SysUser;
import com.dealership.service.security.UserPrincipal;
import com.dealership.service.service.AuthService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "认证接口")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @ApiOperation("登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Validated @RequestBody LoginDTO loginDTO) {
        LoginVO vo = authService.login(loginDTO);
        return Result.success(vo);
    }

    @ApiOperation("获取当前用户信息")
    @GetMapping("/me")
    public Result<SysUser> getCurrentUser(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        if (userPrincipal == null) {
            return Result.error(401, "未登录");
        }
        SysUser user = authService.getCurrentUser(userPrincipal.getUserId());
        return Result.success(user);
    }

    @ApiOperation("获取当前用户角色")
    @GetMapping("/roles")
    public Result<List<String>> getUserRoles(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        if (userPrincipal == null) {
            return Result.error(401, "未登录");
        }
        List<String> roles = authService.getUserRoles(userPrincipal.getUserId());
        return Result.success(roles);
    }
}
