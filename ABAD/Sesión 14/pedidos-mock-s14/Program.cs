var builder = WebApplication.CreateBuilder(args);
var app = builder.Build();

app.MapGet("/pedidos-reportes-service/api/v1/pedidos/estadisticas/resumen",
    () => Results.Json(new { totalPedidos = 2L, totalUnidades = 3L,
        importeAcumulado = 1090.00m }));
        
app.Run();
