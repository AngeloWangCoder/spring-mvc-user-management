package com.example.mapper;

import com.example.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 这一步的原理是：UserMapper 只是接口，没有实现类。
 * 真正的实现类会由 MyBatis 在运行时生成代理对象，然后交给 Spring 容器管理。
 * 这就对应我们刚才在 applicationContext.xml 里写的：
 * <bean class="org.mybatis.spring.mapper.MapperScannerConfigurer">
 *     <property name="basePackage" value="com.example.mapper"/>
 * </bean>
 */
public interface UserMapper {

    /**
     * 插入用户
     *
     * @param user
     * @return
     */
    int insert(User user);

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
    User selectByUsername(@Param("username") String username);

    /**
     * 分页查询用户
     *
     * @param keyword
     * @param pageNum
     * @param pageSize
     * @return
     */
    List<User> selectPage(@Param("keyword") String keyword,
                          @Param("offset") int offset,
                          @Param("pageSize") int pageSize);

    /**
     * 查询用户数量
     *
     * @param keyword
     * @return
     */
    int count(@Param("keyword") String keyword);

    /**
     * 更新用户
     *
     * @param user
     * @return
     */
    int update(User user);

    /**
     * 更新用户状态
     *
     * @param id
     * @param status
     * @return
     */
    int updateStatus(@Param("id") Long id,
                     @Param("status") String status);

    /**
     * 删除用户
     *
     * @param id
     * @return
     */
    int deleteById(@Param("id") Long id);

}
