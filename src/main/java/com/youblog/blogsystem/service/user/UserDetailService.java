package com.youblog.blogsystem.service.user;

import com.youblog.blogsystem.vo.UserVO;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

public interface UserDetailService extends UserDetailsService {

	@Override
	UserDetails loadUserByUsername(String name) throws UsernameNotFoundException;
	UserVO userRegister(UserVO vo);
}
