package com.example.unifiedapi.service;

import com.example.unifiedapi.dto.user.UserActivityDto;
import com.example.unifiedapi.dto.user.UserStatisticsDto;
import com.example.unifiedapi.entity.OperationLog;
import com.example.unifiedapi.repository.OperationLogRepository;
import com.example.unifiedapi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserActionService {

    private final OperationLogRepository operationLogRepository;
    private final UserRepository userRepository;

    @Autowired
    public UserActionService(OperationLogRepository operationLogRepository, UserRepository userRepository) {
        this.operationLogRepository = operationLogRepository;
        this.userRepository = userRepository;
    }

    public List<UserActivityDto> getUserActions(Long userId, int limit) {
        return userRepository.findById(userId)
                .map(user -> {
                    Pageable p = PageRequest.of(0, Math.max(1, limit));
                    Page<OperationLog> page = operationLogRepository.findByUserOrderByCreatedAtDesc(user, p);
                    return page.stream().map(this::toDto).collect(Collectors.toList());
                })
                .orElse(Collections.emptyList());
    }

    public UserStatisticsDto getUserActivitySummary(Long userId) {
        UserStatisticsDto dto = new UserStatisticsDto();

        return userRepository.findById(userId)
                .map(user -> {
                    List<OperationLog> logs = operationLogRepository.findByUserOrderByCreatedAtDesc(user);

                    long total = logs.size();
                    long success = logs.stream().filter(l -> "SUCCESS".equalsIgnoreCase(l.getOperationStatus())).count();
                    long failed = logs.stream().filter(l -> "FAILURE".equalsIgnoreCase(l.getOperationStatus())).count();
                    long filesProcessed = logs.stream().filter(l -> l.getFilename() != null && !l.getFilename().isEmpty()).count();

                    dto.setTotalSessions(total);
                    dto.setCompletedSessions(success);
                    dto.setFailedSessions(failed);
                    dto.setTotalFilesProcessed(filesProcessed);

                    return dto;
                })
                .orElse(dto);
    }

    public List<UserActivityDto> getUserEvents(Long userId, int limit) {
        // For now reuse actions as events placeholder — could be extended to a dedicated events table
        return getUserActions(userId, limit);
    }

    private UserActivityDto toDto(OperationLog l) {
        UserActivityDto dto = new UserActivityDto();
        dto.setOperationType(l.getOperationType());
        dto.setOperationStatus(l.getOperationStatus());
        dto.setFilename(l.getFilename());
        dto.setFileSize(l.getFileSize());
        dto.setDetails(l.getDetails());
        dto.setErrorMessage(l.getErrorMessage());
        dto.setProcessingTimeMs(l.getProcessingTimeMs());
        dto.setCreatedAt(l.getCreatedAt());
        return dto;
    }
}
