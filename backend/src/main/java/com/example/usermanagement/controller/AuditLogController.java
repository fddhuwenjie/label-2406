package com.example.usermanagement.controller;

import com.example.usermanagement.dto.ApiResponse;
import com.example.usermanagement.dto.AuditLogVO;
import com.example.usermanagement.dto.PageResult;
import com.example.usermanagement.entity.AuditLogRecord;
import com.example.usermanagement.service.AuditLogService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping
    public ApiResponse<PageResult<AuditLogVO>> search(
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) String username,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime start = startTime != null && !startTime.isEmpty()
                ? LocalDateTime.parse(startTime, formatter) : null;
        LocalDateTime end = endTime != null && !endTime.isEmpty()
                ? LocalDateTime.parse(endTime, formatter) : null;

        Page<AuditLogRecord> pageResult = auditLogService.search(start, end, operationType, username, page, size);

        List<AuditLogVO> voList = pageResult.getContent().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        PageResult<AuditLogVO> result = new PageResult<>(
                voList,
                pageResult.getNumber(),
                pageResult.getSize(),
                pageResult.getTotalElements(),
                pageResult.getTotalPages()
        );

        return ApiResponse.success(result);
    }

    private AuditLogVO convertToVO(AuditLogRecord entity) {
        AuditLogVO vo = new AuditLogVO();
        vo.setId(entity.getId());
        vo.setOperationType(entity.getOperationType());
        vo.setOperationTime(entity.getOperationTime());
        vo.setOperatorUsername(entity.getOperatorUsername());
        vo.setIpAddress(entity.getIpAddress());
        vo.setRequestParams(entity.getRequestParams());
        vo.setResult(entity.getResult());
        vo.setErrorMessage(entity.getErrorMessage());
        vo.setMethodName(entity.getMethodName());
        vo.setRequestUrl(entity.getRequestUrl());
        return vo;
    }
}
