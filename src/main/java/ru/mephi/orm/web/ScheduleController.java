package ru.mephi.orm.web;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import ru.mephi.orm.dto.Requests.*;
import ru.mephi.orm.dto.Views.*;
import ru.mephi.orm.service.ScheduleService;

@RestController
@RequestMapping("/api")
public class ScheduleController {
    private final ScheduleService schedule;
    public ScheduleController(ScheduleService schedule) { this.schedule = schedule; }

    @PostMapping("/lessons/{id}/sessions")
    @ResponseStatus(HttpStatus.CREATED)
    public SessionView create(@PathVariable Long id, @Valid @RequestBody SessionInput input) {
        return schedule.create(id, input);
    }

    @GetMapping("/lessons/{id}/sessions")
    public PageView<SessionView> list(@PathVariable Long id, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return schedule.list(id, Paging.of(page, size));
    }

    @GetMapping("/sessions/{id}")
    public SessionView get(@PathVariable Long id) {
        return schedule.get(id);
    }

    @PutMapping("/sessions/{id}")
    public SessionView update(@PathVariable Long id, @Valid @RequestBody SessionInput input) {
        return schedule.update(id, input);
    }

    @DeleteMapping("/sessions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @RequestParam Long teacherId) {
        schedule.delete(id, teacherId);
    }

}

