package sn.polytech.actualites.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import sn.polytech.actualites.domain.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findAllByOrderByNameAsc();

    boolean existsByNameIgnoreCase(String name);
}
