package com.acme.envio.service;

import com.acme.envio.dto.EnviarPedidoDTO;
import com.acme.envio.dto.EnviarPedidoRespuestaDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;

@Service
public class EnvioPedidoService {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${acme.pedidos.soap-endpoint}")
    private String soapEndpoint;

    public EnviarPedidoRespuestaDTO enviarPedido(EnviarPedidoDTO dto) {
        String xmlRequest = buildSoapRequest(dto);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_XML);
        HttpEntity<String> entity = new HttpEntity<>(xmlRequest, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(soapEndpoint, entity, String.class);
        String xmlResponse = response.getBody();

        return parseSoapResponse(xmlResponse);
    }

    private String buildSoapRequest(EnviarPedidoDTO dto) {
        StringBuilder sb = new StringBuilder();
        sb.append("<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:env=\"http://WSDLs/EnvioPedidos/EnvioPedidosAcme\">");
        sb.append("<soapenv:Header/>");
        sb.append("<soapenv:Body>");
        sb.append("<env:EnvioPedidoAcme>");
        sb.append("<EnvioPedidoRequest>");
        sb.append(tag("pedido", dto.getNumPedido()));
        sb.append(tag("Cantidad", dto.getCantidadPedido()));
        sb.append(tag("EAN", dto.getCodigoEAN()));
        sb.append(tag("Producto", dto.getNombreProducto()));
        sb.append(tag("Cedula", dto.getNumDocumento()));
        sb.append(tag("Direccion", dto.getDireccion()));
        sb.append("</EnvioPedidoRequest>");
        sb.append("</env:EnvioPedidoAcme>");
        sb.append("</soapenv:Body>");
        sb.append("</soapenv:Envelope>");
        return sb.toString();
    }

    private String tag(String name, String value) {
        if (value == null) value = "";
        return "<" + name + ">" + value + "</" + name + ">";
    }

    private EnviarPedidoRespuestaDTO parseSoapResponse(String xml) {
        EnviarPedidoRespuestaDTO dto = new EnviarPedidoRespuestaDTO();
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(xml)));

            String codigo = getTagValue(document, "Codigo");
            String mensaje = getTagValue(document, "Mensaje");

            dto.setCodigoEnvio(codigo);
            dto.setEstado(mensaje);
        } catch (Exception e) {
            throw new RuntimeException("Error procesando respuesta SOAP", e);
        }
        return dto;
    }

    private String getTagValue(Document document, String tagName) {
        NodeList list = document.getElementsByTagName(tagName);
        if (list.getLength() > 0 && list.item(0).getFirstChild() != null) {
            return list.item(0).getFirstChild().getNodeValue();
        }
        return null;
    }
}