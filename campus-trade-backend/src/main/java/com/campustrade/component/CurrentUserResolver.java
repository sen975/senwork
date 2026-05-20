package com.campustrade.component;

import com.campustrade.common.ErrorCode;
import com.campustrade.entity.User;
import com.campustrade.exception.BusinessException;
import com.campustrade.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserResolver {

    @Autowired
    private UserService userService;

    public User requireUser(UserDetails userDetails) {
        if (userDetails == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        User user = userService.getUserByUsername(userDetails.getUsername());
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        return user;
    }

    public User resolveUser(UserDetails userDetails) {
        if (userDetails == null) {
            return null;
        }
        return userService.getUserByUsername(userDetails.getUsername());
    }

    public Long resolveUserId(UserDetails userDetails) {
        User user = resolveUser(userDetails);
        return user != null ? user.getId() : null;
    }
}
