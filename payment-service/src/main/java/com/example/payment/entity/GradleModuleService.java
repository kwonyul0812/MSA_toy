package com.example.payment.entity;

import com.example.payment.controller.dto.GradleModuleUpdateReq;
import io.undertow.util.BadRequestException;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GradleModuleService {
    private final GradleModuleRepository gradleModuleRepository;

    @SneakyThrows
    public GradleModule getSingleModuleById(String id){
        return gradleModuleRepository.findById(id).orElseThrow(BadRequestException::new);
    }

    public String saveGradleModule(GradleModule module){
        return gradleModuleRepository.save(module).getId();
    }

    @SneakyThrows
    public String updateGradleModule(GradleModuleUpdateReq req){
        GradleModule found = gradleModuleRepository.findById(req.getId()).orElseThrow(BadRequestException::new);
        found.update(req);
        return gradleModuleRepository.save(found).getId();
    }

    public void removeGradleModule(String id){
        gradleModuleRepository.deleteById(id);
    }
}
