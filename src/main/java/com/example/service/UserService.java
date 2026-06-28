package com.example.service;

import com.example.entity.User;

import java.util.List;

public interface UserService {

    /**
     * 创建用户
     *
     * @param user
     * @return
     */
    User create(User user);

    /**
     * 根据id查询用户
     *
     * @param id
     * @return
     */
    User selectById(Long id);

    /**
     * 根据用户名查询用户
     *
     * @param username
     * @return
     */
    User selectByUsername(String username);

    /**
     * 分页查询用户
     *
     * @param keyword
     * @param pageNum
     * @param pageSize
     * @return
     */
    List<User> list(String keyword, int pageNum, int pageSize);

    /**
     * 查询用户数量
     *
     * @param keyword
     * @return
     */
    int count(String keyword);

    /**
     * 更新用户
     *
     * @param user
     * @return
     */
    User update(Long id, User user);

    /**
     * 更新用户状态
     *
     * @param id
     * @param status
     */
    int updateStatus(Long id, String status);

    /**
     * 删除用户
     *
     * @param id
     * @return
     */
    int delete(Long id);
}
