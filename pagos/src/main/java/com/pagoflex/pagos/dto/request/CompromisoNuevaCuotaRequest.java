package com.pagoflex.pagos.dto.request;

import java.time.LocalDate;

/**
 * Cuerpo de POST /api/compromisos para crear la cuota siguiente de un
 * compromiso recien pagado. Mismos campos que CompromisoRegistroRequest.
 */
public class CompromisoNuevaCuotaRequest {

    private Long idUsuarioFinal;
    private Long idEmpresa;
    private String concepto;
    private Short numeroCuota;
    private Short totalCuotas;
    private Integer monto;
    private LocalDate fechaVencimiento;

    public Long getIdUsuarioFinal() { return idUsuarioFinal; }
    public void setIdUsuarioFinal(Long idUsuarioFinal) { this.idUsuarioFinal = idUsuarioFinal; }

    public Long getIdEmpresa() { return idEmpresa; }
    public void setIdEmpresa(Long idEmpresa) { this.idEmpresa = idEmpresa; }

    public String getConcepto() { return concepto; }
    public void setConcepto(String concepto) { this.concepto = concepto; }

    public Short getNumeroCuota() { return numeroCuota; }
    public void setNumeroCuota(Short numeroCuota) { this.numeroCuota = numeroCuota; }

    public Short getTotalCuotas() { return totalCuotas; }
    public void setTotalCuotas(Short totalCuotas) { this.totalCuotas = totalCuotas; }

    public Integer getMonto() { return monto; }
    public void setMonto(Integer monto) { this.monto = monto; }

    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDate fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }
}