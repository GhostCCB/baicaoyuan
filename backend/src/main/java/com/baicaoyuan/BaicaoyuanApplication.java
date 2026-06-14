package com.baicaoyuan; //打包 告诉springboot 这个文件属于com.baicaoyuan包

import org.springframework.boot.SpringApplication; //本质#include <iostream>
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication //扫描com.baicaoyuan包下的所有类-自动配置mybatis-plus等-配置类
public class BaicaoyuanApplication {

	public static void main(String[] args) {
		SpringApplication.run(BaicaoyuanApplication.class, args);
	}

}
