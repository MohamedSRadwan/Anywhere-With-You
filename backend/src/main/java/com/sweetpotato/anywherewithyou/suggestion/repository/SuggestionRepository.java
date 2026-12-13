package com.sweetpotato.anywherewithyou.suggestion.repository;

import com.sweetpotato.anywherewithyou.suggestion.model.Suggestion;
import com.sweetpotato.anywherewithyou.suggestion.model.SuggestionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SuggestionRepository extends JpaRepository<Suggestion, Long> {

    Page<Suggestion> findAllByStatus(SuggestionStatus status, Pageable pageable);
}