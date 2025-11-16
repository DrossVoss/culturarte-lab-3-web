<%@page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String title = (String) request.getAttribute("title");
    String proponenteNick = (String) request.getAttribute("proponenteNickname");
    String proponentName = (String) request.getAttribute("proponentName");
    String proponentEmail = (String) request.getAttribute("proponentEmail");
    String collaboratorNick = (String) request.getAttribute("collaboratorNickname");
    String collaboratorEmail = (String) request.getAttribute("collaboratorEmail");
    java.math.BigDecimal amount = (java.math.BigDecimal) request.getAttribute("amount");
    String paymentDate = (String) request.getAttribute("paymentDate");

    if (title == null) title = "";
    if (proponentName == null) proponentName = proponenteNick != null ? proponenteNick : "Proponente";
    if (paymentDate == null) paymentDate = "";
    String amountStr = amount != null ? "$ " + amount.toString() : "N/D";
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="utf-8" />
    <title>Constancia de pago - <%= title %></title>
    <meta name="viewport" content="width=device-width,initial-scale=1" />
    <style>
        body { font-family: Arial, Helvetica, sans-serif; margin: 28px; color: #222; }
        .card { border: 1px solid #ddd; padding: 20px; border-radius: 8px; max-width: 800px; margin: auto; box-shadow: 0 2px 6px rgba(0,0,0,0.06); }
        h1 { margin-top: 0; font-size: 20px; }
        .details { margin: 12px 0; }
        .details dt { font-weight: bold; margin-top: 8px; }
        .actions { margin-top: 18px; text-align: right; }
        .btn { padding: 10px 14px; border-radius: 6px; border: none; cursor: pointer; }
        .btn-print { background: #2b7cff; color: #fff; }
        .btn-close { background: #eee; color: #333; margin-right: 8px; }
        small { color: #666; }
    </style>
</head>
<body>
<div class="card">
    <h1>Constancia de pago registrada</h1>
    <p>Estimado/a <strong><%= proponentName %></strong>.</p>

    <p>El pago correspondiente a la colaboración de la propuesta <strong><%= title %></strong> realizada por <strong><%= collaboratorNick %></strong> ha sido registrado en forma exitosa.</p>

    <hr/>

    <dl class="details">
        <dt>Propuesta:</dt>
        <dd><%= title %></dd>

        <dt>Proponente:</dt>
        <dd><%= proponentName %> <% if (proponentEmail != null) { %> ( <%= proponentEmail %> ) <% } %></dd>

        <dt>Colaborador:</dt>
        <dd><%= collaboratorNick %> <% if (collaboratorEmail != null) { %> ( <%= collaboratorEmail %> ) <% } %></dd>

        <dt>Monto:</dt>
        <dd><%= amountStr %></dd>

        <dt>Fecha de pago:</dt>
        <dd><%= paymentDate %></dd>
    </dl>

    <p>Si usted es el colaborador, puede utilizar el botón <em>Imprimir/Guardar PDF</em> para obtener la constancia oficial.</p>

    <div class="actions">
        <button class="btn btn-close" onclick="window.history.back()">Volver</button>
        <button class="btn btn-print" onclick="window.print()">Imprimir / Guardar PDF</button>
    </div>

    <p style="margin-top:18px"><small>Gracias por preferirnos,<br/>Saludos.<br/>Culturarte</small></p>
</div>
</body>
</html>
