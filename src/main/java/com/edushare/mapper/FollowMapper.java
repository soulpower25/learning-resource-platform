package com.edushare.mapper;

import com.edushare.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface FollowMapper {

    int count(@Param("followerId") Long followerId, @Param("followeeId") Long followeeId);

    int insert(@Param("followerId") Long followerId, @Param("followeeId") Long followeeId);

    int delete(@Param("followerId") Long followerId, @Param("followeeId") Long followeeId);

    List<User> listFollowers(Long userId);

    List<User> listFollowing(Long userId);

    long countFollowers(Long userId);

    long countFollowing(Long userId);
}
