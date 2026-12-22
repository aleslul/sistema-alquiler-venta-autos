<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Dashboard | Becerra Autos</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/icons/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/admin-layout.css">
</head>
<body class="admin-body">

<jsp:include page="/WEB-INF/views/layout/admin-inicio.jsp">
    <jsp:param name="activo" value="dashboard" />
    <jsp:param name="titulo" value="Dashboard" />
</jsp:include>

<div class="dash-wrap">
    <c:if test="${not empty error}">
        <div class="alerta alerta-error"><c:out value="${error}" /></div>
    </c:if>

    <!-- Saludo + Accesos directos -->
    <div class="dash-top-row">
        <div class="dash-greeting">
            <h1>Hola, <c:out value="${usuarioActual.nombre}" /></h1>
        </div>
        <div class="dash-atajos" aria-label="Accesos directos">
            <a class="dash-atajo primario" href="${ctx}/reservas-alquiler/nuevo"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg>Nuevo Alquiler</a>
            <a class="dash-atajo primario" href="${ctx}/reservas-venta/nuevo"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg>Nueva Venta</a>
            <a class="dash-atajo" href="${ctx}/vehiculos?accion=nuevo"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg>Vehículo</a>
            <a class="dash-atajo" href="${ctx}/inspecciones?accion=nuevo">Inspección</a>
            <a class="dash-atajo" href="${ctx}/transacciones">Caja</a>
            <c:if test="${usuarioActual.admin}">
                <a class="dash-atajo" href="${ctx}/reportes">Reportes</a>
                <a class="dash-atajo" href="${ctx}/permisos">Permisos</a>
            </c:if>
        </div>
    </div>

    <!-- KPIs principales -->
    <c:if test="${not empty metricas}">
        <section class="dash-kpis" aria-label="Indicadores principales">
            <article class="dash-kpi">
                <div class="dash-kpi-head">
                    <span class="dash-kpi-label">Flota Total</span>
                    <span class="dash-kpi-ico" aria-hidden="true">
                        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M5 17h14v-5l-2-5H7l-2 5v5z"></path>
                            <circle cx="7.5" cy="17.5" r="1.5"></circle>
                            <circle cx="16.5" cy="17.5" r="1.5"></circle>
                        </svg>
                    </span>
                </div>
                <div class="dash-kpi-valor">${metricas.flotaTotal()}</div>
                <div class="dash-kpi-meta">
                    <span class="dash-kpi-chip">${metricas.flotaDisponible()} disponibles</span>
                    <span>${metricas.flotaAlquilada()} alquilados</span>
                </div>
            </article>

            <article class="dash-kpi">
                <div class="dash-kpi-head">
                    <span class="dash-kpi-label">Ingresos del Mes</span>
                    <span class="dash-kpi-ico" aria-hidden="true">
                        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <line x1="12" y1="1" x2="12" y2="23"></line>
                            <path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"></path>
                        </svg>
                    </span>
                </div>
                <div class="dash-kpi-valor">S/ <fmt:formatNumber value="${metricas.ingresosMesActual()}" minFractionDigits="2" maxFractionDigits="2" /></div>
                <div class="dash-kpi-meta">
                    <span>Acumulado: <strong>S/ <fmt:formatNumber value="${metricas.ingresosTotales()}" minFractionDigits="2" maxFractionDigits="2" /></strong></span>
                </div>
            </article>

            <article class="dash-kpi">
                <div class="dash-kpi-head">
                    <span class="dash-kpi-label">Reservas Activas</span>
                    <span class="dash-kpi-ico" aria-hidden="true">
                        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <rect x="3" y="4" width="18" height="18" rx="2"></rect>
                            <line x1="16" y1="2" x2="16" y2="6"></line>
                            <line x1="8" y1="2" x2="8" y2="6"></line>
                            <line x1="3" y1="10" x2="21" y2="10"></line>
                        </svg>
                    </span>
                </div>
                <div class="dash-kpi-valor">${metricas.reservasAlquilerActivas() + metricas.reservasVentaActivas()}</div>
                <div class="dash-kpi-meta">
                    <span class="dash-kpi-chip">${metricas.reservasAlquilerActivas()} alquiler</span>
                    <span class="dash-kpi-chip">${metricas.reservasVentaActivas()} venta</span>
                </div>
            </article>

            <article class="dash-kpi">
                <div class="dash-kpi-head">
                    <span class="dash-kpi-label">Clientes Activos</span>
                    <span class="dash-kpi-ico" aria-hidden="true">
                        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"></path>
                            <circle cx="9" cy="7" r="4"></circle>
                            <path d="M23 21v-2a4 4 0 0 0-3-3.87"></path>
                            <path d="M16 3.13a4 4 0 0 1 0 7.75"></path>
                        </svg>
                    </span>
                </div>
                <div class="dash-kpi-valor">${metricas.clientesActivos()}</div>
                <div class="dash-kpi-meta">
                    <span>${metricas.totalSucursales()} sedes</span>
                    <c:if test="${metricas.incidenciasPendientes() > 0}">
                        <span class="dash-kpi-chip" style="background:#fef2f2;color:#b91c1c;">${metricas.incidenciasPendientes()} inc. pend.</span>
                    </c:if>
                    <c:if test="${metricas.incidenciasPendientes() == 0}">
                        <span>0 inc. pend.</span>
                    </c:if>
                </div>
            </article>
        </section>

        <!-- Desglose rápido de Flota -->
        <section class="dash-flota-grid" aria-label="Resumen numérico de flota">
            <a class="dash-flota-stat" href="${ctx}/vehiculos">
                <span class="dash-flota-num">${metricas.flotaDisponible()}</span>
                <span class="dash-flota-lbl">Disponibles</span>
            </a>
            <a class="dash-flota-stat" href="${ctx}/vehiculos">
                <span class="dash-flota-num">${metricas.flotaAlquilada()}</span>
                <span class="dash-flota-lbl">Alquilados</span>
            </a>
            <a class="dash-flota-stat" href="${ctx}/vehiculos">
                <span class="dash-flota-num">${metricas.flotaReservada()}</span>
                <span class="dash-flota-lbl">Reservados</span>
            </a>
            <a class="dash-flota-stat" href="${ctx}/vehiculos">
                <span class="dash-flota-num">${metricas.flotaMantenimiento()}</span>
                <span class="dash-flota-lbl">Mant. / Revisión</span>
            </a>
            <a class="dash-flota-stat" href="${ctx}/vehiculos">
                <span class="dash-flota-num">${metricas.flotaVendida()}</span>
                <span class="dash-flota-lbl">Vendidos</span>
            </a>
            <a class="dash-flota-stat" href="${ctx}/vehiculos">
                <span class="dash-flota-num">${metricas.flotaAlquilerModalidad()}</span>
                <span class="dash-flota-lbl">Flota Alquiler</span>
            </a>
            <a class="dash-flota-stat" href="${ctx}/vehiculos">
                <span class="dash-flota-num">${metricas.flotaVentaModalidad()}</span>
                <span class="dash-flota-lbl">Flota Venta</span>
            </a>
        </section>
    </c:if>

    <!-- Gráficos principales -->
    <section class="dash-grid-charts">
        <div class="dash-panel">
            <div class="dash-panel-head">
                <h2>Ingresos últimos 6 meses</h2>
                <a class="dash-panel-link" href="${ctx}/transacciones">Ver caja</a>
            </div>
            <div class="dash-chart-box">
                <canvas id="chartIngresosMes"></canvas>
            </div>
        </div>

        <div class="dash-panel">
            <div class="dash-panel-head">
                <h2>Estado de la Flota</h2>
                <a class="dash-panel-link" href="${ctx}/vehiculos">Ver flota</a>
            </div>
            <div class="dash-chart-box">
                <canvas id="chartEstadoFlota"></canvas>
            </div>
        </div>
    </section>

    <!-- Ingresos por sucursal + Reservas recientes -->
    <section class="dash-grid-bottom">
        <div class="dash-panel">
            <div class="dash-panel-head">
                <h2>Ingresos por Sucursal</h2>
                <c:if test="${usuarioActual.admin}">
                    <a class="dash-panel-link" href="${ctx}/reportes">Ver reportes</a>
                </c:if>
            </div>
            <div class="dash-chart-box compacto">
                <canvas id="chartSucursales"></canvas>
            </div>
        </div>

        <div class="dash-panel">
            <div class="dash-panel-head">
                <h2>Reservas Recientes</h2>
                <div style="display:flex;gap:12px;">
                    <a class="dash-panel-link" href="${ctx}/reservas-alquiler">Alquileres</a>
                    <a class="dash-panel-link" href="${ctx}/reservas-venta">Ventas</a>
                </div>
            </div>
            <div class="tabla-contenedor" style="border:none;box-shadow:none;">
                <table class="dash-table-compact">
                    <thead>
                        <tr>
                            <th>Código</th>
                            <th>Cliente</th>
                            <th>Tipo</th>
                            <th>Monto</th>
                            <th>Estado</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="r" items="${reservasRecientes}">
                            <c:set var="urlDet" value="${r.tipo() == 'Venta' ? ctx.concat('/reservas-venta/').concat(r.token()) : ctx.concat('/reservas-alquiler/').concat(r.token())}" />
                            <tr>
                                <td><a class="dash-code-link" href="${urlDet}"><c:out value="${r.codigo()}" /></a></td>
                                <td><c:out value="${r.cliente()}" /></td>
                                <td><c:out value="${r.tipo()}" /></td>
                                <td><strong>S/ <fmt:formatNumber value="${r.monto()}" minFractionDigits="2" maxFractionDigits="2" /></strong></td>
                                <td><span class="badge badge-activo"><c:out value="${r.estado()}" /></span></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty reservasRecientes}">
                            <tr><td colspan="5" style="text-align:center;color:var(--adm-muted);padding:20px;">Sin reservas registradas.</td></tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </section>
