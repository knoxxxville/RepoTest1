# Feature: Issue Debit Card

## 1. Resumen

Funcionalidad para **emitir una tarjeta de débito** a un cliente. El sistema valida cliente, canal y ausencia de tarjeta activa, y devuelve el identificador de la tarjeta y su estado.

---

## 2. Input

| Campo | Tipo | Obligatorio | Descripción |
|-------|------|-------------|-------------|
| **customerId** | string (UUID) | Sí | Identificador del cliente |
| **documentNumber** | string | Sí | Número de documento del cliente |
| **channel** | string | Sí | Canal por el que se realiza la solicitud |
| **requestId** | string (UUID) | Sí | Identificador único de la solicitud (idempotencia) |

**Ejemplo request body**

```json
{
  "customerId": "550e8400-e29b-41d4-a716-446655440000",
  "documentNumber": "12345678A",
  "channel": "MOBILE_APP",
  "requestId": "660e8400-e29b-41d4-a716-446655440001"
}
```

---

## 3. Rules

| Regla | Descripción | Error si falla |
|-------|-------------|----------------|
| **Customer must exist** | El `customerId` debe corresponder a un cliente existente en el sistema. | 404 — Customer not found |
| **Customer must not have active debit card** | El cliente no puede tener ya una tarjeta de débito en estado activo. | 409 — Customer already has active debit card |
| **Channel must be valid** | El valor de `channel` debe ser uno de los canales permitidos. | 400 — Invalid channel |

*Valores de canal sugeridos (definir en dominio):* ej. `MOBILE_APP`, `WEB`, `BRANCH`, `ATM`, etc.

---

## 4. Output

| Campo | Tipo | Descripción |
|-------|------|-------------|
| **cardId** | string (UUID) | Identificador único de la tarjeta emitida |
| **status** | string | Estado de la tarjeta (ej. `PENDING`, `ACTIVE`) |

**Ejemplo response — 201 Created**

```json
{
  "cardId": "770e8400-e29b-41d4-a716-446655440002",
  "status": "PENDING"
}
```

---

## 5. API

| Método | Ruta |
|--------|------|
| POST | `/api/debit-cards/issue` |

**Errores**

| Código | Condición |
|--------|-----------|
| 400 | Invalid channel (canal no válido) |
| 404 | Customer not found (cliente no existe) |
| 409 | Customer already has active debit card (cliente ya tiene tarjeta activa) |

---

## 6. Criterios de aceptación

- [ ] Si el cliente no existe → 404.
- [ ] Si el cliente ya tiene tarjeta de débito activa → 409.
- [ ] Si el canal no es válido → 400.
- [ ] Si todas las reglas se cumplen → se emite la tarjeta y se responde 201 con `cardId` y `status`.
- [ ] Mismo `requestId` reenviado → respuesta idempotente (mismo `cardId`/status).

---

## 7. Estado

| Fase | Estado |
|------|--------|
| Especificación | ✅ Redactada |
| Implementación | Pendiente |

---

*Feature: Issue debit card — Proyecto ai-dev-system*
