package com.logistics.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.logistics.common.api.CommonResult;
import com.logistics.entity.LogisticsAddress;
import com.logistics.entity.User;
import com.logistics.mapper.UserMapper;
import com.logistics.service.LogisticsAddressService;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/user/address")
public class AddressBookController {

    @Autowired
    private LogisticsAddressService addressService;

    @Autowired
    private UserMapper userMapper;

    @GetMapping("/list")
    public CommonResult<List<LogisticsAddress>> list() {
        Long userId = getCurrentUserId();
        if (userId == null) return CommonResult.unauthorized(null);
        return CommonResult.success(addressService.list(
            new LambdaQueryWrapper<LogisticsAddress>().eq(LogisticsAddress::getUserId, userId)
        ));
    }

    @PostMapping("/add")
    public CommonResult<Boolean> add(@RequestBody LogisticsAddress address) {
        Long userId = getCurrentUserId();
        if (userId == null) return CommonResult.unauthorized(null);
        address.setUserId(userId);
        if (address.getIsDefault() != null && address.getIsDefault()) {
            addressService.update(new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<LogisticsAddress>()
                .eq(LogisticsAddress::getUserId, userId).set(LogisticsAddress::getIsDefault, false));
        }
        return CommonResult.success(addressService.save(address));
    }

    @PostMapping("/update")
    public CommonResult<Boolean> update(@RequestBody LogisticsAddress address) {
        Long userId = getCurrentUserId();
        if (userId == null) return CommonResult.unauthorized(null);
        address.setUserId(userId);
        if (address.getIsDefault() != null && address.getIsDefault()) {
            addressService.update(new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<LogisticsAddress>()
                .eq(LogisticsAddress::getUserId, userId).set(LogisticsAddress::getIsDefault, false));
        }
        return CommonResult.success(addressService.updateById(address));
    }

    @PostMapping("/delete/{id}")
    public CommonResult<Boolean> delete(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        if (userId == null) return CommonResult.unauthorized(null);
        // 确保只能删除自己的地址
        return CommonResult.success(addressService.remove(
            new LambdaQueryWrapper<LogisticsAddress>()
                .eq(LogisticsAddress::getId, id)
                .eq(LogisticsAddress::getUserId, userId)
        ));
    }

    /**
     * 从 Shiro Session 获取当前登录消费者 ID
     */
    private Long getCurrentUserId() {
        try {
            Subject subject = SecurityUtils.getSubject();
            if (!subject.isAuthenticated()) return null;
            String principal = (String) subject.getPrincipal();
            if (principal == null || !principal.startsWith("1:")) return null;
            String username = principal.split(":", 2)[1];
            User user = userMapper.selectByUsername(username);
            return user != null ? user.getId() : null;
        } catch (Exception e) {
            return null;
        }
    }
}

