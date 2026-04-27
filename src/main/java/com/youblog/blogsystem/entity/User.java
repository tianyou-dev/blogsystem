package com.youblog.blogsystem.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("user")
public class User {

	@TableId(type = IdType.AUTO)
	private Long id;
	@TableField("username")
	private String userName;
	private String email;
	@TableField("password_hash")
	private String passwordHash;
	@TableField("nickname")
	private String nickName;
	@TableField("avatar_url")
	private String avatarUrl;
	@TableLogic(value = "0", delval = "1")
	private Integer status;
	@TableField("create_time")
	private Long createTime;
	@TableField("update_time")
	private Long updateTime;
}
