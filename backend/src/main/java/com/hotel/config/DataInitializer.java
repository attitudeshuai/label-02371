package com.hotel.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hotel.entity.User;
import com.hotel.mapper.UserMapper;
import com.hotel.util.PasswordUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 数据初始化器
 * 仅在开发环境下自动修复测试账号密码
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    
    @Value("${spring.profiles.active:dev}")
    private String activeProfile;

    @Override
    public void run(String... args) {
        // 仅在开发环境下执行密码修复
        if (!"prod".equals(activeProfile)) {
            fixTestUserPasswords();
        }
        log.info("应用启动完成，当前环境: {}", activeProfile);
    }
    
    /**
     * 修复测试用户密码（仅开发环境）
     * 确保测试账号可以使用 123456 登录
     */
    private void fixTestUserPasswords() {
        try {
            User admin = userMapper.selectOne(new LambdaQueryWrapper<User>()
                    .eq(User::getUsername, "admin"));
            
            if (admin != null) {
                // 检查密码是否正确
                if (!PasswordUtil.matches("123456", admin.getPassword())) {
                    String encodedPassword = PasswordUtil.encode("123456");
                    User updateUser = new User();
                    updateUser.setPassword(encodedPassword);
                    userMapper.update(updateUser, new LambdaQueryWrapper<User>().isNotNull(User::getId));
                    log.info("已修复测试用户密码");
                }
            }
        } catch (Exception e) {
            log.warn("密码修复失败: {}", e.getMessage());
        }
    }
}
