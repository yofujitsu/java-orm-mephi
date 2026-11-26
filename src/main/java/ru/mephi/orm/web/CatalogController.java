package ru.mephi.orm.web;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import ru.mephi.orm.dto.Requests.*;
import ru.mephi.orm.dto.Views.*;
import ru.mephi.orm.service.CatalogService;

@RestController
@RequestMapping("/api")
public class CatalogController {
    private final CatalogService catalog;
    public CatalogController(CatalogService catalog) { this.catalog = catalog; }

    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    public NameView createCategory(@Valid @RequestBody NameInput input) {
        return catalog.saveCategory(null, input);
    }

    @PutMapping("/categories/{id}")
    public NameView updateCategory(@PathVariable Long id, @Valid @RequestBody NameInput input) {
        return catalog.saveCategory(id, input);
    }

    @GetMapping("/categories/{id}")
    public NameView getCategory(@PathVariable Long id) {
        return catalog.category(id);
    }

    @GetMapping("/categories")
    public PageView<NameView> listCategory(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return catalog.categories(Paging.of(page, size));
    }

    @DeleteMapping("/categories/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable Long id) {
        catalog.deleteCategory(id);
    }

    @PostMapping("/tags")
    @ResponseStatus(HttpStatus.CREATED)
    public NameView createTag(@Valid @RequestBody NameInput input) {
        return catalog.saveTag(null, input);
    }

    @PutMapping("/tags/{id}")
    public NameView updateTag(@PathVariable Long id, @Valid @RequestBody NameInput input) {
        return catalog.saveTag(id, input);
    }

    @GetMapping("/tags/{id}")
    public NameView getTag(@PathVariable Long id) {
        return catalog.tag(id);
    }

    @GetMapping("/tags")
    public PageView<NameView> listTag(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return catalog.tags(Paging.of(page, size));
    }

    @DeleteMapping("/tags/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTag(@PathVariable Long id) {
        catalog.deleteTag(id);
    }

}

