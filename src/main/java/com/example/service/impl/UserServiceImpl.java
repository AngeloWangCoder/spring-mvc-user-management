package com.example.service.impl;

import com.example.entity.User;
import com.example.mapper.UserMapper;
import com.example.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 这个注解能生效，是因为我们在 applicationContext.xml 里配置过：
 * <tx:annotation-driven transaction-manager="transactionManager"/>
 *
 * 也就是说Spring 会给UserServiceImpl创建一个代理对象。调用带事务的方法时，大概是：
 * Controller
 *   ↓
 * Spring 事务代理
 *   ↓ 开启事务
 * UserServiceImpl
 *   ↓
 * UserMapper
 *   ↓
 * MySQL
 *   ↓ 提交/回滚事务
 * 这就是 Spring Boot 里你常用 @Transactional 背后的东西。Boot 只是自动帮你配了事务管理器和事务代理开关。
 *
 **/

/**
 * @author ：xz
 * @date ：Created in 2020/4/27 17:07
 * @description：用户服务实现类
 * @modified By：
 * @version: 1.0
 */
@Service
public class UserServiceImpl implements UserService {

    // 状态
    private static final String STATUS_ACTIVE = "ACTIVE";
    private static final String STATUS_DISABLED = "DISABLED";

    private final UserMapper userMapper;

    public UserServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }
    @Override
    @Transactional
    public User create(User user) {
        // 判断用户是否存在
        User exists = userMapper.selectById(user.getId());
        if (exists != null) {
            throw new IllegalArgumentException("用户已存在");
        }

        if (user.getStatus() == null || user.getStatus().trim().isEmpty()) {
            user.setStatus(STATUS_ACTIVE);
        }

        userMapper.insert(user);
        // 返回user
        return userMapper.selectById(user.getId());
    }

    @Override
    public User selectById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw  new IllegalArgumentException("用户不存在");
        }
        return  user;
    }

    @Override
    public User selectByUsername(String username) {
        User user = userMapper.selectByUsername(username);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        return user;
    }

    @Override
    public List<User> list(String keyword, int pageNum, int pageSize) {
        // 获取pageNum和pageSize
        int safePageNum = Math.max(pageNum, 1);
        // 获取pageSize
        int safePageSize = Math.max(Math.max(pageSize, 1), 100);
        // 通过偏移量获取数据
        int offset = (safePageNum - 1) * safePageSize;
        return userMapper.selectPage(keyword, offset, safePageSize);
    }

    @Override
    public int count(String keyword) {
        return userMapper.count(keyword);
    }

    @Override
    @Transactional
    public User update(Long id, User user) {
        User exists = userMapper.selectById(id);
        if (exists == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        exists.setEmail(user.getEmail());
        exists.setPhone(user.getPhone());
        userMapper.update(exists);
        return user;
    }

    @Override
    @Transactional
    public int updateStatus(Long id, String status) {
        selectById(id);
        if (!STATUS_ACTIVE.equals(status) && !STATUS_DISABLED.equals(status)) {
            throw new IllegalArgumentException("状态必须时 ACTIVE 或者 DISABLED");
        }
        return userMapper.updateStatus(id, status);
    }

    @Override
    @Transactional
    public int delete(Long id) {
        selectById(id);
        return userMapper.deleteById(id);
    }
}
