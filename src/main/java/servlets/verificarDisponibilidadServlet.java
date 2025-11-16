/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package servlets;

import clienteWS.IctrlServicio;
import clienteWS.IctrlServicioService;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 *
 * @author Juanpi
 */
@WebServlet(name = "verificarDisponibilidadServlet", urlPatterns = {"/verificarDisponibilidadServlet"})
public class verificarDisponibilidadServlet extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");

    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);

        String campo = request.getParameter("campo"); // "nickname" o "email"
        String valor = request.getParameter("valor");

        response.setContentType("application/json;charset=UTF-8");

        IctrlServicioService service = new IctrlServicioService();
        IctrlServicio port = service.getIctrlServicioPort();

        boolean disponible = true;

        try {
            if ("nickname".equalsIgnoreCase(campo)) {
                disponible = !port.existeUsuarioNickname(valor); // webmethod boolean existeUsuarioNickname(String)
            } else if ("email".equalsIgnoreCase(campo)) {
                disponible = !port.existeUsuarioEmail(valor); // webmethod boolean existeUsuarioEmail(String)
            }
        } catch (Exception e) {
            e.printStackTrace();
            disponible = false;
        }

        try (PrintWriter out = response.getWriter()) {
            out.print("{\"disponible\": " + disponible + "}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);

    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
