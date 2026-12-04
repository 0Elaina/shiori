package com.nep.shiori.config;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import com.nep.shiori.common.context.AccountType;
import com.nep.shiori.common.context.AuthAccount;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

/**
 * 仅在 dev 环境生效的临时调试身份过滤器，待 shiori-user 接入正式 JWT 认证后删除。
 */
@Slf4j
public class DevAuthFilter extends OncePerRequestFilter {

    public static final String HEADER_ACCOUNT_ID = "X-Dev-Account-Id";
    public static final String HEADER_ACCOUNT_TYPE = "X-Dev-Account-Type";

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String rawAccountId = request.getHeader(HEADER_ACCOUNT_ID);
        if (StringUtils.hasText(rawAccountId)
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                long accountId = Long.parseLong(rawAccountId.strip());
                if (accountId > 0) {
                    AccountType accountType = parseAccountType(request.getHeader(HEADER_ACCOUNT_TYPE));
                    AuthAccount account = new AuthAccount(accountId, accountType);
                    UsernamePasswordAuthenticationToken authentication = UsernamePasswordAuthenticationToken
                            .authenticated(
                                    account,
                                    null,
                                    List.of(new SimpleGrantedAuthority("ROLE_" + accountType.name())));
                    SecurityContext context = SecurityContextHolder.createEmptyContext();
                    context.setAuthentication(authentication);
                    SecurityContextHolder.setContext(context);
                    log.debug("本地开发调试身份已注入: accountId={}, accountType={}", accountId, accountType);
                }
            } catch (IllegalArgumentException ex) {
                log.warn("忽略非法的开发调试身份请求头: accountId={}, accountType={}",
                        rawAccountId, request.getHeader(HEADER_ACCOUNT_TYPE));
            }
        }
        filterChain.doFilter(request, response);
    }

    private AccountType parseAccountType(String rawType) {
        if (!StringUtils.hasText(rawType)) {
            return AccountType.USER;
        }
        return AccountType.valueOf(rawType.strip().toUpperCase(Locale.ROOT));
    }
}
