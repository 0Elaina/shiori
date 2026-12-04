package com.nep.shiori.common.context;

import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.nep.shiori.common.api.ApiCode;
import com.nep.shiori.common.exception.BusinessException;

public final class AuthContext {

    private AuthContext() {
    }

    public static Optional<AuthAccount> getCurrentAccount() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }
        if (authentication.getPrincipal() instanceof AuthAccount account) {
            return Optional.of(account);
        }
        return Optional.empty();
    }

    public static AuthAccount requireAccount() {
        return getCurrentAccount()
                .orElseThrow(() -> new BusinessException(ApiCode.UNAUTHORIZED));
    }

    public static AuthAccount requireUser() {
        AuthAccount account = requireAccount();
        if (!account.isUserAccount()) {
            throw new BusinessException(ApiCode.FORBIDDEN, "仅允许普通用户访问");
        }
        return account;
    }

    public static AuthAccount requireAdmin() {
        AuthAccount account = requireAccount();
        if (!account.isAdminAccount()) {
            throw new BusinessException(ApiCode.FORBIDDEN, "仅允许管理员访问");
        }
        return account;
    }
}
