- **Nombre:** Erick Soto
- **Usuario GitHub:** Subsystem2418

## Ejemplo de llamada con curl

```bash
curl -X POST http://localhost:8080/api/prestamos/validar \
  -H "Content-Type: application/json" \
  -d '{"cadena": "INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17"}'
```

## Informe SonarQube

### Tabla 1

| Métrica | Antes | Después |
|---|---|---|
| Bugs | 0 | 0 |
| Vulnerabilidades | 0 | 0 |
| Cobertura | 94,2% | 96,4% |
| Code Smells | 0 | 0 |

### Tabla 2

| Commit | Problema reportado por SonarQube | Cambio realizado |
|---|---|---|
| bd8d56e | Línea sin cobertura en PrestamoValidator: el caso en que el dígito verificador es 0 | Se agregó una prueba con el RUT 19.876.543-0 |
| 30c89d8 | Línea sin cobertura en PrestamoController: solicitud sin el campo `cadena` | Se agregó una prueba que envía `{}` y espera HTTP 400 |
