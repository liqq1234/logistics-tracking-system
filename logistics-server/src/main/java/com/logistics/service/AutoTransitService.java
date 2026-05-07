package com.logistics.service;

import com.logistics.dto.TraceLogRequest;
import com.logistics.entity.Courier;
import com.logistics.entity.LogisticsOrder;
import com.logistics.service.LogisticsOrderService;
import com.logistics.service.LogisticsTraceService;
import cn.hutool.core.io.resource.ResourceUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AutoTransitService {

    private static final Logger log = LoggerFactory.getLogger(AutoTransitService.class);

    @Autowired
    private LogisticsTraceService traceService;

    @Autowired
    private LogisticsOrderService orderService;

    @Autowired
    private com.logistics.mapper.StationMapper stationMapper;

    // 定义全国一级核心枢纽名称（轮辐式网络的核心）
    private static final java.util.Set<String> CORE_HUB_NAMES = new java.util.HashSet<>(java.util.Arrays.asList(
        "北京顺义航空分拨中心", "上海青浦全自动分拨中心", "广州白云综合分拨中心", 
        "武汉东西湖智慧分拨中心", "成都双流航空物流园", "沈阳浑南陆港物流中心", 
        "西安国际港务区分拨中心", "郑州新郑航空货运枢纽"
    ));

    // 内部类：从 JSON 加载的原始数据
    @Data
    public static class HubData {
        private String id;
        private String name;
        private String city;
        private Double lng;
        private Double lat;
        private String type;
        private String desc;
    }

    // 内部类：流转中的路由节点
    public static class RouteNode {
        public String hubName;
        public BigDecimal lng;
        public BigDecimal lat;
        public String actionType;
        public String nodeDesc;
        public String carrierVehicle;

        public RouteNode(String hubName, double lng, double lat, String actionType, String nodeDesc, String carrierVehicle) {
            this.hubName = hubName;
            this.lng = BigDecimal.valueOf(lng);
            this.lat = BigDecimal.valueOf(lat);
            this.actionType = actionType;
            this.nodeDesc = nodeDesc;
            this.carrierVehicle = carrierVehicle;
        }
    }

    /**
     * 获取全网 36 个核心枢纽字典列表
     */
    public List<HubData> getAllHubs() {
        try {
            List<com.logistics.entity.Station> stations = stationMapper.selectList(null);
            return stations.stream().map(s -> {
                HubData h = new HubData();
                h.setId(String.valueOf(s.getId()));
                h.setName(s.getStationName());
                h.setCity(s.getCity());
                h.setLng(s.getLongitude().doubleValue());
                h.setLat(s.getLatitude().doubleValue());
                h.setDesc(s.getAddress());
                return h;
            }).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("从数据库加载路由枢纽失败", e);
            return new ArrayList<>();
        }
    }

    /**
     * 【工业级轮辐式路由算法】
     * 模拟顺丰/京东的 Hub-and-Spoke 模型：
     * 1. 揽收地分拨 (Spoke) -> 2. 区域核心枢纽 (Hub) -> 3. 目的地核心枢纽 (Hub) -> 4. 目的地城市分拨 (Spoke)
     */
    public List<RouteNode> generateRoute(LogisticsOrder order) {
        List<RouteNode> route = new ArrayList<>();
        try {
            List<HubData> allHubs = getAllHubs();
            List<HubData> coreHubs = allHubs.stream()
                .filter(h -> CORE_HUB_NAMES.contains(h.getName()))
                .collect(Collectors.toList());

            // 1. 确定起点枢纽 (从发件地址中尝试提取城市名称)
            String senderCity = extractCityFromAddress(order.getSenderAddress());
            HubData startHub = findNearestHub(allHubs, senderCity, "北京");

            // 2. 确定终点枢纽 (收货地最近的 Spoke)
            HubData endHub = findNearestHub(allHubs, order.getReceiverCity(), "上海");

            // 3. 规划路径序列
            List<HubData> pathSequence = new ArrayList<>();
            pathSequence.add(startHub);

            // 如果起点不是核心枢纽，先去最近的一级枢纽
            if (!CORE_HUB_NAMES.contains(startHub.getName())) {
                HubData nearestCoreToStart = findClosestCoreHub(coreHubs, startHub);
                if (nearestCoreToStart != null) pathSequence.add(nearestCoreToStart);
            }

            // 如果终点不是核心枢纽，确保路径中包含终点对应的一级枢纽
            if (!CORE_HUB_NAMES.contains(endHub.getName())) {
                HubData nearestCoreToEnd = findClosestCoreHub(coreHubs, endHub);
                if (nearestCoreToEnd != null && !pathSequence.contains(nearestCoreToEnd)) {
                    pathSequence.add(nearestCoreToEnd);
                }
            }

            pathSequence.add(endHub);

            // 4. 去重并构造 RouteNode (防止起终点本身就是核心枢纽导致重复)
            List<HubData> finalPath = pathSequence.stream().distinct().collect(Collectors.toList());
            
            // 包含起点及全链路节点
            for (int i = 0; i < finalPath.size(); i++) {
                HubData hub = finalPath.get(i);
                String nodeType = CORE_HUB_NAMES.contains(hub.getName()) ? "【一级枢纽中心】" : "【区域分拨中心】";
                
                String actionType = "到达分拨中心";
                String nodeDesc = "快件已到达" + nodeType + "：【" + hub.getCity() + "】" + hub.getName();
                
                // 首个节点特殊化：揽收节点
                if (i == 0) {
                    actionType = "已揽收";
                    nodeDesc = "【揽收】货物已由快递员揽收，准备发出，当前节点：【" + hub.getCity() + "】" + hub.getName();
                }
                
                route.add(new RouteNode(hub.getName(), hub.getLng(), hub.getLat(), 
                    actionType, nodeDesc, 
                    generatePlate(hub.getCity())));
            }

            // 5. 最终派送（流转终点：等待消费者确认签收）
            route.add(new RouteNode("末端网点", endHub.getLng() + 0.005, endHub.getLat() - 0.005, 
                "正在派送", "【" + order.getReceiverCity() + "】快递员正在为您派送，请保持电话畅通", 
                generatePlate(endHub.getCity())));

        } catch (Exception e) {
            log.error("轮辐式路由计算失败，执行兜底路径", e);
            route.add(new RouteNode("全网调度中心", 116.40, 39.90, "到达分拨中心", "快件正在全网调度中心中转", "京A88888"));
        }
        return route;
    }

    private HubData findNearestHub(List<HubData> allHubs, String cityName, String defaultCity) {
        if (cityName == null || cityName.isEmpty()) {
            return allHubs.stream().filter(h -> defaultCity.equals(h.getCity())).findFirst().orElse(allHubs.get(0));
        }
        // 增强匹配：处理 "大连" 和 "大连市" 的匹配
        String pureCity = cityName.replace("市", "");
        return allHubs.stream()
            .filter(h -> pureCity.contains(h.getCity()) || h.getCity().contains(pureCity))
            .findFirst()
            .orElse(allHubs.stream().filter(h -> defaultCity.equals(h.getCity())).findFirst().orElse(allHubs.get(0)));
    }

    private HubData findClosestCoreHub(List<HubData> coreHubs, HubData target) {
        return coreHubs.stream()
            .sorted((h1, h2) -> {
                double d1 = Math.pow(h1.getLng() - target.getLng(), 2) + Math.pow(h1.getLat() - target.getLat(), 2);
                double d2 = Math.pow(h2.getLng() - target.getLng(), 2) + Math.pow(h2.getLat() - target.getLat(), 2);
                return Double.compare(d1, d2);
            })
            .findFirst()
            .orElse(null);
    }

    /**
     * 从详细地址字符串中模糊提取城市名称（用于路由匹配）
     */
    private String extractCityFromAddress(String address) {
        if (address == null || address.isEmpty()) return null;
        
        // 获取所有已知枢纽城市，尝试在地址中匹配
        List<HubData> allHubs = getAllHubs();
        for (HubData hub : allHubs) {
            String pureCity = hub.getCity().replace("市", "");
            if (address.contains(pureCity)) {
                return hub.getCity();
            }
        }
        
        // 兜底策略：取前 6 个字符
        return address.length() > 6 ? address.substring(0, 6) : address;
    }

    /**
     * 计算一个点到起点和终点的距离总和（距离和越小，越靠近两点直线）
     */
    private double calculateTotalDist(HubData target, HubData start, HubData end) {
        double d1 = Math.sqrt(Math.pow(target.getLng() - start.getLng(), 2) + Math.pow(target.getLat() - start.getLat(), 2));
        double d2 = Math.sqrt(Math.pow(target.getLng() - end.getLng(), 2) + Math.pow(target.getLat() - end.getLat(), 2));
        return d1 + d2;
    }

    private String generatePlate(String city) {
        String[] provinces = {"京", "津", "沪", "渝", "冀", "豫", "云", "辽", "黑", "湘", "皖", "鲁", "新", "苏", "浙", "赣", "鄂", "桂", "甘", "晋", "蒙", "陕", "吉", "闽", "贵", "粤", "川", "青", "藏", "琼", "宁"};
        String prov = provinces[(int)(Math.random() * provinces.length)];
        return prov + (char)('A' + (int)(Math.random()*26)) + (int)(Math.random()*90000+10000);
    }

    /**
     * 核心：异步自动流转引擎
     */
    @Async
    public void startAutoTransit(String orderNo) {
        log.info("【全网智能路由调度】引擎已启动，接管运单：{}", orderNo);
        try {
            LogisticsOrder order = orderService.getByOrderNo(orderNo);
            if (order == null) {
                log.error("自动流转失败：找不到运单 {}", orderNo);
                return;
            }

            // 防重复逻辑：如果已经签收或正在派送中，不再触发自动流转
            if (order.getStatus() != null && order.getStatus() >= 3) {
                log.warn("运单 {} 当前状态为 {}，无需再次执行自动流转", orderNo, order.getStatus());
                return;
            }

            // 调用智能路由算法，根据订单的起始终止地进行路径推演
            List<RouteNode> route = generateRoute(order);
            
            for (int i = 0; i < route.size(); i++) {
                Thread.sleep(5000); // 模拟运输时间
                
                RouteNode node = route.get(i);
                log.info("【自动流转】包裹 {} 到达节点：{}", orderNo, node.hubName);

                TraceLogRequest req = new TraceLogRequest();
                req.setOrderNo(orderNo);
                req.setActionType(node.actionType);
                req.setNodeDesc(node.nodeDesc);
                req.setCarrierVehicle(node.carrierVehicle);
                req.setLng(node.lng);
                req.setLat(node.lat);

                // 创建虚拟的系统自动化调度操作员
                Courier systemCourier = new Courier();
                systemCourier.setId(1L);
                systemCourier.setRealName("全网智能调度中心");
                systemCourier.setPhone("10000");
                systemCourier.setStationId(0L);

                traceService.addTraceAndNavigate(req, systemCourier);
            }
            
            log.info("【全网智能路由调度】运单 {} 已完成全链路模拟流转", orderNo);

        } catch (InterruptedException e) {
            log.error("自动流转引擎被中断", e);
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            log.error("自动流转执行异常", e);
        }
    }
}
