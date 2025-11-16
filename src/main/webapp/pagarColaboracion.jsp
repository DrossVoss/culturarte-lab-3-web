<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<%
    HttpSession sesion = request.getSession(false);
    String rol = null;
    String usuario = null;

    if (sesion != null) {
        rol = (String) sesion.getAttribute("rol");
        usuario = (String) sesion.getAttribute("usuarioLogueado");
    }
%>

<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>💳 Colaboraciones - Culturarte</title>
        <style>
            body {
                margin: 0;
                font-family: 'Segoe UI', Arial, sans-serif;
                background: linear-gradient(135deg, #3498db, #2ecc71);
                min-height: 100vh;
                display: flex;
                flex-direction: column;
                align-items: center;
            }

            header {
                background: #2c3e50;
                color: white;
                padding: 15px 25px;
                display: flex;
                justify-content: space-between;
                align-items: center;
                width: 100%;
                box-sizing: border-box;
                box-shadow: 0 2px 10px rgba(0,0,0,0.3);
            }

            header h1 {
                margin: 0;
                font-size: 20px;
            }

            nav a {
                color: white;
                margin: 0 10px;
                text-decoration: none;
                font-weight: 500;
                transition: 0.3s;
            }

            nav a:hover {
                color: #2ecc71;
            }

            .container {
                background: #fff;
                padding: 30px 40px;
                border-radius: 14px;
                box-shadow: 0px 6px 18px rgba(0,0,0,0.2);
                width: 90%;
                max-width: 950px;
                margin-top: 70px;
                animation: fadeIn 0.5s ease;
            }

            h2 {
                text-align: center;
                color: #2c3e50;
                margin-bottom: 15px;
                font-size: 24px;
            }

            p {
                text-align: center;
                color: #555;
                font-size: 15px;
            }

            table {
                width: 100%;
                border-collapse: collapse;
                margin-top: 25px;
                font-size: 15px;
            }

            th, td {
                padding: 14px 12px;
                text-align: left;
            }

            th {
                background: #3498db;
                color: white;
                font-weight: 600;
                letter-spacing: 0.3px;
            }

            tr:nth-child(even) {
                background: #f4f6f7;
            }

            tr:hover {
                background: #eafaf1;
                cursor: pointer;
                transition: 0.3s;
            }

            td {
                color: #2c3e50;
            }

            .btn-pagar {
                background: #2ecc71;
                color: white;
                border: none;
                padding: 5px 10px;
                border-radius: 8px;
                font-weight: bold;
                text-decoration: none;
                transition: 0.3s;
                box-shadow: 0 3px 6px rgba(0,0,0,0.2);
                display: inline-block;
                transform: scale(0.8);
                margin-top: 6px;
                margin-left: -50px;
            }

            .btn-pagar:hover {
                background: #27ae60;
                transform: scale(1.05);
            }

            .badge {
                padding: 6px 12px;
                border-radius: 12px;
                font-weight: 600;
                font-size: 13px;
                display: inline-block;
            }

            .pagada {
                background: #2ecc71;
                color: white;
            }

            .pendiente {
                background: #e74c3c;
                color: white;
            }

            .alert {
                background: #2ecc71;
                color: white;
                padding: 12px;
                border-radius: 8px;
                margin-bottom: 15px;
                font-weight: 500;
                text-align: center;
                animation: slideIn 0.5s ease;
            }

            .no-colab {
                text-align: center;
                color: #555;
                font-size: 16px;
                margin-top: 30px;
            }

            @keyframes fadeIn {
                from {
                    opacity: 0;
                    transform: translateY(10px);
                }
                to {
                    opacity: 1;
                    transform: translateY(0);
                }
            }

            @keyframes slideIn {
                from {
                    opacity: 0;
                    transform: translateY(-10px);
                }
                to {
                    opacity: 1;
                    transform: translateY(0);
                }
            }
        </style>
    </head>
    <body>

        <header>
            <h1>🌐 Culturarte</h1>
            <nav>
                <a href="index.jsp">🏠 Inicio</a>

                <% if (usuario != null && !"visitante".equalsIgnoreCase(rol)) {%>
                <span style="margin-right:10px;">👤 <%= usuario%></span>
                <a href="logout">🚪 Cerrar Sesión</a>
                <% } else { %>
                <a href="altaPerfil.jsp">🆕 Crear Cuenta</a>
                <a href="inicioSesion.jsp">🔑 Iniciar Sesión</a>
                <% }%>
            </nav>
        </header>

        <div class="container">

            <c:if test="${param.mensaje eq 'ok'}">
                <div class="alert">✅ Pago registrado correctamente.</div>
            </c:if>

            <h2>💳 Mis colaboraciones</h2>
            <p>Podés ver todas tus colaboraciones y su estado de pago.</p>

            <c:choose>
                <c:when test="${empty colaboraciones}">
                    <div class="no-colab">
                        No realizaste colaboraciones todavía 👌<br>
                        <a href="consultaPropuestaServlet" style="color:#3498db; text-decoration:none; font-weight:bold;">Explorá nuevas propuestas</a>
                    </div>
                </c:when>

                <c:otherwise>
                    <table>
                        <tr>
                            <th>Propuesta</th>
                            <th>Fecha</th>
                            <th>Monto</th>
                            <th>Estado</th>
                            <th>Acción</th>
                        </tr>
                        <c:forEach var="c" items="${colaboraciones}">
                            <tr>
                                <td>${c.propuestaTitulo}</td>
                                <td>${c.fecha}</td>
                                <td>$${c.montoAportado}</td>
                                <td>
                                    <c:choose>
                                        <c:when test="${c.pagada}">
                                            <span class="badge pagada">🟢 Pagada</span>
                                            <br>
                                            <a class="btn-pagar" href="generarConstanciaServlet?id=${c.id}">
                                                📄 Descargar constancia
                                            </a>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge pendiente">🔴 Pendiente</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:if test="${!c.pagada}">
                                        <a class="btn-pagar" href="formPago.jsp?id=${c.id}&monto=${c.montoAportado}">
                                            💳 Pagar
                                        </a>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                    </table>
                </c:otherwise>
            </c:choose>
        </div>

    </body>
</html>
