package com.barca.serviceImpl;

import com.barca.dto.NoticeDTO;
import com.barca.entity.Notice;
import com.barca.mapper.NoticeMapper;
import com.barca.service.NoticeService;
import com.barca.utils.Result;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoticeServiceImpl implements NoticeService {

    private static final String ROLE_ADMIN = "admin";
    private static final int STATUS_NORMAL = 1;

    private final NoticeMapper noticeMapper;

    public NoticeServiceImpl(NoticeMapper noticeMapper) {
        this.noticeMapper = noticeMapper;
    }

    @Override
    public Result<List<Notice>> listActive() {
        return Result.success(noticeMapper.selectList());
    }

    @Override
    public Result<Notice> publish(NoticeDTO noticeDTO) {
        if (!isAdmin(noticeDTO == null ? null : noticeDTO.getUserId(), noticeDTO == null ? null : noticeDTO.getRole())) {
            return Result.error(403, "无管理员权限");
        }
        if (noticeDTO == null || isBlank(noticeDTO.getTitle()) || isBlank(noticeDTO.getContent())) {
            return Result.error("公告标题和内容不能为空");
        }

        Notice notice = new Notice();
        notice.setTitle(noticeDTO.getTitle().trim());
        notice.setContent(noticeDTO.getContent().trim());
        notice.setStatus(STATUS_NORMAL);
        noticeMapper.insert(notice);
        return Result.success(notice);
    }

    @Override
    public Result<Void> delete(Integer id, Integer userId, String role) {
        if (!isAdmin(userId, role)) {
            return Result.error(403, "无管理员权限");
        }
        if (id == null) {
            return Result.error("公告编号不能为空");
        }

        Notice notice = noticeMapper.selectById(id);
        if (notice == null || notice.getStatus() == null || notice.getStatus() != STATUS_NORMAL) {
            return Result.error("公告不存在");
        }

        noticeMapper.deleteById(id);
        return Result.success();
    }

    private boolean isAdmin(Integer userId, String role) {
        return userId != null && ROLE_ADMIN.equals(role);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
