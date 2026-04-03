package com.yxj.backend.controller.auth;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import com.yxj.backend.common.Result;
import com.yxj.backend.dto.LoginDTO;
import com.yxj.backend.dto.RegisterDTO;
import com.yxj.backend.entity.User;
import com.yxj.backend.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    // 获取图形验证码接口
    @GetMapping("/captcha")
    public void getCaptcha(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // 定义图形验证码的长、宽、验证码字符数、干扰线宽度
        LineCaptcha lineCaptcha = CaptchaUtil.createLineCaptcha(116, 36, 4, 10);

        // 将验证码存入Session
        request.getSession().setAttribute("CAPTCHA", lineCaptcha.getCode());

        // 关闭浏览器缓存
        response.setHeader("Pragma", "No-cache");
        response.setHeader("Cache-Control", "no-cache");
        response.setDateHeader("Expires", 0);
        response.setContentType("image/jpeg");

        // 输出验证码图片流到前端
        lineCaptcha.write(response.getOutputStream());
    }

    @PostMapping("/login")
    public Result<User> login(@RequestBody LoginDTO loginDTO, HttpServletRequest request) {
        // 1. 校验验证码
        String sessionCaptcha = (String) request.getSession().getAttribute("CAPTCHA");
        if (sessionCaptcha == null) {
            return Result.error("验证码已过期，请刷新");
        }
        if (!sessionCaptcha.equalsIgnoreCase(loginDTO.getCaptcha())) {
            return Result.error("验证码错误");
        }

        // 2. 验证码正确，走原本的登录逻辑
        try {
            User user = userService.login(loginDTO);
            // 登录成功后清除验证码
            request.getSession().removeAttribute("CAPTCHA");
            return Result.success(user);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/register")
    public Result<String> register(@RequestBody RegisterDTO registerDTO) {
        try {
            userService.register(registerDTO);
            return Result.success("注册成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}