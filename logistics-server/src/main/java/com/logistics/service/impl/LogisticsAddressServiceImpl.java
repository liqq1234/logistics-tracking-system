package com.logistics.service.impl;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.logistics.entity.LogisticsAddress;
import com.logistics.mapper.LogisticsAddressMapper;
import com.logistics.service.LogisticsAddressService;
import org.springframework.stereotype.Service;
@Service
public class LogisticsAddressServiceImpl extends ServiceImpl<LogisticsAddressMapper, LogisticsAddress> implements LogisticsAddressService {}
