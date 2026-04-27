package com.youblog.blogsystem.service.article;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.youblog.blogsystem.entity.Article;
import com.youblog.blogsystem.vo.ArticleCreateVO;
import com.youblog.blogsystem.dto.ArticleDTO;
import com.youblog.blogsystem.vo.ArticleUpdateVO;

public interface ArticleService extends IService<Article> {
// IService相较于BaseMapper支持更复杂的Sql，面向于业务逻辑
//	List<ArticleDTO> search(String keyword);

	boolean updateViews(Long id);

	boolean updateArticle(ArticleUpdateVO vo);
	Long saveArticle(ArticleCreateVO vo);

	IPage<ArticleDTO> findAllArticlesPage(
			String keyword,
			Long categoryId,
			int page,
			int size
	);

	ArticleDTO getArticleDetail(Long id);

//	void updateTime(Article article);
	// 该方法失业了,以前需要请求两次服务层,现在请求一次updateArticle直接满足需求,这就是高内聚
}
