package com.barca.controller;

import com.barca.dto.AdminStatisticsDTO;
import com.barca.dto.CommentInfoDTO;
import com.barca.dto.NoticeDTO;
import com.barca.dto.PostInfoDTO;
import com.barca.entity.Notice;
import com.barca.entity.User;
import com.barca.service.AdminService;
import com.barca.utils.Result;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/statistics")
    public Result<AdminStatisticsDTO> statistics(@RequestParam Integer userId,
                                                 @RequestParam String role) {
        return adminService.statistics(userId, role);
    }

    @GetMapping("/users")
    public Result<List<User>> listUsers(@RequestParam Integer userId,
                                        @RequestParam String role) {
        return adminService.listUsers(userId, role);
    }

    @PutMapping("/users/{id}/status")
    public Result<User> updateUserStatus(@PathVariable Integer id,
                                         @RequestParam Integer status,
                                         @RequestParam Integer userId,
                                         @RequestParam String role) {
        return adminService.updateUserStatus(id, status, userId, role);
    }

    @GetMapping("/posts")
    public Result<List<PostInfoDTO>> listPosts(@RequestParam Integer userId,
                                               @RequestParam String role) {
        return adminService.listPosts(userId, role);
    }

    @DeleteMapping("/posts/{id}")
    public Result<Void> deletePost(@PathVariable Integer id,
                                   @RequestParam Integer userId,
                                   @RequestParam String role) {
        return adminService.deletePost(id, userId, role);
    }

    @GetMapping("/comments")
    public Result<List<CommentInfoDTO>> listComments(@RequestParam Integer userId,
                                                     @RequestParam String role) {
        return adminService.listComments(userId, role);
    }

    @DeleteMapping("/comments/{id}")
    public Result<Void> deleteComment(@PathVariable Integer id,
                                      @RequestParam Integer userId,
                                      @RequestParam String role) {
        return adminService.deleteComment(id, userId, role);
    }

    @PostMapping("/notices")
    public Result<Notice> publishNotice(@RequestBody NoticeDTO noticeDTO) {
        return adminService.publishNotice(noticeDTO);
    }

    @DeleteMapping("/notices/{id}")
    public Result<Void> deleteNotice(@PathVariable Integer id,
                                     @RequestParam Integer userId,
                                     @RequestParam String role) {
        return adminService.deleteNotice(id, userId, role);
    }
}
