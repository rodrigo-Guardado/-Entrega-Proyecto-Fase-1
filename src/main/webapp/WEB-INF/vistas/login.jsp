<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html><html lang="es"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Acceso | Banco Académico</title><link rel="stylesheet" href="${pageContext.request.contextPath}/assets/estilos.css"></head>
<body class="login-body"><main class="login-card"><p class="eyebrow">POO901 · Sistema bancario</p><h1>Iniciar sesión</h1><p>Ingresa con el usuario asignado por el equipo.</p>
<c:if test="${not empty error}"><div class="alert error"><c:out value="${error}"/></div></c:if>
<form method="post" action="${pageContext.request.contextPath}/login" class="form-stack">
<input type="hidden" name="csrfToken" value="${requestScope.csrfToken}">
<label>Usuario<input name="usuario" required maxlength="50" autocomplete="username"></label>
<label>Contraseña<input type="password" name="clave" required autocomplete="current-password"></label>
<button type="submit">Entrar</button></form><p class="muted small">El acceso y las operaciones se registran de acuerdo con el rol asignado.</p></main></body></html>
