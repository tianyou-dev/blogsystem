package com.youblog.blogsystem;

import com.youblog.blogsystem.entity.Article;
import com.youblog.blogsystem.mapper.ArticleMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

@SpringBootTest
@ActiveProfiles("test")
class SimpleTest {

	@Autowired
	private ArticleMapper articleMapper;

	@Test
	void testSelect() {
		System.out.println("开始测试...");
		System.out.println("Mapper 对象: " + articleMapper);

		List<Article> articles = articleMapper.selectList(null);
		System.out.println("查询到 " + articles.size() + " 条记录");

		for (Article article : articles) {
			System.out.println(article);
		}

		System.out.println("测试完成！");
	}
}