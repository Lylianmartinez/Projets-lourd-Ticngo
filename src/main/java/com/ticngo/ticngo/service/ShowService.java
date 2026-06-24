package com.ticngo.ticngo.service;

import com.ticngo.ticngo.dto.ShowForm;
import com.ticngo.ticngo.entity.Show;
import com.ticngo.ticngo.entity.Tag;
import com.ticngo.ticngo.repository.ShowRepository;
import com.ticngo.ticngo.repository.TagRepository;
import com.ticngo.ticngo.repository.VenueRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ShowService {

    @Autowired
    private ShowRepository showRepository;
    @Autowired
    private VenueRepository venueRepository;
    @Autowired
    private TagRepository tagRepository;

    @Transactional(readOnly = true)
    public List<Show> findAll() {
        return showRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Show findById(Long id) {
        return showRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Spectacle introuvable : " + id));
    }

    @Transactional
    public Show saveFromForm(ShowForm form) {
        Show show = (form.getId() != null)
            ? showRepository.findById(form.getId()).orElse(new Show())
            : new Show();

        show.setTitle(form.getTitle());
        show.setPosterUrl(form.getPosterUrl());
        show.setDurationMinutes(form.getDurationMinutes());
        show.setShortDescription(form.getShortDescription());
        show.setLongDescription(form.getLongDescription());
        show.setLanguage(form.getLanguage());
        show.setMinAge(form.getMinAge());

        if (form.getVenueId() != null) {
            show.setVenue(venueRepository.findById(form.getVenueId()).orElse(null));
        } else {
            show.setVenue(null);
        }

        Set<Tag> tags = new HashSet<>();
        if (form.getTagIds() != null) {
            form.getTagIds().forEach(tid ->
                tagRepository.findById(tid).ifPresent(tags::add));
        }
        show.setTags(tags);

        List<String> photos = List.of();
        if (form.getPhotoUrlsText() != null && !form.getPhotoUrlsText().isBlank()) {
            photos = Arrays.stream(form.getPhotoUrlsText().split("\\r?\\n"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
        }
        show.setPhotoUrls(photos);

        return showRepository.save(show);
    }

    public ShowForm toForm(Show show) {
        ShowForm form = new ShowForm();
        form.setId(show.getId());
        form.setTitle(show.getTitle());
        form.setPosterUrl(show.getPosterUrl());
        form.setDurationMinutes(show.getDurationMinutes());
        form.setShortDescription(show.getShortDescription());
        form.setLongDescription(show.getLongDescription());
        form.setLanguage(show.getLanguage());
        form.setMinAge(show.getMinAge());
        if (show.getVenue() != null) form.setVenueId(show.getVenue().getId());
        form.setTagIds(show.getTags().stream().map(Tag::getId).collect(Collectors.toList()));
        form.setPhotoUrlsText(String.join("\n", show.getPhotoUrls()));
        return form;
    }

    public void delete(Long id) {
        showRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<Show> search(String title) {
        if (title == null || title.isBlank()) return findAll();
        return showRepository.findByTitleContainingIgnoreCase(title);
    }
}
