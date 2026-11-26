package ru.mephi.orm.service;

import java.time.Clock;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.data.domain.Pageable;
import ru.mephi.orm.dto.Requests.ReviewInput;
import ru.mephi.orm.dto.Views;
import ru.mephi.orm.dto.Views.*;
import ru.mephi.orm.entity.*;
import ru.mephi.orm.repository.CourseReviewRepository;

@Service
@Validated
@Transactional
public class ReviewService {
    private final Access access;
    private final CourseReviewRepository reviews;
    private final Clock clock;
    public ReviewService(Access access, CourseReviewRepository reviews, Clock clock) {
        this.access = access; this.reviews = reviews; this.clock = clock;
    }
    public ReviewView create(Long courseId, @Valid ReviewInput input) {
        Course course = access.require(Course.class, courseId);
        User student = access.student(course, input.studentId());
        CourseReview review = new CourseReview(); review.setCourse(course); review.setStudent(student);
        review.setCreatedAt(clock.instant()); review.setRating(input.rating()); review.setComment(input.comment());
        return Views.of(reviews.saveAndFlush(review));
    }
    public ReviewView update(Long id, @Valid ReviewInput input) {
        CourseReview review = access.require(CourseReview.class, id); owner(review, input.studentId());
        review.setRating(input.rating()); review.setComment(input.comment()); reviews.flush();
        return Views.of(review);
    }
    private void owner(CourseReview review, Long studentId) {
        if (!review.getStudent().getId().equals(studentId)) throw new DomainException(DomainException.Kind.FORBIDDEN, "Only the review's author may change it");
    }
    @Transactional(readOnly = true)
    public ReviewView get(Long id) { return Views.of(access.require(CourseReview.class, id)); }
    @Transactional(readOnly = true)
    public PageView<ReviewView> list(Long courseId, Pageable page) {
        access.require(Course.class, courseId); return PageView.of(reviews.findByCourseId(courseId, page).map(Views::of));
    }
    public void delete(Long id, Long studentId) {
        CourseReview review = access.require(CourseReview.class, id); owner(review, studentId); reviews.delete(review);
    }
}

