package com.barca.mapper;

import com.barca.entity.PostLike;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface LikeMapper {

    int insert(@Param("postId") Integer postId, @Param("userId") Integer userId);

    int deleteByPostIdAndUserId(@Param("postId") Integer postId, @Param("userId") Integer userId);

    int countByPostId(@Param("postId") Integer postId);

    int countByPostIdAndUserId(@Param("postId") Integer postId, @Param("userId") Integer userId);

    PostLike selectByPostIdAndUserId(@Param("postId") Integer postId, @Param("userId") Integer userId);
}
