package com.youblog.blogsystem.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class PageController {

	@GetMapping("/list")
	public String articleList(){
		return "/article/list";
	}
	@GetMapping("/search")
	public String articleSearch(){
		return "/article/search-articles";
	}
	@GetMapping("/detail/{id}")
	public String articleDetail(@PathVariable Long id){
		return "/article/detail";
	}
	@GetMapping("/new")// 拉取新增文章表单
	public String articleAddPage(){
		return "/article/add-article";
	}
	@GetMapping("/edit/{id}")
	public String articleEditPage(@PathVariable Long id){
		return "/article/edit-article";
	}
	@GetMapping("/login")
	public String loginPage(){
		return "/article/login";
	}
	@GetMapping("/register")
	public String registerPage(){
		return "/article/register";
	}
}
