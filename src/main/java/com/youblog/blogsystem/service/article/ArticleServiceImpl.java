package com.youblog.blogsystem.service.article;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.youblog.blogsystem.dto.ArticleDTO;
import com.youblog.blogsystem.entity.*;
import com.youblog.blogsystem.service.category.CategoryService;
import com.youblog.blogsystem.vo.ArticleCreateVO;
import com.youblog.blogsystem.vo.ArticleUpdateVO;
import org.apache.commons.lang3.StringUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.youblog.blogsystem.mapper.ArticleMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements ArticleService {
	private final ArticleMapper articleMapper;
	private final CategoryService categoryService;
	public ArticleServiceImpl(ArticleMapper articleMapper, CategoryService categoryService) {
		this.articleMapper = articleMapper;
		this.categoryService = categoryService;
	}



	/* 继承了MP的情况下就不需要手动写构造函数了,手动写特定的Sql方法则需要写构造函数,更推荐使用Spring的@Autowired或者
	Lambda的@RequiredArgsConstructor
	 spring启动时mybatis生成的动态实现类
	private final ArticleMapper articleMapper;

	 spring启动后将动态实现类注入到service服务类
	public ArticleServiceImpl(ArticleMapper articleMapper){
		this.articleMapper = articleMapper;
	}
	 */

	// 更新阅读量使用MP自带的方法 @Transactional阅读量这种没必要开启事务实时更新
	@Override
	public boolean updateViews(Long id){
	/* return this.update()是开启Lambda更新处理器
		.setSql对应Sql的SET部分(也就是告诉MP(MyBatis-Plus)将这句话插进Sql语句中)
		由于Java是强类型语言,必须指定一个名字这就是views = views + 1的由来
		.eq("id"(column), id(val))MP将这句话转换为WHERE id = val
		最终拼成了: UPDATE article SET views = views + 1 WHERE id = val;(eq是Equal的缩写)
		.update()最终真正执行了该条语句并返回结果

		行锁保障确保直接写入数据，而不是先取出来数据再加然后再送回数据库
		并发条件下不管多少数据交给数据库，数据库都会排队加，不会数据丢失*/
	  return this.update()
			  .setSql("views = views + 1")// 行锁保障
			  .eq("id", id)
			  .update();
	}

	/* 搜索功能
	@Override
	@Transactional(readOnly = true)
	public List<ArticleDTO> search(String keyword){
		List<Article> articles = this.lambdaQuery()// 这个阶段在和数据库说话,需要Article类型
				.like(Article::getTitle, keyword)// 标题模糊匹配
				.or()// 方法的调用,告诉MP把上面和下面的条件用or连接起来,不加括号Java就会以为我在找名为or的变量
				.like(Article::getContent, keyword)// 内容模糊匹配
				.list();// 真正执行查询,在这句话之前MP都是在内存里拼Sql语句
				.list()：告诉 MP，“请执行查询，并把结果封装成一个 List 给我”。
				.one()：如果你确定结果只有一个（比如按 ID 查），就用这个，它会返回一个 Article 对象。
				.count()：如果你不需要内容，只需要知道有多少篇，就用这个。
		对于这种被重复使用的方法可以写一个私有方法进行调用
		return articles.stream().map(article -> {
			ArticleDTO dto = new ArticleDTO();
			dto.setId(article.getId());
			dto.setTitle(article.getTitle());
			dto.setContent(article.getContent());
			dto.setCreateTime(article.getCreateTime());
			dto.setUpdateTime(article.getUpdateTime());
			dto.setViews(article.getViews());

			String rawContent = article.getContent();
			dto.setSummary(rawContent != null && rawContent.length() > 100
							? rawContent.substring(0, 100)
							: rawContent);
			return dto;
		}).collect(Collectors.toList());

		return convertToDtoList(this.lambdaQuery()...list());更专业
		先看最里面的 this.lambdaQuery()...list()：它是一条获取数据的指令。
		再看外层的 convertToDtoList(...)：它是一个处理数据的漏斗。括号里面就是这个方法需要的东西
		合起来：把查出来的东西直接倒进漏斗里。

		return convertToDtoList(articles);// 编译器只看返回的这个方法是什么返回参数类型convertToDtoList就是ArticleDTO类型
		// 类似先去仓库拿了几个 “苹果”（Article）然后你把苹果丢进 “榨汁机”（convertToDtoList 方法）。最后你端出来的是 “苹果汁”。用户只关心是苹果汁就可以
	}*/
	@Override
	@Transactional// 涉及数据库修改,建议开启事务
	public boolean updateArticle(ArticleUpdateVO vo){
		/* 使用 lambdaUpdate 建立 DTO 与 Entity 的连接
           这里的 Article::getXXX 是为了定位数据库字段
           这里的 param.getXXX 是为了获取前端传来的新值 */
		return this.lambdaUpdate()
				.set(Article::getTitle, vo.getTitle())
				.set(Article::getContent, vo.getContent())
//				.set(Article::getUpdateTime, LocalDateTime.now())// 手动更新时间,让updateTime失业了 突然和MP自动填充冲突了
				.eq(Article::getId, vo.getId())    // 匹配id
				.update();// update()本身就返回boolean值,直接返回给控制层
	}



	// 给列表和搜索加条件的私有方法 这里的 Long categoryId 是从前端传来的参数
	public LambdaQueryWrapper<Article> createArticleWrapper(String keyword, Long categoryId){
		LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
		// 用的是 commons-lang3 的 StringUtil包
		wrapper.and(StringUtils.isNotBlank(keyword),i ->
				i.like(Article::getTitle,keyword)
						.or()
						.like(Article::getContent,keyword)
		);

		// 传了 categoryId 就走这行，没传就跳
		wrapper.eq(categoryId != null, Article::getCategoryId,categoryId);
		wrapper.orderByDesc(Article::getCreateTime);// 倒序输出文章

		return wrapper;
	}

	// 列表和搜索的service 列表DTO转换
	@Override
	@Transactional(readOnly = true)
	@Cacheable(value = "list", key = "'p' + #page + '_c' + #categoryId + '_k' + #keyword")
	/*
	 value 对应 RedisConfig 里配置的 "list",也就是需要存在redis里的主页对象
     key 这里的 "p" + page 代表每一页存一个不同的缓存块
	 */
	public IPage<ArticleDTO> findAllArticlesPage(String keyword, Long categoryId, int page, int size){// findAllArticles 接收到 keyword 和 categoryId参数
		// 1. findAllArticles 将要求递给 createArticleWrapper 私有工具方法，写明了本次查询有什么要求
		LambdaQueryWrapper<Article> wrapper = createArticleWrapper(keyword,categoryId);
		// 2. findAllArticles 将写完要求的方法传给.page 查询
		IPage<Article> articleIPage = this.page(new Page<>(page, size), wrapper);
		/** 旧方法
		 * // trim作用是去除字符串两端的空白字符，但不会处理中间的空格
		 * 		if (keyword == null || keyword.trim().isEmpty()){
		 * 			articles = this.list();
		 * 		        }else {
		 * 		articles = this.lambdaQuery()// 这个阶段在和数据库说话,需要Article类型
		 * 				.like(Article::getTitle, keyword)// 标题模糊匹配
		 * 				.or()// 方法的调用,告诉MP把上面和下面的条件用or连接起来,不加括号Java就会以为我在找名为or的变量
		 * 				.like(Article::getContent, keyword)// 内容模糊匹配
		 * 				.list();// 真正执行查询,在这句话之前MP都是在内存里拼Sql语句    * 	}
		 */
		// 3. 此时查出来的是 article 所有的实体字段， findAllArticles 将 list返回的数据递给 convertToDtoList 私有工具方法转为 DTO 实体类以便展示
		// 现在用了页码，返回的是具体的 dto，不再是以前的一大锅粥，调用 convertToDto 就可以，convert 会自动循环为符合页码的列表的
		return articleIPage.convert(this::convertToDto);// 返回的不是 DTO 了，是 IPage<DTO>
	}
	// 详情的service 单个DTO转换
	@Override
	@Transactional(readOnly = true)
	public ArticleDTO getArticleDetail(Long id){
		// 前后端分离，后端不再持有数据则必须去数据库查询，不查article就是null
		Article article = this.getById(id);
		if (article == null){ throw new RuntimeException("文章不存在"); }
		return convertToDto(article);
	}
	/* 重复使用的方法建立一个私有方法进行集体调用
		// 先从Article实体类拿实体
		List<Article> articles = this.list();
		// 使用DTO进行深加工(这里展示想让用户看见的实体)
		return articles.stream().map(article -> {
			ArticleDTO dto = new ArticleDTO();
			dto.setId(article.getId());
			dto.setTitle(article.getTitle());
			dto.setContent(article.getContent());
			dto.setCreateTime(article.getCreateTime());
			dto.setUpdateTime(article.getUpdateTime());
			dto.setViews(article.getViews());
			// 设置summary
			String rawContent = article.getContent();
			if (rawContent != null && rawContent.length() > 100){
				dto.setSummary(rawContent.substring(0, 100) + "...");
			}else {
				dto.setSummary(rawContent);
			}
			return dto;// 返回ArticleDTO对象
		}).collect(Collectors.toList());// 收集List<ArticleDTO>
		 */
	// 负责展示数据的私有方法(返回数组)
	public List<ArticleDTO> convertToDtoList(List<Article> articles){
		if (CollectionUtils.isEmpty(articles)){
			return Collections.emptyList();// 防空处理，返回空数组防止返回空指针异常
		}
		/* 这里注意不要写成只有list,以防名字一样无限递归,使用this作为前缀就是告诉Java调用父类(ServiceImpl)的方法(当然优先本类,本类没有就找父类)
		   1.list()查出原始列表
		   2.stream()变为stream流
		   3.调用私有转换方法
		   4.最后收集打包为一个List
		*/
		return articles.stream()
				.map(this::convertToDto)
				.collect(Collectors.toList());
	}
	/**
	 * 核心转换器：将Entity转换为DTO
	 * 特殊处理：将正文前100字转换为摘要(summary)
	 */
	private ArticleDTO convertToDto(Article article){
		if (article == null){
			return null;
		}
		// 单个用法不需要开启stream，List等一群对象才需要开启stream
		ArticleDTO dto = new ArticleDTO();
		dto.setId(article.getId());
		dto.setTitle(article.getTitle());
		dto.setContent(article.getContent());
		dto.setCreateTime(article.getCreateTime());
		dto.setUpdateTime(article.getUpdateTime());
		dto.setViews(article.getViews());
		dto.setCategoryId(article.getCategoryId());

		// 从 category 拿 categoryName ，
		if (article.getCategoryId() != null){ // 非空校验，article 的 getCategoryId 不为空才放行
			// 主外键关联查询，利用 Article 的外键 categoryId 去 Category 表里匹配id  从 article 查出的 getCategoryId 赋给 category 的 categoryId
			Category category = categoryService.getById(article.getCategoryId());
			if (category != null){ // 数据一致性保护，防止文章引用的分类 id 在 Category 表里被删除(防止僵尸数据)
				dto.setCategoryName(category.getCategoryName()); // 对象属性增强(dto/vo)：在 category 实体类获取 CategoryName，赋给 dto 的CategoryName
			} else {
				dto.setCategoryName("默认分类");
			}
		}

		// 先手动计算文章摘要
		String rawContent = article.getContent();
		dto.setExcerpt(rawContent != null && rawContent.length() > 100
				? rawContent.substring(0, 100) + ("...")
				: rawContent);
		return dto;
	}

	@Override
	@Transactional
	public Long saveArticle(ArticleCreateVO vo){
		Article article = vo.toEntity();// 此时 article.getId() 是 null
		// 虽然VO没有id，但是转换为Entity并执行save后MP会自动将数据库生成的主键id回填到该Entity的id属性中
		this.save(vo.toEntity());
		return article.getId();
	}


//	@Override
//	public void updateTime(Article article){
//		// 手动设置更新时间
//		article.setUpdateTime(LocalDateTime.now());
//		// 继承从MP来的更新方法
//		this.updateById(article);
//	}
	/*
	这种简单的方法一般使用MyBatis-Plus自带的方法
	public boolean updateViews(Article article) {
		return articleMapper.updateById(article) > 0;
	}
	/* 业务实现, 后续把核心业务留给服务层实现(不需要管数据合法性,因为控制层已经将不合法的数据驳回了)
	 需要返回一组数据,则把数据装到List中一起拿出来
	 MP封装了基础的crud方法,除非有需求否则使用默认的方法
	public List<Article> getAllArticles(){
		return articleMapper.selectList(null);// null表示无条件,查询所有
	}

	// 查询单个文章
	public Article getById(Long id){
		return articleMapper.selectById(id);
	}

	public boolean updateById(Article article){
		// 简单业务校验
		if (article.getTitle() == null || article.getTitle().trim().isEmpty()){
			throw new IllegalArgumentException("标题不能为空");
		}
		// 手动设置updateTime

		return articleMapper.updateById(article) > 0;
	}

	傳了一個空id的article,由MyBatis-Plus根據數據庫自增的要求回填了一個id
	初學暫時先用rows,如果有個新增的article那麽rows就會大於0,從而讓MyBatis-Plus就回填新id
	public Long addArticle(Article article){
		int rows = articleMapper.insert(article);// 调用Mapper插入
		if (rows > 0){
			return article.getId();// MyBatis-Plus自动回填了自增id
		}
		return null;
	}

	public int deleteById(Long id){
		return articleMapper.deleteById(id);// Mapper内置方法,返回影响行数
	}
 */



}
