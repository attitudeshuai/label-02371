package com.hotel.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hotel.entity.User;
import com.hotel.mapper.UserMapper;
import com.hotel.util.PasswordUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;

    @Override
    public void run(String... args) {
        // 检查admin用户是否存在，如果存在则更新密码
        User admin = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, "admin"));
        
        String encodedPassword = PasswordUtil.encode("123456");
        log.info("生成的密码哈希: {}", encodedPassword);
        
        if (admin != null) {
            // 更新所有用户的密码为正确的哈希值
            User updateUser = new User();
            updateUser.setPassword(encodedPassword);
            userMapper.update(updateUser, new LambdaQueryWrapper<User>().isNotNull(User::getId));
            log.info("已更新所有用户密码为: 123456");
        }
    }
}
