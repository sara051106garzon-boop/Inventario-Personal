package com.inventariopersonal.web;

import com.inventariopersonal.dao.PersonaDAO;
import com.inventariopersonal.model.Persona;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Sirve la foto de una persona desde la base de datos.
 * Se llama desde la vista así: /foto?id=1
 */
public class FotoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final PersonaDAO personaDAO = new PersonaDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String parametroId = request.getParameter("id");
        if (parametroId == null || parametroId.isBlank()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {
            Long id = Long.valueOf(parametroId);
            Persona persona = personaDAO.buscarPorId(id);

            if (persona == null || persona.getFoto() == null || persona.getFoto().length == 0) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            String tipo = persona.getFotoTipo();
            response.setContentType(tipo == null || tipo.isBlank() ? "image/jpeg" : tipo);
            // Evita que el navegador muestre una foto vieja en caché después de editarla.
            response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
            response.setHeader("Pragma", "no-cache");
            response.setDateHeader("Expires", 0);
            response.setContentLength(persona.getFoto().length);
            response.getOutputStream().write(persona.getFoto());
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }
}
