package com.edushare.service;

import com.edushare.common.BizException;
import com.edushare.entity.User;
import com.edushare.mapper.FollowMapper;
import com.edushare.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FollowService {

    private final FollowMapper followMapper;
    private final UserMapper userMapper;
    private final NoticeService noticeService;

    public void follow(Long followerId, Long followeeId) {
        if (followerId.equals(followeeId)) {
            throw new BizException("不能关注自己");
        }
        User followee = userMapper.findById(followeeId);
        if (followee == null) {
            throw BizException.notFound("用户不存在");
        }
        if (followMapper.count(followerId, followeeId) == 0) {
            followMapper.insert(followerId, followeeId);
            User follower = userMapper.findById(followerId);
            noticeService.push(followeeId, "FOLLOW",
                    follower.getNickname() + " 关注了你",
                    "快去 TA 的主页看看吧。", followerId);
        }
    }

    public void unfollow(Long followerId, Long followeeId) {
        followMapper.delete(followerId, followeeId);
    }

    public List<User> followers(Long userId) {
        return followMapper.listFollowers(userId);
    }

    public List<User> following(Long userId) {
        return followMapper.listFollowing(userId);
    }

    public boolean isFollowing(Long followerId, Long followeeId) {
        return followerId != null && followMapper.count(followerId, followeeId) > 0;
    }
}
