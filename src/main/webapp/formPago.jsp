<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>💳 Realizar Pago - Culturarte</title>

    <style>
        body {
            font-family: 'Segoe UI', Arial, sans-serif;
            background: linear-gradient(135deg, #3498db, #2ecc71);
            display: flex;
            justify-content: center;
            align-items: center;
            min-height: 100vh;
            margin: 0;
        }

        .card {
            background: white;
            padding: 35px 40px;
            border-radius: 14px;
            box-shadow: 0px 6px 15px rgba(0, 0, 0, 0.2);
            max-width: 500px;
            width: 90%;
            animation: fadeIn 0.6s ease;
        }

        h2 {
            text-align: center;
            color: #2c3e50;
            margin-bottom: 25px;
        }

        form {
            display: flex;
            flex-direction: column;
            gap: 15px;
        }

        label {
            font-weight: 600;
            color: #2c3e50;
        }

        input, select {
            padding: 10px;
            border-radius: 6px;
            border: 1px solid #ccc;
            font-size: 15px;
            width: 100%;
            transition: 0.3s;
        }

        input:focus, select:focus {
            border-color: #3498db;
            outline: none;
        }

        .extraCampos input {
            margin-top: 6px;
        }

        .monto-box {
            background: #ecf0f1;
            padding: 10px;
            border-radius: 6px;
            font-weight: bold;
            color: #2c3e50;
            text-align: center;
        }

        button {
            background: #3498db;
            color: white;
            border: none;
            border-radius: 8px;
            padding: 12px 18px;
            font-weight: bold;
            font-size: 15px;
            cursor: pointer;
            margin-top: 15px;
            transition: background 0.3s;
        }

        button:hover {
            background: #2980b9;
        }

        a.volver {
            text-decoration: none;
            display: block;
            text-align: center;
            margin-top: 15px;
            color: #3498db;
            font-weight: 500;
        }

        a.volver:hover {
            text-decoration: underline;
        }

        @keyframes fadeIn {
            from {opacity: 0; transform: translateY(10px);}
            to {opacity: 1; transform: translateY(0);}
        }
    </style>

    <script>
        function mostrarCampos() {
            let metodo = document.getElementById("metodo").value;
            let extra = document.getElementById("extraCampos");

            if (metodo === "Tarjeta") {
                extra.innerHTML = `
                    <label>Tipo de tarjeta:</label>
                    <input name="tipoTarjeta" placeholder="OCA / VISA / MasterCard" required>
                    <label>Número:</label>
                    <input name="numero" type="text" maxlength="19" placeholder="#### #### #### ####" required>
                    <label>Vencimiento (MM/AA):</label>
                    <input name="vencimiento" placeholder="MM/AA" required>
                    <label>CVC:</label>
                    <input name="cvc" type="number" maxlength="4" placeholder="***" required>
                    <label>Titular:</label>
                    <input name="titular" placeholder="Nombre del titular" required>
                `;
            } else if (metodo === "Transferencia") {
                extra.innerHTML = `
                    <label>Banco:</label>
                    <input name="banco" placeholder="Banco" required>
                    <label>Número de cuenta:</label>
                    <input name="cuenta" placeholder="Número de cuenta" required>
                    <label>Titular:</label>
                    <input name="titular" placeholder="Titular" required>
                `;
            } else {
                extra.innerHTML = `
                    <label>Cuenta PayPal:</label>
                    <input name="cuentaPayPal" placeholder="Cuenta PayPal" required>
                    <label>Titular:</label>
                    <input name="titular" placeholder="Titular" required>
                `;
            }
        }
        window.onload = mostrarCampos;
    </script>
</head>

<body>
    <div class="card">
        <h2>💳 Completar datos del pago</h2>

        <form action="registrarPagoServlet" method="POST">
            <input type="hidden" name="idColaboracion" value="${param.id}">
            <input type="hidden" name="titulo" value="${param.propuesta.titulo}">

            <label>Monto a pagar:</label>
            <div class="monto-box">$${param.monto}</div>
            <input type="hidden" name="monto" value="${param.monto}">

            <label>Método de pago:</label>
            <select name="metodo" id="metodo" onchange="mostrarCampos()">
                <option value="Tarjeta">Tarjeta</option>
                <option value="Transferencia">Transferencia bancaria</option>
                <option value="PayPal">PayPal</option>
            </select>

            <div id="extraCampos" class="extraCampos"></div>

            <button type="submit">✅ Confirmar Pago</button>
        </form>

        <a href="pagarColaboracionServlet" class="volver">⬅️ Volver a mis colaboraciones</a>
    </div>
</body>
</html>
