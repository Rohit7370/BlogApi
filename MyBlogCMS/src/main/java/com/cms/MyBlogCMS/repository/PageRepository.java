package com.cms.MyBlogCMS.repository;


import com.cms.MyBlogCMS.entity.Page;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PageRepository extends JpaRepository<Page, Long> {
    List<Page> findByPublishedTrue();
}

