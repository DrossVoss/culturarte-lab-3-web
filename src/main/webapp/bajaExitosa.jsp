<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Baja realizada</title>
</head>
<body>
<div style="max-width:700px;margin:40px auto;padding:24px;background:white;border-radius:8px;box-shadow:0 4px 12px rgba(0,0,0,.06)">
<h2>Cuenta eliminada</h2>
<p><%= request.getAttribute("mensaje") != null ? request.getAttribute("mensaje") : "La operación se completó correctamente." %></p>
<p><a href="home.jsp">Volver al inicio</a></p>
</div>
</body>
</html>