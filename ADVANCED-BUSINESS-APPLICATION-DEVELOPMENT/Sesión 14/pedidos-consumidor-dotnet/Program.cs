using System.Net;
using System.Net.Http.Json;
using System.Text.Json;
using System.Text.Json.Serialization;

long id = 0;
if (args.Length > 1 || (args.Length == 1 &&
    (!long.TryParse(args[0], out id) || id <= 0))) {
    Console.Error.WriteLine("Indique un ID positivo");
    return 2;
}

using var http = new HttpClient { Timeout = TimeSpan.FromSeconds(5) };
http.BaseAddress = new Uri("http://localhost:8084/" +
    "pedidos-reportes-service/api/v1/pedidos/");
http.DefaultRequestHeaders.Accept.ParseAdd("application/json");
http.DefaultRequestHeaders.Accept.ParseAdd("application/problem+json");

try {
    var ruta = id == 0 ? "estadisticas/resumen" : id.ToString();
    using var r = await http.GetAsync(ruta);
    Console.WriteLine($"HTTP {(int)r.StatusCode}");
    if (r.StatusCode != HttpStatusCode.OK) {
        Console.Error.WriteLine(await r.Content.ReadAsStringAsync());
        return 1;
    }
    if (id == 0) {
        var x = await r.Content.ReadFromJsonAsync<Resumen>()
            ?? throw new JsonException("JSON nulo");
        Console.WriteLine(x);
    } else {
        var x = await r.Content.ReadFromJsonAsync<Detalle>()
            ?? throw new JsonException("JSON nulo");
        if (x.Id != id || string.IsNullOrWhiteSpace(x.Cliente))
            throw new JsonException("Detalle incoherente");
        Console.WriteLine(x);
    }
    return 0;
} catch (HttpRequestException e) {
    Console.Error.WriteLine($"Fallo HTTP/red: {e.Message}");
} catch (OperationCanceledException) {
    Console.Error.WriteLine("Tiempo de espera agotado");
} catch (JsonException e) {
    Console.Error.WriteLine($"JSON incompatible: {e.Message}");
} catch (NotSupportedException e) {
    Console.Error.WriteLine($"Contenido no admitido: {e.Message}");
}
return 1;

record Resumen([property: JsonRequired] long TotalPedidos,
    [property: JsonRequired] long TotalUnidades,
    [property: JsonRequired] decimal ImporteAcumulado,
    [property: JsonRequired] decimal TicketPromedio);

record Detalle([property: JsonRequired] long Id,
    [property: JsonRequired] string Cliente);
