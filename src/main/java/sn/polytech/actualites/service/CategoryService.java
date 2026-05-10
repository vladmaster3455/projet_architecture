package sn.polytech.actualites.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.polytech.actualites.domain.entity.Category;
import sn.polytech.actualites.exception.BadRequestException;
import sn.polytech.actualites.exception.ResourceNotFoundException;
import sn.polytech.actualites.repository.CategoryRepository;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<Category> findAll() {
        return categoryRepository.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categorie introuvable"));
    }

    public Category save(Category category) {
        if (category.getName() != null) {
            category.setName(category.getName().trim());
        }
        if (category.getId() == null && categoryRepository.existsByNameIgnoreCase(category.getName())) {
            throw new BadRequestException("Cette categorie existe deja");
        }
        return categoryRepository.save(category);
    }

    public void delete(Long id) {
        categoryRepository.delete(findById(id));
    }
}
