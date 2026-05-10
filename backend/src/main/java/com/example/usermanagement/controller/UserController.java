package com.example.usermanagement.controller;

import com.example.usermanagement.annotation.AuditLog;
import com.example.usermanagement.dto.*;
import com.example.usermanagement.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器 - RESTful API
 * 
 * Spring MVC请求流转过程：
 * 1. 客户端发送HTTP请求
 * 2. DispatcherServlet（前端控制器）接收请求
 * 3. HandlerMapping根据URL找到对应的Controller方法
 * 4. HandlerAdapter调用Controller方法
 * 5. Controller处理业务逻辑，返回数据
 * 6. HttpMessageConverter将返回值转换为JSON
 * 7. 响应返回给客户端
 * 
 * 核心注解说明：
 * @RestController = @Controller + @ResponseBody，返回JSON数据
 * @RequestMapping - 类级别的URL映射
 * @GetMapping/@PostMapping - 方法级别的HTTP方法映射
 * @RequestBody - 将请求体JSON转换为Java对象
 * @PathVariable - 获取URL路径参数
 * @Valid - 触发参数校验
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 用户注册
     * POST /api/users/register
     */
    @PostMapping("/register")
    @AuditLog("用户注册")
    public ApiResponse<UserVO> register(@Valid @RequestBody RegisterRequest request) {
        try {
            UserVO user = userService.register(request);
            return ApiResponse.success("注册成功", user);
        } catch (RuntimeException e) {
            return ApiResponse.error(400, e.getMessage());
        }
    }

    /**
     * 用户登录
     * POST /api/users/login
     */
    @PostMapping("/login")
    @AuditLog("用户登录")
    public ApiResponse<UserVO> login(@Valid @RequestBody LoginRequest request) {
        try {
            UserVO user = userService.login(request);
            return ApiResponse.success("登录成功", user);
        } catch (RuntimeException e) {
            return ApiResponse.error(401, e.getMessage());
        }
    }

    /**
     * 获取用户信息
     * GET /api/users/{id}
     */
    @GetMapping("/{id}")
    public ApiResponse<UserVO> getUserById(@PathVariable Long id) {
        try {
            UserVO user = userService.getUserById(id);
            return ApiResponse.success(user);
        } catch (RuntimeException e) {
            return ApiResponse.error(404, e.getMessage());
        }
    }

    /**
     * 根据用户名获取用户信息
     * GET /api/users/username/{username}
     */
    @GetMapping("/username/{username}")
    public ApiResponse<UserVO> getUserByUsername(@PathVariable String username) {
        try {
            UserVO user = userService.getUserByUsername(username);
            return ApiResponse.success(user);
        } catch (RuntimeException e) {
            return ApiResponse.error(404, e.getMessage());
        }
    }

    /**
     * 健康检查接口
     * GET /api/users/health
     */
    @GetMapping("/health")
    public ApiResponse<String> health() {
        return ApiResponse.success("服务运行正常", "OK");
    }

    @PutMapping("/{id}")
    @AuditLog("修改个人信息")
    public ApiResponse<UserVO> updateUser(@PathVariable Long id,
                                          @Valid @RequestBody UpdateUserRequest request) {
        try {
            UserVO user = userService.updateUser(id, request);
            return ApiResponse.success("修改成功", user);
        } catch (RuntimeException e) {
            return ApiResponse.error(400, e.getMessage());
        }
    }
}
