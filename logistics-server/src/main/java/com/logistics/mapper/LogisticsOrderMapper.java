package com.logistics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.logistics.entity.LogisticsOrder;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LogisticsOrderMapper extends BaseMapper<LogisticsOrder> {

    @org.apache.ibatis.annotations.Select("SELECT s.station_name as stationName, " +
            "IFNULL(AVG(o.score_speed), 5.0) as avgSpeed, " +
            "IFNULL(AVG(o.score_service), 5.0) as avgService, " +
            "IFNULL(COUNT(CASE WHEN o.is_exception = 1 THEN 1 END) * 100.0 / NULLIF(COUNT(o.id), 0), 0.0) as exceptionRate, " +
            "0 as complaintCount " +
            "FROM station s " +
            "LEFT JOIN courier c ON s.id = c.station_id " +
            "LEFT JOIN logistics_order o ON c.id = o.courier_id " +
            "GROUP BY s.id, s.station_name " +
            "ORDER BY (IFNULL(AVG(o.score_speed), 5.0) + IFNULL(AVG(o.score_service), 5.0)) DESC, s.id ASC")
    java.util.List<java.util.Map<String, Object>> getStationPerformance();

    @org.apache.ibatis.annotations.Select("SELECT o.order_no as orderNo, o.goods_name as goodsName, o.weight, " +
            "o.update_time as inTime, " +
            "CASE WHEN TIMESTAMPDIFF(HOUR, o.update_time, NOW()) > 24 THEN '严重滞留预警' " +
            "     WHEN TIMESTAMPDIFF(HOUR, o.update_time, NOW()) > 12 THEN '超时预警' " +
            "     ELSE '正常在库' END as status " +
            "FROM logistics_order o " +
            "WHERE o.status IN (1, 2) " + // 揽收后或运输中到达本站的
            "ORDER BY o.update_time ASC")
    java.util.List<java.util.Map<String, Object>> selectStationInventory();

    @org.apache.ibatis.annotations.Select("SELECT DATE(create_time) as day, COUNT(*) as count " +
            "FROM logistics_order " +
            "WHERE courier_id = #{courierId} AND status >= 1 " +
            "GROUP BY DATE(create_time) " +
            "ORDER BY DATE(create_time) DESC LIMIT 7")
    java.util.List<java.util.Map<String, Object>> getCourierPickupTrend(Long courierId);

    @org.apache.ibatis.annotations.Select("SELECT DATE(update_time) as day, COUNT(*) as count " +
            "FROM logistics_order " +
            "WHERE courier_id = #{courierId} AND status = 4 " +
            "GROUP BY DATE(update_time) " +
            "ORDER BY DATE(update_time) DESC LIMIT 7")
    java.util.List<java.util.Map<String, Object>> getCourierDeliveryTrend(Long courierId);

    @org.apache.ibatis.annotations.Select("SELECT SUBSTRING(receiver_address, 1, 2) as province, COUNT(*) as count " +
            "FROM logistics_order " +
            "GROUP BY SUBSTRING(receiver_address, 1, 2)")
    java.util.List<java.util.Map<String, Object>> getGeoDistribution();

    @org.apache.ibatis.annotations.Select("SELECT o.* FROM logistics_order o " +
            "JOIN courier c ON o.courier_id = c.id " +
            "JOIN station s ON c.station_id = s.id " +
            "WHERE s.station_name = #{stationName} AND o.score_speed IS NOT NULL " +
            "ORDER BY o.update_time DESC")
    java.util.List<LogisticsOrder> selectStationReviews(String stationName);
}
