package com.campus.venue.service;

import com.campus.venue.dto.LoginDTO;
import com.campus.venue.dto.RegisterDTO;
import com.campus.venue.vo.CurrentUserVO;
import com.campus.venue.vo.LoginVO;

public interface AuthService {

    void register(RegisterDTO dto);

    LoginVO login(LoginDTO dto);

    CurrentUserVO currentUser();
}
