package com.youblog.blogsystem.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

@Data  // Lombok自动生成getter/setter/toString
@TableName("article")// Article实体类配合yml等配置文件连接数据库
// 提示Hibernate不要进行脏检查,防止刷新阅读的操作触发脏检查
// 数据库的自动更新时间戳也会导致查询的时候刷新修改时间
public class Article {// 对应数据库的所有字段都在Article实体类中
	@TableId(type = IdType.AUTO)// 主键自增
	private Long id;// Long能存很多数据
	private String title;
//	private String excerpt;
	private String content;
	private Long views = 0L;

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	@TableField(fill = FieldFill.INSERT)// 新增时Mybatis plus自动填充
	private Long createTime;
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	@TableField(fill = FieldFill.INSERT_UPDATE)// 新增或者更新都会自动填充
	private Long updateTime;

	@TableField(exist = false)
//	@TableField(fill = FieldFill.INSERT)
	private Long creatBy;
	@TableField(exist = false)
//	@TableField(fill = FieldFill.INSERT_UPDATE)
	private Long updateBy;

	@TableLogic(value = "0", delval = "1")
	private Integer status;

	@Version
	private Integer version;

	@TableField("category_id")
	private Long categoryId;
	/*
	id (Long, 主键)
title (String, 必须)
content (String/Text, 必须)
summary (String, 可选，可动态生成)
views (Integer)
create_time (LocalDateTime)
update_time (LocalDateTime)
create_by (Long)
update_by (Long)
deleted (Integer, 逻辑删除)
version (Integer, 乐观锁)
status (Integer, 可选)

	// 或者用时间戳方式（更现代一些）
	// private LocalDateTime deletedAt;   // null = 未删，有值 = 删除时间
	*/
}
