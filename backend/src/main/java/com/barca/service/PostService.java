package com.barca.service;

import com.barca.dto.PageResult;
import com.barca.dto.PostDTO;
import com.barca.dto.PostInfoDTO;
import com.barca.utils.Result;

import java.util.List;

public interface PostService {

    Result<PageResult<PostInfoDTO>> list(Integer pageNum, Integer pageSize, Integer categoryId);

    Result<PostInfoDTO> getDetail(Integer id);

    Result<PostInfoDTO> create(PostDTO postDTO);

    Result<PostInfoDTO> update(Integer id, PostDTO postDTO);

    Result<Void> delete(Integer id, Integer userId, String role);

    Result<List<PostInfoDTO>> listByUserId(Integer userId);

    Result<List<PostInfoDTO>> listHot(Integer limit);
}
