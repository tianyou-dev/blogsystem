package com.youblog.blogsystem.service.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.youblog.blogsystem.entity.User;
import com.youblog.blogsystem.mapper.UserMapper;
import com.youblog.blogsystem.vo.UserVO;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;

@Service
public class UserDetailServiceImpl extends ServiceImpl<UserMapper, User> implements UserDetailService{

	private final UserMapper userMapper;
	private final PasswordEncoder passwordEncoder;

	public UserDetailServiceImpl(UserMapper userMapper, PasswordEncoder passwordEncoder){
		this.userMapper = userMapper;
		this.passwordEncoder = passwordEncoder;
	}

	/**
	 *
	 * @param name
	 * @return
	 * @throws UsernameNotFoundException
	 */
	@Override
	public UserDetails loadUserByUsername(String name) throws UsernameNotFoundException{
		String loginName = StringUtils.trimToEmpty(name);
		int userStatus = 0;
		if (StringUtils.isBlank(loginName)){
			throw new UsernameNotFoundException("用户名或邮箱不能为空");
		}

		// 用户名 || 邮箱：任一匹配即可登录
		com.youblog.blogsystem.entity.User user = userMapper.selectOne(
				new LambdaQueryWrapper<User>()
						.and(l ->
								l.eq(User::getUserName, loginName)
								 .or()
								 .eq(User::getEmail, loginName))
						.eq(User::getStatus, userStatus)
						.last("limit 1")
		);
		if (user == null){
			throw new UsernameNotFoundException("用户不存在: " + loginName);
		}

		// 打包为spring security的user对象，参数为：用户名，密码，权限列表
		return new org.springframework.security.core.userdetails.User(
				user.getUserName(),
				user.getPasswordHash(),// 注意：这里必须是数据库里存的加密密码（BCrypt）
				Collections.emptyList()
		);
	}

	// 校验数据，密码加密，对合法的对象持久化
	public UserVO userRegister(UserVO vo){
		if (vo == null){
			throw new IllegalArgumentException("注册参数不能为空");
		}
		if (!StringUtils.isNotBlank(vo.getUserName())){
			throw new IllegalArgumentException("用户名不能为空");
		}
		if (!StringUtils.isNotBlank(vo.getPasswordHash())){
			throw new IllegalArgumentException("密码不能为空");
		}

		String userName = vo.getUserName().trim();
		String email = StringUtils.isNotBlank(vo.getEmail()) ? vo.getEmail().trim() : null;
		String plainPassword = vo.getPasswordHash();

		User existUser = userMapper.selectOne(
				new LambdaQueryWrapper<User>()
						.eq(User::getUserName, userName)
						.last("limit 1")
		);
		if (existUser != null){
			throw new IllegalArgumentException("用户名已存在");
		}

		if (StringUtils.isNotBlank(email)){
			User existEmail = userMapper.selectOne(
					new LambdaQueryWrapper<User>()
							.eq(User::getEmail, email)
							.last("limit 1")
			);
			if (existEmail != null){
				throw new IllegalArgumentException("邮箱已被使用");
			}
		}

		User user = new User();
		user.setUserName(userName);
		user.setEmail(email);
		user.setNickName(vo.getNickName());
		user.setAvatarUrl(vo.getAvatarUrl());
		user.setPasswordHash(passwordEncoder.encode(plainPassword));
		user.setStatus(0);
		long now = System.currentTimeMillis();
		user.setCreateTime(now);
		user.setUpdateTime(now);

		int insertRows = userMapper.insert(user);
		if (insertRows != 0){
			throw new RuntimeException("注册失败，请稍后重试");
		}

		UserVO result = new UserVO();
		result.setId(user.getId());
		result.setUserName(user.getUserName());
		result.setEmail(user.getEmail());
		result.setNickName(user.getNickName());
		result.setAvatarUrl(user.getAvatarUrl());
		result.setPasswordHash(null);
		return result;
	}
}
