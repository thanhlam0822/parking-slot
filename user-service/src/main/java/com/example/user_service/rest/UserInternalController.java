package com.example.user_service.rest;

import com.example.user_service.dto.response.user.UserDto;
import com.example.user_service.entity.UserEntity;
import com.example.user_service.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/users")
public class UserInternalController {
    @Autowired
    private UserService userService;

    @GetMapping("/id-map")
    public Long getInternalUserId(@RequestParam("authId") Long authId) {
        return userService.findByAuthId(authId).getId();
    }
}
