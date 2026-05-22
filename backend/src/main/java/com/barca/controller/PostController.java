package com.barca.controller;

import com.barca.dto.PageResult;
import com.barca.dto.PostDTO;
import com.barca.dto.PostInfoDTO;
import com.barca.service.PostService;
import com.barca.utils.Result;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping("/api/posts")
    public Result<PageResult<PostInfoDTO>> list(@RequestParam(required = false) Integer pageNum,
                                                @RequestParam(required = false) Integer pageSize,
                                                @RequestParam(required = false) Integer categoryId) {
        return postService.list(pageNum, pageSize, categoryId);
    }

    @GetMapping("/api/posts/hot")
    public Result<List<PostInfoDTO>> listHot(@RequestParam(required = false) Integer limit) {
        return postService.listHot(limit);
    }

    @GetMapping("/api/posts/{id}")
    public Result<PostInfoDTO> getDetail(@PathVariable Integer id) {
        return postService.getDetail(id);
    }

    @PostMapping("/api/posts")
    public Result<PostInfoDTO> create(@RequestBody PostDTO postDTO) {
        return postService.create(postDTO);
    }

    @PutMapping("/api/posts/{id}")
    public Result<PostInfoDTO> update(@PathVariable Integer id, @RequestBody PostDTO postDTO) {
        return postService.update(id, postDTO);
    }

    @DeleteMapping("/api/posts/{id}")
    public Result<Void> delete(@PathVariable Integer id,
                               @RequestParam Integer userId,
                               @RequestParam(required = false) String role) {
        return postService.delete(id, userId, role);
    }

    @GetMapping("/api/user/{userId}/posts")
    public Result<List<PostInfoDTO>> listByUserId(@PathVariable Integer userId) {
        return postService.listByUserId(userId);
    }
}
