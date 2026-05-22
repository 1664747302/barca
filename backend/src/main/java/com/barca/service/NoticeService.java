package com.barca.service;

import com.barca.dto.NoticeDTO;
import com.barca.entity.Notice;
import com.barca.utils.Result;

import java.util.List;

public interface NoticeService {

    Result<List<Notice>> listActive();

    Result<Notice> publish(NoticeDTO noticeDTO);

    Result<Void> delete(Integer id, Integer userId, String role);
}
