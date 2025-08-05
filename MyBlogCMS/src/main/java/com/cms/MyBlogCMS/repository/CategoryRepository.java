package com.cms.MyBlogCMS.repository;

import com.cms.MyBlogCMS.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {}
