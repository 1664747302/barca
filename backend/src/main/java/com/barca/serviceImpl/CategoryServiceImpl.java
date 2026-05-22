package com.barca.serviceImpl;

import com.barca.entity.Category;
import com.barca.mapper.CategoryMapper;
import com.barca.service.CategoryService;
import com.barca.utils.Result;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;

    public CategoryServiceImpl(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    @Override
    public Result<List<Category>> listAll() {
        return Result.success(categoryMapper.selectList());
    }
}
