package com.aialert.controller;


import com.aialert.model.KnownFace;
import com.aialert.service.FaceService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/faces")
public class FaceController {


    record FaceRequest(
            @NotBlank String name,
            @NotNull @Size(min = 128, max = 128) List<@NotNull Double> embedding) {

    }

    private final FaceService faces;


    public FaceController(FaceService faces)
    {
        this.faces = faces;
    }

    @GetMapping
    public List<KnownFace> list()
    {
        return faces.list();
    }

    @PostMapping
    public KnownFace add(@Valid @RequestBody FaceRequest request) {
        return faces.add(request.name(), request.embedding());

    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id)
    {
        faces.delete(id);
    }

}

