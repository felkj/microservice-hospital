package com.gft.ms_exames_consultas.domain.service.client;

import com.gft.ms_exames_consultas.domain.dto.request.ExameDTO;
import com.gft.ms_exames_consultas.domain.dto.response.MessageResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;



@Component
@FeignClient(name = "Centro-cirurgico-laboratorio-de-exames", url = "http://ms-exames:8082/api/exames")
public interface CCLabExameClient {

    @PostMapping("/salvar")
    MessageResponse salvarExame(@RequestBody ExameDTO dto, @RequestHeader(HttpHeaders.AUTHORIZATION)String token);

}
