package ru.mephi.orm.service;

import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.data.domain.Pageable;
import ru.mephi.orm.dto.Requests.NameInput;
import ru.mephi.orm.dto.Views;
import ru.mephi.orm.dto.Views.*;
import ru.mephi.orm.entity.*;
import ru.mephi.orm.repository.*;

@Service
@Validated
@Transactional
public class CatalogService {
    private final Access access;
    private final CategoryRepository categories;
    private final TagRepository tags;

    public CatalogService(Access access, CategoryRepository categories, TagRepository tags) {
        this.access = access; this.categories = categories; this.tags = tags;
    }
    public NameView saveCategory(Long id, @Valid NameInput input) {
        Category category = id == null ? new Category() : access.require(Category.class, id);
        category.setName(input.name().strip());
        return Views.of(categories.saveAndFlush(category));
    }
    @Transactional(readOnly = true)
    public NameView category(Long id) { return Views.of(access.require(Category.class, id)); }
    @Transactional(readOnly = true)
    public PageView<NameView> categories(Pageable page) { return PageView.of(categories.findAll(page).map(Views::of)); }
    public void deleteCategory(Long id) { categories.delete(access.require(Category.class, id)); categories.flush(); }
    public NameView saveTag(Long id, @Valid NameInput input) {
        Tag tag = id == null ? new Tag() : access.require(Tag.class, id);
        tag.setName(input.name().strip());
        return Views.of(tags.saveAndFlush(tag));
    }
    @Transactional(readOnly = true)
    public NameView tag(Long id) { return Views.of(access.require(Tag.class, id)); }
    @Transactional(readOnly = true)
    public PageView<NameView> tags(Pageable page) { return PageView.of(tags.findAll(page).map(Views::of)); }
    public void deleteTag(Long id) { tags.delete(access.require(Tag.class, id)); tags.flush(); }
}

