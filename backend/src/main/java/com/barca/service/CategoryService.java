package com.barca.service;

import com.barca.entity.Category;
import com.barca.utils.Result;

import java.util.List;

public interface CategoryService {

    Result<List<Category>> listAll();
}
