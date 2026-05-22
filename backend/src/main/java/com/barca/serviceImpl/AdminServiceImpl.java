package com.barca.serviceImpl;

import com.barca.dto.AdminStatisticsDTO;
import com.barca.dto.CommentInfoDTO;
import com.barca.dto.NoticeDTO;
import com.barca.dto.PostInfoDTO;
import com.barca.entity.Notice;
import com.barca.entity.User;
import com.barca.mapper.CommentMapper;
import com.barca.mapper.NoticeMapper;
import com.barca.mapper.PostMapper;
import com.barca.mapper.UserMapper;
import com.barca.service.AdminService;
import com.barca.utils.Result;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminServiceImpl implements AdminService {

    private static final String ROLE_ADMIN = "admin";
    private static final int STATUS_DISABLED = 0;
    private static final int STATUS_NORMAL = 1;

    private final UserMapper userMapper;
    private final PostMapper postMapper;
    private final CommentMapper commentMapper;
    private final NoticeMapper noticeMapper;

    public AdminServiceImpl(UserMapper userMapper, PostMapper postMapper,
                            CommentMapper commentMapper, NoticeMapper noticeMapper) {
        this.userMapper = userMapper;
        this.postMapper = postMapper;
        this.commentMapper = commentMapper;
        this.noticeMapper = noticeMapper;
    }

    @Override
    public Result<AdminStatisticsDTO> statistics(Integer userId, String role) {
        Result<Void> permission = checkAdmin(userId, role);
        if (permission.getCode() != 200) {
            return Result.error(permission.getCode(), permission.getMessage());
        }

        AdminStatisticsDTO dto = new AdminStatisticsDTO();
        dto.setUserTotal(userMapper.countAll());
        dto.setPostTotal(postMapper.countAll());
        dto.setCommentTotal(commentMapper.countAll());
        dto.setNoticeTotal(noticeMapper.countAll());
        return Result.success(dto);
    }

    @Override
    public Result<List<User>> listUsers(Integer userId, String role) {
        Result<Void> permission = checkAdmin(userId, role);
        if (permission.getCode() != 200) {
            return Result.error(permission.getCode(), permission.getMessage());
        }
        return Result.success(userMapper.selectList());
    }

    @Override
    public Result<User> updateUserStatus(Integer id, Integer status, Integer userId, String role) {
        Result<Void> permission = checkAdmin(userId, role);
        if (permission.getCode() != 200) {
            return Result.error(permission.getCode(), permission.getMessage());
        }
        if (id == null) {
            return Result.error("user id cannot be empty");
        }
        if (status == null || (status != STATUS_NORMAL && status != STATUS_DISABLED)) {
            return Result.error("status must be 0 or 1");
        }

        User user = userMapper.selectById(id);
        if (user == null) {
            return Result.error("user does not exist");
        }

        userMapper.updateStatus(id, status);
        user.setStatus(status);
        return Result.success(user);
    }

    @Override
    public Result<List<PostInfoDTO>> listPosts(Integer userId, String role) {
        Result<Void> permission = checkAdmin(userId, role);
        if (permission.getCode() != 200) {
            return Result.error(permission.getCode(), permission.getMessage());
        }
        return Result.success(postMapper.selectAdminList());
    }

    @Override
    public Result<Void> deletePost(Integer id, Integer userId, String role) {
        Result<Void> permission = checkAdmin(userId, role);
        if (permission.getCode() != 200) {
            return permission;
        }
        if (id == null) {
            return Result.error("post id cannot be empty");
        }
        postMapper.deleteById(id);
        return Result.success();
    }

    @Override
    public Result<List<CommentInfoDTO>> listComments(Integer userId, String role) {
        Result<Void> permission = checkAdmin(userId, role);
        if (permission.getCode() != 200) {
            return Result.error(permission.getCode(), permission.getMessage());
        }
        return Result.success(commentMapper.selectInfoList());
    }

    @Override
    public Result<Void> deleteComment(Integer id, Integer userId, String role) {
        Result<Void> permission = checkAdmin(userId, role);
        if (permission.getCode() != 200) {
            return permission;
        }
        if (id == null) {
            return Result.error("comment id cannot be empty");
        }
        commentMapper.deleteById(id);
        return Result.success();
    }

    @Override
    public Result<Notice> publishNotice(NoticeDTO noticeDTO) {
        Result<Void> permission = checkAdmin(noticeDTO == null ? null : noticeDTO.getUserId(),
                noticeDTO == null ? null : noticeDTO.getRole());
        if (permission.getCode() != 200) {
            return Result.error(permission.getCode(), permission.getMessage());
        }
        if (noticeDTO == null || isBlank(noticeDTO.getTitle()) || isBlank(noticeDTO.getContent())) {
            return Result.error("notice title and content cannot be empty");
        }

        Notice notice = new Notice();
        notice.setTitle(noticeDTO.getTitle().trim());
        notice.setContent(noticeDTO.getContent().trim());
        notice.setStatus(STATUS_NORMAL);
        noticeMapper.insert(notice);
        return Result.success(notice);
    }

    @Override
    public Result<Void> deleteNotice(Integer id, Integer userId, String role) {
        Result<Void> permission = checkAdmin(userId, role);
        if (permission.getCode() != 200) {
            return permission;
        }
        if (id == null) {
            return Result.error("notice id cannot be empty");
        }
        noticeMapper.deleteById(id);
        return Result.success();
    }

    private Result<Void> checkAdmin(Integer userId, String role) {
        if (userId == null || !ROLE_ADMIN.equals(role)) {
            return Result.error(403, "admin permission required");
        }
        return Result.success();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
