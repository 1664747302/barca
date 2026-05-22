package com.barca.mapper;

import com.barca.dto.CommentInfoDTO;
import com.barca.entity.Comment;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CommentMapper {

    int insert(Comment comment);

    int update(Comment comment);

    int deleteById(Integer id);

    Comment selectById(Integer id);

    List<Comment> selectList();

    List<Comment> selectByPostId(Integer postId);

    List<Comment> selectByUserId(Integer userId);

    CommentInfoDTO selectInfoById(Integer id);

    List<CommentInfoDTO> selectInfoList();

    List<CommentInfoDTO> selectInfoByPostId(Integer postId);

    List<CommentInfoDTO> selectInfoByUserId(Integer userId);

    Long countAll();
}
