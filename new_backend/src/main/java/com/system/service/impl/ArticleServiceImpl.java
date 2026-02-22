package com.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.Article.AddArticleDTO;
import com.system.dto.Article.ArticleFilterDTO;
import com.system.dto.Article.ArticleListDTO;
import com.system.dto.Article.UpdateArticleDTO;
import com.system.dto.CarProduct.ProductFilterDTO;
import com.system.entity.*;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.ArticleMapper;
import com.system.mapper.CostomMapper;
import com.system.service.ArticleService;
import com.system.service.CostomService;
import com.system.utils.BeanCopyUtils;
import com.system.vo.Article.ArticleVO;
import com.system.vo.PageVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements ArticleService {
    @Autowired
    private CostomService costomService;
    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private CostomMapper costomMapper;
    @Override
    @Transactional
    public ResponseResult getArticleList(ArticleListDTO articleListDTO) {
        try {
            Integer currentPage = articleListDTO.getPageNum() != null ? articleListDTO.getPageNum() : 1;
            Integer pageSize = articleListDTO.getPageSize() != null ? articleListDTO.getPageSize() : 10;

            ArticleFilterDTO filter = articleListDTO.getFilterForm();
            Page<Article> page = new Page<>(currentPage, pageSize);

            LambdaQueryWrapper<Article> queryWrapper = new LambdaQueryWrapper<>();

            if (filter != null) {
                if (filter.getStatus() != null) {
                    queryWrapper.eq(Article::getStatus, filter.getStatus());
                }

                if (filter.getTitle() != null && !filter.getTitle().trim().isEmpty()) {
                    queryWrapper.like(Article::getTitle, filter.getTitle().trim());
                }

                if (filter.getAuthorCustomId() != null) {
                    queryWrapper.eq(Article::getAuthorCustomId, filter.getAuthorCustomId());
                }
            }

            queryWrapper.orderByAsc(Article::getId);

            // 执行分页查询
            page(page, queryWrapper);

            // 获取数据
            List<Article> articleList = page.getRecords();

            // 优化：批量查询作者信息，避免N+1查询
            List<ArticleVO> voList = batchSetAuthorName(articleList);

            // 返回结果
            PageVo pageVo = new PageVo(voList, page.getTotal());
            return ResponseResult.okResult(pageVo);

        } catch (Exception e) {
            log.error("获取文章列表失败", e); // 添加日志
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "获取文章列表失败");
        }
    }

    /**
     * 批量设置作者名称，避免N+1查询
     */
    private List<ArticleVO> batchSetAuthorName(List<Article> articleList) {
        if (articleList == null || articleList.isEmpty()) {
            return new ArrayList<>();
        }

        // 提取所有的作者ID
        List<Long> authorIds = articleList.stream()
                .map(Article::getAuthorCustomId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        // 批量查询作者信息
        Map<Long, String> authorNameMap;
        if (!authorIds.isEmpty()) {
            List<Costom> authors = costomService.listByIds(authorIds);
            authorNameMap = authors.stream()
                    .collect(Collectors.toMap(
                            Costom::getId,
                            Costom::getUsername,
                            (existing, replacement) -> existing
                    ));
        } else {
            authorNameMap = new HashMap<>();
        }

        // 设置作者名称
        return articleList.stream()
                .map(article -> {
                    ArticleVO articleVO = BeanCopyUtils.copyBean(article, ArticleVO.class);
                    String authorName = authorNameMap.get(article.getAuthorCustomId());
                    articleVO.setAuthorName(authorName != null ? authorName : "未知作者");
                    return articleVO;
                })
                .collect(Collectors.toList());
    }
    @Override
    @Transactional
    public ResponseResult addArticle(AddArticleDTO addArticleDTO) {
        Article newArticle = BeanCopyUtils.copyBean(addArticleDTO, Article.class);
        Date now = new Date();
        newArticle.setCreateTime(now);
        newArticle.setUpdateTime(now);
        newArticle.setStatus(1);
        save(newArticle);

        return ResponseResult.okResult();
    }

    @Override
    @Transactional
    public ResponseResult updateArticle(UpdateArticleDTO updateArticleDTO) {
        Article article = BeanCopyUtils.copyBean(updateArticleDTO, Article.class);
        Date now = new Date();
        updateById(article);
        article.setUpdateTime(now);
        return ResponseResult.okResult();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseResult deleteArticle(Long id) {
        try {
            // 参数校验
            if (id == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "文章ID不能为空");
            }

            // 检查商品是否存在
            Article existingArticle = this.getById(id);
            if (existingArticle == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "文章不存在");
            }

            // 检查商品是否处于上架状态，上架商品不能删除
            if (existingArticle.getStatus()==1) {
                return ResponseResult.errorResult(AppHttpCodeEnum.OPERATION_NOT_ALLOWED,
                        String.format("文章【%s】处于上架状态，无法删除。请先将文章下架再删除。", existingArticle.getTitle()));
            }

            // 删除商品
            boolean deleteResult = this.removeById(id);
            if (!deleteResult) {
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "文章删除失败");
            }

            return ResponseResult.okResult("文章删除成功");

        } catch (Exception e) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "系统异常，删除文章失败");
        }
    }
    @Override
    @Transactional
    public ResponseResult getArticle() {
        List<Map<String, Object>> result = articleMapper.selectMaps(
                Wrappers.<Article>query()
                        .select("id", "title", "author_custom_id", "summary",
                                "cover_image", "status", "description", "create_time")
        );

        if (result == null || result.isEmpty()) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }

        for (Map<String, Object> article : result) {
            Long authorCustomId = (Long) article.get("author_custom_id");
            if (authorCustomId != null) {
                try {
                    String authorName = costomService.getUserName(authorCustomId);
                    article.put("authorName", authorName);
                } catch (Exception e) {
                    article.put("authorName", "未知作者");
                    log.error("获取用户名称失败");
                }
            } else {
                article.put("authorName", "未知作者");
            }
        }

        return ResponseResult.okResult(result);
    }

    @Override
    @Transactional
    public ResponseResult getArticleDetail(Long id) {
        if (id == null || id <= 0) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "文章ID不能为空");
        }

        try {
            // 查询文章详情
            Article article = this.getById(id);
            if (article == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "文章不存在");
            }

            // 创建返回的 Map 对象
            Map<String, Object> result = new HashMap<>();
            result.put("id", article.getId());
            result.put("title", article.getTitle());
            result.put("authorCustomId", article.getAuthorCustomId());
            result.put("summary", article.getSummary());
            result.put("coverImage", article.getCoverImage());
            result.put("status", article.getStatus());
            result.put("description", article.getDescription());
            result.put("createTime", article.getCreateTime());
            result.put("updateTime", article.getUpdateTime());

            // 获取作者名称
            String authorName = "未知作者";
            if (article.getAuthorCustomId() != null) {
                try {
                    // 使用之前实现的方法获取作者名称
                    Costom costom = costomMapper.selectById(article.getAuthorCustomId());
                    if (costom != null && costom.getUsername() != null) {
                        authorName = costom.getUsername();
                    }
                } catch (Exception e) {
                    log.warn("获取失败");
                }
            }
            result.put("authorName", authorName);

            return ResponseResult.okResult(result);

        } catch (Exception e) {
            log.error("获取文章详情失败，文章ID: {}");
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "获取文章详情失败");
        }
    }
}
