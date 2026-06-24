package com.ticngo.ticngo.service;

import com.ticngo.ticngo.entity.Tag;
import com.ticngo.ticngo.repository.TagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class TagService {

    @Autowired
    private TagRepository tagRepository;

    public List<Tag> findAll() {
        return tagRepository.findAll();
    }

    public Tag findById(Long id) {
        return tagRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Tag introuvable : " + id));
    }

    public Tag save(Tag tag) {
        return tagRepository.save(tag);
    }

    public void delete(Long id) {
        tagRepository.deleteById(id);
    }

    public Tag findOrCreate(String label) {
        return tagRepository.findByLabelIgnoreCase(label.trim())
            .orElseGet(() -> {
                Tag t = new Tag();
                t.setLabel(label.trim());
                return tagRepository.save(t);
            });
    }
}
