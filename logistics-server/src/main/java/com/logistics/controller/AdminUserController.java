package com.logistics.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.logistics.common.api.CommonResult;
import com.logistics.entity.Courier;
import com.logistics.entity.Station;
import com.logistics.entity.User;
import com.logistics.mapper.CourierMapper;
import com.logistics.mapper.StationMapper;
import com.logistics.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员：用户及基础数据维护 (roleType=3)
 */
@RestController
@RequestMapping("/admin")
public class AdminUserController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CourierMapper courierMapper;

    @Autowired
    private StationMapper stationMapper;

    // ----------------------------------------------------------------
    // 消费者维护 (User)
    // ----------------------------------------------------------------

    @GetMapping("/users")
    public CommonResult<Page<User>> listUsers(@RequestParam(defaultValue="1") int page, @RequestParam(defaultValue="10") int size) {
        return CommonResult.success(userMapper.selectPage(new Page<>(page, size), 
                new LambdaQueryWrapper<User>().orderByDesc(User::getCreateTime)));
    }

    @PostMapping("/users/add")
    public CommonResult<Void> addUser(@RequestBody User user) {
        userMapper.insert(user);
        return CommonResult.success(null);
    }

    @DeleteMapping("/users/{id}")
    public CommonResult<Void> deleteUser(@PathVariable Long id) {
        userMapper.deleteById(id);
        return CommonResult.success(null);
    }

    // ----------------------------------------------------------------
    // 快递员维护 (Courier)
    // ----------------------------------------------------------------

    @GetMapping("/couriers")
    public CommonResult<Page<Courier>> listCouriers(@RequestParam(defaultValue="1") int page, @RequestParam(defaultValue="10") int size) {
        return CommonResult.success(courierMapper.selectPage(new Page<>(page, size), 
                new LambdaQueryWrapper<Courier>().orderByDesc(Courier::getCreateTime)));
    }

    @PostMapping("/couriers/add")
    public CommonResult<Void> addCourier(@RequestBody Courier courier) {
        courierMapper.insert(courier);
        return CommonResult.success(null);
    }

    @PostMapping("/couriers/update")
    public CommonResult<Void> updateCourier(@RequestBody Courier courier) {
        courierMapper.updateById(courier);
        return CommonResult.success(null);
    }

    // ----------------------------------------------------------------
    // 网点维护 (Station)
    // ----------------------------------------------------------------

    @GetMapping("/stations")
    public CommonResult<Page<Station>> listStations(@RequestParam(defaultValue="1") int page, @RequestParam(defaultValue="10") int size) {
        return CommonResult.success(stationMapper.selectPage(new Page<>(page, size), 
                new LambdaQueryWrapper<Station>().orderByDesc(Station::getCreateTime)));
    }

    @PostMapping("/stations/add")
    public CommonResult<Void> addStation(@RequestBody Station station) {
        stationMapper.insert(station);
        return CommonResult.success(null);
    }
}
