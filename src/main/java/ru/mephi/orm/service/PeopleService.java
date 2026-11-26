package ru.mephi.orm.service;

import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.data.domain.Pageable;
import ru.mephi.orm.dto.Requests.*;
import ru.mephi.orm.dto.Views;
import ru.mephi.orm.dto.Views.*;
import ru.mephi.orm.entity.*;
import ru.mephi.orm.repository.*;
import java.util.Locale;

@Service
@Validated
@Transactional
public class PeopleService {
    private final Access access;
    private final UserRepository users;
    private final ProfileRepository profiles;

    public PeopleService(Access access, UserRepository users, ProfileRepository profiles) {
        this.access = access; this.users = users; this.profiles = profiles;
    }
    public UserView create(@Valid UserInput input) {
        User user = new User();
        fill(user, input);
        return Views.of(users.saveAndFlush(user));
    }
    public UserView update(Long id, @Valid UserInput input) {
        User user = access.require(User.class, id);
        if (user.getRole() != input.role()) throw new IllegalArgumentException("Role cannot be changed; create a separate user");
        fill(user, input);
        users.flush();
        return Views.of(user);
    }
    private void fill(User user, UserInput input) {
        user.setName(input.name().strip());
        user.setEmail(input.email().strip().toLowerCase(Locale.ROOT));
        user.setRole(input.role());
    }
    @Transactional(readOnly = true)
    public UserView get(Long id) { return Views.of(access.require(User.class, id)); }
    @Transactional(readOnly = true)
    public PageView<UserView> list(Pageable page) { return PageView.of(users.findAll(page).map(Views::of)); }
    public void delete(Long id) {
        User user = access.require(User.class, id);
        profiles.findByUserId(id).ifPresent(profiles::delete);
        users.delete(user);
        users.flush();
    }
    public ProfileView putProfile(Long userId, @Valid ProfileInput input) {
        User user = access.require(User.class, userId);
        Profile profile = profiles.findByUserId(userId).orElseGet(Profile::new);
        profile.setUser(user); profile.setBio(input.bio()); profile.setAvatarUrl(input.avatarUrl());
        return Views.of(profiles.saveAndFlush(profile));
    }
    @Transactional(readOnly = true)
    public ProfileView getProfile(Long userId) {
        access.require(User.class, userId);
        return Views.of(profiles.findByUserId(userId).orElseThrow(() -> new DomainException(DomainException.Kind.NOT_FOUND, "Profile not found")));
    }
    public void deleteProfile(Long userId) {
        Profile profile = profiles.findByUserId(userId).orElseThrow(() -> new DomainException(DomainException.Kind.NOT_FOUND, "Profile not found"));
        profiles.delete(profile);
    }
}

