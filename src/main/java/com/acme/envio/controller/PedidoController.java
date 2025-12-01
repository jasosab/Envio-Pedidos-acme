package com.acme.envio.controller;

import com.acme.envio.dto.EnviarPedidoDTO;
import com.acme.envio.dto.EnviarPedidoRequest;
import com.acme.envio.dto.EnviarPedidoRespuesta;
import com.acme.envio.dto.EnviarPedidoRespuestaDTO;
import com.acme.envio.service.EnvioPedidoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final EnvioPedidoService envioPedidoService;

    public PedidoController(EnvioPedidoService envioPedidoService) {
        this.envioPedidoService = envioPedidoService;
    }

    @PostMapping("/enviar")
    public ResponseEntity<EnviarPedidoRespuesta> enviarPedido(@RequestBody EnviarPedidoRequest request) {
        EnviarPedidoDTO dto = request.getEnviarPedido();
        EnviarPedidoRespuestaDTO respuestaDTO = envioPedidoService.enviarPedido(dto);

        EnviarPedidoRespuesta respuesta = new EnviarPedidoRespuesta();
        respuesta.setEnviarPedidoRespuesta(respuestaDTO);

        return ResponseEntity.ok(respuesta);
    }
}