package ru.mephi.orm.service;

import jakarta.persistence.EntityManager;
import jakarta.validation.Valid;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.data.domain.Pageable;
import ru.mephi.orm.dto.Requests.*;
import ru.mephi.orm.dto.Views;
import ru.mephi.orm.dto.Views.*;
import ru.mephi.orm.entity.*;
import ru.mephi.orm.entity.Module;
import ru.mephi.orm.repository.*;

@Service
@Validated
@Transactional
public class CourseService {
    private final Access access;
    private final CourseRepository courses;
    private final ModuleRepository modules;
    private final LessonRepository lessons;
    private final EntityManager em;

    public CourseService(Access access, CourseRepository courses, ModuleRepository modules, LessonRepository lessons, EntityManager em) {
        this.access = access; this.courses = courses; this.modules = modules; this.lessons = lessons; this.em = em;
    }
    public CourseView create(@Valid CourseInput input) {
        Course course = new Course();
        fill(course, input);
        return Views.of(courses.saveAndFlush(course));
    }
    public CourseView update(Long id, Long teacherId, @Valid CourseInput input) {
        Course course = access.require(Course.class, id);
        access.teacher(course, teacherId);
        fill(course, input); courses.flush();
        return Views.of(course);
    }
    private void fill(Course course, CourseInput input) {
        course.setTitle(input.title()); course.setDescription(input.description());
        course.setTeacher(access.role(input.teacherId(), Role.TEACHER));
        course.setCategory(access.require(Category.class, input.categoryId()));
        var tags = new HashSet<Tag>();
        input.tagIds().forEach(id -> tags.add(access.require(Tag.class, id)));
        course.setTags(tags);
    }
    @Transactional(readOnly = true)
    public PageView<CourseView> list(Pageable page) { return PageView.of(courses.findAll(page).map(Views::of)); }
    @Transactional(readOnly = true)
    public CourseDetails get(Long id) {
        Course course = access.require(Course.class, id);
        List<Module> ordered = em.createQuery("select m from Module m where m.course.id = :id order by m.orderIndex", Module.class).setParameter("id", id).getResultList();
        Map<Long, List<Lesson>> byModule = em.createQuery("select l from Lesson l where l.module.course.id = :id order by l.orderIndex", Lesson.class)
                .setParameter("id", id).getResultList().stream().collect(Collectors.groupingBy(l -> l.getModule().getId()));
        var details = ordered.stream().map(m -> new ModuleDetails(m.getId(), m.getTitle(), m.getOrderIndex(),
                byModule.getOrDefault(m.getId(), List.of()).stream().map(Views::of).toList())).toList();
        return new CourseDetails(course.getId(), course.getTitle(), course.getDescription(), course.getTeacher().getId(), course.getCategory().getId(),
                details, course.getTags().stream().sorted(java.util.Comparator.comparing(Tag::getId)).map(Views::of).toList());
    }
    public void delete(Long id, Long teacherId) {
        Course course = access.require(Course.class, id);
        access.teacher(course, teacherId);
        courses.delete(course); courses.flush();
    }
    public ModuleView addModule(Long courseId, @Valid ModuleInput input) {
        Course course = access.require(Course.class, courseId);
        access.teacher(course, input.teacherId());
        Module module = new Module(); module.setCourse(course); module.setTitle(input.title()); module.setOrderIndex(input.orderIndex());
        course.getModules().add(module);
        return Views.of(modules.saveAndFlush(module));
    }
    @Transactional(readOnly = true)
    public PageView<ModuleView> modules(Long courseId, Pageable page) {
        access.require(Course.class, courseId);
        return PageView.of(modules.findByCourseId(courseId, page).map(Views::of));
    }
    public ModuleView updateModule(Long id, @Valid ModuleInput input) {
        Module module = access.require(Module.class, id); access.teacher(module.getCourse(), input.teacherId());
        module.setTitle(input.title()); module.setOrderIndex(input.orderIndex()); modules.flush();
        return Views.of(module);
    }
    @Transactional(readOnly = true)
    public ModuleView module(Long id) { return Views.of(access.require(Module.class, id)); }
    public void deleteModule(Long id, Long teacherId) {
        Module module = access.require(Module.class, id); access.teacher(module.getCourse(), teacherId);
        module.getCourse().getModules().remove(module);
        modules.delete(module); modules.flush();
    }
    public LessonView addLesson(Long moduleId, @Valid LessonInput input) {
        Module module = access.require(Module.class, moduleId); access.teacher(module.getCourse(), input.teacherId());
        Lesson lesson = new Lesson(); lesson.setModule(module); fillLesson(lesson, input); module.getLessons().add(lesson);
        return Views.of(lessons.saveAndFlush(lesson));
    }
    @Transactional(readOnly = true)
    public PageView<LessonView> lessons(Long moduleId, Pageable page) {
        access.require(Module.class, moduleId);
        return PageView.of(lessons.findByModuleId(moduleId, page).map(Views::of));
    }
    public LessonView updateLesson(Long id, @Valid LessonInput input) {
        Lesson lesson = access.require(Lesson.class, id); access.teacher(lesson.getModule().getCourse(), input.teacherId());
        fillLesson(lesson, input); lessons.flush();
        return Views.of(lesson);
    }
    private void fillLesson(Lesson lesson, LessonInput input) {
        lesson.setTitle(input.title()); lesson.setContent(input.content()); lesson.setVideoUrl(input.videoUrl()); lesson.setOrderIndex(input.orderIndex());
    }
    @Transactional(readOnly = true)
    public LessonView lesson(Long id) { return Views.of(access.require(Lesson.class, id)); }
    public void deleteLesson(Long id, Long teacherId) {
        Lesson lesson = access.require(Lesson.class, id); access.teacher(lesson.getModule().getCourse(), teacherId);
        lesson.getModule().getLessons().remove(lesson);
        lessons.delete(lesson); lessons.flush();
    }
}

