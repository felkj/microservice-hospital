package com.gft.ms_clinica.domain.service.client;

import com.gft.ms_clinica.domain.dto.request.DoencaDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

@Component
@FeignClient(name = "doenca-api", url = "http://ms-doencas:8085/api/doencas")
public interface DoencaSintomaClient {

    @GetMapping
    List<DoencaDTO> buscarTodos(@RequestHeader("Authorization") String token);

    @GetMapping("/busca/{nome}")
    DoencaDTO buscarNome(@RequestHeader String nome, @RequestHeader("Authorization") String token);

}
