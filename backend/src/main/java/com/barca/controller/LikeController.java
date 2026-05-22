package com.barca.controller;

import com.barca.service.LikeService;
import com.barca.utils.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class LikeController {

    private final LikeService likeService;

    public LikeController(LikeService likeService) {
        this.likeService = likeService;
    }

    @PostMapping("/api/posts/{postId}/like")
    public Result<Map<String, Object>> toggleLike(@PathVariable Integer postId,
                                                  @RequestParam Integer userId) {
        return likeService.toggleLike(postId, userId);
    }

    @GetMapping("/api/posts/{postId}/likes")
    public Result<Map<String, Object>> count(@PathVariable Integer postId,
                                             @RequestParam(required = false) Integer userId) {
        return likeService.count(postId, userId);
    }
}
