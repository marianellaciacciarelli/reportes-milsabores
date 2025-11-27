package com.milsabores.reportes.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

import com.milsabores.reportes.dto.ProductoDTO;

import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;

@Service
public class ProductoClientService {
    
    @Value("${productos.service.url:http://localhost:8080}")
    private String productosServiceUrl;
    
    private final RestTemplate restTemplate;
    
    public ProductoClientService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
    
    public List<ProductoDTO> obtenerTodosLosProductos() {
        try {
            String url = productosServiceUrl + "/api/productos";
            ResponseEntity<List<ProductoDTO>> response = restTemplate.exchange(
                url, 
                HttpMethod.GET, 
                null, 
                new ParameterizedTypeReference<List<ProductoDTO>>() {}
            );
            return response.getBody();
        } catch (Exception e) {
            // En caso de error, simular datos para desarrollo
            System.out.println("Error al obtener productos, usando datos simulados: " + e.getMessage());
            return obtenerProductosSimulados();
        }
    }
    
    private List<ProductoDTO> obtenerProductosSimulados() {
        List<ProductoDTO> productos = new ArrayList<>();
        
        for (int i = 1; i <= 10; i++) {
            ProductoDTO producto = new ProductoDTO();
            producto.setId((long) i);
            producto.setNombre("Producto " + i);
            producto.setDescripcion("Descripción del producto " + i);
            producto.setPrecio(BigDecimal.valueOf(1000 + (i * 100)));
            producto.setStock(i % 2 == 0 ? 2 : 10); // Algunos con stock crítico
            producto.setImagen("/img/producto" + i + ".jpg");
            producto.setCategoriaId(1L);
            producto.setCategoriaNombre("Categoría Test");
            productos.add(producto);
        }
        
        return productos;
    }
}