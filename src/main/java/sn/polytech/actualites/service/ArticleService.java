package sn.polytech.actualites.service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.polytech.actualites.domain.entity.Article;
import sn.polytech.actualites.dto.ArticleDto;
import sn.polytech.actualites.dto.CategoryDto;
import sn.polytech.actualites.exception.ResourceNotFoundException;
import sn.polytech.actualites.repository.ArticleRepository;

@Service
@Transactional
public class ArticleService {

    private static final int PAGE_SIZE = 5;

    private final ArticleRepository articleRepository;
    private final CategoryService categoryService;

    public ArticleService(ArticleRepository articleRepository, CategoryService categoryService) {
        this.articleRepository = articleRepository;
        this.categoryService = categoryService;
    }

    @Transactional(readOnly = true)
    public Page<Article> findLatest(int page) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), PAGE_SIZE);
        return articleRepository.findAllByOrderByPublishedAtDesc(pageable);
    }

    @Transactional(readOnly = true)
    public Page<Article> findByCategory(Long categoryId, int page) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), PAGE_SIZE);
        return articleRepository.findByCategoryIdOrderByPublishedAtDesc(categoryId, pageable);
    }

    @Transactional(readOnly = true)
    public List<Article> findAllForApi() {
        return articleRepository.findAllByOrderByPublishedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<Article> findByCategoryForApi(Long categoryId) {
        return articleRepository.findByCategoryIdOrderByPublishedAtDesc(categoryId);
    }

    @Transactional(readOnly = true)
    public Article findById(Long id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article introuvable"));
    }

    public Article save(Article article, Long categoryId) {
        article.setCategory(categoryService.findById(categoryId));
        if (article.getPublishedAt() == null) {
            article.setPublishedAt(LocalDateTime.now());
        }
        return articleRepository.save(article);
    }

    public void delete(Long id) {
        articleRepository.delete(findById(id));
    }

    public ArticleDto toDto(Article article) {
        ArticleDto dto = new ArticleDto();
        dto.setId(article.getId());
        dto.setTitle(article.getTitle());
        dto.setExcerpt(article.excerpt());
        dto.setContent(article.getContent());
        dto.setPublishedAt(article.getPublishedAt());
        dto.setCategory(new CategoryDto(article.getCategory().getId(), article.getCategory().getName()));
        return dto;
    }
}
