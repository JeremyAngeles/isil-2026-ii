package com.isil.edu.pe.spedidos.controller;

import com.isil.edu.pe.spedidos.client.reportes.dto.EstadisticasRevisionesResponse;
import com.isil.edu.pe.spedidos.exception.PedidoException;
import com.isil.edu.pe.spedidos.service.PedidoRemotoService;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/supervision/pedidos")
public class SupervisionPedidoController {

    private static final Logger log =
            LoggerFactory.getLogger(SupervisionPedidoController.class);

    private final PedidoRemotoService pedidoService;

    public SupervisionPedidoController(PedidoRemotoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public String listar(
            @RequestParam(name = "estado", defaultValue = "PENDIENTE") String estado,
            Model model,
            HttpServletResponse response,
            Authentication authentication) {

        String estadoNormalizado =
                estado == null ? "" : estado.trim().toUpperCase();

        if (estadoNormalizado.isEmpty()) {
            estadoNormalizado = "TODOS";
        }

        if (!estadoNormalizado.equals("PENDIENTE")
                && !estadoNormalizado.equals("REVISADO")
                && !estadoNormalizado.equals("TODOS")) {

            response.setStatus(HttpStatus.BAD_REQUEST.value());
            model.addAttribute("error", "El estado seleccionado no es válido.");
            return "error";
        }

        try {
            String filtro = estadoNormalizado.equals("TODOS")
                    ? null
                    : estadoNormalizado;

            model.addAttribute(
                    "revisiones",
                    pedidoService.listarRevisiones(filtro)
            );

            EstadisticasRevisionesResponse estadisticas =
                    pedidoService.obtenerEstadisticasRevisiones();

            model.addAttribute("estadisticas", estadisticas);
            model.addAttribute("estadoSeleccionado", estadoNormalizado);

            boolean puedeRevisar = authentication != null
                    && authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_OPERADOR"));

            model.addAttribute("puedeRevisar", puedeRevisar);

            return "supervision-pedidos";

        } catch (RuntimeException e) {
            log.error("Error al consultar la supervisión de pedidos.", e);

            response.setStatus(HttpStatus.SERVICE_UNAVAILABLE.value());
            model.addAttribute(
                    "error",
                    "No fue posible consultar la información de supervisión. "
                            + "Verifique que los servicios estén disponibles."
            );

            return "error";
        }
    }

    @PostMapping("/{id}/revisar")
    public String registrarRevision(
            @PathVariable("id") Long pedidoId,
            @RequestParam("observacion") String observacion,
            RedirectAttributes redirectAttributes) {

        try {
            pedidoService.registrarRevision(pedidoId, observacion);

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La revisión del pedido " + pedidoId
                            + " se registró correctamente."
            );

        } catch (PedidoException e) {
            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage()
            );

        } catch (RuntimeException e) {
            log.error(
                    "Error al registrar la revisión del pedido {}.",
                    pedidoId,
                    e
            );

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    "No fue posible registrar la revisión. "
                            + "Verifique que los servicios estén disponibles."
            );
        }

        return "redirect:/supervision/pedidos";
    }
}
