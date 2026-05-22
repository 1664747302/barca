package com.barca.service;

import com.barca.dto.AdminStatisticsDTO;
import com.barca.entity.User;
import com.barca.mapper.CommentMapper;
import com.barca.mapper.NoticeMapper;
import com.barca.mapper.PostMapper;
import com.barca.mapper.UserMapper;
import com.barca.serviceImpl.AdminServiceImpl;
import com.barca.utils.Result;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminServiceImplTest {

    @Test
    void statisticsRejectsNonAdmin() {
        AdminService adminService = adminService();

        Result<AdminStatisticsDTO> result = adminService.statistics(2, "user");

        assertEquals(403, result.getCode());
    }

    @Test
    void statisticsReturnsCountsForAdmin() {
        UserMapper userMapper = mock(UserMapper.class);
        PostMapper postMapper = mock(PostMapper.class);
        CommentMapper commentMapper = mock(CommentMapper.class);
        NoticeMapper noticeMapper = mock(NoticeMapper.class);
        when(userMapper.countAll()).thenReturn(3L);
        when(postMapper.countAll()).thenReturn(5L);
        when(commentMapper.countAll()).thenReturn(8L);
        when(noticeMapper.countAll()).thenReturn(2L);
        AdminService adminService = new AdminServiceImpl(userMapper, postMapper, commentMapper, noticeMapper);

        Result<AdminStatisticsDTO> result = adminService.statistics(1, "admin");

        assertEquals(200, result.getCode());
        assertEquals(3L, result.getData().getUserTotal());
        assertEquals(5L, result.getData().getPostTotal());
        assertEquals(8L, result.getData().getCommentTotal());
        assertEquals(2L, result.getData().getNoticeTotal());
    }

    @Test
    void updateUserStatusRejectsNonAdmin() {
        UserMapper userMapper = mock(UserMapper.class);
        AdminService adminService = new AdminServiceImpl(userMapper, mock(PostMapper.class),
                mock(CommentMapper.class), mock(NoticeMapper.class));

        Result<User> result = adminService.updateUserStatus(5, 0, 2, "user");

        assertEquals(403, result.getCode());
        verify(userMapper, never()).updateStatus(5, 0);
    }

    @Test
    void updateUserStatusEnablesOrDisablesUserForAdmin() {
        UserMapper userMapper = mock(UserMapper.class);
        User user = user(5, 1);
        when(userMapper.selectById(5)).thenReturn(user);
        AdminService adminService = new AdminServiceImpl(userMapper, mock(PostMapper.class),
                mock(CommentMapper.class), mock(NoticeMapper.class));

        Result<User> result = adminService.updateUserStatus(5, 0, 1, "admin");

        assertEquals(200, result.getCode());
        verify(userMapper).updateStatus(5, 0);
    }

    @Test
    void deletePostUsesLogicalDeleteForAdmin() {
        PostMapper postMapper = mock(PostMapper.class);
        AdminService adminService = new AdminServiceImpl(mock(UserMapper.class), postMapper,
                mock(CommentMapper.class), mock(NoticeMapper.class));

        Result<Void> result = adminService.deletePost(6, 1, "admin");

        assertEquals(200, result.getCode());
        verify(postMapper).deleteById(6);
    }

    @Test
    void deleteCommentUsesLogicalDeleteForAdmin() {
        CommentMapper commentMapper = mock(CommentMapper.class);
        AdminService adminService = new AdminServiceImpl(mock(UserMapper.class), mock(PostMapper.class),
                commentMapper, mock(NoticeMapper.class));

        Result<Void> result = adminService.deleteComment(7, 1, "admin");

        assertEquals(200, result.getCode());
        verify(commentMapper).deleteById(7);
    }

    private AdminService adminService() {
        return new AdminServiceImpl(mock(UserMapper.class), mock(PostMapper.class),
                mock(CommentMapper.class), mock(NoticeMapper.class));
    }

    private User user(Integer id, Integer status) {
        User user = new User();
        user.setId(id);
        user.setStatus(status);
        return user;
    }
}
