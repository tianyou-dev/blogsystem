package com.youblog.blogsystem.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserVO {

	private Long id;

	@NotBlank(message = "用户名不能为空")
	@TableField("username")
	private String userName;

	@Email(message = "邮箱格式不正确")
	@TableField("email")
	private String email;

	@TableField("password_hash")
	@NotBlank(message = "密码不能为空")
	@Size(min = 6, message = "密码至少 6 位")
	private String passwordHash;

	@TableField("nickname")
	private String nickName;
	@TableField("avatar_url")
	private String avatarUrl;
}
