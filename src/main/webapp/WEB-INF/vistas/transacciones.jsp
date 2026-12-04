<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %><%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html><html lang="es"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Operaciones</title><link rel="stylesheet" href="${pageContext.request.contextPath}/assets/estilos.css"></head><body>
<%@ include file="comun/encabezado.jspf" %><main class="container"><div class="page-heading"><p class="eyebrow">Transacciones</p><h1>Operaciones bancarias</h1><p>El sistema verifica la cuenta, el estado y el saldo antes de guardar cada movimiento.</p></div>
<c:if test="${not empty flash}"><div class="alert"><c:out value="${flash}"/></div></c:if>
<section class="panel"><h2>Registrar operación</h2><form method="post" action="${pageContext.request.contextPath}/app/transacciones" class="grid-form">
<input type="hidden" name="csrfToken" value="${requestScope.csrfToken}">
<label>Tipo<select name="tipo" required><option value="DEPOSITO">Depósito</option><option value="RETIRO">Retiro</option><option value="TRANSFERENCIA">Transferencia</option></select></label>
<label>Cuenta origen<input name="origen" maxlength="25" placeholder="Requerida para retiro o transferencia"></label>
<label>Cuenta destino<input name="destino" maxlength="25" placeholder="Requerida para depósito o transferencia"></label>
<label>Monto<input name="monto" type="number" min="0.01" step="0.01" required></label>
<label class="wide">Descripción<input name="descripcion" maxlength="250"></label><div class="wide"><button type="submit">Procesar operación</button><p class="muted small">Depósito: usa destino. Retiro: usa origen. Transferencia: usa ambos.</p></div></form></section>
<section class="panel"><h2>Buscar movimiento por ID</h2><form method="get" class="inline-form"><label>ID de movimiento<input type="number" min="1" name="id" required></label><button type="submit">Buscar</button></form>
<c:if test="${not empty movimientoConsultado}"><p>Movimiento #<c:out value="${movimientoConsultado.idTransaccion}"/> · <c:out value="${movimientoConsultado.tipoTransaccion}"/> · $<c:out value="${movimientoConsultado.monto}"/></p></c:if><c:if test="${noEncontrado}"><p class="muted">No se encontró el movimiento solicitado.</p></c:if></section>
<section class="panel"><h2>Historial de movimientos</h2><div class="table-wrap"><table><thead><tr><th>ID</th><th>Tipo</th><th>Monto</th><th>Fecha y hora</th><th>Origen</th><th>Destino</th><th>Descripción</th></tr></thead><tbody>
<c:forEach var="m" items="${historial}"><tr><td><c:out value="${m.idTransaccion}"/></td><td><c:out value="${m.tipoTransaccion}"/></td><td>$<c:out value="${m.monto}"/></td><td><c:out value="${m.fechaHora}"/></td><td><c:out value="${m.numeroCuentaOrigen}"/></td><td><c:out value="${m.numeroCuentaDestino}"/></td><td><c:out value="${m.descripcion}"/></td></tr></c:forEach>
</tbody></table><c:if test="${empty historial}"><p class="muted">No hay movimientos para mostrar.</p></c:if></div></section></main></body></html>
