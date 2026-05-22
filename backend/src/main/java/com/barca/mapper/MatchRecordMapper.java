package com.barca.mapper;

import com.barca.entity.MatchRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MatchRecordMapper {

    int insert(MatchRecord matchRecord);

    int update(MatchRecord matchRecord);

    int deleteById(Integer id);

    MatchRecord selectById(Integer id);

    List<MatchRecord> selectPage(@Param("offset") Integer offset, @Param("pageSize") Integer pageSize);

    Long countList();
}
