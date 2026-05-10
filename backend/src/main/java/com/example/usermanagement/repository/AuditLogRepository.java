package com.example.usermanagement.repository;

import com.example.usermanagement.entity.AuditLogRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLogRecord, Long> {

    @Query("SELECT a FROM AuditLogRecord a WHERE " +
           "(:startTime IS NULL OR a.operationTime >= :startTime) AND " +
           "(:endTime IS NULL OR a.operationTime <= :endTime) AND " +
           "(:operationType IS NULL OR a.operationType = :operationType) AND " +
           "(:username IS NULL OR a.operatorUsername LIKE CONCAT('%', :username, '%')) " +
           "ORDER BY a.operationTime DESC")
    Page<AuditLogRecord> findByConditions(@Param("startTime") LocalDateTime startTime,
                                    @Param("endTime") LocalDateTime endTime,
                                    @Param("operationType") String operationType,
                                    @Param("username") String username,
                                    Pageable pageable);
}
