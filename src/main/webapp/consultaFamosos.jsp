<%-- 
    Document   : consultaFamosos
    Created on : 10 Nov 2025, 22:13:29
    Author     : Juanpi
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>🏆 Ranking de Usuarios - Culturarte</title>
    <style>
        body {
            margin: 0;
            font-family: 'Segoe UI', Arial, sans-serif;
            background: linear-gradient(135deg, #3498db, #2ecc71);
            min-height: 100vh;
            display: flex;
            justify-content: center;
            align-items: flex-start;
            padding: 40px;
        }

        header {
            background:#2c3e50;
            color:white;
            padding:15px 25px;
            display:flex;
            justify-content:space-between;
            align-items:center;
            position: fixed;
            top: 0;
            left: 0;
            right: 0;
            z-index: 100;
        }

        header h1 {
            margin:0;
            font-size:20px;
        }

        nav a {
            color:white;
            margin:0 10px;
            text-decoration:none;
        }

        nav a:hover {
            text-decoration:underline;
        }

        .container {
            background:#fff;
            padding:30px;
            border-radius:12px;
            box-shadow:0px 6px 15px rgba(0,0,0,0.2);
            width:90%;
            max-width:900px;
            margin-top:100px;
            text-align: center;
        }

        h2 {
            color:#2c3e50;
            margin-bottom:20px;
        }

        table {
            width:100%;
            border-collapse:collapse;
            margin-top:20px;
            font-size:15px;
        }

        th, td {
            padding:12px;
            text-align:left;
        }

        th {
            background:#3498db;
            color:white;
            font-weight:bold;
        }

        tr:nth-child(even) {
            background:#f2f2f2;
        }

        tr:hover {
            background:#d6f5e3;
        }

        td {
            color:#2c3e50;
        }

        .ranking-icon {
            font-size:22px;
            text-align:center;
            vertical-align:middle;
        }

        .nickname {
            font-weight:600;
        }

        footer {
            background:#2c3e50;
            color:white;
            text-align:center;
            padding:10px 0;
            position: fixed;
            bottom: 0;
            width: 100%;
        }
    </style>
</head>

<body>
    <header>
        <h1>🌐 Culturarte</h1>
        <nav>
            <a href="home.jsp">🏠 Inicio</a>
            <a href="consultaUsuariosServlet">👥 Usuarios</a>
            <a href="logout">🚪 Cerrar Sesión</a>
        </nav>
    </header>

    <div class="container">
        <h2>🏆 Ranking de Usuarios Más Famosos</h2>
        <p style="color:#555;">Usuarios ordenados por cantidad de seguidores</p>

        <table>
            <tr>
                <th>Posición</th>
                <th>Usuario</th>
                <th>Rol</th>
                <th>Seguidores</th>
            </tr>

            <c:forEach var="u" items="${usuarios}" varStatus="status">
                <tr>
                    <td class="ranking-icon">
                        <c:choose>
                            <c:when test="${status.index == 0}">
                                <span style="color:#FFD700;">🥇</span>
                            </c:when>
                            <c:when test="${status.index == 1}">
                                <span style="color:#C0C0C0;">🥈</span>
                            </c:when>
                            <c:when test="${status.index == 2}">
                                <span style="color:#CD7F32;">🥉</span>
                            </c:when>
                            <c:otherwise>⭐</c:otherwise>
                        </c:choose>
                    </td>

                    <td class="nickname">
                        <a href="consultaUsuarioFullServlet?nickname=${u.nickname}" 
                           style="color:#3498db; text-decoration:none;">
                            ${u.nickname}
                        </a>
                    </td>

                    <td>
                        <c:choose>
                            <c:when test="${u.tipo != null && u.tipo eq 'Proponente'}">🎭 Proponente</c:when>
                            <c:when test="${u.tipo != null && u.tipo eq 'Colaborador'}">🤝 Colaborador</c:when>
                            <c:otherwise>👤 Usuario</c:otherwise>
                        </c:choose>
                    </td>

                    <td>
                        <c:out value="${u.seguidores != null ? u.seguidores.size() : 0}" />
                    </td>
                </tr>
            </c:forEach>
        </table>
    </div>

    <footer>
        © 2025 Culturarte - Ranking de Usuarios
    </footer>
</body>
</html>
