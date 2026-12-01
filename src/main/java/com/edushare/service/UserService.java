package com.edushare.service;

import com.edushare.common.BizException;
import com.edushare.common.PageResult;
import com.edushare.dto.PasswordRequest;
import com.edushare.dto.ProfileRequest;
import com.edushare.entity.User;
import com.edushare.mapper.FavoriteMapper;
import com.edushare.mapper.FollowMapper;
import com.edushare.mapper.ResourceMapper;
import com.edushare.mapper.UserMapper;
import com.edushare.util.PasswordUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final ResourceMapper resourceMapper;
    private final FollowMapper followMapper;
    private final FavoriteMapper favoriteMapper;

    public User profile(Long userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw BizException.notFound("用户不存在");
        }
        user.setResourceCount(resourceMapper.countByUploader(userId, "APPROVED"));
        user.setFollowerCount(followMapper.countFollowers(userId));
        user.setFollowingCount(followMapper.countFollowing(userId));
        user.setFavoriteCount(favoriteMapper.countByUser(userId));
        return user;
    }

    public User updateProfile(Long userId, ProfileRequest request) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw BizException.notFound("用户不存在");
        }
        if (request.username() != null && !request.username().isBlank()) {
            String newUsername = request.username().trim();
            if (!newUsername.equals(user.getUsername())) {
                if (newUsername.length() < 2 || newUsername.length() > 50) {
                    throw new BizException("用户名长度需为 2-50 位");
                }
                User exist = userMapper.findByUsername(newUsername);
                if (exist != null && !exist.getId().equals(userId)) {
                    throw new BizException("用户名已被占用");
                }
                if (request.password() == null || request.password().isBlank()) {
                    throw new BizException("修改用户名需输入当前密码");
                }
                if (!PasswordUtil.matches(user.getUsername(), request.password(), user.getPasswordHash())) {
                    throw new BizException("当前密码不正确");
                }
                user.setUsername(newUsername);
                // 密码摘要以用户名为盐，改名后需用新用户名重新计算
                user.setPasswordHash(PasswordUtil.hash(newUsername, request.password()));
            }
        }
        if (request.nickname() != null && !request.nickname().isBlank()) {
            user.setNickname(request.nickname().trim());
        }
        if (request.email() != null) {
            user.setEmail(request.email());
        }
        if (request.avatar() != null) {
            user.setAvatar(request.avatar());
        }
        userMapper.updateProfile(user);
        return userMapper.findById(userId);
    }

    public void changePassword(Long userId, PasswordRequest request) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw BizException.notFound("用户不存在");
        }
        if (!PasswordUtil.matches(user.getUsername(), request.oldPassword(), user.getPasswordHash())) {
            throw new BizException("原密码不正确");
        }
        userMapper.updatePassword(userId, PasswordUtil.hash(user.getUsername(), request.newPassword()));
    }

    public PageResult<User> adminList(String keyword, String status, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        long total = userMapper.count(keyword, status);
        List<User> list = userMapper.list(keyword, status, (safePage - 1) * safeSize, safeSize);
        return PageResult.of(total, safePage, safeSize, list);
    }

    public void updateStatus(Long operatorId, Long userId, String status) {
        if (!"ACTIVE".equals(status) && !"DISABLED".equals(status)) {
            throw new BizException("状态只能是 ACTIVE 或 DISABLED");
        }
        User user = userMapper.findById(userId);
        if (user == null) {
            throw BizException.notFound("用户不存在");
        }
        if (user.getId().equals(operatorId)) {
            throw new BizException("不能修改自己的账号状态");
        }
        if ("ADMIN".equals(user.getRole()) && "DISABLED".equals(status)) {
            throw new BizException("不能禁用管理员账号");
        }
        userMapper.updateStatus(userId, status);
    }
}
