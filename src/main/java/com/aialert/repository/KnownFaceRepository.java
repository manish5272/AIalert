package com.aialert.repository;

import com.aialert.model.KnownFace;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KnownFaceRepository extends JpaRepository<KnownFace,Long>{

}
