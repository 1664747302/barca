package com.barca.service;

import com.barca.dto.PostDTO;
import com.barca.dto.PostInfoDTO;
import com.barca.entity.Category;
import com.barca.entity.Post;
import com.barca.entity.User;
import com.barca.mapper.CategoryMapper;
import com.barca.mapper.PostMapper;
import com.barca.mapper.UserMapper;
import com.barca.serviceImpl.PostServiceImpl;
import com.barca.utils.Result;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PostServiceImplTest {

    @Test
    void getDetailIncreasesViewCountWhenPostExists() {
        PostMapper postMapper = mock(PostMapper.class);
        UserMapper userMapper = mock(UserMapper.class);
        CategoryMapper categoryMapper = mock(CategoryMapper.class);
        PostInfoDTO detail = new PostInfoDTO();
        detail.setId(1);
        detail.setTitle("比赛讨论");
        when(postMapper.selectDetailById(1)).thenReturn(detail);
        PostService postService = new PostServiceImpl(postMapper, userMapper, categoryMapper);

        Result<PostInfoDTO> result = postService.getDetail(1);

        assertEquals(200, result.getCode());
        assertEquals(1, result.getData().getId());
        verify(postMapper).increaseViewCount(1);
    }

    @Test
    void createRejectsMissingLoginUser() {
        PostMapper postMapper = mock(PostMapper.class);
        UserMapper userMapper = mock(UserMapper.class);
        CategoryMapper categoryMapper = mock(CategoryMapper.class);
        PostService postService = new PostServiceImpl(postMapper, userMapper, categoryMapper);

        PostDTO postDTO = new PostDTO();
        postDTO.setTitle("标题");
        postDTO.setContent("内容");
        postDTO.setCategoryId(1);

        Result<PostInfoDTO> result = postService.create(postDTO);

        assertEquals(500, result.getCode());
        assertNull(result.getData());
        verify(postMapper, never()).insert(any(Post.class));
    }

    @Test
    void createSavesPostWhenUserAndCategoryAreValid() {
        PostMapper postMapper = mock(PostMapper.class);
        UserMapper userMapper = mock(UserMapper.class);
        CategoryMapper categoryMapper = mock(CategoryMapper.class);
        when(userMapper.selectById(2)).thenReturn(normalUser(2, "user"));
        when(categoryMapper.selectById(1)).thenReturn(category(1));
        PostInfoDTO created = new PostInfoDTO();
        created.setId(10);
        when(postMapper.selectDetailById(10)).thenReturn(created);
        PostService postService = new PostServiceImpl(postMapper, userMapper, categoryMapper);

        PostDTO postDTO = new PostDTO();
        postDTO.setUserId(2);
        postDTO.setCategoryId(1);
        postDTO.setTitle("赛后讨论");
        postDTO.setContent("今天比赛不错");

        Result<PostInfoDTO> result = postService.create(postDTO);

        assertEquals(200, result.getCode());
        verify(postMapper).insert(any(Post.class));
    }

    @Test
    void updateRejectsNormalUserEditingOthersPost() {
        PostMapper postMapper = mock(PostMapper.class);
        UserMapper userMapper = mock(UserMapper.class);
        CategoryMapper categoryMapper = mock(CategoryMapper.class);
        when(postMapper.selectById(5)).thenReturn(post(5, 2));
        PostService postService = new PostServiceImpl(postMapper, userMapper, categoryMapper);

        PostDTO postDTO = new PostDTO();
        postDTO.setUserId(3);
        postDTO.setRole("user");
        postDTO.setCategoryId(1);
        postDTO.setTitle("修改标题");
        postDTO.setContent("修改内容");

        Result<PostInfoDTO> result = postService.update(5, postDTO);

        assertEquals(403, result.getCode());
        verify(postMapper, never()).update(any(Post.class));
    }

    @Test
    void deleteAllowsAdminDeletingAnyPost() {
        PostMapper postMapper = mock(PostMapper.class);
        UserMapper userMapper = mock(UserMapper.class);
        CategoryMapper categoryMapper = mock(CategoryMapper.class);
        when(postMapper.selectById(5)).thenReturn(post(5, 2));
        PostService postService = new PostServiceImpl(postMapper, userMapper, categoryMapper);

        Result<Void> result = postService.delete(5, 1, "admin");

        assertEquals(200, result.getCode());
        verify(postMapper).deleteById(5);
    }

    @Test
    void listHotUsesMapperRanking() {
        PostMapper postMapper = mock(PostMapper.class);
        UserMapper userMapper = mock(UserMapper.class);
        CategoryMapper categoryMapper = mock(CategoryMapper.class);
        PostInfoDTO hotPost = new PostInfoDTO();
        hotPost.setId(8);
        when(postMapper.selectHot(5)).thenReturn(java.util.List.of(hotPost));
        PostService postService = new PostServiceImpl(postMapper, userMapper, categoryMapper);

        Result<java.util.List<PostInfoDTO>> result = postService.listHot(5);

        assertEquals(200, result.getCode());
        assertEquals(8, result.getData().get(0).getId());
        verify(postMapper).selectHot(5);
    }

    private User normalUser(Integer id, String role) {
        User user = new User();
        user.setId(id);
        user.setRole(role);
        user.setStatus(1);
        return user;
    }

    private Category category(Integer id) {
        Category category = new Category();
        category.setId(id);
        category.setName("比赛讨论");
        return category;
    }

    private Post post(Integer id, Integer userId) {
        Post post = new Post();
        post.setId(id);
        post.setUserId(userId);
        post.setCategoryId(1);
        post.setTitle("标题");
        post.setContent("内容");
        post.setStatus(1);
        return post;
    }
}
