package com.logistics.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.logistics.common.api.CommonResult;
import com.logistics.dto.ExceptionReportRequest;
import com.logistics.dto.TraceLogRequest;
import com.logistics.entity.Courier;
import com.logistics.entity.LogisticsOrder;
import com.logistics.mapper.CourierMapper;
import com.logistics.service.LogisticsExceptionService;
import com.logistics.service.LogisticsOrderService;
import com.logistics.service.LogisticsTraceService;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.util.UUID;

/**
 * 快递员端控制器 (roleType=2)
 */
@RestController
@RequestMapping("/courier")
public class CourierController {

    @Autowired
    private LogisticsOrderService orderService;

    @Autowired
    private LogisticsTraceService traceService;

    @Autowired
    private LogisticsExceptionService exceptionService;

    @Autowired
    private CourierMapper courierMapper;

    // ----------------------------------------------------------------
    // 任务列表
    // ----------------------------------------------------------------

    /**
     * 获取任务列表 (待揽收 pickup / 待派送 delivery)
     * GET /api/courier/tasks?type=pickup&page=1&size=10
     */
    @GetMapping("/tasks")
    public CommonResult<Page<LogisticsOrder>> getTasks(
            @RequestParam(defaultValue = "pickup") String type,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {

        Courier courier = getCurrentCourier();
        if (courier == null) return CommonResult.unauthorized(null);

        Page<LogisticsOrder> tasks = orderService.listCourierTasks(courier.getStationId(), type, pageNum, pageSize);
        return CommonResult.success(tasks);
    }

    // ----------------------------------------------------------------
    // 物流扫码：录入节点
    // ----------------------------------------------------------------

    /**
     * 录入轨迹记录 (同步更新订单状态)
     * POST /api/courier/trace/add
     */
    @PostMapping("/trace/add")
    public CommonResult<Void> addTrace(@RequestBody @Validated TraceLogRequest request) {
        Courier courier = getCurrentCourier();
        if (courier == null) return CommonResult.unauthorized(null);

        boolean ok = traceService.addTraceAndNavigate(request, courier);
        return ok ? CommonResult.success(null, "物流采集成功") : CommonResult.failed("录入失败，运单不存在");
    }

    // ----------------------------------------------------------------
    // 异常上报
    // ----------------------------------------------------------------

    /**
     * 上报物流异常
     * POST /api/courier/exception/report
     */
    @PostMapping("/exception/report")
    public CommonResult<Void> reportException(@RequestBody @Validated ExceptionReportRequest request) {
        Courier courier = getCurrentCourier();
        if (courier == null) return CommonResult.unauthorized(null);

        boolean ok = exceptionService.reportException(request, courier);
        return ok ? CommonResult.success(null, "异常已记录，请妥善处理物品") : CommonResult.failed("上报失败");
    }

    /**
     * 上传图片 (异常配套图)
     * POST /api/courier/upload
     */
    @PostMapping("/upload")
    public CommonResult<String> uploadPhoto(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) return CommonResult.failed("文件为空");
        
        try {
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String fileName = UUID.randomUUID().toString() + extension;
            
            String uploadDir = System.getProperty("user.dir") + File.separator + "uploads";
            File dir = new File(uploadDir);
            if (!dir.exists()) dir.mkdirs();
            
            File dest = new File(dir, fileName);
            file.transferTo(dest);
            
            // 返回访问路径
            return CommonResult.success("/uploads/" + fileName);
        } catch (Exception e) {
            return CommonResult.failed("上传失败: " + e.getMessage());
        }
    }

    // ----------------------------------------------------------------
    // 获取当前登录快递员
    // ----------------------------------------------------------------

    private Courier getCurrentCourier() {
        Subject subject = SecurityUtils.getSubject();
        if (!subject.isAuthenticated()) return null;
        String principal = (String) subject.getPrincipal(); // 格式: "2:username"
        if (principal == null || !principal.startsWith("2:")) return null;
        String username = principal.split(":", 2)[1];
        return courierMapper.selectByUsername(username);
    }
}
