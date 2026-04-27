package com.youblog.blogsystem.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

@Component
public class MyMetaObjectHandler implements MetaObjectHandler {


	@Override
	public void insertFill(MetaObject metaObject){
		long now = System.currentTimeMillis();
		this.strictInsertFill(metaObject, "createTime", () -> now, Long.class);
		this.strictInsertFill(metaObject, "updateTime", () -> now, Long.class);
	}

	@Override
	public void updateFill(MetaObject metaObject){
		long now = System.currentTimeMillis();
		this.strictUpdateFill(metaObject, "updateTime", () -> now, Long.class);
	}
}
