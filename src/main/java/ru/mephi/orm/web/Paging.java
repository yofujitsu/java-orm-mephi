package ru.mephi.orm.web;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

final class Paging {
    private Paging() {}
    static PageRequest of(int page, int size) {
        if (page < 0 || size < 1 || size > 100) throw new IllegalArgumentException("page must be >= 0 and size between 1 and 100");
        return PageRequest.of(page, size, Sort.by("id"));
    }
}

