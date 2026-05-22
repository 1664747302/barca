package com.barca.controller;

import com.barca.dto.CommentDTO;
import com.barca.dto.CommentInfoDTO;
import com.barca.service.CommentService;
import com.barca.utils.Result;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping("/api/comments/post/{postId}")
    public Result<List<CommentInfoDTO>> listByPostId(@PathVariable Integer postId) {
        return commentService.listByPostId(postId);
    }

    @PostMapping("/api/comments")
    public Result<CommentInfoDTO> create(@RequestBody CommentDTO commentDTO) {
        return commentService.create(commentDTO);
    }

    @DeleteMapping("/api/comments/{id}")
    public Result<Void> delete(@PathVariable Integer id,
                               @RequestParam Integer userId,
                               @RequestParam(required = false) String role) {
        return commentService.delete(id, userId, role);
    }

    @GetMapping("/api/user/{userId}/comments")
    public Result<List<CommentInfoDTO>> listByUserId(@PathVariable Integer userId) {
        return commentService.listByUserId(userId);
    }
}
