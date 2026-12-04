<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %><%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html><html lang="es"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Administración</title><link rel="stylesheet" href="${pageContext.request.contextPath}/assets/estilos.css"></head><body>
<%@ include file="comun/encabezado.jspf" %><main class="container"><div class="page-heading"><p class="eyebrow">Administrador</p><h1>Clientes y cuentas</h1><p>Registra clientes y consulta los registros del sistema.</p></div>
<c:if test="${not empty flash}"><div class="alert"><c:out value="${flash}"/></div></c:if>
<section class="panel"><h2>Registrar cliente, cuenta y acceso web</h2><p>Se crea una primera cuenta activa y un usuario con rol CLIENTE. El número de cuenta se asigna automáticamente.</p>
<form method="post" action="${pageContext.request.contextPath}/app/admin" class="grid-form">
<input type="hidden" name="csrfToken" value="${requestScope.csrfToken}">
<label>DUI<input name="dui" maxlength="10" pattern="[0-9]{8}-[0-9]" placeholder="01234567-8" required></label>
<label>Nombre completo<input name="nombre" maxlength="250" required></label>
<label>Correo electrónico<input type="email" name="correo" maxlength="175" required></label>
<label>Dirección<input name="direccion" maxlength="250" required></label>
<label>Teléfono (opcional)<input name="telefono" maxlength="20"></label>
<label>Tipo de cuenta<select name="tipoCuenta" required><option value="AHORRO">Ahorro</option><option value="CORRIENTE">Corriente</option></select></label>
<label>Saldo inicial<input type="number" name="saldoInicial" min="0" max="9999999999.99" step="0.01" value="0.00" required></label>
<label>Usuario para iniciar sesión<input name="usuario" minlength="3" maxlength="50" pattern="[A-Za-z0-9._-]+" autocomplete="username" required></label>
<label>Contraseña inicial<input type="password" name="password" minlength="8" maxlength="128" autocomplete="new-password" required></label>
<div class="wide"><button type="submit">Registrar cliente</button><p class="muted small">El DUI y el nombre de usuario deben ser únicos. Entrega al cliente el usuario y la contraseña que ingresaste.</p></div>
</form></section>
<section class="panel"><h2>Clientes registrados</h2><div class="table-wrap"><table><thead><tr><th>DUI</th><th>Nombre</th><th>Correo</th><th>Teléfonos</th><th>Estado</th></tr></thead><tbody>
<c:forEach var="c" items="${clientes}"><tr><td><c:out value="${c.duiCliente}"/></td><td><c:out value="${c.nombreCompletoCliente}"/></td><td><c:out value="${c.correoCliente}"/></td><td><c:forEach var="tel" items="${c.telefonos}"><c:out value="${tel}"/><br></c:forEach></td><td><c:out value="${c.estadoCliente}"/></td></tr></c:forEach>
</tbody></table><c:if test="${empty clientes}"><p class="muted">No hay clientes registrados.</p></c:if></div></section>
<section class="panel"><h2>Cuentas bancarias</h2><div class="table-wrap"><table><thead><tr><th>Número</th><th>DUI cliente</th><th>Tipo</th><th>Saldo</th><th>Fecha de apertura</th><th>Estado</th></tr></thead><tbody>
<c:forEach var="cuenta" items="${cuentas}"><tr><td><c:out value="${cuenta.numeroCuenta}"/></td><td><c:out value="${cuenta.duiCliente}"/></td><td><c:out value="${cuenta.tipoCuenta}"/></td><td>$<c:out value="${cuenta.saldo}"/></td><td><c:out value="${cuenta.fechaApertura}"/></td><td><c:out value="${cuenta.estadoCuenta}"/></td></tr></c:forEach>
</tbody></table><c:if test="${empty cuentas}"><p class="muted">No hay cuentas registradas.</p></c:if></div></section></main></body></html>
