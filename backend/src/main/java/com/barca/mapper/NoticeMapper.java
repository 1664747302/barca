package com.barca.mapper;

import com.barca.entity.Notice;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface NoticeMapper {

    int insert(Notice notice);

    int update(Notice notice);

    int deleteById(Integer id);

    Notice selectById(Integer id);

    List<Notice> selectList();

    Long countAll();
}
