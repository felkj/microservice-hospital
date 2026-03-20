package com.gft.ms_clinica.domain.service.client;

import com.gft.ms_clinica.domain.dto.request.ProcedimentoCreateDTO;
import feign.Response;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@Component
@FeignClient(name = "Centro-cirurgico", url = "http://ms-exames:8082/api/procedimentos")
public interface CentroCirurgicoClient {

    @PostMapping("/criar")
    Response criarProcedimento(@RequestBody ProcedimentoCreateDTO dto, @RequestHeader("Authorization")String token);

}
