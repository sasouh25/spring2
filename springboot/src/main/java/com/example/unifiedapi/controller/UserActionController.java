package com.example.unifiedapi.controller;

import com.example.unifiedapi.dto.user.UserActivityDto;
import com.example.unifiedapi.dto.user.UserStatisticsDto;
import com.example.unifiedapi.service.UserActionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserActionController {

    private final UserActionService userActionService;

    @Autowired
    public UserActionController(UserActionService userActionService) {
        this.userActionService = userActionService;
    }

    @GetMapping("/{userId}/actions")
    public ResponseEntity<Map<String, Object>> getUserActions(@PathVariable Long userId,
                                                              @RequestParam(defaultValue = "50") int limit) {
        List<UserActivityDto> actions = userActionService.getUserActions(userId, limit);
        Map<String, Object> resp = new HashMap<>();
        resp.put("data", actions);
        resp.put("count", actions.size());
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/{userId}/activity-summary")
    public ResponseEntity<Map<String, Object>> getUserSummary(@PathVariable Long userId) {
        UserStatisticsDto summary = userActionService.getUserActivitySummary(userId);
        Map<String, Object> resp = new HashMap<>();
        resp.put("data", summary);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/{userId}/events")
    public ResponseEntity<Map<String, Object>> getUserEvents(@PathVariable Long userId,
                                                             @RequestParam(defaultValue = "50") int limit) {
        List<UserActivityDto> events = userActionService.getUserEvents(userId, limit);
        Map<String, Object> resp = new HashMap<>();
        resp.put("data", events);
        resp.put("count", events.size());
        return ResponseEntity.ok(resp);
    }
}
