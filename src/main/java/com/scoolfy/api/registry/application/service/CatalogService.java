package com.scoolfy.api.registry.application.service;

import com.scoolfy.api.registry.application.port.in.GetCatalogIncoming;
import com.scoolfy.api.registry.persistence.repository.GradeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CatalogService implements GetCatalogIncoming {

    private final GradeRepository gradeRepository;

    @Override
    public List<String> getGrades() {
        return gradeRepository.findDistinctGradeUnits();
    }

    @Override
    public List<String> getGroups() {
        return gradeRepository.findDistinctGroupUnits();
    }
}
