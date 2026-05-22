package com.barca.mapper;

import com.barca.entity.User;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface UserMapper {

    int insert(User user);

    int update(User user);

    int deleteById(Integer id);

    User selectById(Integer id);

    User selectByUsername(String username);

    List<User> selectList();

    int updateStatus(Integer id, Integer status);

    Long countAll();
}
