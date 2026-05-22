package com.barca.service;

import com.barca.utils.Result;

import java.util.Map;

public interface LikeService {

    Result<Map<String, Object>> toggleLike(Integer postId, Integer userId);

    Result<Map<String, Object>> count(Integer postId, Integer userId);
}
