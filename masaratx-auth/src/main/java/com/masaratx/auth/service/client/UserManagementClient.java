package com.masaratx.auth.service.client;

import com.masaratx.auth.dto.RegisterRequest;
import com.masaratx.auth.dto.RegisterResponse;
import com.masaratx.auth.dto.UserInfo;
import com.masaratx.common.dto.BaseResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
    name = "masaratx-user-management", 
    url = "${feign.user-management.url:}", 
    path = "/api"
)
public interface UserManagementClient {

    @PostMapping("/companies/register")
    RegisterResponse registerCompany(@RequestBody RegisterRequest request);

    @GetMapping("/users/by-email-user")
    BaseResponse<UserInfo> getUserByEmailOrUser(@RequestParam("emailOrUserName") String emailOrUserName);
}

