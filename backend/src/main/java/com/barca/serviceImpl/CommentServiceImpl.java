package com.barca.serviceImpl;

import com.barca.dto.CommentDTO;
import com.barca.dto.CommentInfoDTO;
import com.barca.entity.Comment;
import com.barca.entity.User;
import com.barca.mapper.CommentMapper;
import com.barca.mapper.UserMapper;
import com.barca.service.CommentService;
import com.barca.utils.Result;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    private static final String ROLE_ADMIN = "admin";
    private static final int STATUS_NORMAL = 1;

    private final CommentMapper commentMapper;
    private final UserMapper userMapper;

    public CommentServiceImpl(CommentMapper commentMapper, UserMapper userMapper) {
        this.commentMapper = commentMapper;
        this.userMapper = userMapper;
    }

    @Override
    public Result<List<CommentInfoDTO>> listByPostId(Integer postId) {
        if (postId == null) {
            return Result.error("postId cannot be empty");
        }
        return Result.success(commentMapper.selectInfoByPostId(postId));
    }

    @Override
    public Result<CommentInfoDTO> create(CommentDTO commentDTO) {
        Result<Void> checkResult = checkCommentData(commentDTO);
        if (checkResult.getCode() != 200) {
            return Result.error(checkResult.getCode(), checkResult.getMessage());
        }

        User user = userMapper.selectById(commentDTO.getUserId());
        if (user == null || user.getStatus() == null || user.getStatus() != STATUS_NORMAL) {
            return Result.error("user does not exist or is disabled");
        }

        Comment comment = new Comment();
        comment.setPostId(commentDTO.getPostId());
        comment.setUserId(commentDTO.getUserId());
        comment.setContent(commentDTO.getContent().trim());
        comment.setStatus(STATUS_NORMAL);
        commentMapper.insert(comment);

        return Result.success(commentMapper.selectInfoById(comment.getId()));
    }

    @Override
    public Result<Void> delete(Integer id, Integer userId, String role) {
        if (id == null) {
            return Result.error("comment id cannot be empty");
        }
        if (userId == null) {
            return Result.error("userId cannot be empty");
        }

        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            return Result.error("comment does not exist");
        }
        if (!canDelete(comment, userId, role)) {
            return Result.error(403, "no permission to delete this comment");
        }

        commentMapper.deleteById(id);
        return Result.success();
    }

    @Override
    public Result<List<CommentInfoDTO>> listByUserId(Integer userId) {
        if (userId == null) {
            return Result.error("userId cannot be empty");
        }
        return Result.success(commentMapper.selectInfoByUserId(userId));
    }

    private Result<Void> checkCommentData(CommentDTO commentDTO) {
        if (commentDTO == null || commentDTO.getUserId() == null) {
            return Result.error("userId cannot be empty");
        }
        if (commentDTO.getPostId() == null) {
            return Result.error("postId cannot be empty");
        }
        if (isBlank(commentDTO.getContent())) {
            return Result.error("comment content cannot be empty");
        }
        return Result.success();
    }

    private boolean canDelete(Comment comment, Integer userId, String role) {
        return ROLE_ADMIN.equals(role) || comment.getUserId().equals(userId);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
