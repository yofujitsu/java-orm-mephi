package ru.mephi.orm.web;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import ru.mephi.orm.dto.Requests.*;
import ru.mephi.orm.dto.Views.*;
import ru.mephi.orm.service.PeopleService;

@RestController
@RequestMapping("/api")
public class PeopleController {
    private final PeopleService people;
    public PeopleController(PeopleService people) { this.people = people; }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public UserView create(@Valid @RequestBody UserInput input) {
        return people.create(input);
    }

    @GetMapping("/users")
    public PageView<UserView> list(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return people.list(Paging.of(page, size));
    }

    @GetMapping("/users/{id}")
    public UserView get(@PathVariable Long id) {
        return people.get(id);
    }

    @PutMapping("/users/{id}")
    public UserView update(@PathVariable Long id, @Valid @RequestBody UserInput input) {
        return people.update(id, input);
    }

    @DeleteMapping("/users/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        people.delete(id);
    }

    @PutMapping("/users/{id}/profile")
    public ProfileView putProfile(@PathVariable Long id, @Valid @RequestBody ProfileInput input) {
        return people.putProfile(id, input);
    }

    @GetMapping("/users/{id}/profile")
    public ProfileView profile(@PathVariable Long id) {
        return people.getProfile(id);
    }

    @DeleteMapping("/users/{id}/profile")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProfile(@PathVariable Long id) {
        people.deleteProfile(id);
    }

}

