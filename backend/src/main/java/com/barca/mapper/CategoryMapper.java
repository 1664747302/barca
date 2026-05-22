package com.barca.mapper;

import com.barca.entity.Category;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CategoryMapper {

    int insert(Category category);

    int update(Category category);

    int deleteById(Integer id);

    Category selectById(Integer id);

    List<Category> selectList();
}
