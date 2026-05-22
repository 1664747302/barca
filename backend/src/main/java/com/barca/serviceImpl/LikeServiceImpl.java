package com.barca.serviceImpl;

import com.barca.entity.Post;
import com.barca.entity.User;
import com.barca.mapper.LikeMapper;
import com.barca.mapper.PostMapper;
import com.barca.mapper.UserMapper;
import com.barca.service.LikeService;
import com.barca.utils.Result;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class LikeServiceImpl implements LikeService {

    private static final int STATUS_NORMAL = 1;

    private final LikeMapper likeMapper;
    private final PostMapper postMapper;
    private final UserMapper userMapper;

    public LikeServiceImpl(LikeMapper likeMapper, PostMapper postMapper, UserMapper userMapper) {
        this.likeMapper = likeMapper;
        this.postMapper = postMapper;
        this.userMapper = userMapper;
    }

    @Override
    public Result<Map<String, Object>> toggleLike(Integer postId, Integer userId) {
        Result<Void> checkResult = checkPostAndUser(postId, userId);
        if (checkResult.getCode() != 200) {
            return Result.error(checkResult.getCode(), checkResult.getMessage());
        }

        boolean liked;
        if (likeMapper.countByPostIdAndUserId(postId, userId) > 0) {
            likeMapper.deleteByPostIdAndUserId(postId, userId);
            liked = false;
        } else {
            likeMapper.insert(postId, userId);
            liked = true;
        }

        return Result.success(buildLikeResult(postId, userId, liked));
    }

    @Override
    public Result<Map<String, Object>> count(Integer postId, Integer userId) {
        if (postId == null) {
            return Result.error("post id cannot be empty");
        }
        Post post = postMapper.selectById(postId);
        if (post == null) {
            return Result.error("post does not exist");
        }
        boolean liked = userId != null && likeMapper.countByPostIdAndUserId(postId, userId) > 0;
        return Result.success(buildLikeResult(postId, userId, liked));
    }

    private Result<Void> checkPostAndUser(Integer postId, Integer userId) {
        if (postId == null) {
            return Result.error("post id cannot be empty");
        }
        if (userId == null) {
            return Result.error("please login first");
        }
        Post post = postMapper.selectById(postId);
        if (post == null) {
            return Result.error("post does not exist");
        }
        User user = userMapper.selectById(userId);
        if (user == null || user.getStatus() == null || user.getStatus() != STATUS_NORMAL) {
            return Result.error("user does not exist or disabled");
        }
        return Result.success();
    }

    private Map<String, Object> buildLikeResult(Integer postId, Integer userId, boolean liked) {
        Map<String, Object> data = new HashMap<>();
        data.put("postId", postId);
        data.put("userId", userId);
        data.put("liked", liked);
        data.put("likeCount", likeMapper.countByPostId(postId));
        return data;
    }
}
