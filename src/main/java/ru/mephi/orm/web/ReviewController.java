package ru.mephi.orm.web;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import ru.mephi.orm.dto.Requests.*;
import ru.mephi.orm.dto.Views.*;
import ru.mephi.orm.service.ReviewService;

@RestController
@RequestMapping("/api")
public class ReviewController {
    private final ReviewService reviews;
    public ReviewController(ReviewService reviews) { this.reviews = reviews; }

    @PostMapping("/courses/{id}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewView create(@PathVariable Long id, @Valid @RequestBody ReviewInput input) {
        return reviews.create(id, input);
    }

    @GetMapping("/courses/{id}/reviews")
    public PageView<ReviewView> list(@PathVariable Long id, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return reviews.list(id, Paging.of(page, size));
    }

    @GetMapping("/reviews/{id}")
    public ReviewView get(@PathVariable Long id) {
        return reviews.get(id);
    }

    @PutMapping("/reviews/{id}")
    public ReviewView update(@PathVariable Long id, @Valid @RequestBody ReviewInput input) {
        return reviews.update(id, input);
    }

    @DeleteMapping("/reviews/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @RequestParam Long studentId) {
        reviews.delete(id, studentId);
    }

}

