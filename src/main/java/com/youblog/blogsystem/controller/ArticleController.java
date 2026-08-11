package com.youblog.blogsystem.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.youblog.blogsystem.dto.ArticleDTO;
import com.youblog.blogsystem.response.ResponseCode;
import com.youblog.blogsystem.service.article.ArticleService;
import com.youblog.blogsystem.vo.ArticleCreateVO;
import com.youblog.blogsystem.vo.ArticleUpdateVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {


	/*
	 一样是spring创建时mybatis创建的动态实现类
	 有了Service的接口就注入接口
	private final ArticleServiceImpl articleServiceImpl;
	@Autowired
	 */
	private final ArticleService articleService;
	// spring创建controller时把service服务类注入到controller控制类中
	public ArticleController(ArticleService articleService){
		// Spring 会自动找到实现了 ArticleService 的实现类注入进来
		this.articleService = articleService;
	}


	/* public String list(@RequestParam(required = false) String keyword, Model model){
		List<Article> resultList;
		if (keyword != null && !keyword.trim().isEmpty()){
			System.out.println("执行搜索逻辑");
			resultList = articleService.search(keyword);
		}else {
			System.out.println("执行首页显示逻辑");
			resultList = articleService.list();
		}
		model.addAttribute("articles", resultList);
		model.addAttribute("keyword", keyword == null ? "" : keyword);
		return "article/list";
	}

	// 解析URL,发现id是一个动态变量,通过方法签名发现使用了@PathVariable Long id
	// 强行把id的值转换为Long类型的数字,然后传给方法的参数(注意强行转换失败会导致错误)

	@GetMapping("/list")
	public String list(Model model){//在Controller的方法中創建了Model model方法時,SpringMvc自動創建了一個“托盤"
		 优化控制层,活都给服务层干
		List<Article> articles = articleService.list();// MP的List查询

		List<ArticleDTO> dtoList = articles.stream().map(article -> {
			ArticleDTO dto = new ArticleDTO();
			dto.setId(article.getId());
			dto.setTitle(article.getTitle());
			dto.setContent(article.getContent());
			dto.setCreateTime(article.getCreateTime());
			dto.setUpdateTime(article.getUpdateTime());
			dto.setViews(article.getViews());

			String rawContent = article.getContent();
			if (rawContent != null && rawContent.length() > 100){
				dto.setSummary(rawContent.substring(0, 100) + "...");
			}else {
				dto.setSummary(rawContent);
			}
			return dto;
		}).collect(Collectors.toList());


		// 調用了model.addAttribute實際上把數據存到了特殊的Map(鍵值對集合)裏
		// 活都被Service干完了,直接用Service的成品
		model.addAttribute("articles",articleService.listArticleDTOs());
		// 查詢等對數據庫不造成干擾的功能可以不用添加Redirect
		// 返回字符串時,Spring的視圖解析器(ViewResolver)去指定的目錄下找到對應的HTML文件
		// (使用thymeleaf就是resource/templates下的文件),視圖解析器將HTML模板和Model裏的數據一起交給thymeleaf
		// thymeleaf將HTML裏帶有th:text等標簽的地方替換爲Model裏的真實值,最後服務器生成一個純净的HTML發給瀏覽器
		return "article/list";
	}*/
	@GetMapping// 列表
	public ResponseCode<IPage<ArticleDTO>> articleList(// IPage 返回的 json 文本就包含 page 和 total
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false) Long categoryId,
			@RequestParam(defaultValue = "1") int page,
			@RequestParam(defaultValue = "8") int size){
		return ResponseCode.buildResponse(
				articleService.findAllArticlesPage(
						keyword,
						categoryId,
						page,
						size
				));
	}
	/*
	@GetMapping("/detail/{id}")
	public String detail(@PathVariable Long id, Model model){
		// 交给数据库进行运算,一百个人同时点击也会排队等一百个人加完了才结束,以防数据丢失
		articleService.updateViews(id);// 阅读量加一,放在前面,达成先增加阅读量再读的顺序
		// 声明了一个只接收Article类型的变量article,Service在这里扮演搬运工,问Mapper,Mapper问数据库
		// 数据库根据发来的id查询到对应的数据,最后Mybatis新建一个article并将=右侧数据填进article
		Article article = articleService.getById(id);
		 if (article != null){
			 遵循约定俗成的写法,前面是set/get就会自己匹配后面的字段
			   标准写法,但是高并发下(并发竞争)会导致阅读量来不及提交丢失。更建议交给数据库
			   article.setViews(article.getViews() + 1);
			   articleServiceImpl.updateViews(Article article);
		}
		model.addAttribute("article", article);
		return "article/detail";
	}
*/
	@GetMapping("/{id}")// 文章详情
	public ResponseCode<ArticleDTO> detail(@PathVariable Long id){
		// 为了防止恶意用不存在的文章消耗数据库性能，先确定文章存在再根据id增加阅读量
		articleService.updateViews(id);
		ArticleDTO articleDTO = articleService.getArticleDetail(id);
		return ResponseCode.buildResponse(articleDTO);
	}
	/*
		@PostMapping("/add")
		public String addArticle(Article article, RedirectAttributes redirectAttributes){
			// 通常来说Long需要保持和实体类或者服务层一致,后面变量名一般也一致(便于阅读)
			// Java的反射机制和自动绑定再加上Java是强类型语言会确保一定就是Article类型的数据
			boolean success = articleService.save(article);
			if (success){
				redirectAttributes.addFlashAttribute("success" ,"添加成功!");
				return "redirect:/articles/detail/" + article.getId();
				// Java的引用传递article对象的内存地址给了MP,MP修改了地址里的id值,Controller方法里对应的变量也更改了
				// article里已经有所有的字段了,用getId把article里的id拿出来用
			}else {
				redirectAttributes.addFlashAttribute("error" ,"添加新文章失败");
				return "article/add";// 失回新增页
			}
			/*
			Long id = articleServiceImpl.addArticle(article);
			if (id != null){
				// 注意,redirect和普通的return不同,交给的是浏览器处理,则必须按照url的方式写(和HTML的href一致)
				return "redirect:/articles/detail/" + id;
			}
			model.addAttribute("error", "新增失败");
			// 添加失敗等需要保存臨時數據的功能不需要Redirect
			return "article/add";// 失败返回表单页

		}



	// Get和Post互相配合,Get去拉表單,Post處理表單
	@GetMapping("/add")
	public String addForm(Model model){
		// 传一个空的 Article 对象给前端
		// 这样前端 Thymeleaf 绑定 th:object="${article}" 时就不会因为对象为空而报错
		model.addAttribute("article", new Article());
		return "article/add";
	}
*/
	@PostMapping// 新增文章的Post方法
	public ResponseCode<Long> doAdd(@RequestBody ArticleCreateVO vo){// 返回id，id为Long类型所以ResponseCode里面用Long填上
		Long id = articleService.saveArticle(vo);
		return ResponseCode.buildResponse(id);
	}
	/*
		// Get不安全,只给Get留只读权限使用模板引擎一般使用Post,或者前后端分离使用DELETE
		@PostMapping("/delete/{id}")
		public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes){
			boolean success = articleService.removeById(id);
			if (success){
				redirectAttributes.addFlashAttribute("success", "刪除成功"
				/*
			int rows = articleServiceImpl.deleteById(id);
				RedirectAttributes適合這種顯示給用戶一次且不需要持久化到數據庫的情況(阅后即焚)
	 查詢的時候可以不用加,刷新頁面也只是重新查一遍。表單校驗失敗(用戶填錯的時候)便於用戶修改自己已經輸入的内容，不用重新填
			 保存刪除修改操作必須加上redirect,提交成功后重新加载页面以防二次提交污染數據庫
				model.addAttribute("error", "删除失败,文章不存在");
			 redirect虽然防止一个表单提交两次,但是也会发送一个新请求
			 ?error会触发一个默认的错误处理,需要提前写出一个error页面防止SpringBoot跳出默认错误页
				return "redirect:/articles?error";// 带错误信息返回

			}else {
				redirectAttributes.addFlashAttribute("error", "刪除失敗,文章不存在");
			}
			// redirect会重新查询一遍数据库确保涉及增删改的操作后前端页面正确显示
			return "redirect:/articles/list";
		}
	*/
	@DeleteMapping("/{id}")// 删除文章
	public ResponseCode<String> deleteArticle(@PathVariable Long id){
		boolean success = articleService.removeById(id);
		if (success){
			return ResponseCode.buildResponse("删除成功");
		}else {// 先借用一下成功的返回值
			return ResponseCode.buildResponse("删除失败");
		}

	}
	/*
	@GetMapping("/{id}/edit")
	public String editForm(@PathVariable Long id, Model model){
		Article article = articleService.getById(id);// MP默认方法
		if (article == null){
			model.addAttribute("error", "文章不存在");
			return "redirect:/articles/list";
		}
		model.addAttribute("article", article);
		return "article/edit";
	}

	@PostMapping("/update/{id}")
	public String update(@PathVariable Long id, @ModelAttribute ArticleUpdateVO param,
						 RedirectAttributes redirectAttributes){

		 控制层必须把路径里的 {id} 拿出来，手动塞给 param：param.setId(id);。
		否则，Service 层的 .eq(Article::getId, param.getId()) 就会因为 param.getId() 为 null 而更新失败。
		param.setId(id);// 把路径手动塞给param
	boolean success = articleService.updateArticle(param);
		 此处方法移植到服务层,控制层专注于传送数据(高内聚)
		开启了Lambda处理器,以防开启Lambda引用,实体类中有变动编译器会立即报错,不会等到无法执行Sql才出问题
		// getTitle和Content的原因是被封装在ModelAttribute里,在表单填写内容Spring打包成article传到这里
				// 想调用被打包的article里的东西就必须article.get出来,而且get到对象满足了Java的封装性和安全性
				.set(Article::getTitle, article.getTitle())
				.set(Article::getContent, article.getContent())
				.eq(Article::getId, id)
				// 这是PathVariable直接拿URL的id,已经是单独的变量了,前端表单也传入id也可以写article.getId()
				.update();

		if (success){
		redirectAttributes.addFlashAttribute("success", "文章更新成功");
		return "redirect:/articles/detail/" + id;
	}else {
		redirectAttributes.addFlashAttribute("error", "更新失败");
		return "article/edit";
	}
}*/
	@PutMapping("/{id}")// 编辑文章
	public ResponseCode<String> editArticle(@PathVariable Long id, @RequestBody ArticleUpdateVO vo){
		vo.setId(id);// 强制使用url的id覆盖VO的id(不管有没有都覆盖),防止越权修改
		articleService.updateArticle(vo);
		return ResponseCode.buildResponse("修改成功");
	}
	/*
	@GetMapping("/search")
	public String search(@RequestParam(value = "keyword", required = false) String keyword, Model model){
		System.out.println("收到搜索请求，关键字是: [" + keyword + "]");

		// 长度校验,以防服务器面对超长字符直接不处理抛出400错误,需要先在配置文件里修改Tomcat的url大小
		// server.max-http-header-size=20KB,if方可起作用
		if (keyword != null && keyword.length() > 100){
			return "article/search-results";
		}
		List<ArticleDTO> articles = articleService.search(keyword);
		 .stream().map(article -> {}).collect(Collectors.toList());是在手动映射, .stream()把articles集合变为一条流水线
		.map(article -> {})这是核心步骤,.stream()每经过一个Article实体都会执行大括号里的代码:创建一个新的ArticleDTO,
		并把括号中写出的实体类中的实体搬到ArticleDTO,后面的article.getContent();则对传过来的content进行截取加工
		[.map里的article可随意更换,只是代号,如果是a则为dto.setId(a.getId());]
		.collect(Collectors.toList());将.map()处理好的值重新装进List中

		List<ArticleDTO> dtoList = articles.stream().map(article -> {
			ArticleDTO dto = new ArticleDTO();
			dto.setId(article.getId());
			dto.setTitle(article.getTitle());
			dto.setCreateTime(article.getCreateTime());
			dto.setUpdateTime(article.getUpdateTime());
			dto.setViews(article.getViews());

			String rawContent = article.getContent();
			if (rawContent != null && rawContent.length() > 50){
				dto.setSummary(rawContent.substring(0, 50) + "...");
			}else {
				dto.setSummary(rawContent);
			}
			return dto;
		}).collect(Collectors.toList());
		// 即使没搜到也会展示空表单
		model.addAttribute("articles", dtoList);
		// 将搜索框keyword关键字传回HTML,不然就是空值
		model.addAttribute("keyword", keyword);

		return "article/search-results";
	}*/

}
