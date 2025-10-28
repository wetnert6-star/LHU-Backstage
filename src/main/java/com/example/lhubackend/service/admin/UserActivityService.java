package com.example.lhubackend.service.admin;

import com.example.lhubackend.dto.admin.UserActivityResponse;

public interface UserActivityService {
    UserActivityResponse getUserActivity(Long userId, int limitPerSection);
}
