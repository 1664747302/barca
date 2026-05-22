package com.barca.mapper;

import com.barca.dto.PostInfoDTO;
import com.barca.entity.Post;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PostMapper {

    int insert(Post post);

    int update(Post post);

    int deleteById(Integer id);

    int increaseViewCount(Integer id);

    Post selectById(Integer id);

    List<Post> selectList();

    List<PostInfoDTO> selectPage(@Param("offset") Integer offset,
                                 @Param("pageSize") Integer pageSize,
                                 @Param("categoryId") Integer categoryId);

    Long countList(@Param("categoryId") Integer categoryId);

    Long countAll();

    PostInfoDTO selectDetailById(Integer id);

    List<PostInfoDTO> selectByUserId(Integer userId);

    List<PostInfoDTO> selectHot(@Param("limit") Integer limit);

    List<PostInfoDTO> selectAdminList();

    List<Post> selectByCategoryId(Integer categoryId);
}
