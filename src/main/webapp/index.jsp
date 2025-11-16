<%@page import="clienteWS.PropuestaDTO"%>
<%@page import="java.util.List"%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<%@ page import="javax.servlet.http.HttpSession" %>

<%
    HttpSession sesion = request.getSession(false);
    String rol = null;
    String usuario = null;

    if (sesion != null) {
        rol = (String) sesion.getAttribute("rol");
        usuario = (String) sesion.getAttribute("usuarioLogueado");
    } else {
        // si no hay sesion, simulamos visitante
        rol = "visitante";
        usuario = "visitante";
    }
%>

<%
    if ("colaborador".equalsIgnoreCase(rol) && request.getAttribute("recomendadas") == null) {
        response.sendRedirect("RecomendacionesServlet");
        return;
    }
%>

<!DOCTYPE html>
<html lang="es">
    <head>
        <meta charset="UTF-8">
        <title>Culturarte - Principal</title>

        <style>

            /* Tarjetas de recomendaciones pequeñas */
            .reco-container {
                margin-top: 40px;
            }

            .reco-title {
                text-align: center;
                font-size: 20px;
                font-weight: 600;
                color: #2c3e50;
                margin-bottom: 10px;
            }

            .reco-cards {
                display: flex;
                flex-wrap: wrap;
                justify-content: center;
                gap: 18px;
            }

            .reco-card {
                width: 230px;
                background: #ffffff;
                border-radius: 10px;
                padding: 15px;
                box-shadow: 0 1px 6px rgba(0,0,0,0.08);
                transition: transform 0.15s ease;
            }

            .reco-card:hover {
                transform: translateY(-4px);
            }

            .reco-card h4 {
                font-size: 15px;
                color: #3498db;
                margin-bottom: 8px;
            }

            .reco-card p {
                font-size: 13px;
                color: #555;
                margin: 3px 0;
            }

            .reco-btn {
                display: block;
                margin-top: 10px;
                text-align: center;
                padding: 6px 10px;
                background: #3498db;
                color: #fff;
                border-radius: 6px;
                font-size: 12px;
                text-decoration: none;
                font-weight: 600;
            }

            .reco-btn:hover {
                background: #2980b9;
            }


            body {
                margin: 0;
                font-family: 'Segoe UI', Arial, sans-serif;
                background: #f5f7fa;
                color: #2c3e50;
            }

            header {
                background: #ffffff;
                border-bottom: 1px solid #ddd;
                padding: 15px 40px;
                display: flex;
                justify-content: space-between;
                align-items: center;
                position: sticky;
                top: 0;
                z-index: 10;
            }

            header h1 {
                margin: 0;
                font-size: 22px;
                color: #2c3e50;
                font-weight: bold;
            }

            nav a {
                color: #2c3e50;
                text-decoration: none;
                font-weight: 500;
                margin: 0 10px;
            }

            nav a:hover {
                color: #3498db;
            }

            .buscador {
                background: #ecf0f1;
                padding: 20px;
                width: 100%;
                display: flex;
                justify-content: center;
                align-items: center;
                gap: 10px;
            }

            .buscador input {
                flex: 1;
                max-width: 600px;
                padding: 10px;
                border: 1px solid #ccc;
                border-radius: 6px;
                font-size: 15px;
            }

            .buscador button {
                background: #3498db;
                color: white;
                border: none;
                border-radius: 6px;
                padding: 10px 20px;
                font-weight: bold;
                cursor: pointer;
                transition: background 0.3s;
            }

            .buscador button:hover {
                background: #2980b9;
            }

            .content {
                max-width: 1100px;
                margin: 40px auto;
                padding: 0 20px;
            }

            h2 {
                text-align: center;
                color: #2c3e50;
            }

            .tarjetas {
                display: flex;
                justify-content: center;
                flex-wrap: wrap;
                gap: 25px;
                margin-top: 40px;
            }

            .card {
                background: #fff;
                border-radius: 12px;
                box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
                padding: 25px;
                width: 300px;
                transition: transform 0.2s ease;
            }

            .card:hover {
                transform: translateY(-5px);
            }

            .card h3 {
                color: #3498db;
                margin-bottom: 10px;
            }

            .card p {
                color: #555;
                font-size: 14px;
                margin-bottom: 15px;
            }

            .card a, .card button {
                display: inline-block;
                background: #3498db;
                color: white;
                padding: 8px 15px;
                border-radius: 6px;
                text-decoration: none;
                font-weight: bold;
                font-size: 14px;
                border: none;
                cursor: pointer;
            }

            .card a:hover, .card button:hover {
                background: #2980b9;
            }

            footer {
                background: #2c3e50;
                color: white;
                text-align: center;
                padding: 15px 0;
                margin-top: 60px;
                font-size: 14px;
            }

            .small-muted { font-size:12px; color:#777; margin-top:8px; }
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
                <% } %>
            </nav>
        </header> 

        <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>

        <div class="buscador">
            <form action="consultaPropuestaServlet" method="GET" style="display:flex; width:70%; gap:10px;">
                <input type="text" name="filtros" placeholder="Buscar por título, descripción o lugar (separá por comas)">
                <button type="submit">🔍 Buscar</button>
            </form>
            <% if (usuario != null && !"visitante".equalsIgnoreCase(rol)) {%>
            <form action="consultaPerfilServlet" method="GET" 
                  style="display:flex; align-items:center; gap:5px;">
                <input type="text" name="nickname" placeholder="Buscar usuario..."
                       style="padding:6px 8px; border:1px solid #ccc; border-radius:5px; font-size:13px; width:130px;">
                <button type="submit" 
                        style="background:#3498db; border:none; color:white; border-radius:5px; padding:6px 10px; cursor:pointer;">
                    🔍
                </button>
            </form>
            <% } %>

            <% if (usuario != null && "proponente".equalsIgnoreCase(rol)) { %>

                <!-- =======================
                     BOTÓN ELIMINAR CUENTA -> llama a BajaProponenteServlet (ruta /bajaProponente)
                     ======================= -->
                <form id="desactivarForm" action="<%= request.getContextPath() %>/bajaProponente" method="GET"
                      style="display:flex; align-items:center; gap:5px;">

                    <input type="hidden" name="persistir" value="false" id="persistirHidden" />

                    <button type="submit"
                            style="margin-left: -30vW; background:#e74c3c; color:white; border:none; padding:8px 12px; border-radius:6px; cursor:pointer;">
                        🧭 Eliminar cuenta
                    </button>
                </form>

                <script>
                    (function(){
                        const form = document.getElementById('desactivarForm');

                        if (!form) return;

                        form.addEventListener('submit', function (evt) {
                            evt.preventDefault();

                            // Primer confirm
                            Swal.fire({
                                title: "¿Eliminar cuenta?",
                                html: "Esta acción borrará tus propuestas, colaboraciones y seguidores.",
                                icon: "warning",
                                showCancelButton: true,
                                confirmButtonColor: "#e74c3c",
                                cancelButtonColor: "#3498db",
                                confirmButtonText: "Sí, eliminar",
                                cancelButtonText: "Cancelar"
                            }).then((result) => {
                                if (!result.isConfirmed) return;

                                // Segunda ventana: preguntar por respaldo (dos botones)
                                Swal.fire({
                                    title: "¿Querés guardar un respaldo?",
                                    text: "Podés conservar una copia JSON de tu cuenta antes de eliminarla.",
                                    icon: "question",
                                    showCancelButton: true,
                                    showDenyButton: true,
                                    confirmButtonText: "💾 Sí, guardar respaldo",
                                    denyButtonText: "❌ No, eliminar directo",
                                    cancelButtonText: "Cancelar",
                                    confirmButtonColor: "#2ecc71",
                                    denyButtonColor: "#e74c3c",
                                    cancelButtonColor: "#3498db"
                                }).then((choice) => {
                                    // si confirm -> persistir true
                                    if (choice.isConfirmed) {
                                        document.getElementById("persistirHidden").value = "true";
                                        // submit real
                                        HTMLFormElement.prototype.submit.call(form);
                                    } else if (choice.isDenied) {
                                        document.getElementById("persistirHidden").value = "false";
                                        HTMLFormElement.prototype.submit.call(form);
                                    } else {
                                        // canceló la segunda ventana -> no hacer nada
                                    }
                                });
                            });
                        });
                    })();
                </script>

            <% } %>



        </div>

        <div class="content">
            <% if (rol == null || "visitante".equalsIgnoreCase(rol)) { %>
            <h2>Bienvenido Visitante 🤝</h2>
            <p style="text-align:center; color:#555;">Explorá las propuestas, Conoce nuestros usuarios o iniciá sesión para acceder a más funciones.</p>

            <div class="tarjetas">
                <div class="card">
                    <h3>📚 Ver Propuestas</h3>
                    <p>Explorá los proyectos culturales disponibles.</p>
                    <a href="consultaPropuestaServlet">Ver</a>
                </div>

                <div class="card">
                    <h3>👥 Usuarios</h3>
                    <p>Descubrí quiénes forman parte de nuestra comunidad.</p>
                    <a href="consultaUsuariosServlet">Ver</a>
                </div>

                <div class="card">
                    <h3>🏆 Ranking de Usuarios</h3>
                    <p>Descubre los Perfiles mas famosos de nuestra App.</p>
                    <a href="consultaFamososServlet">Ver</a>
                </div>
            </div>

            <% } else if ("proponente".equalsIgnoreCase(rol)) {%>
            <h2>Bienvenido, <%= usuario%> 🎭</h2>
            <p style="text-align:center; color:#555;">Gestioná tus propuestas y conectá con tus colaboradores.</p>

            <div class="tarjetas">
                <div class="card">
                    <h3>➕ Crear Propuesta</h3>
                    <p>Publicá tu nuevo espectáculo o evento cultural.</p>
                    <a href="altaPropuestaServlet">Ir</a>
                </div>

                <div class="card">
                    <h3>💰 Extender Financiación</h3>
                    <p>Amplía el período de financiación de tus proyectos.</p>
                    <a href="extenderFinanciacion.jsp">Ir</a>
                </div>

                <div class="card">
                    <h3>🛑 Cancelar Propuesta</h3>
                    <p>Gestioná las propuestas que ya no quieras mantener activas.</p>
                    <a href="cancelarPropuestaServlet">Ir</a>
                </div>

                <div class="card">
                    <h3>📂 Ver Propuestas</h3>
                    <p>Consultá todas tus propuestas activas y su estado.</p>
                    <a href="consultaPropuestaServlet">Ver</a>
                </div>

                <!-- BOTÓN: Publicar mis propuestas en Trello -->
                <div class="card">
                    <h3>📤 Publicar en Trello</h3>
                    <p>Publica tus propuestas como pizarras en Trello (cada colaboración será una tarjeta).</p>

                    <form id="publicarTrelloForm" action="<%= request.getContextPath() %>/publicarTrelloServlet" method="post" style="display:inline;">
                        <button type="submit" id="publicarTrelloBtn" style="background:#1abc9c; border:none; color:white; padding:8px 15px; border-radius:6px; font-weight:bold; cursor:pointer;">
                            Publicar mis propuestas en Trello
                        </button>
                    </form>

                    <div class="small-muted">Solo visible para proponentes logeados.</div>
                </div>

                <div class="card">
                    <h3>📂 Mis propuestas favoritas</h3>
                    <p>Administra las Propuestas que mas te llamen la atencion.</p>
                    <a href="propuestaFavoritaServlet">Ver</a>
                </div>

                <div class="card">
                    <h3>👥 Nuestros Usuarios</h3>
                    <p>Descubrí quiénes forman parte de nuestra comunidad.</p>
                    <a href="consultaUsuariosServlet">Ver</a>
                </div>

                <div class="card">
                    <h3>🏆 Ranking de Usuarios</h3>
                    <p>Descubre los Perfiles mas famosos de nuestra App.</p>
                    <a href="consultaFamososServlet">Ver</a>
                </div>
            </div>

            <script>
                // Handler principal con SweetAlert2 y fallback para publicar en Trello
                (function(){
                    try {
                        const publicarForm = document.getElementById('publicarTrelloForm');
                        if (!publicarForm) {
                            console.warn('publicarTrelloForm no encontrado');
                            return;
                        }

                        publicarForm.addEventListener('submit', function(evt){
                            evt.preventDefault();

                            try {
                                if (typeof Swal !== 'undefined') {
                                    Swal.fire({
                                        title: '¿Publicar todas tus propuestas en Trello?',
                                        html: 'Se crearán tableros y tarjetas con tus propuestas y sus colaboraciones. ¿Deseás continuar?',
                                        icon: 'question',
                                        showCancelButton: true,
                                        confirmButtonText: 'Sí, publicar',
                                        cancelButtonText: 'Cancelar',
                                        confirmButtonColor: '#1abc9c',
                                        cancelButtonColor: '#e74c3c'
                                    }).then((result) => {
                                        console.log('Swal result:', result);
                                        if (result.isConfirmed) {
                                            HTMLFormElement.prototype.submit.call(publicarForm);
                                        } else {
                                            console.log('Publicación cancelada por el usuario.');
                                        }
                                    }).catch(function(swErr){
                                        console.error('Swal error:', swErr);
                                        if (confirm('¿Confirmar publicación en Trello?')) {
                                            HTMLFormElement.prototype.submit.call(publicarForm);
                                        }
                                    });
                                } else {
                                    if (confirm('¿Publicar todas tus propuestas en Trello?')) {
                                        HTMLFormElement.prototype.submit.call(publicarForm);
                                    }
                                }
                            } catch (ex) {
                                console.error('Error en evento submit:', ex);
                                try { HTMLFormElement.prototype.submit.call(publicarForm); } catch (e) {
                                    console.error('No se pudo enviar el form en fallback:', e);
                                    alert('No se pudo enviar el formulario: ' + e.message);
                                }
                            }
                        });
                    } catch (e) {
                        console.error('Error inicializando publicarTrelloForm handler:', e);
                    }
                })();
            </script>

            <% } else if ("colaborador".equalsIgnoreCase(rol)) {%>
            <h2>Bienvenido, <%= usuario%> 🤝</h2>
            <p style="text-align:center; color:#555;">Explorá proyectos culturales y colaborá en tus favoritos.</p>

            <div class="tarjetas">
                <div class="card">
                    <h3>💸 Colaborar</h3>
                    <p>Apoyá propuestas culturales con tus aportes.</p>
                    <a href="altaColaboracionServlet">Ir</a>
                </div>

                <div class="card">
                    <h3>💬 Comentarios</h3>
                    <p>Compartí tu opinión y experiencias con las propuestas.</p>
                    <a href="AgregarComentario.jsp">Ir</a>
                </div>

                <div class="card">
                    <h3>📚 Ver Propuestas</h3>
                    <p>Explorá todas las propuestas disponibles.</p>
                    <a href="consultaPropuestaServlet">Ver</a>
                </div>

                <div class="card">
                    <h3>📂 Mis propuestas favoritas</h3>
                    <p>Administra las Propuestas que mas te llamen la atencion.</p>
                    <a href="propuestaFavoritaServlet">Ver</a>
                </div>

                <div class="card">
                    <h3>👥 Nuestros Usuarios</h3>
                    <p>Descubrí quiénes forman parte de nuestra comunidad.</p>
                    <a href="consultaUsuariosServlet">Ver</a>
                </div>

                <div class="card">
                    <h3>🏆 Ranking de Usuarios</h3>
                    <p>Descubre los Perfiles mas famosos de nuestra App.</p>
                    <a href="consultaFamososServlet">Ver</a>
                </div>

                <div class="card">
                    <h3>💳 Pagar Colaboraciones</h3>
                    <p>Completá el pago de tus colaboraciones pendientes.</p>
                    <a href="pagarColaboracionServlet">Ir</a>
                </div>

                <!-- =============================
                     SUGERENCIAS PERSONALIZADAS (actualizado)
                     ============================= -->
                <%
                    // ahora esperamos una lista de Recommendation: cada elemento tiene getPropuesta() y getScore()
                    List sugerenciasConScore = (List) request.getAttribute("recomendadasConScore");
                %>

                <% if (sugerenciasConScore != null && !sugerenciasConScore.isEmpty()) { %>

                <div class="reco-container">

                    <div class="reco-title">🎯 Sugerencias para ti</div>

                    <div class="reco-cards">
                        <% for (Object rObj : sugerenciasConScore) {
                               // casteo sin importar imports (uso nombre completo de la clase interna)
                               servlets.RecomendacionesServlet.Recommendation r =
                                   (servlets.RecomendacionesServlet.Recommendation) rObj;
                               PropuestaDTO p = r.getPropuesta();
                               int score = r.getScore();
                        %>

                        <div class="reco-card">
                            <h4><%= p.getTitulo() %></h4>

                            <p><strong>Lugar:</strong> <%= p.getLugar() %></p>
                            <p><strong>Puntaje:</strong> <%= score %> puntos</p>

                            <a class="reco-btn" 
                               href="consultaPropuestaServlet?titulo=<%= p.getTitulo() %>">
                                Ver más
                            </a>
                        </div>

                        <% } %>
                    </div>

                </div>

                <% } %>




            </div>

            <% } else if ("admin".equalsIgnoreCase(rol)) {%>
            <h2>Bienvenido Administrador, <%= usuario%> 🛠️</h2>
            <p style="text-align:center; color:#555;">Supervisá y evaluá las propuestas de la plataforma.</p>

            <div class="tarjetas">
                <div class="card">
                    <h3>🌍 Evaluar Propuestas</h3>
                    <p>Accedé al panel de revisión y control de proyectos.</p>
                    <a href="adminServlet">Ir</a>
                </div>
            </div>
            <% }%>
        </div>

        <footer>
            © 2025 Culturarte - Plataforma Cultural
        </footer>

    </body>
</html>
