package com.milsabores.reportes.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

import com.milsabores.reportes.dto.VentaDTO;

import java.util.List;
import java.util.ArrayList;

@Service
public class VentaClientService {
    
    @Value("${ventas.service.url}")
    private String ventasServiceUrl;
    
    private RestTemplate restTemplate = new RestTemplate();
    
    public List<VentaDTO> obtenerTodasLasVentas() {
        try {
            String url = ventasServiceUrl + "/api/v1/ventas";
            ResponseEntity<List<VentaDTO>> response = restTemplate.exchange(
                url, 
                HttpMethod.GET, 
                null, 
                new ParameterizedTypeReference<List<VentaDTO>>() {}
            );
            return response.getBody();
        } catch (Exception e) {
            // En caso de error, devolver lista vacía para no romper los reportes
            System.out.println("Error al obtener ventas: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}