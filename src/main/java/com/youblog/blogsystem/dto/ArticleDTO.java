package com.youblog.blogsystem.dto;

import lombok.Data;

@Data
public class ArticleDTO {// 展示类,想要让用户看到的字段都要有,不包含密码等不想让用户看见的字段
	private Long id;
	private String title;
	private String excerpt;
	private String content;
	//	@TableField(fill = FieldFill.INSERT)// 新增时Mybatis plus自动填充,DTO类不需要写
	private Long createTime;
	//	@TableField(fill = FieldFill.INSERT_UPDATE)// 新增或者更新都会自动填充,DTO类不需要写
	private Long updateTime;
	private Long views;
	private Long categoryId;

	private String categoryName;
}
