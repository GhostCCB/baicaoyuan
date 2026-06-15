package com.baicaoyuan.config;

import com.baicaoyuan.entity.ActivityCenter;
import com.baicaoyuan.entity.SystemConfig;
import com.baicaoyuan.entity.User;
import com.baicaoyuan.mapper.ActivityCenterMapper;
import com.baicaoyuan.mapper.SystemConfigMapper;
import com.baicaoyuan.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final ActivityCenterMapper centerMapper;
    private final SystemConfigMapper configMapper;

    @Override
    public void run(String... args) {
        Long centerId = initCenter();
        initFamilyAccount(centerId);
        initAdminAccount();
        initCaregiverAccount(centerId);
        initSecondCaregiverAccount(centerId);
        initCenterAdminAccount(centerId);
        initElderlyAccount(centerId);
        initSystemConfigs();
    }

    private Long initCenter() {
        try {
            ActivityCenter center = centerMapper.selectOne(
                    new LambdaQueryWrapper<ActivityCenter>().eq(ActivityCenter::getName, "百草园示范养老院")
            );
            if (center == null) {
                center = new ActivityCenter();
                center.setName("百草园示范养老院");
                center.setAddress("北京市百草园路 1 号");
                center.setContact("李主任");
                center.setPhone("010-88886666");
                center.setDescription("用于本地开发与管理员流程验证的示范养老机构");
                center.setElderlyCount(3);
                center.setCaregiverCount(2);
                center.setStatus("active");
                centerMapper.insert(center);
            } else if (!"active".equalsIgnoreCase(center.getStatus())
                    || !Integer.valueOf(3).equals(center.getElderlyCount())
                    || !Integer.valueOf(2).equals(center.getCaregiverCount())) {
                center.setStatus("active");
                center.setElderlyCount(3);
                center.setCaregiverCount(2);
                centerMapper.updateById(center);
            }
            return center.getId();
        } catch (Exception e) {
            log.error("示范养老机构初始化失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 初始化家属测试账号
     * 账号: 123
     * 密码: 123
     */
    private void initFamilyAccount(Long centerId) {
        try {
            User existingUser = userMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                    .eq(User::getUsername, "123")
                    .eq(User::getRole, "family")
            );

            if (existingUser == null) {
                User familyUser = new User();
                familyUser.setUsername("123");
                familyUser.setPassword(passwordEncoder.encode("123"));
                familyUser.setRealName("测试家属");
                familyUser.setRole("family");
                familyUser.setCenterId(centerId);
                familyUser.setStatus(1);
                userMapper.insert(familyUser);
                log.info("家属测试账号创建成功: username=123, password=123");
            } else {
                if (existingUser.getCenterId() == null && centerId != null) {
                    existingUser.setCenterId(centerId);
                    userMapper.updateById(existingUser);
                }
                log.info("家属账号已存在: username={}", existingUser.getUsername());
            }
        } catch (Exception e) {
            log.error("家属账号初始化失败: {}", e.getMessage());
        }
    }

    /**
     * 初始化管理员测试账号
     * 账号: admin
     * 密码: admin123
     */
    private void initAdminAccount() {
        try {
            User existingUser = userMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                    .eq(User::getUsername, "admin")
            );

            if (existingUser == null) {
                User adminUser = new User();
                adminUser.setUsername("admin");
                adminUser.setPassword(passwordEncoder.encode("admin123"));
                adminUser.setRealName("系统管理员");
                adminUser.setRole("admin");
                adminUser.setStatus(1);
                userMapper.insert(adminUser);
                log.info("管理员测试账号创建成功: username=admin, password=admin123");
            } else {
                log.info("管理员账号已存在: username={}", existingUser.getUsername());
            }
        } catch (Exception e) {
            log.error("管理员账号初始化失败: {}", e.getMessage());
        }
    }

    /**
     * 初始化护工测试账号
     * 账号: caregiver
     * 密码: caregiver123
     */
    private void initCaregiverAccount(Long centerId) {
        try {
            User existingUser = userMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                    .eq(User::getUsername, "caregiver")
            );

            if (existingUser == null) {
                User caregiverUser = new User();
                caregiverUser.setUsername("caregiver");
                caregiverUser.setPassword(passwordEncoder.encode("caregiver123"));
                caregiverUser.setRealName("护工张三");
                caregiverUser.setRole("caregiver");
                caregiverUser.setCenterId(centerId);
                caregiverUser.setStatus(1);
                userMapper.insert(caregiverUser);
                log.info("护工测试账号创建成功: username=caregiver, password=caregiver123");
            } else {
                if (existingUser.getCenterId() == null && centerId != null) {
                    existingUser.setCenterId(centerId);
                    userMapper.updateById(existingUser);
                }
                log.info("护工账号已存在: username={}", existingUser.getUsername());
            }
        } catch (Exception e) {
            log.error("护工账号初始化失败: {}", e.getMessage());
        }
    }

    /**
     * 初始化第二名护工测试账号
     * 账号: caregiver2
     * 密码: caregiver123
     */
    private void initSecondCaregiverAccount(Long centerId) {
        try {
            User existingUser = userMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                    .eq(User::getUsername, "caregiver2")
            );

            if (existingUser == null) {
                User caregiverUser = new User();
                caregiverUser.setUsername("caregiver2");
                caregiverUser.setPassword(passwordEncoder.encode("caregiver123"));
                caregiverUser.setRealName("护工赵六");
                caregiverUser.setRole("caregiver");
                caregiverUser.setCenterId(centerId);
                caregiverUser.setStatus(1);
                userMapper.insert(caregiverUser);
                log.info("第二名护工测试账号创建成功: username=caregiver2, password=caregiver123");
            } else {
                if (existingUser.getCenterId() == null && centerId != null) {
                    existingUser.setCenterId(centerId);
                    userMapper.updateById(existingUser);
                }
                log.info("第二名护工账号已存在: username={}", existingUser.getUsername());
            }
        } catch (Exception e) {
            log.error("第二名护工账号初始化失败: {}", e.getMessage());
        }
    }

    /**
     * 初始化中心管理员测试账号
     * 账号: center
     * 密码: center123
     */
    private void initCenterAdminAccount(Long centerId) {
        try {
            User existingUser = userMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                    .eq(User::getUsername, "center")
            );

            if (existingUser == null) {
                User centerUser = new User();
                centerUser.setUsername("center");
                centerUser.setPassword(passwordEncoder.encode("center123"));
                centerUser.setRealName("中心管理员李四");
                centerUser.setRole("center_admin");
                centerUser.setCenterId(centerId);
                centerUser.setStatus(1);
                userMapper.insert(centerUser);
                log.info("中心管理员测试账号创建成功: username=center, password=center123");
            } else {
                if (existingUser.getCenterId() == null && centerId != null) {
                    existingUser.setCenterId(centerId);
                    userMapper.updateById(existingUser);
                }
                log.info("中心管理员账号已存在: username={}", existingUser.getUsername());
            }
        } catch (Exception e) {
            log.error("中心管理员账号初始化失败: {}", e.getMessage());
        }
    }

    /**
     * 初始化老人测试账号
     * 账号: elderly
     * 密码: elderly123
     */
    private void initElderlyAccount(Long centerId) {
        try {
            User existingUser = userMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                    .eq(User::getUsername, "elderly")
            );

            if (existingUser == null) {
                User elderlyUser = new User();
                elderlyUser.setUsername("elderly");
                elderlyUser.setPassword(passwordEncoder.encode("elderly123"));
                elderlyUser.setRealName("王奶奶");
                elderlyUser.setRole("elderly");
                elderlyUser.setCenterId(centerId);
                elderlyUser.setStatus(1);
                userMapper.insert(elderlyUser);
                log.info("老人测试账号创建成功: username=elderly, password=elderly123");
            } else {
                if (existingUser.getCenterId() == null && centerId != null) {
                    existingUser.setCenterId(centerId);
                    userMapper.updateById(existingUser);
                }
                log.info("老人账号已存在: username={}", existingUser.getUsername());
            }
        } catch (Exception e) {
            log.error("老人账号初始化失败: {}", e.getMessage());
        }
    }

    private void initSystemConfigs() {
        createConfig("platform.display_name", "平台名称", "百草园智慧养老", "string", "后台顶部展示的平台名称");
        createConfig("alerts.default_threshold", "默认预警阈值", "warning", "string", "新预警的默认关注级别");
        createConfig("dashboard.refresh_seconds", "工作台刷新间隔", "60", "number", "管理员工作台自动刷新秒数");
    }

    private void createConfig(String key, String name, String value, String type, String description) {
        try {
            if (configMapper.selectCount(
                    new LambdaQueryWrapper<SystemConfig>().eq(SystemConfig::getConfigKey, key)
            ) > 0) {
                return;
            }
            SystemConfig config = new SystemConfig();
            config.setConfigKey(key);
            config.setDisplayName(name);
            config.setConfigValue(value);
            config.setValueType(type);
            config.setDescription(description);
            config.setEditable(1);
            configMapper.insert(config);
        } catch (Exception e) {
            log.error("系统配置初始化失败 [{}]: {}", key, e.getMessage());
        }
    }
}
