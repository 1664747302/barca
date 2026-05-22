package com.barca.service;

import com.barca.entity.Post;
import com.barca.entity.User;
import com.barca.mapper.LikeMapper;
import com.barca.mapper.PostMapper;
import com.barca.mapper.UserMapper;
import com.barca.serviceImpl.LikeServiceImpl;
import com.barca.utils.Result;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LikeServiceImplTest {

    @Test
    void toggleRejectsGuestUser() {
        LikeMapper likeMapper = mock(LikeMapper.class);
        LikeService likeService = new LikeServiceImpl(likeMapper, mock(PostMapper.class), mock(UserMapper.class));

        Result<Map<String, Object>> result = likeService.toggleLike(1, null);

        assertEquals(500, result.getCode());
        assertNull(result.getData());
        verify(likeMapper, never()).insert(1, null);
    }

    @Test
    void toggleAddsLikeWhenUserHasNotLiked() {
        LikeMapper likeMapper = mock(LikeMapper.class);
        PostMapper postMapper = mock(PostMapper.class);
        UserMapper userMapper = mock(UserMapper.class);
        when(postMapper.selectById(1)).thenReturn(post(1));
        when(userMapper.selectById(2)).thenReturn(user(2));
        when(likeMapper.countByPostIdAndUserId(1, 2)).thenReturn(0);
        when(likeMapper.countByPostId(1)).thenReturn(1);
        LikeService likeService = new LikeServiceImpl(likeMapper, postMapper, userMapper);

        Result<Map<String, Object>> result = likeService.toggleLike(1, 2);

        assertEquals(200, result.getCode());
        assertTrue((Boolean) result.getData().get("liked"));
        assertEquals(1, result.getData().get("likeCount"));
        verify(likeMapper).insert(1, 2);
    }

    @Test
    void toggleCancelsLikeWhenUserHasLiked() {
        LikeMapper likeMapper = mock(LikeMapper.class);
        PostMapper postMapper = mock(PostMapper.class);
        UserMapper userMapper = mock(UserMapper.class);
        when(postMapper.selectById(1)).thenReturn(post(1));
        when(userMapper.selectById(2)).thenReturn(user(2));
        when(likeMapper.countByPostIdAndUserId(1, 2)).thenReturn(1);
        when(likeMapper.countByPostId(1)).thenReturn(0);
        LikeService likeService = new LikeServiceImpl(likeMapper, postMapper, userMapper);

        Result<Map<String, Object>> result = likeService.toggleLike(1, 2);

        assertEquals(200, result.getCode());
        assertFalse((Boolean) result.getData().get("liked"));
        assertEquals(0, result.getData().get("likeCount"));
        verify(likeMapper).deleteByPostIdAndUserId(1, 2);
    }

    private Post post(Integer id) {
        Post post = new Post();
        post.setId(id);
        post.setStatus(1);
        return post;
    }

    private User user(Integer id) {
        User user = new User();
        user.setId(id);
        user.setStatus(1);
        return user;
    }
}
