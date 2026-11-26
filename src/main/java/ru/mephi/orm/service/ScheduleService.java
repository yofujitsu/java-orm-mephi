package ru.mephi.orm.service;

import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.data.domain.Pageable;
import ru.mephi.orm.dto.Requests.SessionInput;
import ru.mephi.orm.dto.Views;
import ru.mephi.orm.dto.Views.*;
import ru.mephi.orm.entity.*;
import ru.mephi.orm.repository.LessonSessionRepository;

@Service
@Validated
@Transactional
public class ScheduleService {
    private final Access access;
    private final LessonSessionRepository sessions;
    public ScheduleService(Access access, LessonSessionRepository sessions) { this.access = access; this.sessions = sessions; }
    public SessionView create(Long lessonId, @Valid SessionInput input) {
        Lesson lesson = access.require(Lesson.class, lessonId); access.teacher(lesson.getModule().getCourse(), input.teacherId());
        LessonSession session = new LessonSession(); session.setLesson(lesson); fill(session, input); lesson.getSessions().add(session);
        return Views.of(sessions.saveAndFlush(session));
    }
    public SessionView update(Long id, @Valid SessionInput input) {
        LessonSession session = access.require(LessonSession.class, id); access.teacher(session.getLesson().getModule().getCourse(), input.teacherId());
        fill(session, input); sessions.flush(); return Views.of(session);
    }
    private void fill(LessonSession session, SessionInput input) {
        if (!input.endsAt().isAfter(input.startsAt())) throw new IllegalArgumentException("End must be after start");
        session.setStartsAt(input.startsAt()); session.setEndsAt(input.endsAt()); session.setMeetingUrl(input.meetingUrl());
    }
    @Transactional(readOnly = true)
    public SessionView get(Long id) { return Views.of(access.require(LessonSession.class, id)); }
    @Transactional(readOnly = true)
    public PageView<SessionView> list(Long lessonId, Pageable page) {
        access.require(Lesson.class, lessonId); return PageView.of(sessions.findByLessonId(lessonId, page).map(Views::of));
    }
    public void delete(Long id, Long teacherId) {
        LessonSession session = access.require(LessonSession.class, id); access.teacher(session.getLesson().getModule().getCourse(), teacherId);
        session.getLesson().getSessions().remove(session); sessions.delete(session); sessions.flush();
    }
}

