package com.nep.shiori.common.context;

public record AuthAccount(
        Long accountId,
        AccountType accountType) {

    public boolean isUserAccount() {
        return AccountType.USER == accountType;
    }

    public boolean isAdminAccount() {
        return AccountType.ADMIN == accountType;
    }
}
