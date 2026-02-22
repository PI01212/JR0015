package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.Article.AddArticleDTO;
import com.system.dto.Article.ArticleListDTO;
import com.system.dto.Article.UpdateArticleDTO;
import com.system.entity.Article;
import com.system.entity.ResponseResult;

public interface ArticleService extends IService<Article> {
    ResponseResult getArticleList(ArticleListDTO articleListDTO);

    ResponseResult addArticle(AddArticleDTO addArticleDTO);

    ResponseResult updateArticle(UpdateArticleDTO updateArticleDTO);

    ResponseResult deleteArticle(Long id);

    ResponseResult getArticle();

    ResponseResult getArticleDetail(Long id);
}
