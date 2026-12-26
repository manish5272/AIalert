package com.aialert.service;

import com.aialert.model.KnownFace;
import com.aialert.repository.KnownFaceRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class FaceService {
    private final KnownFaceRepository faces;

    public FaceService(KnownFaceRepository faces) {
        this.faces = faces;
    }

    public List<KnownFace> list() {
        return faces.findAll();
    }

    public KnownFace add(String name, List<Double> embedding) {
        return faces.save(new KnownFace(name, embedding.toString()));
    }

    public void delete(Long id) {
        faces.deleteById(id);
    }
}