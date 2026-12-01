package com.edushare.mapper;

import com.edushare.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface UserMapper {

    User findByUsername(String username);

    User findById(Long id);

    int insert(User user);

    int updateProfile(User user);

    int updatePassword(@Param("id") Long id, @Param("passwordHash") String passwordHash);

    int updateStatus(@Param("id") Long id, @Param("status") String status);

    int addPoints(@Param("id") Long id, @Param("points") int points);

    List<User> list(@Param("keyword") String keyword,
                    @Param("status") String status,
                    @Param("offset") int offset,
                    @Param("limit") int limit);

    long count(@Param("keyword") String keyword, @Param("status") String status);

    long countAll();
}
