<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Confirmar baja de cuenta</title>
<style>
body{font-family:Arial, sans-serif;background:#f6f8fb;padding:40px}
.card{background:white;max-width:600px;margin:auto;padding:24px;border-radius:8px;box-shadow:0 6px 20px rgba(0,0,0,.08)}
.danger{color:#c0392b;font-weight:700}
.actions{margin-top:18px}
button{padding:10px 14px;border-radius:6px;border:none;cursor:pointer}
.btn-danger{background:#c0392b;color:white}
.btn-cancel{background:#bdc3c7;margin-left:8px}
</style>
</head>
<body>
<div class="card">
<h2 class="danger">Eliminar cuenta</h2>
<p>Estás a punto de eliminar tu cuenta de Culturarte. Esta acción eliminará toda la información relacionada con tu cuenta:</p>
<ul>
<li>Datos básicos y la imagen de perfil</li>
<li>Tus propuestas y las colaboraciones asociadas a esas propuestas</li>
<li>Relaciones de tipo "seguir" entre tú y otros usuarios</li>
<li>Favoritos que incluyan propuestas de tu autoría</li>
</ul>
<p><strong>Nota:</strong> Si marcas la opción "Guardar copia" se generará (opcionalmente) un fichero con tus datos y las entidades relacionadas antes de eliminar.</p>


<form action="bajaProponente" method="post">
<label>
<input type="checkbox" name="persistir"> Guardar copia de los datos eliminados en el servidor (JSON)
</label>
<div class="actions">
<button type="submit" class="btn-danger">Confirmar eliminación</button>
<a href="home.jsp"><button type="button" class="btn-cancel">Cancelar</button></a>
</div>
</form>
</div>
</body>
</html>