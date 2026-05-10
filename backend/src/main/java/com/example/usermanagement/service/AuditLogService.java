package com.example.usermanagement.service;

import com.example.usermanagement.entity.AuditLogRecord;
import com.example.usermanagement.repository.AuditLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuditLogService {

    private static final Logger log = LoggerFactory.getLogger(AuditLogService.class);

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Async("auditLogExecutor")
    public void saveAsync(AuditLogRecord record) {
        try {
            auditLogRepository.save(record);
        } catch (Exception e) {
            log.error("审计日志异步写入失败，不影响主业务流程", e);
        }
    }

    public Page<AuditLogRecord> search(LocalDateTime startTime, LocalDateTime endTime,
                                  String operationType, String username,
                                  int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "operationTime"));
        return auditLogRepository.findByConditions(startTime, endTime, operationType, username, pageable);
    }
}
