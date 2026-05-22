package com.barca.service;

import com.barca.dto.CommentDTO;
import com.barca.dto.CommentInfoDTO;
import com.barca.entity.Comment;
import com.barca.entity.User;
import com.barca.mapper.CommentMapper;
import com.barca.mapper.UserMapper;
import com.barca.serviceImpl.CommentServiceImpl;
import com.barca.utils.Result;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CommentServiceImplTest {

    @Test
    void listByPostIdAllowsGuestAndReturnsNickname() {
        CommentMapper commentMapper = mock(CommentMapper.class);
        UserMapper userMapper = mock(UserMapper.class);
        CommentInfoDTO comment = new CommentInfoDTO();
        comment.setId(1);
        comment.setUserId(2);
        comment.setUserNickname("cules");
        comment.setContent("good match");
        when(commentMapper.selectInfoByPostId(10)).thenReturn(List.of(comment));
        CommentService commentService = new CommentServiceImpl(commentMapper, userMapper);

        Result<List<CommentInfoDTO>> result = commentService.listByPostId(10);

        assertEquals(200, result.getCode());
        assertEquals("cules", result.getData().get(0).getUserNickname());
    }

    @Test
    void createRejectsMissingLoginUser() {
        CommentMapper commentMapper = mock(CommentMapper.class);
        UserMapper userMapper = mock(UserMapper.class);
        CommentService commentService = new CommentServiceImpl(commentMapper, userMapper);
        CommentDTO commentDTO = new CommentDTO();
        commentDTO.setPostId(10);
        commentDTO.setContent("good match");

        Result<CommentInfoDTO> result = commentService.create(commentDTO);

        assertEquals(500, result.getCode());
        assertNull(result.getData());
        verify(commentMapper, never()).insert(any(Comment.class));
    }

    @Test
    void createSavesCommentWhenUserIsValid() {
        CommentMapper commentMapper = mock(CommentMapper.class);
        UserMapper userMapper = mock(UserMapper.class);
        when(userMapper.selectById(2)).thenReturn(normalUser(2, "user"));
        doAnswer(invocation -> {
            Comment comment = invocation.getArgument(0);
            comment.setId(8);
            return 1;
        }).when(commentMapper).insert(any(Comment.class));
        CommentInfoDTO created = new CommentInfoDTO();
        created.setId(8);
        created.setUserNickname("cules");
        when(commentMapper.selectInfoById(8)).thenReturn(created);
        CommentService commentService = new CommentServiceImpl(commentMapper, userMapper);
        CommentDTO commentDTO = new CommentDTO();
        commentDTO.setPostId(10);
        commentDTO.setUserId(2);
        commentDTO.setContent("good match");

        Result<CommentInfoDTO> result = commentService.create(commentDTO);

        assertEquals(200, result.getCode());
        assertEquals(8, result.getData().getId());
        verify(commentMapper).insert(any(Comment.class));
    }

    @Test
    void deleteRejectsNormalUserDeletingOthersComment() {
        CommentMapper commentMapper = mock(CommentMapper.class);
        UserMapper userMapper = mock(UserMapper.class);
        when(commentMapper.selectById(5)).thenReturn(comment(5, 2));
        CommentService commentService = new CommentServiceImpl(commentMapper, userMapper);

        Result<Void> result = commentService.delete(5, 3, "user");

        assertEquals(403, result.getCode());
        verify(commentMapper, never()).deleteById(5);
    }

    @Test
    void deleteAllowsAdminDeletingAnyComment() {
        CommentMapper commentMapper = mock(CommentMapper.class);
        UserMapper userMapper = mock(UserMapper.class);
        when(commentMapper.selectById(5)).thenReturn(comment(5, 2));
        CommentService commentService = new CommentServiceImpl(commentMapper, userMapper);

        Result<Void> result = commentService.delete(5, 1, "admin");

        assertEquals(200, result.getCode());
        verify(commentMapper).deleteById(5);
    }

    private User normalUser(Integer id, String role) {
        User user = new User();
        user.setId(id);
        user.setRole(role);
        user.setStatus(1);
        return user;
    }

    private Comment comment(Integer id, Integer userId) {
        Comment comment = new Comment();
        comment.setId(id);
        comment.setPostId(10);
        comment.setUserId(userId);
        comment.setContent("good match");
        comment.setStatus(1);
        return comment;
    }
}
