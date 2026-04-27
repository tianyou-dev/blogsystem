package com.youblog.blogsystem.vo;

import com.youblog.blogsystem.entity.Article;
import lombok.Data;

@Data
public class ArticleCreateVO {
	private String title;
	private String content;

	// vo单纯为了创建文章而生，在vo类自己转变为Entity便于Service使用
	public Article toEntity(){
		Article article = new Article();
		article.setTitle(this.title);
		article.setContent(this.content);
		return article;
	}
}
