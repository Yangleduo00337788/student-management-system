package com.student.auth.service;

import com.student.auth.dto.LoginDTO;
import com.student.auth.dto.PasswordDTO;
import com.student.auth.dto.ProfileUpdateDTO;
import com.student.auth.dto.RegisterDTO;
import com.student.auth.vo.LoginVO;
import com.student.auth.vo.UserInfoVO;

public interface AuthService {

    LoginVO login(LoginDTO dto);

    void register(RegisterDTO dto);

    void logout();

    LoginVO refreshToken();

    UserInfoVO getUserInfo();

    void updateProfile(ProfileUpdateDTO dto);

    void changePassword(PasswordDTO dto);
}
