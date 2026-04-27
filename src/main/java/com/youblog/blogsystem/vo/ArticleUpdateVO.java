package com.youblog.blogsystem.vo;

import lombok.Data;

@Data
public class ArticleUpdateVO {//仅保存允许用户修改的字段,标题,文章,昵称,头像等
	private Long id;
	private String title;
	private String content;
}
