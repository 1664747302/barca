package com.barca.serviceImpl;

import com.barca.dto.PageResult;
import com.barca.dto.PostDTO;
import com.barca.dto.PostInfoDTO;
import com.barca.entity.Category;
import com.barca.entity.Post;
import com.barca.entity.User;
import com.barca.mapper.CategoryMapper;
import com.barca.mapper.PostMapper;
import com.barca.mapper.UserMapper;
import com.barca.service.PostService;
import com.barca.utils.Result;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PostServiceImpl implements PostService {

    private static final String ROLE_ADMIN = "admin";
    private static final int STATUS_NORMAL = 1;
    private static final int DEFAULT_PAGE_NUM = 1;
    private static final int DEFAULT_PAGE_SIZE = 10;

    private final PostMapper postMapper;
    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;

    public PostServiceImpl(PostMapper postMapper, UserMapper userMapper, CategoryMapper categoryMapper) {
        this.postMapper = postMapper;
        this.userMapper = userMapper;
        this.categoryMapper = categoryMapper;
    }

    @Override
    public Result<PageResult<PostInfoDTO>> list(Integer pageNum, Integer pageSize, Integer categoryId) {
        int safePageNum = pageNum == null || pageNum < 1 ? DEFAULT_PAGE_NUM : pageNum;
        int safePageSize = pageSize == null || pageSize < 1 ? DEFAULT_PAGE_SIZE : pageSize;
        int offset = (safePageNum - 1) * safePageSize;

        List<PostInfoDTO> records = postMapper.selectPage(offset, safePageSize, categoryId);
        Long total = postMapper.countList(categoryId);
        return Result.success(new PageResult<>(records, total, safePageNum, safePageSize));
    }

    @Override
    public Result<PostInfoDTO> getDetail(Integer id) {
        if (id == null) {
            return Result.error("帖子编号不能为空");
        }

        PostInfoDTO post = postMapper.selectDetailById(id);
        if (post == null) {
            return Result.error("帖子不存在");
        }

        postMapper.increaseViewCount(id);
        return Result.success(postMapper.selectDetailById(id));
    }

    @Override
    public Result<PostInfoDTO> create(PostDTO postDTO) {
        Result<Void> checkResult = checkPostData(postDTO);
        if (checkResult.getCode() != 200) {
            return Result.error(checkResult.getCode(), checkResult.getMessage());
        }

        User user = userMapper.selectById(postDTO.getUserId());
        if (user == null || user.getStatus() == null || user.getStatus() != STATUS_NORMAL) {
            return Result.error("用户不存在或已被禁用");
        }

        Category category = categoryMapper.selectById(postDTO.getCategoryId());
        if (category == null) {
            return Result.error("帖子分类不存在");
        }

        Post post = new Post();
        post.setUserId(postDTO.getUserId());
        post.setCategoryId(postDTO.getCategoryId());
        post.setTitle(postDTO.getTitle().trim());
        post.setContent(postDTO.getContent().trim());
        post.setViewCount(0);
        post.setStatus(STATUS_NORMAL);
        postMapper.insert(post);

        return Result.success(postMapper.selectDetailById(post.getId()));
    }

    @Override
    public Result<PostInfoDTO> update(Integer id, PostDTO postDTO) {
        if (id == null) {
            return Result.error("帖子编号不能为空");
        }

        Result<Void> checkResult = checkPostData(postDTO);
        if (checkResult.getCode() != 200) {
            return Result.error(checkResult.getCode(), checkResult.getMessage());
        }

        Post existing = postMapper.selectById(id);
        if (existing == null) {
            return Result.error("帖子不存在");
        }
        if (!canManage(existing, postDTO.getUserId(), postDTO.getRole())) {
            return Result.error(403, "无权限修改该帖子");
        }
        if (categoryMapper.selectById(postDTO.getCategoryId()) == null) {
            return Result.error("帖子分类不存在");
        }

        existing.setCategoryId(postDTO.getCategoryId());
        existing.setTitle(postDTO.getTitle().trim());
        existing.setContent(postDTO.getContent().trim());
        postMapper.update(existing);

        return Result.success(postMapper.selectDetailById(id));
    }

    @Override
    public Result<Void> delete(Integer id, Integer userId, String role) {
        if (id == null) {
            return Result.error("帖子编号不能为空");
        }
        if (userId == null) {
            return Result.error("用户编号不能为空");
        }

        Post existing = postMapper.selectById(id);
        if (existing == null) {
            return Result.error("帖子不存在");
        }
        if (!canManage(existing, userId, role)) {
            return Result.error(403, "无权限删除该帖子");
        }

        postMapper.deleteById(id);
        return Result.success();
    }

    @Override
    public Result<List<PostInfoDTO>> listByUserId(Integer userId) {
        if (userId == null) {
            return Result.error("用户编号不能为空");
        }
        return Result.success(postMapper.selectByUserId(userId));
    }

    @Override
    public Result<List<PostInfoDTO>> listHot(Integer limit) {
        int safeLimit = limit == null || limit < 1 ? 5 : limit;
        return Result.success(postMapper.selectHot(safeLimit));
    }

    private Result<Void> checkPostData(PostDTO postDTO) {
        if (postDTO == null || postDTO.getUserId() == null) {
            return Result.error("用户编号不能为空");
        }
        if (postDTO.getCategoryId() == null) {
            return Result.error("帖子分类不能为空");
        }
        if (isBlank(postDTO.getTitle()) || isBlank(postDTO.getContent())) {
            return Result.error("帖子标题和内容不能为空");
        }
        return Result.success();
    }

    private boolean canManage(Post post, Integer userId, String role) {
        return ROLE_ADMIN.equals(role) || post.getUserId().equals(userId);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
