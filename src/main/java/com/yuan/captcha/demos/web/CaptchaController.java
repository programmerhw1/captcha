package com.yuan.captcha.demos.web;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.core.lang.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/captcha")
public class CaptchaController {

    private static final Map<String, String> captchaCache = new ConcurrentHashMap<>();

    @GetMapping("/generate")
    public void generateCaptcha(HttpServletResponse response, HttpSession session) throws IOException {
        LineCaptcha lineCaptcha = CaptchaUtil.createLineCaptcha(120, 40, 4, 20);

        String captchaKey = UUID.randomUUID().toString(true);
        String code = lineCaptcha.getCode();

        captchaCache.put(captchaKey, code);
        session.setAttribute("captchaKey", captchaKey);

        response.setContentType("image/png");
        response.setHeader("captcha-key", captchaKey);
        lineCaptcha.write(response.getOutputStream());
    }

    @GetMapping("/verify")
    public Map<String, Object> verifyCaptcha(
            @RequestParam String code,
            HttpSession session) {
        Map<String, Object> result = new HashMap<>();

        String captchaKey = (String) session.getAttribute("captchaKey");
        if (captchaKey == null) {
            result.put("success", false);
            result.put("message", "验证码已过期，请重新获取");
            return result;
        }

        String cachedCode = captchaCache.get(captchaKey);
        if (cachedCode == null) {
            result.put("success", false);
            result.put("message", "验证码已过期，请重新获取");
            return result;
        }

        if (cachedCode.equalsIgnoreCase(code)) {
            result.put("success", true);
            result.put("message", "验证码正确");
            captchaCache.remove(captchaKey);
            session.removeAttribute("captchaKey");
        } else {
            result.put("success", false);
            result.put("message", "验证码错误");
        }

        return result;
    }
}
