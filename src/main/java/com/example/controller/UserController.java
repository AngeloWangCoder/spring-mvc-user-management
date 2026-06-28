package com.example.controller;

import com.example.common.PageResult;
import com.example.common.Result;
import com.example.entity.User;
import com.example.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**

     HTTP 请求
     ↓
     DispatcherServlet
     ↓
     HandlerMapping 找到 UserController 方法
     ↓
     HandlerAdapter 调用方法
     ↓
     @RequestBody 用 Jackson 把 JSON 转成 User
     ↓
     UserService
     ↓
     UserMapper 代理对象
     ↓
     UserMapper.xml SQL
     ↓
     MySQL
     ↓
     Jackson 把 Result<User> 转成 JSON

 */

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api")
public class UserController {

     private final UserService userService;

     public UserController(UserService userService) {
         this.userService = userService;
     }

     /**
      * 创建用户
      *
      * @param user
      * @return
      */
     @PostMapping("/users")
     public Result<User> create(@RequestBody User user) {
          userService.create(user);
          return Result.success(user);
     }

     /**
      * 根据id查询用户
      *
      * @param id
      * @return
      */
      @GetMapping("/users/{id}")
      public Result<User> selectById(@PathVariable Long id) {
           return Result.success(userService.selectById(id));
      }

      /**
       * 根据用户名查询用户
       *
       * @param username
       * @return
       */
      @GetMapping("/users/username/{username}")
      public Result<User> selectByUsername(@PathVariable String username) {
            return Result.success(userService.selectByUsername(username));
      }

      /**
       * 分页查询用户
       *
       * @param keyword
       * @param pageNum
       * @param pageSize
       * @return
       */
      @GetMapping("/list")
     public Result<PageResult<User>> list(@RequestParam(required = false) String keyword,
                                          @RequestParam(defaultValue = "1") int pageNum,
                                          @RequestParam(defaultValue = "100") int pageSize) {
           // 根据pageNum和pageSize查询用户数据
           List<User> list = userService.list(keyword, pageNum, pageSize);
           // 获取总记录数
           int total = userService.count(keyword);
           // 封装成 PageResult
           PageResult<User> pageResult = new PageResult<>(pageNum, pageSize, total, list);
           return Result.success(pageResult);

      }

      /**
       * 更新用户
       *
       * @param user
       * @return
       */
      @PutMapping("/{id}")
      public Result<User> update(@PathVariable Long id, @RequestBody User user) {
           User updated = userService.update(id, user);
           return Result.success(user);
      }

      /**
       * 删除用户
       *
       * @param id
       * @return
       */
      @DeleteMapping("/{id}")
      public Result<Integer> delete(@PathVariable Long id) {
          int deleted = userService.delete(id);
          return Result.success(deleted);
      }
}
