package com.barca.service;

import com.barca.dto.AdminStatisticsDTO;
import com.barca.dto.CommentInfoDTO;
import com.barca.dto.NoticeDTO;
import com.barca.dto.PostInfoDTO;
import com.barca.entity.Notice;
import com.barca.entity.User;
import com.barca.utils.Result;

import java.util.List;

public interface AdminService {

    Result<AdminStatisticsDTO> statistics(Integer userId, String role);

    Result<List<User>> listUsers(Integer userId, String role);

    Result<User> updateUserStatus(Integer id, Integer status, Integer userId, String role);

    Result<List<PostInfoDTO>> listPosts(Integer userId, String role);

    Result<Void> deletePost(Integer id, Integer userId, String role);

    Result<List<CommentInfoDTO>> listComments(Integer userId, String role);

    Result<Void> deleteComment(Integer id, Integer userId, String role);

    Result<Notice> publishNotice(NoticeDTO noticeDTO);

    Result<Void> deleteNotice(Integer id, Integer userId, String role);
}
