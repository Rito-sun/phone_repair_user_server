package com.phonerepair.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.phonerepair.dto.RepairRequestDTO;
import com.phonerepair.dto.RepairRequestUpdateDTO;
import com.phonerepair.mapper.*;
import com.phonerepair.pojo.*;
import com.phonerepair.service.RepairService;
import com.phonerepair.vo.Result;
import com.phonerepair.vo.RepairRequestVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class RepairServiceImpl implements RepairService {

    @Autowired
    private RepairRequestMapper repairRequestMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PhoneModelMapper phoneModelMapper;

    @Autowired
    private PhoneBrandMapper phoneBrandMapper;

    @Autowired
    private FaultTypeMapper faultTypeMapper;

    @Autowired
    private RepairRequestLogMapper repairRequestLogMapper;

    // 生成订单号
    private String generateRequestNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String random = String.format("%03d", new Random().nextInt(1000));
        return "REP" + date + random;
    }


    /**
     * 增
     * @param userId
     * @param repairRequestDTO
     * @return
     */
    @Override
    @Transactional
    public Result createRepairRequest(Long userId, RepairRequestDTO repairRequestDTO) {
        try {
            // 验证用户是否存在
            User user = userMapper.selectById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }

            // 验证手机型号是否存在
            PhoneModel phoneModel = phoneModelMapper.selectById(repairRequestDTO.getModelId());
            if (phoneModel == null) {
                return Result.error("手机型号不存在");
            }

            // 创建维修订单
            RepairRequest repairRequest = new RepairRequest();
            BeanUtils.copyProperties(repairRequestDTO, repairRequest);

            repairRequest.setRequestNo(generateRequestNo());
            repairRequest.setUserId(Math.toIntExact(userId));
            repairRequest.setModelId(repairRequestDTO.getModelId());

            // 处理故障类型ID（逗号分隔）
            String faultIds = repairRequestDTO.getFaultIds().stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(","));
            repairRequest.setFaultIds(faultIds);

            repairRequest.setRequestStatus("pending");
            repairRequest.setCreatedAt(LocalDateTime.now());
            repairRequest.setUpdatedAt(LocalDateTime.now());

            int result = repairRequestMapper.insert(repairRequest);

            if (result > 0) {
                // 创建订单日志
                RepairRequestLog log = new RepairRequestLog();
                log.setRequestId(repairRequest.getRequestId());
                log.setOldStatus(null);
                log.setNewStatus("pending");
                log.setOperatorType("system");
                log.setNotes("订单创建成功");
                log.setCreatedAt(LocalDateTime.now());
                repairRequestLogMapper.insert(log);

                return Result.success("维修订单创建成功", repairRequest.getRequestNo());
            } else {
                return Result.error("创建维修订单失败");
            }
        } catch (Exception e) {
            log.error("创建维修订单失败: userId={}", userId, e);
            return Result.error("创建维修订单失败");
        }
    }

    /**
     * 查
     * @param userId
     * @param status
     * @param startDate
     * @param endDate
     * @param page
     * @param pageSize
     * @return
     */
    @Override
    public Result getUserRepairRequests(Long userId, String status, String startDate, String endDate, Integer page, Integer pageSize) {
        try {
            LambdaQueryWrapper<RepairRequest> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(RepairRequest::getUserId, userId)
                    .orderByDesc(RepairRequest::getCreatedAt);

            // 状态过滤
            if (status != null && !status.isEmpty() && !"all".equals(status)) {
                queryWrapper.eq(RepairRequest::getRequestStatus, status);
            }

            // 日期过滤
            if (startDate != null && !startDate.isEmpty()) {
                LocalDateTime start = LocalDateTime.parse(startDate + " 00:00:00",
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                queryWrapper.ge(RepairRequest::getCreatedAt, start);
            }
            if (endDate != null && !endDate.isEmpty()) {
                LocalDateTime end = LocalDateTime.parse(endDate + " 23:59:59",
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                queryWrapper.le(RepairRequest::getCreatedAt, end);
            }

            // 分页查询 - 这里需要正确统计总数
            Page<RepairRequest> pageResult = new Page<>(page, pageSize);

            // 先查询总数
            int totalCount = Math.toIntExact(repairRequestMapper.selectCount(queryWrapper));

            // 再查询当前页数据
            if (totalCount > 0) {
                repairRequestMapper.selectPage(pageResult, queryWrapper);
            }

            List<RepairRequestVO> voList = new ArrayList<>();
            if (pageResult.getRecords() != null && !pageResult.getRecords().isEmpty()) {
                voList = convertToVOList(pageResult.getRecords());
            }

            Map<String, Object> data = new HashMap<>();
            data.put("list", voList);
            data.put("total", totalCount);  // 使用正确的总数
            data.put("page", page);
            data.put("pageSize", pageSize);

            // 返回成功，即使列表为空
            return Result.success(data);

        } catch (Exception e) {
            log.error("获取用户维修订单失败: userId={}", userId, e);
            return Result.error("获取用户维修订单失败");
        }
    }


    /**
     * 查详情
     * @param userId
     * @param requestId
     * @return
     */
    @Override
    public Result getRepairRequestDetail(Long userId, String requestId) {
        try {
            LambdaQueryWrapper<RepairRequest> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(RepairRequest::getUserId, userId)
                    .and(wrapper -> wrapper
                            .eq(RepairRequest::getRequestNo, requestId)
                            .or()
                            .eq(RepairRequest::getRequestId, requestId)
                    );

            RepairRequest repairRequest = repairRequestMapper.selectOne(queryWrapper);
            if (repairRequest == null) {
                return Result.error("订单不存在或无权访问");
            }

            RepairRequestVO vo = convertToVO(repairRequest);
            return Result.success(vo);
        } catch (Exception e) {
            log.error("获取订单详情失败: userId={}, requestId={}", userId, requestId, e);
            return Result.error("获取订单详情失败");
        }
    }

    /**
     * 取消订单（改）
     * @param userId
     * @param requestId
     * @return
     */
    @Override
    @Transactional
    public Result cancelRepairRequest(Long userId, String requestId) {
        try {
            LambdaQueryWrapper<RepairRequest> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(RepairRequest::getUserId, userId)
                    .eq(RepairRequest::getRequestStatus, "pending")
                    .and(wrapper -> wrapper
                            .eq(RepairRequest::getRequestNo, requestId)
                            .or()
                            .eq(RepairRequest::getRequestId, requestId)
                    );

            RepairRequest repairRequest = repairRequestMapper.selectOne(queryWrapper);
            if (repairRequest == null) {
                return Result.error("订单不存在、无权访问或已不能取消");
            }

            String oldStatus = repairRequest.getRequestStatus();
            repairRequest.setRequestStatus("cancelled");
            repairRequest.setUpdatedAt(LocalDateTime.now());

            int result = repairRequestMapper.updateById(repairRequest);

            if (result > 0) {
                // 创建订单日志
                RepairRequestLog log = new RepairRequestLog();
                log.setRequestId(repairRequest.getRequestId());
                log.setOldStatus(oldStatus);
                log.setNewStatus("cancelled");
                log.setOperatorType("user");
                log.setNotes("用户取消订单");
                log.setCreatedAt(LocalDateTime.now());
                repairRequestLogMapper.insert(log);

                return Result.success("订单取消成功");
            } else {
                return Result.error("取消订单失败");
            }
        } catch (Exception e) {
            log.error("取消订单失败: userId={}, requestId={}", userId, requestId, e);
            return Result.error("取消订单失败");
        }
    }


    /**
     * 查（订单日志）
     * @param userId
     * @param requestId
     * @return
     */
    @Override
    public Result getRepairRequestLogs(Long userId, String requestId) {
        try {
            // 验证用户是否有权访问此订单
            LambdaQueryWrapper<RepairRequest> requestQuery = new LambdaQueryWrapper<>();
            requestQuery.eq(RepairRequest::getUserId, userId)
                    .and(wrapper -> wrapper
                            .eq(RepairRequest::getRequestNo, requestId)
                            .or()
                            .eq(RepairRequest::getRequestId, requestId)
                    );

            RepairRequest repairRequest = repairRequestMapper.selectOne(requestQuery);
            if (repairRequest == null) {
                return Result.error("订单不存在或无权访问");
            }

            // 获取订单日志
            LambdaQueryWrapper<RepairRequestLog> logQuery = new LambdaQueryWrapper<>();
            logQuery.eq(RepairRequestLog::getRequestId, repairRequest.getRequestId())
                    .orderByAsc(RepairRequestLog::getCreatedAt);

            List<RepairRequestLog> logs = repairRequestLogMapper.selectList(logQuery);
            return Result.success(logs);
        } catch (Exception e) {
            log.error("获取订单日志失败: userId={}, requestId={}", userId, requestId, e);
            return Result.error("获取订单日志失败");
        }
    }




    /**
     * 改
     * @param userId
     * @param requestId
     * @param updateDTO
     * @return
     */
    @Override
    @Transactional
    public Result updateRepairRequest(Long userId, String requestId, RepairRequestUpdateDTO updateDTO) {
        try {
            // 验证用户是否存在
            User user = userMapper.selectById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }

            // 查询订单
            LambdaQueryWrapper<RepairRequest> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(RepairRequest::getUserId, userId)
                    .and(wrapper -> wrapper
                            .eq(RepairRequest::getRequestNo, requestId)
                            .or()
                            .eq(RepairRequest::getRequestId, requestId)
                    );

            RepairRequest repairRequest = repairRequestMapper.selectOne(queryWrapper);
            if (repairRequest == null) {
                return Result.error("订单不存在或无权访问");
            }

            // 只有待确认状态的订单可以修改
            if (!"pending".equals(repairRequest.getRequestStatus())) {
                return Result.error("只有待确认状态的订单可以修改");
            }

            // 保存旧状态用于日志
            String oldStatus = repairRequest.getRequestStatus();

            // 更新订单信息
            repairRequest.setServiceType(updateDTO.getServiceType());
            repairRequest.setContactPerson(updateDTO.getContactPerson());
            repairRequest.setContactPhone(updateDTO.getContactPhone());
            repairRequest.setProvince(updateDTO.getProvince());
            repairRequest.setCity(updateDTO.getCity());
            repairRequest.setDistrict(updateDTO.getDistrict());
            repairRequest.setAddress(updateDTO.getAddress());
            repairRequest.setFloor(updateDTO.getFloor());
            repairRequest.setNotes(updateDTO.getNotes());

            // 更新故障类型
            String faultIds = updateDTO.getFaultIds().stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(","));
            repairRequest.setFaultIds(faultIds);

            // 更新预约时间（如果有）
            if (updateDTO.getAppointmentTime() != null && !updateDTO.getAppointmentTime().isEmpty()) {
                try {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                    LocalDateTime appointmentTime = LocalDateTime.parse(updateDTO.getAppointmentTime(), formatter);
                    repairRequest.setAppointmentTime(appointmentTime);
                } catch (Exception e) {
                    log.warn("预约时间格式错误: {}", updateDTO.getAppointmentTime());
                }
            }

            repairRequest.setUpdatedAt(LocalDateTime.now());

            int result = repairRequestMapper.updateById(repairRequest);

            if (result > 0) {
                // 创建订单修改日志
                RepairRequestLog log = new RepairRequestLog();
                log.setRequestId(repairRequest.getRequestId());
                log.setOldStatus(oldStatus);
                log.setNewStatus(repairRequest.getRequestStatus());
                log.setOperatorType("user");
                log.setNotes("用户修改订单信息");
                log.setCreatedAt(LocalDateTime.now());
                repairRequestLogMapper.insert(log);

                return Result.success("订单修改成功");
            } else {
                return Result.error("订单修改失败");
            }
        } catch (Exception e) {
            log.error("修改订单失败: userId={}, requestId={}", userId, requestId, e);
            return Result.error("修改订单失败: " + e.getMessage());
        }
    }


    /**
     * 删
     * @param userId
     * @param requestId
     * @return
     */
    @Override
    @Transactional
    public Result deleteRepairRequest(Long userId, String requestId) {
        try {
            // 查询订单
            LambdaQueryWrapper<RepairRequest> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(RepairRequest::getUserId, userId)
                    .and(wrapper -> wrapper
                            .eq(RepairRequest::getRequestNo, requestId)
                            .or()
                            .eq(RepairRequest::getRequestId, requestId)
                    );

            RepairRequest repairRequest = repairRequestMapper.selectOne(queryWrapper);
            if (repairRequest == null) {
                return Result.error("订单不存在或无权访问");
            }

            // 只有特定状态的订单可以删除（例如：已取消或已完成超过30天）
            if (!"cancelled".equals(repairRequest.getRequestStatus())) {
                return Result.error("只有已取消的订单可以删除");
            }

            // 删除订单日志
            LambdaQueryWrapper<RepairRequestLog> logQuery = new LambdaQueryWrapper<>();
            logQuery.eq(RepairRequestLog::getRequestId, repairRequest.getRequestId());
            repairRequestLogMapper.delete(logQuery);

            // 删除订单
            int result = repairRequestMapper.deleteById(repairRequest.getRequestId());

            if (result > 0) {
                return Result.success("订单删除成功");
            } else {
                return Result.error("订单删除失败");
            }
        } catch (Exception e) {
            log.error("删除订单失败: userId={}, requestId={}", userId, requestId, e);
            return Result.error("删除订单失败: " + e.getMessage());
        }
    }





    @Override
    public Result getPhoneBrands() {
        try {
            List<PhoneBrand> brands = phoneBrandMapper.selectList(null);
            return Result.success(brands);
        } catch (Exception e) {
            log.error("获取手机品牌列表失败: ", e);
            return Result.error("获取手机品牌列表失败");
        }
    }

    @Override
    public Result getModelsByBrand(Integer brandId) {
        try {
            LambdaQueryWrapper<PhoneModel> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(PhoneModel::getBrandId, brandId);

            List<PhoneModel> models = phoneModelMapper.selectList(queryWrapper);
            return Result.success(models);
        } catch (Exception e) {
            log.error("获取手机型号失败: brandId={}", brandId, e);
            return Result.error("获取手机型号失败");
        }
    }

    @Override
    public Result getFaultTypes() {
        try {
            List<FaultType> faultTypes = faultTypeMapper.selectList(null);
            return Result.success(faultTypes);
        } catch (Exception e) {
            log.error("获取故障类型列表失败: ", e);
            return Result.error("获取故障类型列表失败");
        }
    }


    // 转换为VO
    private RepairRequestVO convertToVO(RepairRequest repairRequest) {
        RepairRequestVO vo = new RepairRequestVO();
        BeanUtils.copyProperties(repairRequest, vo);

        // 获取手机型号信息
        PhoneModel phoneModel = phoneModelMapper.selectById(repairRequest.getModelId());
        if (phoneModel != null) {
            vo.setPhoneModel(phoneModel);

            // 获取品牌信息
            PhoneBrand phoneBrand = phoneBrandMapper.selectById(phoneModel.getBrandId());
            if (phoneBrand != null) {
            }
        }

        // 获取故障类型信息
        if (repairRequest.getFaultIds() != null) {
            List<FaultType> faults = new ArrayList<>();
            String[] faultIdArray = repairRequest.getFaultIds().split(",");
            for (String faultIdStr : faultIdArray) {
                try {
                    Integer faultId = Integer.parseInt(faultIdStr.trim());
                    FaultType faultType = faultTypeMapper.selectById(faultId);
                    if (faultType != null) {
                        faults.add(faultType);
                    }
                } catch (NumberFormatException e) {
                    log.warn("无效的故障ID: {}", faultIdStr);
                }
            }
            vo.setFaults(faults);
        }

        return vo;
    }

    private List<RepairRequestVO> convertToVOList(List<RepairRequest> repairRequests) {
        return repairRequests.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
}