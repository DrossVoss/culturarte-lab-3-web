/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package servlets;

import clienteWS.ColaboradorDTO;
import clienteWS.IctrlServicio;
import clienteWS.IctrlServicioService;
import clienteWS.ProponenteDTO;
import clienteWS.Usuario;
import clienteWS.UsuarioDTO;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 *
 * @author Juanpi
 */
@WebServlet(name = "consultaFamososServlet", urlPatterns = {"/consultaFamososServlet"})
public class consultaFamososServlet extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");

    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        //processRequest(request, response);

        // Crear cliente WS
        System.setProperty("file.encoding", "UTF-8");
        IctrlServicioService service = new IctrlServicioService();
        IctrlServicio port = service.getIctrlServicioPort();

        try {
            // Obtener listas desde el WS
            List<ProponenteDTO> proponentes = port.listarProponentesDTO();
            List<ColaboradorDTO> colaboradores = port.listarColaboradoresDTO();

            List<UsuarioDTO> usuarios = new ArrayList<>();

            usuarios.addAll(proponentes);
            usuarios.addAll(colaboradores);

            //ordenar
            usuarios.sort((u1, u2) -> {
                int seguidores1 = (u1.getSeguidores() == null) ? 0 : u1.getSeguidores().size();
                int seguidores2 = (u2.getSeguidores() == null) ? 0 : u2.getSeguidores().size();
                return Integer.compare(seguidores2, seguidores1); // descendente
            });

            // Pasar los resultados a la JSP
            request.setAttribute("usuarios", usuarios);
            request.getRequestDispatcher("consultaFamosos.jsp").forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("errorMensaje", "Error al consultar usuarios: " + e.getMessage());
            response.setContentType("text/plain;charset=UTF-8");
            response.getWriter().println("Error al consultar usuario: " + e.getMessage());
            return;
        }

    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        //processRequest(request, response);

    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
