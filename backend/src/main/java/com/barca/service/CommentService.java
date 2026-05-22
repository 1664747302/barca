package com.barca.service;

import com.barca.dto.CommentDTO;
import com.barca.dto.CommentInfoDTO;
import com.barca.utils.Result;

import java.util.List;

public interface CommentService {

    Result<List<CommentInfoDTO>> listByPostId(Integer postId);

    Result<CommentInfoDTO> create(CommentDTO commentDTO);

    Result<Void> delete(Integer id, Integer userId, String role);

    Result<List<CommentInfoDTO>> listByUserId(Integer userId);
}
