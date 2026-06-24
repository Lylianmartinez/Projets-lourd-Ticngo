package com.ticngo.ticngo.service;

import com.ticngo.ticngo.dto.SessionForm;
import com.ticngo.ticngo.entity.Session;
import com.ticngo.ticngo.entity.Show;
import com.ticngo.ticngo.repository.SessionRepository;
import com.ticngo.ticngo.repository.ShowRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class SessionService {

    @Autowired
    private SessionRepository sessionRepository;
    @Autowired
    private ShowRepository showRepository;

    public List<Session> findAll() {
        return sessionRepository.findAll();
    }

    public Session findById(Long id) {
        return sessionRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Séance introuvable : " + id));
    }

    @Transactional
    public Session saveFromForm(SessionForm form) {
        Session session = (form.getId() != null)
            ? sessionRepository.findById(form.getId()).orElse(new Session())
            : new Session();

        Show show = showRepository.findById(form.getShowId())
            .orElseThrow(() -> new NoSuchElementException("Spectacle introuvable"));

        session.setShow(show);
        session.setDateTime(form.getDateTime());
        session.setTotalSeats(form.getTotalSeats());

        // Sur création, availableSeats = totalSeats
        if (form.getId() == null) {
            session.setAvailableSeats(form.getTotalSeats());
        } else {
            session.setAvailableSeats(form.getAvailableSeats());
        }

        return sessionRepository.save(session);
    }

    public SessionForm toForm(Session session) {
        SessionForm form = new SessionForm();
        form.setId(session.getId());
        form.setShowId(session.getShow().getId());
        form.setDateTime(session.getDateTime());
        form.setTotalSeats(session.getTotalSeats());
        form.setAvailableSeats(session.getAvailableSeats());
        return form;
    }

    public void delete(Long id) {
        sessionRepository.deleteById(id);
    }

    public List<Session> findByShow(Long showId) {
        return sessionRepository.findByShowIdOrderByDateTimeAsc(showId);
    }
}
