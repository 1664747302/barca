package com.barca.controller;

import com.barca.dto.OfficialNewsDTO;
import com.barca.service.NewsService;
import com.barca.utils.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/news")
public class NewsController {

    private final NewsService newsService;

    public NewsController(NewsService newsService) {
        this.newsService = newsService;
    }

    @GetMapping("/official")
    public Result<List<OfficialNewsDTO>> listOfficial() {
        return newsService.listOfficial();
    }

    @GetMapping("/official/detail")
    public Result<OfficialNewsDTO> getOfficialDetail(@RequestParam String url) {
        return newsService.getOfficialDetail(url);
    }
}
