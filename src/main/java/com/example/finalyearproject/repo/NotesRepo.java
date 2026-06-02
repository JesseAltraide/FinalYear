package com.example.finalyearproject.repo;

import com.example.finalyearproject.model.Notes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NotesRepo extends JpaRepository<Notes, Integer> {



}