</div>

<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.4/dist/chart.umd.min.js"></script>
<script>
(function () {
    if (typeof Chart === 'undefined') return;

    Chart.defaults.font.family = "'Plus Jakarta Sans', system-ui, sans-serif";
    Chart.defaults.color = '#5c6f94';

    const dataMes = ${jsonIngresosMensuales};
    const dataFlota = ${jsonFlotaEstados};
    const dataSuc = ${jsonIngresosSucursal};

    const elMes = document.getElementById('chartIngresosMes');
    if (elMes && dataMes && Array.isArray(dataMes.labels)) {
        new Chart(elMes, {
            type: 'bar',
            data: {
                labels: dataMes.labels,
                datasets: [
                    {
                        label: 'Alquiler (S/)',
                        data: dataMes.alquiler || [],
                        backgroundColor: '#2563eb',
                        borderRadius: 6,
                        maxBarThickness: 28
                    },
                    {
                        label: 'Venta (S/)',
                        data: dataMes.venta || [],
                        backgroundColor: '#93c5fd',
                        borderRadius: 6,
                        maxBarThickness: 28
                    }
                ]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: { position: 'top', align: 'end', labels: { boxWidth: 12, usePointStyle: true } }
                },
                scales: {
                    x: { grid: { display: false } },
                    y: {
                        beginAtZero: true,
                        grid: { color: '#eaf1fb' },
                        ticks: { callback: v => 'S/ ' + Number(v).toLocaleString('es-PE') }
                    }
                }
            }
        });
    }

    const elFlota = document.getElementById('chartEstadoFlota');
    if (elFlota && dataFlota && Array.isArray(dataFlota.labels)) {
        const tonosAzules = ['#1d4ed8', '#3b82f6', '#60a5fa', '#93c5fd', '#10265c', '#bfdbfe'];
        new Chart(elFlota, {
            type: 'doughnut',
            data: {
                labels: dataFlota.labels.length ? dataFlota.labels : ['Sin datos'],
                datasets: [{
                    data: dataFlota.valores.length ? dataFlota.valores : [1],
                    backgroundColor: dataFlota.valores.length ? tonosAzules : ['#dbeafe'],
                    borderWidth: 2,
                    borderColor: '#ffffff'
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                cutout: '64%',
                plugins: {
                    legend: { position: 'bottom', labels: { boxWidth: 11, padding: 14, usePointStyle: true } }
                }
            }
        });
    }

    const elSuc = document.getElementById('chartSucursales');
    if (elSuc && dataSuc && Array.isArray(dataSuc.labels)) {
        new Chart(elSuc, {
            type: 'bar',
            data: {
                labels: dataSuc.labels,
                datasets: [{
                    label: 'Ingresos (S/)',
                    data: dataSuc.valores || [],
                    backgroundColor: '#1d4ed8',
                    borderRadius: 6,
                    maxBarThickness: 22
                }]
            },
            options: {
                indexAxis: 'y',
                responsive: true,
                maintainAspectRatio: false,
                plugins: { legend: { display: false } },
                scales: {
                    x: {
                        beginAtZero: true,
                        grid: { color: '#eaf1fb' },
                        ticks: { callback: v => 'S/ ' + Number(v).toLocaleString('es-PE') }
                    },
                    y: { grid: { display: false } }
                }
            }
        });
    }
})();
</script>

<jsp:include page="/WEB-INF/views/layout/admin-fin.jsp" />
</body>
</html>
