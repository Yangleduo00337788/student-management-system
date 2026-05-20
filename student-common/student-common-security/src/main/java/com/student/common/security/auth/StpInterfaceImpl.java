package com.student.common.security.auth;

import cn.dev33.satoken.stp.StpInterface;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@SuppressWarnings("unchecked")
public class StpInterfaceImpl implements StpInterface {

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        Object permissions = StpUtil.getExtra("permissions");
        if (permissions instanceof List) {
            return (List<String>) permissions;
        }
        return new ArrayList<>();
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        Object roles = StpUtil.getExtra("roles");
        if (roles instanceof List) {
            return (List<String>) roles;
        }
        return new ArrayList<>();
    }
}
