package com.example.demo.dto;

import java.util.List;

public class VentaRequestDTO {
    private Long clienteId;
    private Long usuarioId; // por simplicidad lo mandaremos desde el front
    private List<DetalleVentaDTO> detalles;

    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    public List<DetalleVentaDTO> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleVentaDTO> detalles) { this.detalles = detalles; }
}
