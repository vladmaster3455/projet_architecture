package sn.polytech.actualites.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import sn.polytech.actualites.domain.entity.Article;

public interface ArticleRepository extends JpaRepository<Article, Long> {

    @Override
    @EntityGraph(attributePaths = "category")
    Optional<Article> findById(Long id);

    @EntityGraph(attributePaths = "category")
    Page<Article> findAllByOrderByPublishedAtDesc(Pageable pageable);

    @EntityGraph(attributePaths = "category")
    Page<Article> findByCategoryIdOrderByPublishedAtDesc(Long categoryId, Pageable pageable);

    @EntityGraph(attributePaths = "category")
    List<Article> findAllByOrderByPublishedAtDesc();

    @EntityGraph(attributePaths = "category")
    List<Article> findByCategoryIdOrderByPublishedAtDesc(Long categoryId);
}
