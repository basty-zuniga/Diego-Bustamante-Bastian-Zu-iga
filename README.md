# Sistema de Gestión de Espacios Pedagógicos — Escuela Escritora Marcela Paz (MPAZ)

Aplicación móvil nativa desarrollada en **Kotlin** y **Jetpack Compose** bajo arquitectura **MVVM** para la gestión, solicitud y aprobación de espacios educativos (Biblioteca CRA, Laboratorio de Computación, Auditorio Papelucho y Taller de Artes) de la Escuela Escritora Marcela Paz.

## Integrantes
* **Diego Bustamante**
* **Bastián Zúñiga**

---

## Arquitectura y Tecnologías Implementadas
* **Patrón Arquitectónico:** MVVM (`Model` - `ViewModel` - `View` declarativa en Jetpack Compose + capa `Data` y `Logic`).
* **Consumo de Microservicio Propio (Render + Retrofit):** Autenticación institucional y gestión CRUD completa (`GET`, `POST`, `PUT`, `DELETE`) de solicitudes de reserva.
* **Consumo de API Externa:** Integración con la API pública de Feriados de Chile (`apis.digital.gob.cl`) para alertar preventivamente al docente si selecciona un día festivo.
* **Persistencia Local y Respaldo:** Almacenamiento en caché local con **SQLite** (`MpazDatabaseHelper`) y respaldo en memoria para garantizar continuidad operativa sin conexión.
* **Módulo Administrativo:** Panel de Coordinación Académica con métricas en tiempo real, filtros por estado (`TODOS`, `PENDIENTE`, `APROBADA`, `RECHAZADA`) y gestión de cuentas institucionales (creación y eliminación de usuarios).
* **Identidad Visual:** Paleta institucional basada en el logotipo oficial de la Escuela Escritora Marcela Paz (`Verde Petróleo`, `Azul Escolar` y `Crema`).

---

## Credenciales de Prueba
| Rol | Correo Institucional | Contraseña |
| :--- | :--- | :--- |
| **Coordinador / Admin** | `admin@marcelapaz.cl` | `admin123` |
| **Docente** | `diego@marcelapaz.cl` | `123456` |
| **Docente** | `bastian@marcelapaz.cl` | `123456` |

---

## Pruebas Unitarias y Cobertura
* Suite implementada con **JUnit 4** y **Kotlinx Coroutines Test** en `app/src/test/java/com/example/MPAZ/MpazUnitTest.kt`.
* **15 casos de prueba** aprobados que validan:
    * Reglas de negocio y formato de fecha (`ValidadorReserva` — **100% cobertura**).
    * Catálogo de espacios, bloques horarios y CRUD de cuentas (`ReservaRepository`).
    * Flujos reactivos de autenticación, alertas de feriados y estados de reserva (`LoginViewModel` y `ReservaViewModel`).

---

## Empaquetado y Firma Digital
* **Keystore:** `mpaz_release_key.jks`
* **Alias:** `mpaz_key`
* **APK Firmado:** `app/release/app-release.apk`